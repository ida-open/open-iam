**Vorgang:** slice-528
**Fund:** Drei neue Fälle in `make e2e-embedded`: ohne eigene Datenbank `background-object-other` und
  `background-object-own` in `MutationRightsBackgroundPostgresTest`, dazu die Fallback-Probe mit `UPDATE_OBJECT` in
  `ProzessStandwahlPostgresTest` mit eigener Datenbank aus `ObjektFallbackFixture`. Auf `1e39a9aa5` dauerten sie
  1,564 s, 1,686 s und 4,157 s. `make e2e-embedded` dauerte 387,01 s. OFFEN_T3.
**Quelle:** [Plan](../../../../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) §6 Risiko 5 und §7.
