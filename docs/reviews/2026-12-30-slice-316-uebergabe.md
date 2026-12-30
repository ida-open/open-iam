# Übergabe von Slice 316 an Review und Verifikation

Zweig `slice-316` im Arbeitsbaum `/Development/ida-open/open-iam-316`, Anspruch `f0f58b843`, Plan
`docs/plan/planning/in-progress/slice-316-explizite-archivabschaltung-anbinden.md`.
Die fachlichen Zusagen betreffen [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) und
[ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).
Der Vergleich mit `f0f58b843` enthält den Planabgleich vor der Umsetzung, Code, Tests, Sensoren und Anleitung.
Die Commitangaben in diesem Arbeitsbericht bezeichnen den Prüfzweig. Bei der Integration sind die Belege
nach AGENTS.md §6 auf den gemeinsamen Stand zu beziehen.

## Lieferung und Grenzen

* Der BLF-Port bietet `ArchivePolicy`. `ArchiveSettings` vergleicht Schlüssel und Code. Der Start prüft zuerst die
  Portpflichten. Eine fehlende Bindung führt im aktiven Profil zu `PORT_NOT_CONFIGURED`, eine explizite
  Abschaltung mit Bindung zu `ARCHIVE_CONFIGURATION_INVALID`. Die Entscheidung verlangt einen gültigen Verweis und
  die ausdrückliche Kennung. Im aktiven Profil behält die Referenzanwendung ihre bisherige Kennung als Vorgabe.
* `ArchiveState` sperrt den Schlüssel auch bei leerer Tabelle, schreibt Zustand und Ereignis in einer
  Installationstransaktion und warnt nach dem Commit. Wiederanschluss prüft die Kennung anhand der Kette,
  entfernt die Zeile und warnt einmal. Erst dann folgen Anwenden, ggf. Prüfung der Ketten und Transport.
* `Basiskomposition` führt beide Betriebsarten über die gemeinsame Initialisierung. Nur `ActiveArchive`
  bindet die beiden Ablageports und den Transport. Die Zählung nutzt gespeicherte Löschungen und Vermerke
  in jeder Betriebsart. `RecordDurableMarkLedger.pendingCount` ist dafür auch der Komposition zugänglich.
* Die Tabelle gehört zu `blf-engine`. Für bestehende Datenhaltungen gibt es das generierte Migrationspaar
  `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/archive-state-upgrade/`
  mit `up.sql` und `down.sql`. Die Betriebsanleitung nennt `make module-origin-migrate`; die Vorwärtsmigration
  ist vor dem ersten Start auch im aktiven Profil erforderlich. Es wurde keine produktive Datenbank migriert.
* BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus wurde im Plan geprüft. FLC-SC-04 im Testkit erfasst
  Zeichen, Länge und die unzulässige Begründung bei aktiver Ablage. Das gebundene Double sowie
  `EntryViolationTest` decken dazu drei gezielte Defekte ab.
* E2E-029 belegt den Gegenstand dieses Slice bis auf die Mandantenlöschung (`slice-458`). `slice-522` übernimmt
  die vollständige Lebenszyklusmeldung, die Zugriffsgrenze vor und während der Initialisierung sowie E2E-043.
  Weitere Kompositionen, Einschränkungsprotokoll und Reparaturport bleiben gemäß §1 bei 512, 534 bzw. 590.
  Gemischte Betriebsarten mehrerer Instanzen und Rückstände, die ein Restore bei abgeschalteter Ablage entfernt,
  bleiben Betriebsgrenzen. Die Anleitung beschreibt diese im Abschnitt „Ohne Ablage betreiben“.

## Befunde aus der Umsetzung

Der erste Testlauf fand den nur innerhalb des Identity-Moduls erreichbaren Zähler. Der nächste Lauf fand die genaue
Anzahl der Transaktionen beim Start, die Schemaerwartungen, die Klasse des Registrierungsaufrufs und zwei
Testannahmen. Ein erneut übermittelter Restore schließt denselben betroffenen Mandanten ein, das Audit-Ereignis
bleibt einmalig. Beim Wiederanwenden einer Löschung entsteht auch ein ausstehender Protokolleintrag. Der
Wiederanschlusstest prüft dessen Zählung und separat die Zustellung der bereits ausstehenden Löschung.
Die Komplexitätsprüfung führte zur Trennung des aktiven Betriebs von der Komposition, der Betriebsfälle von den
übrigen Starttests und der Modulabfrage von der übrigen JDBC-Probe. Keine Ausnahmen oder Grenzwerte geändert.

## Prüfungen

