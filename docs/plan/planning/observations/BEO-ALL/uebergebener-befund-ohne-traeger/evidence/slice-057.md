**Vorgang:** slice-057
**Fund:** Der Plan führte den Rest der Instanzsperre (Schrittausführung, `enqueueCancellation`, `ProcessDispatch`)
  als „vom Planner in slice-543 aufzunehmen“; slice-543 nannte ihn nicht, und mit der Auflösung von R-15 stand die
  Abweichung von `SPEC-454` Nr. 11 in keinem Carveout und keinem Slice. Geschlossen: `enqueueCancellation` sperrt im
  Slice, slice-543 §1 und DoD tragen den Rest wörtlich, CO-008 nennt ihn.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-057-code-review.md) F-3 ·
  [Nachschau](../../../../../../reviews/2026-12-17-slice-057-code-review-2.md), Ausgang zu F-3.
