# Slice slice-776: Driving Ports im Kontext einer Activity sperren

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
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) (Ende des Kontexts)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 d) · `SPEC-279` Nr. 1 · `SPEC-057` (`SEC-57`) · `SPEC-486` Nr. 1 b) und Nr.
3 · `SPEC-531` Nr. 3 · `SPEC-336` Nr. 1 · `SPEC-357` Nr. 2 · `SPEC-484` · `SPEC-300` Nr. 2 e) · `SPEC-128` —
gelesen, nicht geändert.

**Verantwortlich:** Claude (slice-776)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede ändernde Operation eines Driving Ports weist einen Aufruf aus dem Ausführungskontext einer Activity mit
`ACCESS_DENIED` ab, bevor eine Activity laufen kann.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-297-plan-review.md)): Teil A aus
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
Er liegt davor, damit keine Activity läuft, bevor
die Ports sie abweisen.

**Nachtrag aus dem [Code-Review](../../../reviews/2027-01-01-slice-776-review.md), F-3:** `AdoptOperatorBindings` warnt
wegen `changedBy` ohne Principal auch dann, wenn es die Übergabe vor der Bereitschaft mit `NOT_INITIALIZED` abweist.
`SPEC-357` Nr. 2 verlangt den Eintrag für jede solche Übergabe, „auch eine abgewiesene“, ohne einen Code auszunehmen;
`SPEC-336` Nr. 1 sagt dasselbe für die Allowlist, und `TenantAllowlist` hält es. Die Korrektur gehört hierher, weil
dieser Slice die Reihenfolge am Eingang der Übergabe festlegt und der Satz zu G1c sonst nur für eine von zwei
Abweisungen gilt. Die Bereitschaft geht der Sperre weiter vor.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Aufruf einer Activity und keine `ProcessCommands` —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- `SEC-57` mit laufender Activity in `make e2e-embedded` —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md), weil hier noch keine Activity läuft.
- `ARCH-NEG-19` mit Regel, Beispiel und Prüfung im Testkit —
  [slice-781](../open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md), nach
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
  Erst dort gibt es `ProcessActivity` und ein
  Modul mit einer Activity. Bis dahin hält das Review die Regel (`SPEC-082`); die Sperre zur Laufzeit wirkt unabhängig
  davon.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Kontext:** Er gilt für den Thread der Activity und alle, die sie startet, und endet, wenn ihr `execute` endet.
      G2 bis G4 sind belegt, ihre Mutationen rot. Beleg: `ActivityAllowlistTest`, `ActivityPortsTest`,
      `ActivityObjectPortTest`; Verifikation M1, M2 und M12.
- [x] **Sperre:** Jede ändernde Operation jedes Driving Ports prüft ihn vor jeder Wirkung. G1 und G6 sind belegt, ihre
      Mutationen rot. Beleg: `ActivityPortsTest`, `ActivityDoublesTest`, `DrivingPortInventoryTest`; Verifikation M3 bis
      M11 und M13 bis M17.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein. Beleg: Tabelle „Gebaute Fälle und gesehene Mutationen“ in §3 und die
      Verifikation.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt. Beleg: `24a8f809b`.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Beleg: Lauf auf `24a8f809b`, Exit 0.
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. Beleg: `24a8f809b`, Exit 0; danach ändern sich nur Markdown-Dateien unter `docs/` und `spec/`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Beleg: Review, Nachschau und
      Verifikation vom 2027-01-01, in §7 verlinkt.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### A. Kontext und Übergabe der Freigeberschlüssel

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/ActivityExecutionContext.kt` | neu | Kontext für die Dauer eines Aufrufs. Die an gestartete Threads vererbte Marke wird am Ende für alle ungültig. |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/TenantAllowlist.kt` | ändern | Die einzige Operation des `AllowlistPort`, `apply`, in beiden Geltungsräumen sperren. |
| `blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/ActivityAllowlistTest.kt` | neu | Unit-Fälle mit `CatalogFixture` und dem echten Port. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | ergänzen | Allein die eigenen Fälle bei `make test` im Fall-Commit. |

Der Kontext umschließt den Aufruf auch bei einer Ausnahme. Nur der umschließende Aufruf beendet
seine Marke. Der Kontext gehört zu `blf-model`. Weder ein neuer Port noch ein Eingriff in
`TenantRun` oder die Fehlerbehandlung der Worker ist vorgesehen. Den Aufruf von `execute` bindet 297.

`Allowlist.kt` in `blf-api` führt `apply` ohne Sicherheitskontext. Die Angabe `changedBy` bestimmt
keine Berechtigung. Die Warnung aus `TenantAllowlist.apply` und `warnActor` bleibt auch bei einer
Abweisung vor der Initialisierung erhalten. Für die Entscheidung hat `NOT_INITIALIZED` Vorrang,
dann folgt die Sperre vor `objectId`, der Kopie der Einträge, der Gültigkeitsprüfung und der Transaktion.
Für die Meldung der Abweisung stehen `FrameworkLog.log` und `scopeFields` wie bei `warnActor` bereit.
`TenantAllowlistInputTest` belegt die Warnung außerhalb des Kontexts und zeigt den Mitschnitt am Logger.

