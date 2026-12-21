# Planreview zur Parallelisierung von Slice 308

20.12.2026 · unabhängiges statisches Planreview · Reviewer-Skill v12. Grundlage ist der Vorschlag
`/tmp/w004-308-start-azd68dy9.patch`. Gemeinsame Merge-Basis von 377 (`42831ba0c`), 545 (`f15d1ea48`) und 564
(`e6daa3035`) mit dem Hauptzweig ist jeweils `98d91439a`. Zweigstände bezeichnen die untersuchten Eingaben. Die
Startvoraussetzung „564 integriert und in done“ ist auf diesem Hauptzweigstand offen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad und Anker | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F1 | MEDIUM | Die Startregel ordnet nur die Dokuintegration. Eine danach erlaubte Integration von 308 vor 377 kann dessen noch offenen Nachweis V-2 auf einen anderen ausführbaren Stand stellen. 377 §3 bezieht die Aufwandsbuchung ausdrücklich auf eine bestimmte JAR einschließlich `ModelEvaluation` und auf die gebundene Aufrufkette. Genau diese Klasse ist für 308 ein möglicher Schreibort, die JAR ändert sich sicher. Auch ein sauberer Textmerge kann den Nachweis für den gemeinsamen Stand offenlassen. | AGENTS.md §6, 377 §2/§3 | 308 §4 „wer die gemeinsamen Target-Zeilen als Nächster bearbeitet und integriert“ | Durch Abgleich des integrierten Prüfstands und seines Nachweises, reine Gates belegen V-2 nicht | Abnahmegegenstand außerhalb der Schreibpfade |
| F2 | MEDIUM | 545 ändert während der Abnahme das Verhalten des tatsächlichen Schreibpfads: `EngineObjectWriter.requiredProvenance` verlangt vor einer Versionswirkung einen Herkunftsport, der Kandidatenweg verlangt Belege geänderter Positionen. Ein 308-Fall kann auf der Basis mit einem als `ObjectStore` delegierten Fixture oder leeren Belegen grün sein und nach dem Merge mit `PORT_NOT_CONFIGURED` oder `PROVENANCE_MISSING` scheitern. Die Integration und erneute Ausführung genau des Handlerfalls gegen den gemeinsamen Lieferstand haben in der neuen Reihenfolge keinen verantwortlichen Schritt, wenn 545 zuletzt integriert. | SPEC-401 Nr. 1 e), AGENTS.md §6 | 308 §4 „noch die Eigenwirkungsbelege aus 545“ | Ja, am gemeinsamen Stand über den neuen Unitfall. | Integrationsrisiko am gelesenen Produktpfad |
| F3 | MEDIUM | Der Abgleich erfasst „eine noch ausstehende Änderung“ und die Einzelschreiberbindung. Für den maßgeblichen Fall laufender Abnahmen ist aber keine geltende Festschreibung für 545 und keine Regel für die Rückmeldung von Nachforderungen an 308 benannt. Bereits jetzt haben 377 und 545 die vollständige `make test`-Zeile unterschiedlich geändert, 545 zusätzlich die Zeile `make e2e-embedded`. Eine Vereinbarung nur über den nächsten Bearbeiter erlaubt noch keine Fall- und Sensorkommitierung des späteren Schreibers. Ändert dieser vor Integration des vorherigen, verletzt er die angekündigte Reihenfolge, verschiebt er nur die Doku, verletzt er die Gleichzeitigkeit nach §4. | AGENTS.md §4, Wave 004 §5 | 308 §4 „Die später integrierende Änderung setzt auf der integrierten Fassung auf“ | Statisch am Commitverlauf, keine automatische Inhaltsprüfung. | Bereits parallel geänderte gemeinsame Sensorzeile |

**Kriterien für die Nachschau.** Die Arbeitsaufnahme nach der Integration von 564 ist bei isoliertem Arbeitsbaum
möglich. Eine ausreichende Konkretisierung ist, die tatsächlich betroffenen Zweige und deren Verantwortliche beim
Anspruch zu erfassen, 308 seine gemeinsame Test-/Sensoränderung erst auf der integrierten Fassung erstellen zu lassen
und 377/545 vor 308 zu integrieren. Vorher sind disjunkte Arbeit und Vorbereitung des Nachweises möglich. Eine andere
Integrationsreihenfolge braucht einen benannten Lauf, der die betroffenen Nachweise am gemeinsamen Stand erneuert. Neue
Abnahmeforderungen an Dateien von 308 müssen dessen Verantwortlichen vor dem Schreibzugriff erreichen. Die Reihenfolge
zwischen 377 und 545 muss diese Planänderung nicht neu entscheiden, ihre beiden vorhandenen Varianten der Sensorzeile
müssen beim Zusammenführen fachlich erhalten bleiben.

## Prüfung des Lieferwegs

