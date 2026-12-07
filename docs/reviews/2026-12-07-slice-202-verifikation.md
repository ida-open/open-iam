# Verifikation von slice-202 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** Kotlin-Stand `04a9c8b941dc0a8ef33681aaaa79c8d9dce0c37c` gegen den Anspruchsstand `0ccac15b`.
Der Abschlusslauf erzeugte die erneuerten IAM-Stempel in `7608ec12`.
Die Verifikation las feste Git-Objekte, die archivierte Baseline und die Laufberichte.
[Nachprüfung des Teilstands](2026-12-07-slice-202-checkpoint-review-r2.md) ·
[Verifikation des Teilstands](2026-12-07-slice-202-checkpoint-verifikation.md) ·
[Spec-Review der IAM-Lesesicht](2026-12-07-slice-235-spec-review.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `04a9c8b9` in 81,085 s. Beide IAM-Testkit-JDKs und die feste Stichprobe `test-blf-model-tests-jdk21,test-blf-model-tests-jdk25` liefen frisch. 40 von 44 Einheiten wurden übernommen. Dokumentation prüfte 1.750 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `open-iam-slice-202-gates-04a9c8b9.log`. |
| Gemeinsamer Vertragsbericht und IAM-Bericht | 504 `PASS` und 0 `FAIL`, davon 369 BLF unverändert übernommen und 135 IAM frisch. Der Vergleich mit `0ccac15b` bestätigte alle 131 IAM-Bestandskennungen. Genau `GRT-SC-02` und `GRT-SC-03` änderten sich. Neu sind `ROL-SC-15`, `OFR-SC-13`, `ASG-SC-08` und `GRT-SC-06`. IAM-JSON und Vertrags-JUnit-XML stimmen je Port und Fall einschließlich der Teil-Kennzeichnung überein. Beide frischen IAM-Berichte sind bytegleich mit den abgelegten Berichten in `7608ec12`. |
| JDK 21 und 25 im IAM-Testkit | Je JDK liefen 1.472 Tests ohne Fehler, Fehlschläge oder Auslassungen. Davon entfallen 1.467 auf `ViolationTests`, vier auf `ContractGateTest` und einer auf `OneRunnerTest`. Der Abgleich bestätigte die exakten Namen und Häufigkeiten der 1.389 Baseline-Ausführungen und 78 Zugänge in `ViolationTests`, darunter 13 Rollen-Gegenproben und die Vollständigkeitsprüfung ihrer Gruppe gegenüber dem Teilstand. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf dem festen Stand `04a9c8b9`. Gradle meldete Erfolg in 21 s, 20 s und 11 s. Logs `open-iam-slice-202-04a9c8b9-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 0ccac15b 04a9c8b9` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Zustand, Audit, Ereignisse und Rollenauftrag | `ROL-SC-15` und `OFR-SC-13` prüfen echte Definitionsänderungen, den Zustand vor Anwendung, vollständige Audit-Definitionen vor und nach Anwendung sowie korrelierte Outbox-Ereignisse. `ASG-SC-08` und `GRT-SC-06` prüfen die Nachweise der fälligen Übergänge. `ROL-SC-15` belegt über die öffentliche IAM-Lesesicht und den Worker die unten beschriebenen Auftragswirkungen. [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) · [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) · [SPEC-531](../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module). |
| Fristgesteuerte Übergänge | `ASG-SC-08` und `GRT-SC-06` rufen `ASSIGNMENT_DUE` über `IamBackgroundWorkPort` mit der gemeinsamen verstellbaren Fixture-Uhr auf. Die Fälle prüfen Zustand, Version, Relation und Folgen der Übergänge, einschließlich erstmaliger Verarbeitung nach Beginn und Ende. `START_ONLY_AT_DUE` und `END_ONLY_AT_DUE` laufen in beiden Kataloggruppen. Weitere Grenzen stehen in beiden Teil-Vermerken. [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung). |
| Mandantentrennung und Erlaubnis am Grant | `GRT-SC-02` prüft fremde und unbekannte Kennung im selben Mandant-B-Kontext und vergleicht Fehlercode und Text. Der exakte typisierte Code `ACCESS_NOT_GRANTED` bleibt als Teil ausgewiesen. Der Plan weist ihn der Welle `wave-005-iam` zu. `GRT-SC-03` prüft Quelle, Art und Ziel einzeln und verlangt bei Abweisung unveränderten Datensatz, bestehende Relation und keine neue Outbox-Zeile. [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) · [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung). |
| Unabhängiger Review und Dokumentation | Die unabhängigen Nachprüfungen bestätigen die Behebung von F-1 bis F-7. Auf dem abschließenden Stand meldet die Nachprüfung keine neuen Befunde. [Code-Review](2026-12-07-slice-202-code-review.md) · [Nachprüfung](2026-12-07-slice-202-code-review-r2.md). Entwickleranleitung, Sensorzeile und Adapter-Anleitung benennen Lesesicht, Worker und Reichweite der Fälle. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates) · [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md). |
| Closure, Beobachtung, Risiken und Verknüpfungen | Der Planner-Entwurf enthält den Lerneintrag, den Registerbeleg, den Signaturstand in `slice-147` und den Wellenträger für den offenen Fehlercode. Die drei Risiken haben einen Ausgang. Ablage und Verknüpfung folgen mit der Planner-Closure. |

