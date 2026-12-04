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

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-14b (Hüllform nach `SPEC-465` Nr. 1 und
2) und R-31 für den Weg des Anhängens auf; der Rest von R-31 — das Ereignis legt mit Definition keine Instanz an — ist
R-31b, `schemaVersion` und `validTo?` sind R-44, beide mit Träger in der Roadmap.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anlage der Instanzen mit Messaging-Adapter (Rolle `process`) — `wave-006-adapter`.
- Die Anlage einer Instanz aus `RoleAssignmentChanged.v1` mit passender Definition — die Regelsprache trägt den
  Auslöser nicht (`SPEC-005` Nr. 5, `SPEC-462` Nr. 2); Träger ist die Zeile `wave-004-kern` der Roadmap, Trigger:
  Start des Slice, der die Regelsprache für Auslöser aus Ereignissen erweitert (`SPEC-005` Nr. 5, `SPEC-462` Nr. 2).
- `validFrom` im flachen Body von `RoleAssignmentChanged.v1` — gebaut mit `slice-055`; hier allein die Hüllform um ihn
  (dritter Liefer-Punkt unten).
- Entscheiden auf dem Stand des Ereignisses — `slice-057`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `EventWriter` ist in `blf-api` deklariert und in `blf-engine` umgesetzt; `ObjectComponent` und `AssignmentGate`
      hängen ihre Ereignisse allein darüber an (`SPEC-440` Nr. 6 h)).
- [ ] Ohne Messaging-Adapter ruft der `EventWriter` in derselben Transaktion `ProcessStarter` mit der Zeile aus der
      Outbox, und `ProcessStarter` bestimmt das auslösende Objekt aus Umschlag und Inhalt (`ObjectChanged.v2` aus
      `aggregateId`, `RoleAssignmentChanged.v1` aus `payload.identityId`, Typ `identity`); Fall je Typ, rot unter
      Mutation; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
      **Gegenstand:** Offen bleibt die Anlage einer Instanz aus `RoleAssignmentChanged.v1` mit passender Definition; das
      Objekt aus Umschlag und Inhalt je Typ, der Aufruf in derselben Transaktion und die drei Durchstiche sind
      bestätigt (Verifikation, Closure §7). Träger des Rests: Zeile `wave-004-kern` der Roadmap, `CO-008` R-31b;
      Trigger: Start des Slice, der die Regelsprache für Auslöser aus Ereignissen erweitert.
- [x] Die Nachricht von `RoleAssignmentChanged.v1` trägt die Hüllform nach `SPEC-465` Nr. 1 und 2: `payload` mit den
      Feldern der Zeile in Nr. 4 (`validFrom` dort statt im flachen Body), `aggregateVersion` als Ganzzahl ab 1 und
      `occurredAt` nach `SPEC-268` (heute `Instant.toString()` neben `validFrom` in dieser Form); Fall mit festem
      Vektor, rot unter Mutation; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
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
| `blf-api` · `Events.kt` | neu | `EventWriter` (`append(tx, tenantId, EventDraft)`) und `EventDraft`: Umschlag und
`payload` eines Ereignisses nach `SPEC-465` Nr. 1 und 4, ohne Bytes |
| `blf-api` · `Process.kt` | update | `ProcessStarter.start(tx, tenantId, entry: OutboxEntry)` mit der Zeile der Outbox;
`TriggerEvent` entfällt in `blf-api` (`SPEC-440` Nr. 6 h)) |
| `blf-engine` · `OutboxEventWriter.kt` | neu | Umsetzung: bildet die Hüllform einmal für alle Schreiber (`SPEC-465` Nr.
1 und 2, `occurredAt` nach `SPEC-268`), ruft `OutboxStore.append`, danach, falls gebunden, `ProcessStarter` mit
derselben Zeile |
| `blf-engine` · `ObjectComponent.kt` | update | hängt `ObjectChanged.v2` allein über `EventWriter` an; Konstruktor
`events` statt `outbox` und `processes`; der Body von `ObjectChanged.v2` entsteht damit in Hüllform (`payload` `typeId`,
`change`; `aggregateId`; `aggregateVersion`) — er war flach |
| `blf-process` · `ProcessKernel.kt`, `EventTrigger.kt` (neu) | update / neu | `start` bestimmt Objekt, `typeId` und
`change` aus Umschlag und `payload` der Zeile: `ObjectChanged.v2` aus `aggregateId` und `payload`,
`RoleAssignmentChanged.v1` aus `payload.identityId` (Typ `identity`); jeder andere Typ hat kein Objekt und legt keine
Instanz an |
| `open-iam-access` · `AssignmentGate.kt` | update | `outbox: OutboxStore` wird `events: EventWriter`;
`RoleAssignmentChanged.v1` als `EventDraft`: `aggregateId` `assignmentId`, `aggregateVersion` Version der Zuweisung,
`payload` `assignmentId`, `identityId`, `roleId`, `state`, `validFrom`; Schlüssel `identityId` |
| `referenzanwendung` · `Basiskomposition.kt` | update | bindet `OutboxEventWriter(outbox, processes)` in
`ObjectComponent` und `AssignmentGate`; der Prozesskern erreicht den Schreiber über einen `ProcessStarter`, der erst
beim Aufruf auf ihn zeigt (Kreis: Kern → Handler → Gate → Schreiber → Kern) |
| Tests | neu / update | `OutboxEventWriterTest` (Hüllform mit festem Vektor, Reihenfolge, gleiche Transaktion und
Zeile, Grenze `aggregateVersion` 0/1), `EventTriggerTest` (Objekt je Typ), `ProcessKernelTest`, `ObjectComponentTest`,
`RecalculationTest`, `AssignmentGateTest` (`EventDraft` je Fall), `ProzessTest` (Nachricht aus PostgreSQL mit festem
Vektor) |

