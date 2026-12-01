-- Wegwerf-Schema, ein Mandant. Bestand: 10000 Auftragsobjekte, 20 handelnde Identitaeten mit je 100 Zuweisungen,
-- 500 Gruppen mit je einem Verantwortlichen, 100 Rollen. Jedes Auftragsobjekt ist Mitglied von 50 Gruppen.
\set ON_ERROR_STOP on
\set m '''00000000-0000-0000-0000-000000000001'''

CREATE TABLE mandant (tenant_id uuid PRIMARY KEY, status text NOT NULL);
CREATE TABLE rechtezaehler (tenant_id uuid PRIMARY KEY, revision bigint NOT NULL);
CREATE TABLE objekt (
  tenant_id uuid NOT NULL, id bigint NOT NULL, typ text NOT NULL, version bigint NOT NULL, attribute jsonb NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE TABLE relation (
  tenant_id uuid NOT NULL, id bigint NOT NULL, typ text NOT NULL, quelle bigint NOT NULL, ziel bigint NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE INDEX relation_quelle ON relation (tenant_id, quelle, typ, id);
CREATE TABLE principal_identitaet (tenant_id uuid NOT NULL, principal text NOT NULL, identity_id bigint NOT NULL,
  PRIMARY KEY (tenant_id, principal));
CREATE TABLE auftrag (
  tenant_id uuid NOT NULL, job_id bigint NOT NULL, object_id bigint NOT NULL, rule_version text NOT NULL,
  cause_id bigint NOT NULL, cause_version bigint NOT NULL, causes text NOT NULL, status text NOT NULL,
  attempts int NOT NULL, next_run_at timestamptz NOT NULL, lease_version bigint NOT NULL, lease_until timestamptz,
  PRIMARY KEY (tenant_id, job_id));
CREATE INDEX auftrag_faellig ON auftrag (tenant_id, job_id) WHERE status = 'PENDING';
CREATE TABLE offene_ursache (
  tenant_id uuid NOT NULL, change_id bigint NOT NULL, object_id bigint NOT NULL, attribute_id text NOT NULL,
  causes text NOT NULL, jobs bigint[] NOT NULL, PRIMARY KEY (tenant_id, change_id));
CREATE INDEX offene_ursache_objekt ON offene_ursache (tenant_id, object_id);
CREATE TABLE vermerk (tenant_id uuid NOT NULL, object_id bigint NOT NULL, attribute_id text NOT NULL,
  PRIMARY KEY (tenant_id, object_id, attribute_id));
CREATE TABLE outbox (
  id bigserial PRIMARY KEY, tenant_id uuid NOT NULL, event_id uuid NOT NULL, job_id bigint NOT NULL,
  nutzlast text NOT NULL, causes text NOT NULL, erstellt timestamptz NOT NULL DEFAULT now());
CREATE TABLE kettenkopf (tenant_id uuid PRIMARY KEY, sequence bigint NOT NULL, hash bytea NOT NULL);
CREATE TABLE audit_event (
  tenant_id uuid NOT NULL, sequence bigint NOT NULL, job_id bigint NOT NULL, inhalt text NOT NULL,
  previous_hash bytea NOT NULL, event_hash bytea NOT NULL, PRIMARY KEY (tenant_id, sequence));

-- Steuerung und Messwerte; kein Teil des nachgebildeten Auftrags.
CREATE TABLE lauf (id int PRIMARY KEY, worker int NOT NULL, relevant boolean NOT NULL, k int NOT NULL,
  cpu_us int NOT NULL, n int NOT NULL, vk int NOT NULL, nebensperre boolean NOT NULL,
  innen_us int NOT NULL, form text NOT NULL, buendel int NOT NULL, faeden int NOT NULL);
CREATE TABLE fertig (lauf int NOT NULL, worker int NOT NULL, fehler int NOT NULL, konflikte int NOT NULL,
  unsichtbar int NOT NULL,
  PRIMARY KEY (lauf, worker));
-- Zeiten in Mikrosekunden; start_us und ende_us seit Epoche.
CREATE UNLOGGED TABLE messung (
  lauf int NOT NULL, worker int NOT NULL, job_id bigint NOT NULL, start_us bigint, ende_us bigint,
  uebernahme int, uebernahme_commit int, aussen int, aussen_cpu int, schreib int, schreib_zaehlerwarten int,
  schreib_ab_zaehler int, pruefung int, kopf_warten int, seriell int, schreib_commit int, abschluss int,
  abschluss_commit int, neben_zaehlerwarten int);

INSERT INTO mandant VALUES (:m, 'ACTIVE');
INSERT INTO rechtezaehler VALUES (:m, 0);

CREATE TABLE objekt_vorlage AS
SELECT :m::uuid AS tenant_id, i::bigint AS id, 'identity'::text AS typ, 1::bigint AS version,
       jsonb_build_object('name', 'identity-' || i, 'abteilung', 'a' || (i % 40), 'status', 'ACTIVE') AS attribute
FROM (SELECT generate_series(1, 10000) UNION ALL SELECT generate_series(20001, 20020)) g(i);
INSERT INTO objekt_vorlage
SELECT :m, 30000 + i, 'gruppe', 1, jsonb_build_object('stufe', (i * 37) % 11, 'name', 'gruppe-' || i)
FROM generate_series(1, 500) i;
INSERT INTO objekt_vorlage
SELECT :m, 40000 + i, 'rolle', 1, jsonb_build_object('permission', CASE WHEN i % 5 = 0 THEN 'x.read' ELSE 'x.edit' END)
FROM generate_series(1, 100) i;
INSERT INTO objekt SELECT * FROM objekt_vorlage;

INSERT INTO relation
SELECT :m, i * 100 + j, 'memberOf', i, 30001 + ((i * 7 + j * 11) % 500)
FROM generate_series(1, 10000) i, generate_series(0, 49) j;
INSERT INTO relation
SELECT :m, 2000000 + g, 'owner', 30000 + g, 20001 + (g % 20) FROM generate_series(1, 500) g;
INSERT INTO relation
SELECT :m, 3000000 + p * 1000 + z, 'zuweisung', 20000 + p, 40001 + ((p + z) % 100)
FROM generate_series(1, 20) p, generate_series(0, 99) z;
INSERT INTO relation
SELECT :m, 4000000 + p, 'vorgemerkt', 20000 + p, 40001 + p FROM generate_series(1, 20) p;
INSERT INTO principal_identitaet SELECT :m, 'p-' || p, 20000 + p FROM generate_series(1, 20) p;

INSERT INTO kettenkopf VALUES (:m, 0, sha256(convert_to(:m, 'UTF8')));
VACUUM ANALYZE;
