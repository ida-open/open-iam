# Slice 304 · Korrekturen zur Nachschau

Bezug sind der Prüfkopf `9e2033898` und der Bericht unter `/tmp/304-review.md`. Nach der Übernahme von
`1e2c63f29` einschließlich `1526f438a` liefen die Gates auf `46af8d191` erfolgreich, Stempel `7bcdf909a`.
Der Korrekturplan mit Umzugstabelle steht in `d632dcb7b`, der reine Umzug in `70ee1ba9c`. Der neue Aufbau
und seine roten Fälle stehen in `68532206f`. Die Korrekturen am Produkt und die ergänzten E2E-Fälle sind
in `cf0b007ac`, die Links auf die Testentscheidungen in `639022cbd`.

| Befund | Korrektur | Gegenprobe |
|---|---|---|
| F-1 | Die Simulation bestimmt die für Berechnungen relevanten Positionen und prüft das Recht am Altwert vor dem Vergleich. Das gilt auch beim Entfernen und bei fehlendem Altwert. Selbst vorgegebene Werte ohne Altwertvergleich bleiben frei. Genannte pseudonymisierte Positionen zählen als Änderung. | `RuntimeBoundaryTest` vergleicht fehlende, entfernte, gleiche und unterschiedliche Vorgaben, auch bei `DENY` und `HIDE`. „trace“ fragt mit und ohne Leserecht an den abhängigen Objekten sowie an der Quelle. Auslegung unter `/tmp/304-architect.md`. |
| F-2 | Der Vertrag von `RuleRuntime` beschreibt die gemeinsame Transaktion. | Abgleich mit der Isolation bei eigener Policy in der Basiskomposition. |
| F-3 | Beim Prüfen der Pfade bleibt über der Eingabegrenze die Identität des Ziels erhalten. Das ermöglicht Rechteprüfung und Abfrageaudit vor dem Budgetfehler. Am Pfad gilt der Fehler beim Zugriff des Auswerters. | Kleines und großes Ziel bei `object.read` und `attribute.read`, jenseits der Grenze mit Berechtigung und je mit Ablehnungsaudit. |
| F-4 | Berechnung und Simulation teilen Wandlung und Prüfung des Zielwerts. | `DECIMAL(3,1)` akzeptiert 99 und weist 1000 vor der Entscheidung ab. |
| F-5 | Die Unit-Fälle in `blf-testing` setzen auf `EngineWorld` und beobachten die Aufrufe von `MemoryPolicyData`. | Die Speicherports durchlaufen die Vertragsfälle. Der reine Umzug und seine Bilanz liegen vor. |
| F-6 | Die PostgreSQL-Fälle nennen die Anforderungen mit Kriterium sowie die Katalogkennungen. | Generierte Fallliste und Matrix. |
| F-7 | N1 vergleicht alle mandantenbezogenen Tabellen einschließlich Outbox. P2 prüft das gespeicherte Pfadziel zusätzlich ohne Simulation. | „correlation“ und „paths“. |
| F-8 | Die Verweigerung von `object.read` nutzt `DENY`. | Die Mutation rev2 zählt ein verweigertes Ziel bei der Kardinalität mit. |
| F-9 | Jeder neu bestimmte Wert wird für die beiden Lesesichten abgeglichen. Die weitere Auswertung erhält bei einem Unterschied einen unbestimmten Wert. | Entscheidung und Aktion mit demselben Ergebnis von `exists` und abweichenden Zwischenwerten. |
| F-10 | Die vier beanstandeten Zeilen sind gekürzt. | Die im Hauptquelltext von BLF geänderten Zeilen halten 120 Zeichen ein. |

## Unit-Gegenproben

Alle Verzeichnisse `/tmp/304-reprobe-<Name>/` enthalten Commit, Änderung, Testfilter, Protokoll und JUnit-XML.
Der Arbeitsbaum `open-iam-304-rev` hat seinen eigenen Gradle-Cache und seine eigenen Dienste. Auch die Auswahl
per Testfilter bleibt im isolierten Prüfbaum.

