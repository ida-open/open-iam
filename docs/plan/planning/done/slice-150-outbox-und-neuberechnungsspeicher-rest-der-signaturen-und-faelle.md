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
- Umsetzung durch den PostgreSQL-Adapter — `wave-003-persistenz`; hier allein, was das Schema des Durchstichs trägt
  (§3): `trace` und `eraseTenant` der Outbox, `list`, `countPending`, `countQuarantined`, `unfinished` und
  `eraseTenant` der Aufträge, dazu der Test im Durchstich; der Rest des Adapters bleibt in der Grenze seines KDoc.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `OutboxStore` und `RecalculationStore` tragen die Operationen und Typen der genannten Liste; die Aufrufer in
  `blf-engine`, `blf-process`, `blf-security`, den IAM-Modulen und der Referenzanwendung sind nachgezogen, `make
  durchstich` grün; `RecalculationStatus` führt `DISCARDED`.
- [x] Die Fälle `PERS-CT-05`, `-12` (Rest), `-13`, `ISO-02` (`RecalculationStore` mit den neuen Abfragen) `ISO-06`
  (Aufträge, `unsent` der Outbox) und `PERS-CT-18` (Geltungsraum, `ScopeViolation`) laufen grün gegen ein
  vertragskonformes Testdouble und rot gegen eines mit eingespielter Verletzung (je Fall eine), dazu die Teile, die
  `slice-134` §3 für beide Ports als „nicht baubar“ führt (`PERS-CT-06`, Vereinigung der Urheber).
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
| `blf-api` (`Persistence.kt`) | update | `OutboxStore` mit seinen acht Operationen, `OutboxEntry` mit `traceContext` und `handledAt`, `OutboxPosition`, `OutboxTrace`; `RecalculationStore` als Vereinigung von `RecalculationStoreJobs`, `RecalculationStoreInputs` und `RecalculationStoreBlocks` (Schnitt und Operationen je Teil nach `SPEC-441` Nr. 6 und Nr. 10), `ActivationJob`, `OpenInputCause`, `RecalculationBlock` mit `RecalculationBlockInput`; `RecalculationStatus.DISCARDED` |
| `blf-api` (`RecalculationJobs.kt`) | update | Der Satz „Grenze“ im KDoc von `RecalculationJobPort` sagt, dass der Typ `DISCARDED` nicht führt; er wird auf den Stand nach diesem Slice gebracht |
| Implementierer und Aufrufer von `OutboxStore`, `RecalculationStore` und `OutboxEntry` in `blf-engine` (`OutboxEventWriter`, Tests `InMemory`, `OutboxEventWriterTest`, neu `UnusedStores`) und `blf-process` (Test `Events`) | update und neu | mechanisch, eine Ursache: neue Operationen und zwei Felder von `OutboxEntry`; was ein Test nicht braucht, wirft `UnsupportedOperationException` (`UnusedStores`) |
| `blf-persistence-postgresql` (`PostgresStores.kt`, `PostgresRecalculationStore.kt`) | update | umgesetzt wird, was das Schema des Durchstichs trägt: Outbox `trace` und `eraseTenant`, Aufträge `countPending`, `countQuarantined`, `unfinished`, `list` und `eraseTenant`; der Rest wirft `UnsupportedOperationException` nach der Prüfung des Geltungsraums, die Grenze steht im KDoc beider Klassen |
| `referenzanwendung/src/durchstich` | neu und update | neu: `OutboxUndNeuberechnungsspeicherTest` mit den umgesetzten Operationen gegen PostgreSQL (`make durchstich`); update: `PersistenzSignaturenTest` und `ProzessTest` bilden `OutboxEntry` mit den neuen Feldern |
| `blf/testing/blf-testing/src/main` | update und neu | Fälle `PERS-CT-01`, `-05`, `-12`, `-13`, `-18`, `-23` bis `-26`, `ISO-01` bis `ISO-03`, `ISO-06` für `outbox-store` (`OutboxStoreContract`, `OutboxStoreRules`, `OutboxStoreIsolation`, `OutboxStoreSupport`) und `recalculation-store` (`RecalculationStoreContract`, `RecalculationStoreJobCases`, `RecalculationStoreInputCases`, `RecalculationStoreKeyCases`, `RecalculationStoreBlockCases`, `RecalculationStoreScope`, `RecalculationStoreIsolation`, `RecalculationStoreSupport`); der Aufbau des Outbox-Falls trägt die Mittel nach `SPEC-299` Nr. 2 d) (`OutboxRows`: Zeile ohne gültiges `CauseSet`, Inhalt einer versandten Zeile) |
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
| `outbox-store` | `PERS-CT-01` (alle Schreibvorgänge), `PERS-CT-05`, `PERS-CT-13`, `PERS-CT-18`, `PERS-CT-23`, `ISO-01`, `ISO-03`, `ISO-06` (`unsent`, `unhandled`) |
| `recalculation-store` | `PERS-CT-01` (alle Schreibvorgänge), `PERS-CT-06` (seit `slice-135`), `PERS-CT-12` ganz, `PERS-CT-18`, `PERS-CT-24` bis `PERS-CT-26`, `ISO-01`, `ISO-02` (mit den neuen Abfragen), `ISO-03`, `ISO-06` (`due`, `unattachedCauses`, `openActivations`, `blocks`) |

