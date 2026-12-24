# Slice slice-289: Prozess-Wirkbeginn und Abbrüche bei Paketaktivierung binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0021](../../adr/0021-workflow-engine.md) · [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)

**Berührte Spec-Stellen:** SPEC-005 · SPEC-041 · SPEC-082 · SPEC-124 · SPEC-282 · SPEC-440 · SPEC-441 ·
SPEC-446 · SPEC-454 · SPEC-457 · SPEC-462 · SPEC-463

**Verantwortlich:** Codex (Implementer), Zweig slice-289.

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Paketaktivierung wendet Prozessabbrüche an und speichert den Wirksamkeitsbeginn der
Prozessdefinitionen in ihrer Transaktion.

**Abgrenzung**

- Den Start aus dem gespeicherten Rollenereignis liefert Slice 244. Zustellung und Vormerken aus Messaging haben
  eigene Träger.
  [Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) liefert den
  persistenten Dispatcher für `CANCEL`.
  [Slice 296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) verwendet die Ereignisdeklaration.
  [Slice 297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) belegt E2E-024
  für eine laufende Activity.
  Der Wirkbeginn und der Abbruch der Instanz samt Audit werden hier produktiv belegt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Prozesskern liefert seine Deklarationen und den Aktivierungs-Teilnehmer über den neutralen Kernvertrag.
      Übergabe- und Aktivierungsprüfung unterscheiden die fehlende Teilnehmerbindung von einem fehlenden
      Erzeugermodul. Für Gültigkeit, Bindung und fachliche Wirkung (V-1) gilt die vollständige konstruktive
      Nachweiskette nach SPEC-005 Nr. 7 i) und
      [ADR-0148](../../adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md),
      einschließlich der vollständigen Quellen- und Publikationsbindung.
- [x] Reader und Teilnehmer behandeln deklarierte Abbrüche auch für entfernte Definitionen. Nach einem späteren
      Stand bleibt der kontinuierliche Beginn erhalten oder beginnt mit erneuter Einführung. Die Einrichtung für
      den alten Entwicklungsstand und ihre Gegenfälle entsprechen §3. Die konstruktive Wirkbeginn-/Abbruchrelation
      und die Create-only-/Bestandsbindung sind an den tatsächlichen Quellen belegt. Für Bestandswahrung,
      Rücklauf und Restore (V-3) gilt der vollständige konstruktive Nachweis nach SPEC-005 Nr. 7 i) und
      [ADR-0148](../../adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md), einschließlich der regulären
      Bestands-, Rücklauf-, Fehler- und Restore-Beobachtungen.
- [x] Echte Aktivierung und Fehler-/Wiederanlaufprobe belegen Wirkbeginn, Altinstanzabbruch, fortgesetzte
      Instanzen und atomaren Rollback gemeinsam mit dem Paket-Audit. Der Abbruch führt zu `ABORTED`, je Instanz
      einem `PROCESS_INSTANCE_ABORT`-Audit und im Adapterbetrieb zum persistenten `CANCEL`-Auftrag
      über den Dispatcher aus 278. Die beobachtbaren Fälle stehen in §3. Tatsächlicher Sperr-/Transaktions-/
      Herkunftszusammenhang und geschlossene fachliche Wirkungseingänge sind gemäß SPEC-005 Nr. 7 belegt.
      Für Sperrwirkung und Commitordnung (V-2) sowie vollständige Abbruchherkunft und Auditdarstellung (V-4)
      gelten die vollständigen konstruktiven Nachweisketten nach SPEC-005 Nr. 7 i) und
      [ADR-0148](../../adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md), einschließlich der tatsächlichen
      PostgreSQL-Sperr-/Commitfolge sowie der tatsächlichen Markierungs-, Herkunfts- und Auditzeitwertbeobachtung.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel. Falls nötig,
      `make integration-test` und die erzeugten Stempel gemäß
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).
- [x] SPEC-542 Anm. 10 Nr. 7 löst durch Änderungen unter `referenzanwendung/` alle bestehenden E2E-Targets
      nach Nr. 1 aus. Lauf auf dem Stand für `main` nach dem letzten Merge von `main` in den Zweig,
      nacheinander an der Closure. §7 nennt je Target Exit und Commit.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: neuer `ActivationParticipant.kt`, [Process.kt](../../../../blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Process.kt), `tools/repo/ports/signaturstand.txt` | neu / abgleichen / generieren | Neutraler Port für vorhandene `ProcessDeclarations` und transaktionalen Aktivierungsaufruf nach SPEC-440 Nr. 6 g). Signaturstand durch `make port-signaturen-schreiben` erneuern. |
