**Vorgang:** slice-444
**Fund:** Die neue negative Festlegung von `SPEC-462` Nr. 1 a) (keine Prüfung der Rückkehrziele beim Laden) prüfte
  allein ein Fall auf `RuleChecker`, nicht über den Katalog; nachgezogen mit einem Fall über den Katalog. Ohne Fall
  bleiben „kein Ereignis“ bei `DENY` in `DefaultAuthorizationStep` (nur am Testdouble) und der Auslöser „gefundene
  Aufzeichnung“ der Grenze der Sperrwechsel (strukturell an derselben `catch`-Stelle).
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-444-spec.md) F-2,
  [Code-Review](../../../../../../reviews/2026-12-18-slice-444-code.md) F-5,
  [Nachschau](../../../../../../reviews/2026-12-18-slice-444-nachschau.md) F-3.
