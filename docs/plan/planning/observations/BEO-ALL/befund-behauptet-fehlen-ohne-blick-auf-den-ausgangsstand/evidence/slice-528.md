**Vorgang:** slice-528
**Fund:** Review F-1 gab an, ein unbestimmter oder pseudonymisierter Wert in einem Feld außerhalb von `properties` sei
  vor dem Slice `EVALUATION_ERROR` gewesen. `UndeterminedValue` und `PseudonymizedValue` sind Untertypen von
  `TypedValue`, die Prüfung `as? TypedValue` auf dem Ausgangsstand ließ sie durch; die Nachschau berichtigte den
  Satz nach dem Einwand des Implementers. Kategorie und Widerspruch zur Spezifikation blieben.
**Quelle:** [Review](../../../../../../reviews/2026-12-19-slice-528-review.md) Nachschau, „Berichtigung zu F-1“.