| [RulePackage.kt](../../../../blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt), [RulePackageReaderTest.kt](../../../../blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/RulePackageReaderTest.kt) | ändern | Standinhalt und Lesen der Abbruchliste, auch für im neuen Stand entfernte Definitionen. |
| [RulePackageCatalog.kt](../../../../blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalog.kt), [PackageContentReader.kt](../../../../blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/PackageContentReader.kt), [RulePackageCatalogTest.kt](../../../../blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalogTest.kt) | ändern / abgleichen | Deklarationen zur Übergabe, Teilnehmerbindung und Aufruf im Aktivierungscommit. |
| [ProcessKernel.kt](../../../../blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt), [ProcessInstances.kt](../../../../blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt), `EventTrigger.kt`, `ProcessWaitingSteps.kt`, `ProcessStepAudit.kt`, neue `ProcessActivation.kt` | ändern / ergänzen | Prozessgebundene Umsetzung, Sperr- und Zustandsübergänge über den vorhandenen RecordStore. Abbruchmarke, Wirkbeginn und gebundene Instanz trennen. |
| [ProcessDispatch.kt](../../../../blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessDispatch.kt), [ProcessWorker.kt](../../../../blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/adapter/driving/ProcessWorker.kt) | abgleichen / ändern | Produktiver Abbruchpfad mit `PROCESS_ABORT`, Abbruchgruppen und Wiederaufnahme; persistenter `CANCEL`-Auftrag und vorhandene Quittungslogik aus 278. |
| [blf-process.yaml](../../../../blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml), DDL-Bestand unter `blf-persistence-postgresql/src/integration/fixtures/ddl/`, insbesondere [referenzschema/schema.yaml](../../../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/referenzschema/schema.yaml) und [referenzschema/schema.sql](../../../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/referenzschema/schema.sql), [registry-text-upgrade.md](../../../referenzanwendung/registry-text-upgrade.md) | ändern / ergänzen | Haltbare Abbruch- und Wirkbeginnzustände, Upgrade- und frischer Schemaaufbau mit gleichem Katalog. |
| [ProcessKernelTest.kt](../../../../blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernelTest.kt), `ProcessKernelFixture.kt`, `ProcessInstancesTest.kt`, `EventTriggerTest.kt`, `ProcessWorkerTest.kt`, neue `ProcessActivationTest.kt`, [ProcessDispatchTest.kt](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProcessDispatchTest.kt) | ändern / neu | Fortgesetzte, entfernte und wieder eingeführte Definition sowie betroffene und fortgesetzte Instanz. Abbruchauftrag und Wiederholung durch tatsächliche Teilnehmerbindung. |
| [Basiskomposition.kt](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt), [BlfModelComposition.kt](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelComposition.kt) | ändern / abgleichen | Produktiven Teilnehmer und Abbruchworker in der Prozesskomposition anschließen und bestehende Kompositionen mit und ohne Prozessbindung berücksichtigen. |
| [RuleActivationPostgresTest.kt](../../../../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/RuleActivationPostgresTest.kt), [RuleActivationProcessTest.kt](../../../../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/RuleActivationProcessTest.kt), [ProzessAktivierungDurchstichTest.kt](../../../../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessAktivierungDurchstichTest.kt), `ProzessArbeitsTest.kt`, `ProzessBrokerDurchstichTest.kt`, `ModelRecalculationPostgresTest.kt` | ändern / abgleichen | Echter Commit, atomarer Rollback, Restore und neuer Prozess mit dem persistierten Stand. Der Durchstich verwendet die reguläre Aktivierung, den gebundenen Starter und die Kompositions- und Worker-Pfade. |
| [ProzessBefehleKompositionTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessBefehleKompositionTest.kt), [BlfModelCompositionTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelCompositionTest.kt) | ergänzen | Teilnehmerbindung und Kompositionen mit und ohne Prozesskern, auf den vorhandenen Testträgern von `main`. |
| `Catalog.kt`, `RulePackageCatalog.kt`, `ProcessActivation.kt`, `ProcessKernel.kt`, `ProcessClaimPlanner.kt`, `ProcessKernelLoadRejectionTest.kt`, `ProcessActivationTest.kt`, betroffene Katalogbindungen und Test-Fixtures | ergänzen / abgleichen | Separate aktivierte Sequenzmetadaten und bestehende ordnungsgemäße Fehlerbuchung im Abbruchpfad; Belege nach §3. |
| Neuer Schema-Upgrade-Installer, JDBC-Transaktionsprobe und PostgreSQL-Integrationsfall im Persistenzadapter, `Referenzschema.kt`, `tools/repo/durchstich-schema.sh`, `repo.mk` | ergänzen | Externer transaktionaler Einrichtungsweg für den alten Entwicklungsstand, Vorprüfung vor DDL; Fälle nach §3. |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/`: `ActivationParticipant.kt`, neue `PublicationContext.kt`, `PackageLockAuthority.kt` | ändern / neu | Interner Erzeuger-/Verbraucher-Kontext, tatsächliche Shared-/Exclusive-Paketsperre und Rights-Bindung. |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` und neue `blf/domain/blf-model/src/main/java/io/github/pt9912/openiam/blf/model/ProcessStateFacts.java` | ändern / neu | Reiner geschlossener Relationskern aus wirklichen Daten: Form, Mengen, exakte Schlüssel, Zeit, Markierungswahl und Herkunft. |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/`: `RulePackageCatalog.kt`, `PackageContentReader.kt`, neue `CatalogPublicationProof.kt` | ändern / neu | Vollständige Quellenlesungen, geprüftes tatsächliches Publikationsergebnis, geschlossene Ein-Tx-Wirkung, bestehende Freigaben erhalten. |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/`: `ProcessActivation.kt`, `ProcessKernel.kt`, `ProcessInstances.kt`, `ProcessCommandStep.kt`, `ProcessDispatch.kt`, neue `ProcessExecutionAuthority.kt` und `ProcessTransitions.kt`; `ProcessAwaiting.kt` (Strukturprüfung) | ändern / neu / abgleichen | Konstruierter Vor-/Nachzustand, Start/Continue/Abort/Fehler/Versand, tatsächliche Kandidaten-/Folgeinstanzbindung, geschlossene Schreibzugänge. |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresProcessActivationUpgrade.kt`, neue Java-Klassen `CreateOnlyProcessSchema.java`, `ProcessActivationInstallation.java` im selben Paket des Hauptquellsatzes | ändern / neu | Create-only-Form aus tatsächlicher Modulressource und geschlossene JDBC-Routine. `PostgresSchema` und seine SchemaTable-Prüfung bleiben Quelle. |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `Referenzschema.kt`, `komposition/Basiskomposition.kt`, `komposition/BlfModelComposition.kt`; `tools/repo/process-activation-upgrade.sh` | ändern / abgleichen | Reale Bindung der internen Kontexte, früher Broker-Rechte-Lock im bestehenden beforeTrace-Hook, externe Einrichtungsbindung. |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/`: `CounterStoreContract.kt`, `RecordStoreQueries.kt`; vorhandene lokale `RulePackageReaderTest`, `RulePackageCatalogTest`, `ProcessKernel*Test`, `ProcessActivationTest`, `ProcessBrokerIntakeTest`, `PostgresCounterStoreIntegrationTest` und deren Test-Fixtures | ergänzen | Reguläre exakte Quellen-/Grenz-/Reentry-/Primärschlüssel-Vertragsfälle, betroffene lokale Relationen, tatsächliche zulässige Wirkung und Fehlerbuchung. |
| `PostgresProcessActivationUpgradeTest.kt`, `ProzessaktivierungsUpgradeIntegrationTest.kt`, `ProzessAktivierungDurchstichTest.kt`, `ProzessBrokerDurchstichTest.kt`, vorhandene `BlfModelCompositionTest` und `ModelRecalculationPostgresTest` | ergänzen | Wirklicher Lock-/Commit-/Rollback-/Restore-/Actor-/Zeit-/Bestandsvergleich, tatsächlich gebundene neue konstruktive Quellen/Verbraucher, beide Broker- und Prozessvarianten. |
| `build-logic/src/main/java/openiam/struktur/` (gemeinsame JDK-Quell- und JVM-Symbolprüfung), lokale Prozessstrukturprüfung und Manifest/Fixtures in `tools/repo/process-proof/`, Gradle-Hauptartefaktausgabe, `repo.mk`, `tools/repo/environment-inventory.txt`, `tools/repo/build-tools-verify.sh`, neue Zeile `harness/README.md` und Sensorbeschreibung `process-proof.md` unter `harness/sensors/` | neu / ergänzen / abgleichen | Echte Hauptquellen/-artefakte, Symbolkreis, enger Brückenkörpercheck, neutrale kausale technische Beispiele, Bindung beider gepinnter JDKs. Generische JDK-Werkzeugteile mit 545/564 gemeinsam abgestimmt und wiederverwendet. |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | ändern / erzeugen | Geänderte Fälle samt Targetzeilen und Sensoren im selben Commit, @spec-Tags, Matrix nach letztem Merge und Stempel durch die zuständigen Läufe. |

