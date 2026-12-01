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

- [x] Wird eine Identität angelegt, auf die die Regel zutrifft, entsteht im Commit der Anlage eine Instanz; der Worker
      des Kerns führt `EVALUATE_RULE`, `BRANCH` und `ASSIGN_ROLE` aus, und die Zuweisung mit Herkunft `RULE` entsteht
      mit Relation, Audit-Ereignis und Outbox-Eintrag in einer Transaktion, in der auch ein gebundener
      `DesiredStateParticipant` gerufen wird; ein Fehler hinterlässt nichts davon. Nachweis über `make durchstich`
      ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)).
      Beleg: Verifikation, DoD-Tabelle Zeile 1, `ProzessTest` mit Rot-Belegen M1 bis M5 und M3b, Probe P2; die
      Atomarität der Anlage hält die Konstruktion ohne eigenen Fall (V-8, §7).
- [x] Trifft die Regel nach einer Änderung nicht mehr zu, beendet `END_ASSIGNMENT` die Zuweisung mit `REVOKED`. Ein
      doppelt zugestelltes Ereignis legt keine zweite Instanz an, ein wiederholter Schritt wirkt nicht erneut, und nach
      einem Abbruch setzt die Instanz am offenen Schritt fort; durch Tests belegt. Beleg: Verifikation Zeile 2 mit
      Rot-Belegen M6 bis M10 und M7a; Fencing in `held` über `ProcessKernelTest` im Gate (F4a).
- [x] Die Zuweisung einer Rolle mit Genehmigungskennzeichen weist die Schranke mit `ROLE_APPROVAL_REQUIRED` ab,
      auditiert und ohne Zuweisung, und die Instanz endet nach ihren Versuchen in `FAILED`; durch Test belegt. Beleg:
      Verifikation Zeile 3 mit Rot-Belegen M11 bis M13, G2 und G3.
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 auf `037dd0c`); Closure-Lauf mit dieser Notiz (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: Report vom 2026-12-01 auf open-iam-w3 (Stand `b5c7d7b`), Implementer auf open-iam-w1; zu den Korrekturen
      ohne Nachschau siehe §7.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: Zeile `make durchstich` in `harness/README.md`
      mit [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
  **Ausgang:** weiter offen: → `BEO-ALL/auslassung-ohne-benennung` im Register (Begründung in §7).
- Eine Zuweisung bleibt, obwohl ihre Regel nicht mehr zutrifft (spiegelbildlich fehlt eine, obwohl sie zutrifft), wenn
  ein Versuch des Schritts `assign` scheitert oder zwei Replikate die Instanzen zweier Änderungen derselben Identität
  nebeneinander ausführen: Die Instanz der späteren Änderung findet nichts zu beenden und endet, danach weist die
  frühere zu. Jeder Schritt liest den Stand bei seiner Ausführung, und keine Stelle serialisiert die Instanzen je
  auslösendem Objekt. Ohne Fehlversuch und mit einem Worker tritt es nicht ein. Spec-Lücke in `SPEC-462` Nr. 2 c) —
  **Ausgang:** eingetreten (Review F-1); die Folge trägt der dritte Closure-Punkt von `wave-010-durchstich`, Punkt 2
  der übergebenen Liste in §7.
- Eine ausgelassene Prüfung zu auslösenden Personen öffnet eine Umgehung, sobald Principals eine Person haben
  (`BEO-ALL/urheberregeln-oeffnen-ketten`) — **Ausgang:** entfallen (Begründung in §7).
- Eine Handlung des Wegs hat in der Spezifikation keinen Port (`BEO-ALL/zugesagte-handlung-ohne-port`) — **Ausgang:**
  weiter offen: → `BEO-ALL/zugesagte-handlung-ohne-port` im Register (Begründung in §7).
- Der Neuschnitt verliert eine in `slice-040` oder in `wave-010-durchstich` festgehaltene Entscheidung
  (`BEO-ALL/umschnitt-verliert-entschiedenes`) — **Ausgang:** entfallen (Begründung in §7).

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

- **Was hat funktioniert:** Der Weg läuft: Die Anlage einer zutreffenden Identität legt im Commit der Mutation eine
  Instanz an, der Worker des Kerns wertet die Regel `DECIDE` aus, verzweigt und weist die Rolle mit Herkunft `RULE` zu,
  mit Relation, Audit, Outbox und Auftrag der Provisionierung in einer Transaktion; die Änderung beendet sie mit
  `REVOKED`, Wiederholung und Abbruch wirken nicht doppelt, und eine Rolle mit Genehmigungskennzeichen wird fail-closed
  abgewiesen, auditiert mit Identität und Rolle. Die Verifikation machte jede tragende Stelle der Liefer-Punkte unter
  einer eigenen Mutation aus dem behaupteten Grund rot (M1 bis M13, M3b, M7a, G2, G3, F4a, T1, U2); `make durchstich`
  11 von 11, `make durchstich-keycloak` 5 von 5. Kein HIGH in Review und Verifikation. `make docs-check` und
  `make gates` im Closure-Lauf mit dieser Notiz: je Exit 0.
- **Was ging anders als geplant:**
  - Das Risiko aus §6 trat ein, unter einer anderen Bedingung als genannt: Ein einziger Fehlversuch genügt (F-1, gegen
    PostgreSQL reproduziert). Der Code folgt der Spezifikation; die Lücke liegt dort.
  - Die Liste „benannt statt gebaut“ war trotz des Abgleichs Nummer für Nummer vor dem Code unvollständig (F-5 a) bis
    e)), und das Audit der Abweisung nannte keinen Gegenstand (F-2).
  - Drei Sicherungen hielten im Code ohne Fall, der unter ihrem Bruch rot wurde: Herkunftsfilter von `END_ASSIGNMENT`
    (F-3), Fencing in `held` (F-4) und die Genehmigungsprüfung fail-closed (F-6). Die Korrekturen brachten Fälle für
    alle drei; zwei Stellen blieben ohne Fall: `governance` im Hash der Audit-Kette, den erst F-2 einführte (V-1), und
    das Compare-and-Set in `write`, das §3 seit dem Review zur einzigen Sicherung der Übernahme erklärt (V-3).
