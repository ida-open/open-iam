# Slice slice-052: Signaturen der Persistenz- und Prozess-Ports nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-446` · `SPEC-441` · `SPEC-402` · `SPEC-401` · `SPEC-457` · `SPEC-253`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-052`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `RecordStore` und `TenantRegistry` in `blf-api` tragen die Signaturen der Spezifikation: ein `find` mit
`index?` (`SPEC-446` Nr. 3 und 3 f)) und `list(tx, state?)` (`SPEC-441` Nr. 3). Der Slice gehört zum Umfang von
`wave-002-ports`; die Welle nimmt ihn bei ihrer Eröffnung auf, bevor sie den Signaturstand der Ports ablegt.

Löst [CO-003](../../carveouts/done/CO-003-signaturen-der-persistenz-ports.md) auf. Befunde: Review von `slice-041` F-6,
Review von `slice-040` F-5; [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-3, R-13,
R-18 und R-27 (Review der Closure von `wave-010-durchstich` F-2); R-12 (`CommandRejected`) trägt
[`slice-135`](../in-progress/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `from`, `after`, `descending` und Seiten von `RecordQuery` und alle übrigen Ports — übriger Umfang von
  `wave-002-ports`; hier allein die zwei Abweichungen, die der Durchstich gebaut hat.
- `SecretValue` mit allen Arten nach `SPEC-095` f) — `slice-056`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `RecordStore` führt ein `find(tx, tenantId, table, query)` mit `RecordQuery.index?`, ohne Angabe gilt der
      Primärschlüssel (`SPEC-446` Nr. 3 f)); Aufrufer und `blf-persistence-postgresql` folgen; Fall je Form.
- [x] `TenantRegistry.list(tx, state?)` nach `SPEC-441` Nr. 3 und 3 e): ohne `state` alle, auch `DELETED`, aufsteigend
      nach `tenantId`; die Worker lassen selbst aus, was sie nicht brauchen; Fall je Form, rot unter Mutation.
- [x] Die übrigen Deklarationen des Wegs folgen der Spezifikation: `CauseSet` mit `origins` und `actors` (`SPEC-402`
      Nr. 1, 2), `StepEvaluation.evaluate` mit `correlationId` und die Felder der
      Befehle aus `ProcessDeclarations` statt `RulePackage.COMMANDS` (`SPEC-457`). Die Typdeklaration der
      Referenzanwendung besteht die Registratur nach `SPEC-253` Nr. 8 c): Erweiterungen von `identity` mit Präfix
      `x_` und ohne Pflichtattribut; `durchstich.sql` und `anzeigename.json` ziehen nach.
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
| `blf-api` (`Persistence.kt`) | update | `RecordStore` führt allein `find(…, query)`; `RecordQuery.index` ist nullbar (ohne Angabe der Primärschlüssel); `TenantRegistry.list(tx, state?)` ohne Voreinstellung, damit jeder Aufrufer die Auswahl nennt |
| `blf-api` (`Causes.kt`, `CauseSetCodec.kt`) | neu | `CauseSet` mit `origins`, `actors`, `unknown` (`SPEC-402` Nr. 1, 2, 5), `CauseOrigin`, `ActorRecord`, `OnlyBy`, `ExemptAt`; die Textform ersetzt die fünf eigenen Formen der Speicher |
| `blf-api` (`Process.kt`, `Errors.kt`) | update | `StepEvaluation.evaluate(…, correlationId)`; `FieldDeclaration`, `CommandDeclaration`, `ProcessDeclarations`; `ProcessCommandHandler.fields`; `ErrorCode.CAUSES_MISSING` |
| `blf-model` (`RulePackage.kt`) | update | `RulePackageReader.read(bytes, declarations)` statt `COMMANDS`; Pflicht und Namen der Felder aus der Deklaration |
| `blf-rules` (`RuleChecker.kt`) | update | der Typ eines Befehlsfelds aus der Deklaration statt fest `UUID` |
| `blf-catalog`, `blf-engine` (`RuleStands`), `blf-process` (`ProcessKernel`) | update | reichen die Deklarationen an Reader und Prüfung; `ProcessKernel` bildet sie aus seinen Handlern und gibt `correlationId` der Instanz an die Auswertung |
| `blf-persistence-postgresql` (`PostgresStores`, `PostgresRecalculationStore`) | update | ein `find`, Primärschlüssel ohne `index`; `list` nach `state?`, geordnet nach den UTF-8-Bytes der Kennung; `CauseSet` in der Textform |
| `blf-engine` (`ObjectComponent`, `RecalculationRunner`), `blf-process` (`ProcessKernel`), `open-iam-provisioning` (`OrderProcessor`, `ProvisioningOrder`), `open-iam-access` (`AssignmentGate`) | update | folgen: `list` mit `ACTIVE` bzw. ohne `state`; `CauseSet` aus `COMMAND` und `ActorRecord`; `AssignmentGate.DECLARATIONS` |
| `referenzanwendung` (`Basiskomposition`, `Freigabe`, `durchstich.sql`, `anzeigename.json`, `anzeigename-1.1.0.json`) | update | die Erweiterungen von `identity` mit Präfix `x_`, ohne Pflichtattribut (`SPEC-253` Nr. 8 c)); die Deklarationen an Katalog und Prüfung |
| Tests der berührten Module | update, neu | `CauseSetTest`, `PersistenzSignaturenTest` (`make durchstich`), Fälle zu Reader, Prüfung, Prozesskern und Neuberechnung; die Testdoubles folgen den Signaturen |

