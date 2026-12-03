**Vorgang:** slice-146
**Fund:** Der Ausdruck der Port-Namen unter `constructs` in `.a-check.yml` führte sieben Namen der geschlossenen Liste
  aus `SPEC-279` Nr. 1 nicht (`CounterStore`, `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`,
  `CommandStore`, `IssuerKeyRecordPort`); die Planung fand es bei der Messung des Bestands, der Slice schließt die
  Lücke (53 Namen = Driving und Driven Ports, Verifikation, Differenz in beide Richtungen leer).
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-03-slice-146-verifikation.md) Negativbefunde, Spec-Treue
  `constructs`; Plan §1 und §3.
