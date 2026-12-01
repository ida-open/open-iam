# Slice slice-042: Ein Prozess der Anwendung weist die Rolle zu und entzieht sie

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) (Scope),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md)

**Berührte Spec-Stellen:** `SPEC-005` · `SPEC-124` · `SPEC-309` · `SPEC-401` · `SPEC-454` · `SPEC-457` · `SPEC-462` ·
`SPEC-492`

**Verantwortlich:** open-iam-w1 (Agent), Zweig `slice-042`

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess aus dem Regelpaket der Referenzanwendung weist einer Identität über die Zuweisungsschranke eine
Rolle zu, solange seine Regel zutrifft, und beendet die Zuweisung, sobald sie nicht mehr zutrifft.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Regelpaket laden, berechnete Attribute und Neuberechnung — `slice-040`; dieser Slice setzt auf dessen Paket und
  Auswertung auf.
- Provisionierung der Rolle — `slice-041`. Die Schranke meldet jede Änderung über `DesiredStateParticipant`
  (`SPEC-451` Nr. 6); dessen Umsetzung entsteht dort.
- Direkte Zuweisung und direkter Entzug (`role.assign`, `role.revoke`, `SPEC-309` Nr. 4 und 5) — `wave-005-iam`. Der
  Weg der Welle weist allein über die Regel zu; `open-iam-access` entsteht hier nur im Umfang dieses Wegs, und kein
  anderer Slice der Welle baut daran.
- Vorlage und Freigabe der Rolle durch eine zweite Person
  ([LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f), `SPEC-308`) —
  `wave-005-iam`. Sie verlangt drei Personen mit zugeordneter Identität, und die Zuordnung der Principals (`SPEC-346`)
  baut der Durchstich nicht; die Referenzanwendung legt die Rolle als Datensatz an (benannte Grenze, §3).
- Zugriffsanfragen und Genehmigung (`REQUEST_ASSIGNMENT`, `SPEC-310`) und Funktionstrennung (`SPEC-311`) —
  `wave-005-iam`; die Rolle des Wegs braucht keine Genehmigung, und das Paket führt keine `segregationRules`.
- Weitere Step-Typen (`WAIT_FOR_EVENT`, `WAIT_FOR_TIMER`, `EMIT_EVENT`, `INVOKE_ACTIVITY`), `processAborts` und das
  Festhalten erwarteter Ereignisse (`SPEC-462` Nr. 6) — `wave-004-kern`; der Weg wartet auf nichts und ruft keine
  Activity.
- Prozess-Adapter und Messaging-Broker — `wave-006-adapter`. Ohne beide legt das Framework die Instanz im Commit der
  Mutation an und führt sie mit dem eigenen Worker aus (`SPEC-454` Nr. 7, `SPEC-492` Nr. 3).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Wird eine Identität angelegt, auf die die Regel zutrifft, entsteht im Commit der Anlage eine Instanz; der Worker
      des Kerns führt `EVALUATE_RULE`, `BRANCH` und `ASSIGN_ROLE` aus, und die Zuweisung mit Herkunft `RULE` entsteht
      mit Relation, Audit-Ereignis und Outbox-Eintrag in einer Transaktion, in der auch ein gebundener
      `DesiredStateParticipant` gerufen wird; ein Fehler hinterlässt nichts davon. Nachweis über `make durchstich`
      ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)).
- [ ] Trifft die Regel nach einer Änderung nicht mehr zu, beendet `END_ASSIGNMENT` die Zuweisung mit `REVOKED`. Ein
      doppelt zugestelltes Ereignis legt keine zweite Instanz an, ein wiederholter Schritt wirkt nicht erneut, und nach
      einem Abbruch setzt die Instanz am offenen Schritt fort; durch Tests belegt.
