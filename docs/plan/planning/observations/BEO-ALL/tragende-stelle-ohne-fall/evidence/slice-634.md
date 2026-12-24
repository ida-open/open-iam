**Vorgang:** slice-634
**Fund:** Die Pflicht des `PseudonymKeyProvider` galt im Code allein für den Typ `identity`, und kein Fall hatte einen
  anderen Typ; hier war der Code falsch. Dass die Autorisierung die Quelle ohne ausgelieferte Policy nicht liest, war an
  der Klasse belegt, nicht an der gebauten Komposition. Beides behoben im Slice (`a1b8776df`).
**Quelle:** [Review](../../../../../../reviews/2026-12-24-slice-634-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-24-slice-634-verifikation.md) V-1.
