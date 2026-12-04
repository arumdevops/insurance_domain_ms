-- Audit/Workflow Service Database Schema
-- This schema defines tables for storing immutable audit records and workflow tracking

-- Audit Events table
CREATE TABLE audit_events (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregate_id UUID NOT NULL, -- ID of the entity (customerId, policyId, claimId, etc.)
    aggregate_type VARCHAR(50) NOT NULL, -- CUSTOMER, POLICY, CLAIM, RULE, etc.
    event_type VARCHAR(100) NOT NULL, -- CUSTOMER_CREATED, POLICY_BOUND, CLAIM_SUBMITTED, etc.
    event_version INTEGER NOT NULL DEFAULT 1,
    actor UUID, -- ID of the user/system that triggered the event (nullable for system events)
    correlation_id UUID NOT NULL, -- ID to trace related events across services
    payload JSONB NOT NULL, -- Immutable snapshot of relevant data at time of event
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Optional: Table to track processed event IDs for idempotency in consumers
CREATE TABLE processed_events (
    event_id UUID PRIMARY KEY, -- The event ID that was processed
    processor_service VARCHAR(50) NOT NULL, -- Which service processed it
    processed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for common queries
CREATE INDEX idx_audit_events_aggregate ON audit_events(aggregate_id, aggregate_type);
CREATE INDEX idx_audit_events_event_type ON audit_events(event_type);
CREATE INDEX idx_audit_events_timestamp ON audit_events(timestamp);
CREATE INDEX idx_audit_events_correlation_id ON audit_events(correlation_id);
CREATE INDEX idx_processed_events_service ON processed_events(processor_service);

-- Constraints
-- Note: We're not enforcing foreign keys to domain tables because audit service
-- should be able to store events even if domain services are down or records deleted
-- The audit service is meant to be an immutable record

-- Comments
COMMENT ON TABLE audit_events IS 'Store immutable audit records of all significant business events';
COMMENT ON TABLE processed_events IS 'Track which events have been processed by which service (for idempotency)';
COMMENT ON COLUMN audit_events.aggregate_id IS 'ID of the entity this event pertains to';
COMMENT ON COLUMN audit_events.aggregate_type IS 'Type of entity (CUSTOMER, POLICY, CLAIM, etc.)';
COMMENT ON COLUMN audit_events.event_type IS 'Specific type of event that occurred';
COMMENT ON COLUMN audit_events.event_version IS 'Version of the event schema';
COMMENT ON COLUMN audit_events.actor IS 'User or system that caused the event (nullable for system-generated)';
COMMENT ON COLUMN audit_events.correlation_id IS 'ID to trace a business transaction across multiple services';
COMMENT ON COLUMN audit_events.payload IS 'Immutable JSON snapshot of event data';
COMMENT ON COLUMN audit_events.timestamp IS 'When the event occurred';