- [ ] Die Zuweisung einer Rolle mit Genehmigungskennzeichen weist die Schranke mit `ROLE_APPROVAL_REQUIRED` ab,
      auditiert und ohne Zuweisung, und die Instanz endet nach ihren Versuchen in `FAILED`; durch Test belegt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-process` | neu | Instanz, Schrittausführung und Worker ohne Prozess-Adapter (`SPEC-124`, `SPEC-454` Nr. 7) |
| `blf-api`, `blf-engine` | update | Anlage der Instanz im Commit der Mutation, `StepEvaluation` (`SPEC-457`), `ProcessCommands` (`SPEC-401` Nr. 3) |
| `open-iam-access` | neu | Zuweisung und Zuweisungsschranke im Umfang des Wegs (`SPEC-309`), Befehle `ASSIGN_ROLE` und `END_ASSIGNMENT` |
| Regelpaket der Referenzanwendung | update | Neuer Stand mit Regel `DECIDE` und den beiden Prozessdefinitionen |
| Schema der Referenzanwendung, `tools/repo/durchstich.sh` | update | Instanz und Zuweisung; die Rolle als Datensatz |
| Tests | neu | Zuweisen, Entziehen, Wiederholung und Abweisung nach [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |

Ansatz:

- Die Regel steht ausschließlich deklarativ im Paket; Code des Anwenders läuft nicht im Kern.
- Zwei Definitionen desselben Pakets mit Auslöser `ObjectChanged.v2` auf `identity`: bei `CREATED` Auswerten,
  Verzweigen, `ASSIGN_ROLE`; bei `UPDATED` dazu im anderen Zweig `END_ASSIGNMENT`. Muster ist `SPEC-464`, ergänzt um
  den Entzug; `NO_EFFECT` (`SPEC-401` Nr. 1) macht die Wiederholung beider Befehle wirkungslos.
- Die Regel `DECIDE` liest ein gespeichertes Attribut, kein berechnetes: Ein Schritt liest den Stand bei seiner
  Ausführung (`SPEC-462` Nr. 2 c)), und der berechnete Wert ist dann womöglich noch nicht zurückgeschrieben.
- Die Referenzanwendung legt die Rolle als Datensatz des verwalteten Typs `role` an: Genehmigungskennzeichen nicht
  gesetzt, zulässig die Art `PERSON`, ohne Höchstdauer. Das ist eine benannte Grenze zu
  [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) b) und f), keine Festlegung.
- Benannt statt gebaut, vor dem ersten Code bekannt: Unterschriften des Pakets (`SPEC-041`, `SPEC-463` Nr. 6 und 7),
  wie in `slice-040`; Vorlage und Freigabe der Rolle (`SPEC-308`); die Serialisierung nach `SPEC-309` Nr. 3 a) je
  Identität statt je Person, weil Personen (`SPEC-348`) fehlen; Funktionstrennung und Ausnahmen (`SPEC-309` Nr. 3 g)
  und j)); die Prüfung auf auslösende Personen (`SPEC-309` Nr. 3 h)) und auf Vorteile (`SPEC-386`, `SPEC-404`), deren
  Ergebnis auf dem Weg dasselbe wäre, weil kein Principal eine Person hat; `MutationGuard` (`SPEC-366` Nr. 1 a)).
- Der Lauf ergänzt diese Liste in Schritt 4 Nummer für Nummer gegen `SPEC-309` Nr. 3, `SPEC-401` Nr. 2, `SPEC-124` und
  `SPEC-462`, bevor Code entsteht; in `slice-039` war die Liste zweimal unvollständig.
- Erprobt die vorgeschlagenen [ADR-0021](../../adr/0021-workflow-engine.md),
  [ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md) und
  [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md); sie sind keine Vorbedingung.

Plan des Laufs (Schritt 4). Auf `main` liegen das Regelpaket mit Katalog, Auswertung und Neuberechnung aus `slice-040`
und `obj_role`, `rel_role_assignment`, `iam_*` der Provisionierung und `DesiredStateParticipant` aus `slice-041`; der
Lauf legt nichts davon ein zweites Mal an. Was der Weg aufruft, und nichts darüber hinaus:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` | update | `AttributeType.UUID`, `PROCESS_DEFINITION_INVALID`; `Process.kt`: `TriggerEvent` und `ProcessStarter` (Anlage im Commit der Mutation), `StepEvaluation`, `StepRef`, `StepInputs` (`SPEC-457`), `ProcessCommandContext`, `ProcessCommandHandler`, `CommandResult` und `CommandRejected` (`SPEC-401` Nr. 3) |
| `blf-model` | update | Regel `DECIDE` mit `when`, `attr` `$id`, Literal `UUID`, `processes` mit `EVALUATE_RULE`, `BRANCH` und `APPLY_COMMAND` (`SPEC-462`) |
| `blf-rules`, `blf-catalog` | update | Typprüfung von `DECIDE` und der Definitionen; ein Verstoß in einer Definition ist `PROCESS_DEFINITION_INVALID` |
| `blf-engine` | update | `StepEvaluation` über die geladenen Stände; `ObjectComponent` ruft `ProcessStarter` nach der Outbox; der Läufer der Neuberechnung rechnet allein `SET_CALCULATED_ATTRIBUTE` |
| `blf-process` | neu | Anlage der Instanz, `BackgroundWorkPort` für `PROCESS_STEP` mit Lease, Versuchen und Backoff, Worker im Paket `adapter.driving` (`SPEC-124`, `SPEC-454` Nr. 3 und 7) |
| `open-iam-access` | neu | Zuweisungsschranke mit den Handlern `ASSIGN_ROLE` und `END_ASSIGNMENT` (`SPEC-309`, `SPEC-401`) |
| Referenzanwendung: Komposition, Regelpaket `anzeigename` 1.1.0, Schema, Test im Quellsatz `durchstich` | update | Attribut `department`, Rolle als Datensatz mit `approval_required`, Tabellen `iam_role_assignment` und `blf_process_instance` als angehängter Block in `durchstich.sql` |
| `harness/README.md` | update | Bindung von `make durchstich` um [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |

Wahlen dieses Laufs:

- **Eine Transaktion je Schritt.** Wie bei der Neuberechnung übernimmt eine Transaktion die fälligen Instanzen (Lease
  per Compare-and-Set auf `leaseVersion`, `stepAttempts` + 1) und schreibt fest. Je Instanz führt danach eine
  Transaktion den Schritt aus: Auswertung, Befehl samt Zuweisung, Relation, Audit, Outbox und `DesiredStateParticipant`,
  und das Weiterschalten der Instanz per Compare-and-Set auf die eigene `leaseVersion`. Scheitert eines, rollt alles
  zurück; eine eigene Transaktion schreibt dann das Ereignis der Abweisung, zählt den Versuch und setzt das Backoff
  (`SPEC-166`) bzw. `FAILED`.
- **`BRANCH` ohne eigene Transaktion.** Folgt einem Schritt ein `BRANCH`, entscheidet ihn dieselbe Transaktion; er
  braucht so weder Lease noch Versuch (`SPEC-454` Nr. 3 c)).
