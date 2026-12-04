-- Claims Service Database Schema
-- This schema defines tables for managing claims and related entities

-- Claims table
CREATE TABLE claims (
    claim_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL REFERENCES policies(policy_id),
    customer_id UUID NOT NULL REFERENCES customers(customer_id),
    status VARCHAR(20) NOT NULL, -- SUBMITTED, VALIDATING, COVERAGE_VERIFIED, UNDER_REVIEW, APPROVED, REJECTED, SETTLED
    incident_date DATE NOT NULL,
    incident_description TEXT,
    claimed_amount DECIMAL(10, 2) NOT NULL,
    settled_amount DECIMAL(10, 2) DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 0 -- For optimistic locking
);

-- Claim Events table (for detailed tracking of claim-specific events)
CREATE TABLE claim_events (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES claims(claim_id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL, -- COVERAGE_VERIFIED, RISK_EVALUATED, etc.
    event_data JSONB, -- Flexible payload for event-specific data
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Risk Assessments table
CREATE TABLE risk_assessments (
    assessment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES claims(claim_id) ON DELETE CASCADE,
    risk_score DECIMAL(3, 2) NOT NULL CHECK (risk_score >= 0.0 AND risk_score <= 1.0),
    risk_level VARCHAR(10) NOT NULL, -- LOW, MEDIUM, HIGH
    model_version VARCHAR(50) NOT NULL,
    assessed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for common queries
CREATE INDEX idx_claims_policy_id ON claims(policy_id);
CREATE INDEX idx_claims_customer_id ON claims(customer_id);
CREATE INDEX idx_claims_status ON claims(status);
CREATE INDEX idx_claims_incident_date ON claims(incident_date);
CREATE INDEX idx_claim_events_claim_id ON claim_events(claim_id);
CREATE INDEX idx_risk_assessments_claim_id ON risk_assessments(claim_id);
CREATE INDEX idx_risk_assessments_risk_level ON risk_assessments(risk_level);

-- Constraints
ALTER TABLE claims ADD CONSTRAINT chk_claim_status CHECK (status IN ('SUBMITTED', 'VALIDATING', 'COVERAGE_VERIFIED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SETTLED'));
ALTER TABLE risk_assessments ADD CONSTRAINT chk_risk_level CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH'));

-- Comments
COMMENT ON TABLE claims IS 'Store insurance claims';
COMMENT ON TABLE claim_events IS 'Store detailed events specific to a claim';
COMMENT ON TABLE risk_assessments IS 'Store risk assessments performed on claims';
COMMENT ON COLUMN claims.incident_date IS 'Date when the incident occurred';
COMMENT ON COLUMN claims.claimed_amount IS 'Amount claimed by the customer';
COMMENT ON COLUMN claims.settled_amount IS 'Amount actually paid out';
COMMENT ON COLUMN risk_assessments.risk_score IS 'Numerical risk score (0.0 to 1.0)';
COMMENT ON COLUMN risk_assessments.risk_level IS 'Categorical risk level based on score';