Alle schweren Läufe gingen über make in eigenen systemd-Benutzerscopes mit CPU-, RAM- und Zeitgrenzen.
Die Logs dokumentieren Stand, Speicher, parallele Läufe und Dauer. Die Mutationstests nutzen einen eigenen
Wegwerfklon mit physisch getrennter Gradle-Ablage. Keine Mutation und kein Testfilter liegt im Lieferbaum.

* `make build-tools-verify` auf festem Stand, Exit 0 (`/tmp/316prep.log`).
* `make port-signaturen-schreiben integration-ddl-schreiben-blf-persistence-postgresql` zur Erzeugung des
  Signaturstands, der aktuellen Schema-Fixtures und des Paares.
* `make -k solid-check docs-check` auf `bf7b3b43a`, Exit 0 (`/tmp/316s3.log`).
* `make test` auf `bf7b3b43a`, Exit 0 (`/tmp/316u3.log`). Die beiden JVM-Ziele bestanden einschließlich
  der veränderten Referenztests. Belege aus diesem Lauf in `eaaa6a178`.
* Die erste PostgreSQL-Kontrolle (`/tmp/316m-first.log`) fand im Fall mit gemeinsamer Datenbank den erwarteten
  Konfigurationsfehler schon beim Bau des Ablageadapters. `79274fb0a` erzeugt den Adapter vor der gemeinsamen
  Nutzung und prüft nach Erzeugen der Tabellen sowohl einen erneuten Adapterbau als auch die Initialisierung
  des ursprünglich gebundenen Adapters. Die Korrektur betrifft allein den Test. Sie ist per Fast-forward aus
  der Prüfarbeitskopie eingebunden.
* `64706ff25` führt den Zweig mit `aa9515ec2` aus 648, 312 und 789 zusammen. Die Zeilen für Tests, Vertrag und
  Embedded-Lauf in `harness/README.md` verbinden die vier Änderungen. Die Beschreibungen und der Signaturstand
  wurden von git gemeinsam eingespielt.

## Rote Proben und Kontrollen

Zu jeder Kennung liegen unter `/tmp/316belege/<Kennung>/` die exakten Änderungen in `mutation.diff`, der
Filter in `filter.diff`, die make-Ausgabe in `make.log`, die JUnit-Berichte der ausgewählten Testklassen und
ein Auszug mit den roten Treffern in `red.tsv`. Vor jedem Wechsel wurden nur die eigenen
Mutationsdateien im Wegwerfklon auf `79274fb0a` zurückgestellt. Bei kombinierten Proben sind unten die einzelnen
getroffenen Fälle genannt. Alle Buchungen einschließlich Teilprüfungen stehen im Scope-Protokoll.

### PostgreSQL

Die erste Serie (`/tmp/316mp2.log`) verwendet `make e2e-embedded` mit dem Klassenfilter für
`ArchivabschaltungPostgresTest` (`/tmp/316m-filter.diff`). `egreen` bestand unverändert mit Exit 0 und sechs
grünen Fällen. Die reguläre Lieferung verwendet die unveränderten Make- und Gradle-Skripte.

| Probe | Änderung | Roter Fall |
|---|---|---|
| s134, S1 | Ohne Ports und ohne Angabe automatisch eine Abschaltung mit Verweis ergänzen | E2E-029 Zeile 95 erwartet InitializationFailed, Start gelingt |
| s1b, S1 | Bei Abschaltung ohne Verweis einen Standardwert einsetzen | E2E-029 Zeile 96 erwartet InitializationFailed, Start gelingt |
| s134, S2 | Altersmetrik beim Melden eines Rückstands abmelden | Ausfall im Betrieb, „Altersmetrik nach Ausfall abgemeldet“ |
| s134, S3 | Prüfung auf blf_tenant umbenennen | Gemeinsame Datenbank, erwartete BlfException beim erneuten Bau fehlt |
| s134, S4 | Anwenden ohne Restore-Angabe auslassen | Übertragene Sperre nach Restore, Zeile 188 findet das gelöschte Objekt |
| s134, R1 | Kettenprüfung ohne Ablage auslassen | Restore ohne Ablage, auditVerification fehlt (Zeile 209) |
| s134, M1 | Schlüssel vor dem Abschalten ungesperrt lesen | Gleichzeitige Instanzen, zweiter INSERT scheitert am Primärschlüssel |
| s1b, M2 | Schlüssel vor dem Wiedereinschalten ungesperrt lesen | Gleichzeitige Instanzen, zweiter Start scheitert mit CONFLICT |
| s1b, W1 | ClosedMark bei SET übergehen | Übertragene Sperre ist beim Wiederanschluss fälschlich wieder aktiv (Zeile 177) |
| w2, W2 | Ausstehende Löschung bestätigen, ohne sie anzuhängen | E2E-029 Zeile 140 findet eine leere Ablage. Außerdem findet S4 das Objekt nach Restore. Der Ausfalltest erreicht bei diesem Defekt seine Warnung nicht und läuft in die Wartefrist, er dient hier nicht als W2-Beleg. |
| b1, B1 | Für CLEAR keinen ausstehenden Vermerk anlegen | E2E-029 zählt drei statt vier und W1 findet ausschließlich SET statt CLEAR und SET |
| s4mark, S4 | Allein das Anwenden gebundener Vermerke überspringen | Bei Restore ohne Angabe bleibt die Sperre aktiv (Zeile 189), und E2E-029 findet den übertragenen Vermerk nicht (Zeile 149) |

