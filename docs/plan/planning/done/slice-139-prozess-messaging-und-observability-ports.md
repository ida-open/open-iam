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

- [x] Die sechs Ports stehen mit den Typen ihrer Signaturen; `ProcessStarter`, `ProcessCommandHandler`, `StepEvaluation`
      stimmen mit der Spezifikation überein oder die Abweichung ist benannt.
- [x] `PRC-CT` (`SPEC-454` Nr. 12), `MSG-CT-01` bis `MSG-CT-14` (`SPEC-429` Nr. 11) und `OBS-CT` (`SPEC-455` Nr. 7)
      laufen im Gerüst von `slice-134` grün gegen ein vertragskonformes Testdouble, rot gegen eines mit Verletzung;
      `MSG-CT-15` steht nicht darin, fehlt im Bericht und gilt als nicht ausführbar (§3).
- [x] Zu `ProcessStepPort` und `MessageIntakePort` stehen die Ersatz-Doubles der Fälle (`ScriptedStepPort`,
      `RecordingIntake`); Szenarien gegen Umsetzungen gehören nicht zu diesem Slice (§1, §3).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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
| `docs/user/eigenen-adapter-schreiben.md` | update | Abschnitt `ProcessExecution`: `WAIT` mit `delay` und `WAIT` ohne `delay` als Wartezeit der Engine (`SPEC-454` Nr. 1) |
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
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** entfallen; die Klasse betrifft die Abweisung einer Änderung
  großer Reichweite an `POLICY_CHANGE_CHECK_EFFORT`, die dieser Slice nicht berührt, und die DoD blieb bei drei
  Liefer-Punkten (`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte`); kein Eintrag in `evidence/`.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten und geschlossen; die Lücken in `SPEC-454`, `SPEC-429` und `SPEC-455` hat der
  Architect festgelegt, der Code folgt.
- `MSG-CT-05` fixierte eine strengere Lesart von `SPEC-429` Nr. 5 d) und Nr. 6 als die Zusage — **Ausgang:** entfallen;
  der Fall prüft den Ausschluss fremder Typen nicht mehr, ein Adapter mit Abonnement je Ziel besteht (§3 Grenzen), und
  `SPEC-429` Nr. 11 j) führt die Lesart (`86575ca6`). Verifikation V-2 und V-3 damit entfallen.