- **Reviews:** `docs/reviews/2026-12-01-slice-042.md` (Stand `b5c7d7b`), Verifikation
  `docs/reviews/2026-12-01-slice-042-verifikation.md` (Code-Stand `037dd0c`). Beide auf open-iam-w3 in getrennten
  Kontexten, Implementer auf open-iam-w1.
- **Korrekturen nach dem Review ohne Nachschau (`33aa9b9`, `7c8e4ea`, `037dd0c`):** Entschieden: keine Nachschau. Das
  Review fand kein HIGH, und die Welle sieht eine zweite Runde nur bei HIGH vor (`wave-010-durchstich` §1). Die
  Verifikation, ein anderer Kontext als der Implementer, hat jede Korrektur selbst gebrochen: F-2 mit G2 und G3, F-3 mit
  M7 und M7a, F-4 mit F4a, fail-closed mit M11, F-5 gegen §3. Die DoD-Zeile „Review“ stützt sich auf den Report;
  dieselbe Lesart wie bei `slice-040` und `slice-041`.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke. `SPEC-462` Nr. 2 c) lässt jeden Schritt den Stand bei seiner
  Ausführung lesen, und keine Stelle der Spezifikation serialisiert die Instanzen je auslösendem Objekt; nach einem
  Fehlversuch oder mit zwei Replikaten weist eine frühere Instanz zu, nachdem die spätere nichts zu beenden fand, und
  §1 „solange seine Regel zutrifft“ hält nicht (F-1). Daneben fehlt der Spezifikation ein Vertrag für drei Dinge, die
  der Weg braucht: `ProcessStarter` (Anlage der Instanz im Commit der Mutation), `decisionId` im Kontext eines Befehls
  (`SPEC-401` Nr. 3, gebraucht von `SPEC-309` Nr. 4) und der Handelnde im Audit eines Prozessbefehls (der Weg schreibt
  `system`/`process`). Entschieden wird mit dem dritten Closure-Punkt der Welle (Liste unten, Punkte 2 bis 5). Kein
  Zielort und kein Herkunfts-Anker: Verkörpert ist mit diesem Slice nichts (`grundlagen-traceability.md`
  §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-042.md` in `BEO-ALL/tragende-stelle-ohne-fall` ergänzt (F-3, F-4, F-6; V-1, V-3) — 3×, Schwelle
    erreicht; Stand `offen` bis zum Lese-Schritt der Welle. Vorschlag dafür: Erklärt §3 oder eine Korrektur eine Stelle
    zur Sicherung („X hält Y“), nennt §3 den Fall, der unter ihrem Bruch rot wird, oder führt sie in „benannt statt
    gebaut“ als ungeprüft.
  - `evidence/slice-042.md` in `BEO-ALL/auslassung-ohne-benennung` ergänzt (F-5 a) bis e), `governance` ohne
    `transition`; V-2) — 5×, über der Schwelle; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-042.md` in `BEO-ALL/zugesagte-handlung-ohne-port` ergänzt (`ProcessStarter`, Risiko 4) — 4×, über
    der Schwelle; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-042.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (V-1, V-2 aus der Korrektur zu F-2) —
    12×, Stand bleibt `verkörpert`; wie bei `slice-040` und `slice-041`: Die Regel steht im Abschnitt Spec-Review des
    Reviewer-Skills, dieses Auftreten ist ein Code-Slice.
  - `BEO-ALL/plan-tabelle-neben-dem-code/` neu angelegt (V-7) — 1×. Dieselbe Klasse fanden die Verifikationen von
    `slice-040` (V-7) und `slice-041` (V-6); deren Closures haben sie nicht eingetragen, der Beleg nennt sie.
  - Geprüft und nicht zitiert: `BEO-ALL/urheberregeln-oeffnen-ketten` und `BEO-ALL/umschnitt-verliert-entschiedenes` —
    Risiken 3 und 5, beide entfallen. `BEO-ALL/dod-sagt-ungebautes-zu` — die Verifikation bestätigt jeden
    Liefer-Punkt. `BEO-ALL/abweichung-gedeckt-von-proposed-adr` — keine Abweichung stützt sich auf eine der erprobten
    Proposed-ADRs. `BEO-ALL/target-zeile-hinter-dem-inhalt` — die Zeile von `make durchstich` nennt Zuweisen und
    Entziehen. „Prüfling außerhalb der Gate-Kette“ (F-6, V-5) nicht eingetragen: Der Ausgang hat schon einen Trigger
    (unten), ein Register-Eintrag wäre eine zweite Quelle.
  - Über der Schwelle stehen mit diesem Slice neu `tragende-stelle-ohne-fall` (3×), weiter
    `auslassung-ohne-benennung` (5×) und `zugesagte-handlung-ohne-port` (4×), dazu die verkörperte
    `korrektur-erzeugt-neue-luecke` (12×).
- **Folge-Slices:** keine neuen. Mit diesem Slice in `done/` ist der Start-Trigger von `slice-044` erfüllt (`slice-040`,
  `slice-041` und `slice-042` in `done/`); der Übergang ist nicht Teil dieser Closure.
- **Befunde ohne Korrektur im Code, je Ausgang:**
  - F-2, F-3, F-4 und F-5 (MEDIUM) — **geschlossen** mit `33aa9b9` und `7c8e4ea` (oben).
  - F-6 und V-5 (INFO) — **weiter offen:** Mandantentrennung, Genehmigung, Herkunftsfilter und Form des Audits laufen
    allein in `make durchstich`, das kein Gate ist; `open-iam-access` hat keinen Unit-Test. Trigger wie bei `slice-040`
    und `slice-041`: Liegt das Target des ganzen Wegs aus `slice-044` vor, entscheidet der Operator bei der Closure der
    Welle, welches Target in `make gates` kommt.
  - V-1 und V-3 (LOW) — **weiter offen:** → `BEO-ALL/tragende-stelle-ohne-fall`, 3×. Beide Stellen stehen richtig und
    sind in einem Lauf ohne zweites Replikat nicht zu brechen; den Fall bringt mit, wer sie als Nächster ändert —
    Audit-Kette in `wave-003-persistenz`, `blf-process` in `wave-004-kern`.
  - F-8 und V-6 (INFO) — **übergeben** an `slice-044`: Das Risiko steht dort in §6 (Annahmen der Tests aus `slice-041`
    gegen die Schranke). Dazu der Hinweis: Das Double legt die Rolle ohne `approval_required` an, über die Schranke
    wiese sie fail-closed ab.
  - F-9 (INFO) — **bewusst stehen gelassen:** `SPEC-454` Nr. 9 nimmt Code im selben Prozess aus, und die Komposition
    hat keinen Netz-Zugang. Hinweis für die Eröffnung von `wave-002-ports`, die die Ports der Komposition festlegt.
  - V-4 (INFO) — **bewusst stehen gelassen:** Kein Attribut des Wegs ist vom Typ `UUID`; die Prüfung wird mit dem
    ersten solchen Attribut tragend.
  - V-7 (INFO) — **bewusst stehen gelassen:** Plan-Tabelle ohne Wirkung auf den Code; →
    `BEO-ALL/plan-tabelle-neben-dem-code`.
  - V-8 (INFO) — **bewusst stehen gelassen:** Die Instanz fällt mit der Mutation durch die Konstruktion (M3b), belegt
    durch P2.
  - F-1, F-7, V-2 und V-9 gehen mit der Liste unten.
  - Bei dieser Closure von Hand geprüft: jeder der zehn Commits `a6da646` bis `f69a26a` mit `slice-042:` nennt eine
    `LH-*`- oder `ADR-*`-Kennung, keine `SPEC-*`.
- **Offene Abweichungen zwischen Spezifikation und Code — hier nicht entschieden, übergeben an den Closure-Trigger
  von `wave-010-durchstich` (§3, dritter Punkt):**
  1. Die Liste „Benannt statt gebaut, Nummer für Nummer“ in §3 samt „Nach dem Review ergänzt“ und „Fortgeschrieben
     nach dem Code“ (darunter `StepEvaluation` ohne `correlationId`).
  2. Spec-Lücke F-1, Risiko 2: Serialisierung der Instanzen je auslösendem Objekt oder eine andere Festlegung zu
     `SPEC-462` Nr. 2 c), `SPEC-401` Nr. 1 und `SPEC-492` Nr. 3 c); zuständig Planner bzw. Architect.
  3. Spec-Lücke `ProcessStarter`: Die Anlage der Instanz im Commit der Mutation (`SPEC-454` Nr. 7) hat keinen Vertrag;
     Kandidat ist `wave-002-ports`.
  4. Spec-Lücke `decisionId` im Kontext eines Befehls (`SPEC-401` Nr. 3 gegen `SPEC-309` Nr. 4).
  5. Spec-Lücke Handelnder im Audit eines Prozessbefehls; der Weg schreibt `system`/`process`.
  6. Speicherform von `governance` in `blf_audit` als Text `Schlüssel=Wert` (V-2): trägt flache Werte, nicht die
     geschachtelten aus `SPEC-314` Nr. 4 b); die Spezifikation legt die Form nicht fest. Kandidat ist
     `wave-003-persistenz`.
