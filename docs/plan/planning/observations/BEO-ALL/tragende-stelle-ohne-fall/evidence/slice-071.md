**Vorgang:** slice-071
**Fund:** Fünf Stellen hielten ohne Fall unter Mutation: der Typfilter der Auslösung in `ProcessKernel.start` (Review
  F-1),
der Fehlerpfad von `ProcessStarter.start` im Schreiber (F-3), die Reihenfolge von `append` und `schedule` (F-6, M13),
`subjectId ?: return` (M14) und die Lesart von `change` aus `payload` (Verifikation V-4, M17). Die Nacharbeit gab F-1
  und
F-3 Fälle (M8, M9 rot); M13, M14 und M17 überleben und stehen in §6 mit Ausgang.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-071-review.md) F-1, F-3, F-6;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-071-verifikation.md) V-4, V-5, Abschnitt Mutationen.
