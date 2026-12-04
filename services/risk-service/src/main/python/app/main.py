import uvicorn
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import json
import logging
import os
import uuid
from datetime import datetime
from confluent_kafka import Producer, Consumer, KafkaError
from prometheus_fastapi_instrumentator import Instrumentator

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="Risk/Fraud Service", version="0.1.0")
Instrumentator().instrument(app).expose(app, endpoint="/metrics")

# Kafka configuration
KAFKA_BOOTSTRAP_SERVERS = os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092")
CLAIM_EVENTS_TOPIC = "claim.events"
RISK_EVENTS_TOPIC = "risk.events"

# Kafka producer for risk events
producer_conf = {
    'bootstrap.servers': KAFKA_BOOTSTRAP_SERVERS,
}
producer = Producer(producer_conf)

# Kafka consumer for claim events
consumer_conf = {
    'bootstrap.servers': KAFKA_BOOTSTRAP_SERVERS,
    'group.id': 'risk-service',
    'auto.offset.reset': 'earliest'
}
consumer = Consumer(consumer_conf)
consumer.subscribe([CLAIM_EVENTS_TOPIC])

# In-memory storage for risk assessments (for demo purposes)
# In a real system, this would be a database
risk_assessments = {}

# Pydantic models
class ClaimEvent(BaseModel):
    eventId: str
    claimId: str
    policyId: str
    customerId: str
    timestamp: str
    # We don't need all fields, but we'll take what we need

class RiskAssessmentRequest(BaseModel):
    claimId: str
    # In a real system, we would have more data like claim amount, policy details, etc.
    # For simplicity, we'll just use the claimId and then we would look up the claim from a database or from the event.
    # Since we are consuming the event, we can get the data from the event.

class RiskAssessmentResponse(BaseModel):
    claimId: str
    riskScore: float
    riskLevel: str  # LOW, MEDIUM, HIGH
    modelVersion: str
    assessedAt: str

# Helper function to produce a risk event
def produce_risk_event(claim_id: str, risk_score: float, risk_level: str):
    event = {
        "eventId": str(uuid.uuid4()),
        "claimId": claim_id,
        "riskScore": risk_score,
        "riskLevel": risk_level,
        "modelVersion": "v1.0",
        "assessedAt": datetime.utcnow().isoformat() + "Z"
    }
    producer.produce(
        RISK_EVENTS_TOPIC,
        key=claim_id,
        value=json.dumps(event)
    )
    producer.flush()
    logger.info(f"Produced risk event for claim {claim_id}: {event}")

# Background task to consume claim events and produce risk assessments
# We'll run this in a separate thread when the app starts.
import threading

def consume_claim_events():
    while True:
        msg = consumer.poll(1.0)
        if msg is None:
            continue
        if msg.error():
            if msg.error().code() == KafkaError._PARTITION_EOF:
                continue
            else:
                logger.error(f"Consumer error: {msg.error()}")
                break

        try:
            claim_event = json.loads(msg.value().decode('utf-8'))
            claim_id = claim_event.get('claimId')
            logger.info(f"Received claim event for claim {claim_id}")

            # Simple risk scoring logic (for demo)
            # In a real system, we would use a ML model
            risk_score = 0.1  # base risk
            # We could look at the claim amount, but we don't have it in the event.
            # For demonstration, we'll set a fixed risk score based on the claimId hash.
            # This is just for demo.
            risk_score = (abs(hash(claim_id)) % 100) / 100.0  # between 0 and 1

            if risk_score < 0.3:
                risk_level = "LOW"
            elif risk_score < 0.7:
                risk_level = "MEDIUM"
            else:
                risk_level = "HIGH"

            # Store the risk assessment
            risk_assessments[claim_id] = {
                "claimId": claim_id,
                "riskScore": risk_score,
                "riskLevel": risk_level,
                "modelVersion": "v1.0",
                "assessedAt": datetime.utcnow().isoformat() + "Z"
            }

            # Produce the risk event
            produce_risk_event(claim_id, risk_score, risk_level)

        except Exception as e:
            logger.error(f"Error processing claim event: {e}")

# Start the consumer thread
consumer_thread = threading.Thread(target=consume_claim_events, daemon=True)
consumer_thread.start()

# API endpoints
@app.post("/risk-assessment", response_model=RiskAssessmentResponse)
def create_risk_assessment(request: RiskAssessmentRequest):
    claim_id = request.claimId
    # In a real system, we would validate the claim exists and get its details.
    # For demo, we'll just generate a risk score as we do in the consumer.
    risk_score = (abs(hash(claim_id)) % 100) / 100.0
    if risk_score < 0.3:
        risk_level = "LOW"
    elif risk_score < 0.7:
        risk_level = "MEDIUM"
    else:
        risk_level = "HIGH"

    assessment = {
        "claimId": claim_id,
        "riskScore": risk_score,
        "riskLevel": risk_level,
        "modelVersion": "v1.0",
        "assessedAt": datetime.utcnow().isoformat() + "Z"
    }
    risk_assessments[claim_id] = assessment
    return assessment

@app.get("/risk-assessment/{claim_id}", response_model=RiskAssessmentResponse)
def get_risk_assessment(claim_id: str):
    if claim_id not in risk_assessments:
        raise HTTPException(status_code=404, detail="Risk assessment not found")
    return risk_assessments[claim_id]

@app.get("/health")
def health_check():
    return {"status": "healthy"}

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)