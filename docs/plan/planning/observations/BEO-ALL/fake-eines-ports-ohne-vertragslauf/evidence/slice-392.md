**Vorgang:** slice-392
**Fund:** Die ersten verlagerten Engine- und Prozessfälle liefen gegen eigene Fakes von `RelationStore`, `RecordStore`,
  `TenantRegistry`, `CounterStore` und `UnitOfWork` ohne Vertragslauf; `InMemoryRelations` ordnete UUIDs mit
  Vorzeichen (Review F-1, HIGH, behoben durch den Umzug in den Test-Task von `blf-testing` mit den Doubles, die
  `MemoryContracts` fährt).
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-392-review.md) F-1.