- Die Mittel des Aufrufers der Fälle von Messaging und Observability standen nicht vollständig in der Spezifikation —
  **Ausgang:** entfallen; `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7 führen sie je mit Wirkung und Bedingung
  (`86575ca6`). Verifikation V-5 damit für diese beiden Ports entfallen.
- Die Mittel des Aufrufers der Fälle von `ProcessExecution` (Neustart, Erreichbarkeit, Ersatz von `ProcessStepPort`)
  stehen nicht in `SPEC-454` Nr. 12 — **Ausgang:** weiter offen; Träger:
  [`slice-153`](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
  §6 (der Architect legt sie vor dem Start fest); Trigger: Start von `slice-153`.
- [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) steht auf `Proposed`; eine abweichende Annahme ändert
  den Messaging-Port (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:** weiter offen; der Port folgt
  `SPEC-429` auf `main`, nicht der ADR; der Prüfwert (`MSG-CT-15`,
  [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) Nr. 7) hängt an ihr und steht bei `slice-153`;
  Träger: `wave-002-ports` §2 (Nacharbeit je Slice bei anderer Annahme) und die Zeile vom 2026-12-02 im Drift-Log der
  Roadmap, die die Annahme an `slice-019`, `slice-020` und `slice-022` bindet; Trigger: Annahme oder Ablösung der ADR
  durch den Menschen. Der Slice weicht von keiner `Accepted`-ADR ab; die Zeilen der DoD hängen nicht an der Annahme.
- Beleg der Durchstiche ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)):
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 — **Ausgang:** eingetreten
  und geschlossen; gefahren in der Closure auf `86575ca6` (§7). Verifikation V-1 damit entfallen.
- Fall und Szenarien, die §3 als benannt führt — **Ausgang:** weiter offen; Träger: `slice-153`.
- Review F-1 bis F-10 und F-15, Verifikation V-6 (Zeile im Broker-Double, `close` am
  Observability-Double) und V-7 (Nutzer-Doku) — **Ausgang:** entfallen; behoben in `2a389529` und `cbdf0d8c`.
- Review F-17 und `PUBLISH_BEFORE_STORED` (200 ms): ein Stillstand der JVM über 200 ms färbt die Verletzung grün und den
  Test rot — **Ausgang:** weiter offen, akzeptiert (§3 begründet die Frist); Träger: Register
  `BEO-ALL/flackernder-fall-unter-last`; Trigger: ein roter Lauf von `EngineContractViolationTest` ohne Änderung am
  Double oder am Fall.
- Review F-11 (Abweichungen von `Process.kt`): Code weicht von der Spezifikation ab — **Ausgang:** weiter offen;
  Träger: `wave-004-kern` (Zeile der Roadmap, „aus `slice-139` weiter offen“); Trigger: Start des Slice im Prozesskern.
- Verifikation V-4 (INFO): `OBS-CT-01` setzt `result` nicht mehr am Start des Spans; keine Mutation eines Adapters hat
  den Fall unter dem Attribut `result` rot gesehen — **Ausgang:** weiter offen, akzeptiert; Träger: `wave-006-adapter`
  (Zeile der Roadmap, Slice `blf-observability-otel`); Trigger: Start dieses Slice.
- Verifikation V-6 (INFO), Rest: `ObservabilitySubject.onClose` beendet das Double (Test zum vollen Puffer); die
  Verdrahtung von `onClose` in einem echten Adapter ist ungeprüft — **Ausgang:** weiter offen, akzeptiert; Träger:
  `wave-006-adapter` (Zeile der Roadmap, Slice `blf-observability-otel`); Trigger: Start dieses Slice.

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Bau, Review, Verifikation, Einarbeitungen und Closure sind „gleiche Maschine, anderer Kontext“
(`modul-08-agentenrollen.md`): Bauer, Reviewer, Verifier, Architect und Planner sind Subagenten desselben Kontexts der
Maschine `open-iam-w1`, kein zweiter Mensch und keine zweite Maschine.

- **Ergebnis:** Die sechs Ports (`ProcessExecution`, `ProcessStepPort`, `ProcessInstanceQueryPort`,
  `MessagePublisher`, `MessageIntakePort`, `ObservabilityPort` mit `log`) stehen in `blf-api` mit den Typen der
  Signaturen nach `SPEC-454`, `SPEC-491`, `SPEC-429` und `SPEC-455`; `PRC-CT`, `MSG-CT-01` bis `-14` und `OBS-CT` laufen
  im Gerüst von `slice-134` grün gegen vertragskonforme Doubles und rot gegen eingespielte Verletzungen;
  `ScriptedStepPort` und `RecordingIntake` stehen im Testkit. Bau `ce6be9a1`, `2f6f324f`, `4a8c4429`; Spec-Entscheid
  `6b1d7a28`, Träger `slice-153` `798d2795`; Einarbeitung des Reviews `2a389529`; Einarbeitung der Verifikation
  `cbdf0d8c`; Spec-Nachzug
  `86575ca6`. Review [`docs/reviews/2026-12-03-slice-139.md`](../../../reviews/2026-12-03-slice-139.md) (`f647427d`):
  0 HIGH, 10 MEDIUM, 7 INFO. Verifikation
  [`docs/reviews/2026-12-03-slice-139-verifikation.md`](../../../reviews/2026-12-03-slice-139-verifikation.md)
  (`03c67042`): 0 HIGH, 2 MEDIUM, 2 LOW, 3 INFO; Zeilen 1 bis 6 der DoD bestätigt (2 mit V-2, 6 mit V-7), 25 von 25
  Mutationen rot.
- **DoD, Stand der Closure:** Zeilen 1 bis 6 gesetzt, bestätigt von der Verifikation; Zeile 2 trägt V-2 (Fall strenger
  als
  die Zusage), behoben in `cbdf0d8c` und festgeschrieben in `SPEC-429` Nr. 11 j), Zeile 6 trägt V-7, behoben in
  `cbdf0d8c`. Zeile 4 (`make gates`) am Stand der Closure (Beleg unten). Zeilen 7 bis 10 gesetzt durch diese Notiz, §6
  und das Register. Keine Zeile hängt an der Annahme von
  [`ADR-0055`](../../adr/0055-messaging-port-ohne-produktvorgabe.md): der Slice weicht von keiner `Accepted`-ADR ab, der
  Port folgt `SPEC-429` (§6). Klasse `dod-sagt-ungebautes-zu`: Auftreten im Review (F-1), behoben vor der Closure.
- **Nach der Verifikation geändert, von ihr nicht gelesen:** `cbdf0d8c` (Code der Fälle und Doubles, zwei neue Tests,
  Doku) und `86575ca6` (Spezifikation). Der Planner las beide Diffs und fuhr `make gates` (Beleg unten); ein zweiter
  Leser außer dem Gate liegt für `cbdf0d8c` nicht vor, und die 25 Mutationen der Verifikation fuhren auf `4b4efe91`,
  nicht auf dem Stand der Closure.
- **Spec-Commits:** `6b1d7a28` nach dem Review (die Verifikation las ihn), `86575ca6` nach der
  Verifikation (allein der Architect las ihn; die Closure prüfte, dass Nr. 11 j) V-2 und die Listen in Nr. 11 e) und
  `SPEC-455` Nr. 7 V-5 abbilden). Ein zweiter Leser einer anderen Maschine liegt für keinen der beiden vor; die Frage
  geht
  an den Operator, bis dahin zählt die Closure sie nicht als zweitgelesen (`BEO-ALL/spec-commit-nach-dem-review`).
- **Lesart (`SPEC-429` Nr. 11 j)):** Nr. 5 d) nennt je Rolle die Typen, die sie verarbeitet, und verlangt nicht, dass
  der
  Broker ihr andere vorenthält; Nr. 6 lässt zu, dass `receive` einen fremden Typ mit `ACKNOWLEDGE` beantwortet. Das
  Lastenheft sagt dazu nichts. Die Closure nennt das als Lesart des Architect, nicht als Festlegung; die Frage an den
  Operator: ob er den Ausschluss fremder Typen als Zusage will (dann Change Request an
  [`LH-FA-04`](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und Fall in `MSG-CT-05`).
- **Beleg der Pflichtläufe nach
  [`ADR-0071`](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 (Verifikation V-1):**
  - Gefahren in dieser Closure im Arbeitsbaum außerhalb des Repos (`git worktree`, Zweig `closure-139` auf
    `origin/main`),
    nacheinander: `make gates`, `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, je Exit 0,
    Arbeitsbaum sauber vor und nach den Läufen; `docker ps` vor `make gates` und vor jedem Durchstich ohne Container.
    `make gates`: `contract-test` mit Status `PASS`, 160 Fälle `PASS`, 0 `FAIL`. Stand: `86575ca6` (`origin/main`,
    Vorfahr der Commits dieser Closure); 01:39 bis 01:46 UTC am 2026-12-04.
  - Der Lauf des Bauers auf `960880f8` (Exit 0, §6 vor dieser Closure) wird nicht zitiert: kein Log nennt einen Commit
    (V-1). Seit `960880f8` ändern allein zwei Markdown-Dateien den Baum (`git diff --name-status`): dieser Plan und
    `spec/specification.md`.
  - Änderungen von `4b4efe91` (Stand der Verifikation) bis `86575ca6` außer Markdown und Stempeln (`git diff
    --name-only`): in diesem Slice `MessagingContract.kt`, `ObservabilityContract.kt`, `EngineContractViolationTest.kt`,
    `EngineContractsTest.kt`, `MemoryEngineContracts.kt`, `EngineDefect.kt`, `MemoryBroker.kt`,
    `MemoryObservability.kt`;
    aus `slice-165` fremder Hand `PseudonymKeys.kt`, `PseudonymVault.kt`, `PseudonymKeyContract.kt`,
    `PseudonymVaultContract.kt`, `PseudonymContracts.kt`, `PseudonymViolationTest.kt`, `MemoryKeyProviders.kt`,
    `MemoryPseudonymVault.kt`, `PseudonymDefect.kt`. Der Lauf oben deckt den Stand mit allen; das Urteil über die
    Dateien
    von `slice-165` fällt dessen Review.
  - Der Beleg gilt, solange sich `blf/`, `iam/` und `referenzanwendung/` auf dem Hauptzweig bis zur Übernahme nicht
    weiter ändern.