| Zelle | Unit-Fall am selben Port | Erwartung | Rote Mutation |
|---|---|---|---|
| A1 · G1 | Mandant und Installation, je vor und nach Initialisierung im Kontext. Gültige Änderung, ungültige Liste, fehlende Installationskennung bzw. gesperrter Mandant. | Vorher `NOT_INITIALIZED`, danach `ACCESS_DENIED` auch bei den anderen Fehlern. Kein Eintritt in die Übernahme, Stand, Aktivierungssperre und Audit unverändert. Ohne Kontext gelingt die gültige Änderung. | Abfrage entfällt, steht vor der Initialisierung oder nach der Prüfung der Installation. Abweisung schreibt Audit. |
| A2 · G1 | Je Geltungsraum und Initialisierung aus A1 mit und ohne Kontext. `changedBy` fehlt, nennt einen Principal oder keinen. | Bei Activity-Abweisung nennt das Log die Abweisung ohne Inhalt. Genau eine Warnung wegen `changedBy` allein bei mitgegebener Angabe ohne Principal, auch vor der Initialisierung. Jeweils Operation und `tenant_id` bzw. `scope=installation`, kein übergebener Wert. | Meldung entfällt, gibt die Eingabe aus oder verwendet den anderen Geltungsraum. Warnung erst nach der Sperre. |
| A3 · G2, G3 | Gültige Änderung im Kontext, im gestarteten Plattform-Thread, virtuellen Thread und dessen Kind. Gleichzeitig versucht ein davon unabhängiger Thread dieselbe Operation. | Alle im Kontext abgewiesen, allein die unabhängige Übergabe gelingt. | Kontext nur am ersten Thread, nur an direkten Kindern oder prozessweit. |
| A4 · G4 | Dasselbe Kind versucht die Änderung vor und nach dem Ende des Aufrufs, je bei Rückkehr und Ausnahme. Erneuter Aufruf auch auf dem ersten Thread. | Vorher gesperrt, danach gelingt die gültige Übergabe. Die ursprüngliche Ausnahme erreicht den Aufrufer. | Nur den ersten Thread frei geben oder nur bei normaler Rückkehr. |

**A1, erster Lesezugriff.** Eine eigene `List<AllowlistEntry>` mit gültigen Einträgen zeichnet
den ersten Zugriff auf, auch auf `size`, `isEmpty`, `get` oder `iterator`. Für Mandant und
Installation bleibt der Mitschnitt im Kontext bei `NOT_INITIALIZED` und bei `ACCESS_DENIED` leer.
Als Gegenprobe gelingt dieselbe Änderung nach der Initialisierung außerhalb des Kontexts und der
Mitschnitt zeigt den Zugriff. Rote Mutation für A1 ist allein das Vorziehen von `entries.toList()`
zwischen Initialisierungsprüfung und Sperre. `objectId` bleibt hinter der Sperre. Trotz unverändertem
Fehlercode meldet die Liste den Zugriff.

**A4, getrenntes Ende.** Zwei unabhängig gestartete Aufrufe mit je einem Kind laufen gleichzeitig
im Kontext. Beide sind zunächst gesperrt. Nach Rückkehr oder Ausnahme des ersten gelingt die Änderung
seines Kindes. Der zweite Aufruf und sein Kind bleiben bis zu dessen eigenem Ende gesperrt.
Bei geschachtelten Aufrufen auf demselben Thread bleiben nach Rückkehr oder Ausnahme des inneren
Aufrufs der äußere und dessen Kind bis zum äußeren Ende gesperrt. Danach gelingt die Änderung wieder.
Rote Mutationen sind eine gemeinsame Marke, das Warten auf das Ende aller Aufrufe und das Löschen
der äußeren Marke beim Verlassen des inneren Aufrufs.

Die Fälle koordinieren laufende und beendete Arbeit über Signale. A belegt die Unit-Fälle mit
`make test` im Bericht von `blf-catalog` und die roten Mutationen in Wegwerfkopien des committeten
Stands. Die Erzeugnisse bleiben dort. Die lesende Operation aus G3, die anderen Ports und G6 folgen in B.

### B. Übrige Ports und Gesamtprüfung nach Übergabe

