**Vorgang:** slice-162
**Fund:** Die KDoc von `PolicyQueryTypesTest` sagte, die Typen „tragen die Felder und Namen der Spezifikation“, die
  Tests lasen zwei Codes (F-9, behoben: sie lesen `declaredFields`). Die Prüfung der beiden Codes über
  `ErrorCode.valueOf(x).name` ist erfüllt, sobald die Konstante besteht (V-3, INFO, die KDoc nennt es ehrlich).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-162.md) F-9;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-162-verifikation.md) V-3.
