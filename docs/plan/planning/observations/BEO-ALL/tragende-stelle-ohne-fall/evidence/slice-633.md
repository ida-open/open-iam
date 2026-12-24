**Vorgang:** slice-633
**Fund:** Ein Abbruch oder eine Sperre des Mandanten zwischen Fehler und Buchung darf kein Signal melden. Der Code hielt
  es, aber unter einer Mutation blieb jeder Fall grün. Behoben im Slice mit zwei Fällen (`879818655`).
**Quelle:** [Review](../../../../../../reviews/2026-12-24-slice-633-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-24-slice-633-verifikation.md) V1.
