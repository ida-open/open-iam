**Vorgang:** slice-163
**Fund:** Das KDoc von `viaPort` und `setAvailable` sagte „Scheitert die Sicht, ist das keine Antwort des Ports“,
  während der Code eine Ausnahme von `view.find` als nicht auswertbar zählt und `SPEC-385` Nr. 6 eine nicht lesbare
  Datenhaltung `POLICY_UNAVAILABLE` nennt (Review F-1, behoben mit der Lesart in KDoc und §3). Der Satz „Die
  Transaktion der `UnitOfWork` liegt außerhalb“ behauptete eine Grenze ohne Fall (Verifikation V-1, behoben mit Fall).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-163-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-163-verifikation.md) V-1.
