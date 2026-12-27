# Validierung von slice-641

**Rolle** Validator · **Stand** `eac172d8b` · **Empfänger** Planner

**Bedarf.** Betreiber müssen nachvollziehen können, welche Änderungen eine Rollenentscheidung beeinflusst haben.
Wer eigene Angaben ändert, darf sich dadurch keine Rolle verschaffen oder den Entzug verhindern.
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).

**Ergebnis.** Die sechs bestandenen Fälle in `ProzessEreignisgrundlageDurchstichTest` belegen diesen Bedarf für
die geprüften Prozesswege. Auch wenn der Zielwert schon vorliegt, zählt beim Entzug der Urheber der kopierten Angabe.
Die beiden getrennten Gegenproben zu O12 ließen denselben Betreiberfall scheitern. Sie unterscheiden die Herkunft
einer Kopie von der Verantwortung für einen eigenen Vorteil.

**Betrieb.** Bei offenem Herkunftsnachweis und betroffener hinzugekommener Identität kann der Betreiber
`FAILED` über `PROVENANCE_MISSING` erklären. Bei belegtem Auslöser findet er die Kennung der Folgeinstanz im Audit.
[Aufträge und Warteschlangen](../user/auftraege-und-warteschlangen.md) · [Regelpakete](../user/regelpakete.md)

Der Beleg beruht auf dem gezielten Durchstich und der Anleitung. Die persönliche Betreiberabnahme ist offen.