| Probe | Ergebnis |
|---|---|
| first, 68532206f | 18 Fälle, genau die vier neuen Fälle rot. Bei F-3 steht `EVALUATION_BUDGET_EXCEEDED` anstelle von `ACCESS_DENIED` im XML. |
| revgreen, cf0b007ac | Alle 18 Fälle mit demselben Filter grün. |
| rev1 | Ohne den Schutz des Altwerts, den Vorrang der Rechte, die Zielwertprüfung und den Vergleich der Zwischenergebnisse scheitern die vier neuen Fälle erneut. |
| rev2 | Die vorgezogene Gleichheitsprüfung und die Zählung des verweigerten Ziels brechen die Fälle zu F-1 und F-8. |
| rev3 | Fehlt das Audit einer abgewiesenen Abfrage, scheitern der Größenvergleich und zwei weitere Fälle. |

Die Mutationen u1 bis u11 der Erstübergabe liefen mit der neuen Testbindung in `blf-testing` erneut.
Die jeweilige Änderung und der identische Filter stehen neben den XML-Berichten. Die drei ergänzenden
Gegenproben rev1 bis rev3 und die Wiederholungen liefen gemeinsam in 841,24 Sekunden bei einem Speichermaximum
von 2.278.350.848 Byte im Scope mit 4 GiB und 300 Prozent CPU. Laufprotokoll `/tmp/304-repeatrev.log`.

| Probe | Rote Fälle | Betroffene Klassen |
|---|---|---|
| u1 | 14 | RuntimeBoundaryTest, RuntimeSimulationTest, LocalRuntimeTest, RuleRuntimeTest |
| u2 | 13 | LocalRuntimeTest, RuleRuntimeTest, RuntimeBoundaryTest, RuntimeSimulationTest |
| u3 | 12 | LocalRuntimeTest, RuleRuntimeTest, RuntimeBoundaryTest, RuntimeSimulationTest |
| u4 | 2 | RuleRuntimeTest, RuntimeSimulationTest |
| u5 | 4 | RuleRuntimeTest, RuntimeSimulationTest, RuntimeBoundaryTest |
| u6 | 4 | RuleRuntimeTest, RuntimeSimulationTest |
| u7 | 2 | RuntimeSimulationTest |
| u8 | 4 | LocalRuntimeTest, RuleRuntimeTest, RuntimeBoundaryTest |
| u9 | 2 | RuleRuntimeTest, RuntimeSimulationTest |
| u10 | 6 | RuleRuntimeTest, RuntimeSimulationTest, LocalRuntimeTest, RuntimeBoundaryTest |
| u11 | 2 | RuntimeSimulationTest |

## Gemeinsamer Stand und Prüfungen

Direkter Vergleich `git diff cee6dedbdfa66862b50eec1c67d32d8533b746b3..49d3e5d8b1e231cdf67c4f4065c122634c8ee8b3`.
Die Übernahme von `main` nach 648 und 316 änderte allein `docs/`. Der Prüfkopf unterscheidet sich vom E2E-Stand
`639022cbd` ausschließlich in `docs/` und `stempel/`. Die beiden Blobs der Übergabe blieben gegen `9e2033898`
bytegleich. `Basiskomposition.kt` hat Objekt `917713c7dc5116d02d8144ea7adba32d7d144d5e`,
`tools/repo/process-proof/soll.tsv` hat Objekt `2aedde300a103a5f4481503c8a8ab5a03523b3b3`.

* Die statische Vorprüfung meldete die Komplexität von `resolveOne` und drei nicht verlinkte ADRs.
  `PathInput` führt nun die Größenbegrenzung des Pfads aus. Die Verweise im Plan sind aufgelöst.
* `make -k test contract-test integration-test spec-abdeckung stempel-check gates` bestanden am 30.12.2026 auf
  `639022cbd` in 1.135,77 Sekunden, Protokoll `/tmp/304-gates3.log`. Der Lauf erzeugte die Änderungen der Matrix und
  der Stempel in `c819f59d8`. Je JDK liefen die betroffenen Testeinheiten, 37 von 53 Einheiten wurden übernommen.
