**Vorgang:** slice-820
**Fund:** Das Double prüfte bei der Wiederholung nicht, ob das Ziel einer angelegten Relation noch lesbar ist. Es gab
das gespeicherte Ergebnis zurück, der Kern antwortet `RELATION_INVALID`. Kein Vertragsfall zeigte den Unterschied. Das
Double fragt jetzt das Ziel, und `OCP-SC-14` prüft es an beiden.
**Quelle:** [Nachschau](../../../../../../reviews/2027-01-01-slice-820-review-r2.md) R2-1