Für b1 und s4mark dokumentiert `/tmp/316mp3.log` den ergänzenden Lauf gegen denselben Stand.

### Unit

`/tmp/316ump.log` dokumentiert die Serie mit `make test` im Wegwerfklon. Der Filter in
`/tmp/316m-filter-unit.diff` begrenzt diese Proben auf die betroffenen Klassen und lässt bei den Teilprüfungen
keine Stempel schreiben. `ugreen` bestand mit Exit 0. Die Prüfungen umfassen `ArchiveSettingsTest`,
`ArchivstartTest`, `ArchivbetriebTest`, `RestoreStartReihenfolgeTest` und die geänderten Start- und Schemafälle.
Die Tabelle nennt pro Mutation den tragenden Treffer. Weitere rote Fälle derselben Gruppe stehen im Belegordner.

| Probe | Änderung | Roter Fall |
|---|---|---|
| u1 | A6 Löschbindung, A7 Vergleich der Begründungen und A9 Kennungsalphabet entfernen | ArchiveSettingsTest, je eine ausgebliebene Initialisierungsabweisung für Bindung, Widerspruch und Kennung |
| u1 | B2 nur den ersten Mandanten zählen | ArchivbetriebTest erwartet zwei und erhält einen, Bestandsfall erwartet drei und erhält einen |
| u1 | R1 Abschaltung vor Restore erfassen | RestoreStartReihenfolgeTest findet ARCHIVE_DISABLED vor AUDIT_RESTORE und Prüfpunkt |
| u1 | T6 Fehler nach Audit-Eintrag auffangen | RestoreStartReihenfolgeTest erhält keine Initialisierungsabweisung |
| u2 | A4 Untergrenze auf zwei setzen, A6 Vermerkbindung und A7 Schaltervergleich entfernen | ArchiveSettingsTest weist einen zulässigen Verweis ab und akzeptiert die beiden Widersprüche |
| u2 | B4 Pflicht der Suchschlüssel aus der Startprüfung nehmen | ArchivstartTest gelangt statt der Abweisung an die verbotene erste Verbindung, Bestandsfall vermisst LookupKeyProvider |
| u3 | A4 Obergrenze auf 127 setzen, A5 Begründung bei aktiver Ablage erlauben, A6 Datenbankkonfiguration zulassen | ArchiveSettingsTest, Verweis mit 128 Zeichen ungültig und je eine fehlende Abweisung |
| u3 | T4 und W3 Zustand beim Wiedereinschalten stehen lassen | ArchivbetriebTest findet die Zeile trotz gemeldeter Warnung |
| u4 | A4 Doppelpunkt aus Alphabet nehmen, A10 Vermerkport bei aktiver Ablage optional machen | ArchiveSettingsTest scheitert am gültigen Alphabet, ArchivstartTest kommt bis zum Zugriff |
| u4 | T3 aktualisierten Verweis verwerfen | ArchivbetriebTest erwartet B und liest A |
| u5 | A8 nur die Angabe im Code auswerten, T5 reenabled immer setzen | ArchiveSettingsTest übergeht die Konfiguration, ArchivbetriebTest erwartet nach Lesefehler Enabled(false) |
| u6 | A3 Umlaut erlauben, T2 Ereignis nur bei neuer Zeile schreiben | ArchiveSettingsTest erhält keine Abweisung, ArchivbetriebTest vermisst die zweite Entscheidung im Audit |
| u7 | B3 Altersmetrik bei Abschaltung anmelden, T4 Warnung beim Wiederanschluss entfernen | ArchivbetriebTest bricht an der Anmeldung ab und findet nach Lesefehler keine Warnung |
| u8 | A3 leere Begründung zulassen, T1 Warnung beim Abschalten weglassen | ArchiveSettingsTest vermisst die Abweisung, ArchivbetriebTest erwartet einen Logeintrag und findet keinen |
| u9 | A3 Obergrenze auf 129 setzen, A11 Verbindungsprüfung auslassen, T1 erstes Ereignis auslassen | ArchiveSettingsTest vermisst die Abweisung, RestoreStartReihenfolgeTest startet trotz Ausfall, ArchivbetriebTest findet keine erste Entscheidung |
| u10 | Kennung vor Entfernen der Abschaltzeile nicht mit der Kette prüfen | ArchivbetriebTest meldet den ausgebliebenen Abbruch bei Kennungswechsel |
| u11 | T1 Akteur auf system/other setzen | ArchivbetriebTest erwartet system/bootstrap und erhält system/other |
| u12 | T1 Audit einer Mandantentransaktion zuweisen | ArchivbetriebTest scheitert an ScopeViolation |

