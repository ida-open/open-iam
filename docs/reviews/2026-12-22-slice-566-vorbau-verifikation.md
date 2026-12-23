# Verifikation slice-566 — genehmigter Paket-/Typ-Vorbau

**Verifikationsart:** Unabhängiger DoD- und Entscheidungs-Konformitätsabgleich des abgegrenzten Vorbaus.

**Prüfstand:** `90f2cfd2f616fbb0509c917de03d3eea1d2e3645` in `open-iam-566`.
Basis `b6c747045`; Arbeitsbaum beim Abgleich sauber.

**Datum:** 2026-12-22 · **Rolle:** Verifier · **Modell:** Codex.

**Eingang:** Slice 566 §§2–5, genehmigter Vorbau in §3 und Roadmap-Umplanung vom 2026-12-22,
[unabhängiger Vorbau-Planreview](2026-12-22-slice-566-vorbau-plan-review-r1.md),
[unabhängiger Vorbau-Code-Review](2026-12-22-slice-566-vorbau-code-review.md),
Implementer-Übergabe `/tmp/566-vorbau-handoff.md`,
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-460 Nr. 1–6/11,
SPEC-461 Nr. 1/4, SPEC-462 Nr. 2–4, SPEC-401 Nr. 1, SPEC-402 Nr. 7, SPEC-457 Nr. 6, SPEC-124, SPEC-465,
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
AGENTS.md, `.claude/agents/verifier.md` und v7.0.0 · `regelwerk/modul-11-verification.md`.
Die Verifikation las feste Commit-Dateien, tatsächlich erzeugte Logs, JUnit-Berichte und Stempel.
Es wurden keine Repository-Dateien geändert oder schweren Läufe begonnen.

## Abgegrenzte Paket- und Typbindung

Der unabhängige Planreview und die explizite Operatorfreigabe tragen den Vorbau in den vier reservierten Dateien.
Der feste Diff `b6c747045..90f2cfd2f` enthält genau diese vier Quell-/Testdateien sowie 54 tatsächliche
Stempel-/Messdateien (36 Teststempel, 18 Messdateien). `git diff --check` ergibt Exit 0.

| Planbindung | Tatsächlich festgestellter Lieferstand | Ausgang |
|---|---|---|
| `RulePackage.kt` | `decideRule` und `commandStep` nutzen den gemeinsamen relationstauglichen Ausdrucksreader. Die Befehlsfeld- und Property-Pfade sind enthalten. Die tatsächliche vollständige Pfadform bleibt erhalten und die gemeinsame Tiefengrenze wird in allen drei Kontexten gebunden. | Vorbau erfüllt |
| `RuleChecker.kt` | Die bestehenden registrierten Typ-/Attributauflöser und die Schutzregeln bleiben der Träger der regulären Prüfung. Die Literalbindung der Relationsart ist ausdrücklich im normalen Prozesschecker erfasst. | Vorbau erfüllt |
| `RulePackageReaderTest.kt` | Drei neue reguläre Fälle beobachten gebildete Pfadrepräsentation und gemeinsame Form-/Tiefengrenzen an den wirklichen Paket-Einstiegen. | Vorbau belegt |
| `RuleCheckerTest.kt` | Vier neue reguläre Fälle beobachten registrierte Endtypen einschließlich Skalar-/Sammlungswerten, verortete Registrierungs-/Typfehler, die erhaltene Schutzprüfung und die Textliteralbindung über den normalen Reader-/Checker-Pfad. | Vorbau belegt |

Die sieben neuen Fälle tragen die zugehörigen `@spec`-Kennungen. Keine Änderung an Prozess-, Writer-,
Kompositions-, Persistenz-, Signatur-, Gate- oder Sollformdateien. Die DoD-Häkchen in §2 und die spätere
Closure-Notiz sind unverändert. Der unabhängige Vorbau-Code-Review meldet 0 Findings.

## Tatsächlich gebundene Unit-Belege

`/tmp/566-vorbau-test-r2.log` hat SHA-256
`0c2090ab75a228b3af974923b77e2f37b4e6bed9adf2285a76a3a637017fd094` und meldet
`BUILD SUCCESSFUL in 2m 44s`. Die 49 stempelbaren Einheiten haben 49 PASS und 0 FAIL.
38 wurden regulär ausgeführt, zwei als Stichprobe tatsächlich ausgeführt und neun übernommen.
Die Handoff-Notiz meldet den erfolgreichen Target-Exit 0. Der frühere rote Lauf ist dokumentiert; die
erneute reguläre Abnahme belegt den korrigierten Teststand.

Die vier tatsächlichen JUnit-XML-Dateien in den jeweiligen Modulverzeichnissen `build/test-results/test` und
`build/test-results/testJdk25` wurden gelesen. Die sieben ergänzten Testmethoden sind in beiden JDK-Berichten
jeweils einzeln vorhanden und erfolgreich.

