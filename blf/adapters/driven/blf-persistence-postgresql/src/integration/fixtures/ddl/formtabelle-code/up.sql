CREATE TABLE "pfv_f1a6d5bd07066fc7" (
    "form" VARCHAR(128) NOT NULL,
    "id" UUID NOT NULL,
    "key_id" VARCHAR(64) NOT NULL,
    "tenant_id" VARCHAR(64) NOT NULL,
    "value_form" VARCHAR(128) NOT NULL,
    PRIMARY KEY ("tenant_id", "id", "value_form", "key_id"),
    CONSTRAINT "fk_pfv_f1a6d5bd07066fc7_id" FOREIGN KEY ("tenant_id", "id") REFERENCES "obj_contract_other_object"("tenant_id", "id") ON DELETE RESTRICT
);

CREATE INDEX "ix_b2480f4bf241d59c" ON "pfv_f1a6d5bd07066fc7" ("tenant_id", "key_id");