Die zusätzlichen Läufe u11 und u12 stehen in `/tmp/316ump2.log`. Die Akteuränderung in u2 allein ist kein
Akteurbeleg, weil die dort angehobene Mindestlänge den Start schon vorher abweist. Der isolierte Beleg ist u11.

## Gemeinsamer Stand

* Der zusätzliche vollständige Lauf `make e2e-embedded` vor Review besteht auf
  `64706ff25121c147dfdab6a8886af2b828f10495`, Exit 0, sauberer Arbeitsbaum. Vollprotokoll
  `/tmp/316full.log`, gespeicherter Laufnachweis und JUnit-Bericht der neuen Klasse unter
  `/tmp/316belege/full/`. Laufkennung `openiam-durchstich-1321453-24254`. Alle sechs Archivfälle liefen
  ohne Fehler oder Auslassung. Dieser Lauf ersetzt keinen der beiden Läufe an der Closure.
* `1a0fe244a` integriert `d1183750b` aus 648. Gegenüber dem vollständigen Embedded-Lauf ändern sich
  `ProcessResultKernelTest.kt`, die Sensorbeschreibungen, der Plan von 648, die Matrix und die
  automatisch erzeugten Integrationsstempel. Die Produkt- und Durchstichquellen bleiben gleich.
* Der erste kombinierte Gate-Lauf auf `1a0fe244a` (`/tmp/316gates.log`) fand drei Fehler im Aufbau für H10,
  einen Zugriff außerhalb der Kettenrolle und eine Änderung an zwei JVM-Konstruktoren. Einheiten mit
  bestätigtem PASS und die erzeugte Matrix enthält `48d3134c6`. Die folgenden Korrekturen gehören zur Lieferung.

### PostgreSQL und Nachweis der Modultabellen

* In der isolierten Probe zu `archive-state-upgrade/up.sql` wurde `NOT NULL` an `justification` entfernt.
  `NeutralesUpgradeIntegrationTest.kt:68` erkennt den Unterschied zur leeren Neuinstallation. Die SQL-Änderung,
  der JUnit-Bericht und das ungefilterte make-Protokoll liegen unter `/tmp/316belege/ddl/`. Der Fall bestand
  auf dem unmutierten Stand. Drei H10-Aufbauten scheiterten getrennt davon in beiden Läufen.
* H10 prüft die Menge der tatsächlich vorhandenen Modultabellen gegen den Nachweis. Das Fixture hatte
  die Verzeichnistabellen einzeln ausgewählt, der Nachweis umfasste auch die neue Zustandstabelle. In
  `8ec0694bf` wählt das Fixture die Tabellen des Engine-Moduls anhand des Manifests aus dem Referenzschema.
  `make test contract-test integration-test-blf-persistence-postgresql` bestand mit Exit 0
  (`/tmp/316h10green.log`). Die Vorher- und Nachherberichte liegen in `/tmp/316belege/h10-rot/` und
  `/tmp/316belege/h10-gruen/`. Alle 52 Fälle der drei betrachteten Klassen liefen grün durch.

### Architektur und JVM-Formen

* ARCH-NEG-29 begrenzt den Zugriff auf `AuditChainStore` auf die Kettenrolle. `6ef4067ed` zieht den
  lesenden Zugriff auf den Installationskopf in `StoredAuditVerifier.requireInstallationBinding`. Die
  Komposition bindet die Funktion, `ArchiveState` ruft sie innerhalb der aktiven Transaktion beim
  Wiederanschluss vor dem Löschen des Zustands auf. `29c8ac818` enthält beide Korrekturen.
  `make architecture-check` fand keinen Befund (`/tmp/316proof.log`). Der im gleichen Wegwerfklon
  ausgeführte Doku-Check fand dort den vom roten Migrationstest entfernten Integrationsstempel.
* Die neuen Konfigurationsfelder ändern den eigentlichen und den synthetischen Konstruktor von
  `Basiskomposition`. Hinter `RejectionLimits` kommen jeweils `Map` und `ArchivePolicy` hinzu.
  Die JVM-Auszüge aus beiden JDKs (`/tmp/316jvm21`, `/tmp/316jvm25`) sind bytegleich.
  `96f31d260` aktualisiert genau diese beiden JVM-MEMBER-Einträge in `tools/repo/process-proof/soll.tsv`.
  Der Sensor prüft die gleichen Quellen und Formen. `make process-proof-check` bestand auf beiden JDKs
  mit jeweils 3968 Formen und null Befunden (`/tmp/316proofgreen.log`, Exit 0).
