# Slice slice-403: Übrige Engine- und Prozessfälle aus dem Durchstich ziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang Schritt 4) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-403`).

**Autor:** Claude (Implementer von `slice-392`, Rückführung „zu groß“). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die 13 Unit-Fälle von `blf-engine` und die 4 von `blf-process`, die `slice-392` nicht umgezogen hat (§3),
laufen in `make test` gegen die vertragsgebundenen Doubles im Test-Task von `blf-testing` und nicht mehr im Quellsatz
`durchstich`. Der Slice ist ein Folge-Slice von
`slice-392` (Rückführung „zu groß“ nach dessen §4); seine Zuordnung Fall → Ziel übernimmt er von dort. Zwei der 13
Engine-Fälle binden den Modellkatalog und `blf-policy` und gehen an `slice-395` (§3, Umgestuft); die übrigen 15 laufen
als Unit-Fälle. Drei davon prüfen zusätzlich die Verdrahtung in `Basiskomposition`, die kein anderer Fall hält; sie
bleiben mit voller Prüfung auch im Durchstich, Träger `slice-389` (§3, Durchsicht der Verdrahtung).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (`slice-384`, `slice-387`, `slice-388` und die
  Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul mit WIP-Limit eins
  (`tools/repo/coverage/untergrenzen.txt`, `SPEC-539`); ein Hinweis von `make coverage-check` auf eine höhere
  Untergrenze bleibt stehen.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice; ein
  Fall, der ihn bräuchte, bleibt bis dahin im Durchstich und steht in §6.
- Keine E2E-Fälle — `slice-389`.
- Keine Unit-Fälle anderer Module und keine Engine-Fälle, die `slice-392` umgezogen hat — `slice-385`, `slice-392` und
  die übrigen Folge-Slices nach dem Schnitt von `slice-383`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `blf-engine`, `blf-process`: Jeder der 15 Fälle läuft im Test-Task von `blf-testing` gegen Doubles, die die
      Vertragsfälle des Testkits bestehen (Nr. 1 a)). Die Fälle der Tabelle `### Fall → Ziel` in §3 sind aus dem
      Quellsatz `durchstich` entfernt; die drei Fälle der Tabelle `### Im Durchstich verblieben` und die zwei
      umgestuften Fälle stehen dort mit voller Prüfung, und `slice-395` nennt sie in seinem §3. Beleg: Verifikation
      DoD Nr. 1, Umzugsbilanz bilanzpflichtig 12, Befunde 0; slice-395 §3 nennt die zwei umgestuften und verweist für
      die drei verbliebenen auf §3 von slice-389, ihren Träger nach dem Ergebnis zu R-6 a) (§7).
- [x] Kein Verlust beim Umzug: §3 nennt je Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit ihrer
      Entsprechung, dazu je Fall die Zusicherungen über die Verdrahtung in `Basiskomposition` und
      `BlfModelComposition` mit einem Halter, der sie prüft; je Unit-Fall wird eine Mutation rot beobachtet, je
      verbliebener Verdrahtung eine Mutation der Komposition im Durchstich-Fall, in einem eigenen Arbeitsbaum des
      committeten Stands (`AGENTS.md` §6). Beleg: Mutationen in §7; die Halter-Zelle zum Replay korrigiert (V-3).
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/` | neu | verlagerte Unit-Fälle gegen die Doubles unter `memory/` (Test-Fixtures) wie `EngineWorld` und `ObjectPortKernelFixture` |
| `blf/testing/blf-testing/build.gradle.kts` | update | `testImplementation(project(":blf-process"))`, nach der Allowlist von `blf-testing` zulässig; die Schemaressource `blf-process.yaml` liegt damit im Klassenpfad, und `MemoryRecordStore` bedient `blf_process_instance` und `blf_expected_event` |
| `referenzanwendung/src/durchstich/` | update, entfernt | verlagerte Fälle verlassen den Quellsatz; Helfer ohne Aufrufer entfallen |
| `docs/plan/planning/open/slice-395-…` | update | Träger der zwei umgestuften Modellfälle nennt sie in §3 |
| `docs/plan/planning/open/slice-389-…` | update | Träger der drei Fälle über die Verdrahtung nennt sie in §3 |
| `harness/sensors/durchstich.md` | update | Sätze zu den umgezogenen Fällen |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile `make test` und Absatz zu den umgezogenen Klassen |
| `docs/reviews/` | neu | Review und Verifikation |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- Startstand der Quelle ist `main` `3380d28c3`; jede Zusicherung wird gegen `git show` dieses Stands gelesen.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.
- **Stufe:** Unit ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a)) für jeden Fall der Tabelle
  `### Fall → Ziel`; Modul `blf-engine` für `RecalculationCatchupTest`, `BrokerMessageIntakeTest`,
  `ModelRecalculationTest`, `EmbeddedRelationCommandTest` und `RecalculationAuthorsTest`, Modul `blf-process` für
  `ProcessWorkTest` und `ProcessInstanceQueriesTest`. Ort ist der Test-Task von `blf-testing`
  ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b)).
