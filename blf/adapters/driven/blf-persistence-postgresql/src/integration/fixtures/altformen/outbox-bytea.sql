-- Altform der Tabelle blf_outbox mit bytea-Nutzdaten und Textheadern, wie sie eine bestehende Installation der
-- Referenzanwendung traegt. Jeder Abschnitt gleicht Byte fuer Byte einem Abschnitt von
-- referenzanwendung/src/main/resources/schema/durchstich.sql; DurchstichAltformTest der Referenzanwendung haelt das.
-- Abschnitt aus durchstich.sql
CREATE TABLE IF NOT EXISTS blf_outbox (
    tenant_id      text        NOT NULL,
    event_id       uuid        NOT NULL,
    aggregate_id   uuid        NOT NULL,
    occurred_at    timestamptz NOT NULL,
    type           text        NOT NULL,
    message_key    text        NOT NULL,
    headers        text        NOT NULL,
    body           bytea       NOT NULL,
    message_digest text        NOT NULL,
    causes         text        NOT NULL,
    PRIMARY KEY (tenant_id, event_id)
);

ALTER TABLE blf_outbox
    ADD COLUMN IF NOT EXISTS occurred_at_submicro bigint,
    ADD COLUMN IF NOT EXISTS handled_at timestamptz,
    ADD COLUMN IF NOT EXISTS handled_at_submicro bigint,
    ADD COLUMN IF NOT EXISTS sent_at timestamptz,
    ADD COLUMN IF NOT EXISTS sent_at_submicro bigint,
    ADD COLUMN IF NOT EXISTS trace_context text,
    ALTER COLUMN aggregate_id DROP NOT NULL,
    ALTER COLUMN type DROP NOT NULL,
    ALTER COLUMN message_key DROP NOT NULL,
    ALTER COLUMN headers DROP NOT NULL,
    ALTER COLUMN body DROP NOT NULL;
ALTER TABLE blf_outbox ALTER COLUMN trace_context TYPE text USING trace_context::text;
