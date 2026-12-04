-- Policy Service Database Schema
-- This schema defines tables for managing quotes, policies, policy versions, and endorsements

-- Quotes table
CREATE TABLE quotes (
    quote_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL REFERENCES customers(customer_id),
    policy_id UUID, -- Populated when quote is bound to a policy
    status VARCHAR(20) NOT NULL, -- QUOTED, UNDERWRITING, APPROVED, REJECTED
    premium_amount DECIMAL(10, 2),
    effective_date DATE,
    expiration_date DATE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 0 -- For optimistic locking
);

-- Policies table (logical policy - one per customer)
CREATE TABLE policies (
    policy_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL REFERENCES customers(customer_id),
    status VARCHAR(20) NOT NULL, -- BOUND, ACTIVE, SUSPENDED, CANCELLED, EXPIRED, RENEWED
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Policy Versions table (effective-dated versioning)
CREATE TABLE policy_versions (
    version_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL REFERENCES policies(policy_id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE, -- NULL means current version
    status VARCHAR(20) NOT NULL, -- BOUND, ACTIVE, SUSPENDED, CANCELLED, EXPIRED, RENEWED
    premium_amount DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 0 -- For optimistic locking
);

-- Ensure no overlapping effective dates for the same policy
-- This would typically be enforced at the application level or with exclusion constraints
-- CREATE EXTENSION IF NOT EXISTS btree_gist;
-- ALTER TABLE policy_versions ADD CONSTRAINT no_overlapping_dates
--     EXCLUDE USING gist (policy_id WITH =,
--                         tstzrange(effective_from, COALESCE(effective_to, 'infinity')) WITH &&);

-- Endorsements table
CREATE TABLE endorsements (
    endorsement_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL REFERENCES policies(policy_id),
    version_id UUID NOT NULL REFERENCES policy_versions(version_id),
    endorsement_type VARCHAR(50) NOT NULL, -- DRIVER_ADDITION, VEHICLE_REMOVAL, etc.
    description TEXT,
    premium_change DECIMAL(10, 2),
    effective_date DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for common queries
CREATE INDEX idx_quotes_customer_id ON quotes(customer_id);
CREATE INDEX idx_quotes_status ON quotes(status);
CREATE INDEX idx_policies_customer_id ON policies(customer_id);
CREATE INDEX idx_policies_status ON policies(status);
CREATE INDEX idx_policy_versions_policy_id ON policy_versions(policy_id);
CREATE INDEX idx_policy_versions_effective_dates ON policy_versions(effective_from, effective_to);
CREATE INDEX idx_endorsements_policy_id ON endorsements(policy_id);
CREATE INDEX idx_endorsements_effective_date ON endorsements(effective_date);

-- Constraints
ALTER TABLE quotes ADD CONSTRAINT chk_quote_status CHECK (status IN ('QUOTED', 'UNDERWRITING', 'APPROVED', 'REJECTED'));
ALTER TABLE policies ADD CONSTRAINT chk_policy_status CHECK (status IN ('BOUND', 'ACTIVE', 'SUSPENDED', 'CANCELLED', 'EXPIRED', 'RENEWED'));
ALTER TABLE policy_versions ADD CONSTRAINT chk_policy_version_status CHECK (status IN ('BOUND', 'ACTIVE', 'SUSPENDED', 'CANCELLED', 'EXPIRED', 'RENEWED'));

-- Comments
COMMENT ON TABLE quotes IS 'Store insurance quotes';
COMMENT ON TABLE policies IS 'Logical policy representing customer insurance relationship';
COMMENT ON TABLE policy_versions IS 'Specific versions of a policy with effective dates';
COMMENT ON TABLE endorsements IS 'Endorsements (modifications) to policies';
COMMENT ON COLUMN policy_versions.version_number IS 'Incremental version number for the policy';
COMMENT ON COLUMN policy_versions.effective_from IS 'Inclusive start date of this version';
COMMENT ON COLUMN policy_versions.effective_to IS 'Exclusive end date of this version (NULL = current)';