- **Doubles:** Ports mit Vertragsfällen (`MemoryContracts.portEntries`, `ObservabilityContract`, `MessagingContract`,
  `RightsChangeGuardContract`) kommen aus den Test-Fixtures: `MemoryUnitOfWork`, `MemoryObjectStore`,
  `MemoryRelationStore`, `MemoryOutboxStore`, `MemoryRecalculationStore`, `MemoryCounterStore`, `MemoryCommandStore` mit
  `DefaultCommandLedger`, `MemoryTenantRegistry`, `MemoryRecordStore` über den Schemaressourcen des Klassenpfads,
  `MemoryObservability`, `MemoryBroker` als `MessagePublisher` und der Guard der Rechteprüfung aus den Test-Fixtures.
  Haken (Zählen, Anhalten, Ausfall, eine abweichende Spur) setzt eine Delegation `object : X by memory`. Lokal sind
  allein Ports ohne Vertragsfälle: `AuthorizationStep`, `CatalogView`, `AuditWriter`, `StepEvaluation` und die
  Rechtequellen der Engine (`RecalculationRightsSource`, `ObjectMutationModelSource`). Die Uhr der Fälle ist ein festes
  oder vom Fall verstelltes Lambda wie in `ObjectPortKernelFixture`.
- **Nebenläufigkeit ohne Wartefrist** ([ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md)): Der zweite Aufruf von
  `verifyBroker` wartet am Monitor; der Fall wartet über `ContractClock.wall().awaitUntil`, bis der Faden `BLOCKED`
  ist, statt einer festen Frist mit `TimeoutException`.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `BrokerIntakePostgresTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ | `BrokerMessageIntakeTest` „Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung“ | `PostgresOutboxStoreIntegrationTest` „Keyset ordnet in einer Mikrosekunde nach Nanosekunden und UUID-Bytes“ · `BrokerIntakePostgresTest` „vor Versand und nach Nutzinhaltentfall bis zur exakten Frist rollenbezogen zustellen“ |
| `BrokerIntakePostgresTest` „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ | `BrokerMessageIntakeTest` „historischer Body Digest bleibt erhalten und wird im Intake abgewiesen“ | `PersistenzVertragsfaelleTest` „OutboxStore erfüllt den Persistenzvertrag“ |
| `BrokerIntakePostgresTest` „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ | `BrokerMessageIntakeTest` „Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe“ | Ziel hält alles |
| `BrokerIntakePostgresTest` „gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg“ | `BrokerMessageIntakeTest` „gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg“ | Ziel hält alles |
| `ModelRecalculationPostgresTest` „identisch gebundener Principal mit Identitaet oder Person erfuellt den neutralen Anlagenachweis nicht“ | `ModelRecalculationTest` „identisch gebundener Principal mit Identitaet oder Person erfuellt den neutralen Anlagenachweis nicht“ | `ModelRecalculationPostgresTest` „fehlende Anlage und unabgearbeiteter Urheber einer gelesenen Eingabe sperren Erstbestimmung“ |
| `MutationRightsPostgresTest` „gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch“ | `EmbeddedRelationCommandTest` „gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch“ | `MutationRightsPostgresTest` „Aktivierung eines Regelpakets zwischen Vorbereitung und Sperre wiederholt den Befehl“ · `DurchstichTest` „Principal wiederholt Anlage und Änderung nach Inhaltsvergleich und erneuter Erlaubnis“ · `OwnAdvantageCommandTest` „Anlegen mit eingebetteter Relation, das allein am neuen Objekt ein Recht gibt, gelingt“ |
| `MutationRightsPostgresTest` „Rückschreiben führt den offenen Urheber allein der gelesenen Kante“ | `RecalculationAuthorsTest` „Rückschreiben führt den offenen Urheber allein der gelesenen Kante“ | `MutationRightsBackgroundPostgresTest` „Neuberechnung und Prozess wirken nach zwei Schritten zugunsten einer anderen Person“ |
| `MutationRightsPostgresTest` „Rückschreiben der Erstbestimmung aus der Anlage gibt das Recht am neuen Objekt“ | `RecalculationAuthorsTest` „Rückschreiben der Erstbestimmung aus der Anlage prüft das Objekt als neu angelegt“ | `ChangeKindGuardTest` „ein angelegtes Objekt zaehlt nicht als x“ |
| `MutationRightsPostgresTest` „Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts“ | `RecalculationAuthorsTest` „Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts“ | `MutationRightsBackgroundPostgresTest` „Neuberechnung und Prozess wirken nach zwei Schritten zugunsten einer anderen Person“ |
| `ProzessArbeitsTest` „Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler“ | `ProcessWorkTest` „Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler“ | `PersistenzVertragsfaelleTest` „RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource“ |
| `ProzessArbeitsTest` „alte Auswahl ueberspringt eine neue Dispatch-Wartezeit nicht“ | `ProcessWorkTest` „alte Auswahl ueberspringt eine neue Dispatch-Wartezeit nicht“ | `PersistenzVertragsfaelleTest` „RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource“ |
| `ProzessTest` „der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus“ | `ProcessWorkTest` „der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus“ | `ProzessTest` „Anlage einer zutreffenden Identitaet - der Worker weist die Rolle mit Herkunft RULE zu“ |

### Im Durchstich verblieben

Drei Fälle laufen als Unit-Fall in `blf-testing` (Ziel wie genannt) und bleiben zugleich mit voller Prüfung im
Durchstich, weil sie die Verdrahtung in `Basiskomposition` prüfen und kein anderer Fall sie hält (Durchsicht unten).
Träger ist [slice-389](../open/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md), mit wortgleichen Fallnamen
in §3 dort: Nach dem Ergebnis zu R-6 a) in §4 von
[slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) ist ein Fall über die
Verdrahtung in `Basiskomposition` E2E; §3 von slice-395 verweist auf slice-389.

| Fall im Durchstich | Unit-Fall | Verdrahtung, die allein dieser Fall prüft |
|---|---|---|
| `RecalculationCatchupDurchstichTest` „Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen“ | `RecalculationCatchupTest` „Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen“ | Frist aus `eventRetentionDays` an `RecalculationCatchup` (`recalculationCatchup` der Komposition) |
| `RecalculationCatchupDurchstichTest` „gesperrter Mandant ruht und ein fälliger Rest wird angezeigt“ | `RecalculationCatchupTest` „gesperrter Mandant ruht und ein fälliger Rest wird angezeigt“ | Gruppengröße aus `eventCausesCleanupBatchSize` an `RecalculationCatchup` |
| `ProzessTest` „der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter“ | `ProcessInstanceQueriesTest` „der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter“ | `processQueries` mit dem Autorisierungsschritt der Komposition schreibt beim Lesen und bei Abweisungen kein Audit (`SPEC-491` Nr. 3); Rechte aus den Grants der Komposition |

### Durchsicht der Verdrahtung

Je Quellfall: über welchen Weg er die Logik erreichte und welche Zusicherung über `Basiskomposition` oder
`BlfModelComposition` er hielt (Parameter, Fristen, Gruppengrößen, geteilte Schritte, Audit). Eine Zusicherung über die
Komposition hält ein verbliebener Fall, der sie prüft, oder der Quellfall bleibt im Durchstich.

| Quellfall | Weg im Durchstich | Zusicherung über die Komposition | gehalten von |
|---|---|---|---|
| Nachholen in Gruppen | `app.recalculationCatchup`, Calculation-Eingang und Runner der Komposition | Frist aus `eventRetentionDays`; Gruppengröße `eventCausesCleanupBatchSize = 1`; Brokerrolle und Runner | Fall bleibt im Durchstich; Brokerrolle und Runner auch `CalculationMessagingDurchstichTest` „lokaler Commit und Calculation-Eingang ergeben dieselben Aufträge und Werte“ |
| Gesperrter Mandant | `app.recalculationCatchup` | Gruppengröße eins ergibt `WorkResult(1, true)`; Mandantenregister der Komposition | Fall bleibt im Durchstich |
| Transportfelder, Historischer Digest, Typmenge, Gleichzeitige Prüfungen | `BrokerIntakePostgresFixture` baut `BrokerMessageIntake` und `BrokerIntakeBinding` direkt, mit PostgreSQL-Outbox | keine | — |
| Anlagenachweis | `app.recalculation` aus `BlfModelComposition` | `InitialCalculationProof` liest die Outbox der Komposition (`provenanceOutbox`) | `ModelRecalculationPostgresTest` „fehlende Anlage und unabgearbeiteter Urheber einer gelesenen Eingabe sperren Erstbestimmung“ |
| Eingebettete Relation | `app.commands` der Komposition | Modellquelle der Rechteprüfung (Zählermodus `ADVANCE`), Befehlsledger, Audit `EXECUTED` | `MutationRightsPostgresTest` „Aktivierung eines Regelpakets zwischen Vorbereitung und Sperre wiederholt den Befehl“ (`ADVANCE`, Relation, Aufträge, Outbox, Audit); `DurchstichTest` „Principal wiederholt Anlage und Änderung nach Inhaltsvergleich und erneuter Erlaubnis“ (Replay über das Ledger der Komposition) |
| Urheber der Kante, Urheber des Endobjekts, Erstbestimmung | Runner der Komposition mit dem Wächter aus `blf-policy` | Rechteprüfung beim Rückschreiben mit dem Wächter der Komposition; Urheber der Ereignisse | `MutationRightsBackgroundPostgresTest` „Neuberechnung und Prozess wirken nach zwei Schritten zugunsten einer anderen Person“ |
| Cleanup | `ProcessKernel` im Fall gebaut, PostgreSQL-Satzspeicher und Mandantenregister | keine | — |
| Dispatch-Wartezeit | Instanz über eine Komposition mit Adapter gestartet, Worker im Fall gebaut | keine; die Komposition legt nur die Instanz an | — |
| Mandant des Aufrufs | `app.processes` | Zuweisung durch den Handler der Komposition | `ProzessTest` „Anlage einer zutreffenden Identitaet - der Worker weist die Rolle mit Herkunft RULE zu“ |
| Prozessport | `app.processQueries` mit Grants der Komposition | kein Audit beim Lesen (`SPEC-491` Nr. 3), Autorisierungsschritt und Grants der Komposition | Fall bleibt im Durchstich |

### Umgestuft

Zwei Fälle bleiben mit voller Prüfung im Durchstich;
[slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md)
nennt sie in seinem §3. Sie binden neben der Engine den Modellkatalog und `blf-policy`, nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 c)
keine Unit der Engine, und prüfen dazu die Verdrahtung in `BlfModelComposition`:

| Fall | gebunden |
|---|---|
| `ModelRecalculationPostgresTest` „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ | Modellkatalog, Schreibrecht des Modells aus `blf-policy`, Sperrfolge der SQL-Anweisungen der Abweisung (Rechtezähler `SHARED` vor dem Kettenkopf) |
| `ModelRecalculationPostgresTest` „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ | Integritätsprüfung der Quittung im Modellkatalog, Rechtequelle der Komposition (`POLICY_UNAVAILABLE` ohne Modell), Audit der Komposition |

### Zusicherungen und Entsprechung

| Fall | Zusicherung des Durchstich-Falls | Entsprechung |
|---|---|---|
| Nachholen in Gruppen | Aufbewahrung löscht genau die vor der Frist versandte Zeile; Gruppe eins übernimmt allein die entfernte Kante, die zweite nach der Frist die abgelaufene Änderung; Urheber je Auftrag; offene Ursachen beider tragen den Auftrag, die unversandte nicht; dritter Lauf leer; späte Zustellung beider quittiert mit `CAUSES_MISSING` ohne neuen Auftrag; nach der Abarbeitung `summary` neu, `alternate` entfällt, fremder Mandant ohne Auftrag | Ziel, gleiche Folge über `RecalculationCatchup`, `CalculationBrokerRole` hinter `BrokerMessageIntake` und `RecalculationRunner`; Signale aus `MemoryObservability`; Frist und Gruppengröße der Komposition hält der Fall im Durchstich |
| Gesperrter Mandant | fremder Mandant leer; Gruppengröße eins meldet `more`; gesperrter Mandant ruht im eigenen und im Lauf über alle; ein Auftrag bleibt | Ziel; die Gruppengröße der Komposition hält der Fall im Durchstich |
| Transportfelder | Reihenfolge der Abweisungen: Nutzinhalt, Typ, Schreibweise der Kennung, fremder Mandant ohne Spur, fremde Spur mit gleicher Kennung, fehlender Mandant, unlesbare Kennung, unregistrierter Typ, gespeicherter falscher Digest, Spur ohne Digest, unlesbare Urheber; je Abweisung Zähler und Log `WARN` mit Code und Typ; kein Rollenhandler hat festgeschrieben; fremder Typ der Rolle quittiert ohne Signal, fremdes Abonnement `RETRY` | Ziel; den falschen Digest legt eine eigene Zeile über `append` an, die unlesbaren Urheber und die fehlende Spur liefert eine Delegation von `trace`; dass PostgreSQL eine unlesbare Urheberspalte als `null` liefert, hält der Rest |
| Historischer Digest | Spur mit dem Digest des Nutzinhalts bleibt unverändert, versandt oder nicht, und wird abgewiesen; die aktuelle Nachricht wird angenommen | Ziel; Zeilen mit dem alten Digest über `append` |
| Typmenge vor Freigabe | `UNREACHABLE` hält die Annahme ohne Datenbankzugriff an; nach `VERIFIED` keine zweite Prüfung über den Adapter; Anfrage mit `REQUIRED` und den Typmengen je Abonnement; Annahme danach je Rolle; nach `stopWorkers` `RETRY` | Ziel; Zugriffe zählt eine Delegation der `UnitOfWork`, die Anfragen eine Delegation von `MemoryBroker` |
| Gleichzeitige Prüfungen | der zweite Aufruf wartet, solange der erste im Adapter steht, ruft den Adapter nicht und teilt danach dessen Erfolg | Ziel, ohne Wartefrist (oben) |
| Anlagenachweis | ein Auftrag aus der Anlage, dessen einziger Urheber eine Identität oder Person bindet, endet `RETRY`; Version eins, offene Ursachen unverändert, Rechtezähler unverändert | Ziel über `RecalculationRunner` mit `InitialCalculationProof`; Rechtequelle als Lambda; Bindung des Modells in der Komposition im Rest |
| Eingebettete Relation | ein Versuch: Version zwei, Rechtezähler + 1, Relation in Version eins, Befehl aufgezeichnet, neue Aufträge und Ereignisse, `summary` noch leer; Wiederholung liefert dasselbe Ergebnis ohne Änderung; Audit `EXECUTED` | Ziel über `ObjectComponent` mit `ObjectMutationRights`; Urteil des Wächters und Komposition im Rest |
| Urheber der Kante | Rückschreiben `COMPLETED`, Wert `nachher`; das Ereignis trägt den Urheber der gelesenen Kante, nicht den der zweiten Kante | Ziel über `RecalculationRunner` mit Rechteprüfung |
| Erstbestimmung | Anlage mit eingebetteter Relation, Rückschreiben `COMPLETED`, Wert `nachher`, kein Vermerk | Ziel prüft dazu, dass der Wächter das Objekt ohne Vorzustand sieht; das Urteil des Modells über ein angelegtes Objekt hält der Rest |
| Urheber des Endobjekts | wie Urheber der Kante, für das gelesene Attribut am Endobjekt | Ziel; dazu ein offener Urheber an einem nicht gelesenen Attribut desselben Endobjekts, den das Ereignis nicht trägt |
| Cleanup | Lauf über alle Mandanten meldet `PERSISTENCE_UNAVAILABLE`, erreicht beide in Reihenfolge, der gesunde ist bereinigt | Ziel über `ProcessKernel` |
| Dispatch-Wartezeit | eine zwischen Auswahl und Übernahme verschobene Fälligkeit verhindert den Aufruf; nach ihr genau ein Aufruf | Ziel; `ProcessExecution` aus den Test-Fixtures mit Zähler über Delegation |
| Mandant des Aufrufs | Lauf für den zweiten Mandanten führt nichts aus; erste Instanz bleibt am Schritt, der zweite hat keine; danach läuft allein der erste | Ziel; Zuweisung durch den Handler im Rest |
| Prozessport | Seiten mit Cursor, Kennungen sortiert, Objektkennung nur mit Leserecht, fremde und unbekannte Instanz `ACCESS_DENIED`, ohne Prozessrecht `ACCESS_DENIED`, Cursor an Filter gebunden, Filter nach Definition und Korrelation, kein Audit, Instanzen unverändert | Ziel über `ProcessInstanceQueries` mit lokaler Autorisierung, ohne `kein Audit`: Der Port führt keinen Audit-Port; das Audit der Komposition und ihre Rechtevergabe hält der Fall im Durchstich |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-392` liegt in `done/`; `slice-385` liegt in `done/` (die Fixture von
`MutationRightsPostgresTest` ändern beide); kein Slice aus `wave-011-testabdeckung` oder `wave-004-kern`, der
`blf-engine` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Gegenstand eines Moduls passt nicht in den Lauf; dann
  teilt der Planner nach Modulen.
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger (Architect bzw.
  eigener Slice), und der Fall bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die drei Durchstich-Targets enden auf dem Closure-Stand mit Exit
0, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `MemoryRecordStore` bedient die Tabellen des Prozesskerns über die Schemaressource; die Vertragsfälle fahren die
  Probetabellen, nicht diese. Weist das Double eine Form aus `blf-process.yaml` ab, bleiben die Prozessfälle im
  Durchstich (Rückführung nach §4).
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Outbox im selben Fall).
- Die Brokerfälle prüfen Nebenläufigkeit; ohne Wartefrist braucht der Fall eine Naht zur Reihenfolge, die über
  Sichtbarkeit oder Konstruktor hinausgehen kann (dann Rückführung nach §4).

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** 15 Quellfälle von `blf-engine` und `blf-process` laufen in `make test` im Test-Task von
  `blf-testing` gegen die gebundenen Doubles der Test-Fixtures, in sieben Klassen (`RecalculationCatchupTest`,
  `BrokerMessageIntakeTest`, `ModelRecalculationTest`, `EmbeddedRelationCommandTest`, `RecalculationAuthorsTest`,
  `ProcessWorkTest`, `ProcessInstanceQueriesTest`). 12 haben den Quellsatz `durchstich` verlassen (Umzugsbilanz
  bilanzpflichtig 12, Befunde 0); die nebenläufige Brokerprüfung wartet über `ContractClock` auf `BLOCKED` statt auf
  eine Frist. Kein Hauptcode, neu ist allein die Kante `testImplementation(project(":blf-process"))`.
