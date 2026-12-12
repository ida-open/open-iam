-- Altform der Objekt- und Relationstabellen identity, role und account mit den Relationen role_assignment, account_of
-- und identity_responsible, wie sie eine bestehende Installation der Referenzanwendung traegt. Jeder Abschnitt gleicht
-- Byte fuer Byte einem Abschnitt von referenzanwendung/src/main/resources/schema/durchstich.sql;
-- DurchstichAltformTest der Referenzanwendung haelt das. Die Ergaenzung am Ende ist die Herkunftsspalte der Historie,
-- die der Durchstich aus legacy-history-provenance.yaml migriert; sie hat keinen Abschnitt in durchstich.sql.
-- Abschnitt aus durchstich.sql
CREATE TABLE IF NOT EXISTS obj_identity (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    x_given_name  text,
    x_family_name text,
    x_email       text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_identity_history (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    x_given_name  text,
    x_family_name text,
    x_email       text,
    PRIMARY KEY (tenant_id, id, version)
);

-- Abschnitt aus durchstich.sql
CREATE TABLE IF NOT EXISTS obj_role (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    name        text,
    permissions text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_role_history (
    tenant_id   text   NOT NULL,
    id          uuid   NOT NULL,
    schema_version  text   NOT NULL,
    version     bigint NOT NULL,
    name        text,
    permissions text,
    PRIMARY KEY (tenant_id, id, version)
);

CREATE TABLE IF NOT EXISTS rel_role_assignment (
    tenant_id   text   NOT NULL,
    relation_id uuid   NOT NULL,
    source_id   uuid   NOT NULL,
    target_id   uuid   NOT NULL,
    version     bigint NOT NULL,
    PRIMARY KEY (tenant_id, relation_id),
    CONSTRAINT fk_rel_role_assignment_source FOREIGN KEY (tenant_id, source_id) REFERENCES obj_role (tenant_id, id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_rel_role_assignment_target FOREIGN KEY (tenant_id, target_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT
);
CREATE INDEX IF NOT EXISTS rel_role_assignment_source ON rel_role_assignment (tenant_id, source_id);
CREATE INDEX IF NOT EXISTS rel_role_assignment_target ON rel_role_assignment (tenant_id, target_id);

-- Konto einer Identitaet in einem Ziel (SPEC-253 Nr. 10 b)); die Relation account_of fuehrt es zur Identitaet.
CREATE TABLE IF NOT EXISTS obj_account (
    tenant_id       text    NOT NULL,
    id              uuid    NOT NULL,
    schema_version   text   NOT NULL,
    version         bigint  NOT NULL,
    target_id       text,
    external_id     text,
    state           text,
    service_account boolean,
    stable_id       text,
    PRIMARY KEY (tenant_id, id)
);

CREATE TABLE IF NOT EXISTS obj_account_history (
    tenant_id       text    NOT NULL,
    id              uuid    NOT NULL,
    schema_version   text   NOT NULL,
    version         bigint  NOT NULL,
    target_id       text,
    external_id     text,
    state           text,
    service_account boolean,
    stable_id       text,
    PRIMARY KEY (tenant_id, id, version)
);

CREATE TABLE IF NOT EXISTS rel_account_of (
    tenant_id   text   NOT NULL,
    relation_id uuid   NOT NULL,
    source_id   uuid   NOT NULL,
    target_id   uuid   NOT NULL,
    version     bigint NOT NULL,
    PRIMARY KEY (tenant_id, relation_id),
    CONSTRAINT fk_rel_account_of_source FOREIGN KEY (tenant_id, source_id) REFERENCES obj_account (tenant_id, id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_rel_account_of_target FOREIGN KEY (tenant_id, target_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT
);
-- max 1: eindeutig auf [tenant_id, source_id]; Name ux_ + 16 Hexziffern SHA-256('<Tabelle>.source_id'), SPEC-256 Nr. 4
CREATE UNIQUE INDEX IF NOT EXISTS ux_f97aae2865bc20f4 ON rel_account_of (tenant_id, source_id);
CREATE INDEX IF NOT EXISTS rel_account_of_target ON rel_account_of (tenant_id, target_id);

-- Verantwortliche einer Dienstidentitaet (SPEC-253 Nr. 10 d)): Quelle die Dienstidentitaet, Ziel die verantwortliche Identitaet.
CREATE TABLE IF NOT EXISTS rel_identity_responsible (
    tenant_id   text   NOT NULL,
    relation_id uuid   NOT NULL,
    source_id   uuid   NOT NULL,
    target_id   uuid   NOT NULL,
    version     bigint NOT NULL,
    PRIMARY KEY (tenant_id, relation_id),
    CONSTRAINT fk_rel_identity_responsible_source FOREIGN KEY (tenant_id, source_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_rel_identity_responsible_target FOREIGN KEY (tenant_id, target_id) REFERENCES obj_identity (tenant_id, id)
        ON DELETE RESTRICT
);
-- max 1: eindeutig auf [tenant_id, source_id]; Name ux_ + 16 Hexziffern SHA-256('<Tabelle>.source_id'), SPEC-256 Nr. 4
CREATE UNIQUE INDEX IF NOT EXISTS ux_773732f5fbf94168 ON rel_identity_responsible (tenant_id, source_id);
CREATE INDEX IF NOT EXISTS rel_identity_responsible_target ON rel_identity_responsible (tenant_id, target_id);

-- Prozess und Zuweisung: das gelesene Attribut der Regel, das Genehmigungskennzeichen der Rolle (SPEC-253 Nr. 10 a)),
-- Kennungen der Governance (SPEC-314 Nr. 4 b)) und Felder von DRIFT_REPORTED (SPEC-123 g)) im Audit.
ALTER TABLE obj_identity ADD COLUMN IF NOT EXISTS x_department text;
ALTER TABLE obj_identity_history ADD COLUMN IF NOT EXISTS x_department text;
ALTER TABLE obj_role ADD COLUMN IF NOT EXISTS approval_required boolean;
ALTER TABLE obj_role_history ADD COLUMN IF NOT EXISTS approval_required boolean;
-- Ergaenzung
ALTER TABLE obj_account_history ADD COLUMN IF NOT EXISTS provenance jsonb;
ALTER TABLE obj_identity_history ADD COLUMN IF NOT EXISTS provenance jsonb;
ALTER TABLE obj_role_history ADD COLUMN IF NOT EXISTS provenance jsonb;
