**Vorgang:** slice-571 (nach dem Merge)
**Fund:** `make gates` war im Arbeitsbaum des Slice grün und endete nach dem Merge auf `main` mit `fremde-kennung` aus
  `make coverage-check`, erst für `JdbcAuditAppendAccess`, im nächsten Lauf für `PostgresCounterStore`. Stempel und
  Messdateien entstanden danach mit frischer Übersetzung neu (`6f62bf7f0`).
**Quelle:** Läufe von `make gates` auf `main` am 2026-12-22, festgehalten bei der Closure von slice-075.