- **Was ging anders als geplant:** Drei Quellfälle prüfen die Verdrahtung in `Basiskomposition` (Frist und
  Gruppengröße des Nachholens, Lesesicht ohne Audit nach `SPEC-491` Nr. 3); sie bleiben mit voller Prüfung im
  Durchstich (Review F-1, F-2). Ihr Träger ist
  [slice-389](../open/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md) statt slice-395: Nach dem Ergebnis
  des Architects zu R-6 a) in §4 von
  [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md),
  das beim Zusammenführen
  mit `main` hinzukam, ist ein Fall über die Verdrahtung in `Basiskomposition` E2E. Die drei Fälle stehen mit
  wortgleichen Namen in §3 von slice-389; §3 von slice-395 nennt die zwei umgestuften Fälle und verweist für die drei
  auf slice-389 (V-4).
- **DoD Nr. 2 geändert (V-2):** `f206aef36` ersetzte „je Fall wird eine Mutation, die den Durchstich-Fall rot machte,
  im Unit-Fall rot beobachtet“ durch die geltende Fassung. Grund: Nach F-1 und F-2 liegt die Verdrahtung nicht im
  Unit-Fall, ihre Mutation gehört in den Durchstich-Fall. Die neue Fassung verlangt nicht mehr, dass die Mutation des
  Unit-Falls auch den Quellfall rot macht; für den Fall, an dem das zählte (Endobjekt), erfüllt V5 die alte Fassung.
  Die Änderung gehörte vor den Code und in §3; sie stand nur in der Commit-Meldung.