* Die Zusatzprobe auf `96f31d260` wiederholt u10 mit der neuen Bindung. `u13green` ist die grüne
  Kontrolle. `u13` entfernt allein `requireInstallationBinding(tx)`. Exakt der Fall „Lesefehler nach dem
  Wiedereinschalten verschiebt allein Anwenden und Transport“ in `ArchivbetriebTest` verfehlt das erwartete
  `InitializationFailed` beim Wechsel der Kennung. Belege in `/tmp/316belege/u13green/` und
  `/tmp/316belege/u13/`, Scope und Dauer in `/tmp/316u13.log`.

### Prüfung nach dem Zusammenführen mit dem Hauptzweig

`d6d81f10ff72660008ca661e1a9e3499a648f02c` vereint `48d3134c6` mit `f68cb2e27` aus 648 inklusive
`7075c365e` vom Hauptzweig. Für den fachlichen Diff von 316 ist hier `f68cb2e27..d6d81f10f` maßgeblich.
Die beiden ab 11:11:54 bzw. 11:11:58 laufenden Prüfungen verwenden zwei saubere, voneinander unabhängige
Arbeitskopien desselben Commits.

### Ergänzende Gegenfälle in der isolierten Kopie

Die Zusatzserie auf `96f31d260` verwendet dieselbe Kontrolle `u13green`. Die erste Fassung der
R2-Mutation scheiterte an der Behandlung eines optionalen Parameters. Gezählt sind allein die kompilierten
Proben aus `/tmp/316u14b.log` mit roten Testfällen und den Einzelbelegen in `/tmp/316belege/`.

* u14, T1 verändert die Objektkennung. `ArchivbetriebTest` vergleicht `Werk` mit `Andere`.
  T4 startet den Transport bei Wiederanschluss bereits vor der Anwendung. Die gleichzeitig laufende Probe
  zum Lesefehler liefert „Kein Transport bei gescheitertem Anwenden“. R2 überspringt den Restore im
  abgeschalteten Betrieb. In `RestoreStartReihenfolgeTest` fehlen dann `AUDIT_RESTORE` und `AUDIT_CHECKPOINT`
  zwischen den beiden Abschaltungen.
* u15, B3 meldet im abgeschalteten Profil zusätzlich einen Rückstand. Die Prüfung erwartet einen Logeintrag
  und erhält zwei. W3 bestätigt beim Wiederanschluss die ausstehenden Löschungen vor der Anwendung.
  Nach dem Lesefehler findet die Prüfung `archived = true` statt `false`.
* u16, T6 schreibt das Ereignis in einer zweiten Transaktion nach dem Festschreiben der Zeile. Nach Abbruch
  des Audits bleibt eine Zeile stehen. Dieselbe Mutation hält den Entwurf beim nächsten Start noch vor,
  wodurch die Reihenfolgeprüfung ein weiteres Ereignis meldet.
* u16b löscht den Entwurf beim Schreiben der zweiten Transaktion.
  Allein der Rückrollfall scheitert, er erwartet nach dem Abbruch null Zeilen und liest eine
  (`/tmp/316u16b.log`, `/tmp/316belege/u16b/`).
* Die Zusatzprobe zu S2 auf demselben Stand verwendet wieder die isolierte Klasse
  `ArchivabschaltungPostgresTest` unter `make e2e-embedded`. Bei einem Ausfall mit überaltertem Rückstand
  erfasst sie die Abschaltung mit dem Verweis `unavailable` und stellt den Transport ein.
  `s2green` besteht mit sechs grünen Fällen. `s2disable` trifft genau den Ausfalltest.
  `ArchivabschaltungPostgresTest.kt:260` erwartet eine leere Ereignisliste und findet das unzulässige
  Ereignis (`/tmp/316s2.log`, `/tmp/316belege/s2green/` und `/tmp/316belege/s2disable/`).

### Abgleich mit §2 und §6 des Plans

* Eine fehlende Bindung führt weiterhin zur gezielten Startabweisung. Dafür stehen die Proben A1, A10 und
  A11. S1 bis S4 tragen die vier benannten `@spec SEC-70`-Teilprüfungen in der Klasse
  `ArchivabschaltungPostgresTest`. Die negativen Teilprüfungen laufen mit PostgreSQL.
* E2E-029 nennt die Grenze der noch ausstehenden Mandantenlöschung im KDoc. Diese Grenze und die
  verbleibenden Träger in §1 des Plans bleiben bestehen.
