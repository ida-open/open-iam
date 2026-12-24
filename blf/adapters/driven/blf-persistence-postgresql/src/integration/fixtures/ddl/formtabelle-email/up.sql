CREATE TABLE "pfv_5cf046f4c2662027" (
    "form" VARCHAR(128) NOT NULL,
    "id" UUID NOT NULL,
    "key_id" VARCHAR(64) NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "value_form" VARCHAR(128) NOT NULL,
    PRIMARY KEY ("tenant_id", "id", "value_form", "key_id"),
    CONSTRAINT "fk_pfv_5cf046f4c2662027_id" FOREIGN KEY ("tenant_id", "id") REFERENCES "obj_contract_object"("tenant_id", "id") ON DELETE RESTRICT
);

CREATE INDEX "ix_1531d38b4b890958" ON "pfv_5cf046f4c2662027" ("tenant_id", "key_id");