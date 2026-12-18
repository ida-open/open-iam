**Vorgang:** slice-544
**Fund:** Ein Schritt `END_ASSIGNMENT`, der im Wegwechsel oder mit `NO_EFFECT` nichts beendet, hielt den
  Rechtezähler mit `ADVANCE` und rückte ihn vor, entgegen `SPEC-386` Nr. 6; `NO_EFFECT` bestand schon vor dem
  Slice. Vorgeschlagen war, den Satz in `SPEC-386` Nr. 6 nach dem Code zu schreiben. Entscheidung des Operators: Die
  Spezifikation ist das Zielbild, der Code folgt ihr (gebaut im Slice, Zeilen 23 bis 27 der Satztabelle). Im selben
  Slice erwies sich die Eindeutigkeit der Folgeinstanz je Schritt (`SPEC-401` Nr. 4 f)) als Fehler der Festlegung;
  sie bewegt die Spezifikation über
  [ADR-0122](../../../../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md), Träger slice-555.
**Quelle:** slice-544 §1 und §6 (Rechtezähler, Folgeinstanz);
  [Nachschau](../../../../../../reviews/2026-12-18-slice-544-nachschau.md), Negativbefund `checkEnding`.
