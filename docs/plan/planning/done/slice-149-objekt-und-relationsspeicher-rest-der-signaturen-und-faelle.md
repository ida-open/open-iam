# Slice slice-149: Objekt- und Relationsspeicher: Rest der Signaturen, Löschprotokoll und die Fälle `ISO-04`, `ISO-05`,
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

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-440` · `SPEC-441` · `SPEC-279` · `SPEC-078`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-149`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ObjectStore` und `RelationStore` tragen den Rest ihrer Signaturen nach `SPEC-440` und `SPEC-441` Nr. 4 in
`blf-api`, und die Fälle, die ihn verlangen, laufen im Gerüst von `slice-134` gegen Testdoubles: für den `ObjectStore`
`typeOf`, `delete`, `versions`, `page`, `pageByValue`, `removeForms`, `equalityForms`, das Löschprotokoll und
`eraseTenant`; für den `RelationStore` `find`, `between`, `byTarget` mit `after` und `eraseTenant`. Dazu der
Geltungsraum-Fall `PERS-CT-18` (`SPEC-441` Nr. 9) für beide Ports. Der Slice ist Rest von
[`slice-135`](../done/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md), das als Teilstück schließt
(Liste „benannt statt gebaut“ dort in §3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `OutboxStore` und `RecalculationStore` — `slice-150`; andere Familie, eigene Doubles, eigene Fälle.
- `RecordStore`, `RecordViolation` und die übrigen Felder von `Tenant` — `slice-151`.
- Der Wert `uuid` und die weiteren Typen von `Value` (`TypedValue`) — `slice-059`; `Objects.kt` gehört dort zu einem
  parallelen Lauf.
- Umsetzung durch den PostgreSQL-Adapter, Schemaressourcen und das Anwenden des Löschprotokolls beim Start —
  `wave-003-persistenz`; hier allein Deklaration, Doubles und Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `ObjectStore` (in den Teilen `ObjectStoreReads`, `ObjectStoreWrites`, `ObjectStoreDeletions`) und `RelationStore`
      tragen die Operationen und Typen der genannten Liste nach `SPEC-441` Nr. 4 und Nr. 10 (Seitenform des Speichers:
      `List<ObjectEntry>` mit `{ id, version }`; darunter der Eintrag des Löschprotokolls); die Aufrufer in
      `blf-engine`, den IAM-Modulen und der Referenzanwendung sind nachgezogen, `make durchstich` grün. Die Seitenform
      des Driving Ports (`ObjectPage`, `RelationPage`) gehört nicht dazu (§6).
- [x] Die Fälle `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-18`, `PERS-CT-20` bis `PERS-CT-22`, `ISO-01` bis `ISO-04` und
      `ISO-06` (Löschprotokoll) von `object-store` und `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-18`, `ISO-01`, `ISO-03`,
      `ISO-05` von `relation-store` laufen grün gegen ein vertragskonformes Testdouble und rot gegen eines mit
      eingespielter Verletzung (je Fall eine), dazu die Teile, die `slice-134` §3 für beide Ports als „nicht baubar“
      führt (`delete`, `OBJECT_REFERENCED` bei eingehender Relation, `RELATION_INVALID` beim Ziel, `after` von
      `byTarget`).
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
| `blf-api` (`Persistence.kt`) | update | Rest von `ObjectStore` (in drei Rollen, siehe Lücke zu `SPEC-181`) und `RelationStore` nach `SPEC-441` Nr. 4; neue Typen `ObjectEntry`, `EqualityForm`, `ValueMatch`; `DeletionEntry` steht in `Archives.kt` und bleibt |
| Aufrufer von `byTarget` (`DesiredStateRecorder`, Tests von `open-iam-provisioning`, `ProvisionierungsspeicherTest`) | update | mechanisch, eine Ursache: `byTarget` trägt `after` vor `limit` |
| Test-Implementierer von `ObjectStore` und `RelationStore` in `blf-engine`, `open-iam-provisioning`, `open-iam-identity`, `open-iam-access` | update | mechanisch, eine Ursache: neue Operationen; was der Test nicht braucht, wirft `UnsupportedOperationException` bzw. `error` |
| `blf-persistence-postgresql` (`PostgresStores.kt`) | update | `RelationStore` ganz (`find`, `between`, `byTarget` mit `after`, `eraseTenant`, `RELATION_INVALID` bei `insert`); `ObjectStore`: `delete`, `versions`, `page` auf den Tabellen des Durchstichs; der Rest (unten) wirft `UnsupportedOperationException` |
| `referenzanwendung/src/durchstich` | neu | Fälle der umgesetzten Operationen gegen PostgreSQL (`make durchstich`) |
| `blf/testing/blf-testing/src/main` | update und neu | Fälle `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-18`, `ISO-01` bis `ISO-06` für `object-store` (`ObjectStoreContract`, Isolationsfälle in `ObjectStoreIsolation`, Hilfen in `ObjectStoreSupport`) und `relation-store`; der Aufbau der Subjects trägt den jeweils anderen Speicher; Konstanten, Aufbau und Prüfung von `StoreViolation` in `StoreContractData` |
| `blf/testing/blf-testing/src/test` | update und neu | Doubles von `ObjectStore` und `RelationStore` in neuer Datei (aus `MemoryStores.kt` herausgelöst), `Defect`, Katalog `ContractViolationTest`, Fixture-Liste `ContractGateTest`, Beobachter des Geltungsraums `MemoryDoublesTest` |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make durchstich` nennt Objekte und Relationen; `make contract-test` fährt dieselben Ports |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