- **Mutationen:** Unit, je Fall eine: 15 des Implementers (`mut.log`), 14 rot, „Urheber des Endobjekts“ grün vor
  `5b3d55f10` und danach rot (Review R2, Verifikation V5 auf `796a6fc6e`); Review R1 bis R5 auf `5b3d55f10`, alle
  rot. Verdrahtung im Durchstich: K1 (Frist `Duration.ZERO`), K2 (Gruppengröße der Komposition), K3 (auditierende
  Hülle vor `processQueries`), je ihr Fall rot; der Arbeitsbaum ist entfernt, die drei Fälle und `Basiskomposition`
  sind zwischen `3380d28c3` und `796a6fc6e` unverändert. Halter der übrigen Verdrahtung, Verifikation auf
  `796a6fc6e`: V1 (`provenanceOutbox = null`), V2 (Läufer ohne Wächter), V3 (Ledger ohne Replay) je im genannten
  Halter rot; V3 deckte die falsche Halter-Zelle auf (unten).
- **Doku-Update:** Zeile `make test` in `harness/README.md`, `docs/developer/bauen-und-testen.md`,
  `harness/sensors/durchstich.md`; kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-403-review.md), merge-blockierend wegen F-1 und F-2, danach
  behoben. F-1 (MEDIUM, Frist und Gruppengröße des Nachholens hielt keine Stufe) und F-2 (MEDIUM, `SPEC-491` Nr. 3 hielt
  keine Stufe, DoD Nr. 2 sagte „kein Verlust“ zu) behoben: die drei Fälle wieder im Durchstich. F-3 (LOW, drei
  Rest-Zellen mit falschem Halter) behoben; F-4 (LOW, KDoc nannte `SPEC-454` Nr. 7 statt `SPEC-491`) behoben; F-5 (LOW,
  Sensor-Zeile und Entwicklerdoku) behoben. I-1 bis I-3 angenommen, I-3 an die Verifikation.
  Finding-Klassen: Abdeckung beim Umzug verloren · Rest-Zelle nennt einen Halter, der den Rest nicht prüft · Spec-Anker
  im KDoc zeigt auf die falsche Stelle · Sensor-Zeile nicht nachgezogen.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-403-verifikation.md), DoD-konform bis auf die
  Closure-Pflichten. V-1 (drei Integrationsstempel ungültig) erledigt durch `make integration-test`, Stempel in
  `b9855589d`; V-2 oben; V-3 (Halter-Zelle zum Replay über das Ledger nannte „Anlage Replay …“, das
  `BlfModelComposition` mit eigenem Ledger fährt) behoben: die Zeile „Eingebettete Relation“ der Durchsicht und die
  Rest-Zelle in „Fall → Ziel“ nennen `DurchstichTest` „Principal wiederholt Anlage und Änderung nach Inhaltsvergleich
  und erneuter Erlaubnis“, Umzugsbilanz danach `PASS`; V-4 oben; I-1 angenommen.
