# Slice slice-150: Outbox- und Neuberechnungsspeicher: Rest der Signaturen und die Fälle `PERS-CT-05`, `-12`, `-13`,
`ISO-06`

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
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-441` · `SPEC-094` · `SPEC-279` · `SPEC-078` · `SPEC-004`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-150`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `OutboxStore` und `RecalculationStore` tragen den Rest ihrer Signaturen nach `SPEC-441` Nr. 5 und Nr. 6 in
`blf-api`, und die Fälle, die ihn verlangen, laufen im Gerüst von `slice-134` gegen Testdoubles: für den `OutboxStore`
`unsent`, `unhandled`, `markHandled`, `markSent`, `trace`, `purgeSent`, `eraseTenant`, `OutboxPosition`, `OutboxTrace`,
`handledAt` und `traceContext`; für den `RecalculationStore` die Aktivierungsaufträge, offene Urheber samt Vermerken,
`list`, `unattachedCauses`, `countPending`, `countQuarantined`, `unfinished`, `completeJob` und `attachJobs`. Dazu der
Geltungsraum-Fall `PERS-CT-18` (`SPEC-441` Nr. 9) für beide Ports. Der Slice ist Rest von
[`slice-135`](../done/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md), das als Teilstück
schließt.

Dazu führt `RecalculationStatus` den Zustand `DISCARDED` (`SPEC-004` a)): `slice-140` baut `RecalculationJobPort` mit
Sicht und Filter, die den Zustand als Namen nennen, weil `Persistence.kt` zu diesem Slice gehört (dort Lücke G-8); mit
dem Wert im Typ nennen Sicht, Filter und die Szenarien von `RecalculationJobPort` ihn als Wert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ObjectStore` und `RelationStore` — `slice-149`; andere Familie, eigene Fälle.
- `RecordStore` und die Felder von `Tenant` — `slice-151`.
- Zustellen (`Dispatcher`), Wiederholung und Konvergenz der Outbox sowie das Abarbeiten der Aufträge — `wave-004-kern`;
  hier allein die Operationen der Ports, wie sie die Fälle lesen.
- Umsetzung durch den PostgreSQL-Adapter — `wave-003-persistenz`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `OutboxStore` und `RecalculationStore` tragen die Operationen und Typen der genannten Liste; die Aufrufer in
  `blf-engine`, `blf-process`, `blf-security`, den IAM-Modulen und der Referenzanwendung sind nachgezogen, `make
  durchstich` grün; `RecalculationStatus` führt `DISCARDED`.
- [ ] Die Fälle `PERS-CT-05`, `-12` (Rest), `-13`, `ISO-02` (`RecalculationStore` mit den neuen Abfragen) `ISO-06`
  (Aufträge, `unsent` der Outbox) und `PERS-CT-18` (Geltungsraum, `ScopeViolation`) laufen grün gegen ein
  vertragskonformes Testdouble und rot gegen eines mit eingespielter Verletzung (je Fall eine), dazu die Teile, die
  `slice-134` §3 für beide Ports als „nicht baubar“ führt (`PERS-CT-06`, Vereinigung der Urheber).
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
| `blf-api` (`Persistence.kt`) | update | `OutboxStore` mit seinen acht Operationen, `OutboxEntry` mit `traceContext` und `handledAt`, `OutboxPosition`, `OutboxTrace`; `RecalculationStore` als Vereinigung von `RecalculationStoreJobs`, `RecalculationStoreInputs` und `RecalculationStoreBlocks` (Schnitt und Operationen je Teil nach `SPEC-441` Nr. 6 und Nr. 10), `ActivationJob`, `OpenInputCause`, `RecalculationBlock` mit `RecalculationBlockInput`; `RecalculationStatus.DISCARDED` |
| `blf-api` (`RecalculationJobs.kt`) | update | Der Satz „Grenze“ im KDoc von `RecalculationJobPort` sagt, dass der Typ `DISCARDED` nicht führt; er wird auf den Stand nach diesem Slice gebracht |
| Implementierer und Aufrufer von `OutboxStore`, `RecalculationStore` und `OutboxEntry` in `blf-engine` (`OutboxEventWriter`, Tests `InMemory`, `OutboxEventWriterTest`, neu `UnusedStores`) und `blf-process` (Test `Events`) | update und neu | mechanisch, eine Ursache: neue Operationen und zwei Felder von `OutboxEntry`; was ein Test nicht braucht, wirft `UnsupportedOperationException` (`UnusedStores`) |
| `blf-persistence-postgresql` (`PostgresStores.kt`, `PostgresRecalculationStore.kt`) | update | umgesetzt wird, was das Schema des Durchstichs trägt: Outbox `trace` und `eraseTenant`, Aufträge `countPending`, `countQuarantined`, `unfinished`, `list` und `eraseTenant`; der Rest wirft `UnsupportedOperationException` nach der Prüfung des Geltungsraums, die Grenze steht im KDoc beider Klassen |
| `referenzanwendung/src/durchstich` | neu und update | neu: `OutboxUndNeuberechnungsspeicherTest` mit den umgesetzten Operationen gegen PostgreSQL (`make durchstich`); update: `PersistenzSignaturenTest` und `ProzessTest` bilden `OutboxEntry` mit den neuen Feldern |
| `blf/testing/blf-testing/src/main` | update und neu | Fälle `PERS-CT-01`, `PERS-CT-05`, `PERS-CT-12`, `PERS-CT-13`, `PERS-CT-18`, `ISO-01`, `ISO-02`, `ISO-03`, `ISO-06` für `outbox-store` (`OutboxStoreContract`, `OutboxStoreRules`, `OutboxStoreIsolation`, `OutboxStoreSupport`) und `recalculation-store` (`RecalculationStoreContract`, `RecalculationStoreJobCases`, `RecalculationStoreInputCases`, `RecalculationStoreBlockCases`, `RecalculationStoreScope`, `RecalculationStoreIsolation`, `RecalculationStoreSupport`); der Aufbau des Outbox-Falls trägt die Mittel nach `SPEC-299` Nr. 2 d) (`OutboxRows`: Zeile ohne gültiges `CauseSet`, Inhalt einer versandten Zeile) |
| `blf/testing/blf-testing/src/test` | update und neu | Doubles: `MemoryStores` (Outbox, Hülle des Neuberechnungsspeichers), neu `MemoryRecalculationStoreJobs`, `MemoryRecalculationStoreInputs`, `MemoryRecalculationStoreBlocks` (die drei Teile des Ports); `Defect`, `MemoryScope` (Prüfung des Geltungsraums und Seiten), Katalog der Verletzungen in `ContractViolationTest`, Fixture-Liste und Teil-Vermerke in `ContractGateTest`, `MemoryDoublesTest` |
| `harness/README.md` | update | Zeile von `make durchstich` nennt Aufträge, Outbox, Objekte und Relationen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

- Lesung vor dem Code: `SPEC-441` Nr. 5, Nr. 6, Nr. 9 (`PERS-CT-05`, `-12`, `-13`, `-18`) und Nr. 10 gegen die
  Deklaration; was die Spezifikation nicht führt, steht unten als benannte Spec-Lücke und wird nicht erfunden.
- Die Fälle halten ihr Gerüst aus `slice-134`; die Beobachter des Geltungsraums aus `slice-135` sind die Orakel für
  `PERS-CT-18` und `ISO-01` bis `ISO-03` der neuen Operationen. Muster ist
  [`slice-149`](../done/slice-149-objekt-und-relationsspeicher-rest-der-signaturen-und-faelle.md):
  je Fall eine eingespielte Verletzung im Katalog, und für jede Operation, die nach Ziel, Attribut, Reihenfolge oder
  Mandant unterscheidet, ein Gegenbeispiel (Lehre der Verifikation von `slice-149`).
- **Boundary und Negative der `LH-*` im Bezug gegen den Weg:**
  - [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung):
    Die Boundary „zweimal zugestellt, keine doppelten Änderungen“ hat Fälle in `attachJobs` zweimal, `insert` mit
    derselben Ursache (seit `slice-135`), `insertActivation` zweimal, `markHandled` und `markSent` zweimal. Die
    Negative „Zyklus“ gehört dem Regelpaket, nicht dem Speicher: ungehaltenes Verbot dieses Slice, Träger
    `wave-004-kern`.
  - [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse):
    „Nach dem Versand ohne Inhalt: Kennung, Zeitpunkt, auslösende Personen, Prüfwert“ liest `PERS-CT-05` über
    `trace` und den Inhalt der Zeile. „Ein später zugestelltes Ereignis wird abgewiesen“ gehört dem Kern:
    ungehaltenes Verbot dieses Slice, Träger `wave-004-kern`.
  - [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung):
    `PERS-CT-18` und `ISO-01` bis `ISO-03`, `ISO-06` je Operation.
  - [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität):
    Der Port ist die Vereinigung seiner Teile, die Fälle laufen gegen den Port (`SPEC-441` Nr. 10 c)).

**Gebaut in diesem Lauf** (je Fall eine eingespielte Verletzung, die ihn rot färbt):

| Port (`portId`) | Fälle |
|---|---|
| `outbox-store` | `PERS-CT-01` (alle Schreibvorgänge), `PERS-CT-05`, `PERS-CT-13`, `PERS-CT-18`, `ISO-01`, `ISO-03`, `ISO-06` (`unsent`, `unhandled`) |
| `recalculation-store` | `PERS-CT-01` (alle Schreibvorgänge), `PERS-CT-06` (seit `slice-135`), `PERS-CT-12` ganz, `PERS-CT-18`, `ISO-01`, `ISO-02` (mit den neuen Abfragen), `ISO-03`, `ISO-06` (`due`, `unattachedCauses`, `openActivations`, `blocks`) |

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- PostgreSQL-Adapter, Outbox: `unsent`, `unhandled`, `markHandled`, `markSent` und `purgeSent` — das Schema des
  Durchstichs führt weder `handled_at` noch `sent_at` noch `trace_context`, und `body` ist `NOT NULL`, sodass
  `markSent` den Inhalt nicht entfernen kann; der Adapter wirft `UnsupportedOperationException`. Träger:
  `wave-003-persistenz`.
- PostgreSQL-Adapter, Neuberechnung: `completeJob`, `attachJobs`, die Aktivierungsaufträge, die offenen Urheber und die
  Vermerke — das Schema führt keine Tabelle dafür; `eraseTenant` des Adapters zählt allein Aufträge (die einzige
  Tabelle der vier Arten). Träger: `wave-003-persistenz`.
- Die Fälle dieses Slice gegen den Adapter über Subjects: der Adapter braucht die Tabellen der Fälle und das Mittel für
  eine Zeile ohne gültiges `CauseSet`; der Durchstich prüft dagegen die umgesetzten Operationen. Träger:
  `wave-003-persistenz`.
- Aufrufer der neuen Operationen: Zustellen und Wiederholen (`unsent`, `unhandled`, `markSent`, `purgeSent`), das
  Nachholen aus `unattachedCauses`, der Aktivierungs-Worker, die Logik der Vermerke, das Übernehmen des Trace-Kontexts
  in `traceContext` (`OutboxEventWriter` schreibt `null`) und die Wirkung von `DISCARDED` im `RecalculationRunner`.
  Träger: `wave-004-kern`.
- `RecalculationJobPort`: Fixture, Szenarien und Double nennen `DISCARDED` weiter als Namen und lassen den Zustand in
  `list` weg; ob `list` einen verworfenen Auftrag zeigt, legt `SPEC-489` Nr. 2 nicht fest (Lücke unten). Die Typen von
  Filter und Sicht tragen den Wert jetzt. Träger: Architect-Entscheid, danach `slice-173`.

**Lücken der Spezifikation, vor dem Bau benannt (nicht erfunden, kein Eingriff in `spec/`); die Fälle prüfen allein, was
die Spezifikation festlegt, und lesen den Rest wie unten, ohne ihn zu behaupten:**

- Keine Fixture-Zeile in `SPEC-441` Nr. 9 für Vermerke (`findBlock`, `blocksOf`, `putBlock`, `removeBlock`, `blocks`),
  `attachJobs`, `completeJob`, `countPending` und `unfinished`: Ihre Prosa steht in `SPEC-386` Nr. 8 e) und Nr. 9 a),
  `SPEC-004` l); die Fälle laufen unter `PERS-CT-12` (Rest) und den ISO-Fällen, ein Pflichtfall fehlt.
- Typen, die die Spezifikation nur nennt: `ActivationJob.cursor` (gewählt `UUID?`), `sequence` (`Long`), `baseline` des
  Vermerks (gewählt `TypedValue?`), `changeId` und `jobs` (`UUID`, `List<UUID>?`; `null` heißt „fehlt“, leer heißt
  „entfällt“), `OutboxEntry.traceContext` (`TraceContext?`).
- `after` von `unattachedCauses` und `blocks`: Typ und Ordnung nicht festgelegt. Gewählt ist der zuletzt gelesene
  Eintrag; die Ordnung ist die des Speichers, die Fälle prüfen „jeder Eintrag genau einmal“, nicht die Ordnung. Die
  Identität eines offenen Eintrags (`changeId`, `objectId`, `attributeId?`, `relationTypeId?`, `targetId?`) steht nicht;
  `addOpenCause` mit gleicher Identität zweimal hat keinen Fall.
- `putBlock` mit `expectedVersion` ohne Wert bei bestehendem Vermerk (anlegen, ersetzen oder `false`): offen; der Fall
  prüft ohne Vermerk, mit passender und mit veralteter `version`. `removeBlock` ist ein Compare-and-Set auf `version`.
- `purgeSent`: ob eine Zeile mit `sentAt` gleich `sentUntil` entfernt wird, steht nicht (die Frist des Ablaufs
  `SPEC-402` Nr. 3 c) nennt „ab“, der Parameter „bis“); der Fall prüft Zeilen davor und danach und `limit` auf der
  Grenze. Das Double entfernt allein `sentAt` vor `sentUntil`.
- `markHandled` und `markSent` mit unbekannter `eventId` (auch einer, die nur ein anderer Mandant führt): gelesen als
  `false` ohne Wirkung („setzt allein beim ersten Mal“).
- `unsent` und `unhandled` bei einer Zeile ohne gültiges `CauseSet`: `OutboxEntry.causes` ist Pflicht, die Zeile hat
  keinen Eintrag; das Double lässt sie weg, der Fall liest sie allein über `trace`.
- `completeJob`: ob der Aufruf den Zustand des Auftrags setzt, steht nicht; gelesen als „entfernt den Auftrag aus jedem
  Eintrag und den Eintrag mit leerer Liste“ (`SPEC-386` Nr. 8 e)); der Fall liest den Zustand nicht.
- `countPending`: ob `IN_PROGRESS` zählt, steht nicht (Metrik `SPEC-015`); der Fall zählt `PENDING` und liest den
  Stand der Regeln nicht, unter dem ein Auftrag in `IN_PROGRESS` steht.
  `unfinished`: ob `DISCARDED` zählt, steht nicht; `PENDING`, `IN_PROGRESS` und `QUARANTINED` zählen
  nach `SPEC-386` Nr. 4 g), `COMPLETED` nicht; der Fall nennt `DISCARDED` nicht.
- Isolation je Operation: Die Verletzungen der Doubles für den Mandanten sind je Art gebündelt (Lesen nach Kennung,
  Auswahl, Schreiben); dass jede neue Operation den Mandanten für sich hält, belegt eine Mutationsprobe je Operation in
  einer Wegwerf-Kopie (Bericht), kein Eintrag des Katalogs.
- `RecalculationStore.eraseTenant`: Einheit der Zählung nicht festgelegt (`SPEC-441` Nr. 4 d) (1) nennt sie für Objekte
  und Relationen); gelesen als eine Zeile jeder der vier Arten (Auftrag, Aktivierungsauftrag, offener Urheber, Vermerk).
- Reihenfolge von `openActivations`, `blocksOf`, `openCauses` und `unattachedCauses`: nicht festgelegt, die Fälle
  vergleichen als Menge.
- Ob `RecalculationJobPort.list` einen verworfenen Auftrag zeigt (`SPEC-489` Nr. 2); das Double lässt ihn weg.

**Gelesen wurden (nicht geändert):** `SPEC-441` Nr. 1 bis Nr. 6, Nr. 9 und Nr. 10, `SPEC-004`, `SPEC-489`, `SPEC-386`
Nr. 8 e) und Nr. 9 a), `SPEC-402` Nr. 1 bis Nr. 3, `SPEC-492` Nr. 3, `SPEC-455` Nr. 3, `SPEC-299` Nr. 2 d),
`SPEC-304` Nr. 1, `SPEC-078`, `SPEC-279` Nr. 1 und Nr. 4, dazu Nr. 4 und Nr. 5 von
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
Der Diff ändert keine Stelle der Spezifikation. `.a-check.yml` ist geprüft: das Muster für Port-Deklarationen hat
kein `\b` am Ende und trifft die Teile `RecalculationStoreJobs`, `RecalculationStoreInputs` und
`RecalculationStoreBlocks` (Zone `blf/ports/blf-api/`); keine Änderung nötig.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` und `slice-135` liegen in `done/` (Gerüst von `make contract-test`; die
Ports `CounterStore`, `AuditChainStore`, `CommandStore`, `TenantRegistry.update` und die Beobachter des Geltungsraums
stehen), und kein Slice, der dieselbe Datei in `blf-api` (`Persistence.kt`) oder dieselben Doubles in `blf-testing`
ändert, liegt in `in-progress/` — auch nicht einer der Geschwister-Slices `slice-149` und `slice-151`; sie laufen
nacheinander, nicht nebeneinander.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die beiden Ports teilen sich dann in zwei Slices
  (`OutboxStore`, `RecalculationStore`); der Slice ist der größte der drei Rest-Slices von `slice-135`.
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

- Der Slice wächst an der Aufwandsgrenze: zwei Ports mit rund zwanzig Operationen; erreicht
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie eine Lücke und braucht einen eigenen Slice —
  **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Die Änderung der Signaturen bricht Aufrufer des Durchstichs; `make durchstich` fängt sie — **Ausgang:** bei Closure.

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
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/dod-sagt-ungebautes-zu` (20×,
verkörpert): Die DoD sagt nur zu, was §3 nicht als „benannt statt gebaut“ führt;
`BEO-ALL/abschliessende-liste-unvollstaendig` (3×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr.
1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
