# Slice slice-139: Ports von Prozess, Messaging und Observability

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz);
[LH-RB-03](../../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) (Scope);
[ADR-0021](../../adr/0021-workflow-engine.md), [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md).

**Berührte Spec-Stellen:** `SPEC-454` · `SPEC-491` · `SPEC-429` · `SPEC-455` · `SPEC-401` · `SPEC-457` · `SPEC-279`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-139`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ports, an denen die Adapter von `wave-006-adapter` hängen, stehen nach der Spezifikation:
`ProcessExecution`, `ProcessStepPort`, `ProcessInstanceQueryPort`, `MessagePublisher`, `MessageIntakePort` und
`ObservabilityPort` mit allen sechs Operationen, `log` eingeschlossen. Vorhandene `ProcessStarter`,
`ProcessCommandHandler` und `StepEvaluation` sind gegen `SPEC-401`, `SPEC-457` und `SPEC-454` gelesen. `PRC-CT`,
`MSG-CT` und `OBS-CT` laufen gegen Testdoubles, mit Test-Empfänger für die Signale.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Schreibweg der Ablehnungen über `log` — `slice-063`, startet nach `done/` der Welle; die Signatur von `log` gehört
  zum Signaturstand und steht hier.
- Adapter für Kafka, NATS, Temporal und OpenTelemetry und ihre Testumgebungen — `wave-006-adapter`.
- Zustellung ohne Messaging-Adapter und `EventWriter` — `slice-071` und `wave-004-kern`.
- Der Prüfwert-Fall `MSG-CT-15` und die Szenarien gegen die Umsetzungen von `ProcessStepPort` (`REG-E2E-018`,
  `SEC-95`), `ProcessInstanceQueryPort` (`E2E-040`, `SEC-93`) und `MessageIntakePort` —
  [`slice-153`](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md) in
  `wave-004-kern`: Sie brauchen die Umsetzungen des Kerns, und der Ersatz des Testkits ist keine (`SPEC-454` Nr. 12 e)).
- Die Angleichung der Typen in `Process.kt` an `SPEC-457` und `SPEC-401` (§3 Abweichungen) — Zeile `wave-004-kern` der
  Roadmap.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die sechs Ports stehen mit den Typen ihrer Signaturen; `ProcessStarter`, `ProcessCommandHandler`, `StepEvaluation`
      stimmen mit der Spezifikation überein oder die Abweichung ist benannt.
- [ ] `PRC-CT` (`SPEC-454` Nr. 12), `MSG-CT-01` bis `MSG-CT-14` (`SPEC-429` Nr. 11) und `OBS-CT` (`SPEC-455` Nr. 7)
      laufen im Gerüst von `slice-134` grün gegen ein vertragskonformes Testdouble, rot gegen eines mit Verletzung;
      `MSG-CT-15` steht nicht darin, fehlt im Bericht und gilt als nicht ausführbar (§3).
- [ ] Zu `ProcessStepPort` und `MessageIntakePort` stehen die Ersatz-Doubles der Fälle (`ScriptedStepPort`,
      `RecordingIntake`); Szenarien gegen Umsetzungen gehören nicht zu diesem Slice (§1, §3).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: `ProcessExecution.kt`, `ProcessQuery.kt`, `Messaging.kt`, `Observability.kt` | create | die sechs Ports mit den Typen ihrer Signaturen; neue Dateien, `Process.kt` bleibt unberührt |
| `blf-api`: `ProcessExecution.kt`, `Observability.kt` | update | `ProcessAdvance` prüft `delay` (mindestens 0, ganze Millisekunden, `SPEC-454` Nr. 1); KDoc zu `end`, `unregister`, `timestamp` und `parent` nach `SPEC-455` Nr. 1 und Nr. 3 |
| `blf-api` (`src/test`): `ProcessAdvanceTest.kt` | create | Grenzen von `delay`: null, eine Millisekunde, negativ, unter einer Millisekunde |
| `blf-api`: `Errors.kt` | update | `MESSAGING_CONFIGURATION_INVALID` im `ErrorCode`, den `verify` liefert (`SPEC-429` Nr. 9 a)) |
| `blf-testing` (`src/main`): `ProcessExecutionContract.kt`, `MessagingContract.kt`, `ObservabilityContract.kt` | create | `PRC-CT`, `MSG-CT-01` bis `-14`, `OBS-CT` im Gerüst von `slice-134`; der Ersatz `ScriptedStepPort` antwortet nach `SPEC-454` Nr. 3 b) |
| `blf-testing` (`src/main`): `MessagingFixtures.kt`, `EngineContractSupport.kt` | create | Ersatz von `MessageIntakePort`, Mittel des Brokers, Warte-Hilfen |
| `blf-testing` (`src/main`): `ContractCases.kt` | update | ein Aufbau, der `AutoCloseable` ist, wird nach dem Fall geschlossen; `partialWhen` führt den Teil-Vermerk eines Laufs, der etwas ausließ (`MSG-CT-10` bei einem Broker ohne `SPEC-429` Nr. 12) |
| `blf-testing` (`src/test`): `memory/MemoryProcessEngine.kt`, `MemoryBroker.kt`, `MemoryObservability.kt`, `EngineDefect.kt`, `MemoryEngineContracts.kt` | create | vertragskonforme Testdoubles mit eingespielten Verletzungen; je Double ein `close`, das seine Fäden und gehaltene Aufrufer beendet, eine Fassung mit doppeltem Aufruf bzw. doppelter Zustellung und eine mit Abonnement je Ziel |
| `blf-testing` (`src/test`): `EngineContractViolationTest.kt`, `EngineContractsTest.kt` | create | Fall rot gegen die Verletzung, grün gegen das Double und gegen die doppelte Fassung, kein Faden nach dem Lauf |
| `blf-testing` (`src/test`): `ContractGateTest.kt` | update | der Bericht von `make contract-test` führt die drei Ports mit (zwei Zeilen) |
| Aufrufer in `blf-process`, `blf-engine` | entfällt | `ProcessStarter`, `ProcessCommandHandler` und `StepEvaluation` bleiben unverändert (Abweichungen unten), keine Signaturänderung |

- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht als benannte Spec-Lücke und wird nicht erfunden. Die Lücken, die der Lauf fand
  (`delay`, `end`, `Registration`, Zahlen und Kennungen der Fälle), hat der Architect in `SPEC-454`, `SPEC-429` und
  `SPEC-455` geschlossen; Code und Fälle folgen der Festlegung.
- **Gelesen wurden** (nicht geändert): `SPEC-078`, `SPEC-299` Nr. 2, `SPEC-440` Nr. 6, `SPEC-124`, `SPEC-128`,
  `SPEC-131`, `SPEC-166`, `SPEC-304` Nr. 1 (`ISO-*` gilt für diese Ports nicht, sie führen keine
  mandantengebundenen Daten).
- **Abweichungen vom Bestand, gegen den Stand von `main` nach `slice-135` gelesen, benannt, nicht angeglichen:**
  (1) `StepInputs` trägt `decisionId` statt `trace: DecisionTrace?` (`SPEC-457`); `DecisionTrace` steht in keinem Modul:
  der Code weicht von der Spezifikation ab, Träger `wave-004-kern`. (2) `ProcessDeclarations` führt allein `commands`,
  ohne `eventTypes` und `activities`: der Code weicht ab (Teilmenge), Träger `wave-004-kern`. (3)
  `ProcessCommandHandler.execute` nimmt `tx` statt `execute(context, fields)` allein: eine Lesart der Spezifikation,
  `SPEC-401` Nr. 3 verlangt die
  Transaktion des Schritts und legt ihre Übergabe nicht fest. (5) `ProcessCommands` und `ProcessCommand` fehlen in
  `blf-api` (`SPEC-401` Nr. 3 b)): der Code weicht ab, Träger `wave-004-kern`. Die frühere Abweichung (4)
  (`CommandRejected.event` als Pflicht) besteht nicht mehr: `event` ist seit `slice-135` optional. `ProcessStarter`
  stimmt mit `SPEC-440` Nr. 6 überein.
- **Benannt statt gebaut:**
  - **Gegenstand:** der Prüfwert-Fall `MSG-CT-15` (`SPEC-429` Nr. 11 f)) — er braucht `MessageIntakePort` aus
    `blf-engine`. Er steht nicht im Testkit, fehlt im Bericht und gilt als nicht ausführbar, nicht als bestanden
    (`SPEC-429` Nr. 11 i), `SPEC-081`). Träger:
    [`slice-153`](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md).
  - **Gegenstand:** die Szenarien gegen die Umsetzungen von `ProcessStepPort` (`REG-E2E-018`, `SEC-95`) und
    `ProcessInstanceQueryPort` (`E2E-040`, `SEC-93`). Träger: `slice-153`.
  - **Gegenstand:** `MSG-CT` und `PRC-CT` gegen einen Adapter mit Testumgebung — `wave-006-adapter`.
  - Die Namensbildung `blf_<INSTALLATION_ID>_<Rolle>`: `MSG-CT-11` prüft allein die unveränderte Verwendung, die
    Bildung prüft `MSG-E2E-009` (`SPEC-429` Nr. 11 i)).
- **Grenzen der Fälle** (gelesen gegen die Spezifikation, kein Fall ohne Zusage):
  - `MSG-CT-05` prüft, dass jede Rolle jede Nachricht ihrer Typen erhält, die Quittung einer Rolle die der anderen
    nicht löscht und `RelationChanged.v2` versandt wird. Den Ausschluss fremder Typen prüft er nicht: `SPEC-429` Nr. 6
    lässt zu, dass `receive` einen Typ erhält, den die Rolle nicht verarbeitet (dann `ACKNOWLEDGE`); ein Adapter mit
    Abonnement je Ziel besteht (`EngineContractsTest`).
  - Die Mittel des Aufrufers, die die Fälle brauchen (`BrokerFixture.setStorageFull`, `setConsumersRunning`,
    `setReachable`, `stored`, `state`, `leaderNode`; `ObservabilitySubject.export`, `bufferCapacity`), stehen nicht in
    den Listen von `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7; der Adapter-Autor liest sie aus dem Code. Träger:
    Architect, nächste Fassung `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7.
  - Das Backoff nach `RETRY` stellt der Aufrufer auf höchstens 100 ms (`SPEC-429` Nr. 11 h)); ein Adapter, der es
    nicht verkürzen lässt, fährt `MSG-CT-04` nicht in seiner Frist. Die Zahl der Zustellungen ist überall eine
    Untergrenze; nur `MSG-CT-03` und `PRC-CT-01`/`-03`/`-05` verlangen danach, dass die Aufrufe enden.
  - `end(result)` überträgt das Ergebnis (`OBS-CT-01`, zwei verschiedene), `unregister` beendet das Abrufen
    (`OBS-CT-04`), `cancel` einer unbekannten Ausführung lässt eine weitere unberührt (`PRC-CT-05`): die Fälle
    stehen, weil `SPEC-455` Nr. 1 a) und b) und `SPEC-454` Nr. 4 es zusagen.
  - `OBS-CT-01` prüft den `timestamp` allein bei einem Eintrag, der auf die Millisekunde genau ist; ob ein Adapter
    feinere Eingaben abschneidet oder rundet, legt die Spezifikation nicht fest.
- **Laufzeit:** `EngineContractViolationTest` fährt je eingespielte Verletzung alle Fälle ihres Ports mit der Frist von
  2 s bis zum Rotwerden; der Lauf dauert rund anderthalb Minuten, `make contract-test` fährt vorher `make test`.
  `PUBLISH_BEFORE_STORED` verzögert das Speichern um 200 ms; eine kleinere Frist erweiterte die Flanke eines
  Stillstands der JVM, die den Fall grün färbte, deshalb bleibt sie.
- Out-of-Scope-Prüfung gegen §1: keine Änderung berührt `log`-Schreibweg, Adapter oder `EventWriter`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), `slice-071` ebenso
(`EventWriter` ruft `ProcessStarter`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt
in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert. Oder [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) wird anders angenommen und ändert
  `MessagePublisher`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten und geschlossen; die Lücken in `SPEC-454`, `SPEC-429` und `SPEC-455` hat der
  Architect festgelegt, der Code folgt.
- `MSG-CT-05` fixierte eine strengere Lesart von `SPEC-429` Nr. 5 d) und Nr. 6 als die Zusage — **Ausgang:** entfallen;
  der Fall prüft den Ausschluss fremder Typen nicht mehr, ein Adapter mit Abonnement je Ziel besteht (§3 Grenzen).
- Die Mittel des Aufrufers der Fälle stehen nicht vollständig in der Spezifikation — **Ausgang:** weiter offen als
  benannte Grenze (§3 Grenzen); Träger: Architect, nächste Fassung `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7.
- [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) steht auf `Proposed`; eine abweichende Annahme ändert
  den Messaging-Port (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:** weiter offen; der Port folgt
  `SPEC-429` auf `main`, nicht der ADR; der Prüfwert (`MSG-CT-15`,
  [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) Nr. 7) hängt an ihr und steht bei `slice-153`;
  Trigger: Annahme oder Ablösung der ADR durch den Menschen.
- Beleg der Durchstiche ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)):
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf Commit `960880f8`
  (Hauptzweig, einzeln nacheinander, `docker ps` vorher leer); der Stand enthält die Einarbeitung der
  Verifikation, nach `960880f8` ändert dieser Eintrag allein Markdown — Ausgang: eingetreten und
  geschlossen.
- Fall und Szenarien, die §3 als benannt führt — **Ausgang:** weiter offen; Träger: `slice-153`.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.
`BEO-ALL/abweichung-gedeckt-von-proposed-adr` (10×, verkörpert) für die `Proposed`-ADR.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
