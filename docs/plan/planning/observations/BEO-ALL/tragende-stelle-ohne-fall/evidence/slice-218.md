**Vorgang:** slice-218
**Fund:** Die Berechtigung vor `UNAVAILABLE` in `doUpdate` hielt kein Fall allein (`precedes` prüfte nur ein `create`
  ohne Recht, Review F-8); behoben mit `update ohne Recht` in `precedes`. Offen geblieben: Die Schlüsselsätze je
  Mandant (`SPEC-236` Nr. 1) trägt kein Fall, ein Double mit gemeinsamem Schlüsselsatz besteht alle Fälle (Mutation M6,
  Verifikation V-6, INFO).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-218-review.md) F-8;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-218-verifikation.md) V-6.
