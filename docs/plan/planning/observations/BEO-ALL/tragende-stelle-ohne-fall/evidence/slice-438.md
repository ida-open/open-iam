**Vorgang:** slice-438
**Fund:** Der erste Mutationslauf über die Mandanten-Argumente der Engine ließ von 167 Kandidaten 53 überleben, und nach
  den Fällen blieben vier Mandantenprüfungen ohne Fall (`ObjectMutationRights` 148, `RelationExpressionReads` 119 und
  124, `ReverseRelationReads` 41; Review F-2). Geschlossen mit `RelationRowsOfForeignTenantTest` und dem Fall zum Delta;
  der Plan zählt am Ende 173 Kandidaten, 167 rot, sechs grün mit Ausgang (zwei nicht tragend, vier mit Fall).
**Quelle:** [Review](../../../../../../reviews/2026-12-14-slice-438-review.md) F-2;
  [Verifikation](../../../../../../reviews/2026-12-14-slice-438-verifikation.md) „Mutationen (selbst gefahren)“.
