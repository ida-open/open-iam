**Vorgang:** slice-329
**Fund:** Die Mutationen R07 und R09 an `RoleOwnerPrincipal.read` (Fangen der Ausnahme entfernt bzw. andere Ausnahme)
  sind nach `SPEC-308` Nr. 1 b) äquivalent. Der einzige Aufrufer `RoleResponsibilities` bildet `null` auf
  `POLICY_UNAVAILABLE` ab; ein Wurf erreichte ihn als `IllegalArgumentException`. Erreichbar nur mit einem
  gespeicherten Eintrag in `owners`, den die Prüfung beim Schreiben nicht zuließe (H-2, INFO). Träger: slice-333.
**Quelle:** [zweite Verifikation](../../../../../../reviews/2026-12-11-slice-329-verifikation-r2.md) H-2, A-5.
