# Verifikation von slice-644 am 2026-12-28

**Lieferpunkt bestätigt.** Der geprüfte Zweig `slice-644` enthält den
[Code-Review](2026-12-28-slice-644-code-review.md).
Grundlage sind der Plan §§1–3 und 6, SEC-53 (n) bis (p), SPEC-402 Nr. 7 e) und f) sowie
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).

## Plan und Umsetzung

`ProzessHindernisDurchstichTest` startet mit Vs Beziehung zur Identität von U. `ProzessUrheberFixture` stellt Uhr,
Zahlenattribut, Ereignisverarbeitung und Urheberabfragen bereit. N1 bis N4 laufen je vor dem ersten Versuch und nach
`RUNNING` mit einem gezählten Versuch. Die übergebenen Mutationsprotokolle zeigen folgende Fehler.

| Fall | Mutation | Beobachtung im roten Lauf |
| --- | --- | --- |
| N1 | Jedes Regelresultat zählt | Nach der Änderung des Teilers auf 1 fehlt `COMPLETED`. |
| N2 | `BRANCH` verliert die Urheber des Resultats | Die erwartete Abweisung mit `OWN_ADVANTAGE_REJECTED` fehlt. |
| N3 | Die frühere Prüfung der Kantenmenge zählt | Nach dem Freiräumen des Platzes fehlt `COMPLETED`. |
| N4 | Der Pfad liest die Kantenmenge ohne Urheber | Die Abweisung beim Lesen des Namens der neuen Einheit fehlt. |
| N5 | Das konsumierte Ereignis liefert keine Urheber | Für U fehlt die Abweisung, für X scheitert zusätzlich die Urheberprüfung. |
| N6 | Jede Person am Ereignis sperrt | Bei X fehlt `COMPLETED`. |

Im erfolgreichen Ausgangslauf des Implementers sind alle sechs Fälle grün. N1 und N3 verlangen die Rolle für U
mit genau V und X als Urhebern der Zuweisung. N3 und N4 prüfen das neue Ziel. N5 und N6 prüfen vor der Änderung
am fremden Objekt die Korrelation am Warteschritt und danach V und den jeweiligen Autor an der Instanz.
Die Gegenprobe mit `result` im Feld liegt laut §2 bei slice-312. Die Grenzen zu slice-566 und slice-512 passen
zum Diff. Der Hauptcode bleibt außerhalb des Lieferumfangs.

## Abnahme und Übergabe

Die Fälle liegen nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) im eingebetteten Durchstich. Die
Tags entsprechen den geprüften Teilen.
Die Matrix nach [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und beide
Sensorbeschreibungen erfassen den Zuwachs. Der Implementerlauf
`make -k gates spec-abdeckung` meldet Exit 0 und die Abdeckung null Befunde. Der Verifier hat `make stempel-check`
ohne Docker ausgeführt. Alle Stempel sind gültig. Der Code-Review ist ohne Befund.

Die Closure führt die E2E-Läufe gemäß
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) am Übergabestand aus und ergänzt
Lernpunkt und Registerausgang.
§6 enthält keine offenen Risiken. Die Prüfung der drei Paarungen liegt bei der Wellen-Closure.
