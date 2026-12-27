-- DELIVERIQ Core Relational Schema (PostgreSQL + Flyway)

CREATE TABLE tenants (
    id VARCHAR(64) PRIMARY KEY,
    display_name VARCHAR(255) NOT NULL,
    tone VARCHAR(64) NOT NULL DEFAULT 'helpful_concise',
    enabled_languages JSONB NOT NULL DEFAULT '["en","hi","hinglish","ta"]'::jsonb,
    allowed_actions JSONB NOT NULL DEFAULT '["REATTEMPT","ADDRESS_CORRECTION","PREPAID_REQUEST","RTO_REQUEST"]'::jsonb,
    quiet_hours_start VARCHAR(5) NOT NULL DEFAULT '21:00',
    quiet_hours_end VARCHAR(5) NOT NULL DEFAULT '09:00',
    timezone VARCHAR(64) NOT NULL DEFAULT 'Asia/Kolkata',
    reminder_delay_minutes INT NOT NULL DEFAULT 180,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ops_users (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'OPERATOR',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, email)
);

CREATE TABLE shipments (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    awb VARCHAR(128) NOT NULL,
    order_ref VARCHAR(128),
    status VARCHAR(64) NOT NULL DEFAULT 'NDR_OPEN',
    ndr_reason VARCHAR(64) NOT NULL DEFAULT 'UNKNOWN',
    source_reason_code VARCHAR(128),
    payment_mode VARCHAR(32) NOT NULL DEFAULT 'COD',
    pincode VARCHAR(16),
    confirmed_delivered BOOLEAN NOT NULL DEFAULT FALSE,
    ndr_event_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, awb)
);

CREATE TABLE ndr_events (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    shipment_id VARCHAR(64) NOT NULL REFERENCES shipments(id),
    source_event_id VARCHAR(255) NOT NULL,
    source_reason_code VARCHAR(128),
    normalized_reason VARCHAR(64) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    sanitized_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, source_event_id)
);

CREATE TABLE conversations (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    shipment_id VARCHAR(64) NOT NULL REFERENCES shipments(id),
    awb VARCHAR(128) NOT NULL,
    workflow VARCHAR(64) NOT NULL DEFAULT 'INITIAL',
    language VARCHAR(16) NOT NULL DEFAULT 'en',
    owner VARCHAR(16) NOT NULL DEFAULT 'AI',
    owner_user_id VARCHAR(64),
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    opted_out BOOLEAN NOT NULL DEFAULT FALSE,
    abuse_count INT NOT NULL DEFAULT 0,
    collected_fields JSONB NOT NULL DEFAULT '{}'::jsonb,
    missing_fields JSONB NOT NULL DEFAULT '[]'::jsonb,
    last_inbound_message_id VARCHAR(128),
    pending_action_id VARCHAR(64),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE messages (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    conversation_id VARCHAR(64) NOT NULL REFERENCES conversations(id),
    direction VARCHAR(16) NOT NULL, -- INBOUND / OUTBOUND
    sender_type VARCHAR(16) NOT NULL, -- CUSTOMER / AI / HUMAN
    external_message_id VARCHAR(128),
    body TEXT NOT NULL,
    language VARCHAR(16),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE conversation_outcomes (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    conversation_id VARCHAR(64) NOT NULL REFERENCES conversations(id),
    outcome_type VARCHAR(64) NOT NULL,
    outcome_version INT NOT NULL DEFAULT 1,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    validated BOOLEAN NOT NULL DEFAULT FALSE,
    validation_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE tms_actions (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    shipment_id VARCHAR(64) NOT NULL REFERENCES shipments(id),
    conversation_id VARCHAR(64) NOT NULL REFERENCES conversations(id),
    action_type VARCHAR(64) NOT NULL,
    outcome_version INT NOT NULL DEFAULT 1,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    state VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    attempts INT NOT NULL DEFAULT 0,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    last_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE shipment_timeline_events (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    shipment_id VARCHAR(64) NOT NULL REFERENCES shipments(id),
    conversation_id VARCHAR(64),
    event_type VARCHAR(64) NOT NULL,
    actor_type VARCHAR(32) NOT NULL,
    actor_id VARCHAR(64),
    summary TEXT NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE reminders (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    conversation_id VARCHAR(64) NOT NULL UNIQUE REFERENCES conversations(id),
    due_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'SCHEDULED', -- SCHEDULED / SENT / CANCELLED / SKIPPED_OPT_OUT
    sent_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE opt_outs (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    subject_hash VARCHAR(128) NOT NULL,
    channel VARCHAR(32) NOT NULL DEFAULT 'CHAT',
    reason VARCHAR(64) NOT NULL DEFAULT 'STOP',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, subject_hash, channel)
);

CREATE TABLE audit_logs (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    actor_id VARCHAR(64) NOT NULL,
    action VARCHAR(128) NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    resource_id VARCHAR(64) NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE outbox_events (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL REFERENCES tenants(id),
    topic VARCHAR(128) NOT NULL,
    payload JSONB NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_shipments_tenant_status ON shipments (tenant_id, status);
CREATE INDEX idx_conversations_tenant_awb ON conversations (tenant_id, awb);
CREATE INDEX idx_timeline_shipment_created ON shipment_timeline_events (shipment_id, created_at);
CREATE INDEX idx_reminders_due_status ON reminders (status, due_at);
CREATE INDEX idx_tms_actions_state ON tms_actions (state);
