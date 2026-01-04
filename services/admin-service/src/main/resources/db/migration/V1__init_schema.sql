-- Moderation Actions Table
CREATE TABLE moderation_actions (
    id UUID PRIMARY KEY,
    admin_user_id UUID NOT NULL,
    entity_type VARCHAR(50) NOT NULL CHECK (entity_type IN ('JOB', 'PROFILE', 'COMPANY', 'USER')),
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL CHECK (action IN ('SUSPEND', 'DELETE', 'APPROVE', 'FLAG')),
    reason VARCHAR(500) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_mod_actions_entity ON moderation_actions(entity_type, entity_id);
CREATE INDEX idx_mod_actions_admin ON moderation_actions(admin_user_id);

-- Reported Content Table
CREATE TABLE reported_content (
    id UUID PRIMARY KEY,
    reporter_user_id UUID NOT NULL,
    entity_type VARCHAR(50) NOT NULL CHECK (entity_type IN ('JOB', 'PROFILE', 'COMPANY', 'USER')),
    entity_id UUID NOT NULL,
    report_reason VARCHAR(500) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'REVIEWED', 'RESOLVED')),
    reviewed_by_admin_id UUID,
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_reported_content_status ON reported_content(status);
CREATE INDEX idx_reported_content_entity ON reported_content(entity_type, entity_id);

-- System Config Table
CREATE TABLE system_config (
    key VARCHAR(255) PRIMARY KEY,
    value JSONB NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    updated_by_admin_id UUID
);