**Mutationsproben** (Wegwerf-Kopie, nicht im Katalog): Je neue Operation, die den Mandanten halten muss (7 der Outbox
und 17 der 19 neuen der Neuberechnung; `insertActivation` und `addOpenCause` nehmen den Mandanten aus dem Argument und
führen keine Auswahl), färbt „diese Operation ignoriert den Mandanten“ mindestens einen Fall rot. Am Adapter sind rot:
`list` absteigend, `after` einschließlich, `countPending` ohne Zustand, `unfinished` ohne `QUARANTINED` und ohne
`IN_PROGRESS`, `eraseTenant` ohne `limit` (Aufträge und Outbox), `trace` ohne Prüfwert, `update` ohne Prüfung des
Mandanten des Auftrags, `blocks` und `putBlock` ohne Prüfung des Geltungsraums.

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
  `list` weg, obwohl `SPEC-489` Nr. 2 ihn ohne `status` führt. Die Typen von Filter und Sicht tragen den Wert
  jetzt. Träger: Architect-Entscheid, danach `slice-173`.

**Lücken der Spezifikation, vor dem Bau benannt (nicht erfunden, kein Eingriff in `spec/`); der Architect hat die
meisten danach geschlossen (`SPEC-441` Nr. 5 a) bis c), Nr. 6 a) bis g), `SPEC-489` Nr. 2; Pflichtfälle `PERS-CT-23` bis
`PERS-CT-26`), der Code folgt der Fassung:**

- Geschlossen: Grenze von `purgeSent` (inklusiv), `markHandled` und `markSent` mit unbekannter `eventId`, `completeJob`,
  Zustände von `countPending`, `countQuarantined` und `unfinished`, `list` ohne `status`, `putBlock`, Schlüssel und
  Ordnung der offenen Einträge und Vermerke samt `after`, `addOpenCause` mit geführtem Schlüssel, Einheit von
  `eraseTenant`.
- Offen, keine Fixture-Zeile: `attachJobs`, `openCauses`, `removeOpenCauses`, `findBlock`, `blocksOf` und `removeBlock`
  laufen unter `PERS-CT-12` und den ISO-Fällen, ein Pflichtfall nennt sie nicht. Ausgang: Frage an den Architect, ob
  `SPEC-441` Nr. 9 eine Zeile ergänzt; Träger offen, der Planner legt ihn bei der Closure fest.
- Offen, Typen, die die Spezifikation nur nennt: `ActivationJob.cursor` (gewählt `UUID?`), `sequence` (`Long`),
  `baseline` des Vermerks (`TypedValue?`), `changeId` und `jobs` (`UUID`, `List<UUID>?`; `null` heißt „fehlt“, leer
  heißt „entfällt“), `OutboxEntry.traceContext` (`TraceContext?`). Ausgang: Frage an den Architect (Typen in
  `SPEC-441` und `SPEC-004` festlegen); Träger offen, die Typen bleiben bis dahin die gewählten.
- Offen: `unsent` und `unhandled` bei einer Zeile ohne gültiges `CauseSet`: `OutboxEntry.causes` ist Pflicht, die Zeile
  hat keinen Eintrag; das Double lässt sie weg, der Fall liest sie allein über `trace`. Ausgang: Frage an den
  Architect (nennt `unsent` sie, mit welchem Typ); Träger offen.
- Offen: Reihenfolge von `openActivations`, `blocksOf` und `openCauses`; die Fälle vergleichen als Menge. Ausgang:
  Frage an den Architect, ob eine Ordnung festgelegt wird; Träger offen.
- `eraseTenant` liegt im Teil `RecalculationStoreInputs` (so führt es `SPEC-441` Nr. 6 wörtlich) und entfernt auch
  Aufträge und Vermerke der anderen Teile. Ausgang: Frage an den Architect, ob `SPEC-441` Nr. 10 („Rolle je Teil, kein
  Rest“) das so liest; Träger offen.
- Isolation je Operation: Die Verletzungen der Doubles für den Mandanten sind je Art gebündelt (Lesen nach Kennung,
  Auswahl, Schreiben); dass jede neue Operation den Mandanten für sich hält, belegt eine Mutationsprobe je Operation in
  einer Wegwerf-Kopie (Bericht), kein Eintrag des Katalogs.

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
  **Ausgang:** entfallen; kein dritter Fall, der Schnitt in drei Teile hielt die Größe je Interface.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten und geschlossen; der Architect hat die Lücken in `SPEC-441` Nr. 5 und Nr. 6 und
  `SPEC-489` Nr. 2 festgelegt (Fälle `PERS-CT-23` bis `-26`); die Reste stehen in den nächsten Zeilen.
