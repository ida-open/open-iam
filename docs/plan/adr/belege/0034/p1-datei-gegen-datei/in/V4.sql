CREATE TABLE "obj_tag" (
    "id" UUID NOT NULL,
    "a_state" TEXT,
    PRIMARY KEY ("id"),
    CONSTRAINT "ck_a_state" CHECK (a_state IN ('A', 'B'))
);

ALTER TABLE "obj_device" ADD COLUMN "a_mode" TEXT;

ALTER TABLE "obj_device" ADD CONSTRAINT "ck_a_mode" CHECK (a_mode IN ('AUTO', 'MANUAL'));