- **Kennungen:** `instanceId` folgt aus Mandant, `definitionId` und `triggerEventId`, `commandId` aus `instanceId` und
  `stepId` mit Ordnungszahl 0. Die Instanz ist damit je Ereignis eindeutig, auch ohne den Index der Spezifikation.
- **Rolle des Wegs:** eine feste Kennung im Paket; die Durchstich-Tests legen sie je Mandant als Datensatz an.

Benannt statt gebaut, Nummer für Nummer (was nicht genannt ist, ist gebaut):

- `SPEC-309` Nr. 3: a) `assignmentRevision` — die Schranke sperrt die Zeile der Identität, die Eindeutigkeit von
  `live_key` hält Nr. 1 b); b) Lebenszyklus und Dienstidentität, geprüft wird allein, dass die Identität besteht;
  c) `identityKinds`; d) allein über das Attribut `approval_required`, ohne Mehrnutzer- und Service-Account-Rechte
  (Nr. 8); f) Gültigkeit und Höchstdauer (`SPEC-315`): `validFrom` ist jetzt, ohne `validTo`, `SCHEDULED` entsteht
  nicht (Nr. 2, `everActive` wird nicht gelesen); g), h), i) und j). Nr. 5: Prüfung nach `SPEC-386` Nr. 7 b) beim
  Beenden. Nr. 6 und 7, direkte Zuweisung und direkter Entzug.