Die Übergabe nach §4 liegt vor. Die Liste der Umsetzungen ist am Stand `ec2af1723` neu erhoben.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/ActivityBarrier.kt` | neu | Eine Abweisung für alle Umsetzungen: Log mit Operation, Code und Geltungsraum, dann `ACCESS_DENIED`. `TenantAllowlist.kt` benutzt sie statt des eigenen Zweigs. |
| `ObjectComponent.kt` mit den herausgezogenen Prüfungen der Form in `ObjectCallForm.kt`, `RulePackageCatalog.kt`, `AdoptOperatorBindings.kt`, `BrokerMessageIntake.kt` | ändern | Prüfung vor jeder ändernden Operation. Am Objektport deckt sie auch die Anlage über `BoundObjectCreator`. Am Nachrichteneingang entspricht `RETRY` ohne Annahme dem `NOT_INITIALIZED`. |
| `ProcessKernel.kt` mit `advance` und `runDue` und dem herausgezogenen Eingang `ProcessEntry.kt`, `EventProcessing.kt`, `RuleActivationWork.kt`, `RecalculationRunner.kt`, `RecalculationCatchup.kt`, `IssuerRejections.kt`, `PseudonymKeyWork.kt`, `OrderProcessor.kt` | ändern | Jede Umsetzung von `BackgroundWorkPort` und `IamBackgroundWorkPort` am übergebenen Stand prüfen |
| `DefaultReidentification.kt`, `GrantTransactions.kt`, `DefaultPseudonymizationRuns.kt` in `blf-security` | ändern | G1d an `request`, `read`, `decide`, `execute` und `resume`, G3 an `list` und `read` der Läufe |
| `IssuerRejections.kt` in `blf-security` | ändern | G1d auch an `record` vor dem Zähler und vor dem Audit |
| `Abschalten.kt` in der Referenzanwendung | lesen | Beide Varianten von `admittedWhen` für G1b |
| `ActivityPorts.kt`, `ActivityPortsTest.kt`, `DrivingPorts.kt` und `DrivingPortInventoryTest.kt` in `referenzanwendung/src/test/` | neu | G1b am gebundenen Port. G6 findet die Umsetzungen aller Module über den Klassenpfad. |
| Doubles der BLF-Ports in `blf/testing/blf-testing/src/testFixtures/` | ändern | Dieselbe Abweisung wie im Kern, unmittelbar nach `NOT_INITIALIZED` |
| `soll.tsv` und `JvmProofPolicy.java` in `tools/repo/process-proof/` | ändern | Vier gehaltene Körper tragen die Sperre; `ProcessEntry.step` kommt dazu, damit die Bereitschaft am Prozessschritt gehalten bleibt |
| `docs/user/autorisierung-einrichten.md` | update | Ende des Kontexts, Grenze zu Thread-Pools |
| `ActivityObjectPortTest.kt` und `ActivityDoublesTest.kt` in `blf/testing/blf-testing/src/test/` | neu | Objektport mit echtem Kern und Bestand (G1, G3, G4), dieselben Aufrufe an den Doubles |
| `harness/sensors/process-proof-check.md` | update | Gehaltener Eingang des Prozessschritts mit Bereitschaft und Sperre |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Umsetzungen am übergebenen Stand.** Ändernd und hier zu sperren sind die Klassen der Tabelle oben.
Lesend bleiben `BusinessLogicRuntime`, `ObjectQueryPort`, `ProcessInstanceQueryPort`, `SchemaQueryPort`,
`IssuerKeyRecordPort`, `AuditVerifier` und `list` und `read` am `PseudonymizationRunPort`. Die Hüllen der Komposition
(`admittedWhen`, `CalculationMessaging.kt`, `Basiskomposition.kt`) reichen an diese Klassen weiter. Für die übrigen
Ports aus `SPEC-279` Nr. 1 gibt es keine produktive Umsetzung. G6 ordnet ihre Operationen ein und wird mit der ersten
Umsetzung ohne Fall rot.

**`read` am `ReidentificationPort` ist ändernd.** Es schreibt eine abgelaufene Freigabe als `EXPIRED` fest und
damit mehr als ein Audit-Ereignis. Nach `SPEC-401` Nr. 3 d) fällt es unter die Sperre; die Spezifikation geht der
früheren Fassung von G1d vor, die `read` zugänglich ließ.

**Form der Fälle.** Ein Aufbau in der Referenzanwendung baut jede Umsetzung über Ports, die jeden Zugriff
aufzeichnen. Im Kontext bleibt die Aufzeichnung leer, ohne Kontext erreicht derselbe Aufruf einen Port oder endet mit
dem Fehler seiner Eingabe. Jeder Fall vergleicht Code, Text, Ursache und den ganzen Logeintrag. G6 nimmt die Umsetzungen
aus dem Klassenpfad und verlangt für jede einen Eintrag in diesem Aufbau.

#### Gegenfälle zum Vorrang der Sperre

Für `runDue` prüfen die Unit-Fälle je Umsetzung aus der Dateitabelle und je unterstützter Arbeit
die folgenden Paare. Ein unzulässiger Geltungsraum ist für Arbeiten eines Mandanten `Installation`,
für `IssuerRejections` sind es `Tenant` und `AllTenants`. Eine fremde Arbeit kommt am IAM-Port aus
einem anderen Modul.

| Zelle | Unit-Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| G1a | Eigene und fremde Arbeit jeweils mit zulässigem und unzulässigem Geltungsraum. Im Kontext und bereit. | Immer `ACCESS_DENIED`, vor `TenantRun` und Mandantenliste, kein Arbeitsbeginn. Ohne Kontext liefern die ungültigen Paare `SCHEMA_VALIDATION_FAILED`. | Je Eingang erst `work` oder erst `scope` prüfen, in `TenantRun` verlegen oder die Abweisung in einen Mandantenfehler übersetzen. |
| G1b | Dieselben Paare im Kontext vor der Initialisierung und nach der Freigabe. Bei `IssuerRejections` auch mit fehlender Installationskennung. | Vorher `NOT_INITIALIZED`, danach `ACCESS_DENIED` auch vor dem Fehler der Kennung. | Sperre vor Bereitschaft oder erst nach der Prüfung der Installationskennung. |
| G1c | `AdoptOperatorBindings.apply` im Kontext mit gültiger Übergabe bzw. ungültigen Bindungen, dazu vor der Bereitschaft mit und ohne Kontext. `changedBy` fehlt, nennt einen Principal oder keinen. | Bereit immer `ACCESS_DENIED`, Log der Abweisung ohne Inhalt, kein Audit und keine Übernahme. Vor der Bereitschaft `NOT_INITIALIZED` ohne Eintrag zur Activity. Zusätzlich genau eine Warnung wegen `changedBy` allein bei übergebener Angabe ohne Principal. Sie nennt `operation` und `tenant_id` ohne den Eingabewert. | Abweisung überspringt `warnActor`, warnt doppelt oder nennt den Wert. Warnung erst nach der Bereitschaft. |
| G1e | Je gesperrter Operation eine Eingabe, die an einer Formprüfung der Umsetzung scheitert, je Prüfung eine eigene: `commandId`, `correlationId`, Typ, Merkmal, Relationstyp in `relations`, `addRelations` und `removeRelations`, Paketangaben, Kopffelder der Nachricht. Nicht bereit und aus dem Kontext; am Objektport Kern und Double. | `NOT_INITIALIZED` vor `ACCESS_DENIED`, beide vor `SCHEMA_VALIDATION_FAILED`. Ohne Kontext gilt der Fehler der Eingabe. | Je Prüfung: vor Bereitschaft und Sperre gezogen. |
| G1d | `request`, `read`, `decide`, `execute`, `resume` und `record` je vor und nach Initialisierung im Kontext. Gültige und fehlerhafte Eingaben, an `request` auch die Leseprobe aus A1 für `attributeIds`. | `NOT_INITIALIZED` vor `ACCESS_DENIED`, keine Kopie, Transaktion oder Prüfung der Eingaben. Kein Verbrauch der Freigabe, kein neuer Lauf oder Zählereintrag. `read` und `list` der Läufe bleiben zugänglich, soweit berechtigt. | Je Eingang Sperre auslassen, erst nach Eingabeprüfung oder `session.consume` prüfen, bei `record` allein das Audit unterdrücken oder alle Lesungen sperren. |

G1a läuft auch direkt an `RecalculationRunner` und `OrderProcessor`. `OrderProcessor` hat dort keine
Bereitschaftsabfrage, `RecalculationRunner` allein mit einer Schreibsitzung der Module. G1b prüft bei
diesen beiden die gebundenen Ports mit den beiden Varianten von `admittedWhen` aus `Abschalten.kt` in den
Unit-Fällen der Referenzanwendung. Die Hüllen bleiben
unverändert. Bei den übrigen Umsetzungen steht G1b am jeweiligen Eingang. In G1c muss die Meldung
aus `applyLocked` auch dann erhalten bleiben, wenn die Sperre schon in `apply` vor den Sperren für
Restore und Mandant greift. Kontrollfälle ohne Kontext halten die einfache Warnung auch dort.

### Matrix beider Abschnitte

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | je ändernde Operation jedes Driving Ports aus dem Kontext, wo vorgesehen mit berechtigtem Principal | `ACCESS_DENIED`, keine Änderung, kein Audit, Log ohne Inhalt | Unit | je Port die Prüfung entfernen, Audit schreiben oder Eingabe protokollieren |
| G2 | dieselbe Operation aus einem gestarteten Plattform-Thread, einem virtuellen Thread und dessen Kind, während die Activity läuft | `ACCESS_DENIED` | Unit | Kontext nicht vererbt |
| G3 | lesende Operation aus dem Kontext; ändernde eines anderen Threads zur selben Zeit | beide gelingen | Unit | Kontext gilt für den ganzen Prozess; jede Operation gesperrt |
| G4 | ein aus dem Kontext gestarteter Thread lebt weiter, nachdem `execute` zurückkehrte bzw. eine Ausnahme warf (je ein Lauf) | die Operation folgt ihrem Principal | Unit | Ende hebt allein den Eintrag des ersten Threads auf; Ende allein nach normaler Rückkehr |
| G6 | alle Driving Ports nach `SPEC-279` Nr. 1 in `blf-api` und `open-iam-api`; alle Klassen der Module, die einen davon umsetzen | jede Operation ist als lesend oder ändernd eingeordnet; jede ändernde jeder Umsetzung endet aus dem Kontext mit `ACCESS_DENIED`. Der Fall wird rot bei einem Port ohne Einordnung, einer neuen Operation ohne Einordnung und einer Umsetzung ohne Fall in G1 | Unit, `referenzanwendung` | Umsetzung ohne Prüfung ergänzt; Operation aus der Einordnung entfernt |

Die Prüfung steht in jeder ändernden Operation unmittelbar nach der auf `NOT_INITIALIZED` und vor jeder anderen, bei
`runDue` vor der Prüfung von `work` und `scope` und vor `TenantRun`.

**Gebaute Fälle und gesehene Mutationen.** Der Lauf fuhr in einer Wegwerfkopie des Commits `1fd6698c5`, je Mutation
mit genau einem Treffer ihres Musters je Datei; alle 119 wurden rot. Nach dem Review kamen 63 Mutationen zu G1c, G1e
und den Doubles dazu, in einer Kopie, die dem Commit `a58f7f3a6` bis auf den Umbruch von `harness/sensors/test.md`
gleicht; alle wurden rot. Die Zeilen „aus der Verifikation“ fuhr der Verifier am Stand `24a8f809b`
([Bericht](../../../reviews/2027-01-01-slice-776-verifikation.md), M2, M6 und M8).

| Zelle | Fälle | Rote Mutationen |
|---|---|---|
| A1, A2 | `ActivityAllowlistTest`, `ActivityPortsTest` | Sperre fehlt, steht vor der Bereitschaft, nach der Installationskennung oder nach der Kopie der Liste. Warnung nach der Sperre oder doppelt, falscher Geltungsraum, Eingabe im Log. |
| A3, A4, G2, G4 | `ActivityAllowlistTest`, `ActivityPortsTest`, `ActivityObjectPortTest` | Marke nicht vererbt, im ganzen Prozess, Ende nur am ersten Thread, Ende nur nach Rückkehr, gemeinsame Marke, äußere Marke gelöscht. |
| G1 | `ActivityPortsTest`, `ActivityObjectPortTest` | Je Operation jeder Umsetzung: Sperre fehlt. Je Eingang: Sperre vor der Bereitschaft und, wo er Form oder Mandant prüft, danach. Transaktion oder Audit bei der Abweisung, kein Log, Mandant ohne Form oder falscher Geltungsraum im Log, zusätzlicher Text der Ausnahme. |
| G1a | `ActivityPortsTest` | Je `runDue`: `work` oder `scope` zuerst geprüft. Am `RecalculationRunner` Sperre erst in `TenantRun`, am `ProcessKernel` allein `PROCESS_STEP` gesperrt. |
| G1b | `ActivityPortsTest` | Sperre vor der Bereitschaft, beide Varianten von `admittedWhen` ohne Bereitschaft, Installationskennung zuerst. |
| G1c | `ActivityPortsTest` | Sperre überspringt die Warnung, Warnung doppelt, Listen vor der Sperre gelesen, Sperre erst hinter Restore- und Mandantensperre. |
| G1d | `ActivityPortsTest` | Je Operation der Rückführung, an `resume` und `record`: Sperre fehlt. Kopie der Merkmale oder Mandantenprüfung zuerst, Installationskennung an `record` zuerst, Lesungen der Läufe gesperrt. |
| G1c vor der Bereitschaft | `ActivityPortsTest` | Warnung erst nach der Bereitschaft oder erst nach der Sperre, doppelt oder ohne Angabe; Sperre vor der Bereitschaft. |
| A3, G1c, G1d aus der Verifikation | `ActivityAllowlistTest`, `ActivityPortsTest` | M2: Vererbung endet an einem virtuellen Thread, sein Kind ist frei (A3). M8: Betreiberübergabe nennt den Wert von `changedBy` (G1c). M6: `record` prüft erst beim Bilden des Audit-Ereignisses, nach dem Zähler (G1d). |
| G1e | `ActivityPortsTest`, `ActivityObjectPortTest`, `ActivityDoublesTest` | Je Formprüfung zuerst geprüft: 15 Eingaben der Objektbefehle je an Kern und Double, Relationstypen an `create` und `update` vor Bereitschaft und Sperre, ganze Formprüfung zwischen Bereitschaft und Sperre, `correlationId` je Eingang, Modulanlage, Paketangaben, Rückführung, `resume`, entfernte Bindung, Kopffelder. An den übrigen Doubles je Form von Kennung, Liste oder Digest. |
| G3 | `ActivityPortsTest`, `ActivityObjectPortTest`, `ActivityDoublesTest` | Kontext im ganzen Prozess, Lesungen am Objektport und an den Doubles gesperrt. |
| G6 | `DrivingPortInventoryTest` | Operation oder Port ohne Einordnung, neue Operation am Port, neue Umsetzung, Umsetzung ohne Eintrag. |
| Doubles | `ActivityDoublesTest`, `ActivityObjectPortTest` | Je Double und Operation: Sperre fehlt; an zwei Doubles Sperre vor der Bereitschaft. Form entfernter Relationstypen und entfernter Bindungen nicht geprüft; beide prüfen sie jetzt wie der Kern. |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 3 d): jede ändernde Operation jedes Driving Ports | G1, G6; lesende G3 |
| `SPEC-401` Nr. 3 d): Thread der Activity und gestartete | G2 |
| `SPEC-401` Nr. 3 d): Ende mit `execute`, auch nach einer Ausnahme | G4 |
| `SPEC-401` Nr. 3 d): auch nach Ablauf der Frist des Schritts gilt der Kontext bis zum Ende von `execute` | G4: Der Kontext kennt keine Frist; mit laufender Activity Ausnahme, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) |
| `SPEC-401` Nr. 3 d): kein Import, `ARCH-NEG-19` | Ausnahme: [slice-781](../open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md) |
| `SPEC-401` Nr. 3 d): bestehende Thread-Pools, Threads ohne Übernahme des Kontexts, andere Prozesse, REST | Ausnahme: hingenommene Grenze; Anwenderdokumentation |
| `SPEC-401` Nr. 3 d): Coroutine | G2: Sie läuft auf dem Thread der Activity oder einem daraus gestarteten; auf einem bestehenden Pool gilt die Grenze darüber |
| `SPEC-401` Nr. 3 d) Vorrang, kein Audit und Log ohne Inhalt, `SPEC-128` | A1, A2, G1 |
| `SPEC-336` Nr. 1 Übergabe ohne Sicherheitskontext, Geltungsräume und Warnung | A1, A2. Übrige Regeln der Übernahme bleiben beim Bestand. |
| `SPEC-486` Nr. 1 b) und Nr. 3, `SPEC-531` Nr. 3. `ACCESS_DENIED` an `runDue` verlässt den Aufruf unverändert | G1a, G1b |
| `SPEC-357` Nr. 2, Warnung auch bei Abweisung, `SPEC-128` | G1c |
| `SPEC-484` und `SPEC-300` Nr. 2 e), Änderung an Freigabe, Lauf und Ausstellerzähler | G1d |
| `SEC-57` | G1, G2 am Port; Import: Ausnahme, [slice-781](../open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md); mit laufender Activity: Ausnahme, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) S1; Outbox-Eintrag ohne `CauseSet`: Bestand |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Kontext endet nicht mit der Activity, oder er gilt nicht für gestartete Threads“ (`make test`) | G4, G2; `make e2e-embedded`: [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) S1 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), übrige Fitness Function | Ausführung und Worker bei [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) §3. Transaktion A3, Konflikt R5, gemeinsame Befehle B1/B2, Abbruch A1, Urheber U1, Fäden und Plätze W4, Warten D5, Sperre A4 und Gruppe W2 mit den dortigen Unit- und E2E-Fällen. |
| [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md), Fitness Function | `SEC-57` wie oben. Architekturprüfung und Beispiel zu `ARCH-NEG-19` bei 781. Ausgenommen bleiben Autorisierungs-E2E, Typ und Adapterverträge zu `CauseSet`, `REG-E2E-015`, `E2E-027` und weitere Security-Fälle. Der Slice ändert weder Urheber, Ereignisse und Aufbewahrung noch die Ausführung der Prozessbefehle. |
| DoD Kontext / Sperre | G2 bis G4 / G1, G6. A1 bis A4 am Katalog, G3 lesend und vollständiger Portabgleich in B. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `SPEC-486` Nr. 1 b) und Nr. 3 nennen auf `main` `ACCESS_DENIED` aus dem
Ausführungskontext einer Activity. Erfüllt am 2026-12-25.

**Start** (`next` → `in-progress`):
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) und
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegen in
`done/`. Auch
[slice-777](../done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
und [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegen dort. Das
[Planreview](../../../reviews/2026-12-25-slice-776-plan-review.md) ist eingearbeitet. Der Nutzer hat den Bau nach Angabe
des Koordinators am 2026-12-25 freigegeben, nach slice-775 und slice-434.

**Reihenfolge:**
[slice-804](../done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md)
geht voraus: Baut dieser Slice einen gehaltenen Körper unter neuem Namen, meldet `make process-proof-check` den alten
Eintrag.

**Start von A.** Vor dem Anspruch liegen das unabhängige Planreview zum Parallelstart ohne offenen
blockierenden Befund und ein erneuter Abgleich vor. Der Planner prüft §3 und §4 aller laufenden Pläne
auf `main` und den Zweigen, `git diff --name-only main...<zweig>` und
`git status --short --untracked-files=all` in den Arbeitsbäumen einschließlich der Prüfbäume.
Er hält hier den Stand, die Pfade und das Ergebnis fest. Die drei Kotlin-Pfade in A sind frei,
die benutzten Verträge von `AllowlistPort`, `FrameworkLog` und `CatalogFixture` unverändert.
Die Klarstellungen in §4 von 699 und 799 gelten beim erneuten Abgleich auf dem gemeinsamen Stand.
Nach dem Anspruch auf `main` übernimmt ein eigener Implementer den Slice im eigenen Zweig und
Arbeitsbaum und wiederholt den Abgleich vor dem ersten Code.

**Vorprüfung am 2026-12-30.** Bei `631cce261` sind die drei Pfade aus A in den Plänen,
Zweigdiffs und Arbeitsbäumen von 562, 567, 572, 699, 791, 799 und 816 frei. 567 A ändert
`TenantRun` und dessen Fälle. Die Änderungen an `FrameworkLog.kt` in 567 B bleiben bei 567.
791 A betrifft die Kommando-Aufzeichnung und den Schlüsselnachweis. 816 ändert den Embedded-Lauf.
Die Allowlist, der Logger und der Testaufbau für A sind auf den geprüften Ständen unverändert.

**Anspruch für A.** Nach dem [Planreview](../../../reviews/2026-12-30-slice-776-plan-review-parallel.md)
und der [Nachschau](../../../reviews/2026-12-30-slice-776-plan-review-parallel-r2.md) ohne offenen Befund
hat der Planner bei `f6f72f147` die Abschnitte 3 und 4 auf `main` und in den Arbeitsbäumen von
562, 567, 572, 699, 791, 799 und 816, ihre Zweigdiffs und Arbeitsstände einschließlich neuer Dateien,
die Prüfkopien und den Prüfbaum von 816 erneut abgeglichen. Die Erweiterung der Schlüsselsuche in
791 und die Embedded-Prüfungen von 816 lassen alle drei Kotlin-Pfade aus A frei. `Allowlist.kt`,
`FrameworkLog.kt` und `CatalogFixture.kt` sind unverändert. Die Sensoren teilen sich die Läufe
allein für ihre eigenen Angaben. Für die spätere Arbeit an Prozesskern und Objektkomponente
gelten die Nennungssperren mit den Klarstellungen auf `main` in §4 von 699 und 799.

**Abgleich des Implementers vor A.** Auf `dd7a404b7` sind die drei Kotlin-Pfade aus §3 A frei.
Geprüft sind §§3 und 4 auf `main` und den Zweigen, die Diffs zu `main` und der Arbeitsstand
einschließlich neuer Dateien für 562, 567, 572, 699, 791, 799 und 816 samt Prüfbäumen.
`Allowlist.kt`, `FrameworkLog.kt` und `CatalogFixture.kt` stimmen mit dem Ausgangsstand überein.
567 B behält die Änderung am Logger. Der Abgleich für B steht aus.

**Sperre bis B.** Neben dem eigenen Plan darf A nur die Dateien aus §3 A ändern, in den beiden
Sensoren allein die eigenen Angaben im Fall-Commit. Die übrigen Ports, Worker, Kompositionen, die
Referenzanwendung, gemeinsame Tests und Fixtures, Signaturen, Deskriptoren, Sensorzusammenführung,
Matrix und Stempel bleiben gesperrt. Kein Teil geht vorab auf `main`.

**Übergabe für B.** 562, 699, 572, 799, 567 und 791 liegen auf `main` in `done/`, ebenso
[slice-820](../done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md).
Aus ihm übernimmt B den Stand von `ObjectComponent.kt`: Die Leserechte stehen dort vor jeder anderen Aussage, und die
Principals der Fälle über den Objektport brauchen sie. Kein anderer
Slice in `in-progress/` nennt in §3 `ProcessKernel.kt` oder ändert Hauptquelltext von `blf-engine`.
Für [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) gelten zwei
Ausnahmen. In §3 A ist im Hauptquelltext allein die neue Datei `ActiveCalculationInputs.kt`
zulässig. §3 B benennt `ProcessKernel.kt` für die spätere Standwahl. Der Prozesskern und
die übrigen Kotlin-Pfade außerhalb von 642 A bleiben bis zur Übergabe nach 568 in `done/` für 642 gesperrt.
Kein anderer Lauf beansprucht oder ändert die übrigen betroffenen Pfade. Die Koordination übergibt
den integrierten Stand ausdrücklich. Dazu gehören die Bindungen und Prozesslesung aus 562 und 572,
die Prozessfortsetzung aus 699, die Objektkomponente aus 799 mit den Importen aus 791,
`ProcessKernel.kt`, `OrderProcessor.kt`, `PseudonymKeyWork.kt` und der Logger aus 567 sowie
`RecalculationRunner.kt` nach beiden Übergaben zwischen 567 und 791. Die übrigen Worker, Tests,
Signaturen, Deskriptoren und gemeinsamen Nachweise gehören zur Übergabe. Die Ausführung der
Referenztests bleibt bei 816. Vor den Läufen gleicht B die Testauswahl und Nachweise mit dem
übernommenen Stand ab.

Der Implementer hält hier Hauptzweig-Commit und übergebene Pfade fest, übernimmt den Stand
in den eigenen Zweig und wiederholt den Abgleich für alle betroffenen Pfade. Er prüft die Liste
der Portumsetzungen gegen G6, die Fälle und Mutationen aus A erneut am gemeinsamen Stand und
führt Sensorangaben, Matrix und Stempel aus den Läufen zusammen. Bei einer fehlenden Übergabe,
geändertem Vertrag oder weiteren Überschneidung meldet er dies vor einer Änderung. Die betroffene
Arbeit ruht bis zur Klärung und zum erneuten Abgleich.

**Übergabe für B am 2027-01-01.** Die Koordination übergibt den integrierten Stand `ec2af1723`. Er enthält den
Hauptzweig `aaadba6f9` mit 562, 567, 572, 699, 791 und 799 sowie den abgeschlossenen
[slice-820](../done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md).
Übergeben sind alle in §3 B genannten Pfade, dazu Tests, Fixtures, Signaturen, Deskriptoren, Sensorangaben, Matrix und
Stempel. Nach Angabe der Koordination ändert kein anderer Lauf Hauptquelltext. Der Stand ist mit `2141906e1` in den
Zweig übernommen. Gegenüber `ec2af1723` weichen allein die Dateien aus A und dieser Plan ab.

**Berührung:** `ProcessKernel` steht knapp unter der Grenze der Klassengröße (`SPEC-180`;
[Review zu slice-784](../../../reviews/2026-12-25-slice-784-review.md), F-5). Der erste Slice, der die Klasse erweitert,
zieht einen Teil mit eigener Aufgabe heraus, etwa das Ende einer abgelaufenen Übernahme.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Umsetzungen von `IamBackgroundWorkPort` und die Provisionierung gehen als
  eigener Slice; [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) wartet dann auf beide.
- `in-progress` → `open` (blockiert): Eine ändernde Operation lässt sich ohne Änderung ihres Vertrags nicht prüfen; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein später gebauter Driving Port lässt die Prüfung aus; G6 findet Ports, Operationen und Umsetzungen über den
  Klassenpfad. Grenze: Eine Umsetzung als Lambda findet G6 nicht. Möglich ist sie an `BackgroundWorkPort`,
  `IamBackgroundWorkPort`, `MessageIntakePort` und `ProcessStepPort`; die heutigen Lambdas der Hauptquellen reichen an
  gesperrte Klassen weiter, eine neue hält das Review. — **Ausgang:** weiter offen, allein für Lambdas. Eine neue
  Klasse, ein neuer Port und eine neue Operation ohne Eintrag machen `DrivingPortInventoryTest` rot. Ein Lambda ohne
  Sperre bleibt grün (Verifikation V-3, M18); es steht als Beleg in `BEO-ALL/pruefumfang-kleiner-als-die-zusage`.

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

### Geliefert

Jede ändernde Operation eines Driving Ports weist einen Aufruf aus einer laufenden Activity mit `ACCESS_DENIED` ab,
unmittelbar nach der Bereitschaft und vor jeder anderen Prüfung oder Wirkung. Das gilt auch für Threads, die die
Activity startet, und endet mit ihrem `execute`. Die Abweisung steht mit Operation und Geltungsraum im Log, ohne
Inhalt und ohne Audit-Ereignis. Die Doubles des Testkits verhalten sich ebenso. Die Betreiberübergabe warnt wegen
`changedBy` ohne Principal jetzt auch, wenn sie vor der Bereitschaft abgewiesen wird.
Den Aufruf einer Activity baut slice-297.

### Abschlussläufe am 2027-01-01

Beide Targets liefen nacheinander auf `24a8f809b59e3e5ec5e2469bdc3b17c9101d1ad0`. Alle drei Laufnachweise nennen ihn mit
sauberem Baum und `artifactDigest` `sha256:e9b7cf6e8c95c237f8e4f1d20bf4f127ecb392faf9fc694ca44c966b6001325d`. Rechner
`legion7i16` mit 20 logischen CPUs und 32.580.616 KiB RAM. Zeiten in MEZ.

| Target | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---:|---:|---:|
| `make e2e-embedded` | 04:53:48 bis 05:14:15 | 0 | 516 | 0,163 s | 1.226,93 s |
| `make keycloak-e2e-embedded` | 05:14:15 bis 05:17:11 | 0 | 14 und 1 | 0 s | 176 s |

- **Betriebsart:** Embedded startete über den Runner mit `auto --closure` und lief mit zwei Gruppen. Die Zeile `Profil`
  nennt als Grund `Freigabe`. Verfügbar waren 16.853.590.016 Bytes RAM, kein Platz war belegt.
- **`runId`:** `openiam-durchstich-989518-428`, `openiam-keycloak-1656272-31679`, `openiam-keycloak-1697741-8647`.
- **Limits Embedded:** Gradle samt Testprozessen 3 GiB und 600 % CPU, je Gruppe PostgreSQL mit 1 GiB und 200 % und bis
  zu vier Archive mit je 256 MiB und 100 %, je Schemagenerator 384 MiB und 100 %, Steuerung 256 MiB und 100 %.
- **Limits Keycloak:** Scope 6 GiB und 300 %, PostgreSQL 1 GiB und 200 %, Keycloak 1,5 GiB und 200 %. Das Target
  startete direkt nach Embedded, ohne Runner und ohne Warten.
- **Verbrauch:** Der Gradle-Scope von Embedded brauchte 885 s CPU-Zeit bei 1,7 s Drosselung und höchstens 1.553 MiB.
- **Zeitgleich:** Kein anderes E2E-Target; der Runner fand beim Start keinen Lauf im gemeinsamen Budget. Zeitweise
  liefen daneben Gradle-Läufe der Verifikation und der Nachschau.
- **Keine Anrechnung** nach [ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md): Einen
  Vorabtest gab es nicht. Der Slice ändert weder den Start noch die Verdrahtung der Komposition; die Läufe löst der
  Testquellsatz unter `referenzanwendung/` aus.

`24a8f809b` enthält `main` bis `ec2af1723`. Danach kamen die Berichte, Nachträge in diesem Plan und in der
Anwenderdokumentation und mit `d4004d679` der Stand `aa4592151` von `main` hinzu. Zwischen `24a8f809b` und `d4004d679`
ändern sich allein Markdown-Dateien unter `docs/` und `spec/`, mit der Closure allein solche unter `docs/`. Sie fallen
unter die Ausnahme nach `SPEC-542` Anm. 10 Nr. 6; die Läufe gelten weiter.

### Weitere Belege

- **Gates und Integration am 2027-01-01**, je Exit 0: `make gates` auf `6d1fa9993` und `24a8f809b`,
  `make integration-test` auf `caf8ec420` mit fünf Einheiten, danach `make spec-abdeckung`, und `make stempel-check` auf
  `24a8f809b`. Keine Integrations- oder Generator-Einheit hat einen ungültigen Stempel.
- **Mutationen:** 119 vor und 63 nach dem Review, alle rot, jede mit genau einem Treffer je Datei. Die Verifikation fuhr
  18 eigene: 17 rot, M18 grün (Lambda, §6).
- **Prüfung:** [Planreview](../../../reviews/2026-12-25-slice-776-plan-review.md),
  [Planreview zum Parallelstart](../../../reviews/2026-12-30-slice-776-plan-review-parallel.md) mit
  [Nachschau](../../../reviews/2026-12-30-slice-776-plan-review-parallel-r2.md),
  [Review](../../../reviews/2027-01-01-slice-776-review.md) mit
  [Nachschau](../../../reviews/2027-01-01-slice-776-review-r2.md) und
  [Verifikation](../../../reviews/2027-01-01-slice-776-verifikation.md), ohne HIGH und MEDIUM. F-1 bis F-3 und V-1 bis
  V-3 sind behoben oder nachgetragen, F-4 verlangt nichts.
- **Offen aus der Nachschau:** F-5, eine KDoc-Zeile mit 128 Zeichen in `AdoptOperatorBindings.kt`. Der Umbruch hätte
  Gates und E2E-Läufe erneut verlangt.
  [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) ändert die Datei und nimmt ihn
  mit.
- **Plan gegen Diff:** Jede Datei aus `ec2af1723..24a8f809b` steht in §3. `harness/sensors/process-proof-check.md` kam
  nach der Verifikation in die Tabelle, `ActivityRefusal.kt` gehört zur Zeile der Doubles. `Abschalten.kt` und die
  Signaturen der Ports sind unverändert, wie geplant. Aus dem Ausschluss in §1 ist nichts gebaut.
- **Grenze:** Mit laufender Activity ist `SEC-57` nicht belegt, das bringt slice-297; den Import von Driving Ports in
  Activity-Modulen weist erst slice-781 ab.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Der Kontext und die Sperre am Katalog entstanden vorab in Teil A. Teil B übernahm danach
  einen festen Stand und musste am Kontext nichts ändern.
- **Was ging anders als geplant:**
  - `ReidentificationPort.read` galt im Plan als lesend. Die Operation schreibt den Ablauf einer Freigabe fest und ist
    deshalb gesperrt.
  - Die ersten 119 Mutationen prüften die Formprüfungen nicht einzeln. Das Review fand eine, die vor Bereitschaft und
    Sperre stehen konnte, ohne dass ein Fall rot wurde; G1e kam hinzu.
  - Zwei Doubles prüften entfernte Relationstypen und entfernte Bindungen nicht auf ihre Form. Sie tun es jetzt wie der
    Kern.
- **Neuer Sensor:** `DrivingPortInventoryTest` hält jede Operation und jede als Klasse gebaute Umsetzung der Driving
  Ports gegen ihre Einordnung, `ActivityPortsTest` die Sperre an jeder davon;
  liegt in `harness/sensors/test.md §Driving Ports aus einer Activity`.
- **Gelernt:**
  - Ob eine Operation liest oder ändert, sagt ihre Wirkung, nicht ihr Name. Vor einer Sperre über alle Ports steht
    deshalb eine Einordnung je Operation, die ein Fall gegen den Code hält.
  - Eine Zusage zur Reihenfolge („vor jeder anderen Prüfung“) braucht je Prüfung eine Eingabe, die genau dort scheitert,
    und eine Mutation, die genau diese Prüfung vorzieht.
  - Eine Suche über den Klassenpfad findet kein Lambda. Hat ein Port nur eine Methode, gehört diese Grenze in die
    Beschreibung des Falls und in den Blick des Reviews.

### Register und Folgen

- **Wieder aufgetreten:** `BEO-ALL/tragende-stelle-ohne-fall` (F-1),
  `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (F-2, V-1), `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (F-5),
  `BEO-ALL/pruefumfang-kleiner-als-die-zusage` (V-3) und `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.
