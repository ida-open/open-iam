# Slice slice-071: EventWriter für die Ereignisse der Module

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Scope);
[ADR-0021](../../adr/0021-workflow-engine.md),
[ADR-0006](../../adr/0006-transaktionale-outbox.md).

**Berührte Spec-Stellen:** `SPEC-440` · `SPEC-462` · `SPEC-465` · `SPEC-268`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-071`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jedes Modul hängt seine Ereignisse über `EventWriter` an die Outbox (`SPEC-440` Nr. 6 h),
[ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5). Ohne Messaging-Adapter ruft der `EventWriter` in derselben
Transaktion `ProcessStarter` mit der Zeile, wie sie in der Outbox steht, und `ProcessStarter` bestimmt das auslösende
Objekt selbst aus Umschlag und Inhalt, auch bei `RoleAssignmentChanged.v1`. Die Regel gilt allein für das
Anhängen; Lesen, Zustellen und Löschen bleiben bei ihren Nutzern ([ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5
a)). Der Slice gehört zum Umfang von `wave-002-ports`; die Roadmap führt ihn dort.

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-31 und den Rest von R-14 (Hüllform
nach `SPEC-465` Nr. 1 und 2) auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anlage der Instanzen mit Messaging-Adapter (Rolle `process`) — `wave-006-adapter`.
- Die Anlage einer Instanz aus `RoleAssignmentChanged.v1` mit passender Definition — die Regelsprache trägt den
  Auslöser nicht (`SPEC-005` Nr. 5, `SPEC-462` Nr. 2); Träger ist die Zeile `wave-004-kern` der Roadmap, Trigger:
  Start des Slice, der die Regelsprache für Auslöser aus Ereignissen erweitert.
- `validFrom` im flachen Body von `RoleAssignmentChanged.v1` — gebaut mit `slice-055`; hier allein die Hüllform um ihn
  (dritter Liefer-Punkt unten).
- Entscheiden auf dem Stand des Ereignisses — `slice-057`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `EventWriter` ist in `blf-api` deklariert und in `blf-engine` umgesetzt; `ObjectComponent` und `AssignmentGate`
      hängen ihre Ereignisse allein darüber an (`SPEC-440` Nr. 6 h)).
- [ ] Ohne Messaging-Adapter ruft der `EventWriter` in derselben Transaktion `ProcessStarter` mit der Zeile aus der
      Outbox, und `ProcessStarter` bestimmt das auslösende Objekt aus Umschlag und Inhalt (`ObjectChanged.v2` aus
      `aggregateId`, `RoleAssignmentChanged.v1` aus `payload.identityId`, Typ `identity`); Fall je Typ, rot unter
      Mutation; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
- [ ] Die Nachricht von `RoleAssignmentChanged.v1` trägt die Hüllform nach `SPEC-465` Nr. 1 und 2: `payload` mit den
      Feldern der Zeile in Nr. 4 (`validFrom` dort statt im flachen Body), `aggregateVersion` als Ganzzahl ab 1 und
      `occurredAt` nach `SPEC-268` (heute `Instant.toString()` neben `validFrom` in dieser Form); Fall mit festem
      Vektor, rot unter Mutation; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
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
| `blf-api` · `Events.kt` | neu | `EventWriter` (`append(tx, tenantId, EventDraft)`) und `EventDraft`: Umschlag und `payload` eines Ereignisses nach `SPEC-465` Nr. 1 und 4, ohne Bytes |
| `blf-api` · `Process.kt` | update | `ProcessStarter.start(tx, tenantId, entry: OutboxEntry)` mit der Zeile der Outbox; `TriggerEvent` entfällt in `blf-api` (`SPEC-440` Nr. 6 h)) |
| `blf-engine` · `OutboxEventWriter.kt` | neu | Umsetzung: bildet die Hüllform einmal für alle Schreiber (`SPEC-465` Nr. 1 und 2, `occurredAt` nach `SPEC-268`), ruft `OutboxStore.append`, danach, falls gebunden, `ProcessStarter` mit derselben Zeile |
| `blf-engine` · `ObjectComponent.kt` | update | hängt `ObjectChanged.v2` allein über `EventWriter` an; Konstruktor `events` statt `outbox` und `processes`; der Body von `ObjectChanged.v2` entsteht damit in Hüllform (`payload` `typeId`, `change`; `aggregateId`; `aggregateVersion`) — er war flach |
| `blf-process` · `ProcessKernel.kt`, `EventTrigger.kt` (neu) | update / neu | `start` bestimmt Objekt, `typeId` und `change` aus Umschlag und `payload` der Zeile: `ObjectChanged.v2` aus `aggregateId` und `payload`, `RoleAssignmentChanged.v1` aus `payload.identityId` (Typ `identity`); jeder andere Typ hat kein Objekt und legt keine Instanz an |
| `open-iam-access` · `AssignmentGate.kt` | update | `outbox: OutboxStore` wird `events: EventWriter`; `RoleAssignmentChanged.v1` als `EventDraft`: `aggregateId` `assignmentId`, `aggregateVersion` Version der Zuweisung, `payload` `assignmentId`, `identityId`, `roleId`, `state`, `validFrom`; Schlüssel `identityId` |
| `referenzanwendung` · `Basiskomposition.kt` | update | bindet `OutboxEventWriter(outbox, processes)` in `ObjectComponent` und `AssignmentGate`; der Prozesskern erreicht den Schreiber über einen `ProcessStarter`, der erst beim Aufruf auf ihn zeigt (Kreis: Kern → Handler → Gate → Schreiber → Kern) |
| Tests | neu / update | `OutboxEventWriterTest` (Hüllform mit festem Vektor, Reihenfolge, gleiche Transaktion und Zeile, Grenze `aggregateVersion` 0/1), `EventTriggerTest` (Objekt je Typ), `ProcessKernelTest`, `ObjectComponentTest`, `RecalculationTest`, `AssignmentGateTest` (`EventDraft` je Fall), `ProzessTest` (Nachricht aus PostgreSQL mit festem Vektor) |

**Gelesen wurden** (nicht geändert): `SPEC-003` (Umschlag), `SPEC-441` Nr. 5 (`OutboxStore.append`),
[ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5, [ADR-0006](../../adr/0006-transaktionale-outbox.md),
`SPEC-005` Nr. 5.

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- Anlage einer Instanz je Ereignistyp **mit Definition** für `RoleAssignmentChanged.v1`: `RulePackageReader` liest
  allein den Auslöser `ObjectChanged.v2` mit `typeId` (KDoc, „Grenze“), und `RuleChecker` prüft `trigger.typeId`
  gegen `schemaRefs`; eine Definition mit diesem Auslöser ist heute `PROCESS_DEFINITION_INVALID`. Der Slice liefert
  für `RoleAssignmentChanged.v1` das Objekt aus der Nachricht (`EventTriggerTest`), nicht die Instanz — Rückführung
  nach §4, Träger offen (Bericht an den Planner).
- `schemaVersion` in `ObjectChanged.v2` (`SPEC-465` Nr. 1): `SchemaSnapshot` trägt keine Version.
- `validTo` in `RoleAssignmentChanged.v1`: der Weg schreibt keine Gültigkeit (`AssignmentGate`, „Grenze“).
- die Typen von `SPEC-465` Nr. 4, die heute kein Modul schreibt (`RelationChanged.v2` u. a.): ohne Erzeuger kein Fall;
  `EventTrigger` kennt ihr Objekt nicht und legt für sie keine Instanz an.

**Out-of-Scope-Nachtrag zu §1:** Dass `ObjectChanged.v2` in Hüllform entsteht, ist Folge des einen Schreibers für alle
Ereignisse (zwei Formen im `ProcessStarter` wären die Alternative); `ObjectChanged.v2` ist nicht Teil der DoD-Zeile
zur Hüllform und bleibt ohne `schemaVersion`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-002-ports` ist eröffnet und führt diesen Slice in ihrer Slice-Liste,
`slice-055` liegt in `done/`, und `slice-057` liegt nicht in `in-progress/`; alle drei ändern `AssignmentGate.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Test eines Ereignistyps braucht eine Definition, die die
  Regelsprache des Wegs nicht trägt; er geht dann mit dem Slice, der sie baut, `RoleAssignmentChanged.v1` liefert
  dieser Slice trotzdem.
- `in-progress` → `open` (blockiert — Carveout?): Ein anderer Slice der Welle legt `EventWriter` anders fest.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Die Anlage einer Instanz aus `RoleAssignmentChanged.v1` mit passender Definition (zweiter Liefer-Punkt der DoD)
  ist nicht gebaut: `RulePackageReader` und `RuleChecker` tragen den Auslöser nicht (§3, „Benannt statt gebaut“);
  gebaut und gefallen ist das Objekt aus der Nachricht (`EventTriggerTest`) — **Ausgang:** weiter offen; Träger: Zeile
  `wave-004-kern` der Roadmap; Trigger: Start des Slice, der die Regelsprache für Auslöser aus Ereignissen erweitert.
- `ProcessKernel.start` verlässt sich auf `subjectId ?: return` für ein Ereignis ohne Objekt; die Mutation, die den
  Rückgabewert streicht, färbt keinen Fall rot (`ProcessKernelTest`): Heute liest der Weg allein
  `ObjectChanged.v2`, das immer ein Objekt hat; der Typfilter steht nach dem Guard und hält `RoleAssignmentChanged.v1`
  (Objekt `identity`, `change` nicht gesetzt) von einer Definition auf `ObjectChanged.v2` ab (`ProcessKernelTest`) —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
