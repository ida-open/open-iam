CREATE TABLE blf_recalculation_job (
    tenant_id            text        NOT NULL,
    job_id               uuid        NOT NULL,
    object_id            uuid        NOT NULL,
    type_id              text        NOT NULL,
    rule_package_id      text        NOT NULL,
    rule_package_version text        NOT NULL,
    cause_id             uuid        NOT NULL,
    cause_version        bigint      NOT NULL,
    causes               text        NOT NULL,
    status               text        NOT NULL,
    attempts             integer     NOT NULL,
    next_run_at          timestamptz NOT NULL,
    lease_version        bigint      NOT NULL,
    lease_until          timestamptz,
    PRIMARY KEY (tenant_id, job_id),
    UNIQUE (tenant_id, object_id, rule_package_id, rule_package_version, cause_id, cause_version)
);