* Das Vorwärts- und Rückwärtsskript liegt generiert vor. H10 erfasst die neue Tabelle im Modulnachweis.
  Vor dem Start mit einem Bestand ohne diese Tabelle ist eine Migration erforderlich.

Die DoD-Häkchen, der Ausgang der Risiken im Plan, die unabhängigen Berichte, die Fortschreibung des Registers
und die beiden vollständigen E2E-Läufe nacheinander auf dem für den Hauptzweig bestimmten Stand bleiben
dem nachgelagerten Ablauf vorbehalten.

### Zusammengeführte Lieferung für das erste Review

* Am 30.12.2026 lief im Lieferbaum auf `d6d81f10ff72660008ca661e1a9e3499a648f02c`
  `make -k port-signaturen-schreiben test contract-test integration-test spec-abdeckung stempel-check gates`
  mit Exit 0 (`/tmp/316gates2.log`). Der erneuerte Portsignaturstand bleibt unverändert. Die Tests
  bestanden auf JDK 21 und 25. Alle 637 Vertragsfälle bestanden. Beide DDL-Stände waren gültig, alle drei
  Integrationseinheiten liefen neu und bestanden. Die Abdeckungsmatrix nennt 4882 Fälle mit Kennung,
  575 Festlegungen ohne Nachweis im Gesamtbestand und null Formbefunde. Die Stempelprüfung meldet gültige
  Stempel. Die Architekturprüfung und beide JVM-Formenprüfungen liefen ohne Befund. Alle Module hielten ihre
  geltende Abdeckungsgrenze ein.
* Der Prüfkopf `7523f787ee2a19ac7f7821c558393ab0de335e73` ergänzt ausschließlich die erzeugte Matrix und
  69 Lauf- bzw. Abdeckungsstempel. Sein Baum `a96c1f8ea1cd380430d8e6898c7dea36dfa19dfb` entspricht dem
  Nachweis `.harness/state/gates-passed.tree` dieses Laufs. `git diff --check f68cb2e27..7523f787e` bestand.
* Der zusätzliche vollständige `make e2e-embedded` vor dem Review lief um 11:48:17 mit Exit 0 durch.
  `/tmp/316belege/full2/lauf.tsv` belegt Commit `d6d81f10ff72660008ca661e1a9e3499a648f02c`,
  saubere Arbeitskopie und Laufkennung `openiam-durchstich-3082828-21973`.
  Der JUnit-Bericht daneben weist für `ArchivabschaltungPostgresTest` alle sechs Fälle ohne Fehler,
  Abbruch oder Auslassung nach. Das Gesamtprotokoll ist `/tmp/316full2.log`.

## Korrekturen zur Nachschau

Der Bericht des ersten Reviews liegt unter `/tmp/316-review.md`. Zwischenstand
`fed9863e7e92c74ee46f29e1ec8e051696e4f30f` führt den Prüfstand mit `e25961d6e` von 648 und dem
Hauptzweig `fd878a861` zusammen. Die Korrekturen entstanden in einer eigenen Kopie dieses Stands.
`ae9946828` gleicht den Plan ab und `0a2e9c7b594ab88a2dbbd209d5dd100ca8544646` enthält die Korrekturen.

* **F-1.** `ArchiveState.enable` prüft die Bindung der Installation am Kopf der Kette bei jedem aktiven
  Start, auch wenn keine Abschaltzeile mehr besteht. Die Sperre des Schlüssels und die Transaktionsgrenze
  bleiben gleich. Die JDBC-Probe für einen leeren Bestand kennt die lesende Abfrage des Kopfes.
  `ArchivbetriebTest` prüft die falsche Kennung nach einem wegen eines Lesefehlers abgebrochenen Wiederanschluss
  und nach einem erfolgreichen Wiederanschluss. Beide Fälle prüfen den anschließenden regulären Start mit der
  tatsächlich gebundenen Kennung. Mit den neuen Tests auf dem unveränderten Produktcode von `fed9863e7` fehlen
  genau die beiden erwarteten Abweisungen. Mit der Korrektur sind die fokussierten Tests grün. Protokolle
  `/tmp/316f1red.log` und `/tmp/316f1green.log`, Änderungen, Filter, JUnit-Berichte und rote Treffer unter
  `/tmp/316belege/f1red/` bzw. `/tmp/316belege/f1green/`.
* **F-2.** Das KDoc der drei Abschaltungen nennt ihre Meldung, den neuen Verweis und den Rückstand.
  Den Wiederanschluss prüfen die beiden nachfolgenden Fälle. Der Zugriff auf eine ungebundene Lesesicht
  prüft den Fehlercode aus SPEC-120. Die gezählten Ausleihen sind ein Merkmal des Testaufbaus.
