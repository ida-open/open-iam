ALTER TABLE "obj_foo_a" DROP CONSTRAINT IF EXISTS "obj_foo_a_a_bar_check";

ALTER TABLE "obj_foo_a" ADD CHECK ("a_bar" IN ('X', 'Y'));