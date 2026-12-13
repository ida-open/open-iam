**Vorgang:** slice-390
**Fund:** `durchstich.sh` und `durchstich-keycloak.sh` nannten als Exit den von `gradle.sh`, während ein scheiterndes
  `e2e-lauf.sh ende` mit 2 endet; `e2e-lauf.sh` nannte `artifactDigest` den „sha256 des Hashes“, geschrieben wird der
  Hash selbst mit Präfix `sha256:` (Review F-5). Geschlossen in der Nachschau.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-390-review.md) F-5.
