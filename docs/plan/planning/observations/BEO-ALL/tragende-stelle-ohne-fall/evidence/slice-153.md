**Vorgang:** slice-153
**Fund:** F-3. Der Negativbefund zur Mutation M8 (Vormerkung `execution_pending` nach gelungenem `wake` nicht
  gelöscht) trug nicht: `ProcessDispatch.restore` merkt allein Instanzen ohne Vormerkung vor, die Instanz wäre nach
  der nächsten Initialisierung nie mehr geweckt worden (`SPEC-454` Nr. 4 und 10). Der Fall verglich nur Schritt,
  Versuche und Lease und ließ die Uhr stehen. Im Slice geschlossen mit einem Fall über Uhr und `restoreExecutions`;
  M8 und M8c rot, V-M2 der Verifikation rot.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-153-review.md) F-3 ·
  [Nachschau](../../../../../../reviews/2026-12-17-slice-153-review-2.md) F-3 ·
  [Verifikation](../../../../../../reviews/2026-12-17-slice-153-verifikation.md) V-M2.