* **F-3.** Die vier Durchstiche zu Löschung und Sperrvermerk, Parallelität, Ausfall sowie Datenbanktrennung
  tragen je einen Tag zu [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung). Der Restore mit
  Angabe und Kettenprüfung trägt [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a).
* **F-4.** Die Anleitung unterscheidet beim Restore mit und ohne Angabe zwischen aktiver und abgeschalteter
  Ablage. Das Kompositionsbeispiel nennt seine Voraussetzung und verweist auf die Abschaltung. Beim späteren
  Start muss dieselbe Installationskennung gelten.
* **F-5.** Der lange Aufruf im Testkit steht auf mehreren Zeilen.
* **F-6.** `ArchiveSettingsTest` prüft für Konfiguration und Richtlinienobjekt jeweils die gültigen Grenzen,
  das Alphabet und unzulässige Eingaben. `f6config` kürzt ausschließlich den konfigurierten Verweis auf
  128 Zeichen. Bei 129 Zeichen bleibt die Abweisung aus. `f6policy` weist ausschließlich die alleinige
  Richtlinienangabe mit genau 128 Zeichen ab. Der zulässige Grenzfall erhält
  `ARCHIVE_CONFIGURATION_INVALID`. Genau ein Fall schlägt je Probe fehl. `f6green` ist die grüne
  Kontrolle auf `0a2e9c7b5`. Filter und Änderungen, JUnit-Berichte und Protokolle unter
  `/tmp/316belege/f6config/`, `/tmp/316belege/f6policy/` und `/tmp/316belege/f6green/`,
  Ressourcenprotokoll `/tmp/316f6.log`. Alle drei Proben liefen über `make test` im separaten Klon.

### Zusammenführung nach den Korrekturen

* `make -k port-signaturen-schreiben test contract-test integration-test spec-abdeckung stempel-check gates`
  bestand auf `fed9863e7` mit Exit 0 (`/tmp/316gates3.log`). `b16af4f2a` enthält die erzeugten Prüfstände
  und die Matrix. `503c482b6` integriert die Korrekturen zu F-1 bis F-6.
* `8cae16e5624ecec00c35b9337647b2ea7bfbd781` enthält zusätzlich die geprüfte Reihenfolge bei gleichen
  Sprungzielen aus `5a4f6e963`. Bei der erneuten Prüfung auf diesem Stand bestanden beide JVM-Matrizen,
  637 Vertragsfälle, die fünf Integrations- und DDL-Einheiten, Stempel-, Architektur- und Dokuprüfung. Die
  Matrix hatte 4890 Fälle mit Kennung, 575 Festlegungen ohne Nachweis und null Formbefunde. Die Fallliste führt
  alle sechs betroffenen Durchstiche über ihre Anforderungskennung. Auszüge stehen in
  `/tmp/316belege/f3/anforderungen.tsv` und `/tmp/316belege/f3/f2.tsv`.
* Der gemeinsame Lauf auf `8cae16e56` endete mit Exit 2 (`/tmp/316gates4.log`). Sein einziger Befund auf
  beiden JDKs war die JVM-Form `OriginalStateRecording.inputs` aus 648. Die dortige Änderung von
  `OpenRoutes.getResults` lässt den Abruf über `Map.get` laufen. `dd035e8bb` enthält die mit PASS
  bestätigten Teststände und die Matrix. `d55a2b66ddb8e907f23b07ed0f6d8545e7f6fedc` übernimmt
  `2541c895b` aus 648 mit der geprüften Sollform und dem Hauptzweig `f83995433`.
  Der Diff ab `8cae16e56` umfasst ausschließlich Matrix und Stempel, Pläne, Dokumentation und JVM-Sollform.
  Die Produkt- und Testquellen sind gleich. Die beiden Konstruktoren der Basiskomposition sind unverändert.
* Der erneute vollständige Lauf
  `make -k port-signaturen-schreiben test contract-test integration-test spec-abdeckung stempel-check gates`
  auf `d55a2b66ddb8e907f23b07ed0f6d8545e7f6fedc` bestand um 12:27:56 mit Exit 0 (`/tmp/316gates5.log`).
  Auf beiden JDKs sind alle 3968 Quellen- und JVM-Formen bestätigt. Die 637 Vertragsfälle und alle fünf
  Integrationseinheiten bestehen, die Stempel sind gültig. Die Abdeckungsmatrix bleibt bei null Formbefunden,
  die Anforderungszuordnung stimmt mit `/tmp/316belege/f3/anforderungen.tsv` überein. Das Arbeitsverzeichnis
  ist sauber. Der geprüfte Baum `2becd5c81ad51b76f7e89e038d3a176194c20d32` und der Baum des Commits sind
  identisch. `git diff --check 2541c895b..d55a2b66d` bestand.