- **Belege mit Commit:** `main` (`3802715c9`) in `c97112c6c` gemergt, ohne Konflikt. `make gates` Exit 0, 3 min;
  Stempel der Test-Tasks in `43b1da3d0`. Auf `43b1da3d0` nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), kein anderer Durchstich
  lief: `make durchstich` Exit 0, 181 Fälle, 0 rot, 4 min 6 s; `make durchstich-keycloak` Exit 0, 12 Fälle,
  1 min 17 s; `make durchstich-ganzer-weg` Exit 0, 1 Fall, 1 min 4 s (daneben lief ein fremdes `make gates`);
  `make contract-test` Exit 0, 556 Fälle PASS, 44 s; `make integration-test` Exit 0, 5 Einheiten PASS, Archiv,
  Persistenz und Keycloak-Connector gelaufen, 3 min 14 s; auf `b9855589d` `make stempel-check` Exit 0, 29 s, es nennt
  keine Integrations- oder Generator-Einheit ohne gültigen Stempel. Der Arbeitsbaum trug dabei allein die
  Planungsdokumente dieses Commits. `make gates` auf dem Endstand im Commit danach.
- **Risiken aus §6:**
  - `MemoryRecordStore` weist eine Form aus `blf-process.yaml` ab: **entfallen** — das Double lädt die
    Schemaressource, die Prozessfälle laufen.
  - Der Umzug verliert eine Zusicherung: **eingetreten** — Verdrahtung in `Basiskomposition` (F-1, F-2), behoben vor
    der Verifikation; die Fälle bleiben mit Träger slice-389 im Durchstich.
  - Nebenläufigkeit der Brokerfälle braucht eine Naht über Sichtbarkeit hinaus: **entfallen** — `ContractClock`
    reicht ohne Umbau.
