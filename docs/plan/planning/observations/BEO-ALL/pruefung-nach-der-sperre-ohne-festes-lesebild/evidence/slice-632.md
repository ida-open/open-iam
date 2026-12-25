**Vorgang:** slice-632
**Fund:** `PostgresValueFormUpgrade` prüfte laufende Prozesse nach `ACCESS EXCLUSIVE`, ohne die Isolationsstufe zu
  setzen. In der Probe zählte die Prüfung unter `repeatable read` 0 statt 1 (F-1, P-1). Im Slice behoben: Der Lauf setzt
  `READ COMMITTED`, B8 fährt mit der anderen Vorgabe und wird ohne die Zeile rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-24-slice-632-review.md) F-1.
