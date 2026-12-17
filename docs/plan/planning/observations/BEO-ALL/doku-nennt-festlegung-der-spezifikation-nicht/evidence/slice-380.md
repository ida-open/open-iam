**Vorgang:** slice-380
**Fund:** `docs/user/regelpakete.md` nannte für `REPLACE_RELATION` „ohne Wirkung, wenn die neue besteht und die
  bisherige nicht“; den Wechsel auf dasselbe Ziel ohne Wirkung (SPEC-401 Nr. 1 d)) nannte sie nicht, obwohl der Code
  dort `NO_EFFECT` liefert (Nachschau N-5). Vorher nannte sie `CREATE_OBJECT` und `UPDATE_OBJECT` als verfügbar,
  ohne Handler in der Referenzkomposition (F-5). Beides behoben.
**Quelle:** [Review](../../../../../../reviews/2026-12-17-slice-380-review.md) F-5, Nachschau N-5.
