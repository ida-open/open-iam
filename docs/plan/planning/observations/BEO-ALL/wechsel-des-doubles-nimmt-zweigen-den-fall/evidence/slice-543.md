**Vorgang:** slice-543
**Fund:** Die Fixture von `ProcessKernelTest` bekam Kandidaten-Handler und Ports der Standwahl; die Fälle mit Code,
  Auswertungsfehler und Sperrwahl liefen danach allein über `prepare`. Der weiter produktive Weg über `execute`
  (anderer Auslöser) hatte keinen Fehlerfall mehr; eine Mutation von `checkMode` blieb grün (N-2, MEDIUM, Klasse von
  F-1 in der anderen Richtung). Behoben mit dem Fall in `ProcessCommandStepTest` am Weg über `execute`.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-543-code.md) F-1, Nachschau N-2.