- **Was hat funktioniert:** Die Verletzungen im Testdouble, je mit dem Satz der roten Fälle (54 Werte, jeder Fall und
  jeder Wert gedeckt), und die Mutationen von Review (12) und Verifikation (25) fanden, was die Zusage „rot gegen eine
  Verletzung“ nicht trägt: drei Verletzungen ohne Fall (F-15), einen Typfilter ohne Fall (F-6, F-7) und, mit dem Double
  mit doppeltem Aufruf, Orakel, die genauer zählten als die Spezifikation (F-8). Die Lücken der Spezifikation (`delay`,
  `end`, `Registration`, Kennungen und Zahlen der Fälle) kamen als Architect-Entscheid vor dem Code der Einarbeitung.
- **Was ging anders als geplant:**
  - **Review F-1 bis F-4 (Plan, DoD):** die DoD sagte zu, was §3 als benannt führte, der Träger fehlte, der Plan nannte
    eine Abweichung, die auf `main` nicht mehr bestand; Rückkante Review → Plan, behoben (DoD, `slice-153`, §3).
  - **Review F-5 bis F-10, F-15:** Kommentar, Fälle ohne Biss, Orakel strenger als die Zusage, Frist gegen Backoff,
    Fäden der Doubles — behoben in `2a389529`; ein Spec-Entscheid dazu (`6b1d7a28`) und der Träger `slice-153`
    (`798d2795`).
  - **Verifikation V-1:** der Beleg der Durchstiche war eine Behauptung ohne Commit; gefahren in dieser Closure (oben).
  - **Verifikation V-2 bis V-7:** der Fall prüft den Ausschluss fremder Typen nicht mehr, `result` steht nicht am Start
    des Spans, das Observability-Double schließt wartende Aufrufer, eine Zeile im Broker-Double ist umbrochen, die
    Nutzer-Doku nennt `WAIT` ohne `delay` (`cbdf0d8c`); die Mittel des Aufrufers und die Lesart stehen in der
    Spezifikation (`86575ca6`); §6 führt jedes Risiko mit einem Ausgang (V-3). V-5 bleibt für `ProcessExecution` offen
    (`slice-153` §6).
  - **Review F-17 und F-11 bis F-14 (INFO):** F-11 und F-17 weiter offen mit Träger (§6); F-12 bis F-14 in der
    Spezifikation geschlossen (`6b1d7a28`).
