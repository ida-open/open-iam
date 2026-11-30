-- Wegwerf-Schema. Ein Mandant; Kettenwurzel nach SPEC-249 (SHA-256 der Mandantenkennung).
\set ON_ERROR_STOP on

CREATE TABLE objekt (
  tenant_id uuid NOT NULL, id bigint NOT NULL, version bigint NOT NULL, attribute jsonb NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE TABLE rechtezaehler (tenant_id uuid PRIMARY KEY, revision bigint NOT NULL);
CREATE TABLE kettenkopf (tenant_id uuid PRIMARY KEY, sequence bigint NOT NULL, hash bytea NOT NULL);
CREATE TABLE audit_event (
  tenant_id uuid NOT NULL, sequence bigint NOT NULL, inhalt jsonb NOT NULL,
  previous_hash bytea NOT NULL, event_hash bytea NOT NULL, PRIMARY KEY (tenant_id, sequence));
CREATE TABLE outbox (
  id bigserial PRIMARY KEY, tenant_id uuid NOT NULL, nutzlast jsonb NOT NULL,
  erstellt timestamptz NOT NULL DEFAULT now());
-- Messwerte in Sekunden seit Epoche: Sperre angefragt, erhalten, vor Commit, nach Commit.
CREATE UNLOGGED TABLE messung (lauf int NOT NULL, t0 float8, t1 float8, t2 float8, t3 float8);

INSERT INTO objekt
SELECT '00000000-0000-0000-0000-000000000001', n, 1,
       (SELECT jsonb_object_agg('attribut' || a, md5(n::text || ':' || a)) FROM generate_series(1, 10) a)
FROM generate_series(1, 100000) n;
INSERT INTO rechtezaehler VALUES ('00000000-0000-0000-0000-000000000001', 0);
INSERT INTO kettenkopf VALUES ('00000000-0000-0000-0000-000000000001', 0,
  sha256(convert_to('00000000-0000-0000-0000-000000000001', 'UTF8')));

-- Sperrt den Kettenkopf bis zum Commit und misst die Wartezeit am Server.
CREATE FUNCTION kopf_sperren(mandant uuid, OUT seq bigint, OUT prev text, OUT t0 float8, OUT t1 float8)
LANGUAGE plpgsql AS $$
BEGIN
  t0 := extract(epoch FROM clock_timestamp());
  SELECT k.sequence, encode(k.hash, 'hex') INTO seq, prev
    FROM kettenkopf k WHERE k.tenant_id = mandant FOR UPDATE;
  t1 := extract(epoch FROM clock_timestamp());
END $$;

-- Nur fuer die Gegenprobe: liest den Kopf ohne Sperre.
CREATE FUNCTION kopf_lesen(mandant uuid, OUT seq bigint, OUT prev text, OUT t0 float8, OUT t1 float8)
LANGUAGE sql AS $$
  SELECT sequence, encode(hash, 'hex'), 0::float8, 0::float8 FROM kettenkopf WHERE tenant_id = mandant;
$$;

VACUUM ANALYZE;
