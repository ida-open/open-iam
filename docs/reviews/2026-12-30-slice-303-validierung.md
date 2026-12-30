# Validierung von slice-303 am 30.12.2026

**Rolle** Validator · **Empfänger** Planner · **Stand** `5a043f04a` auf main mit den Änderungen aus
slice-303 einschließlich der getrennten Grenzen je Pfadsicht in `ProcessStepEvaluation.kt`, der
Grenzfälle in `ProcessStepReadCausesTest.kt` und der zugehörigen Matrix und Stempel.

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

## Bedarf

Wer einen Prozess einrichtet, will eine im Regelkatalog veröffentlichte Bedingung für die Wahl des
nächsten Schritts verwenden. Die Auswertung selbst darf die angeforderte Aktion noch nicht ausführen.
Wer die Änderung später prüft, muss auch nach einer neuen Freigabe den damals maßgeblichen Regelstand
erkennen können. Maßgeblich sind
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
und [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz).

## Nutzprobe

In `ValidierungDurchstichTest` setzt der Anwender die Abteilung auf „einkauf“. Der Regelschritt
lässt die Fachdaten und das Audit unverändert. Prüft die Regel die Abteilung oder fehlt die
Bedingung, erreicht der Prozess den Befehl zum Ändern des Zielobjekts. Bei einer falschen Bedingung
oder einem fehlenden Attributwert endet der Prozess und das Zielobjekt behält Version 1.

Im Audit des ausgeführten Befehls stehen neben Modell und Validierungen die Regel `senden`, das Paket
`process-request` in Version 1 und die zugehörige `decisionId`. Die geprüften Attributwerte fehlen in den
Auditzeilen. Nach Freigabe von Version 2 bleibt das ursprüngliche Ereignis gleich. Die Gegenprobe, die
beim Lesen die aktive Version einsetzt, scheitert trotz gleicher Entscheidungskennung.

Die [Audit-Anleitung](../user/betrieb-audit.md) führt zum Ereignis. Die
[Anleitung zu Regelpaketen](../user/regelpakete.md) erklärt auch Nichttreffer und Abweisungen. Die Prozessansicht
zeigt keine Regelergebnisse. Die Fälle zu abgewiesenen Befehlen prüfen die Einträge an den Handlern
und im Prozesskern. Bei einer erneuten Wahl mit ausgeführtem Entzug belegt
`ProcessUndeterminedAttributeTest` die neue Kennung des gewählten Stands.

Bei einer ruhenden Beziehung reicht ein Treffer in einer der beiden Sichten nicht aus.
`ProcessStepReadCausesTest` zeigt am gespeicherten Objekt und am Kandidaten, dass eine zulässige
zweite Prüfung auch dann gelingt, wenn die erste die Grenze für Schritte, Eingabebytes oder Dauer
genau erreicht. Das schützt vor einem unnötigen Abbruch des Prozesses.

## Ergebnis für den Planner

**Der Bedarf ist in diesen Szenarien erfüllt. Kein neuer Befund.** Grundlage sind die Übergabe,
Review und Nachschau, Verifikation und Nachverifikation samt Nacharbeiten und vorhandenen Laufbelegen.
Der eingebettete Vorablauf mit PostgreSQL enthält den erfolgreichen Prozessfall REG-E2E-013.
Nach der Korrektur der Grenzen bestehen die Fälle zu den Pfadsichten auf JDK 21 und 25.
Das abschließende `make gates` am Einzelstand meldet Exit 0.

Der Paketwechsel erfolgte nach Abschluss der Auswertung. Der Wechsel während einer laufenden
Auswertung und die vollständige externe Erklärung einer Entscheidung bleiben außerhalb dieses
Nachweises. Die Validierung stützt sich auf die dokumentierten Anforderungen und vorhandenen
Ergebnisse. Es gab keine Befragung und keinen eigenen Testlauf. Der gemeinsame Stand mit slice-787
einschließlich R3/O6 und die E2E-Abschlussläufe werden getrennt beurteilt.