**Abnahmeweg für die drei Lieferpunkte.** Der Verifier ordnet die Fälle den Lieferpunkten und den maßgeblichen
Spec-Stellen zu. Die Träger verwenden die reguläre Paketübergabe und -aktivierung, feste Testzeit und normale
Prozessereignisse, wartende Instanzen und einen beobachtenden Prozess-Adapter. Vor dem Anspruch müssen Architect
und Reviewer die Durchführbarkeit aller zugehörigen Prüfungen einschließlich der Gegenbelege bestätigen.

| Lieferpunkt | Beobachtbare Zusage | Träger |
|---|---|---|
| 1 | Deklarationen stammen vom Teilnehmer; Übergabe mit und ohne Teilnehmer folgt SPEC-457 Nr. 3; Aktivierung ohne Teilnehmer bei Prozessinhalt endet nach SPEC-440 Nr. 6 g). | Reader-, Katalog- und Kompositionstests |
| 2 | Durchgehende ID behält ihren Beginn; entfernte und wieder eingeführte ID erhält bei Wiedereinführung den neuen Beginn; reguläres Outbox-Ereignis vor und am Wirkbeginn, auch bei späterer Zustellung mit und ohne Messaging- und Prozess-Adapter; fehlende frühere Aktivierung einer Abbruch-ID ergibt den spezifizierten Fehler. Auch der Stand ohne die letzte Definition kann den Abbruch früherer Instanzen deklarieren. | Reader-, Katalog-, Prozesskernfälle und Kompositionsdurchstiche |
| 3 | Reguläre Aktivierung hält Wirkbeginn und Abbruchmarke atomar samt Paket-Audit. Betroffene Altinstanz endet `ABORTED` mit einem `PROCESS_INSTANCE_ABORT`-Audit samt spezifiziertem Urheber. Nachbarinstanz ohne Abbruch arbeitet nach dem gebundenen Stand weiter; ein Folgestand ohne Abbruchangabe erhält die Abbruchwirkung. Bei abgewiesenem Aktivierungs-Audit bleiben Paketstand, Wirkbeginn, Abbruchentscheidung und Instanzzustände auf dem vorigen Stand. | PostgreSQL-Aktivierung und Prozessdurchstiche |
| 3 | Abbruchgruppen (`PROCESS_ABORT`) nach Commit und Initialisierung, nächster Schritt, Timer und Ereignis, lokaler und Adapterbetrieb; produktiver `CANCEL` aus 278 wird dauerhaft über `ProcessDispatch` zugestellt und nach Wiederaufnahme erneut verarbeitet, falls er offen ist. Audit bleibt je Instanz einmalig, der fortgesetzte Prozess behält seinen Stand. Der Gruppenworker ruht bei gesperrtem Mandanten gemäß SPEC-005 Nr. 4 c). Nach Restore auf den Stand vor der Aktivierung läuft die Instanz nach SPEC-005 Nr. 4 d) bis zur erneuten Aktivierung weiter. | Prozesskern, Worker, `ProzessArbeitsTest` und reguläre Speicherkomposition; neuer Restore-Fall auf den vorhandenen PostgreSQL-Trägern `RuleActivationPostgresTest` und `RuleActivationProcessTest` |

**Aktivator und Zeitpunkt.** SPEC-005 Nr. 4 und Nr. 6 sowie SPEC-440 Nr. 6 g) führen die Zeit und den
Actor der Aktivierung. Der Katalog reicht den aufgelösten Principal und seinen Aktivierungszeitpunkt weiter;
`ProcessAbort` trägt den Actor getrennt von der Urhebermenge. Ein regulärer Fall aktiviert ein von zwei
verschiedenen Personen unterschriebenes Paket als dritter Principal. Der später ausgeführte Abbruch auditiert
diesen Principal und trägt die drei Urheber. Übergabe, Aktivierung und spätere Verarbeitung haben verschiedene
Zeitpunkte; Abbruchmarke und Wirkbeginn zeigen den Zeitpunkt der Aktivierung. Der Katalogfall beobachtet
auch innerhalb derselben Aktivierung aufeinanderfolgende verschiedene Clock-Ablesungen, indem die Uhrquelle
zwischen den Ablesungen voranschreitet. Er hält die bei der Gültigkeitsprüfung tatsächlich verwendete
Clock-Angabe fest und vergleicht den Teilnehmerwert damit. Die übrigen Zeiten liegen im Gültigkeitsbereich
der Freigaben. Die normalen Folgefälle prüfen
Wiederholung, fortbestehenden Wirkbeginn, Wiederanlauf und atomaren Rücklauf. Weitere Aktivierungen mit
Abbruchfestlegungen derselben Definition und zwei noch wartenden Instanzen verschiedener gebundener Stände
belegen die Bindung an die jeweils erste sie erfassende Festlegung; beide Instanzen erhalten genau einmal
das Audit mit dem Principal ihrer maßgeblichen Aktivierung. Die Fälle liegen in den genannten
Katalog- und PostgreSQL-Prozessdurchstichen. Die Katalogeintragssperre ist `CounterKey.Package` aus SPEC-441
Nr. 3 b), in der Reihenfolge nach SPEC-386 Nr. 6.