- Lesung vor dem Code: `SPEC-440` und `SPEC-441` Nr. 4 gegen die Deklaration; was die Spezifikation nicht führt, steht
  im Bericht als benannte Spec-Lücke und wird nicht erfunden (unten).
- Die Fälle halten ihr Gerüst aus `slice-134`; die Beobachter des Geltungsraums aus `slice-135` sind die Orakel für
  `ISO-01` bis `ISO-03` der neuen Operationen.

**Gebaut in diesem Lauf** (je Fall eine eingespielte Verletzung, die ihn rot färbt):

| Port (`portId`) | Fälle |
|---|---|
| `object-store` | `PERS-CT-01` (alle Schreibvorgänge), `PERS-CT-04`, `PERS-CT-18`, `PERS-CT-20` (Ordnung, `after`, `versions`, Attribut von `pageByValue` `COLUMN`), `PERS-CT-21` (Gleichheitsformen, `PseudonymizedValue`, `removeForms`), `PERS-CT-22` (Löschprotokoll, Zähleinheit von `eraseTenant`), `ISO-01`, `ISO-02`, `ISO-03`, `ISO-04`, `ISO-06` (Löschprotokoll) |
| `relation-store` | `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-18`, `ISO-01` (mit `after` von `byTarget`, `between` je Paar), `ISO-03`, `ISO-05` |

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- PostgreSQL-Adapter: `ObjectStore.typeOf`, `pageByValue`, `removeForms`, das Schreiben der Gleichheitsformen,
  `recordDeletion`, `pendingDeletions`, `confirmArchived` und `eraseTenant` — das Schema des Durchstichs führt weder
  Formtabellen noch Löschprotokoll noch einen Katalog der Typen; Träger: `wave-003-persistenz`.
- Die Fälle dieses Slice gegen den Adapter über die Subjects (`ObjectStoreSubject`, `RelationStoreSubject`): Der Adapter
  braucht Tabellen der Arten `contract-object` und `contract-relation`; Träger: `wave-003-persistenz`. Der Durchstich
  prüft dagegen die umgesetzten Operationen auf den Tabellen des Durchstichs.
- Aufrufer, die die neuen Operationen nutzen (Anwendungsfall `delete`, Löschlauf, Gleichheitsauswahl): `wave-004-kern`.
- PostgreSQL-Adapter: `UNIQUENESS_VIOLATED` aus `insert` und `update` (SQLSTATE 23505 auf einem `@Unique`-Index der
  Spalte oder auf der Formtabelle): Die Tabellen des Durchstichs führen keinen eindeutigen Index auf einem Attribut, ein
  Fall gegen den Adapter fehlt; der Adapter reicht die `SQLException` durch, die Grenze steht im KDoc von
  `PostgresObjectStore`; Träger: `wave-003-persistenz`.
- `OBJECT_REFERENCED` im Adapter bei jedem Fremdschlüssel auf das Objekt, auch dem der Quelle einer Relation; das
  Testdouble meldet allein bei eingehender Relation, und der Fall prüft ausgehende nicht; Träger:
  `wave-003-persistenz`.
- `PERS-CT-20` bis `PERS-CT-22` gegen den Adapter: Der Adapter trägt `pageByValue`, `removeForms`, das Löschprotokoll
  und `eraseTenant` des `ObjectStore` nicht (oben); Träger: `wave-003-persistenz`.
