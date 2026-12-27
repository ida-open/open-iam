# Review-Report: slice-641 — 2026-12-27

**Review-Art:** Nachschau

**Gegenstand:** slice-641, `eed989a60..d6213a29c`

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 · **Datum:** 2026-12-27

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

[Erstbericht](2026-12-27-slice-641.md) F-1, slice-641 §3 O16 a) und c),
[Spezifikation](../../spec/specification.md) `SPEC-401` Nr. 4 a) (5), Zeilen 5945–5950 und 5974–5981.

## Findings

| ID | Ergebnis | Beleg |
|---|---|---|
| F-1 | behoben | `OpenRoutes.kt` · `ProcessDefinition.END in destinations`, `ProcessOpenPositionTest.kt` · „das unmittelbare Ende“ |

## Negativbefunde

Die Kantenmenge von `successors` enthält jetzt auch das direkte Ende.
Bei einer offenen Verzweigung sieht `visit` beide Ziele und setzt `bypass`, sobald eines davon `END` ist.
Bei feststehender Verzweigung zählt allein das gewählte Ziel. Ein Ende gelangt weder als Schritt in die
Warteschlange noch in die Eingabemenge der Schritte. Der Vergleich mit dem ursprünglichen Wert entscheidet
bei einer möglichen Umgehung, ob ein geschriebenes Literal abweicht. Die Reihenfolge der Ziele spielt dabei
keine Rolle.

Die neue Probe zweigt direkt zu `END` ab und erwartet für den abweichenden Wert `OriginalValue.Open`.
Der bestehende Fall über den Timer prüft daneben die Übereinstimmung mit dem Altwert und das spätere Lesen.
Die Zusammenlaufprobe bindet vor der zweiten Entscheidung eine offene Lesung ein. Damit erreicht die Suche
auch den Fall, in dem das Ergebnis auf keinem möglichen Weg entsteht.

Statische Nachschau von F-1 in der Archivkopie. Der Implementer meldete die rote Gegenprobe am Ausgangsstand.
Die Laufprüfung des korrigierten Stands liegt beim Verifier.

## Summary

F-1 ist behoben. Kein offener Befund.

**Finding-Klassen dieses Laufs:** keine neuen

## Verdikt

**Merge-blockierend:** nein

**Übergabe:** Verifier zur Laufprüfung.

## Ergänzende Nachschau nach dem Gate-Lauf

**Gegenstand:** `d6213a29c..27fef4f5b`, Archivkopie, slice-641 §3 O1, O8, O9, O11, O12 und O16.

**F-1 bleibt behoben.** Die Endkante ist weiterhin Teil von `successors`. Die direkte Probe ist im Stand enthalten.
Der Nachtrag ändert Tests, Aufbauten, Dokumentation und Laufbelege. Der fachliche Auswahlweg bleibt gleich.

**O11.** Die Probe im Fehlerabschluss prüft zuerst die Korrelationen c-1 und c-4 und danach die Instanz.
Sie gleicht die einzige Folgeinstanz mit Elternkennung, Schritt, Objektversion und dem abgewiesenen Audit ab.
Fehlt das Ereignis, bleibt die Kindkennung leer. Bei vorhandenem Startschlüssel entsteht kein zweites Kind.
Der abgewiesene betroffene Entzug führt zur Folgeinstanz. Die getrennte Probe ohne Betroffenheit bleibt ohne
Folgeinstanz. Der erzwungene Auditfehler hält den Elternzustand auf `RUNNING` und verhindert die Kindanlage.

**O12.** U ändert zuerst die Quelle. Ein Dritter setzt in der Gegenprobe erst danach das Ziel auf denselben Wert.
Die Unit-Probe prüft `adoptedCauses`, den Grund der Wahl, den verwendeten alten Rollenwert und die Urheber
der Vorbereitung. Im Durchstich belegt die Objektversion, ob die Kopie wirkte. In beiden Fällen endet die Rolle.

**Durchstich nach Löschung.** Die erste Auswertung schreibt „berichte“ aus „ber“ und „ichte“.
Der Aufbau ersetzt die Beziehung und löscht das frühere Ziel. Damit unterscheiden sich der gespeicherte Wert,
der neu erreichbare Pfad und das Fehlen des ursprünglichen Ziels. Der Entzug wirkt. Die unbetroffene Vergabe
schließt mit der Rolle ab. Die betroffene Vergabe lässt die Rolle aus und ergibt `FAILED` und `RUNNING`
samt abgewiesener Auswahl. Der Unit-Fall O11 a) bindet das Kind über seine Kennung an die konkrete Auswahl.

**Laufbelege.** Die übergebenen Protokolle `641rot-O11a` bis `641rot-O11d`, `641rot-O12` und `641rot-O12-own`
zeigen die fehlschlagenden Gegenproben. `641gates14` meldet die Prozesstests auf JDK 21 und 25 mit PASS.
`641e2e-green` endet erfolgreich. Die Prüfung der Laufbelege gegen den Übergabestand liegt beim Verifier.

**Verdikt der Ergänzung:** Kein weiterer Befund. Keine Merge-Sperre aus der Nachschau.

## Ergänzung zum Durchstich O12

**Gegenstand:** `27fef4f5b..cf62674ec`, Durchstich O12 und Sensor für `make e2e-embedded`.

Die Eingabe von U gelangt durch die Kopie in die Wahl. Das zusätzliche Literal auf `ziel` ist für beide Stände
gleich. Zeile 72 prüft an dieser Position die exakte Menge mit V als einzigem Urheber. Zeile 74 prüft vor der
Verarbeitung der Folgeinstanz die Kombination `COMPLETED` und `RUNNING`. Die leere Rollenliste belegt den Entzug.
Der Versionsvergleich in Zeile 70 unterscheidet wirksame Kopie und vorherige Schreibung desselben Werts durch X.

Die Probe `641e2e-O12-own` scheitert an Zeile 72, `641e2e-O12` an Zeile 74. Beide Protokolle nennen je einen
Fehlschlag unter sechs Fällen. Der Implementer meldet sechs bestandene Fälle für `641e2e-green`, das Protokoll
endet erfolgreich. Sensorbeschreibung und Sensorübersicht nennen die Kopie. Die Beschreibung trennt Urheberschaft
am Literal und Wirkung beim Entzug.

**Verdikt:** Kein neuer Befund. F-1 bleibt behoben.