**Sequenz und Ladefehler.** `CatalogView.activatedSequence` nach SPEC-440 Nr. 6 liefert die Sequenz ausschließlich
für den exakt gebundenen aktivierten Stand; regulär entgegengenommene, noch nicht aktivierte Stände haben keine
solche Zuordnung. `RulePackageCatalogTest` belegt die Werte bei gültiger Entgegennahme, Aktivierung und Ablösung.
Je ein regulärer Abruf mit unpassender Paketkennung, Version oder Digest sowie im eigenen Scope des anderen
Mandanten liefert keine Zuordnung. Eine Transaktion mit unpassendem Scope wird mit `ScopeViolation` abgewiesen.
Die Prozessfälle verwenden die vorhandene Ladeschnittstelle mit beobachtbarer Nichtverfügbarkeit des Inhalts.
Ein festgelegter Abbruch mit bekannter Sequenz wird in `ABORTED` samt einmaligem Abort-Audit festgehalten,
auch wenn der gebundene Inhalt nicht verfügbar ist; der Abbruchpfad lädt ihn nicht. Eine nicht von der
Festlegung erfasste Instanz hält bei normaler Schrittausführung die bestehende Ladefehler-, Audit- und Retry-
Semantik. Der zu C1 aus `ProcessKernelLoadRejectionTest` gehörende Fall der Ladeabweisung vor Übernahme lässt
die Instanz unverändert und erfasst bei der tatsächlichen Integritätsabweisung das `LOADED`-Audit. Der Fall
nach Übernahme belegt erfolglose Ausführung, Fehlerbuchung und Versuch nach der Retry-Policy; die erschöpfte
Instanz mit abgelaufener Lease belegt Abschluss und ihr geschuldetes Audit wie im bestehenden Orakel aus
`ProcessKernelGrundlageTest`. Fehlt bei ladbarem Inhalt die exakte Sequenzzuordnung, gilt bei vorhandener
Abbruchfestlegung `RULE_SNAPSHOT_UNAVAILABLE`, der beobachtete Fehler bleibt ohne `LOADED`-Audit und ohne
fachliche Wirkung. Hier trägt die Vorbereitung vor Übernahme den unveränderten Instanzstand, der bereits
übernommene Versuch seine Retry-/Fehlerbuchung und das erschöpfte Budget den Abschluss unter abgelaufener Lease;
Ausgänge der aufgerufenen Ports gelten wie zuvor. Bei fehlender Sequenzzuordnung und eindeutig betroffenen
Nachbarinstanzen bearbeitet der Gruppenworker die eindeutig Betroffenen und belässt den ungeklärten Fall offen.
`processed` zählt allein die tatsächlich bearbeiteten; `more` ist genau bei weiterer fälliger bearbeitbarer Arbeit
wahr, bei ausschließlich ungeklärten ruhenden Fällen ist das Ergebnis `WorkResult(0, false)` (SPEC-486 Nr. 1).
Nach Verfügbarkeit des exakten Metadatensatzes entscheidet der reguläre Abbruchpfad wie zuvor. Die Fälle zur
Fehlerbuchung und zur erneuten Prüfung der Zuordnung belegen den Prozess- und Auditstand, insbesondere das
Fehlen eines Abort-Audits ohne belegte Abbruchentscheidung. Die Abbruchfälle prüfen Gruppenworker, Timer,
Ereignis und fälligen Schritt. Der neue Vertrag ist in `Catalog.kt`, Katalogumsetzung, Prozesskern und
betroffenen Testbindungen umzusetzen. Der Port bleibt ein neutraler Vertrag innerhalb des Kerns, die bisherige
DDL und die Bindung der Prozessinstanz bleiben erhalten.

**Schema-Upgrade des Entwicklungsstands vor dem ersten Release.** Der alte Katalog führt keine verlässliche
Zeit der Aktivierung, und der alte Reader weist `processAborts` ab. Beim Upgrade auf die erste Umsetzung der
Wirkbeginne und Abbruchmarken können die neuen Tabellen leer angelegt werden, wenn der Altbestand keine
aktiven Prozessdefinitionen führt. Der externe Installer der Referenzanwendung prüft den angehaltenen
Altbestand in der Upgrade-Transaktion vor der DDL über Katalogzustand, eindeutige Lifecycle-Quittung und
strukturell lesbaren kanonischen Inhalt des aktiven regulären Stands. Bei aktiver Prozessdefinition oder
unklarem Stand stoppt er die Installation mit Mandant und Paketstand, ohne Fachzustand oder Schema zu ändern.
Auch eine oder beide bereits vorhandene Zieltabelle(n) führen zum Stopp bei unverändertem Daten- und DDL-Stand.
Bei unbekanntem Commit-Ausgang bleiben alte und neue Anwendung angehalten. Die Anleitung übernimmt den
Wiederanlaufweg des Berechnungsstand-Upgrades: betroffene Datenhaltung erhalten, Sicherung vor dem Upgrade in
einer getrennten Datenhaltung wiederherstellen, einen tatsächlichen Schreibstand nach der Sicherung klären
und auf dem gesicherten Ausgangsstand den Upgrade-Lauf vollständig wiederholen. Erst Erfolg erlaubt die
Umschaltung auf die geprüfte Datenhaltung. Die Anweisung gilt auch bei nur einer vorgefundenen Zieltabelle.
Historische Stände, gebundene Instanzen und sonstige Konfiguration bleiben erhalten. Bei einem blockierten
Entwicklungsbestand entscheidet der Betreiber über eine getrennte neue Datenhaltung oder über eine reguläre
Freigabe einer fachlichen Änderung, die die betroffenen Definitionen beendet. Eine später regulär
wieder eingeführte Definition erhält den Wirkbeginn dieser Aktivierung. Früher aktivierte Definitionen bleiben
über ihre Lifecycle-Quittungen für `processAborts` identifizierbar. Der einmalige Einrichtungsweg gilt für
alte Entwicklungsdaten ohne Wirkbeginne und ist kein allgemeiner Upgradeweg späterer Releases.

Der Schema-Installer entsteht im selben Muster wie `PostgresRecalculationStandUpgrade`, im Persistenzadapter
mit vorhandener Abhängigkeit auf `blf-model`. Der Installer verwendet die vom gepinnten
Generator abgeleitete Tabellenergänzung, mit angehaltenen alten Schreibern und gesperrten betroffenen Tabellen.
Die Prüfung fährt auf dem vorherigen Katalogschema, mit aktiver Prozessdefinition (Stopp bei unverändertem
Schema und Datenstand), früher aktivierter, inzwischen entfernter Definition und wartender Instanz (Upgrade,
Instanz und Historie erhalten), unklarem Paketstand (Stopp), regulärem Paket ohne Prozesse (Upgrade), bereits
einer bzw. beiden vorhandenen
Zieltabellen (Stopp ohne DDL- oder Datenänderung) und danach
regulärer Neuaktivierung einer früheren Definition (neuer Wirkbeginn und mögliche Abbruchdeklaration).
Die DDL-Fälle prüfen sowohl das Upgrade als auch den Aufbau aus leerer Datenhaltung.

Der PostgreSQL-Durchstich hält bei zeitlich überlappender regulärer Aktivierung und Schrittausführung die
beobachtete Schrittwirkung und Commit-Reihenfolge gegen SPEC-005 Nr. 4 b). Beide Transaktionen nutzen den
gemeinsamen Katalogschutz; eine Schrittwirkung darf nur vor dem Aktivierungscommit festgeschrieben werden.
Der Activity-Fall einschließlich E2E-024 beim laufenden externen Aufruf verbleibt bei
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).

