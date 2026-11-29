CREATE TABLE "iam_a_ref" (
    "code" VARCHAR(16) NOT NULL,
    "id" UUID NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    PRIMARY KEY ("tenant_id", "id"),
    CONSTRAINT "fk_iam_a_ref_code" FOREIGN KEY ("tenant_id", "code") REFERENCES "iam_z_target"("tenant_id", "code")
);

CREATE UNIQUE INDEX "ux_iam_z_target_code" ON "iam_z_target" ("tenant_id", "code");