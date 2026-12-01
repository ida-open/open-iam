-- Wegwerf-Schema, ein Mandant. Leer bis auf Mandant, Rechtezaehler und Kettenkopf: den Bestand legt der Lader ueber
-- die Ports an.
\set ON_ERROR_STOP on
\set m '''00000000-0000-0000-0000-000000000001'''

CREATE EXTENSION pg_prewarm;

CREATE TABLE mandant (tenant_id uuid PRIMARY KEY, status text NOT NULL);
CREATE TABLE rechtezaehler (tenant_id uuid PRIMARY KEY, revision bigint NOT NULL);
CREATE TABLE befehl (tenant_id uuid NOT NULL, command_id uuid NOT NULL, PRIMARY KEY (tenant_id, command_id));
CREATE TABLE objekt (
  tenant_id uuid NOT NULL, id bigint NOT NULL, typ text NOT NULL, version bigint NOT NULL, attribute jsonb NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE INDEX objekt_typ ON objekt (tenant_id, typ, id);
CREATE TABLE objekt_historie (
  tenant_id uuid NOT NULL, id bigint NOT NULL, version bigint NOT NULL, attribute jsonb NOT NULL,
  PRIMARY KEY (tenant_id, id, version));
CREATE TABLE relation (
  tenant_id uuid NOT NULL, id bigserial, typ text NOT NULL, quelle bigint NOT NULL, ziel bigint NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE INDEX relation_quelle ON relation (tenant_id, quelle, typ, ziel);
CREATE INDEX relation_ziel ON relation (tenant_id, ziel, typ, quelle);
CREATE TABLE principal_identitaet (tenant_id uuid NOT NULL, principal text NOT NULL, identity_id bigint NOT NULL,
  PRIMARY KEY (tenant_id, principal));
CREATE TABLE neuberechnung (tenant_id uuid NOT NULL, id bigserial, object_id bigint NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE TABLE offene_ursache (
  tenant_id uuid NOT NULL, id bigserial, object_id bigint NOT NULL, attribut text NOT NULL, urheber text NOT NULL,
  PRIMARY KEY (tenant_id, id));
CREATE INDEX offene_ursache_objekt ON offene_ursache (tenant_id, object_id);
CREATE TABLE provisionierung (
  tenant_id uuid NOT NULL, id bigserial, identity_id bigint NOT NULL, object_id bigint NOT NULL, status text NOT NULL,
  erstellt timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (tenant_id, id));
CREATE TABLE outbox (
  id bigserial PRIMARY KEY, tenant_id uuid NOT NULL, event_id uuid NOT NULL, nutzlast text NOT NULL,
  urheber text NOT NULL, erstellt timestamptz NOT NULL DEFAULT now());
CREATE TABLE kettenkopf (tenant_id uuid PRIMARY KEY, sequence bigint NOT NULL, hash bytea NOT NULL);
CREATE TABLE audit_event (
  tenant_id uuid NOT NULL, sequence bigint NOT NULL, inhalt text NOT NULL, previous_hash bytea NOT NULL,
  event_hash bytea NOT NULL, PRIMARY KEY (tenant_id, sequence));

INSERT INTO mandant VALUES (:m, 'ACTIVE');
INSERT INTO rechtezaehler VALUES (:m, 0);
INSERT INTO kettenkopf VALUES (:m, 0, sha256(convert_to(:m, 'UTF8')));
