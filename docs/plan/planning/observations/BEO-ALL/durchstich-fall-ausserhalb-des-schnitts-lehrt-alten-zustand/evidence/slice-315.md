**Vorgang:** slice-315
**Fund:** Der erste Lauf von `make e2e-embedded` an der Closure endete auf `b51e9506b` mit Exit 2, 30 von 169 Fällen
  rot; Review, Verifikation und `make gates` waren vorher durch. Vorhandene Aufbauten im Quellsatz `durchstich` legten
  Identitäten ohne den Datensatz des Lebenszyklus an, den jede Änderung einer Identität jetzt liest, und
  `BrokerSignalsProbe` wies die neue Momentmetrik des Archivrückstands ab. Behoben in `40efad430`, der Lauf auf
  `b6fc369f0` bestand 213 Fälle. In slice-302, slice-317 und slice-566 steht seither ein zusätzlicher Lauf vor dem
  Review, wenn der Slice Start oder Verdrahtung ändert.
**Quelle:** [Nachschau D](../../../../../../reviews/2026-12-22-slice-315-code-nachschau-d.md), Antwort 4;
  Closure-Notiz von slice-315, §7.