**Ausdrücklich NICHT gebaut** — je Punkt mit Begründung, über §1 hinaus:

- `CommandRejected` (`SPEC-401` Nr. 3): Die Lücke ist in `SPEC-401` Nr. 3 e) geschlossen (Spec-Commit ae3dbc37);
  Träger der Umsetzung ist [`slice-135`](../in-progress/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md),
  CO-008 R-12 verweist dorthin.
- `eventTypes` und `activities` von `ProcessDeclarations`, `validFrom?` und `validTo?` von `ASSIGN_ROLE`
  (`SPEC-401` Nr. 1, `SPEC-457`): Der Weg liest sie nicht.
- `StepInputs.trace` statt `decisionId` (`SPEC-457`): Abweichung, die die DoD nicht nennt.
- `CauseSet`: die Vereinigung (Nr. 1), `unknown` mit `CAUSES_UNKNOWN` und Zähler (Nr. 8), die Zuordnung von Principal
  zu `identityId` und `personId` (`PrincipalIdentity`, `SPEC-348` Nr. 7) und jeder Erzeuger außer `COMMAND` in den
  Aufrufern; der Typ trägt `onlyBy`, `checked` und `exemptAt`, gesetzt wird keines. Die Nachweise `CAU-E2E-nn` und
  `PERS-CT-05`, `PERS-CT-06` gehören zu den Slices der Erzeuger bzw. der Contract-Fixtures.
- `RecordStore.insertIfAbsent`, `delete`, `count`, `eraseTenant`, `tenantId?` und `TenantRegistry.update`: übriger
  Umfang von `wave-002-ports`.
- Die Typregistratur nach `SPEC-253` Nr. 8 (`@ExtendsType`, `TYPE_REGISTRATION_INVALID`) gibt es nicht; die
  Erweiterungen der Referenzanwendung halten ein Test der Deklaration (Präfix, kein Pflichtattribut) und die Fälle des
  Durchstichs.
- Die Spalten von `CauseSet` in den Tabellen sind `text`; der Typ `json` nach `SPEC-446` Nr. 3 c) kommt mit `slice-059`.