* Dasselbe Kommando auf `49d3e5d8b` nach Einzug von `cee6dedbd` in 249,88 Sekunden bestanden, Protokoll
  `/tmp/304-gates4.log`. 53 von 53 Testeinheiten übernommen, 637 Vertragsfälle und fünf Integrationseinheiten
  bestanden. Die Matrix enthält 4919 Fälle mit Kennung, 566 Festlegungen ohne Nachweis und keinen Befund.
  Die Fallliste führt zu jedem der zehn Fälle von `RuntimePostgresTest` eine fachliche Anforderung mit Kriterium.
  `solid-check` und die 3968 Quell- und JVM-Formen ohne Befund. In `blf-engine` wurden 97,1 Prozent der Zeilen und
  85,8 Prozent der Zweige erreicht. Die Umzugsbilanz gegen `cee6dedbd` zählt 5304 Fälle an der Basis und 5333 im
  Arbeitsbaum, keinen bilanzpflichtigen Altfall und keine Befunde. Die neuen Fälle aus der Umzugstabelle bleiben
  als Hinweise sichtbar. Der Lieferbaum ist sauber.

## Gegenproben mit PostgreSQL

Die Mutationskopie mit eigenem Cache hat nach Abschluss der Unit-Proben `639022cbd` übernommen.
Die beiden Laufzeitklassen werden in `tools/repo/gradle.sh` allein im Prüfabzug gefiltert.
Alle Belege liegen unter `/tmp/304-reprobe-<Name>/`. Die Proben verwenden `make e2e-embedded`.

* egreen besteht mit allen elf Fällen.
* er1 bricht die Abweisung des gleichen Kandidaten, die Pfadprüfung ohne Simulation und das Zustandsbild bei
  unzulässiger Korrelation. Der Aufbau entfernt hier in der Prüfkopie gezielt Outbox-Einträge. Es scheitern exakt
  die drei Assertions in „trace“, „paths“ und „correlation“.
* er2 bricht mit ausgelassener Altwertprüfung allein die Assertion in „trace“.
* e1 bis e4 wiederholen die Gruppen der Erstübergabe und liefern der Reihe nach neun, sechs, vier und vier
  Fehlfälle. Das Protokoll `/tmp/304-rend.log` schließt mit Exit 1. Nach den vier roten Gruppen verglich die
  Prüfsteuerung vor e5 den Stand mit dem älteren Erstbeleg. Der Nachlauf vergleicht gegen Commit und Filter
  des neuen egreen.
* e5 und e6 liefen nach erfolgreicher Prüfung des Standes und des identischen Filters mit den erwarteten fünf
  bzw. zwei Fehlfällen. Das Protokoll `/tmp/304-rend2.log` endet mit Exit 0 der Prüfsteuerung.

## Ungefilterter Vorlauf

Auf dem sauberen Stand `639022cbdb3b0eb5722f1e3f0ff27ee389478a6f` bestand `make e2e-embedded` mit
470 Tests in 90 XML-Berichten, ohne Fehler, Fehlschläge oder übersprungene Tests. Der Lauf
`openiam-durchstich-2080213-30014` verwendet Gradle 9.9.3 mit
`sha256:44327fbbefffe0c77948a30760520c63af0076c9fc25ba9e82c1e3a51e3168b0` als Artefaktkennung.
Die Berichte und `lauf.tsv` sind unter `/tmp/304-full2-evidence` gesichert und vor dem Entfernen des
Arbeitsbaums gegen das Original verglichen. Der Zweig `preflight-304-rev` bleibt erhalten.
`/tmp/304-full2.log` und `/tmp/304-full2-services.log` enthalten die Laufdaten des Scopes und seiner Dienste.

Am 30.12.2026 von 13:23:26 bis 14:02:46 MEZ betrug die Wartezeit 0,04 Sekunden und die Dauer 2359,99 Sekunden
auf einem Host mit 20 logischen CPUs und 31 GiB RAM. Der Prüfprozess lief mit 300 Prozent CPU und 4 GiB,
zusammen mit den Diensten waren 7 GiB gebucht. PostgreSQL hatte 200 Prozent und 1 GiB, die vier Archive
je 100 Prozent und 512 MiB. Der Prüfprozess nutzte 1634,40 CPU-Sekunden bei 156,39 Sekunden Drosselung und
einem Speichermaximum von 3.298.779.136 Byte. Zeitweise liefen parallel die Gates und Mutationsproben von 304
sowie Prüfungen von 316, 562, 572, 648 und 699 mit getrennten Arbeitsbäumen und eigenen Buchungen.

Prüfkopf für die unabhängige Nachschau ist `49d3e5d8b`.
