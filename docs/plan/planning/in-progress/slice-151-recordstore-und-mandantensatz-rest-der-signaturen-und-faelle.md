# Slice slice-151: `RecordStore` und Mandantensatz: Rest der Signaturen und die Fälle `PERS-CT-09`, `-10`, `-14`,
`ISO-04`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-446` · `SPEC-441` · `SPEC-279` · `SPEC-078`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-151`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `RecordStore` und `Tenant` tragen den Rest ihrer Signaturen nach `SPEC-446` und `SPEC-441` Nr. 3 in `blf-api`,
und die Fälle, die ihn verlangen, laufen im Gerüst von `slice-134` gegen Testdoubles: für den `RecordStore`
`insertIfAbsent`, `delete`, `count`, `next`, `eraseTenant`, `RecordViolation` und `RecordQuery` mit `from`, `after`,
`descending` und Seiten; für `Tenant` die Felder `since`, `deletionDueAt`, `erasureStartedAt`, `keyDestructionPending`
und `recordedDestroyedKeys`. Dazu der Geltungsraum-Fall
`PERS-CT-18` (`SPEC-441` Nr. 9) für den `RecordStore`. Der Slice ist Rest von
[`slice-135`](../done/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md), das als Teilstück
schließt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ObjectStore`, `RelationStore` — `slice-149`; `OutboxStore`, `RecalculationStore` — `slice-150`.
- Der Wert `uuid` und die weiteren Typen von `Value` — `slice-059`; der Teil `uuid` von `PERS-CT-14` bleibt benannt
  statt gebaut und läuft, sobald `slice-059` den Wert führt (Trigger in §6).
- Der Löschlauf eines Mandanten, der diese Felder liest — Gegenstand der Welle der IAM-Module (`wave-005-iam`) und des
  Kerns; hier allein Felder und Fälle der Ports.
- Umsetzung durch den PostgreSQL-Adapter, soweit §3 sie als „benannt statt gebaut“ führt — `wave-003-persistenz`; der
  Adapter setzt um, was das Schema des Durchstichs trägt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `RecordStore` und `Tenant` tragen die Operationen, Typen und Felder der genannten Liste (`RecordQuery` mit `from`,
  `after`, `descending` und Seiten); die Aufrufer in `blf-engine`, `blf-process`, `blf-security`, den IAM-Modulen und
  der Referenzanwendung sind nachgezogen, `make durchstich` grün.
- [x] Die Fälle `PERS-CT-09`, `-10`, `-14` (ohne den Teil `uuid`), `ISO-02`, `ISO-04` (`RecordViolation`) und
  `PERS-CT-18` (Geltungsraum, `ScopeViolation`) für den `RecordStore` laufen grün gegen ein vertragskonformes Testdouble
  und rot gegen eines mit eingespielter Verletzung (je Fall eine), dazu die Teile, die `slice-134` §3 für `RecordStore`
  und `TenantRegistry` als „nicht baubar“ führt.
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
| `blf-api` (`Persistence.kt`) | update | `RecordStore` mit `insertIfAbsent`, `delete`, `count`, `eraseTenant`; `RecordQuery` mit `from`, `descending`, `after`; `RecordPage.next`, `RecordCursor`, `RecordViolation`; `Tenant` mit `since`, `deletionDueAt`, `erasureStartedAt`, `keyDestructionPending`, `recordedDestroyedKeys` |
| Aufrufer und Implementierer in `blf-process` (`ProcessKernel`, Test), `blf-catalog`, `blf-engine`, `blf-security`, `open-iam-access`, `open-iam-identity`, `open-iam-provisioning` (je Test), Referenzanwendung (`src/durchstich`, `src/messung`) | update | mechanisch, eine Ursache: neue Operationen (was ein Test nicht braucht, wirft `UnsupportedOperationException`), `since` als Pflichtfeld von `Tenant`, `RecordQuery` mit benannten Argumenten |
| `blf-persistence-postgresql` (`PostgresStores.kt`, `PostgresUnitOfWork.kt`) | update | umgesetzt wird, was das Schema des Durchstichs trägt: `PostgresRecordStore.insertIfAbsent`, `delete`, `count`, `find` mit `from`, `descending`, `after` und `next`, `RecordViolation` außer für den Primärschlüssel; `PostgresTenantRegistry` mit den fünf Feldern; der Rest wirft `UnsupportedOperationException` nach der Prüfung des Geltungsraums, die Grenze steht im KDoc |
| `referenzanwendung/src/main/resources/schema` (`durchstich.sql`) | update | fünf Spalten von `blf_tenant` |
| `referenzanwendung/src/durchstich` | neu und update | neu: `RecordstoreUndMandantensatzTest` gegen PostgreSQL (`make durchstich`); update: `Tenant` mit `since` in den übrigen Tests |
| `blf/testing/blf-testing/src/main` | update und neu | Fälle `PERS-CT-01`, `-09`, `-10`, `-14`, `-18`, `ISO-01` bis `ISO-04` für `record-store` (`RecordStoreContract`, `RecordStoreRules`, `RecordStoreQueries`, `RecordStoreIsolation`, `RecordStoreScope`, `RecordStoreSupport`) und `PERS-CT-11` für `tenant-registry` (`TenantRegistryContract`); `RecordContractTable` trägt die zweite Tabelle und den eindeutigen Index |
| `blf/testing/blf-testing/src/test` | update | Doubles `MemoryRecordStore`, `MemoryTenantRegistry` (in `MemoryRegistryAndAudit`), `MemoryPersistence`; Katalog der Verletzungen (`Defect`, `ContractViolationTest`), Fixture-Liste und Teil-Vermerke in `ContractGateTest`, `MemoryDoublesTest` |
| `harness/README.md` | update | Zeile von `make durchstich` nennt Datensätze und Mandantensätze |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

- Lesung vor dem Code: `SPEC-446` Nr. 3 und Nr. 5, `SPEC-441` Nr. 2 g), Nr. 3, Nr. 9 und Nr. 10 gegen die Deklaration;
  welche Fälle die Felder von `Tenant` lesen, steht in `SPEC-441` Nr. 9: `PERS-CT-11` nennt `insert` und `update` „mit
  abgeschlossenen und offenen Einträgen in `locks`“ und „jeder Eintrag unverändert gelesen“, die fünf Felder nennt keine
  Zeile; sie laufen unter `PERS-CT-11` (Frage 4 unten).
- Muster ist [`slice-150`](../done/slice-150-outbox-und-neuberechnungsspeicher-rest-der-signaturen-und-faelle.md) und
  [`slice-149`](../done/slice-149-objekt-und-relationsspeicher-rest-der-signaturen-und-faelle.md): je Fall eine
  eingespielte Verletzung im Katalog; für jede Operation, die nach Ziel, Attribut, Schlüsselfeld, Reihenfolge oder
  Mandant unterscheidet, ein Gegenbeispiel, das allein dieses Feld unterscheidet (Lehre der Reviews und Verifikationen
  beider Slices); jede Zusage im KDoc hat einen Fall; Lesarten, die die Spezifikation offenlässt, stehen als Frage an
  den Architect vor dem Bau, nicht als Lesart im Code.
- Aufbau gegen die Spezifikation durchgerechnet: Die Reihenfolge der Seiten folgt `SPEC-446` Nr. 3 f) (Spalten des Index
  nach den `equals`, dann der Primärschlüssel, aufsteigend, fehlende Werte zuletzt); `eraseTenant` entfernt „höchstens
  `limit`“, die Fälle verlangen deshalb keine feste Folge der Zahlen, sondern: Zahl gleich der entfernten, nie mehr als
  `limit`, nie ein Datensatz, auf den noch ein verbliebener verweist, am Ende nichts mehr in A, B unverändert.
- **Boundary und Negative der `LH-*` im Bezug gegen den Weg:**
  - [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung): Boundary
    (Eindeutigkeit): `ISO-04` (derselbe Primärschlüssel und derselbe Wert des eindeutigen Index in A und B, das zweite
    Mal in A eine `RecordViolation` ohne Hinweis auf B). Boundary (Vertragsfälle): jeder Fall läuft gegen ein
    vertragskonformes Double und rot gegen eines mit eingespielter Verletzung; der Lauf gegen den mitgelieferten Adapter
    ist ungehalten (`wave-003-persistenz`). Negative (Objekt eines anderen Mandanten): `ISO-01` bis `ISO-03` je
    Operation (`get`, `find`, `count`, `update`, `delete`, `insertIfAbsent`, `eraseTenant`), `PERS-CT-18` je Operation
    mit `ScopeViolation`. Negative (mandantenübergreifende Operation, Relation über die Grenze, Mandantenkontext, nicht
    ausgewiesener Mandant, Aussteller): Gegenstand der Driving Ports und der Objektspeicher, ungehaltenes Verbot dieses
    Slice; Träger `slice-140` bis `slice-143` bzw.
    [slice-149](../done/slice-149-objekt-und-relationsspeicher-rest-der-signaturen-und-faelle.md).
  - [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): „Ein Objekt kann nicht
    gelöscht werden, solange eingehende Referenzen bestehen“ gehört dem `ObjectStore`; für den `RecordStore` entspricht
    ihm `delete` eines verwiesenen Datensatzes (`RecordViolation` mit dem Namen des Fremdschlüssels, `PERS-CT-09`).
  - [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung): Die Felder von `Tenant` speichert der Port
    unverändert (`PERS-CT-11`, je Feld ein Satz, der sich allein in diesem Feld unterscheidet); Löschfrist, Rücknahme,
    Restore, Vernichtung der Schlüssel und die Negative (Berechtigung, Zustand) gehören dem Anwendungsfall und dem
    Löschlauf: ungehaltenes Verbot dieses Slice, Träger `wave-005-iam` und der Kern.
  - [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität): Negative (verletzte
    Fehler- oder Idempotenzsemantik): `ContractViolationTest` führt je Verletzung die Fälle, die rot werden müssen.

**Fragen an den Architect, vor dem Bau benannt (Lücken oder offene Lesarten der Spezifikation; kein Eingriff in `spec/`,
die gewählte Form steht im Code und ist hier als gewählt gekennzeichnet):**

1. `RecordCursor` hat in `SPEC-446` Nr. 3 keinen Typ. Gewählt: `RecordCursor(position: List<TypedValue?>)`, die Werte
   der Ordnungsspalten des letzten gelieferten Datensatzes; er gilt für die Abfrage, die ihn lieferte. Frage: Typ und
   Form (undurchsichtig oder nicht).
2. `tenantId?` und `Value` in `SPEC-446` Nr. 3: Der Port nimmt `tenantId` als Pflicht und führt von `Value` allein
   `TEXT`, `BIGINTEGER` und `BOOLEAN` (`TypedValue`); eine Tabelle `blf_installation_` ohne Mandant und `DECIMAL`,
   `DATE`, `DATETIME`, `UUID`, `JSON` sind nicht gebaut. Frage: Träger der Signatur ohne Mandant.
3. Typen der neuen Felder von `Tenant` (`SPEC-301` Nr. 1): gewählt `since: Instant` (Pflicht), `deletionDueAt` und
   `erasureStartedAt: Instant?`, `keyDestructionPending: Boolean?`, `recordedDestroyedKeys: List<String>?` (`keyId` als
   Text). Offen: ob `keyDestructionPending` „falsch“ und ein leeres `recordedDestroyedKeys` vom fehlenden Feld
   verschieden sind; kein Fall hält die Unterscheidung (kein Fall speichert `false` oder eine leere Liste).
4. `PERS-CT-11` nennt die fünf Felder nicht; sie laufen unter dieser Zeile („jeder Eintrag unverändert gelesen“). Frage:
   ob `SPEC-441` Nr. 9 eine Zeile ergänzt.
5. `descending` mit fehlenden Werten: „kehrt die Ordnung um“ lässt offen, ob die fehlenden Werte danach zuerst stehen.
   Der Durchstich hält am Adapter (`NULLS FIRST`) die ganze umgekehrte Ordnung mit fehlenden Werten zuerst; ein
   Pflichtfall der Fälle hält sie nicht, das Double kehrt die ganze Ordnung um.
6. `from` und `to` zusammen mit `descending`: Ob `from` die untere Grenze des Werts bleibt oder der Anfang der Folge
   ist, sagt die Spezifikation nicht; kein Fall verbindet sie, der Adapter und das Double lesen `from` als untere
   Grenze.
7. `limit` kleiner als 1 und ein `after` einer anderen Abfrage sind nicht festgelegt; kein Fall hält `limit` unter 1;
   `PERS-CT-10` und der Durchstich nehmen ein `after` aus einer Abfrage mit anderem `limit` (gewählt: gilt).
8. Der Name von `RecordViolation.table` bei einem `delete` eines verwiesenen Datensatzes (die Tabelle des Schreibens
   oder die des Fremdschlüssels): kein Fall hält `table` dort, das Double nennt die verweisende Tabelle, der Adapter die
   des Schreibens.
9. `insertIfAbsent` mit belegtem Wert eines eindeutigen Index bei freiem Primärschlüssel ist eine `RecordViolation`:
   gelesen aus „Verletzt ein Schreiben … einen eindeutigen Index“ und „liefert statt dessen `false`, wenn der
   Primärschlüssel belegt ist“; Frage: bestätigen.
10. `SPEC-446` Nr. 3 g), letzter Satz („Legen zwei Transaktionen denselben Schlüssel an …“) und `SPEC-441` Nr. 2 d)
    (gleichzeitiges Anlegen eines Schlüssels ist `CONFLICT`) lassen für die zweite Transaktion `RecordViolation` oder
    `CONFLICT` zu; kein Pflichtfall nennt es. Der Adapter gibt für einen belegten Primärschlüssel `CONFLICT`. Frage:
    welche Antwort gilt für ein zweites `insert` in derselben Transaktion, und ob `SPEC-441` Nr. 9 einen Fall ergänzt.
11. `SPEC-446` Nr. 3 g): „die Transaktion lässt sich danach allein zurückrollen“ hat keinen Fall; die Doubles halten sie
    nicht.
12. Die Ordnung von `TEXT` im `RecordStore` ist nicht festgelegt (`ObjectStore` legt sie vorzeichenlos fest): Der
    Adapter ordnet nach der Sortierfolge der Datenbank, das Double nach UTF-16; die Fälle ordnen allein Kleinbuchstaben
    und Ziffern. Architect-Frage, Träger offen, Trigger: seine Antwort.
13. „Seiten zu einem Datensatz“ (`PERS-CT-10`) liest der Fall als Seiten mit 5, 6, 11, 12 und 13 Datensätzen und einmal
    2; ein Lauf über alle Datensätze mit `limit` 1 fehlt. Dazu: Die Träger der Fragen 1 bis 13 sind Rollen, kein
    Artefakt; jede Frage braucht bei der Closure einen Ausgang. Architect-Frage, Träger offen, Trigger: seine Antwort.

**Gebaut in diesem Lauf** (je Fall eine eingespielte Verletzung, die ihn rot färbt; der Katalog der Verletzungen steht
in `ContractViolationTest`):

| Port (`portId`) | Fälle |
|---|---|
| `record-store` | `PERS-CT-01` (alle Schreibvorgänge: `insert`, `insertIfAbsent`, `update`, `delete`, `eraseTenant`), `PERS-CT-09` ganz, `PERS-CT-10` ganz, `PERS-CT-14` ohne den Teil `uuid` (Teil-Vermerk im Bericht), `PERS-CT-18`, `ISO-01` bis `ISO-04` |
| `tenant-registry` | `PERS-CT-11` ganz, mit den fünf Feldern (je Feld ein Satz, der sich allein in diesem Feld von dem davor unterscheidet, dazu `update` Schritt für Schritt und die Rücknahme von `deletionDueAt`) |

**Mutationsproben** (Wegwerf-Kopie des committeten Stands, nicht im Katalog):

- Am Double, je Operation des `RecordStore` (`get`, `insert`, `insertIfAbsent`, `update`, `delete`, `find`, `count`,
  `eraseTenant`): „diese Operation ignoriert den Mandanten“ färbt mindestens einen Fall rot (`get`: `PERS-CT-18`,
  `ISO-01`, `ISO-03`, `ISO-04`; `insert`: `PERS-CT-10`, `-18`, `ISO-01` bis `ISO-04`; `insertIfAbsent`: `ISO-03`;
  `update`: `PERS-CT-18`, `ISO-03`; `delete`: `ISO-03`; `find`: `PERS-CT-10`, `ISO-01`, `ISO-02`; `count`: `PERS-CT-10`,
  `-18`, `ISO-01`, `ISO-02`; `eraseTenant`: `PERS-CT-10`, `-18`, `ISO-03`), ebenso „diese Operation prüft den
  Geltungsraum nicht“ (je `PERS-CT-18`): 16 von 16 rot.
- Am Adapter (`PostgresRecordStore`, `PostgresTenantRegistry`; Durchstich-Test `RecordstoreUndMandantensatzTest`):
  `count` ohne `tenant_id`, `count` mit `limit`, `count` ohne `from`, `delete` ohne `tenant_id`, `delete` ohne
  `expected`, `insertIfAbsent` immer `true`, `find` immer aufsteigend, `next` bei voller Seite ohne Prüfung, `after`
  einschließlich, `from` mit vertauschter Gleichheit, `find` ohne `tenant_id`, `since` nicht geschrieben,
  `deletionDueAt` nicht geschrieben, `recordedDestroyedKeys` sortiert, `update` behält `deletionDueAt`, und je Operation
  (`get`, `insert`, `insertIfAbsent`, `update`, `delete`, `find`, `count`, `eraseTenant`) „Geltungsraum nicht geprüft“:
  23 von 23 rot, der Lauf ohne Mutation grün.

- Nach dem Review: „`equals` nur für die erste Spalte des Index“ (`find`, `count`) färbt `PERS-CT-10` rot; ohne den
  Schritt „zwei ohne Wert“ in `PERS-CT-09` färbt die Verletzung „Werte fehlen im Schritt gemeinsam geschrieben“ diesen
  Fall nicht mehr (Katalog würde rot, Wegwerf-Kopie).

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- Der Teil `uuid` von `PERS-CT-14`: `TypedValue` führt keinen Wert `uuid`. Träger: `slice-059`.
- `RecordStore` ohne `tenantId` (Tabellen `blf_installation_`) und die Werte `DECIMAL`, `DATE`, `DATETIME`, `UUID`,
  `JSON` (Frage 2). Architect-Frage, Träger offen, Trigger: seine Antwort.
- Programmfehler bei nicht deklarierter Tabelle, Spalte, Index und bei einem Wert falschen Typs (`SPEC-446` Nr. 3 h)):
  kein Pflichtfall; die Doubles und der Adapter weisen mit `IllegalArgumentException` ab. Ein `check`-Constraint hat die
  Tabelle der Fälle nicht; der Adapter bildet SQLSTATE 23514 ab, kein Fall und kein Durchstich fährt ihn.
- „Die Transaktion lässt sich danach allein zurückrollen“ und das gleichzeitige Anlegen desselben Schlüssels (`SPEC-446`
  Nr. 3 g), Fragen 10 und 11). Architect-Frage, Träger offen, Trigger: seine Antwort (Zeile in `SPEC-441` Nr. 9).
- `RecordViolation.table` bei einem `delete` eines verwiesenen Datensatzes (Frage 8) und `descending` mit fehlenden
  Werten und mit `from` oder `to` (Fragen 5 und 6): kein Pflichtfall, der Durchstich hält `descending` mit fehlenden
  Werten am Adapter. Architect-Frage, Träger offen, Trigger: seine Antwort.
- Kein Fall speichert `keyDestructionPending` mit `false` oder ein leeres `recordedDestroyedKeys` (Frage 3).
- PostgreSQL-Adapter: `get` mit Sperre auf einen Schlüssel ohne Datensatz sperrt nichts (`PERS-CT-09` wird dort rot);
  Constraint und Spalte einer Verletzung liest er aus den Feldern der Servermeldung, kein Test fährt eine andere Sprache
  des Servers. Träger: `wave-003-persistenz`.
- PostgreSQL-Adapter: `eraseTenant` des `RecordStore` — der Adapter kennt die deklarierten Tabellen nicht
  (Schemaressourcen, `SPEC-446` Nr. 2); er wirft `UnsupportedOperationException` nach der Prüfung des Geltungsraums. Ein
  `insert` mit belegtem Primärschlüssel ist dort `CONFLICT` und keine `RecordViolation` mit `primary_key` (Frage 10);
  den Namen eines verletzten Constraints liest er aus der englischen Meldung des Servers. Träger: `wave-003-persistenz`.
- Die Fälle dieses Slice gegen den Adapter über die Subjects: Der Adapter braucht die Tabellen der Fälle; der Durchstich
  prüft dagegen die umgesetzten Operationen auf eigenen Tabellen. Träger: `wave-003-persistenz`.
- Aufrufer der neuen Operationen und Felder: der Löschlauf (`eraseTenant`, `erasureStartedAt`,
  `keyDestructionPending`, `recordedDestroyedKeys`) und die Zeitsteuerung (`since`, `deletionDueAt`). Träger:
  `wave-004-kern` und `wave-005-iam`.

**Gelesen wurden (nicht geändert):** `SPEC-446` Nr. 1 bis Nr. 5, `SPEC-441` Nr. 1 bis Nr. 3, Nr. 9 und Nr. 10,
`SPEC-301` Nr. 1 und Nr. 2, `SPEC-279` Nr. 1, `SPEC-078`, `SPEC-181`, `SPEC-304` Nr. 1, `SPEC-300` Nr. 6. Der Diff
ändert keine Stelle der Spezifikation. `.a-check.yml` ist nicht berührt: Die Teile eines Ports gibt es hier nicht,
`RecordStore` hat acht Operationen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` und `slice-135` liegen in `done/` (Gerüst von `make contract-test`; die
Ports `CounterStore`, `AuditChainStore`, `CommandStore`, `TenantRegistry.update` und die Beobachter des Geltungsraums
stehen), und kein Slice, der dieselbe Datei in `blf-api` (`Persistence.kt`) oder dieselben Doubles in `blf-testing`
ändert, liegt in `in-progress/` — auch nicht einer der Geschwister-Slices `slice-149` und `slice-150`; sie laufen
nacheinander, nicht nebeneinander.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `RecordStore` und `Tenant` teilen sich dann in zwei Slices.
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
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** entfallen; kein dritter Fall, der Slice schloss in einem
  Lauf.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten; die dreizehn Fragen an den Architect stehen in §3 (nächste Zeile).