- `versions` mit dem Typ eines anderen Objekts (`PERS-CT-20`) nennt einen Typ, den kein Objekt des Falls trägt
  (`contract-other-object`); der Adapter braucht dafür keine Tabelle, die Operation fragt eine fehlende ab — wie der
  Adapter sie beantwortet, zeigt erst der Lauf von `wave-003-persistenz`.

**Lücken der Spezifikation, vor dem Bau benannt:** Der Architect hat die meisten auf den Bericht dieses Laufs
geschlossen; die Fälle `PERS-CT-20` bis `PERS-CT-22` und die Typen folgen seiner Fassung:

- Geschlossen in `SPEC-441` Nr. 4 und Nr. 10: Schnitt von `ObjectStore` in drei Teile (Nr. 10), Form von
  `equalityForms`, Seitenform, `values` von `pageByValue` (Nr. 4 a) (1) bis (3)), Löschprotokoll und seine Wirkung
  (Nr. 4 a) (4)), Einheit der Zählung von `eraseTenant` (Nr. 4 d) (1)), Ordnung von `page`, `pageByValue`, `versions`
  und `pendingDeletions` (Nr. 4 e) (1) bis (3)). Die Fälle prüfen sie jetzt; `ISO-06` bleibt Teil-Fall des
  Löschprotokolls.
- Offen, kein Eingriff in `spec/`: `OBJECT_REFERENCED` bei ausgehenden Relationen und `RELATION_INVALID` bei fehlender
  Quelle (`SPEC-441` Nr. 4 c) nennt „eingehend“ nicht ausdrücklich); die Fälle prüfen eingehende Relationen und
  das Ziel. Beides prüft der Anwendungsfall; Träger: [`slice-140`](../done/slice-140-einstiegs-ports-des-kerns.md)
  und der erste Slice mit Code der Objekt-Anwendungsfälle in `wave-004-kern` (Trigger: der Start des Slice, der
  `ObjectCommandPort` und `ObjectQueryPort` umsetzt).
- Offen: Die Seitenform `ObjectPage` und `RelationPage` mit `nextCursor` (`SPEC-440`) entsteht nicht; sie bildet der
  Anwendungsfall, Träger:
  [`slice-170`](../in-progress/slice-170-objekt-ports-operationen-und-typen-nach-der-spezifikation.md).
- Offen: Das Löschprotokoll und `DeletionEntry` mit `tenantId` (`SPEC-441` Nr. 2 g) (3) nennt „ebenso ein Datensatz mit
  `tenantId`“); der Fall `PERS-CT-18` liest das für `DeletionEntry` und `RelationInstance` als Mandant im Argument.
- Die Lücke zu `SPEC-181` (dreizehn Operationen, elf je Schnittstelle) schließt `SPEC-441` Nr. 10; der Schnitt in
  `ObjectStoreReads`, `ObjectStoreWrites` und `ObjectStoreDeletions` folgt ihr, die Aufrufer sind nachgezogen.