- `SPEC-401`: Nr. 1 allein `ASSIGN_ROLE` und `END_ASSIGNMENT` ohne `validFrom` und `validTo`; Nr. 2 `MutationGuard`
  (`SPEC-366` Nr. 1 a)), Antrag, Prüfung auf Vorteile (`SPEC-386`, `SPEC-404`) und Selbstausschlüsse; auditiert ist die
  Abweisung der Schranke, nicht ein Fehler der Auswertung. Nr. 3: `execute` nimmt die Transaktion des Schritts (die
  Spezifikation nennt sie nicht), der Kontext trägt `decisionId` (Spezifikationslücke, `SPEC-309` Nr. 4 braucht sie);
  kein `CommandLedger`, eine Wiederholung wirkt über `NO_EFFECT` und die gemeinsame Transaktion nicht erneut;
  `ProcessCommands` und Activities; die Aktivierung prüft die Bindung der Handler nicht (`SPEC-457` Nr. 3 ohne
  Teilnehmer), ein Befehl ohne Handler lässt den Schritt scheitern.
- `SPEC-124`: `awaited`, `waitUntil`, `executionPending`, `traceContext`, `version` (Compare-and-Set allein über
  `leaseVersion`), `ABORTED`; Audit beim Übergang nach `FAILED`; Nachweis nach `SPEC-386` Nr. 9 b).
- `SPEC-462`: Nr. 2 Auslöser allein `ObjectChanged.v2` mit Pflichtangabe `typeId`; Nr. 3 `REQUEST_ACTION` und
  `{ "op": "result" }`; Nr. 5 Activities; Nr. 6 Warten, `ExpectedEvent` und Sperre der `correlationId`;
  `EMIT_EVENT`, `WAIT_FOR_*`, `INVOKE_ACTIVITY`.
- `SPEC-005`: Nr. 2 Eindeutigkeit von `id` über die aktiven Stände; Nr. 3 Serialisierung von Anlage und Aktivierung;
  Nr. 4 `processAborts`; Nr. 5 Menge der Ereignistypen; Nr. 6 Wirkbeginn. Unterschriften (`SPEC-041`, `SPEC-463` Nr. 6
  und 7) wie in `slice-040`; Vorlage und Freigabe der Rolle (`SPEC-308`).
- `SPEC-454`: Nr. 1 und 4 `ProcessExecution`, `ProcessStepPort`, `wake`; Nr. 11 Spalten allein der gebauten Felder,
  Zeitpunkte als Millisekunden seit der Epoche, Indizes allein `(status, next_run_at)` und die Eindeutigkeit. `SPEC-486`
  allein `PROCESS_STEP`. `SPEC-457`: `StepInputs` ohne `DecisionTrace`, `evaluations` im Audit.
- `SPEC-386` Nr. 6: Sperrreihenfolge und Rechtezähler. `TypedValue` führt keine eigene Art für `UUID`: Werte dieses
  Typs stehen als Text in Kleinschreibung.
- Die Serialisierung je Identität statt je Person, weil Personen (`SPEC-348`) fehlen.
- Nach dem Review ergänzt: `CommandRejected` in `blf-api` kennt `SPEC-401` Nr. 3 nicht; sie trägt das Ereignis einer
  Abweisung aus der zurückgerollten Transaktion. Die Felder der Befehle deklariert `blf-model` (`COMMANDS`), nicht
  `ProcessCommandHandler.fields[]` und `ProcessDeclarations` (`SPEC-457`). `RoleAssignmentChanged.v1` führt das
  Pflichtfeld `validFrom` nicht (`SPEC-465` Nr. 4). Die Übernahme liest die fälligen Instanzen ohne `EXCLUSIVE`
  (`SPEC-454` Nr. 11); das Compare-and-Set auf `leaseVersion` hält sie. `END_ASSIGNMENT` sperrt die Zeile der Identität
  nicht (zu `SPEC-309` Nr. 3 a) oben), allein die Zeile der Zuweisung. `governance` im Audit trägt allein
  `identityId`, `roleId` und `assignmentId`, ohne `transition` (`SPEC-314` Nr. 4 b)).

Fortgeschrieben nach dem Code (Schritt 5 → 4):

