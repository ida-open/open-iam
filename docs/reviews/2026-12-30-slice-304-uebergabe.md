# Slice 304 · Übergabe des Implementers an das Review

Review-Kopf `9e20338983e90a392379fb6523f213af03f5a6f7`. Zweig `slice-304`, Arbeitsbaum
`/Development/ida-open/open-iam-304`.
Der Plan liegt unter `docs/plan/planning/in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md`.
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz).
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md).

## Umfang

* Lokaler Port im Modul blf-engine. Prüfung des gedachten Stands, Vorbedingungen, Schema, Regelwahl und Wirkung,
  Eingaberechte und Audit. Der Objektbefehl und die Prüfung verwenden die Auswertung der Validierungen gemeinsam.
* Testkit, Double und Beispieladapter prüfen die Regelkennung. Eine UUID, der registrierbare Typ und zulässige
  Abweisungscodes tragen dieselbe Vertragswelt im Speicher und mit dem produktiven Katalog.
* Die Basiskomposition startet im Konstruktor. RuntimeBinding wird für einen Start reserviert, dann einmalig an den
  lebenszyklusgesicherten Port gebunden. Der zweite Einstieg hat den Port bereits vor initialize.
* 316 hat die gemeinsame Komposition und die beiden JVM-Konstruktoren ausdrücklich zur Bearbeitung an 304 übergeben. Die
  Integration auf main folgt 648 → 316 → 304 → 562 gemäß §4.

## Zwischennachweise

* Zusatzfall BLR-SC-03 im Testkit des Abzugs auf bc159c9f0 und im damaligen Entwicklungsstand. Vor der Korrektur des
  Beispieladapters scheiterte make test an seiner leeren Antwort bei einer nicht geführten ruleId auf JDK 21 und 25.
  /tmp/304-prep.log und /tmp/304-engine1.log.
* make -k solid-check test contract-test spec-abdeckung in eigenem Arbeitsbaum auf da9dbf413 mit eigenem Cache, Exit 0.
  637 Vertragsfälle bestanden, solid-check und specrelevante Tags ohne Befund. /tmp/304-engine2.log. 300 % CPU,
  MemoryMax 5 GiB bei 31 GiB Host, 0,05 s Wartezeit, 499,83 s Laufzeit. Dies ist ein Zwischennachweis vor Integration
  der 316-Grundlage.
* Gezielte Unit-Proben auf 4a3f629e0 mit eigener Kopie und eigenem Cache. make test mit Klassenauswahl im Probeskript.
  Die Auswahl ist vom Stempellauf getrennt. Nur in der Kopie. Testberichte und Diffs in /tmp/304-mutation-u*/,
  Gesamtprotokoll /tmp/304-units.log.

### Nachweise aus den Mutationen

* Klassenauswahl und Diffs je Gruppe in `/tmp/304-mutation-<Name>/`, jeweils mit `commit`, `filter.diff`, `change.diff`,
  `run.log`, `test-TEST-*.xml`. Der gefilterte Lauf ist ein einzelner JDK-Lauf. Nur die XML mit dem Präfix `test-TEST-`
  tragen ihn. Dateien mit Präfix `testJdk25-` kommen aus dem unmutierten Vorlauf. Es werden keine Stempel aus der Kopie
  übernommen.
* `ugreen` auf 4a3f629e0 Exit 0. `u1` bis `u4` jeweils Exit 2 wegen roter Assertions. /tmp/304-units.log, mit 300 % CPU
  und 5 GiB, Wartezeit 0,03 s, Gesamtzeit 389,13 s.
* `moregreen` auf 3b71b42e9 Exit 0. `u5` bis `u8` jeweils Exit 2 wegen roter Assertions. /tmp/304-more.log, mit 300 %
  CPU und 4 GiB, Wartezeit siehe Protokoll, Gesamtzeit 352,93 s.
* E1 in u1 meldet OBJECT_NOT_FOUND vor ACCESS_DENIED. E2 in u1 meldet nur die erste Abweisung. E3 in u2 liefert ein
  Ergebnis trotz Fehler. E3a in u1 übernimmt den gespeicherten Wert, in u6 fehlt der unabhängige Vergleich neben dem
  Typbefund. E4 in u1 lässt den Fehler der Auswertung bzw. einen Treffer trotz fehlender Eingaberechte durch. B1 in u1
  antwortet trotz verkürztem Schrittbudget.