## Rollen-Neuberechnungsauftrag

`FixtureReads.pendingRoleRecalculationJobs()` gibt die ausstehenden Aufträge des Fixture-Mandanten als
`RoleRecalculationJobView` mit Rollenkennung und `CauseSet` aus. `ROL-SC-15` prüft die Freigabe einer
Berechtigungsänderung bei wirksamer Zuweisung. Der Auftrag gehört genau zur Rolle und nennt `APPROVAL` sowie
die vollständigen ActorRecords von Vorschlagendem und Freigebendem einschließlich Identität und Person. Der
Vorschlag allein und die Umbenennung derselben wirksam zugewiesenen Rolle bei gleicher Berechtigung lassen
den Auftragsbestand unverändert.

Mandant B sieht und bearbeitet den Auftrag aus A nicht. In A verarbeitet der öffentliche Worker genau einen
Eintrag. Danach ist die Liste leer und der Folgeaufruf meldet `processed = 0` und `more = false`. Zwei weitere
Freigaben erzeugen zwei gleiche Sichten, die auch bei erneutem Lesen beide vorhanden sind. Die Abgrenzung des
Vertragsberichts nennt abgewiesene Versuche, Gruppen mit Rest, Wiederanlauf nach Abbruch, Sollzustandsinhalt und
den atomaren Fehlerfall. Die Fälle laufen gegen Speicher-Doubles. Die Umsetzung der Produktionsports bleibt bei
der vorgesehenen IAM-Welle.
[Auftragsanlass](../../spec/specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung) ·
[Urheber](../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) ·
[Principal und Person](../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person).

Die neue Kataloggruppe enthält die 13 Gegenproben `MISSING_JOB`, `EARLY_JOB`, `METADATA_JOB`, `WRONG_ROLE`,
`WRONG_ORIGIN`, `MISSING_ACTOR`, `MISSING_PERSON`, `WRONG_PERSON`, `READS_FOREIGN_QUEUE`,
`WORKS_FOREIGN_QUEUE`, `RETAINS_JOB`, `COUNTS_CONSUMED_JOB` und `DROPS_EQUAL_READS`. Die Gegenprobe zur
Metadatenfreigabe fügt einen Auftrag nur bei wirksamer Zuweisung hinzu. Die beiden Person-Gegenproben lassen
den Principal und die Identität bestehen und verändern nur die Person.

## Verdikt

Die drei fachlichen Lieferpunkte, der unabhängige Review und die Pflichtläufe sind belegt. Die Planner-Closure
veröffentlicht den Registerbeleg, verknüpft den verbleibenden Fehlercode mit seinem Wellenträger und integriert
den geprüften Stand auf `main`.
