# Verifikation slice-040: Eigene Regel berechnet ein Attribut; dauerhafte Neuberechnung — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3) und die
Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan.

**Gegenstand:** die Commits mit `slice-040` von `ee62a79` bis `5d869e7` (Welle `wave-010-durchstich`), Code-Stand
`5d869e7`, geprüft auf `origin/main` `93a402d` im Arbeitsbaum `verif-040`. Eine Implementer-Datei liegt nicht vor; die
Behauptung ist die DoD selbst und die Commit-Folge.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w2. Implementer lief auf w3, Review und
Nachschau auf w1.

**Vorbehalt:** Dieser Rechner baut danach `slice-043` auf `slice-040` auf (Skalierungsmessung der Neuberechnung). An
Plan, Code und Review von `slice-040` hat er keinen Anteil.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-040-eigene-regel-weist-rolle-zu.md` (§1, §2, §3 samt „benannt statt
  gebaut“ und den beiden Fortschreibungen, §6)
- Reviews [2026-12-01-slice-040.md](2026-12-01-slice-040.md) und
  [2026-12-01-slice-040-nachschau.md](2026-12-01-slice-040-nachschau.md)
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
  [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation)
- `SPEC-004` (mit j)), `SPEC-041` d) bis h), `SPEC-213`, `SPEC-301` Nr. 6 a), `SPEC-441` Nr. 2 und 3, `SPEC-007`,
  `SPEC-164`, `SPEC-166`, `SPEC-445`, `SPEC-510` bis `SPEC-512`
- Erprobt (Proposed): [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md); Accepted:
  [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md)
- `AGENTS.md` §3

## Urteil

**Liefer-Punkte 1 und 3, `make gates` und das Review sind bestätigt, Liefer-Punkt 2 bis auf einen Halbsatz.** Jede vom
Auftrag genannte Stelle — Deduplizierung, Fencing beim Abschluss, Mandantenfilter, Mandantenzustand je Transaktion
(F-2), zweiter Digest bei `activate` (F-1), Wiederholung bei `CONFLICT` (F-3) — wird unter einer Mutation rot, aus dem
behaupteten Grund. Zwei weitere tragende Stellen halten im Code, aber kein Fall der Suite reagiert auf ihren Bruch:
die Anlage des Auftrags *im Commit* der Mutation (V-2) und das Fencing des Fehlerpfads (V-3); eigene Proben belegen
beide. Der Zwei-Replikat-Fall zeigt weder, dass beide Worker arbeiten, noch eine einzige Übernahme (V-4); die Probe
zeigt beides, und keine doppelte wirksame Änderung entstand in irgendeinem Lauf, auch nicht unter doppelter Übernahme.

Vor der Closure braucht **V-1 (MEDIUM)** einen Ausgang: Die DoD sagt in Punkt 2 „als versionierten Command“ zu, §3
führt genau das seit dem Review als nicht gebaut (F-8). Die übrigen Befunde sind LOW und INFO.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Regelpaket übergeben, nach Form, Typen und Zyklen geprüft und aktiviert; fehlerhaftes Paket abgewiesen, nichts gespeichert; durch Tests belegt | bestätigt | `RulePackageCatalog.kt` `submit` (Lesen, `RuleChecker.check`, erst danach `sequence` und Speichern), `activate` (Zähler gesperrt, unbekannter Stand, zweiter Digest, `sequence`, Prüfung mit den aktiven Ständen anderer Pakete); `RulePackageReaderTest` 7/7, `RuleCheckerTest` 4/4, `RulePackageCatalogTest` 6/6; Durchstich: Zyklus `RULE_CYCLE_DETECTED`, Form `RULE_PACKAGE_REJECTED`, alle vier Katalogtabellen leer, beide Abweisungen in der Kette. Rot-Belege M7a, M7b, M11, M12 |
| Anlage und Änderung legen im Commit der Mutation einen deduplizierbaren Auftrag an; Worker im Prozess schreibt den Wert als versionierten Command mit Glied der Audit-Kette zurück; Änderung eines gelesenen Attributs rechnet neu; Nachweis über `make durchstich` | bestätigt bis auf „als versionierten Command“ (V-1); „im Commit“ allein durch Probe (V-2) | `ObjectComponent.write` ruft `RecalculationScheduler.schedule` mit dem `tx` der Mutation; `findByCause` und `UNIQUE` plus `ON CONFLICT DO NOTHING` in `blf_recalculation_job`; `RecalculationWorker` in `blf-engine` `adapter.driving`; `writeBack` schreibt neue Objektversion, Outbox und Kettenglied `OBJECT_UPDATE` mit `system`/`recalculation` und Stand der Regel, ohne `CommandLedger`. `make durchstich` 16/16, darunter Anlage, Änderung von `email` ohne Auftrag, Änderung von `family_name` mit Neuberechnung, Kette nachgerechnet. Rot-Belege M1, M8a, M8b; M10 nur mit Probe rot |
| Abgebrochener Auftrag nach Ablauf der Lease erneut verarbeitet, ohne doppelte wirksame Änderung, auch mit zwei Workern auf derselben Warteschlange; durch Tests belegt | bestätigt (Testschärfe V-3, V-4) | `claim` per Compare-and-Set auf `leaseVersion`, `due` mit `FOR UPDATE SKIP LOCKED`, `process` sperrt den Auftrag und setzt `COMPLETED` per Compare-and-Set auf die `leaseVersion` der Übernahme. Fälle `RecalculationTest` (zwei Läufer) und `NeuberechnungTest` (zwei Replikate, Lease-Ablauf, verlorene Lease). Rot-Beleg M2; Proben R0 bis R2 und M13 unten |
| `make gates` grün | bestätigt | Exit 0 auf `93a402d`, Tabelle Sensoren |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report (Stand `ee35bb8`) und Nachschau (Stand `5d869e7`) auf w1, Implementer auf w3. Die Nachschau hat Tests und Mutationen nicht nachgefahren; das holt dieser Bericht nach |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt (Rest V-6) | `docs/developer/bauen-und-testen.md` (`ee35bb8`); Spezifikation mit Historie (`1c23f1e`, `ed37348`). `harness/README.md` beschreibt `make durchstich` weiter allein als Anlegen und Ändern einer Identität |
| Closure-Notiz mit Lerneintrag | offen bis Closure | §7 „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | drei `BEO-ALL/*` in §8 gesichtet |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | zwei Risiken mit Ausgang „entfallen“, drei „bei Closure“ |
| Drei Paarungen | offen bis Closure der Welle | — |

## Rot-Belege (bewusstes Brechen)

Jede Mutation vorübergehend, danach mit `git checkout --` zurückgesetzt; `git diff` war danach leer. „Unit“ heißt der
Test-Task des Moduls mit denselben Gradle-Optionen wie `tools/repo/gradle.sh test` (offline, strenge Prüfsummen),
„Durchstich“ heißt `make durchstich`.

| ID | Zusage | Mutation | Sensor | Ergebnis |
|---|---|---|---|---|
| M1 | Deduplizierung des Auftrags | `RecalculationScheduler.kt`: `if (false && existing != null)` | Unit `blf-engine` | Exit 1; 1 rot: „dieselbe Ursache legt keinen zweiten Auftrag an …“ — `expected: <[]> but was: <[RecalculationJob(…)]>` |
| M2 | Fencing beim Abschluss | `RecalculationRunner.kt` Z. 150: `expectedLeaseVersion = current.leaseVersion` statt der Übernahme | Unit `blf-engine`; Durchstich | Unit Exit 1, 1 rot: „wer die Lease verloren hat, schreibt nicht zurueck …“ — `expected: <DISCARDED> but was: <COMPLETED>`; Durchstich Exit 2, derselbe Fall gegen PostgreSQL rot |
| M3 | Fencing im Fehlerpfad | Z. 176 ebenso in `fail` | Unit `blf-engine`; Durchstich | **beide grün** (V-3). Probe: Lease verloren, neuer Halter übernommen, Auswertung scheitert beim alten — mutiert `expected: <DISCARDED> but was: <RETRY>`, unmutiert grün |
| M4a | Mandantenzustand in `process` (F-2) | Z. 134 `if (false && !active(…))` | Unit `blf-engine`; Durchstich | Unit Exit 1, 2 rot, darunter „nach der Sperre des Mandanten … bleibt unveraendert“ — `expected: <RESTING> but was: <COMPLETED>`; Durchstich Exit 2, „nach der Sperre des Mandanten schreibt ein uebernommener Auftrag nicht zurueck“ rot |
| M4b | Mandantenzustand in `fail` (F-2) | Z. 167 ebenso | Unit `blf-engine` | Exit 1; 1 rot: „wird der Mandant waehrend der Verarbeitung gesperrt, laesst auch der Fehlerpfad …“ — `expected: <RESTING> but was: <RETRY>` |
| M5 | Wiederholung bei `CONFLICT` im Läufer (F-3) | Z. 203 `attempt >= 1` | Unit `blf-engine` | Exit 1; 2 rot: „bei CONFLICT laufen Uebernahme und Verarbeitung erneut …“ — `BlfException: PERSISTENCE_UNAVAILABLE`, und „nach TRANSACTION_MAX_ATTEMPTS Konflikten …“ |
| M6 | Wiederholung bei `CONFLICT` im Katalog (F-3) | `RulePackageCatalog.kt` Z. 284 `attempt >= 1` | Unit `blf-catalog` | Exit 1; 1 rot: „bei CONFLICT laeuft die Transaktion erneut …“ — `PERSISTENCE_UNAVAILABLE` |
| M7a | zweiter Digest bei `activate` (F-1) | Z. 144 `if (false && otherDigestActivated(…))` | Unit `blf-catalog` | Exit 1; 1 rot: „ein zweiter Digest derselben Version wird nach der Aktivierung des ersten nicht aktiviert“ — „Expected BlfException to be thrown“ |
| M7b | zweiter Digest bei `submit` | Z. 99 ebenso | Unit `blf-catalog` | Exit 1; 1 rot: „Aktivierung prueft mit den aktiven Staenden anderer Pakete und den Digest“ |
| M8a | Mandantenfilter `due` | `PostgresRecalculationStore.kt` Z. 96 `(tenant_id = ? OR true)` | Durchstich | Exit 2; 1 rot: „Auftraege und Pakete bleiben im Mandanten“ — `expected: <[]> but was: <[RecalculationJob(…)]>` |
| M8b | Mandantenfilter `update` | Z. 81 ebenso | Durchstich | Exit 2; derselbe Fall — `expected: <false> but was: <true>` |
| M9 | `23505` ist `CONFLICT` (F-3) | `PostgresUnitOfWork.kt` Z. 76 ohne `"23505"` | Durchstich; Unit `blf-persistence-postgresql` | Durchstich Exit 2, 1 rot: „zwei gleichzeitige erste Uebergaben in einem neuen Mandanten gelingen beide“ — `PERSISTENCE_UNAVAILABLE`; Unit Exit 1, `PostgresUnitOfWorkTest` rot |
| M10 | Anlage im Commit der Mutation | `PostgresRecalculationStore.insert`: nach `executeUpdate()` `tx.jdbc(tenantId).commit()` | Durchstich mit Probe | **die 16 Fälle der Suite grün** (V-2); allein die Probe rot: Paket aktiv, ein Mitschreibender scheitert nach der Anlage des Auftrags — `obj_identity` `expected: <0> but was: <1>`; unmutiert grün |
| M11 | Zyklusprüfung | `RuleChecker.kt` Z. 66 `false -> return` | Unit `blf-rules`, `blf-catalog` (`--continue`) | Exit 1; `RuleCheckerTest` 2 rot, `RulePackageCatalogTest` 1 rot („ein fehlerhaftes Paket wird abgewiesen …“) |
| M12 | Prüfung mit den aktiven Ständen anderer Pakete | `RulePackageCatalog.kt` Z. 151 ohne die anderen Stände | Unit `blf-catalog` mit Probe | Exit 1; Fall „Aktivierung prueft mit den aktiven Staenden …“ und Probe (Zyklus über zwei Pakete) rot; unmutiert grün |

Alle roten Mutationen werden aus dem behaupteten Grund rot, nicht irgendwie.

**Gegenprobe, die grün bleiben muss — M13 (doppelte Übernahme zulassen):** `due` ohne `FOR UPDATE SKIP LOCKED` und
`claim` übernimmt auch bei gescheitertem Compare-and-Set (`taken.also { … }`). Durchstich Exit 0, alle Fälle grün. Die
Probe R2 zählt dabei 8 verworfene Doppelübernahmen (`replikat0={COMPLETED=18, DISCARDED=6}`,
`replikat1={COMPLETED=22, DISCARDED=2}`), und trotzdem: `attempts` je 1, 80 Zeilen Historie, 40 Kettenglieder des
Zurückschreibens. Keine doppelte wirksame Änderung — `process` prüft unter der Zeilensperre `IN_PROGRESS`, setzt
`COMPLETED` per Compare-and-Set, und ein Zurückschreiben ohne neuen Wert schreibt nichts. Das ist die Zusage der DoD;
es zeigt zugleich, dass `attempts` je 1 keine einzige Übernahme belegt (V-4).

## Zwei Worker, eigene Proben

Probe-Fälle vorübergehend in `NeuberechnungTest` angelegt, mit `make durchstich` gefahren, danach gelöscht.

| Probe | Aufbau | Ergebnis auf `5d869e7` |
|---|---|---|
| R0 | der Fall „zwei Replikate auf einer Datenbank“ wortgleich, aber allein der Worker von Replikat 0 gestartet | grün — jede Zusicherung des Falls hält auch mit einem Worker |
| R1 | zwei Replikate, je ein echter `RecalculationWorker` (1 Faden, 10 ms) über einen zählenden `BackgroundWorkPort`; 40 Identitäten, Gruppe 4; fünf Runden | je Runde `replikat0=20 replikat1=20`; je 40 Zurückschreibungen |
| R2 | zwei Fäden, je `claim` und `process` des eigenen Replikats im Wechsel, Start über Schranke | `replikat0={COMPLETED=20}`, `replikat1={COMPLETED=20}`, kein `DISCARDED`; `attempts` je 1, Historie 80, 40 Kettenglieder |

Beide Worker arbeiten also tatsächlich, die Aufteilung über `SKIP LOCKED` ist hälftig, und keiner verwirft Arbeit. Das
belegen die Proben, nicht der Fall der Suite (V-4).

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | MEDIUM | DoD Punkt 2 sagt zu, der Worker schreibe den Wert „als versionierten Command“ zurück. Gebaut ist ein direktes Zurückschreiben über die Object-Komponente ohne `CommandLedger` und ohne `RecalculateObject.v1`; §3 führt genau das seit dem Review als „benannt statt gebaut“ (F-8). DoD und §3 widersprechen einander; der DoD-Haken wäre bei der Closure falsch. | DoD §2 Punkt 2; [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) („als versionierte Commands“); `SPEC-021`; [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) Nr. 3 | `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` · `writeBack` Z. 180–191, Grenze Z. 55 | DoD-Verletzung: Behauptung im Plan-Dokument, die Code und §3 nicht tragen. Ausgang beim Planner: DoD-Wortlaut als Plan-Änderung anpassen oder bauen |
| V-2 | LOW | „Im Commit der Mutation“ hat keinen Fall. Bricht man die Atomarität (M10), bleiben alle 16 Fälle grün; der Fehlerfall in `DurchstichTest` läuft ohne aktives Paket und legt keinen Auftrag an. Der Code hält (Probe grün). | DoD §2 Punkt 2; `SPEC-026`; [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) | `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/NeuberechnungTest.kt` | Zusage ohne Fall; die Probe aus M10 ist als Fall übernehmbar |
| V-3 | LOW | Das Compare-and-Set des Fehlerpfads auf die `leaseVersion` der Übernahme hat keinen Fall; §3 nennt es als einzige Absicherung von „Abschluss und Fehlerpfad“. M3 bleibt in Unit und Durchstich grün. Ohne es setzt ein Läufer mit verlorener Lease den Auftrag des neuen Halters nach `PENDING` und kostet einen Versuch; eine doppelte Wirkung entsteht nicht. | `SPEC-213` (Zustandsübergänge nur per Compare-and-Set); Plan §3 „Fortgeschrieben nach dem Code“ | `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt` · `fail` Z. 165–183 | Fencing der einen Hälfte geprüft, der anderen nicht; Probe aus M3 ist als Fall übernehmbar |
| V-4 | LOW | Der Fall „zwei Replikate auf einer Datenbank“ belegt weder, dass beide Worker arbeiten (R0: grün mit einem Worker), noch eine einzige Übernahme je Auftrag (M13: grün mit 8 Doppelübernahmen, `attempts` trotzdem je 1). Er belegt das Endergebnis. Die Aussage des Reviews (F-10), der Fall belege „genau einmal“ über `attempts`, trägt damit nicht ganz. | DoD §2 Punkt 3; `SPEC-004` b) und j) | `NeuberechnungTest.kt` · „zwei Replikate auf einer Datenbank“ Z. 189–210 | Fall belegt Ergebnis, nicht Verteilung; ein Zähler je Replikat wie in R1 schlösse es |
| V-5 | LOW | `SPEC-512` legt `RECALCULATION_IDLE_WAIT` auf „mehr als 0“ fest; `RecalculationWorker` prüft nur `threads`. Null lässt den Faden ohne Pause kreisen; ein negativer Wert wirft in `Thread.sleep` eine `IllegalArgumentException` außerhalb des `try`, der Faden endet still, `lastFailure` bleibt leer. | `SPEC-512`, `SPEC-004` j) | `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/adapter/driving/RecalculationWorker.kt` · `init` Z. 148–150, `Thread.sleep` Z. 175 | Wertebereich eines Defaults nicht durchgesetzt |
| V-6 | LOW | `harness/README.md` §Sensors, Werkzeug-Zeile `make durchstich`: Beschreibung „Identität anlegen und ändern“, Bindung [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung). DoD Punkt 2 nennt das Target als Nachweis von [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung); weder Regelpaket noch Neuberechnung stehen in der Zeile. | DoD §2 „Doku-Update“; `AGENTS.md` §3.1 (Zeile in §Sensors) | `harness/README.md` Z. 81 | Index des Targets nicht nachgezogen |
| V-7 | INFO | Plan §3 führt `tools/repo/durchstich.sh` als „update“; das Skript ist unverändert, das Schema kommt über `Basiskomposition.schema()` aus `durchstich.sql`. Keine Wirkung. | Plan §3 Tabelle | `tools/repo/durchstich.sh` | Plan-Zeile ohne Gegenstück im Code |
| V-8 | INFO | Das Negative von [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) („der zuletzt gültige Snapshot bleibt aktiv“) hat für einen Zyklus über zwei Pakete bei der Aktivierung keinen Fall; die Suite prüft denselben Pfad mit zwei Schreibern desselben Attributs. Probe: aktives Paket `a` (`sort_name` aus `display_name`), dann `b` (`display_name` aus `sort_name`) — `RULE_CYCLE_DETECTED`, Tabellen unverändert, `a` bleibt einziger aktiver Stand, Ereignis `REJECTED`; unter M12 rot. | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Negative | `blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalogTest.kt` | Verhalten hält, Fall fehlt |
| V-9 | INFO | Antwort auf F-9 des Reviews: Die Fälle gegen PostgreSQL für Fencing, Mandantenfilter, Mandantensperre und `23505` laufen allein in `make durchstich`, das kein Gate ist. Auf `93a402d` grün, und M2, M4a, M8a, M8b, M9 zeigen, dass sie reagieren. Eine Regression fängt bis zur Aufnahme in die Gate-Kette nur, wer das Target fährt. | `harness/README.md` §Sensors („KEIN Gate“) | `repo.mk` · `durchstich` | Prüfling außerhalb der Gate-Kette (Stand) |
| V-10 | INFO | Die Deduplizierung in der Datenbank (`UNIQUE` plus `ON CONFLICT DO NOTHING`) erreicht auf diesem Weg kein Fall: Eine Ursache `(objectId, version)` entsteht je Objekt nur einmal, weil das Objekt per Compare-and-Set geschrieben wird; geprüft ist die Deduplizierung im Scheduler (M1). Tragend wird sie erst mit wiederholter Zustellung oder Aktivierungsauftrag. | [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 | `PostgresRecalculationStore.kt` · `insert` Z. 52–76 | Hinweis für den Slice mit Messaging-Adapter |
| V-11 | INFO | `make doc-commits` und `make doc-immutable` laufen im `git worktree` nicht (`.git/config: not a directory` bzw. Aufruf ohne Bereich). Kennungen und Immutabilität von Hand geprüft (Entscheidungs-Konformität). | — | `d-check.mk` Z. 57; `harness/mk/doc-gate.mk` Z. 26 | Werkzeuggrenze dieses Arbeitsorts |

Offen aus Review und Nachschau, nicht Gegenstand: F-7 (zwei Auslöse-Maßstäbe) ist Hinweis an den Slice, der die Pfade
baut; N-1 und N-2 sind als Grenze in Code und §3 genannt und bestätigt (N-1: im Durchstich-Fall bleibt der Auftrag
`IN_PROGRESS` mit `attempts` 1).

## Plan gegen Code

| Plan §3 | Code | Stand |
|---|---|---|
| `blf-api`: `RuleCatalogPort` (`submit` mit Bytes, `activate`), `BackgroundWorkPort.runDue`, `RecalculationStore` mit fünf Operationen, `TenantRegistry.list`, `RecordStore` `get`/`update`/`find`, `CatalogView`, `calculated`, `ResourceKind.TENANT`, Fehlercodes, `AuditEventDraft` mit Stand | `Rules.kt`, `Work.kt`, `Persistence.kt` Z. 36–42, 95–108, 176–199, `Catalog.kt`, `Errors.kt` (sechs Codes), `Audit.kt` (beide Felder nur gemeinsam, F-6) | konform; das zweite `RecordStore.find` mit `RecordQuery` kam mit `slice-041` (`4abaab5`) |
| `blf-model`: strenges Lesen, kanonische Form, Digest, Datentypen | `PackageJson.kt`, `RulePackage.kt` | konform (Digest nicht nachgerechnet, siehe Nicht geprüft) |
| `blf-rules`: Typprüfung, `dependencyGraph`, ein Schreiber je Attribut, Zyklen | `RuleChecker.kt` | konform |
| `blf-engine`: Auswertung, Anlage im Commit, `RECALCULATION` mit Übernahme, Zurückschreiben, Abschluss, Worker in `adapter.driving` | `Evaluator.kt`, `RecalculationScheduler.kt`, `RecalculationRunner.kt`, `RuleStands.kt`, `adapter/driving/RecalculationWorker.kt` | konform; Zurückschreiben ohne Command (V-1) |
| `blf-catalog`: `RuleCatalogPort` über `RecordStore` | `RulePackageCatalog.kt` | konform |
| `blf-persistence-postgresql`: `RecalculationStore`, `TenantRegistry.list`, `RecordStore` | `PostgresRecalculationStore.kt`, `PostgresStores.kt` | konform |
| `referenzanwendung/`: `anzeigename.json`, Komposition mit Katalog und Worker, Tabellen in `durchstich.sql`, Fälle | wie geplant; `tools/repo/durchstich.sh` unverändert | konform (V-7) |
| Wahlen: Übernahme gebündelt, Abschluss je Auftrag; 1 Faden, 16 je Übernahme, 1 s, Lease 300 s; Auftrag nur bei gelesenem Attribut; Korrelation `jobId`, Urheber aus `causes`, `system`/`recalculation` | `RecalculationRunner` Z. 105–159, Konstanten Z. 218–225 und `RecalculationWorker` Z. 194–198 (gleich `SPEC-510` bis `512`, `SPEC-164`); `RecalculationScheduler` Z. 28–36; `ObjectComponent.writeBack` Z. 189 | konform |
| Fortgeschrieben nach dem Code: `typeId`; Compare-and-Set als einzige Absicherung; unbekannter Stand `RULE_PACKAGE_INTEGRITY_FAILED`; Form vor der Transaktion; Hash nur mit Stand; Grenze `list`; `close` per Unterbrechung | jeweils im Code; zusätzlich prüfen `process` und `fail` unter der Zeilensperre `IN_PROGRESS` — „einzige“ bezieht sich auf die `leaseVersion` | konform |
| Fortgeschrieben nach dem Review: F-1, F-2, F-3, F-4, F-6 gebaut; F-5, F-8 benannt; F-7 Hinweis | M7a, M4a/M4b, M5/M6/M9 rot; `SPEC-510` bis `512` in Spec und Konstanten; `Audit.kt` `init` | konform |
| „Benannt statt gebaut“ | keines der genannten Teile gebaut (kein `CommandLedger`, kein `RecalculationJobPort`, keine Pfade, keine Unterschriften, kein Aktivierungsauftrag, `REJECT`/`DECIDE`/`REQUEST_ACTION` abgewiesen) | konform; nicht genannt ist der Wertebereich von `RECALCULATION_IDLE_WAIT` (V-5) |

Jede Abweichung, die das Review fand, ist in §3 nachgezogen. Neu ohne Nachzug: V-1 (DoD-Wortlaut) und V-5.

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) (Proposed, erprobt): Aufträge im selben Commit über `UnitOfWork`, lokaler Worker nach dem Commit, Wiederaufnahme offener Aufträge, Deduplizierung über den Aufgabenschlüssel | an den berührten Stellen gehalten: `schedule` im `tx` der Mutation (Probe M10), `due` liefert `PENDING` und abgelaufene `IN_PROGRESS`, Schlüssel `UNIQUE`. Abweichend: Zurückschreiben nicht als `RecalculateObject.v1` (V-1, F-8), `RECALCULATION_ATTEMPTS_EXHAUSTED` an keinem Feld (in §3 benannt) |
| [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) (Proposed, erprobt) Nr. 1 bis 3 | Graph aus den Regeln, Aufgabe je Objekt mit Ursache in neuer Version, Weg ohne Messaging-Adapter im Commit; Pfade, Aktivierung, Nachholen benannt; Nr. 3 „versionierte Commands“ nicht (V-1) |
| [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) | laut §3 nicht erprobt; `submit` nimmt allein die Bytes, Grenze im Code genannt |
| Accepted [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md) | nicht verletzt: Worker in `adapter.driving`, Ports in `blf-api`; `architectureCheck` Exit 0, `aCheckFindings=0` |
| Accepted [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) | nicht verletzt: kein Import aus `io.github.pt9912.openiam.iam` unter `blf/`; die Regel steht im Paket der Referenzanwendung |
| `AGENTS.md` §3.1 gepinnte Werkzeuge | gehalten: kein neues Skript, kein neues Werkzeug; `make environment-check-repo` grün |
| §3.2 Suppression | gehalten: kein `@Suppress`/`@SuppressWarnings` in den Diffs der Slice-Commits |
| §3.3 `git mv` | gehalten: die Moves sind reine `slice-mv`-Commits, die Inhalts-Commits enthalten keinen Rename |
| §3.4 Sicht, Decken-Regel | gehalten: `spec/` geändert allein in `1c23f1e` und `ed37348`, ohne ADR-, Slice- oder Wellen-Kennung; je eine Historie-Zeile |
| §3.5 Accepted-ADRs | gehalten: kein Slice-Commit berührt `docs/plan/adr/` |
| §3.6 Gates | gehalten: keine Schwelle, keine Konfiguration eines Gates geändert |
| §3.7 Kommentare | gehalten in den gelesenen Dateien: Indikativ, Klassen Zusage, Grenze und Kopplung, keine Slice-Nummer als Begründung |
| Kennungen in Commits | gehalten: jeder Commit mit `slice-040` nennt dazu `LH-*` bzw. `ADR-*` (von Hand, V-11) |

## Sensoren

Alle Läufe im Arbeitsbaum `verif-040`. Die Einzel-Task-Läufe nutzt ein Hilfsskript im Scratch-Verzeichnis dieses
Laufs; es setzt dieselben JDKs, dasselbe Gradle-Home und dieselben Optionen wie `tools/repo/gradle.sh test`.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make gates` (Stand `93a402d`, sauber) | 0 | `environment-check: grün — 5/5` und `15/15`; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 349 Datei(en) geprüft, 0 Befund(e)`; `BUILD SUCCESSFUL`, 101 Tasks; `compose-pin-check: 8 Image-Zeile(n) geprueft`; `architecture-check: … aCheckFindings=0 …`, Exit 0. Je JDK: `RecalculationTest` 16/16, `RulePackageCatalogTest` 6/6, `RuleCheckerTest` 4/4, `RulePackageReaderTest` 7/7, `SecurityTest` 7/7, `PostgresUnitOfWorkTest` 1/1 |
| `make durchstich` (sauber) | 0 | `DurchstichTest` `tests="7" failures="0"`, `NeuberechnungTest` `tests="9" failures="0"` |
| Mutationen M1 bis M13 | siehe Tabelle | Tabelle Rot-Belege |
| `make durchstich` mit Proben R0 bis R2 bzw. M10-Probe, unmutiert | 0 | Tabelle Zwei Worker; M10-Probe grün |
| Einzel-Task `blf-engine` bzw. `blf-catalog` mit Proben M3 und M12, unmutiert | 0 | Proben grün |
| `make doc-commits RANGE=fb58f55..5d869e7`, `make doc-immutable` | 2 | V-11 |
| `make docs-check` mit diesem Bericht | 0 | `d-check: 350 Datei(en) geprüft, 0 Befund(e)` |
| `make gates` mit diesem Bericht, Mutationen und Proben zurückgesetzt | 0 | `d-check: 350 Datei(en) geprüft, 0 Befund(e)`; `BUILD SUCCESSFUL`; `compose-pin-check: 8 Image-Zeile(n) geprueft`; `aCheckFindings=0` |

## Nicht geprüft

- Digest und kanonische Form gegen eine unabhängige Rechnung nach `SPEC-464`; geprüft ist allein, dass die Tests von
  `blf-model` grün sind und ein geänderter Inhalt einen anderen Digest ergibt (Fall in `RulePackageCatalogTest`).
- `make durchstich` auf JDK 25; der Durchstich läuft allein auf der Standard-JDK.
- Sperre des Mandanten über die Mandantenverwaltung: Der Durchstich setzt `blf_tenant.state` mit SQL; die
  Sperrreihenfolge von `SPEC-301` Nr. 2 mit dem Läufer ist nicht unter Last gefahren.
- `RecalculationWorker.close` während eines laufenden JDBC-Aufrufs und das Verhalten nach `close` bei einem Faden, der
  in `runDue` hängt.
- Echte Lease-Abläufe mit der Systemuhr; die Fälle stellen die Uhr.
- Zahl und Dauer bei mehr Aufträgen und Mandanten; das misst `slice-043`.
- `make durchstich-keycloak` (Gegenstand von `slice-041`).

## Übergabe

An den Planner: V-1 braucht vor der Closure einen Ausgang — DoD Punkt 2 als Plan-Änderung auf das Gebaute ziehen
oder den Command bauen. V-2 bis V-6 sind LOW; die Proben zu V-2, V-3 und V-4 lassen sich als Fälle übernehmen, V-5 und
V-6 sind je eine Zeile. Die Closure-Pflichten in §2 sind offen bis Closure.

**Nach dem Schreiben dieses Berichts:** `make docs-check` und `make gates` je Exit 0 auf `93a402d` plus diesem
Bericht; Mutationen und Proben zurückgesetzt, `git diff` leer.
