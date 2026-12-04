**Vorgang:** slice-167
**Fund:** `SPEC-443` Nr. 2 nennt vier Achsen der Geltung (Mandant, Aufrufer, Operation, Kennung); die Fälle prüften drei
  (F-2, ohne Verletzung für `operation` im Schlüssel), und den Inhaltsvergleich vor der Berechtigung prüfte ein Fall nur
  an `request` und `resume`, nicht an `decide` (F-4). Beides behoben (`repeatsAcrossOperations`,
  `REID_COMMAND_KEY_WITHOUT_OPERATION`, Fall an `decide`; Mutation M6 der Verifikation färbt ihn).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-167-review.md) F-2, F-4;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-167-verifikation.md) Abgleich F-2, F-4.