- Die Änderung der Signaturen bricht Aufrufer des Durchstichs; `make durchstich` fängt sie — **Ausgang:** entfallen;
  die drei Durchstich-Targets enden auf `main` mit Exit 0.
- Kein Pflichtfall nennt `attachJobs`, `openCauses`, `removeOpenCauses`, `findBlock`, `blocksOf` und `removeBlock`; sie
  laufen unter `PERS-CT-12` und den ISO-Fällen — **Ausgang:** weiter offen; Träger: Architect (Zeile in `SPEC-441`
  Nr. 9); Trigger: seine Antwort.
- Typen, die die Spezifikation nur nennt (`ActivationJob.cursor`, `sequence`, `baseline`, `changeId`, `jobs`,
  `OutboxEntry.traceContext`) und `unsent` bei einer Zeile ohne gültiges `CauseSet` — **Ausgang:** weiter offen;
  Träger: Architect; Trigger: seine Antwort.
- `eraseTenant` liegt im Teil `RecalculationStoreInputs` und entfernt auch Aufträge und Vermerke — **Ausgang:** weiter
  offen; Träger: Architect (Schnitt der Teile in `SPEC-441` Nr. 10); Trigger: seine Antwort.
- `RecalculationJobPort`: Fixture, Szenarien und Double nennen `DISCARDED` nur als Namen und lassen den Zustand in
  `list` weg — **Ausgang:** weiter offen; Träger: `slice-173`; Trigger: Start von `slice-173`.
- Der PostgreSQL-Adapter trägt Teile der Outbox und des Neuberechnungsspeichers nicht (§3) — **Ausgang:** weiter
  offen; Träger: `wave-003-persistenz`; Trigger: Start des Slice des Adapters.
- Zustellen, Nachholen, Aktivierungs-Worker, Logik der Vermerke, Übernahme des Trace-Kontexts und die Wirkung von
  `DISCARDED` im `RecalculationRunner` — **Ausgang:** weiter offen; Träger: `wave-004-kern` (Halbsatz der Roadmap beim
  Planner); Trigger: Start des Slice des jeweiligen Kerns.
- Der Zustandsleser der Fälle (`stand`) liest offene Urheber nur für `recalcObject(0..60)` (Verifikation I-2) —
  **Ausgang:** weiter offen; Trigger: der nächste Slice, der den Leser ändert.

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

Gegenstand: Der Rest im PostgreSQL-Adapter geht an `wave-003-persistenz`, die Aufrufer und der Runner an
`wave-004-kern`, `RecalculationJobPort` an `slice-173`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und zwei Verifikationen je in frischem Kontext, die
  Verifikationen auf anderen Läufen als der Bauer. Der Schnitt von `RecalculationStore` in drei Teile (10, 9, 5) hielt
  `SPEC-181` ein, der Architect schloss die Lesarten nach dem Bau (`PERS-CT-23` bis `-26`). `make contract-test` führt
  223 Fälle PASS; die Verifikationen fuhren 56 Mutationen (46 und 10), 52 waren rot, die überlebenden
  (Schlüsselfolge der offenen Urheber) haben jetzt Fälle. Beleg: Die drei Durchstich-Targets enden auf `main`
  (ac035252) mit Exit 0, auch bei w2 (zweite Verifikation); seither änderten sich allein Testkit, KDoc, Plan und
  Stempel, kein Code des Adapters oder des Durchstichs. Nach der Nacharbeit zu den Verifikationen lief `make gates` mit
  Exit 0; die Verifikation hat die Nacharbeit gelesen, ein eigenes Nach-Review gab es nicht.
- **Was ging anders als geplant:** Sechzehn Lesarten der Spezifikation waren offen und kamen vom Architect nach dem Bau;
  das Double musste an `purgeSent` (inklusiv), `putBlock` und `eraseTenant` angepasst werden. Der Review fand zwei
  Kommentare zu `DISCARDED`, die nicht mehr stimmten, und einen Aktivierungsauftrag ohne `packageId` im Schlüssel,
  den kein Fall unterschied; die Verifikation fand drei Felder des Schlüssels der offenen Urheber ohne Fall. Alles
  Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-150-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-150-verifikation.md),
  [zweite Verifikation](../../../reviews/2026-12-04-slice-150-verifikation-r2.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Hat ein Port einen
  Schlüssel aus mehreren Feldern, trägt der Fall je Feld ein Paar, das sich allein in diesem Feld unterscheidet, bevor
  der Slice schließt; und die Lesarten, die die Spezifikation offenlässt, stehen als Frage an den Architect vor dem
  Bau, nicht als gewählte Lesart im Code. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-2, Verifikation F-1)
  trat wieder auf; der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** `slice-173` (`RecalculationJobPort`), `slice-151` (übriger Rest der Speicher); die übrigen Punkte
  stehen mit Träger und Trigger in §6.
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
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/dod-sagt-ungebautes-zu` (20×,
verkörpert): Die DoD sagt nur zu, was §3 nicht als „benannt statt gebaut“ führt;
`BEO-ALL/abschliessende-liste-unvollstaendig` (3×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr.
1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
