**Vorgang:** slice-183
**Fund:** `docs/user/eigenen-adapter-schreiben.md` nannte nicht, was die Pflichtfälle jetzt verlangen (mehr als ein
  Treffer ohne `failure`, `position` ab 1, `SOURCE_UNAVAILABLE`, `KEPT` mit `RETRYABLE`, „alle“ mit leerer
  Begründung); der Satz „mehr als ein Treffer ist `MATCH_AMBIGUOUS`“ las sich als Fehler des Adapters (Review F-1).
  Behoben in `2943efc9` vor der Verifikation.
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-183.md) F-1.
