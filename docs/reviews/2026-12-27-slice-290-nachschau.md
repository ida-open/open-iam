# Review-Report: slice-290 — 2026-12-27

**Review-Art:** Nachschau zum Code

**Gegenstand:** slice-290, `dcb8dff6d..40bc52332`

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

- [Erstbericht](2026-12-27-slice-290.md), F-1 und F-2, slice-290 §3 G1 und G4, `AGENTS.md` §3.7 und §3.9
- [Spezifikation](../../spec/specification.md), `SPEC-043` a) und f), `SPEC-386` Nr. 4 f), `SPEC-460` Nr. 3 und 11

## Findings

| ID | Ergebnis | Prüfung |
|---|---|---|
| F-1 | behoben | `ProcessStepReadCausesTest.kt` prüft die Relationen einzeln und gemeinsam. |
| F-2 | behoben | `RecalculationLimitsTest.kt` prüft Fehlercode und Grenznamen. §3 nennt den Ersatzwert. |

## Negativbefunde

**G4 · Prozessschritt.** Das Ausgangsobjekt trägt ein Byte, die erste Beziehung führt zu acht Bytes.
Der zweite Pfad liest über dieselbe Abteilung weitere acht und dann acht am Elternobjekt.
Die einzelnen Befehle brauchen mit ihrem Literal im anderen Feld 9 bzw. 17 Eingabebytes.
Beide passen in 24. Der gemeinsame Befehl verbraucht 25 und liefert bei genau 25 beide Texte.
Bei 24 muss der Grenzname `maxInputBytes` erscheinen. Ein Rücksetzen allein der Byte-Summe zwischen den
Feldern lässt den Befehl durchlaufen und verletzt die erwartete Ausnahme.
Die Probe in `ProcessStepEvaluationTest.kt` hält die einmalige Zählung des Ausgangsobjekts und die Schrittsumme.

**G1 · Neuberechnung und Vorschau.** Das Testprotokoll der Neuberechnung wählt nach Fehlercode genau einen Eintrag.
Bei einem erlaubten Schritt verlangt der Fall `maxSteps`, bei Zeitüberschreitung einen fehlenden Grenzwert.
Eine Verwechslung mit `maxDepth` fällt damit am ersten Abbruch auf. Der bisherige Wert der Vorschau ist jetzt
auch in G1 festgehalten. Der Fall in `RuleGraphCalculationPreviewTest.kt` prüft ihn bei einem zulässigen Schritt.
Die Validierung, der Prozessschritt und die Auswertung am vorbereiteten Relationspfad prüfen den Grenznamen.

Die statische Nachschau beschränkt sich auf die beiden Befunde im Archiv des Korrekturstands.
Die Laufbelege der getrennten Mutationen prüft der Verifier.

## Summary

Beide MEDIUM aus dem Erstbericht sind behoben. Keine offenen Findings.

**Finding-Klassen dieses Laufs:** keine neuen

## Verdikt

**Merge-blockierend:** nein

**Übergabe:** Verifier für die Laufbelege zu G1 und G4.