| Suite | JDK | PASS | FAIL / ERROR / Skip | Neue Fälle PASS |
|---|---:|---:|---:|---:|
| `RulePackageReaderTest` | 21 | 21 | 0 / 0 / 0 | 3 |
| `RulePackageReaderTest` | 25 | 21 | 0 / 0 / 0 | 3 |
| `RuleCheckerTest` | 21 | 26 | 0 / 0 / 0 | 4 |
| `RuleCheckerTest` | 25 | 26 | 0 / 0 / 0 | 4 |
| Summe | | 94 | 0 / 0 / 0 | 14 |

Die vier tatsächlichen PASS-Stempel im festen Commit stimmen in Einheit, Hash und Ergebnis bytegenau mit den
entsprechenden Logzeilen der ausgeführten Unit-Einheiten überein.

| Einheit | Hash |
|---|---|
| `test-blf-model-tests-jdk21` | `c6d4442b0d98f2a05af190caa268f17b887cf9af287a656c5ad2c796d182ac76` |
| `test-blf-model-tests-jdk25` | `67c6093e3a6c73da67fe6a25e2422acb22e65d973535f22d752bda4c742a1c0f` |
| `test-blf-rules-jdk21` | `0574f4ceaccc4807205cc3d4c3fcdb719579967b079533ebb3975c295d97aa94` |
| `test-blf-rules-jdk25` | `917f0e4043c50206a71fa1474bcacb78df0361c9248fb84d341f0b4302ed8e0a` |

## Strukturformbelege und deren weiterer Träger

Die tatsächliche Strukturprüfung `/tmp/566-vorbau-process-proof.log` hat SHA-256
`68b3a3287f35e581883e119dd5f0a33214c2309a48efaa67a7ee3051301ad47a`.
Die Eingangsbildung meldet `BUILD SUCCESSFUL in 35s`; die Prüfung selbst meldet je JDK 3531 geprüfte Formen
und drei FORM-Abweichungen. Das Target endet rot (Exit 1 der Prüfung, Exit 2 des äußeren make).
Die beiden tatsächlichen `findings.txt` unter `build/reports/process-proof/jdk21/` und `jdk25/` sind bytegleich,
SHA-256 `c202e95dbcb001b5aeff24be9ef00ec8ceb7dc35e04baa37f464438661b40822`.
Ihre jeweils drei Zeilen betreffen die JVM-Klassenform von `RulePackageReader` und die JVM-Memberformen
`RulePackageReader.commandStep` und `RulePackageReader.decideRule`. Keine Zusatz-/Fehlt-Befunde.
Die `authority-findings.txt` sind leer; die getrennten neutralen Fixture-Ausgaben gehören zum regulären
Selbsttest des Prüfers. Sie sind von den drei tatsächlichen FORM-Abweichungen getrennt.

Die Genehmigung in §3 sieht diesen tatsächlich gemessenen Zwischenstand auf eigenem Zweig ausdrücklich vor.
Die gemeinsame Sollform, Sensorbeschreibungen, Signatur und Abdeckungsmatrix bleiben bis zur tatsächlichen
Dateiübergabe aus 315 und gemeinsamen unabhängigen Prüfung unverändert. Die Strukturprüfung ist damit
noch nicht grün; die vollständige Sollformpflicht ist weiter in 566 gebunden.

## Ausstehende vollständige Lieferung

| DoD-Gegenstand | Weitere Belege im vollständigen 566-Anschluss |
|---|---|
| Prozesslesungen, Resultat-/Root-/Wirkungsbindung | Tatsächliche reguläre Prozess-, Evaluator- und Herkunftsübergabe nach dem integrierten 315-Stand. Regelresultate, Objektbefehle, RelationChanged-Auslöser und zugehörige Fachbelege nach §2/§3 vollständig. |
| Gemeinsame Writer-/API-/Persistenz-/Kompositionsdateien | Tatsächliche Dateiübergabe und reale Integration; reguläre Fach-, Vertrags-, PG- und Kompositionsbelege. |
| Sollform, Signaturen, Tags und Matrix | Gemeinsame geprüfte Formen beider JDKs auf dem integrierten Stand, tatsächliche Prüfläufe, Sensor- und Matrixnachzug. Die vollständige Prozessausdrucksabnahme einschließlich `result` bleibt 312 zugeordnet. |
| Vollständige Abnahme | Unabhängiger Review und Verifikation der gesamten Lieferung, vollständige Gates, gültige Integrations-/Generatorstempel und alle geschuldeten seriellen E2Es an der Closure; Risiken, Beobachtungen und Closure-Notiz. |

## Verdikt

Der begrenzte Vorbau und seine regulären Reader-/Checker-Belege sind unabhängig bestätigt.
Keine neue DoD-Verletzung innerhalb des freigegebenen Vorbauumfangs festgestellt. Der festgehaltene rote
Strukturzwischenstand und alle vollständigen Produkt-/Closure-Pflichten bleiben gemäß dem Plan offen.
Der Vorbau bleibt auf dem eigenen Zweig; vollständige Slice-Closure und Merge sind weiterhin an die
integrierte Gesamtlieferung und die entsprechenden tatsächlichen Belege gebunden.
