**Vorgang:** slice-381
**Fund:** Ein neuer Fall in `ProzessRechtePostgresTest` ohne eigene Datenbank (1,0 s; Klasse 6 Fälle in 14,9 s). Auf
  `055dc8028` dauerten `make e2e-embedded` 311 s (180 Fälle, `durchstichTest` 255 s) und
  `make keycloak-e2e-embedded` 164 s, zusammen 475 s gegen 1200 s aus T3. Der Plan nannte die Dauer in §6 als zu
  messen; die Closure maß sie.
**Quelle:** Plan slice-381 §6 und §7 (E2E an der Closure).
