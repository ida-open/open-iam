**Vorgang:** slice-217
**Fund:** Die Reihenfolge der Auflösung (vor `READY`, vor der Berechtigung) hatte einen Fall an `request` und
  `decide`, nicht an `read` und `execute` (Review F-3, behoben mit je einer Verletzung je Operation); im
  Verwaltungskontext ohne `tenantId` ist das Double lockerer als `SPEC-346` Nr. 3 e), ohne Fall und Vermerk
  (Verifikation F-4, Träger `slice-216` Punkt 8, `G-217-4`).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-217-review.md) F-3;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-217-verifikation.md) F-4.
