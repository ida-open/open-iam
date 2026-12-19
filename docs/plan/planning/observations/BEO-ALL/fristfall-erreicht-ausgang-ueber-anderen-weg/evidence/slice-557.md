**Vorgang:** slice-557
**Fund:** Der Fall mit `LOCK TABLE` in `PolicyFristIntegrationTest` kann am abgelaufenen Budget vor der ersten
  Leseanweisung enden statt an `57014`; er bleibt dann grün und prüft die Klasse `57` nicht (Code-Review F-7). Lauf
  an der Verifikation: 0,71 s bei 500 ms Frist, passend zu `57014`. Weiter offen; ohne Datenbank hält
  `PostgresAbortedTransactionTest` beide Richtungen der Klasse `57`: `57014` schreibt fest, `57P01` bricht ab (V57 rot).
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-19-slice-557-review-code.md) F-7.