* E5 in u1 lässt den entfernten Wert stehen, in u3 bleiben gespeicherte Werte, in u6 und u7 gelangt eine ungültige
  Vorgabe an den Ausdruck. E6 in u4 ignoriert die Regelkennung und liefert [z, a] statt [a], in u7 entstehen trotz
  ungültiger Regelwahl zwei Auditereignisse. E7 in u1 meldet [a, z] statt [z, a]. E9 in u6 verwendet den gespeicherten
  Wert. E12 in u1 lässt das Ereignis des Fehlerfalls aus, in u3 steht der Typfehler vor ACCESS_DENIED.
* L1 lokal in u8 auf 3b71b42e9 meldet im zweiten Aufruf [assign] statt [publish, assign]. Der Aufbau weist im selben
  Aufruf die Rollenzuweisung und die Abhängigkeiten über den lokalen Port nach.
* Die Dokuprüfung meldete drei zu lange Planzeilen. Auf 17140d830 mit der vorbereiteten E2E-Dokumentation ist make
  docs-check-host grün, /tmp/304-doc2.log.

* `lastgreen` auf 17140d830 Exit 0. `u9` bis `u11` jeweils Exit 2. /tmp/304-last.log, mit 300 % CPU und 4 GiB,
  Gesamtzeit 220,27 s. E9 in u9 endet mit EVALUATION_ERROR bei Token ohne Eintrag. E6 in u9 fehlt die Abweisung der
  unbekannten Regel, in u10 steht die Regelwahl vor der Berechtigung. E5 in u10 verändert die Simulation den Speicher,
  in u11 erreicht der falsche Typ die Auswertung.
* `hgreen` auf 86a9f4188 Exit 0. `hidden` Exit 2, nur der neue Fall wird rot, wenn die Kardinalität das verborgene Ziel
  mitzählt. /tmp/304-hidden.log, mit 300 % CPU und 4 GiB, Gesamtzeit 111,49 s.

### Vorprüfung und verbleibende Schritte

* Im eigenen Baum `../open-iam-304-preflight` auf 3b71b42e9 haben `make test`, `make contract-test`,
  `make spec-abdeckung` und `make coverage-check` bestanden. Im selben Aufruf
  `make -k hooks-install test contract-test spec-abdeckung coverage-check docs-check-host solid-check` Exit 2 wegen zu
  langer Planzeilen und hoher Komplexität von RuntimeChange.plan. /tmp/304-preflight.log, 300 % CPU, MemoryMax 5 GiB,
  777,02 s. Der korrigierte Stand 86a9f4188 besteht `make -k solid-check docs-check-host` mit Exit 0 in diesem Abzug.
  /tmp/304-preflight2.log, 300 % CPU, 4 GiB, 47,87 s.
