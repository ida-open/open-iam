ALTER TABLE "obj_account" DROP CONSTRAINT IF EXISTS "obj_account_a_state_check";

ALTER TABLE "obj_account" ADD CHECK ("a_state" IN ('ACTIVE', 'DISABLED', 'LOCKED'));