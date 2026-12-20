**Vorgang:** slice-528
**Fund:** Drei neue Fälle in `make e2e-embedded`: ohne eigene Datenbank `background-object-other` und
  `background-object-own` in `MutationRightsBackgroundPostgresTest`, dazu die Fallback-Probe mit `UPDATE_OBJECT` in
  `ProzessStandwahlPostgresTest` mit eigener Datenbank aus `ObjektFallbackFixture`. Auf `078dcf3cc` dauerten sie
  1,642 s, 1,724 s und 3,120 s. `make e2e-embedded` dauerte 334,07 s, `make keycloak-e2e-embedded` 152,39 s.
  Zusammen sind das 486,46 s gegenüber der Schwelle von 1200 s (T3).
**Quelle:** [Plan](../../../../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) §6 Risiko 5 und §7.