* Auf 3b71b42e9 enthält die Matrix für
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  Happy, [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  Happy und [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) je einen bestandenen
  Unit-Fall, für SPEC-025, SPEC-029, SPEC-033 und SPEC-456 jeweils mindestens einen. Die finale Matrix und die Stempel
  erzeugt ausschließlich der vollständige Lauf nach der Integration.

### Übergabe der Bindung

* Sicherung aller offenen Vorarbeiten als Patch und Pfadkopien außerhalb des Baums. Übernahme des Hauptzweigs f83995433,
  danach von 8cae16e5624ecec00c35b9337647b2ea7bfbd781 in dee8f5fd0. Git-Blobs aus §4 vor eigener Änderung in Git und im
  Arbeitsbaum bestätigt. In Evaluator.kt stehen invalid und rule/open nebeneinander, die neuen Verwendungen von rule in
  648 bleiben erhalten. Die Sensorzeilen von test und contract-test führen die Ergänzungen beider Zweige.
* OriginalStateRecording.inputs aus 69cbeb39f ist die einzige folgende Änderung an der Solltabelle bis zur Bindung.
  4d72e8cd4 kürzt die Zeile im Index. Beim Zusammenführen die Archivangaben erhalten.
* 8c1b7a70a bindet den Port beider Einstiege und ergänzt die PostgreSQL-Fälle. 5a76a17ad erweitert den Negativfall des
  Lebenszyklus an allen vier Operationen. Die Bindung prüft die einmalige Registrierung bei der Reservierung. Die
  Freigabe erfolgt nach moduleRegistry.start. Bei fehlgeschlagenem Start bleibt der Port ungebunden. Ein gebundener Port
  prüft den Lebenszyklus in den vier zugrunde liegenden Implementierungen.

### Bindung und Vorprüfung

* GetrennteArbeitsbäume mit getrennten Caches, keine Übernahme von Stempeln aus den Prüfkopien. Laufprotokolle
  /tmp/304-descriptors.log und /tmp/304-proof2.log. 31 GiB RAM, 20 logische CPUs, 300 % CPU, MemoryMax 4 GiB. Nur make,
  MemoryMax, CPUQuota und Timeout im Scope, Buchung unter /run/user/1000/adr239-host.
* make -k process-proof-check solid-check docs-check-host auf 8c1b7a70a, Exit 2 nach 239,29 s mit 0,05 s Wartezeit. Nur
  die beiden Konstruktoren fehlen und stehen mit RuntimeBinding zusätzlich auf beiden JDKs. Die Dokumentation meldet
  eine lange Zeile im Plan, solid-check 0 Befunde. Vollständige Zeilen aus dem Konstruktorpaar von actual.tsv
  verglichen. 21 und 25 haben identische JVM-Einträge. Jede Gesamtmenge passt nach dem Ergänzen mit den JDK-spezifischen
  Einträgen. OriginalStateRecording.inputs unverändert. d1dac4b4c nimmt die zwei Zeilen auf. make -k docs-check-host
  architecture-check process-proof-check auf 1e2b9597a Exit 0 nach 101,82 s.
* Gezielte E2E-Proben getrennt in probe-304-e2e. Zwei Filter ausschließlich im Abzug. make e2e-embedded. Beim Erstlauf
  8c1b7a70a war der Vertragslauf grün. Drei weitere Tests scheiterten an HIDE für object.read und pseudonym.query.
  968b14c4a verwendet DENY für beide, wie SPEC-382 Nr. 1 b) vorgibt. Alle 10 RuntimePostgresTest-Fälle grün. Der
  erweiterte Vertragsfall benutzte vor der Initialisierung einen verbotenen Verbindungsaufbau. Der Konstruktor öffnet
  den Vorrat selbst. 1d62c3f3e prüft den Zugriff beim Ausleihen. Die 11 JUnit-Fälle einschließlich RuntimeScenarios.run
  sind auf 1d62c3f3e mit demselben Filter grün, /tmp/304-mutation-egreen.

### E2E-Proben auf 1d62c3f3e

* Je Gruppe /tmp/304-mutation-<Name>/ mit commit, filter.diff, change.diff, run.log und durchstichTest-TEST-*.xml.
  Dieselbe Auswahl wie egreen. Das Filterpaar beschränkt allein die Ausführung im Mutationsabzug.
* e1 Exit 2, 9 von 11 rot. L1 beim Initialisieren anstelle der Sperre vor READY liefert validate ein Ergebnis. P1 und E4
  ohne Attributprüfung gelingt der Zugriff. V2 gelingt trotz Änderung ohne Simulation. E10 ohne Ladeaudit ist die
  Eintragsliste leer. E8 führt die ungefilterten Objekte und meldet restrictedToReadable = false. V4 lässt die
  abweichende Schemaversion an evaluate durch. N1 nimmt eine unzulässige Eingabekorrelation an. V3 liefert active statt
  old. P3 lässt den Vergleich ohne pseudonym.query zu.
* e2 Exit 2, 6 von 11 rot. E5 lässt den entfernten Wert stehen und liest die geplante Relation im alten Stand. E11
  erhält beim Befehl eine Abweisung statt der beiden der Laufzeit. E8 und V5 verlieren die abhängigen Objekte. P2 liest
  bei umgehängter Relation das frühere Ziel. E2 meldet einen einzelnen Schemabefund anstelle der Gesamtheit. P4 ohne die
  Eintragung für pin liefert validate trotz des injizierten Ausfalls ein Ergebnis.
* e3 Exit 2, 4 von 11 rot. V1 hält das gespeicherte Objekt für eine Anlage. V6 erteilt die Vorschau ohne das Leserecht
  am Ausgangsobjekt. Der Pfadfall reagiert zusätzlich auf die fehlende Objektprüfung beim Verwerfen des gespeicherten
  Zustands. E9 bricht beim TOKENIZED-Wert ohne Eintrag mit EVALUATION_ERROR ab.
* e4 Exit 2, 4 von 11 rot. E4 überspringt die Rechte an den zur Neuberechnung gelesenen Werten. E7 liefert [a, z]
  anstelle von [z, a]. Auch die Vorschau aller Wertformen und BLR-SC-03 schlagen wegen der falschen Reihenfolge an.