**Operatorfreigabe 2026-12-21:** Spezifikation R2, abgeleitete Sicht und Einrichtungsweg R5 sind angenommen.
Die [unabhängige Nachschau](../../../reviews/2026-12-21-slice-289-aktivierung-plan-und-spec-nachschau.md)
bestätigt die Auflösung aller Befunde der Entwurfsprüfung.

**Operatorfreigabe 2026-12-21:** Sequenz-Metadatenvertrag R2, abgeleitete Sicht und Planpräzisierung R2 sind angenommen.
Die [unabhängige Nachschau](../../../reviews/2026-12-21-slice-289-sequenz-spec-plan-nachschau.md)
bestätigt die Auflösung aller Befunde dieser Entwurfsprüfung.

**Konstruktiver Nachweis** nach
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md).
Der Bau ergänzt den tatsächlichen regulären Produktpfad um autoritative Kontextübergaben. Die bisherigen drei
Lieferpunkte, gültigen Verhaltensergebnisse und ausgeführten regulären Tests bleiben Grundlage. Der neue
Nachweis schließt die örtliche Relation aus tatsächlicher Quelle, vollständig lesbarem Ergebnis, geschlossener
Entscheidung und verbindlichem wirkenden Eingang. Die neue Strukturprüfung trägt die wirkliche Hauptquelle und
gebauten Hauptartefakte, nicht ein getrenntes Ersatzmodell. Die bereits beobachtete neutrale WorkResult-Probe
und die vorhandenen kausal geprüften Portverträge sind bei bestätigter aktueller Bindung wiederzuverwenden.
Die Stellung der vier V-Befunde nennt der Verifier weiterhin bis zur tatsächlichen unabhängigen Nachweisleistung.

| Befund | Tatsächlich zu bauende Konstruktion, normative Bindung und Prüfgegenstände |
|---|---|
| V-1 | Geschlossene Reader-/Teilnahme-/D/O/H-Relation, vollständige State-Lesung mit Count unter derselben Sperre, historische tatsächliche Zeugen, exakter aktivierter Scope-/Schlüssel-Wert, vollständiger Wirkbeginn-/Markerrelation, autoritative NewStart-/Continue-/Abort-/Fehler-Ergebnisse und geschlossene Wirkungsschnittstellen (SPEC-005 Nr. 7). Wirklicher Kandidaten-`apply` nach lesendem `prepare` und Folgeinstanzen gehören zum Inventar. Die normale Erasure-Kante der registrierten Modulstores bleibt eigener bestehender Wirkungseingang. Reguläre gültige und abgewiesene Pakete, Zeitgrenze, Lifecycle-/Scope-Zuordnung, Abbruch, Wartefortsetzung, ungeklärte Fälle und normaler Fehlerabschluss beobachten echte Wirkung. |
| V-2 | Tatsächlich erworbener gemeinsamer PackageHold, derselbe Tx/Schlüssel von Entscheidung bis Wirkung, Rights-Bindung beim Ereignis, unmittelbarer Shared/Exclusive-Lockeintritt und reguläre PG-Commitfolge. PERS-CT-02 hält erneutes SHARED bei gehaltenem SHARED, EXCLUSIVE und ADVANCE ohne Zähleränderung; beide realen Adapter sind Träger. Die reale Prozess-Brokerrolle in `Basiskomposition` bindet Rights SHARED im vorhandenen `beforeTrace`-Hook vor unveränderter vollständiger Nachrichtenprüfung; der spätere lokale Wiedererwerb hält dieselbe Bindung. `ProcessBrokerIntakeTest` und echte Broker-/Nicht-Broker-Durchstiche beobachten erste Sperre, geprüfte Ereignisquelle und Wiedererwerb, keine alternative Paketlockfolge. |
| V-3 | Eine Ein-Tx-Veröffentlichungsroutine mit tatsächlichem vollständigem Vor-/Nachzustand und gemeinsamem Audit unter vorhandenem UnitOfWork-Vertrag. Externer Installer liest aus der tatsächlich gebundenen Modulressource die neutrale erwartete Erweiterung, prüft die vollständige Create-only-DDL-Struktur und den vollständig zugeordneten gesperrten Altbestand; nur der geschlossene Wert wirkt über die einzige JDBC-Routine. Die vier vorhandenen PG-Upgrade- und drei JDBC-Fälle sowie regulärer PG-Auditfehler, erfolgreicher Nachlauf und physische Restore-Template-Kopie mit vollständiger relevanter Zustandsprojektion beobachten die tatsächlichen Daten und den gespeicherten Zustand der neuen Runtime. |
| V-4 | Tatsächlicher Publikationsursprung und vollständiger Nachzustandsvergleich der neu geschriebenen Markierung (Sequenz, Aktivierungszeitpunkt, Principal/Issuer, vollständige Urhebermenge). Die maßgebliche erste gespeicherte Festlegung bindet den tatsächlichen späteren Audit-Actor je Instanz; dessen `occurredAt` ist der tatsächliche Abbruchzeitpunkt. Der bestehende volle PG-Actor-/Marker-/Audit-Durchstich prüft diese tatsächlichen Werte. |

PERS-CT-10 erhält den neutralen Mehrspalten-PK-Prefix-Fall mit offenem numerischem Bound, erstem, fehlendem und
weiterem Element. `UnitOfWork`-, `RecordStore`-, `CounterStore`- und Audit-Verträge (PERS-CT-01/02/03/07/09/10/18/
27/28, ISO-Fälle einschließlich ISO-06) werden mit ihren tatsächlichen lokalen kausalen Orakeln und den real
gebundenen Adaptern gelesen. Bereits bestätigte Vorgängerbelege gelten bei bestätigtem Erhalt der konkreten
Zusage und aktuellen Bindung. Die tatsächliche PG-Integration der Paketsperre und der vorhandene F-5-/F-7-Träger
bleiben Pflicht; sie werden nicht zu einer bloßen Port- oder Diagnosebehauptung.