- **Steering-Loop-Eintrag:** **Neuer Sensor:** `EngineContractsTest` hält gegen die Doubles zwei erlaubte Abweichungen
  vom Vertrag (einen Adapter mit doppeltem Aufruf und doppelter Zustellung, einen mit Abonnement je Ziel) und, dass nach
  dem Lauf kein Faden bleibt; `EngineContractViolationTest` hält je eingespielte Verletzung die rote Menge und prüft,
  dass
  jeder Fall und jeder Wert des Enums gedeckt ist — liegt in
  `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/EngineContractsTest.kt` (Tests zu
  doppeltem Aufruf, Abonnement je Ziel und Fäden). **Gelernt:** Ein Fall, der Aufrufe genau zählt oder einen Ausschluss
  verlangt, wo die Spezifikation „mindestens einmal“ oder „darf“ sagt, wird strenger als die Zusage und färbt einen
  Adapter nach Vertrag rot (F-8, V-2); das fängt allein ein Double, das die erlaubte Abweichung ausführt, nicht das, das
  den Normalfall ausführt. Je „mindestens“-, „darf“- und „zulässig“-Satz der Spezifikation eines Ports gehört ein Double
  mit der Abweichung zum Satz der Doubles. **Geschärfte Regel:** keine neue; die Regel zu Fall und Testdouble im Command
  `implement-slice` (Schritt 18) trägt den Fall, der Lauf hat sie im Bau nicht angewandt (Klasse
  `pflichtfall-widerspricht-der-zusage`, 2×, `offen`). **Benannte Spec-Lücken:** die Mittel des Aufrufers von
  `ProcessExecution` (`slice-153` §6); geschlossen: F-12 bis F-14, V-2, V-5 für Messaging und Observability.
  **Gezählt, nicht verkörpert:** `BEO-ALL/dod-sagt-ungebautes-zu` und `BEO-ALL/uebergebener-befund-ohne-traeger` traten
  trotz ihrer Regeln im Bau auf; Review und Verifikation fanden sie, nicht der Bauer.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-139.md`, kein Zähler gesetzt:
  - `BEO-ALL/dod-sagt-ungebautes-zu` (F-1)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-2, V-3)
  - `BEO-ALL/auslassung-ohne-benennung` (F-3)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-5)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-6, F-7, F-15)
  - `BEO-ALL/pflichtfall-widerspricht-der-zusage` (F-8, V-2; 2×, `offen`)
  - `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (F-9)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-1)
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-16)
  - `BEO-ALL/spec-commit-nach-dem-review` (`6b1d7a28`, `86575ca6`)
  - neu `BEO-ALL/testdouble-beendet-seine-faeden-nicht` (F-10, V-6)
  - neu `BEO-ALL/fixture-attribut-kollidiert-mit-dem-ergebnis-des-spans` (V-4)
  - neu `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (V-7)
  - neu `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation` (V-5)
  - Keine Datei: `BEO-ALL/abschliessende-liste-unvollstaendig` (3×, `offen`, steht im Lese-Schritt der Closure von
    `wave-002-ports`; V-5 hat eine eigene Klasse, weil die Liste nicht abschließend heißt),
    `flackernder-fall-unter-last`
    (F-17: ein Stillstand der JVM, kein Lauf zeigte den Fall; Träger in §6) und `grosse-aenderung-an-der-aufwandsgrenze`
    (nicht berührt, §6). Review F-4 (Plan nennt eine Abweichung, die auf `main` nicht besteht) und F-11 bis F-14 haben
    keine Klasse im Register und traten einmal auf.
  - Schwelle 3: keine Klasse mit Stand `offen` erreicht mit dieser Closure 3 Dateien; die verkörperten Klassen tragen
    ihren Zielort.
- **Folge-Slices:** keiner neu. Träger der offenen Punkte:
  [`slice-153`](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
  (Prüfwert-Fall, Szenarien der Driving Ports, Mittel von `ProcessExecution`), `wave-004-kern` (Abweichungen von
  `Process.kt`), `wave-006-adapter` (Adapter, `OBS-CT-01` unter der Mutation von `result`, Verdrahtung von `onClose`),
  `wave-002-ports` §2 und die Roadmap ([`ADR-0055`](../../adr/0055-messaging-port-ohne-produktvorgabe.md)),
  [`slice-063`](../open/slice-063-log-der-ablehnungen.md) (Schreibweg der Ablehnungen über `log`) und das Register
  (`flackernder-fall-unter-last`).
- **Risiken aus §6:** alle mit Ausgang: entfallen die Aufwandsgrenze, `MSG-CT-05` (V-2, V-3), die Mittel von Messaging
  und Observability (V-5), V-1 (Beleg gefahren), F-1 bis F-10 und F-15, V-6 (Zeile, `close`), V-7; eingetreten und
  geschlossen die Lücken der Spezifikation und der Beleg der Durchstiche; weiter offen mit Träger und Trigger die Mittel
  von `ProcessExecution`, [`ADR-0055`](../../adr/0055-messaging-port-ohne-produktvorgabe.md), Fall und Szenarien (F-2),
  F-17, F-11, V-4 und der Rest von V-6.
- **Drei Paarungen:** Anker: keine neue Regel, kein neuer Anker; der Sensor in `EngineContractsTest` hängt an
  `SPEC-429` Nr. 11 und `SPEC-454` Nr. 12. Folge-Slice: `slice-153` (in `open/`) trägt den Prüfwert-Fall und die
  Szenarien. Register: die vierzehn Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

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
