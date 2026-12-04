# Slice slice-135: Persistenz-Ports, Teilstück: `CounterStore`, `AuditChainStore`, `CommandStore`,
  `TenantRegistry.update`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
(Scope); [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-441` · `SPEC-446` · `SPEC-440` · `SPEC-443` · `SPEC-401` · `SPEC-222` · `SPEC-300` ·
`SPEC-279`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-135`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die drei neuen Persistenz-Ports stehen nach `SPEC-441` und `SPEC-446` in `blf-api`: `CounterStore` (Nr. 3),
`AuditChainStore` (Nr. 7) und `CommandStore` (Nr. 8) mit ihren Typen; dazu `TenantRegistry.update`, die deklarierten
Fehlertypen und die Abweisung eines Befehls eines Prozesses als `CommandRejected` nach `SPEC-401` Nr. 3 e)
([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-12). Die Fälle dieser Ports laufen im Gerüst
von `slice-134` gegen Testdoubles. Den Rest der Signaturen der vorhandenen Speicher (`RecordQuery` mit `from`, `after`,
`descending` und Seiten, `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `RecordStore`) tragen die
Folge-Slices `slice-149` bis `slice-151`. Adapter, die auf diesen Stand bauen, kommen mit `wave-003-persistenz`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `from`, `after`, `descending` und Seiten sind nicht in `slice-052` — hier; dort allein `find` mit `index?` und
  `list(tx, state?)`.
- Der Audit-Inhalt `AuditEventDraft` und die Rückgabe der Kette — `slice-055`; dieser Slice nutzt den dort festgelegten
  Stand.
- Die Leser und Schreiber der Kette (`AuditQueryPort`, `AuditVerifier`, `AuditRetention`, `AuditKeyProvider`) —
  `slice-136`.
- Umsetzung durch den PostgreSQL-Adapter, Schemaressourcen und `CommandLedger` im Kern — `wave-003-persistenz`
  (`slice-053`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `CounterStore`, `AuditChainStore` und `CommandStore` stehen mit den Typen der Spezifikation (`CounterKey`,
      `AuditHead`, `AuditRecord`, `AuditCheckpoint`, `CommandKey`, `CommandRecord`) in `blf-api`,
  `TenantRegistry.update`
      und die Fehlertypen `ScopeViolation` und `StoreViolation` stehen; `CommandRejected` trägt `reasonCode` und
  `event?`
      nach `SPEC-401` Nr. 3 e) (`CO-008` R-12). Die Aufrufer in `blf-engine`, `blf-process`, `blf-security`, den
      IAM-Modulen und der Referenzanwendung sind nachgezogen, `make durchstich` grün.
- [x] Die Fälle `PERS-CT-01`, `-02`, `-07`, `-08`, `-11`, `-15` bis `-19` und `ISO-01`, `-03`, `-06` (Kettenkopf) und
      `-07` dieser Ports laufen grün gegen ein vertragskonformes Testdouble und rot gegen eines mit eingespielter
      Verletzung; das Postgres-Schema trägt `locks` von `Tenant`.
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
| `blf-api` (`Persistence.kt`) | update | `CounterStore`, `CommandStore` mit `CounterKey`, `CommandKey`, `CommandRecord`, `CommandCaller`; `TenantRegistry.update` mit `Tenant.locks`; deklarierte Fehlertypen `ScopeViolation` und `StoreViolation` |
| `blf-api` (`Audit.kt`) | update | `AuditChainStore`, `AuditCheckpoint`, `AuditGap` |
| `blf-api` (`Process.kt`) | update | `CommandRejected.event` ist optional (`SPEC-401` Nr. 3 e)); der Prozesskern liest es schon als optional |
| `blf-model` | keine Änderung | Jeder neue Typ steht in einer Signatur der Ports und liegt nach `SPEC-279` Nr. 2 e) in `blf-api`; ein Datensatz ohne Port-Signatur entsteht nicht |
| Implementierer von `TenantRegistry` (`blf-persistence-postgresql`, Testdoubles in `blf-engine`, `blf-process`, `blf-security`, `open-iam-provisioning`) | update | mechanisch, eine Ursache: die neue Operation `update` |
| `blf/testing/blf-testing/src/main` | neu und update | neu: Fälle von `CounterStore`, `AuditChainStore`, `CommandStore`; update: `TenantRegistry` (`update`, `locks`, `ISO-07` mit `SUSPEND`), `UnitOfWork` (`ISO-07`), Orakel des Geltungsraums gegen `ScopeViolation` |
| `blf/testing/blf-testing/src/test` | neu und update | neu: Doubles der drei Ports; update: `Defect`, `MemoryPersistence`, `MemoryContracts`, Katalog der Verletzungen, Beobachter des Geltungsraums aller Doubles |
| `blf-api` (Test `CommandRejectedTest`) | neu | `CommandRejected` ohne und mit `event` |
| `harness/README.md` | update | Zeile von `make contract-test` nennt die Ausnahme „Timeout, den der Fall selbst hält“ (Verifikation V-3); `docs/developer/bauen-und-testen.md` nennt sie seit `slice-134` |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Aufbau des Schnitts (Entscheidung dieses Laufs):** Die DoD hat drei Liefer-Punkte, jeder trägt aber den Umfang
mehrerer Slices (elf Ports, über sechzig Operationen, rund zwanzig Implementierer der Ports in Test und Adapter). Dieser
Lauf baut ein in sich geschlossenes Stück: Liefer-Punkt 1 vollständig, dazu `TenantRegistry.update` und die Fälle der
drei neuen Ports samt `ISO-07`. Den Rest tragen die **Folge-Slices `slice-149` bis `slice-151`** (Kennungen
  `slice-153` bis `slice-159` sind für
Folge-Slices von `slice-135` reserviert).

**Gebaut in diesem Lauf** (je Fall eine Verletzung, die ihn rot färbt):

| Port (`portId`) | Fälle |
|---|---|
| `counter-store` | `PERS-CT-01`, `PERS-CT-02`, `ISO-01`, `ISO-03` |
| `audit-chain-store` | `PERS-CT-01`, `PERS-CT-07`, `ISO-01`, `ISO-03`, `ISO-06` (Kettenkopf) |
| `command-store` | `PERS-CT-01`, `PERS-CT-08`, `ISO-01`, `ISO-03` |
| `tenant-registry` | `PERS-CT-11` (mit `update`, `version`, `locks`), `ISO-07` mit `SUSPEND` |
| `unit-of-work` | `ISO-07` mit `SUSPEND` |
| `audit-log` | `PERS-CT-07` ohne Vermerk (`AuditChainStore` steht) |

**Benannt statt gebaut (die DoD sagt es in dieser Fassung nicht zu; Träger: `slice-149` für `ObjectStore` und
`RelationStore` samt Löschprotokoll, `ISO-04`, `ISO-05`, `ISO-06`, `PERS-CT-04`, `ISO-02` Objekte; `slice-150` für
`OutboxStore` und `RecalculationStore` samt `PERS-CT-05`, `-12` (Rest), `-13`, `ISO-02` und `ISO-06` Aufträge;
`slice-151` für `RecordStore`, die übrigen Felder von `Tenant`, `PERS-CT-09`, `-10`, `-14` ohne `uuid`, `ISO-04` und
`ISO-02` Records):**

- Signaturen von `SPEC-441` Nr. 3 bis Nr. 6 und `SPEC-446` der vorhandenen Speicher: `ObjectStore` (`typeOf`, `delete`,
  `versions`, `page`, `pageByValue`, `removeForms`, Löschprotokoll, `eraseTenant`, `equalityForms`), `RelationStore`
  (`find`, `between`, `byTarget` mit `after`, `eraseTenant`), `OutboxStore` (`unsent`, `unhandled`, `markHandled`,
  `markSent`, `trace`, `purgeSent`, `eraseTenant`, `OutboxPosition`, `OutboxTrace`, `handledAt`, `traceContext`),
  `RecalculationStore` (Aktivierungsaufträge, offene Urheber, Vermerke, `list`, `unattachedCauses`, `countPending`,
  `countQuarantined`, `unfinished`, `completeJob`, `attachJobs`), `RecordStore` (`insertIfAbsent`, `delete`, `count`,
  `from`, `after`, `descending`, `next`, `eraseTenant`, `RecordViolation`) und die übrigen Felder von `Tenant`
  (`since`, `deletionDueAt`, `erasureStartedAt`, `keyDestructionPending`, `recordedDestroyedKeys`).
- Die Fälle, die diese Signaturen verlangen: `PERS-CT-05`, `PERS-CT-12` (Rest), `PERS-CT-13`, `ISO-04`, `ISO-05`,
  `ISO-06` für Löschprotokoll, Aufträge und Outbox (`unsent`), die Teile von `PERS-CT-04`, `-09`, `-10`, `-14`, die
  Spalte „nicht baubar“ von `slice-134` §3 für diese Ports, und `ISO-02` für `RecordStore`/`RecalculationStore` mit den
  neuen Abfragen.
- Der Wert `uuid` und die weiteren Typen von `Value` — `slice-059` (`TypedValue`, `Objects.kt` gehört dort zu einem
  parallelen Lauf); `PERS-CT-14` Teil `uuid` hängt daran.
- Die Folge je Wirkung („zu Gunsten“ bzw. Versuch) beim Abweisen eines Befehls (`SPEC-401` Nr. 3 e) (3)): Sie gehört dem
  Prozesskern (`wave-004-kern`); der Typ trägt `event?`, ob der Befehl zu Gunsten wirkt, trägt er nicht.
- Umsetzung der drei neuen Ports durch den PostgreSQL-Adapter und `CommandLedger` — `wave-003-persistenz`.

**Lücken der Spezifikation, vor dem Bau benannt (nicht erfunden, kein Eingriff in `spec/`); der Architect hat sie
danach geschlossen (Spezifikation `SPEC-441`, `SPEC-446`, `SPEC-443`, `SPEC-222`; Pflichtfälle `PERS-CT-15` bis
`-18`), der Code folgt der Lesart:**

- `SPEC-441` Nr. 2 g) nennt „ein Fehler“, keinen Typ; `ScopeViolation` ist die Wahl der Deklaration in `blf-api`.
- Rückgabewert von `CounterStore.lock` mit `ADVANCE` (Stand vor oder nach der Erhöhung): offen; der Fall liest den Stand
  mit `READ`.
- Typ und Bedeutung von `after` in `AuditChainStore.records` und Ordnung von `checkpoints`: offen; `after` ist die
  `auditId`, die Fälle ordnen `checkpoints` nach `sequence`.
- Der Prüfpunkt der Kette der Installation (`AuditCheckpoint.tenantId`, `SPEC-222` Nr. 2) trägt keinen Mandanten:
  `null`.
- `CommandStore.purge`: ob eine Aufzeichnung von genau `createdUntil` entfernt wird (Gleichheit der Grenze); der Fall
  prüft Aufzeichnungen davor und danach und `limit` auf der Grenze.
- Verhalten von `archive`/`remove` mit unbekannter `throughAuditId` und von `lockHead` nach `remove` der ganzen Kette.

**Gelesen wurden (nicht geändert):** `SPEC-441` Nr. 2 bis Nr. 9, `SPEC-446` Nr. 1 bis Nr. 3, `SPEC-443` Nr. 2 und Nr. 7
bis Nr. 9, `SPEC-222` Nr. 2 und Nr. 5, `SPEC-300` Nr. 3 e) und Nr. 4, `SPEC-301` Nr. 1, `SPEC-304` Nr. 1, `SPEC-279`
Nr. 2 e), `SPEC-401` Nr. 3 e) samt Zweitlesen (`docs/reviews/2026-12-03-spec-401-commandrejected-zweitlesen.md`),
`SPEC-446` Nr. 5. Der Diff ändert keine Stelle der Spezifikation.

- Bekannte Begrenzung des Entwurfs aus [`slice-055`](../done/slice-055-audit-ereignis-nach-der-spezifikation.md):
  `AuditEventDraft` trägt kein Ereignis der Installation (`installationId`) und nicht die übrigen Felder von
  `SPEC-123` (§3 dort, Träger benannt).
- Die Spalte „nicht baubar“ der Tabelle in `slice-134` §3 ist die Liste der Fall-Teile, die dieser Slice zu den
  vorhandenen Fällen nachträgt; ein Fall bleibt unter seiner Kennung, bis alle seine Teile stehen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), `slice-052` und
`slice-055` ebenso (Signaturen und Audit-Ereignis, auf denen die Kette aufbaut), und kein Slice, der dieselbe Datei in
`blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert.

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
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** eingetreten; der Slice ist auf das Teilstück gekürzt, der
  Rest liegt bei `slice-149` bis `slice-151`.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten und geschlossen; sieben Lücken, vom Architect in der Spezifikation festgelegt.
- Die Änderung der Signaturen bricht Aufrufer des Durchstichs; `make durchstich` fängt sie — **Ausgang:** entfallen;
  die drei Durchstich-Targets enden auf `main` mit Exit 0.
- Offen aus dem Rest der Signaturen und Fälle (`ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`,
  `RecordStore`, übrige Felder von `Tenant`) — **Ausgang:** weiter offen; Träger: `slice-149`, `slice-150`,
  `slice-151`; Trigger: Start je Slice nach diesem.
- Der Vertragsfall zum Geltungsraum (`PERS-CT-18`) steht nur für die vier Ports des Teilstücks; für `ObjectStore`,
  `RelationStore`, `OutboxStore`, `RecalculationStore` und `RecordStore` deckt allein der Beobachter `foreignCalls`
  die Doubles. — **Ausgang:** weiter offen; Träger: `slice-149` bis `slice-151`; Trigger: Start je Slice.
- Der Teil `uuid` von `PERS-CT-14` hängt am Wert `uuid` in `Value`. — **Ausgang:** weiter offen; Trigger: der Slice,
  der `uuid` in `Value` einführt (`slice-059` allein genügt nicht).
- Die Folge je Wirkung („zu Gunsten“ bzw. Versuch) beim Abweisen eines Befehls gehört dem Prozesskern. — **Ausgang:**
  weiter offen; Träger: Halbsatz der Zeile `wave-004-kern` der Roadmap; Trigger: Start des Slice des Prozesskerns.
- Der PostgreSQL-Adapter trägt die drei neuen Ports nicht; `Tenant.locks` kodiert er als Text (`from|until;…`). —
  **Ausgang:** weiter offen; Träger: `wave-003-persistenz`; Trigger: Start des Slice des Adapters.
- `AuditCheckpoint.headAuditId` und `headHash` sind nicht nullbar, `AuditHead` führt beide optional; `records` mit
  unbekanntem `after` liefert im Double die ganze Kette (Review F-11). — **Ausgang:** weiter offen; Träger:
  `slice-136` (`AuditQueryPort`); Trigger: Start von `slice-136`.
- Zeilen über 120 Zeichen in `src/test` von `blf-testing` (Review F-13), soweit der Lauf sie nicht berührt hat. —
  **Ausgang:** weiter offen; Trigger: der nächste Slice, der die Datei ändert.
- Die Menge von `foreignCalls` führt `ObjectStore.find` und `insert` sowie `TenantRegistry.find`, `insert`, `list`
  nicht (Verifikation V-8); die KDoc nennt die tatsächliche Menge, die übrigen Operationen decken andere Fälle
  (`PERS-CT-18`, `PERS-CT-11`). — **Ausgang:** weiter offen; Träger: `slice-149` bis `slice-151`; Trigger: Start je
  Slice.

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

Gegenstand: Der Rest der Signaturen und Fälle der vorhandenen Speicher geht an `slice-149` (`ObjectStore`,
`RelationStore`), `slice-150` (`OutboxStore`, `RecalculationStore`) und `slice-151` (`RecordStore`, übrige Felder von
`Tenant`); die Folge je Wirkung bei `CommandRejected` an die Zeile `wave-004-kern` der Roadmap, die Adapter der drei
neuen Ports an `wave-003-persistenz`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die Verifikation
  auf einer anderen Maschine als der Bauer. 18 Mutationen der Verifikation sind rot, `make contract-test` führt 158
  Fälle PASS, der Katalog der Verletzungen deckt jeden Fall (je rot). Beleg: Die drei Durchstich-Targets enden auf
  `main`
  (733cf269) mit Exit 0, `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Die DoD trug den Umfang mehrerer Slices (elf Ports, über sechzig Operationen); der
  Lauf baute ein geschlossenes Teilstück, der Planner schnitt die Folge-Slices `slice-149` bis `slice-151`. Sieben
  Lücken
  der Spezifikation (Fehlertyp bei falschem Geltungsraum, Rückgabewert von `ADVANCE`, `after` und Ordnung der Kette,
  Mandant der Installation im Prüfpunkt, Grenze bei `purge`, unbekannte `throughAuditId`, `macKeyId`) schloss der
  Architect nach dem Bau, dazu die Regel „Mandant im Argument“ (`PERS-CT-19`). Der Review fand acht MEDIUM, darunter den
  Adapter, der bei fremdem Mandanten `IllegalArgumentException` statt `ScopeViolation` warf, und `locks` ohne Spalte;
  die Verifikation fand den Adapter in `list` und `require` ohne Fall. Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-135-review.md),
  [Verifikation](../../../reviews/2026-12-03-slice-135-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Slice, dessen
  DoD mehrere Familien von Ports trägt, wird vor dem Bau nach Familie geschnitten, nicht erst im Lauf; und eine Regel
  zum
  Geltungsraum gilt für Adapter und Doubles zugleich, der Fall gegen den Adapter steht im selben Slice wie der Fall
  gegen das Double. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (Review F-1) und
  `BEO-ALL/tragende-stelle-ohne-fall` (Verifikation V-7, Adapter ohne Fall) traten wieder auf; die Funde stehen als
  Datei unter `evidence/`.
- **Folge-Slices:** `slice-149`, `slice-150`, `slice-151`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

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

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