Die neue Struktur-Fitness nach SPEC-082 prüft die tatsächlichen autoritativen Java-Relationen mittels `JavacTask`
und die wirklichen Hauptartefakte mitsamt JVM-Deskriptoren, synthetischen Zugängen und den engen geprüften
Kotlin-Brückenkörpern über `javap` aus den vorhandenen gepinnten JDKs. Die Gradle-Ausgabe liefert die wirklichen
Main-Quell-/Klassenverzeichnisse bzw. Artefakt-Jars. Der Sensor umfasst `blf-api`, `blf-model`, `blf-catalog`,
`blf-process`, `blf-engine`, `blf-persistence-postgresql` und `referenzanwendung`. Jede neue fachliche Wirkungssenke
ist dem konkreten geschlossenen Erzeuger-/Verbraucherkreis zuzuordnen. Raw-Mutationsinventar, Handler-Execute und
Kandidaten-Apply, tatsächliche Tx-/Key-/Origin-Projektion, Allowlist der spezialisierten Speicher- und Versandfelder,
Ein-Transaktions-Routine sowie echte Create-only- und Restore-Quellenbindung erhalten jeweils konkrete technische
Neutralbeispiele mit richtigem rotem Befund und die tatsächliche grüne Hauptartefaktprüfung nach SPEC-082. Keine
Änderung einer produktiven Schutzregel als Bestandteil der neuen technischen Probe. Der Gate-Eintrag erhält Input-
und Werkzeugbindung und läuft mit den beiden JDKs. Die eigentliche Quelle/Wirkungsrelation wird im unabhängigen
Review der gebauten lokalen Formen gegen SPEC und im Verifier gegen alle wirklich ausgeführten Lieferfälle gehalten.

Die bisherigen Kausalpflichten und sämtliche E2E-Pflichten gelten unverändert. Kein vorab bestätigter Ersatz der
ursprünglichen Abnahme. Eine mögliche Gleich- oder Höherwertigkeit des tatsächlich gebauten vollständigen
konstruktiven Nachweises wird erst nach regulärer, unabhängiger Prüfung entschieden.
Die gemeinsame Prüfung und die Operatorannahme der Fassung R2b vom 2026-12-21 liegen vor;
die [Nachschau](../../../reviews/2026-12-21-slice-289-adr-0145-spec-plan-nachschau.md)
belegt den geprüften Entwurf. Die Abnahmepflichten bleiben offen.

**Startabgleich.** Welle 004 ist eröffnet. 244 und 278 liegen auf `main` in `done/`. Der vorhandene Dispatcher
liefert die Grundlage für den produktiven Abbruchweg. Die drei Lieferpunkte betreffen die gewöhnliche
Paketaktivierung, Instanzwirkung und Dauerhaftigkeit. Vor dem Anspruch gleicht der Implementer die genannten
Schreiborte mit allen aktiven Läufen ab. Bei tatsächlich ausgesetzten 545 und 564 werden `ProcessKernel.kt`,
die Port-Signaturdatei, die Komposition, die Aktivierungs-Durchstiche, die gemeinsam betroffenen DDL-Paare
(insbesondere `fixtures/ddl/referenzschema/schema.yaml` und `schema.sql`) sowie Sensoren, Abdeckungsmatrix
und Stempel für die spätere Integration benannt. Der fortsetzende Lauf übernimmt vor seinem Merge den aktuellen
Stand von `main` und erzeugt die gemeinsam betroffenen DDL-Paare regulär aus den Moduldeklarationen des
kombinierten Stands.


- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle ist eröffnet.
[slice-244](../done/slice-244-prozessstart-aus-rollenzuweisung.md) hat den Prozesskern mit überprüfbaren
Deklarationen angebunden und [slice-278](../done/slice-278-produktive-prozessports-anbinden.md) den persistenten
Dispatcher geliefert. Die beiden Slices sind auf dem Hauptzweig in `done/`. Die unabhängige Prüfung bestätigt
den vollständigen ausführbaren Abnahmeweg nach §3. Die Priorisierung ist entschieden und die gemeinsamen
Schreibpfade mit laufenden Slices sind nach dem Wellenplan verfügbar.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Produktionspfad benötigt einen eigenen vorgelagerten Slice.
- `in-progress` → `open` (blockiert): Eine genannte Vorbedingung ist nicht erfüllt.

**Rückführungsgrund (2026-12-21).** Die unabhängige Verifikation des Prüfstands `796c8715d`,
Bericht `2026-12-21-slice-289-verifikation.md` im Verzeichnis `docs/reviews/` des erhaltenen Zweigs `slice-289`
(`b9542bf77`), führt V-1 bis V-4 offen. Für die eigenständigen Kausalaussagen ist der vollständige
ausführbare Abnahmeweg nach §4 derzeit nicht bestätigt; damit ist die Rückführungsbedingung eingetreten.
Der Operator hat die Wiederaufnahme von 545 und 564 priorisiert und beauftragt die parallele Weiterarbeit
an der Abnahme von 289. Bisher verantwortlich: Codex (Implementer),
Zweig `slice-289`. Die Zweigspitze und der Arbeitsbaum bleiben erhalten. Die offenen Lieferpunkte,
Verifikationsbefunde und fälligen Closure-Läufe verbleiben bei diesem Slice. Die Reservierung der
gemeinsamen Implementer-Schreibpfade endet mit der Rückführung. Architect und Verifier klären den
ausstehenden vollständigen Abnahmeweg parallel; der Zeitpunkt der Wiederaufnahme des Implementer-Laufs
folgt dem Starttrigger oben.

**Wiederaufnahme (2026-12-21).** Der Operator hat den gemeinsam nachgeprüften konstruktiven
Entwurf R2b und die Wiederaufnahme freigegeben. Der Bericht
`2026-12-21-slice-289-adr-0145-spec-plan-nachschau.md` im Reviewverzeichnis des wiederaufzunehmenden Zweigs
bestätigt die konkrete Vor-Bau-Machbarkeit des vollständigen Bau- und Nachweisplans.
Der erhaltene Zweig `slice-289` (`b9542bf77`) übernimmt nach dem Anspruch den aktuellen Hauptzweigstand.
Der neue Bauauftrag folgt der angenommenen Spezifikation und dem gemeinsam geprüften §3. V-1 bis V-4
bleiben bis zur tatsächlichen unabhängigen Bestätigung der stärkeren technischen Zusagen offen.
Die gemeinsamen Schreibpfade werden nach §5 des Wellenplans abgestimmt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Lieferpunkte sind belegt. Die vier dort benannten Kausalaussagen V-1 bis V-4 tragen die vollständigen
konstruktiven Nachweisketten nach SPEC-005 Nr. 7 i) einschließlich der tatsächlich beobachteten neutralen
technischen Gegenbelege, regulären Wirkungsbelege und unabhängigen Bestätigung sämtlicher zugehöriger Prüfglieder.
Die übrigen Fach-, Sicherheits-, Fitness-, Rotbeleg-, Integrations-, E2E- und Release-Pflichten gelten fort.
`make gates` ist grün und die Closure-Notiz verankert den Review.

