CREATE TABLE "pfv_1eac591393b67cac" (
    "form" VARCHAR(128) NOT NULL,
    "id" UUID NOT NULL,
    "key_id" VARCHAR(64) NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "value_form" VARCHAR(128) NOT NULL,
    PRIMARY KEY ("tenant_id", "id", "value_form", "key_id"),
    CONSTRAINT "fk_pfv_1eac591393b67cac_id" FOREIGN KEY ("tenant_id", "id") REFERENCES "obj_contract_object"("tenant_id", "id") ON DELETE RESTRICT
);

CREATE INDEX "ix_b0845434c8ae103c" ON "pfv_1eac591393b67cac" ("tenant_id", "key_id");