- Für die Anlage der Instanz im Commit der Mutation nennt die Spezifikation keinen Vertrag; der Weg legt
  `ProcessStarter` mit `TriggerEvent` in `blf-api` an (`BEO-ALL/zugesagte-handlung-ohne-port`). `StepEvaluation` nimmt
  keine `correlationId`, weil der Weg sie nicht liest.
- Handelnder im Audit eines Befehls ist `system`/`process`; die Spezifikation nennt keinen. Gültigkeitsbeginn der
  Zuweisung als Text nach `SPEC-268`, ihre Kennungen als Text.
- Der Läufer der Neuberechnung rechnet aus einem Stand allein die Regeln `SET_CALCULATED_ATTRIBUTE`; ein Stand führt
  jetzt auch Regeln `DECIDE`.

Tests (Belege der DoD):

- DoD 1: im Durchstich (`make durchstich`) Anlage einer zutreffenden Identität mit dem Worker, Zuweisung `RULE` mit
  Relation, Audit, Outbox und Auftrag der Provisionierung über den gebundenen `DesiredStateParticipant`; ein
  scheiternder Teilnehmer hinterlässt nichts davon. Lesen und Abweisen der Definitionen in `blf-model`.
- DoD 2: im Durchstich Änderung, nach der die Regel nicht mehr zutrifft (`REVOKED`); dieselbe Meldung zweimal, ein
  wiederholter Schritt, Fortsetzen nach abgelaufener Lease; Mandantentrennung des Aufrufs.
- DoD 3: im Durchstich Rolle mit `approval_required`: `ROLE_APPROVAL_REQUIRED`, auditiert, ohne Zuweisung, nach den
  Versuchen `FAILED`, über den Fehlerpfad nach dem achten Versuch und über die Übernahme nach einem Abbruch im letzten.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-040` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Prozesskern und Zuweisungsschranke passen nicht in einen Lauf; die Schranke wird dann ein
  eigener Slice davor.
- Zurück nach `open` (aus `in-progress`): Die Zuweisung aus einem Prozess braucht nach der Spezifikation einen Teil,
  den die Welle ausschließt (Prozess-Adapter, Broker, Governance über die Schranke hinaus).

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

- Was der Weg von Schranke und Prozess auslässt, fehlt in der Liste (`BEO-ALL/auslassung-ohne-benennung`) —
  **Ausgang:** bei Closure.
- Eine Zuweisung bleibt, obwohl ihre Regel nicht mehr zutrifft (spiegelbildlich fehlt eine, obwohl sie zutrifft), wenn
  ein Versuch des Schritts `assign` scheitert oder zwei Replikate die Instanzen zweier Änderungen derselben Identität
  nebeneinander ausführen: Die Instanz der späteren Änderung findet nichts zu beenden und endet, danach weist die
  frühere zu. Jeder Schritt liest den Stand bei seiner Ausführung, und keine Stelle serialisiert die Instanzen je
  auslösendem Objekt. Ohne Fehlversuch und mit einem Worker tritt es nicht ein. Spec-Lücke in `SPEC-462` Nr. 2 c) —
  **Ausgang:** eingetreten (Review F-1); Folge entscheidet die Closure.
- Eine ausgelassene Prüfung zu auslösenden Personen öffnet eine Umgehung, sobald Principals eine Person haben
  (`BEO-ALL/urheberregeln-oeffnen-ketten`) — **Ausgang:** bei Closure.
- Eine Handlung des Wegs hat in der Spezifikation keinen Port (`BEO-ALL/zugesagte-handlung-ohne-port`) — **Ausgang:**
  bei Closure.
- Der Neuschnitt verliert eine in `slice-040` oder in `wave-010-durchstich` festgehaltene Entscheidung
  (`BEO-ALL/umschnitt-verliert-entschiedenes`) — **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/auslassung-ohne-benennung` (1×),
`BEO-ALL/urheberregeln-oeffnen-ketten` (2×), `BEO-ALL/zugesagte-handlung-ohne-port` (2×) und
`BEO-ALL/umschnitt-verliert-entschiedenes` (1×), je als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
