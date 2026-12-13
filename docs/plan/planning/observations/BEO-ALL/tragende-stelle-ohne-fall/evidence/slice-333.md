**Vorgang:** slice-333
**Fund:** In `AccessReadStore.accessRows` blieb die Mutation `after = null` (allein die erste Seite) grün: Kein Fall
  legte mehr als 100 Zuweisungen einer Identität an, `effective` und `unended` lieferten bei 101 still 100 (Review
  F-1, MEDIUM). Dazu blieben drei weitere Mutationen im Gegenstand grün, ohne dass der Plan sie begründete:
  Sortierschlüssel der Zähler, `relationTypeId` der abgewiesenen Ereignisse, Mandantenprüfung des Wächters (F-3, LOW);
  die Mutationstabelle führte Zeilen je Zelle der Matrix, nicht je Klasse des Gegenstands. Geschlossen: drei Fälle mit
  je 101 Einträgen in `AccessSourcesContractTest`; die Tabelle läuft als M1 bis M96 über die Klassen des Gegenstands,
  grüne Mutationen tragen A oder einen Träger in `slice-416`; M59 wird in der Nachschau rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-333-review.md) F-1, F-3 und Nachschau.