- Die Fragen 1 bis 13 in §3 (Typ von `RecordCursor`, `tenantId?` und weitere Typen von `Value`, Typen der Felder von
  `Tenant`, Zeile für `PERS-CT-11`, `descending` mit fehlenden Werten, `from` und `to` mit `descending`, `limit` unter
  1 und fremdes `after`, `RecordViolation.table` bei `delete`, `insertIfAbsent` bei belegtem Index, gleichzeitiges
  Anlegen, Rollback nach Verletzung, Ordnung von `TEXT`, Lesart „Seiten zu einem Datensatz“) — **Ausgang:** weiter
  offen; Träger: Architect-Frage, offen; Trigger: seine Antwort.
- Der Teil `uuid` von `PERS-CT-14` hängt am Wert, den `slice-059` führt — **Ausgang:** weiter offen; Träger:
  `slice-059`; Trigger: Start des Slice, der den Wert `uuid` in `Value` einführt.
- Die Änderung der Signaturen bricht Aufrufer des Durchstichs; `make durchstich` fängt sie — **Ausgang:** entfallen;
  die drei Durchstich-Targets enden auf `main` mit Exit 0.
- Der PostgreSQL-Adapter erfüllt die Verträge noch nicht ganz (`insert` mit belegtem Primärschlüssel gibt `CONFLICT`,
  `eraseTenant` fehlt, `get` mit Sperre ohne Datensatz sperrt nichts, Fälle gegen den Adapter) — **Ausgang:** weiter
  offen; Träger: `wave-003-persistenz`; Trigger: Start des Slice des Adapters.
