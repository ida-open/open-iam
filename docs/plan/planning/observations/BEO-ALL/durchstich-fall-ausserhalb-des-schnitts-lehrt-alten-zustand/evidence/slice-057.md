**Vorgang:** slice-057
**Fund:** Der Slice liest `aggregateVersion` von `ObjectChanged.v2` als Pflichtfeld ab 1. `processEvent` in
  `ProzessTest` unter `referenzanwendung/src/durchstich/` baute den Umschlag ohne das Feld; `make e2e-embedded` wäre
  an der Closure rot geworden. Der Plan sagte „welche, sagt der erste `make test`“; `make test` kompiliert die
  Quellen des Quellsatzes `durchstich`, fährt sie aber nicht. Behoben in `b153af3fe` vor der Closure.
**Quelle:** [Nachschau](../../../../../../reviews/2026-12-17-slice-057-code-review-2.md) N-1.
