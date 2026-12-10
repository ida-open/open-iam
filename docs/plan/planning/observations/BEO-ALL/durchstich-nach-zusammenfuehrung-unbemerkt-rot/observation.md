# Ein Durchstich bricht nach dem Zusammenführen von main, und kein Gate meldet es

**Sub-Area:** `*`

Ein Slice-Zweig führt `main` zusammen; Code eines anderen Slice ändert, was ein Fall der Durchstiche voraussetzt.
`make gates` bleibt grün, weil es die Durchstiche nicht fährt
([ADR-0071](../../../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1); der Bruch zeigt sich
erst beim nächsten Lauf des Targets, den die Closure verlangt (Nr. 3 a)).
