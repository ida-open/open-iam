CREATE TABLE "iam_y_new" (
    "id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "id")
);

CREATE TABLE "iam_b_new" (
    "id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "y_id" UUID NOT NULL,
    PRIMARY KEY ("tenant_id", "id"),
    CONSTRAINT "fk_iam_b_new_y" FOREIGN KEY ("tenant_id", "y_id") REFERENCES "iam_y_new"("tenant_id", "id")
);

CREATE TABLE "obj_badge" (
    "a_serial" VARCHAR(32) NOT NULL,
    "id" UUID NOT NULL,
    "schema_version" TEXT NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "version" BIGINT NOT NULL,
    PRIMARY KEY ("tenant_id", "id")
);

CREATE UNIQUE INDEX "ux_cd42cd934a094bbd" ON "obj_badge" ("tenant_id", "a_serial");

CREATE TABLE "rel_holds" (
    "relation_id" UUID NOT NULL,
    "source_id" UUID NOT NULL,
    "target_id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "version" BIGINT,
    PRIMARY KEY ("tenant_id", "relation_id"),
    CONSTRAINT "fk_rel_holds_source" FOREIGN KEY ("tenant_id", "source_id") REFERENCES "obj_account"("tenant_id", "id"),
    CONSTRAINT "fk_rel_holds_target" FOREIGN KEY ("tenant_id", "target_id") REFERENCES "obj_badge"("tenant_id", "id")
);

CREATE INDEX "ix_3b3e1a278103893c" ON "rel_holds" ("tenant_id", "target_id");

CREATE UNIQUE INDEX "ux_97ab2650707818d1" ON "rel_holds" ("tenant_id", "source_id");

ALTER TABLE "iam_a_ref" ADD COLUMN "other_id" UUID;

ALTER TABLE "obj_account" ALTER COLUMN "a_name" TYPE VARCHAR(128);

ALTER TABLE "obj_account" ADD COLUMN "a_x_active" BOOLEAN;

ALTER TABLE "obj_account" ADD COLUMN "a_x_amount" DECIMAL(10,2);

ALTER TABLE "obj_account" ADD COLUMN "a_x_birth" DATE;

ALTER TABLE "obj_account" ADD COLUMN "a_x_code" VARCHAR(32);

ALTER TABLE "obj_account" ADD COLUMN "a_x_count" BIGINT;

ALTER TABLE "obj_account" ADD COLUMN "a_x_note" TEXT;

ALTER TABLE "obj_account" ADD COLUMN "a_x_ref" UUID;

ALTER TABLE "obj_account" ADD COLUMN "a_x_since" TIMESTAMP WITH TIME ZONE;

ALTER TABLE "obj_account" ADD COLUMN "a_x_tags" JSONB;

ALTER TABLE "iam_a_ref" ADD CONSTRAINT "fk_iam_a_ref_other" FOREIGN KEY ("tenant_id", "other_id") REFERENCES "iam_z_target"("tenant_id", "id");

ALTER TABLE "obj_account" DROP CONSTRAINT "ck_a_state";

ALTER TABLE "obj_account" ADD CONSTRAINT "ck_a_state" CHECK (a_state IN ('ACTIVE', 'DISABLED', 'LOCKED'));

CREATE INDEX "ix_845a56b998c785c6" ON "obj_account" ("tenant_id", "a_name");

CREATE INDEX "ix_8c3b86b1cf60889e" ON "obj_account" ("tenant_id", "a_birth");

CREATE UNIQUE INDEX "ux_57fd49c1101d0fc9" ON "obj_account" ("tenant_id", "a_x_code");

DROP INDEX "ux_845a56b998c785c6";