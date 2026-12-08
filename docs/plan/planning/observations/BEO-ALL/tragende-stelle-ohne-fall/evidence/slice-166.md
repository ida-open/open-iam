**Vorgang:** slice-166
**Fund:** `execute` mit einem Principal eines anderen Mandanten hatte keinen Fall; die Mandantenprüfung in `execute`
  hielt im Double ohne Fall, der unter ihrem Bruch rot wurde (Review F-1, behoben mit `.12` je Zustand und dem Einbau
  `REID_EXECUTE_IGNORES_TENANT`). Die Verifikation fuhr fünf Mutationen im konformen Double, jede färbte
  `ContractGateTest` rot.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-1;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) (Mutationsprobe).
