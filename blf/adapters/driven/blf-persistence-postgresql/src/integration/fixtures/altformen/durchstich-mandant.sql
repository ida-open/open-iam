-- Altform der Tabelle blf_tenant mit Textfeldern und der SQL-Array-Spalte recorded_destroyed_keys, wie sie eine
-- bestehende Installation der Referenzanwendung traegt. Jeder Abschnitt gleicht Byte fuer Byte einem Abschnitt von
-- referenzanwendung/src/main/resources/schema/durchstich.sql; DurchstichAltformTest der Referenzanwendung haelt das.
-- Abschnitt aus durchstich.sql
CREATE TABLE IF NOT EXISTS blf_tenant (
    tenant_id text PRIMARY KEY,
    state     text   NOT NULL,
    version   bigint NOT NULL
);
-- Abschnitt aus durchstich.sql
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS locks text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS since text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS deletion_due_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS erasure_started_at text;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS key_destruction_pending boolean;
ALTER TABLE blf_tenant ADD COLUMN IF NOT EXISTS recorded_destroyed_keys text[];
