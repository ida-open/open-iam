**Vorgang:** slice-162
**Fund:** Die sechs Lücken des Plans standen vor dem Bau ohne Festlegung; der Port-Typ nahm `model` als nicht nullbar,
  wo `SPEC-387` Nr. 9 f) „fehlt“ sagt (F-10). Der Architect schloss sie in `77054a12`; offen blieb, ob eine Regel
  einen leeren Weg haben kann (F-16, `MatchedRule.path`), Träger `slice-177` (§1).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-162.md) F-10, F-16, F-17;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-162-verifikation.md) (Nr. 9 und Nr. 10 gegen den Port
  gelesen).
