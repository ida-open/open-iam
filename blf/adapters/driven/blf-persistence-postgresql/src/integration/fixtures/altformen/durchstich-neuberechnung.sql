-- Altform der Tabellen der Neuberechnung und des Mandanten, wie sie das Durchstich-DDL der Referenzanwendung auf einer
-- bestehenden Installation anlegt oder additiv ergaenzt. Jeder Abschnitt gleicht Byte fuer Byte einem Abschnitt von
-- referenzanwendung/src/main/resources/schema/durchstich.sql; DurchstichAltformTest der Referenzanwendung haelt das.
-- Abschnitt aus durchstich.sql
CREATE TABLE IF NOT EXISTS blf_tenant (
    tenant_id text PRIMARY KEY,
    state     text   NOT NULL,
    version   bigint NOT NULL
);
-- Abschnitt aus durchstich.sql
CREATE TABLE IF NOT EXISTS blf_activation_job (
    tenant_id  text    NOT NULL,
    package_id text    NOT NULL,
    sequence   bigint  NOT NULL,
    type_id    text    NOT NULL,
    causes     text    NOT NULL,
    cursor     uuid,
    completed  boolean NOT NULL,
    version    bigint  NOT NULL,
    PRIMARY KEY (tenant_id, package_id, sequence, type_id)
);

CREATE TABLE IF NOT EXISTS blf_open_input_cause (
    tenant_id        text   NOT NULL,
    change_id        uuid   NOT NULL,
    object_id        uuid   NOT NULL,
    input_key        text   NOT NULL,
    attribute_id     text,
    relation_type_id text,
    target_id        uuid,
    cause_id         uuid   NOT NULL,
    cause_version    bigint NOT NULL,
    event_id         uuid,
    causes           text   NOT NULL,
    jobs             jsonb,
    PRIMARY KEY (tenant_id, change_id, object_id, input_key)
);

CREATE TABLE IF NOT EXISTS blf_recalculation_block (
    tenant_id      text        NOT NULL,
    object_id      uuid        NOT NULL,
    attribute_id   text        NOT NULL,
    baseline       text,
    inputs         text        NOT NULL,
    causes         text        NOT NULL,
    since          timestamptz NOT NULL,
    since_submicro bigint,
    version        bigint      NOT NULL,
    PRIMARY KEY (tenant_id, object_id, attribute_id)
);
ALTER TABLE blf_recalculation_block ADD COLUMN IF NOT EXISTS jobs text;
-- Abschnitt aus durchstich.sql
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS locks text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS since text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS deletion_due_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS erasure_started_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS key_destruction_pending boolean;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS recorded_destroyed_keys text[];