* egreen und e1 bis e4 zusammen 773,06 s bei 0,03 s Wartezeit und MemoryMax 4 GiB zzgl. 3 GiB für die Dienste. 300 % CPU
  für den Scope. /tmp/304-batch2.log mit den gleichzeitig laufenden Targets, CPU-Zeit, Drosselung und Reservierung. Im
  Mutationsabzug sind die Dateien je Durchgang wieder auf dem Commitstand, das Filterpaar bleibt bis zum Ende der Probe.
* e5 Exit 2, 5 von 11 rot. E5 isoliert das nicht entfernte Attribut bei sonst richtig geplanter Relation. E10 prüft die
  fehlerhafte Zuordnung der Korrelation. V3 und BLR-SC-03 erhalten bei einer nicht geführten Regel eine Antwort. P3
  meldet den falschen Audit-Grund OBJECT_NOT_FOUND.
* e6 Exit 2, 2 von 11 rot. E10 lässt allein evaluate ohne Ladeaudit. Die Einzelprüfung mit single() findet kein Element
  nach dem Aufruf. E9 verlangt die Gleichheit des vorgeschlagenen Tokenwerts ohne Tresoreintrag, die Probe erhält false.
* e5 und e6 zusammen 315,16 s bei 0,04 s Wartezeit, gleiches Profil, /tmp/304-batch3.log. Durch Vergleich beider Dateien
  mit egreen sind identischer Prüfstand und unveränderter Filter belegt. Der saubere Arbeitsbaum für diese Messungen ist
  abgebaut, der Zweig probe-304-e2e ist erhalten.

### Prüfkopf für das unabhängige Review

* Direkter Diff gegen den übergebenen Produktstand von 316 mit
  `git diff 8cae16e5624ecec00c35b9337647b2ea7bfbd781..9e20338983e90a392379fb6523f213af03f5a6f7`. Darin liegen zusätzlich
  die vorherige Planübergabe über main f83995433 und die Ergänzungen der Sollform für OriginalStateRecording.inputs samt
  Sensoren aus 69cbeb39f und 4d72e8cd4. Der Teil ab der Bindung liegt in `git diff 4bb635a5c..9e2033898`. Die
  Vorarbeiten im Kern und Testkit sowie RuntimeBinding.kt stehen im ersten Diff.
* `make -k test contract-test integration-test spec-abdeckung stempel-check gates` in open-iam-304 auf
  1d62c3f3e3bb7210571226ef6e9b861a045d4155 am 30.12.2026, Start 12:26:30 CET, Ende 12:45:55 CET. 0,025 s Wartezeit,
  1165,22 s Laufzeit, Exit 0. Rechner 20 logische CPUs, 31 GiB RAM. Scope 300 % CPU, MemoryMax 5 GiB, Dienst 200 % und 1
  GiB. Reservierung mit 2 GiB Reserve. Gemessen CPU-Zeit 1839,12 s, Drosselung 734,30 s, Speicherspitze 3918069760
  Bytes. Gleichzeitig 304 E2E-Proben, 316 Gates und E2E-Vorlauf sowie zeitweise 648 Tests und Gates, 304 E2E-Vorlauf.
  Vollständiges Protokoll /tmp/304-gates1.log, die drei Prüfbäume besitzen separate physische Gradle-Verzeichnisse.
* Die Testmatrix auf JDK 21 und 25 lief grün. 637 PASS im Vertragsbericht (484 blf-testing, 153 open-iam-testing).
  Integration 5 PASS, die beiden DDL-Einheiten übernommen, drei Integrationen Archiv, PostgreSQL und Keycloak neu
  getestet. Stempelprüfung einschließlich Selbstprobe grün. Keine fehlende Einheit. solid-check 0 Befunde,
  process-proof-check 0 Befunde je JDK, Architektur und Umzugsbilanz 0 Befunde. Alle 23 Module über der jeweiligen
  Schwelle. blf-engine 97,1 % Zeilen und 85,6 % Zweige, referenzanwendung 85,9 % Zeilen und 73,3 % Zweige.