- **Lerneintrag (geschärfte Regel, Kandidat):** Die Klasse „Abdeckung beim Umzug verloren“ trat in dieser Welle zum
  dritten Mal auf (slice-393, slice-402, slice-403). In slice-403 überstand eine Rest-Zelle über die Verdrahtung der
  Komposition das Lesen in Review und Nacharbeit; erst eine Mutation der Komposition gegen PostgreSQL zeigte, dass der
  genannte Halter sie nicht prüft (V-3). Kandidat für eine Regel: Eine Rest-Zelle über die Verdrahtung der Komposition
  wird durch eine Mutation der Komposition belegt, die den genannten Halter rot macht. Nicht verkörpert; die
  Entscheidung gehört in die Closure der Welle (Lese-Schritt), der Stand steht in `state.md` des Eintrags.
- **Beobachtungs-Register:** Evidenz `slice-403` zu
  `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`
  ([Eintrag](../observations/BEO-ALL/abdeckung-beim-umzug-der-tests-verloren/observation.md)) für F-1 bis F-3 und
  V-3, `state.md` nennt die Grenze des Lesens; `BEO-ALL/dod-sagt-ungebautes-zu` für F-2;
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` für F-3 und V-3; `BEO-ALL/rang-zeiger-traegt-aussage-nicht` für
  F-4; `BEO-ALL/target-zeile-hinter-dem-inhalt` für F-5; neu `BEO-ALL/dod-nach-dem-review-geaendert` für V-2.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 3×) — der dritte Liefer-Punkt;
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall mit Wechselwirkung der Worker bleibt E2E;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fakes mit Fäden; verkörpert und zu beachten:
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`.

Alle berührten Sub-Areas GF.