**Gelesen wurden:** `SPEC-441` Nr. 2 bis 4, `SPEC-348` Nr. 4, `SPEC-402` Nr. 3, 8, 9, `SPEC-401` Nr. 1 bis 3,
`SPEC-463`, `wave-002-ports`, `CO-003`, `CO-008`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-002-ports` ist eröffnet und führt diesen Slice in ihrer Slice-Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Aufrufer verlangt mehr als die mechanische Folge, etwa
  eine neue Ordnung oder Seiten; das gehört in den Slice der Welle, der `RecordQuery` vervollständigt.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation ändert eine der beiden Signaturen vor dem Start.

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

- Ein Worker verlässt sich auf die heutige Auswahl ohne `DELETED` und übersieht sie beim Umstellen
  (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** entfallen; `ProcessKernel` und `RecalculationRunner` fragen
  `ACTIVE`, `OrderProcessor` ebenfalls (Fall je Worker, rot unter Mutation).
- `ORDER BY convert_to(tenant_id, 'UTF8')` hat keinen Fall, der ihn hält: Unter dem Testimage fällt die Byteordnung
  für ASCII-`TenantId` mit der Ordnung der Datenbank zusammen (Review M-4). — **Ausgang:** weiter offen; Trigger: ein
  Test mit einer PostgreSQL, deren Kollation von der Byteordnung abweicht, oder eine nicht ASCII-konforme `TenantId`.
- `CauseSetCodec.read` weist Alttexte und von Hand veränderte Texte als `CAUSES_MISSING` ab; bestehende Daten werden
  nicht migriert (Review L-5). — **Ausgang:** weiter offen; Trigger: der Slice, der die Spalten auf `json` stellt
  (`slice-059`), trägt die Migration.
- `CauseSet` trägt `onlyBy`, `checked`, `exemptAt`; gesetzt wird keines. Die Vereinigung, `unknown` mit
  `CAUSES_UNKNOWN` und `PrincipalIdentity` (`SPEC-348` Nr. 7) fehlen. — **Ausgang:** weiter offen; Träger: Zeile
  `wave-004-kern` der Roadmap (trägt der Planner ein); Trigger: Start des Slice, der einen Erzeuger außer `COMMAND`
  baut.
- `StepInputs.trace` statt `decisionId`, `eventTypes` und `activities` von `ProcessDeclarations`, `validFrom?` und
  `validTo?` von `ASSIGN_ROLE` (`SPEC-457`, `SPEC-401` Nr. 1) fehlen; der Weg liest sie nicht. — **Ausgang:** weiter
  offen; Träger: Zeile `wave-004-kern` der Roadmap (trägt der Planner ein); Trigger: Start des Slice, der sie liest.
- Die Typregistratur nach `SPEC-253` Nr. 8 fehlt; die Erweiterungen der Referenzanwendung halten ein Test der
  Deklaration und die Fälle des Durchstichs. — **Ausgang:** weiter offen; Träger: `slice-145`; Trigger: Start von
  `slice-145`.
- `CommandRejected` (`SPEC-401` Nr. 3) ist nicht gebaut. — **Ausgang:** eingetreten und übergeben; die Lücke ist in
  `SPEC-401` Nr. 3 e) geschlossen, Träger `slice-135`.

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

Gegenstand: Der Code zu `CommandRejected` (`SPEC-401` Nr. 3) geht an `slice-135`; die Spec-Lücke ist in `SPEC-401`
Nr. 3 e) geschlossen (Spec-Commit ae3dbc37), CO-008 R-12 verweist dorthin.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review, Verifikation und Zweitlesen der Spec-Lücke je in
  frischem Kontext. Die Mutationen der Fälle zu `CauseSet`, Reader, Prüfer, `find`, `list` und Codec sind rot. Die
  drei Durchstich-Targets enden auf `main` (f12a9391) mit Exit 0, `make gates` mit Exit 0.
- **Was ging anders als geplant:** Der Plan (§3) wurde nach dem Code geschrieben, nicht davor (Review L-2).
  `CommandRejected` ließ sich nicht bauen: `SPEC-401` Nr. 3 führte keinen Typ der Abweisung; der Architect schloss die
  Lücke in der Spezifikation, der Code kommt mit `slice-135`. Der Review fand fehlende Adapter-Fälle
  (Outbox, Neuberechnungsauftrag), ein veraltetes KDoc, drei Zeilen über 120 Zeichen,
  einen zu lockeren `CauseSetCodec.read` und `list(tx, null)` im `OrderProcessor`; alles ist behoben. `origin_causes`
  hat keinen Adapter-Fall (nur `AssignmentGate` schreibt die Spalte, kein Code liest sie).
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-052-review.md),
  [Verifikation](../../../reviews/2026-12-03-slice-052-verifikation.md),
  [Zweitlesen der Spec-Lücke](../../../reviews/2026-12-03-spec-401-commandrejected-zweitlesen.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Verlangt die DoD
  einen Typ, den die Spezifikation nicht führt, meldet der Lauf die Lücke vor dem Bau an den Architect; der Plan
  schreibt §3 vor dem Code, nicht danach. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** keine neue Beobachtung; `BEO-ALL/tragende-stelle-ohne-fall` traf
  M-2 und M-4 des Reviews, M-2 ist behoben, M-4 steht in §6.
- **Folge-Slices:** `slice-135` (CommandRejected, R-12), `slice-145` (Typregistratur); die übrigen Punkte stehen mit
  Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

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
