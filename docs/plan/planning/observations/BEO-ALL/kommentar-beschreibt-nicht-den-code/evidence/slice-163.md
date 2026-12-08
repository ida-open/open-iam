**Vorgang:** slice-163
**Fund:** Das KDoc von `viaPort` und `setAvailable` sagte „Scheitert die Sicht, ist das keine Antwort des Ports“,
  während der Code eine Ausnahme von `view.find` als nicht auswertbar zählt und `SPEC-385` Nr. 6 eine nicht lesbare
  Datenhaltung `POLICY_UNAVAILABLE` nennt (Review F-1, behoben mit der Lesart in KDoc und §3). Der Satz „Die
  Transaktion der `UnitOfWork` liegt außerhalb“ behauptete eine Grenze ohne Fall (Verifikation V-1, behoben mit Fall).
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-1;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) V-1.