**Operatorfreigabe 2026-12-21:** Der Operator hat
[ADR-0148](../../adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md)
und die gemeinsam nachgeprüfte Spezifikation R4 angenommen. Die
[konstruktive Gesamtverifikation](../../../reviews/2026-12-21-slice-289-adr-0145-konstruktive-verifikation-gesamt.md)
auf `e443a40b6` und die
[Spec-/ADR-Nachschau](../../../reviews/2026-12-21-slice-289-adr-0148-spec-nachschau.md) tragen die präzise
Teilablösung der vier besonderen technischen Kausalbelegformen. Die vollständige reguläre Abnahme
und unabhängige Verifikation des endgültigen integrierten Lieferstands bleiben geschuldet.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine verspätete Zustellung muss den haltbaren Wirksamkeitsbeginn gegen den Ereigniszeitpunkt prüfen.
  **Ausgang:** entfallen. Die Abschlussverifikation bestätigt den regulären Broker- und
  Nicht-Broker-Zeitgrenzbeleg mit und ohne Prozessadapter auf `92cad4a2c`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Die neutrale Teilnehmer- und Katalogbindung, der persistierte Wirkbeginn und die
  Abbruchfestlegung gelten im regulären Aktivierungscommit. Die unabhängige
  [konstruktive Gesamtverifikation](../../../reviews/2026-12-21-slice-289-adr-0145-konstruktive-verifikation-gesamt.md)
  und ihre [Nachschau](../../../reviews/2026-12-21-slice-289-adr-0145-konstruktive-verifikation-nachschau.md)
  belegen die vollständigen technischen Ketten am Stand `e443a40b6`. Der gemeinsam nachgeprüfte R4-Entwurf
  und die Operatorannahme von [ADR-0148](../../adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md)
  halten diese vier technischen Kausalaussagen nach SPEC-005 Nr. 7 i) verbindlich.
  Die regulären Wirkungs-, Audit-, Restore-, Integrations-, Gegenbeleg- und Release-Pflichten bleiben gültig.
  Der integrierte Produktstand `e5d54dc59` hält beide Kompositionsprofile, die tatsächlich gebundenen
  Speicher und den vollständigen Schema-/Upgrade-Beleg. Die
  [unabhängige Integrationsprüfung](../../../reviews/2026-12-21-slice-289-564-merge-review.md)
  verankert die nachgezogene reguläre Startup-Fixture. Die finale Abnahme beobachtet den regulären
  produktiven Pfad einschließlich der persistierten Wirkungs- und Auditwerte.
  [Abschlussverifikation](../../../reviews/2026-12-21-slice-289-adr-0148-abschlussverifikation.md)
  bestätigt auf `29b404b12` V-1 bis V-4, sämtliche drei Lieferpunkte und keine neuen Befunde.
  Der volle `make -j1 gates integration-test spec-abdeckung`-Lauf auf `fdcc7b72166183e77240b67b8ed318c8ff7b9e6c`
  meldete Exit 0 mit passendem Gate-Marker: Strukturfitness auf beiden JDKs je 2625/0, 12 erwartete
  technische Neutralbefunde je JDK, 592 Verträge PASS, 119/119 PostgreSQL-Verträge, vier Upgradefälle
  erfolgreich, fünf Integrationseinheiten PASS einschließlich der DDL-Stichprobe, 23 Module ohne
  Coverage-Unterschreitung. Die Spec-Matrix zählt 2992 getaggte Fälle, 589 Festlegungen ohne Nachweis und
  0 Formbefunde. Die spätere Normintegration `29b404b12` bestätigt `docs-check-host spec-abdeckung stempel-check`
  Exit 0 (3329 Dateien, 0 Befunde, Matrix unverändert, gültige Stempel). Der unabhängige Diff-Abgleich
  bestätigt bytegleiche Prozessnormen SPEC-005/082 und unveränderte Produkt-, Build-, Test- und Werkzeugeingänge
  zum tatsächlichen E2E-Stand gemäß
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1.
  Die zusätzliche Modulbindungsfestlegung ist durch
  slice-572 mit ihrem eigenen Bau und allen Produktnachweisen getragen. Die vollständige Gesamtprüfung des
  späteren Merge- und Lifecycle-HEAD auf main bleibt vor dem Push fällig.
  Der saubere Belegcommit `15b6ea212` verankert den unveränderten unabhängigen Abschlussbericht
  und den rein mechanischen Main-Belegmerge `0cdd9fbb9`; `make docs-check-host stempel-check`
  meldet dort Exit 0, 3330 Dateien ohne Befund und gültige Stempel.
- **Was ging anders als geplant:** Der zunächst ausgeführte Abnahmeweg hielt V-1 bis V-4 offen.
  Nach der Rückführung gemäß §4 wurden die autoritativen Übergänge und der vollständige konstruktive
  Abnahmeweg mit [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)
  neu festgelegt. Die positive Gesamtverifikation und der angenommene präzise SPEC-005-Nachweis nach
  [ADR-0148](../../adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md) tragen die endgültige technische Fitness.
  Nach der Integration aller Vorgänger zeigte der erste tatsächliche PostgreSQL-Durchstich
  auf `0f32d1c28` 161/202 bestandene Fälle; alle acht Prozessaktivierungsfälle bestanden bereits.
  Das Legacy-Schema brauchte den vorhandenen Adapter-Paketzähler. `60ad75c31` ergänzte die kanonische
  Ressource in seiner Ableitung und im Tabellenorakel, hielt die vollständigen regulären Sperrfolgen
  der zwei Rights-Fälle und setzte die Ereigniszeit im Aufbewahrungsdurchstich nach den wirklichen Wirkbeginn.
  Der zweite reguläre Lauf auf `60ad75c31` bestand 201/202. Der verbliebene Vormerkungsfall hatte
  einen Trigger vor der tatsächlichen Aktivierung datiert. `92cad4a2c` bindet beide regulären Ereigniszeiten
  an den tatsächlichen Wirkbeginn und erhält Zustellfolge, Verbrauchs-, Frist- und Bereinigungsorakel.
  Die unabhängige [Nachschau der E2E-Korrekturen](../../../reviews/2026-12-21-slice-289-e2e-korrektur-review.md)
  bestätigt die fachlichen Orakel. Der erfolgreiche vollständige Durchstich belegt alle 216 Fälle.