- **Ohne neuen Beleg:** F-3 bestand vor dem Slice und ist behoben. V-2 waren drei Mutationen, die in der Tabelle
  fehlten.
- **Folge-Slices:** keine neuen.
- **Nachfolger:** [slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)
  hat mit der Übernahme dieses Slice auf `main` alle Vorgänger seines Teils B.
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) wartet noch auf
  [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md) und darauf, dass slice-568 und
  [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) den Prozesskern und die Engine
  freigeben. [slice-781](../open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md) wartet noch auf
  slice-297. Die Pläne zu 568, 297 und 781 nennen, was sie von hier übernehmen.
- **Risiko aus §6:** weiter offen für Lambdas, im Register.
- **Paarungen:** Die Zielorte tragen `seit slice-776`, die Kennungen haben ihren Beleg im Register, die genannten Slices
  liegen in `open/` und `in-progress/`. Das Kästchen in §2 setzt die Closure der Welle.
- **Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-model`, die
Umsetzungen der Driving Ports, `open-iam-provisioning` und die Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Im [Register](../observations/README.md) sind
`BEO-ALL/uebergebener-befund-ohne-traeger` und `BEO-ALL/tragende-stelle-ohne-fall` beim Start
am 2026-12-30 verkörpert. Die [Nachschau](../../../reviews/2026-12-30-slice-776-plan-review-parallel-r2.md)
ordnet die Befunde den Fällen in §3 zu.

Alle berührten Sub-Areas GF.
