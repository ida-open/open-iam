**Vorgang:** slice-376
**Fund:** Code einer fremden Ausnahme übernommen: `TenantModelPolicy.attempt` behielt `POLICY_LIMIT_EXCEEDED` aus
  der Sicht statt `POLICY_UNAVAILABLE` nach `SPEC-382` Nr. 1 b) (Probe aus slice-330), `ModelRightsChangeGuard`
  ebenso nach `SPEC-388` Nr. 1 a); `attempt`, `checkedLoad`, `activeModel`, `ProcessKernel.step` und
  `ModelRightsChangeGuard.open` gaben einer Ladeabweisung oder `IllegalArgumentException` eines anderen Vertrags
  den Stand (Review F-1, Nachschau N-3, Nachverifikation NV-3). Behoben im Slice mit Fall und Mutation je Stelle;
  die Fangstellen außerhalb des Ladens trägt slice-531.
**Quelle:** [Review](../../../../../../reviews/2026-12-17-slice-376-review.md) F-1, N-3;
  [Verifikation](../../../../../../reviews/2026-12-17-slice-376-verifikation.md) NV-3.
