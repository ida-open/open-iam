**Vorgang:** slice-140
**Fund:** Das Szenario `BGW-SC-04` prüfte das Ruhen im gesperrten Mandanten für eine Arbeit statt je geführter Arbeit;
  die Mutation `RECALCULATION_CATCHUP` und `RULE_ACTIVATION` aus `resting` blieb grün (Review F-2, F-3, behoben mit
  `ownedWork` und je einem Einbau je Arbeit). Für `RecalculationJobPort` fehlten Fälle zu `NOT_INITIALIZED` und
  `TENANT_SUSPENDED` (F-9, behoben). Die Wahl der Art der Ausnahme bei `INITIALIZATION_STATE_INVALID` (`BlfException`,
  nicht `InitializationFailed`) hat keinen Fall; ein Double mit der anderen Art besteht (Verifikation V-6, weiter
  offen, Träger `slice-173`).
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-2, F-3, F-9;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) V-6.