- **Steering-Loop-Eintrag:** Die fachliche Kausalkette bezeichnet ihre tatsächlichen Quellen, die
  Transaktions-, Schlüssel- und Herkunftsbindung, die vollständigen fachlichen Relationen und sämtliche
  produktiven Wirkungseingänge. Ihre vollständige Strukturfitness trägt konkrete technische Neutralbelege;
  die gespeicherten Wirkungen bleiben am regulären Produktpfad Gegenstand der Abnahme. Beim Erweitern des
  Wirkbeginnvertrags werden auch die bereits vorhandenen Durchstiche des Prozessstarts, seiner
  Vormerkung und seiner Aufbewahrung auf die tatsächliche Aktivierungszeit gehalten.
  Die geschärfte Regel des technischen Nachweises ist verkörpert
  — liegt in `spec/specification.md §SPEC-005 Nr. 7 i)` und `harness/sensors/process-proof-check.md` · seit slice-289.
- **Beobachtungs-Register:** Belege `evidence/slice-289.md` in
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`,
  `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand`,
  `BEO-ALL/tragende-stelle-ohne-fall` und
  `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich`.
  Der gemeinsame Spec-Review präzisiert die tatsächliche Dauer der Sperre und die Herkunft
  des späteren Auditzeitwerts; die Nachschau bestätigt beide Stellen.
- **Folge-Slices:** [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) verwendet die
  Ereignisdeklaration. [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) trägt
  die laufende externe Activity einschließlich E2E-024. Die vollständige reguläre Release-Abnahme
  behält ihre vorhandenen Träger.
- **Risiken aus §6:** Das Risiko des fehlenden Wirkbeginnabgleichs bei verspäteter Zustellung
  ist durch die tatsächlich ausgeführten Zeitgrenzfälle mit und ohne Prozessadapter im normalen
  Broker- und Nicht-Broker-Weg entfallen. `ProcessActivationTest`, `ProzessBrokerDurchstichTest`
  und `ProzessAktivierungDurchstichTest` verankern den gespeicherten Wirkbeginn und die beobachtete
  Wirkung an der Zeitgrenze.

### Tatsächliche Closure-Durchstiche

Beide Targets liefen nacheinander am sauberen Stand `92cad4a2c58994da1cad1ed639e696ff43bb3b19` und
am selben Artefakt `sha256:0eaf9ebc2ece8fd9c445f8c02cacde25e5df50fba5a765dab38e48ac3160a286`.

| Target / JUnit-Task | Fälle PASS | Fehler / Errors / Skip | JUnit-Suitezeit | Exit |
|---|---:|---|---:|---:|
| `make e2e-embedded`, `durchstichTest` | 202 | 0 / 0 / 0 | 522,190 s | 0 |
| `make keycloak-e2e-embedded`, `keycloakTest` | 13 | 0 / 0 / 0 | 24,225 s | 0 |
| `make keycloak-e2e-embedded`, `ganzerWegTest` | 1 | 0 / 0 / 0 | 8,835 s | 0 |

Die Summe der JUnit-Suiten beträgt 555,250 s. Die unabhängige Verifikation nennt zusätzlich die
beobachteten Logintervalle bis zur letzten Ausgabe (563,360 s und 179,605 s) sowie die Zeitspannen der
Laufnachweismarken (PG 552,604 s, Keycloak 83,242 s und ganzer Weg 71,891 s).
Die tatsächliche vollständige Wandzeit je Target ist aus den technischen systemd-Scope-Meldungen
`Started` bis zur abschließenden `Consumed`-Meldung nach Cleanup ermittelt. Es gilt die Zeitdifferenz
der Journal-Zeitstempel. Die in der Meldung enthaltene CPU-Zeit ist ein anderer Messwert.

| Stand und Target | systemd-Scope | Beginn und Ende am 2026-12-21 (MEZ) | Exit | Wandzeit (s) |
|---|---|---|---:|---:|
| `0f32d1c28` PG | `run-r0df1a4567e20458693cfd725ebf2eff6.scope` | 17:40:36.684738 – 17:48:42.822051 | 2 | 486,137313 |
| `60ad75c31` PG | `run-rcf764c6aae7a42898d6118846dcab932.scope` | 18:07:44.168679 – 18:16:28.649928 | 2 | 524,481249 |
| `92cad4a2c` PG | `run-r5c09ca2227334840aa9df89e19e13582.scope` | 18:18:37.344821 – 18:28:12.013051 | 0 | 574,668230 |
| `92cad4a2c` Keycloak und ganzer Weg | `run-r943957d90713464e8dddfc95d0625c39.scope` | 18:28:45.849819 – 18:31:47.402311 | 0 | 181,552492 |

Die erfolgreiche serielle Abnahme beansprucht 756,220722 s (Schwelle T3 1200 s nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)). Die beiden roten Vorläufer beanspruchen
zusätzlich 1010,618562 s. Die Summe aller vier vollständigen Scope-Intervalle beträgt 1766,839284 s.
Die erfolgreiche Prüffolge und der tatsächliche Zusatzaufwand sind getrennt erfasst.

Der zusätzliche Kataloglauf `make e2e-report` meldet Exit 2, 214 Fälle ohne Szenariozuordnung und
49 fehlende Kataloganforderungen (263 globale Zuordnungsbefunde). Die Abschlussverifikation bestätigt
die konkreten fallbezogenen SPEC-005 Nr. 4/6, SPEC-441 Nr. 3 und weiteren zugehörigen Kennungen sowie
SPEC-280 als Zuordnung zu [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
Die lokale DoD des Slice ist vollständig belegt.
Die vollständigen Szenarien E2E-023/024 und weiteren Kompositionen gehören zur globalen
Release-Katalogzuordnung nach SPEC-283; die externe Activity aus E2E-024 trägt ausdrücklich slice-297.
Die vollständige Release-Katalogabnahme bleibt fällig.


## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen.** Regelprüfung und produktive Verarbeitung sind durch eigene Verträge
und Prüfpfade getrennt. Der Slice arbeitet auf einem Bestand aus Reader, Ports und Repository-Gates.

**Vorgelagert — offene Beobachtungen sichten.** Die Welle führt die Sichtung unter §4. Für diesen Slice sind
die vorhandenen Erwartungen aus den produktiven Durchstichen und die Abdeckung der Gegenfälle relevant.

### Sub-Area: Regelverarbeitung im Framework

- **Modus:** GF.
- **Konventionen-Dichte:** Der Kern verwendet vorhandene Typregistratur, Ports und Testaufbauten.
- **Phase-Reife:** Der neue Pfad wird am bestehenden Persistenz- und Durchstichaufbau gebunden.
- **Evidenz-/Diskrepanz-Risiko:** Die E2E-Fälle unterscheiden angebundene und bloß vorhandene Funktionen.
- **Reconciliation-Aufwand:** Der Slice erfasst Abweichungen zwischen seinem Produktionspfad und den Lieferpunkten.