**Gelesen wurden (nicht geändert):** `SPEC-440` Nr. 2 f), Nr. 3, Nr. 4 b), `SPEC-441` Nr. 2 g), Nr. 4, Nr. 9,
`SPEC-125` b), f), `SPEC-411` Nr. 1, Nr. 2 und Nr. 5, `SPEC-235` Nr. 7, `SPEC-238` Nr. 2 und Nr. 3, `SPEC-240` Nr. 1,
`SPEC-256` Nr. 3, Nr. 4 und Nr. 9, `SPEC-304` Nr. 1, `SPEC-443`, `SPEC-446` Nr. 3. Der Diff ändert keine Stelle der
Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` und `slice-135` liegen in `done/` (Gerüst von `make contract-test`; die
Ports `CounterStore`, `AuditChainStore`, `CommandStore`, `TenantRegistry.update` und die Beobachter des Geltungsraums
stehen), und kein Slice, der dieselbe Datei in `blf-api` (`Persistence.kt`) oder dieselben Doubles in `blf-testing`
ändert, liegt in `in-progress/` — auch nicht einer der Geschwister-Slices `slice-150` und `slice-151`; sie laufen
nacheinander, nicht nebeneinander.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `ObjectStore` und `RelationStore` teilen sich dann in zwei
  Slices (je Port).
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

- Der Slice wächst an der Aufwandsgrenze: Aufrufer in rund zwanzig Implementierern; erreicht
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie eine Lücke und braucht einen eigenen Slice —
  **Ausgang:** entfallen; kein dritter Fall, die Aufrufer sind mechanisch nachgezogen.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa (Löschprotokoll, Seitenform); sie wird
  als Spec-Lücke benannt, nicht erfunden — **Ausgang:** eingetreten und geschlossen; der Architect hat Schnitt von
  `ObjectStore`, Form der Gleichheitsformen, Ordnung, Löschprotokoll und Zähleinheit von `eraseTenant` in der
  Spezifikation festgelegt.
- Die Änderung der Signaturen bricht Aufrufer des Durchstichs; `make durchstich` fängt sie — **Ausgang:** entfallen;
  die drei Durchstich-Targets enden auf `main` mit Exit 0.
- Seitenform des Driving Ports (`ObjectPage`, `RelationPage`, `RelationQuery`) — **Ausgang:** weiter offen; Träger:
  `slice-170`; Trigger: Start von `slice-170`.
- `OBJECT_REFERENCED` bei ausgehenden Relationen und `RELATION_INVALID` bei fehlender Quelle: Sache der
  Anwendungsfälle der Objektports — **Ausgang:** weiter offen; Träger: `slice-140` als Lesestoff vor dem Bauen und der
  erste Slice mit Code der Objekt-Anwendungsfälle in `wave-004-kern`; Trigger: Start des Slice, der `ObjectCommandPort`
  und `ObjectQueryPort` umsetzt.
- Der PostgreSQL-Adapter trägt `typeOf`, `pageByValue`, `removeForms`, Gleichheitsformen, Löschprotokoll,
  `eraseTenant` des `ObjectStore` und `UNIQUENESS_VIOLATED` nicht; die Fälle dieses Slice laufen gegen ihn nicht —
  **Ausgang:** weiter offen; Träger: `wave-003-persistenz`; Trigger: Start des Slice des Adapters.
- `OBJECT_REFERENCED` meldet der Adapter bei jedem Fremdschlüssel, das Testdouble allein bei eingehender Relation —
  **Ausgang:** weiter offen; Träger: `wave-003-persistenz`; Trigger: Start des Slice des Adapters.
- `DeletionEntry` mit `tenantId` im Argument (`SPEC-441` Nr. 2 g) (3)) — **Ausgang:** weiter offen; Träger: Architect,
  Lesart der Spezifikation; Trigger: Änderung von `SPEC-441` Nr. 2 g).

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

Gegenstand: Die Seitenform des Driving Ports geht an `slice-170`, der Rest im PostgreSQL-Adapter an
`wave-003-persistenz`, die Fälle zu ausgehenden Relationen und fehlender Quelle an die Anwendungsfälle der Objektports
(`wave-004-kern`).

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die Verifikation
  auf einer anderen Maschine als der Bauer. Der Schnitt von `ObjectStore` in drei Teile hielt `SPEC-181` ein, der
  Architect bestätigte ihn und fasste ihn als Teile-Regel in die Spezifikation. `make contract-test` führt 197 Fälle
  PASS, der Katalog der Verletzungen deckt jeden Fall, 14 von 16 Mutationen der Verifikation waren rot, die zwei
  überlebenden sind mit eigenen Fällen behoben. Beleg: Die drei Durchstich-Targets enden auf `main` (fe7654f3) mit Exit
  0; seither änderten sich allein Testkit, Beispiele von `a-check`, `.a-check.yml` und Doku, kein Adaptercode;
  `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Der Plan sagte die Seitenform nach `SPEC-440` zu; sie gehört dem Driving Port und
  liegt bei `slice-170`, die DoD ist darauf gekürzt. Der Review fand, dass der Adapter `max` 1 am Namen des Index
  erkannte (jetzt an den Spalten des Index), und eine Zusage zu `PseudonymizedValue` ohne Fall; die Verifikation fand
  zwei Operationen ohne unterscheidenden Fall (`between`, `pageByValue` mit `COLUMN`) und ein Textmuster in
  `.a-check.yml`, das Teilnamen von Ports nicht traf. Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-149-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-149-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine DoD, die einen
  Typ „nach `SPEC-<NNN>`“ zusagt, nennt die Nummer des Teils, den der Slice baut; Typen des Driving Ports und des
  Speichers tragen verschiedene Nummern, und die Fälle, die eine Operation unterscheiden sollen (Ziel, Attribut), haben
  je ein Gegenbeispiel im Katalog, bevor der Slice schließt. Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (Review F-4, Verifikation V-1) und
  `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1, Verifikation V-3, V-4) traten wieder auf; die Funde stehen als Datei
  unter `evidence/`.
- **Folge-Slices:** `slice-170` (Seitenform); `slice-150` und `slice-151` (übriger Rest der Speicher); die übrigen
  Punkte stehen mit Träger und Trigger in §6.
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