**Gelesen wurden** (nicht geändert): `SPEC-003` (Umschlag), `SPEC-441` Nr. 5 (`OutboxStore.append`),
[ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5, [ADR-0006](../../adr/0006-transaktionale-outbox.md),
`SPEC-005` Nr. 5.

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- Anlage einer Instanz je Ereignistyp **mit Definition** für `RoleAssignmentChanged.v1`: `RulePackageReader` liest
  allein den Auslöser `ObjectChanged.v2` mit `typeId` (KDoc, „Grenze“), und `RuleChecker` prüft `trigger.typeId`
  gegen `schemaRefs`; eine Definition mit diesem Auslöser ist heute `PROCESS_DEFINITION_INVALID`. Der Slice liefert
  für `RoleAssignmentChanged.v1` das Objekt aus der Nachricht (`EventTriggerTest`), nicht die Instanz; Träger ist die
  Zeile `wave-004-kern` der Roadmap.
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
  **Ausgang:** eingetreten und im Slice behoben für den Typfilter (Review F-1, M8 rot) und den Fehlerpfad des
  Schreibers (F-3, M9 rot); für drei Stellen weiter offen, je eine Zeile unten.
- Die Anlage einer Instanz aus `RoleAssignmentChanged.v1` mit passender Definition ist nicht gebaut: `RulePackageReader`
  und `RuleChecker` tragen den Auslöser nicht (§3, „Benannt statt gebaut“); gebaut ist das Objekt aus der Nachricht
  (`EventTriggerTest`) — **Ausgang:** weiter offen; Träger: Zeile `wave-004-kern` der Roadmap (Halbsatz „aus `slice-071`
  weiter offen“, `CO-008` R-31b); Trigger: Start des Slice, der die Regelsprache für Auslöser aus Ereignissen erweitert
  (`SPEC-005` Nr. 5, `SPEC-462` Nr. 2).
- `ProcessKernel.start` verlässt sich auf `subjectId ?: return` für ein Ereignis ohne Objekt; die Mutation, die den
  Guard ersetzt, färbt keinen Fall rot (Verifikation M14, Review F-6/§6): Heute liest der Weg allein Ereignisse mit
  Objekt, die Mutation ist äquivalent — **Ausgang:** weiter offen; Träger: Zeile `wave-004-kern` der Roadmap; Trigger:
  wie bei der Anlage der Instanz (Start des Slice, der die Regelsprache für Auslöser aus Ereignissen erweitert).
- Die Lesart von `change` aus `payload` in `EventTrigger` hat keinen Fall unter Mutation (Verifikation V-4, M17:
`change`
  fest `UPDATED` bleibt grün) — **Ausgang:** weiter offen; Träger: Zeile `wave-004-kern` der Roadmap; Trigger: Start des
  Slice, der eine Definition mit `change` im Auslöser in den Fall nimmt.
- Die Reihenfolge `events.append` vor `recalculation.schedule` in `ObjectComponent` (Review F-6, M13) hat keinen Fall;
der
  Aufruf von `ProcessStarter.start` liest nichts, was die Anlage der Aufträge ändert, und `RecalculationScheduler` ist
  nicht billig zu testen — **Ausgang:** akzeptierte Grenze; Träger bei Eintritt: Zeile `wave-004-kern` der Roadmap;
  Trigger: Start des Slice, der `RecalculationScheduler` testbar macht.
- `typeId` `identity` für `RoleAssignmentChanged.v1` im `EventTrigger` gegen `SPEC-462` Nr. 2 a) und ungetypte
  Ausnahmen von `EventTrigger.of` (Review F-5, F-8) — **Ausgang:** weiter offen; Träger: Zeile `wave-004-kern` der
  Roadmap; Trigger: wie bei der Anlage der Instanz.
