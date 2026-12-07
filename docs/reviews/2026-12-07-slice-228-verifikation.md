# Verifikation von slice-228 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** `d3096a57` gegen den Vorgänger `ade2281a` auf `main`. `4444c942` verlagert die Testquellen.
`a4ea3bce` ergänzt die Gradle-Prüfung für eingehende Projektabhängigkeiten. `d3096a57` enthält die vom
korrigierten Lauf erneuerten Stempel. `dbae4a14` ergänzt die beiden Review-Berichte.

**Eingang:** Slice-Plan §§1–7, [AGENTS.md](../../AGENTS.md) §6, Workflow Schritte 18 und 21–25, der Erstbericht
und der unabhängige Nachreview. Die Vergleichsläufe fanden in einer separaten Wegwerfkopie statt.
[Erstbericht](2026-12-07-slice-228-code-review.md) · [Nachreview](2026-12-07-slice-228-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` auf dem korrigierten Implementierungsstand | Exit 0 auf `a4ea3bce431613c544e12acbfcd3fb7bf95936e7` in 71,36 s. Der Lauf übernahm 39 von 44 Einheiten, meldete 496 Vertragsfälle `PASS` und erneuerte die drei Stempel in `d3096a57`. Architektur- und SOLID-Prüfung meldeten 0 Befunde. Log `open-iam-slice-228-fixed-gates.log`. |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | Je Exit 0 auf `a4ea3bce431613c544e12acbfcd3fb7bf95936e7`. Die Logs `open-iam-228-final-durchstich.log`, `open-iam-228-final-durchstich-keycloak.log` und `open-iam-228-final-durchstich-ganzer-weg.log` melden `BUILD SUCCESSFUL`. |
| `make architecture-check` mit zusätzlicher Produktionskante aus `blf-testing` | Exit 2 auf `a4ea3bce`. Ein Befund `shape-unlisted` an `blf/testing/blf-testing/build.gradle.kts` Zeile 5 nennt die zusätzlich eingetragene `implementation(project(":blf-model-tests"))`. Log `verbraucherkante.log`. |
| `make test` mit zusätzlicher Ressource im Hauptquellsatz | Exit 2 auf `a4ea3bce`. Gradle brach beim Einlesen mit `blf-model-tests: Hauptquellsatz muss leer sein` und Gradle-Exit 1 vor der Stempelplanung ab. Log `hauptquellsatz.log`. |
| `make test` mit zusätzlicher Testkante aus der Referenzanwendung | Exit 2 auf `a4ea3bce`. Gradle brach mit `:blf-model-tests darf keine Projektabhängigkeit sein (:referenzanwendung / testImplementation)` und Gradle-Exit 1 vor der Stempelplanung ab. Log `referenz-kante-endstand.log`. |
| `git diff --check ade2281a d3096a57` | Exit 0, leere Ausgabe im Verifier-Kontext. `a4ea3bce..d3096a57` ändert drei Stempeldateien. |

Die drei eigenständig gefahrenen Negativproben endeten als Prüfreihe mit Exit 0. Die Probeänderungen waren danach
vollständig zurückgenommen. Die Logs liegen unter `/tmp/open-iam-228-probe/`.

## DoD-Konformität

| DoD aus §2 | Befund |
|---|---|
| Unveränderte Modelltests auf JDK 21 und 25, Produktionsabhängigkeiten und veröffentlichte API | Der Gesamtdiff erfasst fünf `R100`-Renames. Produktionsquellen und Build-Datei von `blf-model` sind unverändert. Der Abgleich der ausgeführten JUnit-Identitäten gegen `4eacb645` ergibt je JDK dieselben 26 Fälle ohne Auslassungen, Fehler oder Doppelungen. |
| Internes Projekt, genau die Testabhängigkeit auf `blf-model` und keine Verbraucher | Das interne Projekt nutzt `openiam.library`, seine Projektkante lautet `testImplementation(project(":blf-model"))`. Architekturprüfung und Gradle-Prüfungen decken die unerlaubten Produktions- und Testkanten ab. Der Hauptquellsatz bleibt leer. |
| Test- und Produktionsänderung trennen Hashes und Testeinheiten, Stempel und Testkit-Berichte | Die alten beiden Modelltest-Stempel sind entfernt, die neuen stammen aus erfolgreichen Läufen. Die Teständerung ändert allein die zwei neuen Modelltest-Stempel. Die Vertragsberichte enthalten 496 erfolgreiche Fälle. In der Produktionsprobe fahren beide Modelltest- und beide `blf-testing`-Einheiten mit neuen Hashes. Beide Testkit-Berichte werden frisch erzeugt. |
| `make gates` grün | Auf `a4ea3bce` mit Exit 0 belegt. Der Stempelcommit `d3096a57` enthält die erzeugten Dateien und bildet den Ausgangspunkt der unabhängigen Vergleichsläufe. |
| Unabhängiger Review unter `docs/reviews/` | Der Erstbericht dokumentiert F-1 und F-2. Der Nachreview zu `a4ea3bce` bestätigt deren Behebung ohne neuen Befund. `spec/` ist im Slice-Diff unverändert. |
| Doku-Update bei öffentlichem Vertrag oder Sensorbindung | Die Entwickleranleitung und die Sensorbeschreibung führen das interne Testprojekt, die Stempelkennungen sowie die Gradle- und Architekturgrenze. [Anleitung](../developer/bauen-und-testen.md#stempel-der-test-tasks) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Closure-Notiz mit Steering-Loop-Lerneintrag | §7 enthält Platzhalter. Planner-Closure. |
| Beobachtungs-Register | §7 enthält einen Platzhalter für Registerbeleg oder Angabe ohne Beobachtung. Planner-Closure. |
| Jedes Risiko aus §6 mit Ausgang | Die drei Ausgänge stehen aus. Planner-Closure. |
| Anker, Folge-Slice und Register verknüpft | In der Planner-Closure zu vervollständigen. Die nächste Welle-Closure prüft die Paarungen. |

## Hash-Vergleich

Die drei Läufe verwenden `make gates` und die feste Stichprobe `test-blf-api-jdk21,test-blf-api-jdk25`.
Für die Teständerung wurde allein die Diagnosemeldung einer vorhandenen Assertion ergänzt. Für die anschließende
Produktionsprobe blieb diese Teständerung bestehen. Gegenüber dem vorangegangenen Lauf änderte sich nur der
Meldungspräfix im privaten Parser von `JsonReader.kt`. Die Probeänderungen gehören zum Wegwerfarbeitsbaum.

| Lauf | Zeit | Gefahren / übernommen von 44 | `blf-model-tests` JDK 21 / 25 | `blf-testing` JDK 21 / 25 |
|---|---:|---:|---|---|
| Warmkontrolle `d3096a57` | 93,87 s | 2 / 42 | übernommen, `81a2de4d` / `0322ebb7` | übernommen, `a8557b51` / `94128ab8` |
| Teständerung | 56,54 s | 4 / 40 | gelaufen, `b2b09be7` / `53408fd4` | übernommen, `a8557b51` / `94128ab8` |
| Produktionsänderung | 606,48 s | 36 / 8 | gelaufen, `51d5e4be` / `bb32cadf` | gelaufen, `db219c8f` / `6ba60ed4` |

Das Modell-JAR behält zwischen Warmkontrolle und Teständerung den SHA-256-Wert
`e21ad5a1c3c591c5009911b875ed3ead0f4b23fa295c3f4f039ddc6ef1f8bc92`.
In der Produktionsprobe lautet er `25a021c48ec209e7bbab2173999b937bc228859eeea348fba08b53a6a4614e5d`.

Alle drei Vergleichsläufe endeten mit Exit 0 und je 496 bestandenen Vertragsfällen. Die vollständigen
Eingangs-Hashes stehen in den Logs `warm.log`, `testdelta.log` und `produktdelta.log`.
`modellfaelle.tsv` hält die Fallidentitäten je JDK fest, `testdelta-stempel.txt` die beiden vom Testlauf
geänderten Stempeldateien.

## Plan gegen Diff und Entscheidungen

Der Diff entspricht den in §3 geplanten Änderungen an Gradle-Einbindung, Architektur-Sollform, Testquellen,
Stempelbestand und Dokumentation. `blf-model-tests` liegt außerhalb der Liste publizierter Artefakte. Die
bestehende Hüllenbildung, Hash-Funktion und Behandlung von Fehlläufen aus `slice-227` bleiben in Kraft.
[SPEC-107](../../spec/specification.md#spec-107--blf-modulmatrix) ·
[SPEC-279](../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis).

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md#entscheidung) | Die Trennung von internen Gradle-Projekten und publizierten Maven-Artefakten bleibt gewahrt. BOM, veröffentlichte Modulmatrix und ABI werden vom Diff nicht berührt. |
| [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md#entscheidung) | Das Standardprofil bindet `jvmMatrixTest` für JDK 21 und 25. Der Testfallabgleich erfolgt je JDK. |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md#entscheidung) | Die wirksamen Eingänge ändern sich durch die Gradle-Projektgrenze. Die Hülle jedes Projekts bleibt vollständig. Passende Stempel werden mit Herkunft übernommen und die beiden alten Modelltest-Stempel sind aus dem Bestand entfernt. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) | Änderungen an Gradle- und Architekturdateien machen die drei Durchstich-Läufe nach Nr. 3 a) zur Pflicht. |

## Befunde und Verdikt

Die fachlichen Lieferpunkte, der unabhängige Review und alle Pflichtläufe sind belegt. Für die fachliche
Lieferung bleibt kein Befund offen. Die Integration auf `main` und der Nachweis des integrierten Stands folgen
vor der Planner-Closure. In der Closure stehen Lerneintrag, Registerbeleg, die drei Risikoausgänge und die
Verknüpfungen aus §2 aus.