- **Risiken aus §6:**
  1. Auslassung in der Liste — **weiter offen:** → `BEO-ALL/auslassung-ohne-benennung`, 5×. Eingetreten mit F-5 a) bis
     e); alle stehen seit `7c8e4ea` in §3, die Gegenprobe der Verifikation fand darüber hinaus allein V-2.
  2. Zuweisung bleibt trotz nicht mehr zutreffender Regel — **eingetreten** (F-1); die Folge ist Punkt 2 der Liste oben.
     Eine Kennung für einen Folge-Slice vergibt diese Closure nicht: Ob Spezifikation, Folge-ADR oder Carveout, legt der
     Closure-Trigger der Welle fest.
  3. Ausgelassene Prüfung zu auslösenden Personen — **entfallen:** Auf dem Weg hat kein Principal eine Person
     (`SPEC-346`, `SPEC-348` nicht gebaut), die Umgehung kann mit diesem Code nicht entstehen. Die Prüfungen nach
     `SPEC-309` Nr. 3 h), `SPEC-386` und `SPEC-404` stehen in „benannt statt gebaut“ und gehen mit Punkt 1 der Liste;
     Personen und die vollständige Schranke baut `wave-005-iam` zusammen (§1).
  4. Handlung ohne Port — **weiter offen:** → `BEO-ALL/zugesagte-handlung-ohne-port`, 4×. Eingetreten mit
     `ProcessStarter`; entschieden wird mit Punkt 3 der Liste.
  5. Der Neuschnitt verliert eine Entscheidung — **entfallen:** Jede Festlegung aus `slice-040` und
     `wave-010-durchstich` §6 hat einen Träger: der dünne Prozess (allein `ObjectChanged.v2`, `EVALUATE_RULE`, `BRANCH`,
     `APPLY_COMMAND` mit `ASSIGN_ROLE` und `END_ASSIGNMENT`), die Instanz im Commit der Mutation ohne Adapter und Broker
     (M3, M3b), `DECIDE` auf einem gespeicherten Attribut. Die Verifikation fand im Abgleich von Plan und Code nichts
     Gebautes ohne Plan außer den Modulen aus V-7.
- **Drei Paarungen:** prüft die Closure der Welle.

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
