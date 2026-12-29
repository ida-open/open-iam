# Validierung von slice-737

**Rolle** Validator · **Stand** `7343c6254` · **Empfänger** Planner

**Bedarf.** Wer eine Verarbeitung auslöst, darf sich über deren spätere Schritte keine Beziehung verschaffen.
Für eine andere Person muss derselbe zulässige Vorgang gelingen. Bei einer Rückfrage muss der Betrieb erkennen
können, weshalb der Prozess endete. Siehe [LH-FA-50 g)](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).

**Ergebnis.** In `ProzessEreignisVorteilDurchstichTest` wartet ein von einer unbeteiligten Person gestarteter
Prozess auf ein Ereignis. Wer das Ereignis herbeiführt, zählt bei der Entscheidung mit. Beim eigenen Vorteil
bleibt die Beziehung aus, das Audit nennt `OWN_ADVANTAGE_REJECTED` und der Folgeschritt unterbleibt.
Für die andere Person entsteht die Beziehung und der Folgeschritt läuft einmal. Diesen Unterschied prüfen
die Fälle auch über Neuberechnung, einen weiteren Prozess und die Wiederaufnahme nach fehlendem Modell.
Beim direkten Befehl für den eigenen berechneten Vorteil bleibt die Version erhalten. Die berechtigte
zweite Person kann die Änderung anschließend vornehmen.

**Übergabe.** Die Prüffälle treffen den Bedarf der Modellverantwortlichen und des Betriebs. Der Befund beruht
auf der statischen Sichtung der Fälle und den Gegenproben aus der
[Verifikation](2026-12-28-slice-737-verifikation.md). Den E2E-Lauf auf dem Lieferstand belegt der Slice-Abschluss.
