**Vorgang:** slice-177
**Fund:** `SPEC-387` Nr. 7 a) verweist für die Listen auf `SPEC-288`, ohne `SCHEMA_VALIDATION_FAILED` für `limit`
  unter 1 oder über der Grenze zu wiederholen; `PolicyQueryListCases.kt` prüft sie (`limit` 0, -1, `maxLimit + 1`) und
  liest den Verweis als Übernahme (Review F-13, INFO). Der Plan führte Lücke 10 unter „kein Szenario liest sie“,
  `PQP-SC-26` und `-33` lesen sie (Verifikation F-5, INFO).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-177.md) F-13;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-177-verifikation.md) F-5.