- Die Erkennung von `RecordViolation` liest Constraint und Spalte per Reflexion aus der Servermeldung des Treibers;
  ein Server mit anderer Sprache fährt kein Test — **Ausgang:** weiter offen; Träger: `wave-003-persistenz`; Trigger:
  Start des Slice des Adapters.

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

Gegenstand: Der Rest im PostgreSQL-Adapter geht an `wave-003-persistenz`, der Teil `uuid` von `PERS-CT-14` an
`slice-059`, die dreizehn Fragen der Spezifikation an den Architect.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. Das Muster von `slice-149` und `slice-150` trug: je Operation
  ein Gegenbeispiel, je Zusage eine Verletzung im Katalog, die Lesarten als Fragen an den Architect statt im Code.
  `make contract-test` führt 224 Fälle PASS; der Durchstich-Test hat neun Fälle gegen PostgreSQL. Die Verifikation
  fuhr Mutationen, zwei waren rot wie erwartet, eine überlebt wie in Frage 3 benannt. Beleg: Die drei Durchstich-Targets
  enden auf `main` (3c42241d) mit Exit 0; `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Der Review fand, dass der Adapter `RecordViolation` am Text der englischen
  Servermeldung erkannte (jetzt an den Feldern des Treibers) und dass `count` und `find` auf der zweiten Indexspalte
  ohne Gegenbeispiel blieben; die Verifikation fand die Zeile von `make durchstich` in `harness/README.md` gekürzt
  und eine Anwenderdoku, die dieselben Verträge wie der Adapter zusagte. Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-151-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-151-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Adapter, der
  einen Fehler aus der Meldung des Servers liest, liest die sprachunabhängigen Felder des Treibers, nicht den Text;
  und eine Zeile in `harness/README.md`, die der Lauf kürzen muss, verliert keine Angabe, die das Target noch trägt.
  Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1, F-3) trat wieder
  auf; der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** keiner neu; die Punkte stehen mit Träger und Trigger in §6.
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
