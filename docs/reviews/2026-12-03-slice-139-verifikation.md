# Review-Report: slice-139 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan, `SPEC-454` Nr. 1 bis 12,
`SPEC-429` Nr. 1 bis 14, `SPEC-455` Nr. 1 bis 7, `SPEC-491` und die Entscheidungen; Frage: Bauen wir es richtig?
Kein Code-Review, keine Validierung.

**Gegenstand:** slice-139 auf `origin/main` (Stand `4b4efe91`); Bau ce6be9a1, 2f6f324f, 4a8c4429; Review-Report
`2026-12-03-slice-139` (f647427d; 0 HIGH, 10 MEDIUM, 7 INFO); Spec-Entscheide 6b1d7a28 (`SPEC-454` Nr. 1, 3, 5, 12;
`SPEC-429` Nr. 1, 6, 9, 11; `SPEC-455` Nr. 1, 3, 7) und 798d2795 (Träger `slice-153`); Einarbeitung 2a389529 und Stempel
6783276b, 4b4efe91.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w1; Bau, Review und Verifikation sind Subagenten
derselben Maschine — gleiche Maschine, anderer Kontext · eigener Wegwerf-Worktree `../open-iam-ver139` auf `4b4efe91`,
Mutationen in einer Kopie davon unter `../open-iam-mut139`, nie in `/Development/open-iam`.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04 (Lauf; der Dateiname trägt das Datum des Auftrags)

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-139`, `SPEC-454`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-139 (§1 bis §8); slice-153 (Träger von `MSG-CT-15` und den Szenarien der Driving Ports), die Zeile
  `wave-004-kern` der Roadmap (Träger der Abweichungen von `Process.kt`), `wave-006-adapter` (Träger der Adapter)
- [`ADR-0021`](../plan/adr/0021-workflow-engine.md),
  [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) (`Proposed`),
  [`ADR-0058`](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md),
  [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `SPEC-454`, `SPEC-429`, `SPEC-455`, `SPEC-491`, `SPEC-457`, `SPEC-401` Nr. 3, `SPEC-440` Nr. 6 h), `SPEC-299` Nr. 2,
  `SPEC-081`, `SPEC-131`, `SPEC-166`
- [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [`LH-FA-21`](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [`LH-QA-03`](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz)
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6) und der Reviewer-Skill (Zeile „Kotlin-Zeile über 120 Zeichen“)

**Läufe dieses Verifiers:** `make test` (Exit 0; 40 von 42 Einheiten übernommen, Stichprobe `test-blf-model-jdk25` und
`test-open-iam-domain-jdk25`), `make contract-test` dreimal einzeln (je Status `PASS`, 158 Fälle `PASS`, 0 `FAIL`, 233
bis 235 s) und ein viertes Mal innerhalb von `make gates`, `make architecture-check`, `make architecture-fixtures`,
`make solid-check`, `make stempel-check`, `make docs-check-host` (alle Exit 0) und `make gates` im eigenen Worktree
(Exit 0; der Nachweis liegt dort, nicht im Hauptarbeitsbaum). 25 Mutationen in der Kopie, Ergebnis unten. Nicht
gefahren: die drei Durchstich-Targets (Docker bei anderen), siehe V-1.

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Sechs Ports mit den Typen ihrer Signaturen; `ProcessStarter`, `ProcessCommandHandler`, `StepEvaluation` stimmen überein oder Abweichung benannt | bestätigt | Tabelle „Signaturen“ unten: alle sechs Ports, alle Operationen und Typen gleich der Spezifikation, `log` eingeschlossen; `ProcessAdvance` prüft `delay` (null, 1 ms, negativ, unter 1 ms: `ProcessAdvanceTest`); die Abweichungen (1), (2), (3), (5) in §3 stimmen mit `Process.kt` gegen `SPEC-457` und `SPEC-401` Nr. 3 überein, ihr Träger steht in der Zeile `wave-004-kern` der Roadmap; `ProcessStarter` gleich `SPEC-440` Nr. 6 h) |
| 2 `PRC-CT`, `MSG-CT-01` bis `-14`, `OBS-CT` grün gegen Double, rot gegen Verletzung; `MSG-CT-15` nicht darin | bestätigt, mit V-2 | `contract-test.json` trägt für `process-execution` 6, `messaging` 14, `observability` 4 Fälle, alle `PASS`, kein `teil`; `MSG-CT-15` fehlt im Bericht (Test `der Bericht fuehrt MSG-CT-15 nicht`); `EngineContractViolationTest` fährt 54 Verletzungen (111 Tests, 95,7 s), je Verletzung die rote Menge gleich, jeder Fall von mindestens einer Verletzung gedeckt, jeder Enum-Wert eingespielt; 25 eigene Mutationen unten |
| 3 Ersatz-Doubles `ScriptedStepPort`, `RecordingIntake` | bestätigt | beide in `src/main` von `blf-testing`; Szenarien gegen Umsetzungen stehen nicht darin (§1, §3, Träger `slice-153`) |
| 4 `make gates` grün | bestätigt am eigenen Lauf | `make gates` im Worktree auf `4b4efe91`: Exit 0, `contract-test` 158 Fälle `PASS`, `stempel-check` gültig, Arbeitsbaum danach sauber; der Beleg des Bauers (158 Fälle) deckt sich |
| 5 Review mit Report | bestätigt | Report f647427d (0 HIGH, 10 MEDIUM, 7 INFO); jeder Fund hat einen Ausgang, Tabelle unten |
| 6 Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt, mit V-7 | Der Vertrag steht in `SPEC-454`, `SPEC-429`, `SPEC-455` (6b1d7a28); `harness/README.md` §Sensors und `docs/developer/bauen-und-testen.md` nennen für `make contract-test` weder Port noch Zahl der Fälle, kein Target geändert, `make docs-check-host` Exit 0 |
| 7 bis 10 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“, die Häkchen der DoD sind offen; kein Befund vor der Closure; zu §6 siehe V-3 |

### Signaturen: sechs Ports gegen die Spezifikation

| Port | Spezifikation | Code | Urteil |
|---|---|---|---|
| `ProcessExecution` (Driven) | `wake`, `cancel` je `ProcessExecutionRef` (`SPEC-454` Nr. 1) | `ProcessExecution.kt`: beide Operationen, Ausnahme bei nicht erreichbarer Engine im KDoc | gleich |
| `ProcessStepPort` (Driving) | `advance(execution): ProcessAdvance`; `ProcessAdvance { next, delay? }`, `delay` ab 0, Auflösung 1 ms | `fun interface ProcessStepPort`; `ProcessAdvance(next, delay: Duration?)` mit `require` auf nicht negativ und ganze Millisekunden; `ProcessExecutionRef(tenantId, instanceId, correlationId)` | gleich |
| `ProcessInstanceQueryPort` (Driving) | `get`, `list(context, filter, cursor?, limit?)`; Filter, View mit elf Feldern, Page (`SPEC-491`) | `ProcessQuery.kt`: Operationen, `ProcessInstanceFilter` (drei Felder), `ProcessInstanceView` (elf Felder, `subjectId?`, `nextRunAt?`, `waitUntil?`), `ProcessInstancePage` | gleich |
| `MessagePublisher` (Driven) | `verify(BrokerVerification): VERIFIED \| UNREACHABLE`, `publish(OutboundMessage)`; `OutboundMessage { messageId, tenantId, type, key, headers, body }` | `Messaging.kt`: `BrokerVerdict`, `Durability` (`REQUIRED`, `DEVIATION`), `SubscriptionRequest(name, types)`, `OutboundMessage` mit `UUID`, `TenantId`, `String`, `Map`, `ByteArray` (`SPEC-429` Nr. 1 „Typen“); `MESSAGING_CONFIGURATION_INVALID` im `ErrorCode` | gleich |
| `MessageIntakePort` (Driving) | `receive(subscription, message): ACKNOWLEDGE \| RETRY`; `InboundMessage { type, headers, body }` | `fun interface MessageIntakePort`, `IntakeResult`, `InboundMessage` | gleich |
| `ObservabilityPort` (Driven) | `startSpan`, `count`, `record`, `gauge`, `log`, `currentTraceContext`; `Span { context(), end(result) }`, `Registration.unregister()`, `LogEntry.timestamp` als `Instant` | `Observability.kt`: alle sechs Operationen, `Span`, `Registration` als `fun interface`, `Sample`, `LogEntry`, `TraceContext(traceparent, tracestate?)`, `SpanStart` | gleich |

### „Benannt statt gebaut“ und „Ausdrücklich NICHT“ gegen die DoD

| Gegenstand | Träger | `git grep` auf `main` |
|---|---|---|
| `MSG-CT-15` (Prüfwert-Fall) | `slice-153` | Ziel und DoD von `slice-153` nennen den Fall mit `SPEC-429` Nr. 11 f) und i); `SPEC-429` Nr. 11 i) führt die Nicht-Ausführbarkeit |
| `REG-E2E-018`, `SEC-95`, `E2E-040`, `SEC-93` | `slice-153` | DoD und Tabelle von `slice-153` nennen alle vier |
| `MSG-CT` und `PRC-CT` gegen einen Adapter mit Testumgebung | `wave-006-adapter` | Zeile der Roadmap nennt `blf-messaging-kafka`, `blf-messaging-nats`, `blf-process-temporal`, `blf-observability-otel`; die Fälle stehen dort nicht beim Namen, sie folgen aus `SPEC-299` Nr. 2 |
| Abweichungen von `Process.kt` (`decisionId` statt `trace`, `ProcessDeclarations` ohne `eventTypes`, `activities`, fehlende `ProcessCommands`) | `wave-004-kern` | Zeile `wave-004-kern` der Roadmap trägt „aus `slice-139` weiter offen“ mit den drei Punkten |
| Schreibweg der Ablehnungen über `log` | `slice-063` | unverändert aus dem Plan; keine DoD-Zeile sagt ihn zu |
| Namensbildung `blf_<INSTALLATION_ID>_<Rolle>` | `MSG-E2E-009` (`SPEC-429` Nr. 11 i)) | `MSG-CT-11` prüft allein die unveränderte Verwendung (Test `RENAMES_SUBSCRIPTION` rot) |

Keine DoD-Zeile sagt zu, was §1 ausschließt oder §3 als benannt führt; die Grenzen der Vorgänger-Slices (`slice-134`:
Gerüst, `slice-135`, `slice-138`, `slice-141`) nennen keinen der sechs Ports.

### Aufbau herstellbar, Orakel als Untergrenze

| Fälle | Aufbau (Mittel des Aufrufers) | Orakel | Urteil |
|---|---|---|---|
| `PRC-CT-01` bis `-06` | `ProcessExecutionSubject` (Adapter, `restart`, `setReachable`), Ersatz `ScriptedStepPort`; Wartezeit ≤ 100 ms als Pflicht des Aufrufers (`SPEC-454` Nr. 12 a)) | `PRC-CT-03`: 25 werfende Aufrufe und ein 26., mindestens; `PRC-CT-02`: Abstand mindestens `delay`, drei Teile (`delay`, `wake`, `WAIT` ohne `delay`); `PRC-CT-05` mit der weiteren wartenden Ausführung; nach `DONE` und nach `cancel` Stillstand | gleich `SPEC-454` Nr. 12 a) bis d) |
| `MSG-CT-01` bis `-14` | `MessagingSubject` mit `BrokerFixture`: drei Knoten, verletzende Ziele je Einstellung, Leserecht, Knoten anhalten und entfernen; Backoff ≤ 100 ms | `MANY_RETRIES` gleich 25, Zustellungen als Untergrenze, nur `MSG-CT-03` verlangt ein Ende; `MSG-CT-10` mit Teil-Vermerk bei einem Broker ohne `SPEC-429` Nr. 12 | gleich `SPEC-429` Nr. 11 g) bis i), mit V-2 |
| `OBS-CT-01` bis `-04` | `ObservabilitySubject`: Test-Empfänger, `withCurrentContext`, `export`, `bufferCapacity` | zwei Spans mit verschiedenem `result`, `timestamp` auf die Millisekunde, laufender Kontext, neuer Trace, Momentwert steigt, `read` wirft, `unregister` doppelt | gleich `SPEC-455` Nr. 7, mit V-4, V-5 |

Der Test `jeder Fall besteht gegen einen vertragskonformen Adapter mit doppeltem Aufruf und doppelter Zustellung`
ist grün; er hat Biss (Probe C1 unten).

### Mutationen (25 nachgefahren, alle rot)

Je Mutation ein Double mit der Verletzung, gefahren mit allen Fällen des Ports (ein Gradle-Lauf mit einem Prüfer
über die Liste; Ergebnis je Zeile die roten Fälle):

| Mutation | rote Fälle |
|---|---|
| M1 jede Rolle erhält jeden Typ (`DELIVERS_UNSUBSCRIBED_TYPES`) | `MSG-CT-05` (siehe V-2) |
| M27 Quittung einer Rolle nimmt die Nachricht den anderen (`ACKNOWLEDGE_REMOVES_FOR_ALL_ROLES`) | `MSG-CT-05` |
| M2b Wiederzustellung mit leerem Inhalt (`EMPTIES_BODY_ON_REDELIVERY`) | `MSG-CT-09` |
| M22 `cancel` einer unbekannten Ausführung beendet andere (`CANCEL_UNKNOWN_ENDS_OTHERS`) | `PRC-CT-05` |
| M6 `unregister` ohne Wirkung (`UNREGISTER_KEEPS_READING`) | `OBS-CT-04` |
| M8 `end` überträgt stets `ok` (`END_RESULT_CONSTANT`) | `OBS-CT-01` |
| N1 Aufruf nach 80 % von `delay` | `PRC-CT-02` |
| N2 Ausführung endet nach 25 werfenden Aufrufen (Grenze) | `PRC-CT-03` |
| N3 zweites `cancel` derselben Ausführung wirft | `PRC-CT-05` |
| N4 Neustart verliert allein die wartenden Ausführungen | `PRC-CT-04` |
| N5 Header-Werte in Großschreibung | `MSG-CT-02` bis `-09`, `-11`, `-14` (Folge: die `messageId` ändert sich) |
| N6 Zeilenende am Ende des Inhalts abgeschnitten | `MSG-CT-09` |
| N7 `verify` mit `DEVIATION` prüft das Leserecht nicht | `MSG-CT-10` |
| N8 `verify` meldet verletzendes Ziel als `UNREACHABLE` | `MSG-CT-10`, `-12` |
| N9 Nachricht nach `ACKNOWLEDGE` weiter zugestellt | `MSG-CT-03` |
| N10 Schlüssel auf fünf Zeichen gekürzt | `MSG-CT-08` |
| N11 Abonnement führt allein den ersten Typ | `MSG-CT-05` |
| N12 Verteilung in Millisekunden statt Sekunden | `OBS-CT-01` |
| N13 Stufe `WARN` als `INFO` | `OBS-CT-01` |
| N14 Zeitstempel auf Sekunden abgeschnitten | `OBS-CT-01` |
| N15 Attribute des Momentwerts entfallen | `OBS-CT-01` |
| N16 Attribute des Spans entfallen | `OBS-CT-01` |
| N17 scheiternder `read` meldet 0,0 statt zu entfallen | `OBS-CT-04` |
| N18 Zähler meldet stets 1 | `OBS-CT-01` |
| C1 Orakel auf genaue Zahl (`PRC-CT-03`: 26 Schritte; `MSG-CT-03`: 3 Zustellungen) gegen das Double mit doppeltem Aufruf | rot (`MSG-CT-03` mit 4 Zustellungen); das Double ohne Verdopplung bleibt grün |

Alle Mutationen sind rot und treffen die Fälle, die ihre Zusage prüfen; keine bleibt unentdeckt.

### Review-Funde F-1 bis F-17

| Fund | Stand | Beleg |
|---|---|---|
| F-1 DoD sagt zu, was §3 als benannt führt | behoben | DoD Zeile 2 nimmt `MSG-CT-15` aus, Zeile 3 nennt allein die Ersatz-Doubles und sagt „Szenarien gehören nicht zu diesem Slice“; §3 und DoD stimmen überein |
| F-2 Benannt statt gebaut ohne Träger | Ausgang vorhanden | `slice-153` in `open/` mit Prüfwert-Fall und den vier Szenarien; Roadmap und `wave-002-ports` tragen ihn; `git grep` findet die Kennungen dort |
| F-3 Teil-Vermerk fehlt im Bericht | behoben | `partialWhen` an `MSG-CT-10` (Test `ein Broker ohne Dauerhaftigkeit fuehrt MSG-CT-10 mit Vermerk im Bericht`), `MSG-CT-15` fehlt im Bericht, `SPEC-429` Nr. 11 i) |
| F-4 Abweichung (4) besteht nicht mehr | behoben | §3 führt (1), (2), (3), (5) und sagt, dass (4) entfällt; Träger in der Roadmap |
| F-5 KDoc der Buchstaben | behoben | KDoc des Objekts `MessagingContract` stimmt mit `cases` überein (`MSG-CT-10` zugleich a), `-12` b), `-13` c), `-14` d)) |
| F-6 `MSG-CT-05` belegt weniger als sein KDoc | behoben, mit V-2 | M1 und M27 rot; der Fall prüft jetzt mehr, als `SPEC-429` zusagt |
| F-7 `RelationChanged.v2` und Wiederzustellung | behoben | `MSG-CT-05` versendet `RELATION_TYPE` (`IGNORES_RELATION_TYPE` rot); `MSG-CT-09` prüft jede Zustellung (M2b rot) |
| F-8 Orakel zählen genau | behoben | alle Zahlen Untergrenze (`awaitCount`, `steps + 1`), `settled == later` allein nach `DONE` und `ACKNOWLEDGE`; Doppel-Test grün, C1 rot |
| F-9 Frist gegen Backoff | behoben | 25 Wiederholungen, Backoff ≤ 100 ms als Mittel des Aufrufers (`SPEC-429` Nr. 11 h)), in `MessagingSubject` und `ProcessExecutionContract.run` dokumentiert |
| F-10 Fäden | behoben, mit V-6 | `close` an `MemoryBroker` und `MemoryProcessEngine`; Test `nach einem Lauf bleibt kein Faden eines Testdoubles zurueck` grün in allen vier Läufen |
| F-11 Abweichungen zugeordnet | akzeptiert (INFO) | §3 führt sie mit Träger `wave-004-kern`, (3) als Lesart |
| F-12 bis F-14 Spec-Lücken | behoben | `SPEC-454` Nr. 1 und Nr. 12 a) bis c), `SPEC-429` Nr. 1, Nr. 9, Nr. 11 g) bis i), `SPEC-455` Nr. 1 a) bis c), Nr. 3, Nr. 7 legen `delay`, `WAIT` ohne `delay`, Fehlertyp, Kennungen, 25, Typen und laufenden Kontext fest; Code folgt |
| F-15 drei Verletzungen ohne Fall | behoben | M6, M8, M22 rot (`OBS-CT-04`, `OBS-CT-01`, `PRC-CT-05`) |
| F-16 `Proposed`-ADR | Ausgang vorhanden | [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) steht auf `Proposed`; §6 trägt „weiter offen“ mit Trigger Annahme oder Ablösung |
| F-17 Laufzeit, zeitbasierte Verletzung | akzeptiert (INFO) | §3 nennt „rund anderthalb Minuten“ (gemessen 95,7 s) und begründet die 200 ms von `PUBLISH_BEFORE_STORED`; drei Läufe grün |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Beleg der drei Durchstich-Targets liegt nur als Behauptung vor („Exit 0 auf 2a389529, Vorgänger 4ec5ad10“): Kein Log nennt einen Commit, die einzigen auffindbaren Logs (`durchstich.log`, `durchstich-keycloak.log`, `durchstich-ganzer-weg.log` im Scratchpad der Sitzung, 23:38 bis 23:40 UTC) liegen vor dem Autor-Datum von 2a389529 (23:46:43) und vor dessen Committer-Datum nach dem Rebase (00:11:20) und tragen weder Commit noch Slice. Nicht-Markdown seit 2a389529: keine Datei außerhalb `stempel/` (4b4efe91 ist `origin/main`), der Beleg gälte also für den verifizierten Stand, wenn er auf 2a389529 lief; das ist unbelegt. | `AGENTS.md` §6 „Ein Beleg mit Commit …“; [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Auftrag · „Durchstiche Exit 0 auf Zwischenstand 2a389529“ | ja — drei Läufe mit genanntem Commit auf dem Stand der Closure | Durchstich-Beleg ohne Commit und vor späteren Nicht-Markdown-Änderungen |
| V-2 | MEDIUM | `MSG-CT-05` verlangt, dass ein Typ allein der Rolle `process` nur diese Rolle erreicht (`reached.all { it == process.name }`), und `DELIVERS_UNSUBSCRIBED_TYPES` färbt den Fall rot; `SPEC-429` Nr. 6 lässt zu, dass `receive` einen Typ erhält, den die Rolle nicht verarbeitet (Antwort `ACKNOWLEDGE` ohne Wirkung), und Nr. 11 verlangt „je Rolle jede Nachricht“, nicht den Ausschluss. Ein Adapter, der je Ziel statt je Typ abonniert, erfüllt den Vertrag und wird rot; `SPEC-299` Nr. 2 c): „Ein Fall besteht bei Erfüllung des Vertrags“. Bewertung: kein Fehler im Code, sondern Spec-Lücke zwischen Nr. 5 d) (die Rolle nennt Ereignistypen) und Nr. 6 (der Typ darf ankommen); der Fall fixiert die strengere Lesart. §3 und §6 nennen sie, Träger „Architect“ ohne Artefakt. | `SPEC-429` Nr. 5 d), Nr. 6, Nr. 11; `SPEC-299` Nr. 2 c); [`LH-FA-21`](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `MessagingContract.kt` · „der Typ allein der Rolle process erreicht auch“ | ja — Adapter mit Abonnement je Ziel (`wave-006-adapter`), im Double `DELIVERS_UNSUBSCRIBED_TYPES` | Fall strenger als die Zusage der Spezifikation |
| V-3 | LOW | §6 führt das zweite Risiko mit zwei Ausgängen („eingetreten und geschlossen“ und „Offen bleibt die Lesart von `MSG-CT-05`“); die offene Lesart (V-2) hat keinen eigenen Eintrag mit Träger-Artefakt und Trigger, nur die Rolle „Architect“. Jedes Risiko bekommt genau einen Ausgang. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | `slice-139-prozess-messaging-und-observability-ports.md` · „Offen bleibt die Lesart von `MSG-CT-05`“ | ja — Lesung von §6 | Risiko mit zwei Ausgängen, Träger ohne Artefakt |
| V-4 | LOW | `OBS-CT-01` setzt am `SpanStart` das Attribut `result` (`"result" to "ok"`) und beendet den zweiten Span mit `end("denied")`; `SPEC-131` und `SPEC-455` Nr. 1 a) machen `result` zum Attribut des Spans. Ein Empfänger, der einen aufgezeichneten Span liest (etwa OpenTelemetry), sieht einen Schlüssel mit zwei Werten; das Double hält `attributes` und `result` getrennt und verdeckt es. Ein Adapter nach Vertrag kann den Fall verfehlen. | `SPEC-131`; `SPEC-455` Nr. 1 a), Nr. 7 | `ObservabilityContract.kt` · „private val attributes = mapOf("operation" to "contract", "result" to "ok")“ | ja — Fall gegen `blf-observability-otel` (`wave-006-adapter`) | Fixture-Attribut kollidiert mit dem Ergebnis des Spans |
| V-5 | INFO | Mittel des Aufrufers, die die Fälle brauchen, stehen nicht in den Listen der Spezifikation: `BrokerFixture.setStorageFull`, `setConsumersRunning`, `setReachable`, `stored`, `state`, `leaderNode` (`SPEC-429` Nr. 11 e) nennt drei Knoten, verletzende Ziele, Identität ohne Leserecht und das Anhalten und Entfernen von Knoten) sowie `ObservabilitySubject.export` und `bufferCapacity` (`SPEC-455` Nr. 7 nennt Test-Empfänger und `withCurrentContext`). Gedeckt durch `SPEC-299` Nr. 2 d) („die Mittel“), aber ein Adapter-Autor liest die Menge aus dem Code. | `SPEC-429` Nr. 11 e), `SPEC-455` Nr. 7, `SPEC-299` Nr. 2 d) | `MessagingFixtures.kt` · „interface BrokerFixture“ | nein | Mittel des Aufrufers in der Spezifikation nicht vollständig |
| V-6 | INFO | Zwei Reste auf der Test-Seite: `MemoryBroker.kt` Zeile 114 hat 141 Zeichen (die Grenze gilt für `src/main`, dort keine Zeile über 120); `MemoryObservability` hat kein `close`, und mit `BLOCKS_WHEN_FULL` bleibt der Faden von `OBS-CT-03` (daemon, Takt 5 ms) bis zum Ende der JVM stehen; der Fadentest läuft allein ohne Verletzung. | Reviewer-Skill (Zeile „Kotlin-Zeile über 120 Zeichen“); F-10 | `MemoryBroker.kt` · „if (!reachable) return refuse(EngineDefect.PUBLISH_OK_WHEN_UNREACHABLE“ | ja — Zeilenzählung; Fadenzählung nach `EngineContractViolationTest` | Zeile über der Grenze außerhalb von `src/main` |
| V-7 | INFO | `docs/user/eigenen-adapter-schreiben.md` nennt für `ProcessExecution` „`WAIT` (mit `delay`)“ und sagt nichts zur Festlegung von 6b1d7a28: ein `WAIT` ohne `delay` liest der Adapter als Wartezeit der Engine, nie als „allein nach `wake`“. Der Satz ist nicht falsch, trägt die neue Pflicht aber nicht. | `SPEC-454` Nr. 1; DoD „Doku-Update, falls ein öffentlicher Vertrag berührt ist“ | `eigenen-adapter-schreiben.md` · „folgen Sie `CONTINUE`, `WAIT` (mit `delay`) und `DONE`“ | nein | Doku nennt eine Festlegung der Spezifikation nicht |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-api`: `ProcessExecution.kt`, `ProcessQuery.kt`, `Messaging.kt`, `Observability.kt`, `Errors.kt` gegen `SPEC-454` Nr. 1, `SPEC-491`, `SPEC-429` Nr. 1 und Nr. 9, `SPEC-455` Nr. 1 | geprüft, ohne Befund: Tabelle „Signaturen“ oben |
| `ProcessAdvanceTest` (Grenzen von `delay`) | geprüft, ohne Befund: null, 1 ms, fehlend gültig; negativ und 1,5 ms ungültig |
| `blf-testing` `src/main`: `ProcessExecutionContract.kt`, `EngineContractSupport.kt` (`PRC-CT-01` bis `-06`) | geprüft, ohne Befund gegen `SPEC-454` Nr. 12; Ersatz antwortet nach Nr. 3 a) und b), `WAIT` ohne `delay` sofort fällig |
| `blf-testing` `src/main`: `MessagingContract.kt`, `MessagingFixtures.kt` (`MSG-CT-01` bis `-14`) | geprüft, ohne Befund außer V-2 und V-5; `MSG-CT-10` mit Teil-Vermerk, `MSG-CT-11` prüft allein die Verwendung des Namens |
| `blf-testing` `src/main`: `ObservabilityContract.kt` (`OBS-CT-01` bis `-04`) | geprüft, ohne Befund außer V-4 und V-5 |
| `blf-testing` `src/test`: `EngineContractViolationTest`, `EngineContractsTest`, `MemoryEngineContracts`, die vier Doubles, `ContractGateTest` | geprüft, ohne Befund außer V-6; 54 Enum-Werte, 54 Zeilen, 111 Tests grün, Fadentest grün |
| Flackern: `make contract-test` | geprüft: dreimal einzeln und einmal in `make gates` grün (158 Fälle, 233 bis 235 s); Fäden nach dem Lauf: 0 (`memory-*`) |
| Suppression (`AGENTS.md` §3.2) | geprüft, ohne Befund: kein `@Suppress`, `@SuppressWarnings`, `noqa`, `nolint` in den 20 Kotlin-Dateien von ce6be9a1 und 2a389529; `make solid-check` Exit 0 |
| Zeilen ≤ 120 in `src/main` | geprüft, ohne Befund: keine Zeile über 120 Zeichen in den 11 Dateien unter `src/main` von `blf-api` und `blf-testing`; eine in `src/test` (V-6) |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund: keine KDoc mit Konjunktiv über eine verworfene Alternative oder abwesendem Text; KDoc der Fälle stimmen mit dem Code überein (Prüfung, Gegenstand, Folge); F-5 behoben |
| `AGENTS.md` §4 (Zahlen aus dem Bestand) | geprüft, ohne Befund: keine Target-Zeile und keine Sensor-Beschreibung geändert |
| `stempel/` (`AGENTS.md` §3.8, [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) | geprüft, ohne Befund: `make test` übernimmt 40 von 42 Einheiten, `make stempel-check` Exit 0, der Arbeitsbaum blieb nach `make test` und `make gates` sauber; die Stempel seit 2a389529 ändern allein die Hash-Zeile |
| Belegstand | geprüft: 4b4efe91 ist `origin/main` und Vorfahr aller Belege; Nicht-Markdown zwischen 2a389529 und 4b4efe91 (und zwischen 4a8c4429 und 2a389529 allein die 16 Dateien der Einarbeitung): keine außer `stempel/`; Rest V-1 |
| Entscheidungen: [`ADR-0021`](../plan/adr/0021-workflow-engine.md), [`ADR-0058`](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md), [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) | geprüft, ohne Befund: der Port nennt kein Produkt, `Durability` trägt `REQUIRED` und `DEVIATION`, Prozess-Port gleich `SPEC-454`; `Proposed` benannt (F-16) |
| Mandantenisolation (`ISO-*`) | geprüft, ohne Befund: `SPEC-304` Nr. 1 nennt keinen der sechs Ports unter den mandantengebundenen |

## Summary

Zählung: 0 HIGH, 2 MEDIUM, 2 LOW, 3 INFO; 7 Findings. DoD: 10 Zeilen, 6 bestätigt (2 und 6 mit Hinweis), 4 offen und
erwartet (Closure). Review-Funde: 17, davon 13 behoben, 2 mit Ausgang, 2 akzeptiert (INFO). Mutationen: 25 von 25 rot.

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Durchstich-Beleg ohne Commit und vor späteren Nicht-Markdown-Änderungen ·
Fall strenger als die Zusage der Spezifikation · Risiko mit zwei Ausgängen, Träger ohne Artefakt ·
Fixture-Attribut kollidiert mit dem Ergebnis des Spans · Mittel des Aufrufers in der Spezifikation nicht vollständig ·
Zeile über der Grenze außerhalb von `src/main` · Doku nennt eine Festlegung der Spezifikation nicht

## Verdikt

**Merge-blockierend:** nein für den Stand auf `main`; die sechs Ports stehen nach der Spezifikation, die 24 Fälle
bestehen gegen das Double und werden gegen 54 eingespielte und 18 weitere Verletzungen rot, `make gates` ist im eigenen
Lauf grün. Die **Closure** blockieren V-1 (Beleg der drei Durchstich-Targets mit genanntem Commit auf dem Stand der
Closure, oder der Beleg mit Vorgänger und Dateiliste) und V-2 (Entscheid des Architect zu `SPEC-429` Nr. 5 d) und Nr. 6:
entweder die Spezifikation verlangt, dass der Adapter `receive` allein Typen des Abonnements liefert, oder `MSG-CT-05`
prüft den Ausschluss nicht, und V-3 zieht das Risiko in §6 auf einen Ausgang). V-4 ist ein Nachzug an `OBS-CT-01` oder
`SPEC-455`, V-5 bis V-7 sind INFO.

**Übergabe:** Findings gehen an den Planner (V-1: Beleg; V-2 und V-3: Architect und §6; V-4: Fall und Spezifikation;
V-5: Spezifikation), die Finding-Klassen in die Slice-Closure §7. Diese Verifikation ersetzt weder Review noch
Validierung.