* `make spec-abdeckung` 4915 getaggte Fälle und 0 Befunde.
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  Happy, [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  Happy und [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) tragen je einen bestandenen
  Unit-Fall. SPEC-025 und SPEC-029 je zwei, SPEC-033 einen, SPEC-456 27. Keines dieser sieben Kriterien steht unter
  „Ohne Nachweis“. Die Matrix zählt bei E2E nur Tags. Der tatsächliche Lauf gilt zusätzlich. Nur Matrix und durch diesen
  Lauf erzeugte Stempel stehen in 9e2033898.
* Keine Portänderung in blf-api oder iam-api durch 304. Die Bedienungsanleitung in docs/user/regelpakete.md und der
  Sensorindex beschreiben die Bindung und die Prüfungen. Die für andere Slices abgegrenzten Aufgaben aus §1 und „Benannt
  statt gebaut“ in §3 bleiben dort. Die Initialisierung der weiteren verteilten Komposition und die abgeschlossenen
  Einzelkomponenten analyzeDependencies und findByAttribute sind eigenständige Gegenstände. AttributeSelection.kt teilt
  die Bildung des Auditereignisses mit dem neuen Port.
* Ein Punkt für das Review ist die Formulierung „denselben Stand“ im KDoc von RuleRuntime.kt. Der Aufruf verwendet pro
  Versuch eine Transaktion mit dem berechneten Objektbild und den zugehörigen Regelständen. Die Basiskomposition bindet
  bei Modell-Policy rightsSnapshot, bei eigener Policy den vorhandenen UnitOfWork mit READ COMMITTED. Eine Zusage
  identischer PostgreSQL-Snapshots über mehrere SELECTs träfe daher nicht für jede Policy zu. Die Eingrenzung des KDoc
  ist beim Abgleich mit der Koordination benannt.
* Die drei Lieferpunkte sind in der Implementierung mit den Fällen aus §3 hinterlegt. Einheitentest und Mutationen
  stützen die gemeinsame Regelprüfung (E1 bis E4, E9, E11, V1, V4), Simulation und deren Sichtbarkeit (E5 bis E10, E12,
  V2 bis V6, P1 bis P4) sowie Bindung (L1, N1, B1). Zu den drei Risiken aus §6 halten E8 die reduzierte Objektliste, V5
  die unveränderten Tabellen und den leeren Aufrufspeicher der Prozessausführung sowie E11 die Abweisungen am Befehl und
  an der Vorschau. Die endgültige Bewertung und die Häkchen liegen bei Verifikation und Closure.
* Vor einer Integration von 304 in main bleibt die erneute Übernahme des integrierten Standes von 316 mit Abgleich von
  Komposition und JVM-Formen und `make gates` nach §4 Pflicht. Die Abschlussläufe aller E2E-Targets bleiben gesondert
  nacheinander bei der Closure. Kein Push. Kein Review oder Verifierurteil des Implementers.

### Ungefilterter Vorlauf zur Review-Übergabe

* `make e2e-embedded` im sauberen getrennten preflight-304 auf 1d62c3f3e3bb7210571226ef6e9b861a045d4155, Exit 0. 90
  JUnit-Dateien mit 470 Tests, 0 Fehler, 0 Fehlschläge und 0 übersprungenen Fällen. RuntimeContractPostgresTest und alle
  zehn RuntimePostgresTest-Fälle enthalten. REG-E2E-012, E2E-019, SEC-79 und die beiden Aufrufe für E2E-039 sind auf
  dieser Stufe ausgeführt. Der Prüfkopf 9e2033898 ergänzt gegenüber dem Lauf allein die generierten Stempel und Matrix.
* Gesicherter, vollständig gegen die Quelle verglichener Beleg /tmp/304-full1-evidence/lauf.tsv mit junit/ daneben.
  runId openiam-durchstich-514763-6852. artifactDigest
  sha256:6de680929f45edbde1ba5bd32200b59871976e83ce3138fbecff66a3f4f083cb. Protokoll /tmp/304-full1.log und Dienste
  /tmp/304-full1-services.log.
* 30.12.2026 CET. Anfrage 12:31:02, Start 12:35:05 nach 243,14 s, Ende 13:08:08, Dauer 1982,89 s. 20 logische CPUs, 31
  GiB RAM. Scope 300 % CPU, MemoryMax 4 GiB, je Dienst PostgreSQL 200 % und 1 GiB sowie Archive je 100 % und 512 MiB.
  Zusammen 7 GiB. CPU-Zeit 999,56 s, Drosselung 50,71 s, Speichermaximum im Scope 2531020800 Bytes. Gleichzeitig 304
  Gates, gefilterte Proben in probe-304-e2e und 316 E2E, später auch 648 Gates. Die Teilnehmer haben getrennte Caches,
  Arbeitsbäume, Compose-Projekte und Dienste.
