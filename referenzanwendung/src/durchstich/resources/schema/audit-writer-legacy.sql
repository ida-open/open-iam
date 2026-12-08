CREATE TABLE blf_audit_head (
    tenant_id  text PRIMARY KEY,
    sequence   bigint NOT NULL,
    audit_id   uuid,
    event_hash text
);

CREATE TABLE blf_audit (
    tenant_id            text        NOT NULL,
    sequence             bigint      NOT NULL,
    audit_id             uuid        NOT NULL,
    actor_issuer         text        NOT NULL,
    actor_principal_id   text        NOT NULL,
    action               text        NOT NULL,
    object_kind          text        NOT NULL,
    object_type_id       text,
    object_id            text        NOT NULL,
    object_version       bigint,
    occurred_at          text        NOT NULL,
    correlation_id       text        NOT NULL,
    outcome              text        NOT NULL,
    reason_code          text,
    previous_hash        text        NOT NULL,
    event_hash           text        NOT NULL,
    appended_at          timestamptz NOT NULL,
    rule_package_id      text,
    rule_package_version text,
    governance           text,
    drift                text,
    PRIMARY KEY (tenant_id, sequence)
);
