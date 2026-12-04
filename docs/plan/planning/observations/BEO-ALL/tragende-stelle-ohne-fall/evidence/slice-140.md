**Vorgang:** slice-140
**Fund:** Das Szenario `BGW-SC-04` prüfte das Ruhen im gesperrten Mandanten für eine Arbeit statt je geführter Arbeit;
  die Mutation `RECALCULATION_CATCHUP` und `RULE_ACTIVATION` aus `resting` blieb grün (Review F-2, F-3, behoben mit
  `ownedWork` und je einem Einbau je Arbeit). Für `RecalculationJobPort` fehlten Fälle zu `NOT_INITIALIZED` und
  `TENANT_SUSPENDED` (F-9, behoben). Die Wahl der Art der Ausnahme bei `INITIALIZATION_STATE_INVALID` (`BlfException`,
  nicht `InitializationFailed`) hat keinen Fall; ein Double mit der anderen Art besteht (Verifikation V-6, weiter
  offen, Träger `slice-173`).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-140-review.md) F-2, F-3, F-9;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-140-verifikation.md) V-6.