- `schemaVersion` von `ObjectChanged.v2` und `validTo?` von `RoleAssignmentChanged.v1` fehlen (§3, `CO-008` R-44) —
  **Ausgang:** weiter offen; Träger: Zeile `wave-003-persistenz` der Roadmap (`slice-145`); Trigger: der Snapshot
  führt eine Version.
- Die Regel „Anhängen an `OutboxStore` allein über `EventWriter`“ (`SPEC-440` Nr. 6 h)) hält kein Wächter (Verifikation
  V-8) — **Ausgang:** akzeptierte Grenze: heute stimmt der Baum (`git grep`), Review und Verifikation lesen die Regel;
  Trigger: ein zweiter Aufrufer von `OutboxStore.append` außerhalb von `OutboxEventWriter`, Persistenz und Test; Träger
  der Regel bei Eintritt: `slice-146` (Reihe der Architektur-Beispiele).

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
gelesen. Der Bau und der Review sind Subagenten der Maschine w3, die Verifikation ein Subagent der Maschine w1, also
eine andere Maschine als der Bauer; die Closure läuft auf w1 und hat die Pflichtläufe selbst gefahren. Kein zweiter
Mensch hat eine Rolle besetzt.

- **Ergebnis:** `EventWriter` und `EventDraft` stehen in `blf-api`, `OutboxEventWriter` in `blf-engine` bildet die
  Hüllform nach `SPEC-465` Nr. 1 und 2 und ruft in derselben Transaktion `ProcessStarter` mit der Zeile der Outbox;
  `ObjectComponent` und `AssignmentGate` hängen allein darüber an; `EventTrigger` bestimmt das Objekt je Typ. Bau
  `a607687b`, `e968814e`, `02ae020c`; Nacharbeit `ba76a979`, `bab31563`, DoD und Ziel auf das Gebaute `767a1ab0`,
  `3ab7beea`. Review [`docs/reviews/2026-12-03-slice-071-review.md`](../../../reviews/2026-12-03-slice-071-review.md):
  0 HIGH, 3 MEDIUM, 1 LOW, 5 INFO. Verifikation
  [`docs/reviews/2026-12-03-slice-071-verifikation.md`](../../../reviews/2026-12-03-slice-071-verifikation.md):
  0 HIGH, 3 MEDIUM, 3 LOW, 2 INFO; siebzehn Mutationen, vierzehn rot, drei überleben (M13, M14, M17, siehe §6).
- **DoD, Stand der Closure:**
  - Zeile 1 (Deklaration, Umsetzung, allein darüber anhängen), Zeile 3 (Hüllform; M1 bis M4, M11, M12, M15 rot):
  gesetzt,
    von der Verifikation bestätigt; die Durchstiche dazu fuhr diese Closure (Beleg unten).
  - Zeile 2: **offen**, `Gegenstand:` dort: Das Objekt je Typ und der Aufruf in derselben Transaktion sind bestätigt
    (M5, M6, M8, M9, M10, M16 rot, drei Durchstiche grün); die Anlage der Instanz aus `RoleAssignmentChanged.v1` mit
    passender Definition ist nicht gebaut und hat ihren Träger in der Zeile `wave-004-kern` der Roadmap.
  - Zeile 4 (`make gates`) und 5 (Review): gesetzt; Zeile 6 (Doku-Update): gesetzt ohne Änderung eines Dokuments außer
    `CO-008` und Roadmap — keine Seite unter `docs/user` oder `docs/developer` nennt den Body von `ObjectChanged.v2`
    (Review, Negativbefund).
  - Zeile 7 bis 10: gesetzt mit dieser Notiz, §6 und dem Register.