- Die Paketprüfung ist auf dem Hauptzweig verfolgbar. `RulePackageCatalog` ruft `RulePackageReader` und `RuleChecker`
  auf. `RuleChecker.propertyError` liest den Zielsnapshot. Der heutige Vergleich über `ValueType(declaration.dataType,
  declaration.elementType)` enthält keine Enum-Werteliste. Der geplante Gegenfall muss deshalb die gültig geformte, aber
  im Zielschema fremde Konstante an der Paketübergabe mit `PROCESS_DEFINITION_INVALID` erkennen.
  `ObjectCommandCheckTest` kann das für CREATE und UPDATE leisten. Die späte Handlerabweisung mit
  `SCHEMA_VALIDATION_FAILED` wäre ein anderer Befund.
- Am positiven Pfad lädt `RuleStands.of` den zum StepRef passenden Paketstand. `ProcessStepEvaluation.inputs` wertet die
  originalen Paketfelder aus. Die Werte sind `ObjectValue.Date`, `ObjectValue.DateTime` und für ENUM `TypedValue.Text`.
  `ObjectComponent` bindet den Handler und `ObjectProcessObjectCommands` leitet die Eigenschaften an den Writer. Das
  vorhandene `ObjectProcessObjectCommandsTest` zeigt alle drei Speicherformen, beginnt dort aber bereits mit fertig
  gebauten Werten. Die neue Testklasse ist als Lieferort tragfähig, wenn genau die ausgewerteten Felder zum gebundenen
  Handler gelangen und APPLIED sowie die drei Werte am erneut gelesenen Objekt folgen. Ein bloßer Test der Eingabemap
  würde die §2-Zusage verfehlen. Eine vollständige zweite Eigenwirkungsprüfung aus 545 ist hierfür entbehrlich.
- Für den tatsächlichen Kandidatenpfad bei ObjectChanged.v2 läuft `ProcessCommandStep` über Standwahl und
  `prepare/apply`. Ein gezielter Handlernachweis aus 308 kann an die Schrittauswertung anschließen. Wird lediglich
  `execute` aufgerufen, belegt dies in 545 den Direktpfad. Die Berichtsformulierung muss dem tatsächlich betriebenen
  Pfad entsprechen.
- 377 ändert in Kotlin nur ModelPath, ModelRelations, ModelPathDecisionTest und ModelRuleReadingTest. Sein Zweigplan
  führt ModelPackageReader als vorhandene Feldprüfung. Weder der Datums- und Enum-Handlerfall noch der Mehrfachpfad aus
  285 braucht die neue Vorschlagsauswertung von 377. Neue Varianten von Expr betreffen auch die exhaustiven Zweige in
  ProcessStepEvaluation, ModelEvaluation und MutationCondition.
- 564 berührt sowohl MultiRelationPathDurchstichTest als auch NeuberechnungTest. InMemory.kt wird durch 564 und 545
  geändert. Der 308-Plan kann diese Datei als reinen Leseort führen, solange sein Fixture mit den öffentlichen
  Testanschlüssen des integrierten Stands auskommt. Die Änderungen an regelpakete.md von 545 betreffen den
  Ereignisstand, die von 308 den Absatz zu den drei Literaltypen. In test.md und durchstich.md können getrennte Absätze
  gepflegt werden. Eine gemeinsam erzeugte Abdeckungsmatrix wird nach Integration neu erzeugt. Die Prüfeinheiten
  schreiben ihre Stempel.
- Die Baseline v7.0.0, Modul 05, zählt das WIP je Lauf und verlangt den Anspruch auf main sowie getrennte Zweige und
  Arbeitsbäume. Die sequenzielle 377-Startbedingung galt bei dessen Anspruch. Der 308-Vorschlag ändert einen zukünftigen
  Starttrigger. Die bestehende Menge der Lieferpunkte und Prüfsensoren ist beizubehalten. SPEC-401 Nr. 1 e), SPEC-460
  Nr. 3–5, SPEC-457 und die Sicht ARC-004 tragen die Trennung von Paketprüfung, Feldwert und Objektwirkung. Geprüfte
  Quellenbegriffe waren unter anderem `properties`, `UPDATE_OBJECT`, `DateTimeLiteral`, `propertyError`,
  `ProcessStepEvaluation`, `ModelEvaluation` und `requiredProvenance`.

## Ergebnis

`blf-model`, `blf-rules`, `blf-catalog` und `referenzanwendung/src/durchstich` hinsichtlich der prospektiven fachlichen
Entkopplung geprüft, ohne weiteren Befund. `blf-policy`, `blf-engine`, `blf-process`, `harness` und Planungsablage siehe
F1 bis F3. Keine Projektänderung oder Laufzeitprobe. Kein HIGH, drei MEDIUM. Der Entwurf braucht vor der Freigabe die
Nachschau für die Integrationsreihenfolge, die Fortgeltung der fachlichen Belege und den Zeitpunkt des gemeinsamen
Fall-/Sensorcommits.
