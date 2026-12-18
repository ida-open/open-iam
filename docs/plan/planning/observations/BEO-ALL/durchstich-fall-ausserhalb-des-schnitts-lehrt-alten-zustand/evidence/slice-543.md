**Vorgang:** slice-543
**Fund:** Die neue Abweisung beim Lesen unter `ObjectChanged.v2` traf `loadWorker` in
  `ProzessLadeauditDurchstichTest`: ein Kern ohne Standwahl im Quellsatz `durchstich`, dessen Paket damit vor jeder
  Auswertung `RULE_SNAPSHOT_UNAVAILABLE` wurde; `make e2e-embedded` wäre an der Closure rot geworden (N-1, MEDIUM).
  Die Kopplung an die Deklarationen prüfte allein die Basiskomposition. Behoben mit dem Kern mit Standwahl im
  Durchstich.
  Zweites Auftreten im selben Slice, erst an der Closure: `ProzessTest` „nach einem Abbruch setzt die Instanz am
  offenen Schritt fort“ erwartete noch das Regelergebnis der Instanz; die Standwahl ersetzt es durch das des gewählten
  Kandidaten mit dessen `decisionId`. `make e2e-embedded` endete im ersten Closure-Anlauf auf `9877dafee` rot; behoben
  in `ddb9b8748`, die Mutation ist in `9ad1540d2` rot gesehen.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-543-code.md) Nachschau N-1;
  [Closure-Notiz](../../../../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md#7-closure-notiz) von slice-543.
