ALTER TABLE "obj_account" DROP CONSTRAINT IF EXISTS "ck_a_state";

ALTER TABLE "obj_account" ADD CONSTRAINT "ck_a_state" CHECK ("a_state" IN ('ACTIVE', 'DISABLED', 'LOCKED'));