- **Beleg der Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 (Verifikation V-6):**
  - Gefahren in dieser Closure im Arbeitsbaum außerhalb des Repos (`git worktree` von `origin/main`), Stand
    `5d7f64f3` auf dem Hauptzweig, Arbeitsbaum sauber vor den Läufen, `docker ps` vor dem Lauf ohne Container:
    `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, je Exit 0, und `make gates`, Exit 0.
  - Der Bauer meldete Exit 0 für alle vier auf `bab31563`; `bab31563` ist Vorfahr von `main`. Seit `bab31563` ändern
    außer Markdown nur `stempel/fixtures-architecture-check`, `tools/repo/architecture-fixtures.sh` und
    `tools/repo/architecture/beispiele/erwartet.txt` (`slice-146`, Architektur-Beispiele); `blf/`, `iam/` und
    `referenzanwendung/` sind unverändert (`git diff --stat bab31563..HEAD`). Die Läufe oben decken den Stand ohne
    Rückgriff auf die Meldung des Bauers.
- **Was hat funktioniert:** Die Mutationsprobe des Reviews und der Verifikation fand fünf Stellen, die hielten, ohne
  dass ein Fall rot wurde (Typfilter, Fehlerpfad des Schreibers, Reihenfolge, Guard, Lesart von `change`); zwei davon
  sind mit Fällen versehen, drei stehen mit Ausgang in §6. Die Verifikation auf einer anderen Maschine las die
  Träger-Angaben des Plans gegen den Ort („Zeile `wave-004-kern`“) und fand sie leer.
- **Was ging anders als geplant:**
  - **Review F-2 und Verifikation V-2:** Die DoD und das Ziel sagten die Anlage der Instanz aus
    `RoleAssignmentChanged.v1` zu, die §3 als nicht gebaut führte; DoD und Ziel stehen jetzt auf dem Gebauten, die
    Closure teilt `CO-008` R-31 in R-31 (aufgelöst) und R-31b (Rest).
  - **Verifikation V-1 und V-3:** Die Träger standen nur im Plan; die Closure trägt sie als Halbsätze in die Zeilen
    `wave-004-kern` (Anlage der Instanz, drei Fälle ohne Mutation, `typeId`, ungetypte Fehlform) und
    `wave-003-persistenz` (`schemaVersion`, `validTo?`) der Roadmap und führt `schemaVersion` und `validTo?` als R-44.
  - **Review F-1, F-3, F-4, F-7:** in der Nacharbeit behoben (M7, M8, M9 rot, keine Zeile über 120 in `src/main`).
    **F-5, F-6, F-8, V-4, V-5, V-8:** Ausgang in §6.
  - **Verifikation V-7 (INFO):** `trigger_occurred_at` aus dem Feld der Zeile ist nach `SPEC-005` Nr. 6 a), `SPEC-462`
    Nr. 6 und `SPEC-465` maßgeblich, nicht der gekürzte Wert des Umschlags; keine Lücke, kein Eintrag.
- **Steering-Loop-Eintrag:** **Gezählt, nicht verkörpert:** Fünf Klassen treffen, alle schon `verkörpert`; gefunden
  haben sie Review und Verifikation, nicht der Bauer: `tragende-stelle-ohne-fall` (Review F-1, F-3, F-6;
  Verifikation V-4), `dod-sagt-ungebautes-zu` (F-2, V-2), `kotlin-zeile-ueber-120-zeichen` (F-4),
  `uebergebener-befund-ohne-traeger` (V-1, V-3: der Plan nannte „Zeile `wave-004-kern`“, ohne dass die Zeile den
  Gegenstand führte) und `beleg-und-gelaufener-stand-getrennt` (V-6). Es wurde nichts verkörpert, deshalb steht kein
  Feld `liegt in`. **Benannte Grenze statt Sensor:** Kein Wächter hält „Anhängen an `OutboxStore` allein über
  `EventWriter`“ (V-8); Review und Verifikation lesen die Regel, Trigger und Träger in §6. **Benannte Abweichungen von
  der Spezifikation, nicht Lücken:** `schemaVersion` (`SPEC-465` Nr. 1) und die Auslöser aus Ereignissen
  (`SPEC-005` Nr. 5, `SPEC-462` Nr. 2) stehen als `CO-008` R-44 und R-31b mit Träger in der Roadmap.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-071.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-1, F-3, F-6, V-4)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (F-2, V-2)
  - `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (F-4)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (V-1, V-3)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-6)
  - Keine Klasse trifft: V-7, V-8 (INFO, eine Grenze mit Trigger); F-5 (Filter folgt dem Code statt der
    Spezifikation) und F-8 (Fehlform ungetypt) fallen unter keine vorhandene Klasse und stehen mit Ausgang in §6, je
    ein Auftreten.
  - Schwelle 3: Alle fünf Klassen tragen den Ausgang `verkörpert`; der Lese-Schritt der Welle-Closure ist nicht
    ausgelöst.
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: Zeile `wave-004-kern` der
  [Roadmap](../in-progress/roadmap.md) (Halbsatz „aus `slice-071` weiter offen“), Zeile `wave-003-persistenz`
  (`schemaVersion`, `validTo?`; `slice-145`).
- **Carveouts:** [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md): R-14b aufgelöst, R-31
  aufgelöst für den Weg des Anhängens mit Rest R-31b, R-44 neu, eine Geschichtszeile.
- **Risiken aus §6:** alle mit Ausgang: eines eingetreten und behoben (Sicherung ohne Fall: Typfilter, Fehlerpfad),
  fünf weiter offen mit Träger und Trigger, zwei als akzeptierte Grenze (Reihenfolge `append`/`schedule`, Regel ohne
  Wächter) mit Trigger.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: keiner angelegt; die Zeilen der
  Roadmap sind Träger. Register: die fünf Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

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