* Der erneute zusätzliche Vollauf `make e2e-embedded` nach F-1 bis F-6 endete um 12:38:34 mit Exit 0.
  Die unabhängige saubere Kopie stand auf `8cae16e5624ecec00c35b9337647b2ea7bfbd781`.
  Der Nachweis `/tmp/316belege/full3/lauf.tsv` nennt die Laufkennung
  `openiam-durchstich-4066040-20800`. Alle sechs Archivfälle liefen grün, ohne Auslassungen.
  Das vollständige Protokoll steht in `/tmp/316full3.log`.
  Der Stand zur Nachschau ist `d55a2b66ddb8e907f23b07ed0f6d8545e7f6fedc`, der fachliche Vergleich
  `2541c895b..d55a2b66d` und der Korrekturcommit `0a2e9c7b5` nach Planabgleich `ae9946828`.

## Gemeinsamer Abschlussstand

Die unabhängige Verifikation (`/tmp/verification316.md`) und die Validierung (`/tmp/validation316.md`)
auf `d55a2b66d` melden keine neuen Befunde. `86973c18f9ec3cbe1eb4803b174b73787aa45d9a` führt
die ergänzte Prüfung von 648 aus `06cf5d80f` zusammen. Gegenüber dem verifizierten Stand betreffen die
Änderungen ausschließlich `ProcessRevocationTest.kt`, den Plan zu 648, `harness/README.md` und
`harness/sensors/test.md`. Hauptquellen, Durchstiche und Test-Fixtures entsprechen `8cae16e56`.

* `make -k port-signaturen-schreiben test contract-test integration-test spec-abdeckung stempel-check gates`
  bestand um 12:51:05 auf `86973c18f` mit Exit 0 (`/tmp/316gates6.log`). Beide JVM-Ziele, 637
  Vertragsfälle, fünf Integrations- und DDL-Einheiten, 3968 Quellen- und JVM-Formen pro JDK und
  die Stempelprüfung sind bestätigt. Die neu erzeugte Matrix ist unverändert. Sie enthält 4890
  Fälle mit Kennung, 575 Festlegungen ohne Nachweis und null Formbefunde.
* Die neun bei diesem Lauf aktualisierten Stempel stehen in `cfe49b8cb`.
  Der automatische Merge mit `1526f438a`, dem Stempelstand aus 648, verändert den geprüften Baum nicht.
  Der Stand `1e2c63f29656c9b7eb54580de8aa3d7346010169` hat den Baum
  `59e6a88c726c60335a7ce4cc3b020860390c794d` aus `.harness/state/gates-passed.tree`.
  `git diff --check 1526f438a..1e2c63f29` bestand.
* Die beiden Abschlusstests verwenden eine getrennte Kopie dieses Stands. `/tmp/316-close.py` führt sie
  nacheinander mit `paar.Run` aus dem Nachweis von
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) aus. Das gemeinsame RAM-Budget erfasst
  Gradle und Dienste einschließlich der Reserve nach
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md). Die Protokolle enthalten Warte- und
  Laufzeit,
  Nebenläufe und deren Scopes, Ressourcen, CPU-Zeit, Drosselung und die Ergebnisse der JUnit-Auswertung.
* **Abschlusslauf 1.** `make e2e-embedded`, Exit 0 um 13:22:07 am 30.12.2026 auf
  `1e2c63f29656c9b7eb54580de8aa3d7346010169`. Lauf `openiam-durchstich-957332-16202`, 459 Fälle
  ohne Auslassung oder Fehler. Wartezeit 0,573 s, Laufzeit 1834 s. Protokoll `/tmp/316-e316close.log`.
* **Abschlusslauf 2.** Danach `make keycloak-e2e-embedded`, Exit 0 um 13:25:58 am 30.12.2026 auf
  `1e2c63f29656c9b7eb54580de8aa3d7346010169`. Läufe `openiam-keycloak-2061289-2090` und
  `openiam-keycloak-2096669-30428`, insgesamt 15 Fälle ohne Auslassung oder Fehler.
  Wartezeit 0,344 s, Laufzeit 225 s. Protokoll `/tmp/316-k316close.log`.
* Die drei Originalnachweise `lauf.tsv` sind unter `/tmp/316belege/abschluss/` nach Gradle-Task abgelegt.
  Alle nennen `sauber ja`, Exit 0 und denselben Commit. Make-Protokolle und Falllisten liegen in
  `/tmp/316close-run/`. Die Arbeitskopien sind sauber, die Scopes beendet und die Buchungen freigegeben.
  Den Abschluss im Plan, die Verknüpfungen, Zusammenführung auf dem Hauptzweig und Push übernimmt die Koordination.
