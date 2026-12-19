**Vorgang:** slice-365
**Fund:** Der Zweig `{ recordKind }` der Ressource einer Regel las ohne Prüfung fremder Felder, die `SPEC-387` Nr. 9 b)
  (1) verlangt; `{ recordKind: ACCESS_REQUEST, state: OPEN }` ergab ein angenommenes Modell (F-1, HIGH), behoben mit
  zwei Fällen. Dazu fand der Lauf (G5), dass der Ausdrucksleser in `blf-model` Namen allein in Kleinschreibung und kein
  `ENUM`-Literal annimmt, enger als `SPEC-460` Nr. 3 und 4; Träger slice-308.
**Quelle:** [Review](../../../../../../reviews/2026-12-19-slice-365-review.md) F-1 und Nachschau
  (Ausgang F-1, Prüfung „Spec weiter als Leser“).
