-- Eine Mutation: Rechtezaehler, Objekt, Outbox, zuletzt Audit-Kette (Reihenfolge nach SPEC-386 Nr. 6).
-- Variablen: exklusiv (0 geteilte Sperre auf den Zaehler, 1 Erhoehung), c_us (Rechenzeit je Auftrag,
-- als Pause des Clients vor dem Schreiben), messen (1 schreibt die Zeitpunkte), lauf, ohne_sperre.
\set oid random(1, 100000)
BEGIN;
\if :exklusiv
UPDATE rechtezaehler SET revision = revision + 1 WHERE tenant_id = '00000000-0000-0000-0000-000000000001';
\else
SELECT revision FROM rechtezaehler WHERE tenant_id = '00000000-0000-0000-0000-000000000001' FOR SHARE;
\endif
SELECT version AS v, attribute AS alt FROM objekt WHERE tenant_id = '00000000-0000-0000-0000-000000000001' AND id = :oid \gset obj_
\if :c_us > 0
\sleep :c_us us
\endif
UPDATE objekt SET version = version + 1, attribute = jsonb_set(attribute, '{attribut1}', to_jsonb(md5(random()::text))) WHERE tenant_id = '00000000-0000-0000-0000-000000000001' AND id = :oid AND version = :obj_v;
INSERT INTO outbox (tenant_id, nutzlast) VALUES ('00000000-0000-0000-0000-000000000001', jsonb_build_object('type', 'OBJECT_UPDATE', 'objectId', CAST(:oid AS bigint), 'version', CAST(:obj_v AS bigint) + 1));
\if :ohne_sperre
SELECT seq, prev, t0, t1 FROM kopf_lesen('00000000-0000-0000-0000-000000000001') \gset
\else
SELECT seq, prev, t0, t1 FROM kopf_sperren('00000000-0000-0000-0000-000000000001') \gset
\endif
INSERT INTO audit_event (tenant_id, sequence, inhalt, previous_hash, event_hash) SELECT '00000000-0000-0000-0000-000000000001', CAST(:seq AS bigint) + 1, c.inhalt, decode(:prev, 'hex'), sha256(convert_to(c.inhalt::text, 'UTF8') || decode(:prev, 'hex')) FROM (SELECT jsonb_build_object('tenantId', '00000000-0000-0000-0000-000000000001', 'auditId', gen_random_uuid(), 'actor', jsonb_build_object('issuer', 'https://issuer.example', 'principalId', 'principal-1'), 'action', 'OBJECT_UPDATE', 'objectRef', jsonb_build_object('kind', 'OBJECT', 'typeId', 'identity', 'id', CAST(:oid AS bigint), 'version', CAST(:obj_v AS bigint) + 1), 'occurredAt', clock_timestamp(), 'correlationId', gen_random_uuid(), 'outcome', 'EXECUTED') AS inhalt) c RETURNING encode(event_hash, 'hex') AS neu \gset
UPDATE kettenkopf SET sequence = CAST(:seq AS bigint) + 1, hash = decode(:neu, 'hex') WHERE tenant_id = '00000000-0000-0000-0000-000000000001' RETURNING extract(epoch FROM clock_timestamp()) AS t2 \gset
COMMIT;
\if :messen
INSERT INTO messung VALUES (:lauf, CAST(:t0 AS float8), CAST(:t1 AS float8), CAST(:t2 AS float8), extract(epoch FROM clock_timestamp()));
\endif
