-- Rating & Underwriting Service Database Schema
-- This schema defines tables for the configurable business rules engine

-- Rules table
CREATE TABLE rules (
    rule_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rule_code VARCHAR(50) UNIQUE NOT NULL, -- e.g., DRIVER_AGE_UNDER_18
    description TEXT NOT NULL,
    rule_type VARCHAR(20) NOT NULL, -- ELIGIBILITY, UNDERWRITING, PREMIUM_ADJUSTMENT, SURCHARGE
    condition_expression TEXT NOT NULL, -- e.g., "driver.age < 18"
    action_expression TEXT NOT NULL, -- e.g., "REJECT" or "premium * 1.25"
    priority INTEGER NOT NULL DEFAULT 0, -- Lower numbers = higher priority
    is_active BOOLEAN DEFAULT TRUE,
    effective_from TIMESTAMP WITH TIME ZONE,
    effective_to TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Rule Versions table (for tracking changes to rules over time)
CREATE TABLE rule_versions (
    version_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rule_id UUID NOT NULL REFERENCES rules(rule_id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    condition_expression TEXT NOT NULL,
    action_expression TEXT NOT NULL,
    effective_from TIMESTAMP WITH TIME ZONE NOT NULL,
    effective_to TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Rule Executions table (audit trail of rule evaluations)
CREATE TABLE rule_executions (
    execution_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rule_id UUID NOT NULL REFERENCES rules(rule_id),
    rule_version_id UUID REFERENCES rule_versions(version_id),
    context_type VARCHAR(50) NOT NULL, -- QUOTE, POLICY, CLAIM, etc.
    context_id UUID NOT NULL, -- ID of the quote/policy/claim being evaluated
    evaluation_result VARCHAR(50) NOT NULL, -- e.g., ELIGIBLE, INELIGIBLE, PREMIUM_ADJUSTED
    premium_adjustment_factor DECIMAL(5, 4) DEFAULT 1.0000, -- Multiplier applied to premium
    evaluated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for common queries
CREATE INDEX idx_rules_rule_code ON rules(rule_code);
CREATE INDEX idx_rules_rule_type ON rules(rule_type);
CREATE INDEX idx_rules_is_active ON rules(is_active);
CREATE INDEX idx_rules_effective_dates ON rules(effective_from, effective_to);
CREATE INDEX idx_rule_versions_rule_id ON rule_versions(rule_id);
CREATE INDEX idx_rule_executions_context ON rule_executions(context_type, context_id);
CREATE INDEX idx_rule_executions_rule_id ON rule_executions(rule_id);

-- Constraints
ALTER TABLE rules ADD CONSTRAINT chk_rule_type CHECK (rule_type IN ('ELIGIBILITY', 'UNDERWRITING', 'PREMIUM_ADJUSTMENT', 'SURCHARGE'));
ALTER TABLE rules ADD CONSTRAINT chk_priority CHECK (priority >= 0);

-- Comments
COMMENT ON TABLE rules IS 'Store business rules for eligibility, underwriting, and premium calculation';
COMMENT ON TABLE rule_versions IS 'Track changes to rules over time for auditability';
COMMENT ON TABLE rule_executions IS 'Audit trail of when and how rules were evaluated';
COMMENT ON COLUMN rules.condition_expression IS 'Boolean expression that determines if rule applies';
COMMENT ON COLUMN rules.action_expression IS 'Action to take when rule applies (e.g., REJECT, premium * factor)';
COMMENT ON COLUMN rules.priority IS 'Lower numbers indicate higher priority in rule evaluation';
COMMENT ON COLUMN rule_executions.evaluation_result IS 'Result of applying the rule to the context';
COMMENT ON COLUMN rule_executions.premium_adjustment_factor IS 'Factor to multiply premium by (1.0 = no change)';