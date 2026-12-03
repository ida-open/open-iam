# CO-004: Persistenzweg ohne CommandLedger, RecordViolation, Schemaressource und Audit-Form

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-03.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `blf-engine` (`ObjectComponent.kt`: `create`, `update`, `writeBack`) und die Prozessbefehle
`ASSIGN_ROLE` und `END_ASSIGNMENT` (`blf-process` `ProcessKernel.kt`, `open-iam-access` `AssignmentGate.kt`), je ohne
`CommandLedger`; `blf-persistence-postgresql` (`PostgresUnitOfWork.kt`, `PostgresAuditLog`); Schema der
Referenzanwendung (`iam_identity_lifecycle`, `iam_target_pair`, `iam_provisioning_order`, `iam_role_assignment`); Form
des Audit-Ereignisses in `blf-api` (`Audit.kt`), `blf-security` (`ChainedAuditWriter.kt`), `blf-model`
(`CanonicalJson.kt`) und `open-iam-access` (`AssignmentGate.kt`).

**Folge-Slice:** [`slice-053`](../planning/open/slice-053-commandledger-verletzungen-und-schemaressource.md), Umfang von
`wave-003-persistenz`; für die Form des Audit-Ereignisses
[`slice-055`](../planning/in-progress/slice-055-audit-ereignis-nach-der-spezifikation.md).

**Abgedeckte Befunde:** [`slice-039`](../planning/done/wave-010-durchstich/slice-039-identitaet-bis-zur-datenbank.md)
§7, Liste Nr. 1, und [Review](../planning/done/wave-010-durchstich/archive.zip) F-13; [Review von
`slice-040`](../planning/done/wave-010-durchstich/archive.zip) F-8,
[Verifikation](../planning/done/wave-010-durchstich/archive.zip) V-1,
[Nachschau](../planning/done/wave-010-durchstich/archive.zip) N-2;
[`slice-041`](../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §3 Nr. 10 (Schemaressource);
[`slice-042`](../planning/done/wave-010-durchstich/slice-042-prozess-weist-rolle-zu-und-entzieht.md) §3 zu `SPEC-401`
Nr. 3 (kein `CommandLedger`); [Review der Carveouts](../../reviews/2026-12-02-carveouts-wave-010.md) F-3; Audit-Form:
[Review von `slice-039`](../planning/done/wave-010-durchstich/archive.zip) F-10, [Verifikation von
`slice-042`](../planning/done/wave-010-durchstich/archive.zip) V-1 und V-2, [Verifikation von
`slice-044`](../planning/done/wave-010-durchstich/archive.zip) V-1 und V-2, [Review von
`slice-044`](../planning/done/wave-010-durchstich/archive.zip) F-2.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Im Einzelnen:

- `CommandLedger` (`SPEC-443`) ist im Code nicht deklariert: Die Deklaration gehört zum Signaturstand von
  `wave-002-ports`, die Umsetzung in `blf-security` zu `wave-003-persistenz`. Anlage, Änderung und Zurückschreiben
  laufen damit nicht als versionierte Commands ([LH-FA-03.a](../../../spec/specification.md#lh-fa-03a--recalculation),
  [ADR-0061](../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) Nr. 3). Eine wiederholte Anlage oder Änderung
  mit derselben `commandId` wird nicht als Wiederholung erkannt; das Zurückschreiben bleibt über die Version des
  Objekts abgesichert. Ebenso laufen die Prozessbefehle `ASSIGN_ROLE` und `END_ASSIGNMENT` ohne Ledger; eine
  Wiederholung wirkt dort über `NO_EFFECT` und die gemeinsame Transaktion nicht erneut.
- `RecordViolation` (`SPEC-446` Nr. 3 g)) ist ebenso nicht deklariert. Der Adapter bildet `23505` auf `CONFLICT` ab: Ein
  Fehler des Aufrufers endet nach bis zu fünf Wiederholungen mit `PERSISTENCE_UNAVAILABLE` statt mit seinem Fehler; die
  Transaktion wird zurückgerollt, nichts wird geschrieben.
- Vier Tabellen von IAM-Modulen stehen im Schema der Referenzanwendung statt in einer Schemaressource ihres Moduls
  (`SPEC-446` Nr. 2): `iam_identity_lifecycle` (`open-iam-identity`), `iam_target_pair` und `iam_provisioning_order`
  (`open-iam-provisioning`), `iam_role_assignment` (`open-iam-access`).
  [ADR-0060](../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 2 ist Proposed, und die Ableitung der Schemadatei
  (`SPEC-256`) baut erst `wave-003-persistenz`. Die Tabellen sind dieselben, allein ihr Ort weicht ab.
- `governance` ist in `blf-api` eine flache Map, `PostgresAuditLog` speichert sie als Zeilen `Schlüssel=Wert`, und
  `transition` fehlt in jedem Ereignis, gegen `SPEC-314` Nr. 4 b) und c) und `SPEC-441` Nr. 7. Der Weg schreibt allein
  flache Kennungen; ein geschachtelter Wert entsteht erst mit Genehmigung und Rezertifizierung. Zuweisung und Entzug
  unterscheidet das Audit bis dahin allein an `objectRef.version`.
- `ChainedAuditWriter.content` folgt nicht dem kanonischen Inhalt nach `SPEC-123` Manipulationserkennung a) (1) bis (3):
  `objectRef.typeId`, `objectRef.version` und `reasonCode` gehen als `null` ein, `occurredAt` in der Form von
  `Instant.toString()` statt nach `SPEC-268`, Steuerzeichen mit Kurzform nach RFC 8785 (`\t`, `\n` und weitere) als
  `\u00xx`. Die Kette ist in sich stimmig, weil Schreiben und Nachrechnen dieselbe Funktion nutzen; eine Prüfoperation
  nach der Spezifikation käme auf andere Hashes. Ketten außerhalb der Testinstanzen gibt es nicht.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Der Carveout hat vier Teile und den Rest 4b mit je eigenem Trigger. Ein Teil ist aufgelöst, wenn sein Trigger
eingetreten und im Review des tragenden Slice belegt ist; die Geschichte vermerkt es. Nach `done/` geht der Carveout,
wenn alle Teile aufgelöst sind.

1. **`CommandLedger`** (Träger `slice-053`): Anlage, Änderung und Zurückschreiben in `ObjectComponent` und die
   Prozessbefehle `ASSIGN_ROLE` und `END_ASSIGNMENT` laufen über `CommandLedger`.
2. **`RecordViolation`** (Träger `slice-053`): Eine Verletzung eines eindeutigen Index endet mit `RecordViolation`
   (Fall nach `PERS-CT-09`); `CONFLICT_STATES` führt `23505` nicht als Fehler des Aufrufers.
3. **Schemaressourcen** (Träger `slice-053`): `referenzanwendung/src/main/resources/schema/durchstich.sql` führt keine
   der vier Tabellen mehr; jede kommt aus der Schemaressource ihres Moduls.
4. **Audit-Form** (Träger `slice-055`; aufgelöst für die Felder von `AuditEventDraft`, Geschichte 2026-12-03):
   `governance` hat die Struktur nach `SPEC-314` Nr. 4 b) samt `transition` und kommt aus `blf_audit` verlustfrei
   zurück, und `ChainedAuditWriter.content` folgt `SPEC-123` Manipulationserkennung a) (1) bis (3) für diese Felder.
4b. **Rest der Audit-Form** (Träger: Zeile `wave-003-persistenz` der Roadmap, Lesart zu leeren Objekten und Listen:
   Zeile `wave-004-kern`): Ein Ereignis der Installation (`installationId` statt `tenantId`, Kettenwurzel der
   Installation) und die übrigen Felder von `AuditEvent` nach `SPEC-123` (`decisionId`, `evaluations`, `lifecycle`,
   `chainMaintenance` u. a.) kann `AuditEventDraft` nicht ausdrücken. Trigger: Start des Slice, der ein solches Feld
   oder ein Ereignis der Installation schreibt; für die Lesart: Start des Slice, der `AuditVerifier` umsetzt.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `blf-engine` · `ObjectComponent.kt` | Z. 80 `create`, Z. 95 `update`, Z. 184 `writeBack` | ohne Ledger, ohne `RecalculateObject.v1` (Teil 1) | ja, Z. 58 |
| `blf-process` · `ProcessKernel.kt` | Z. 273 `context(instance, step)` | Prozessbefehle ohne Ledger (Teil 1) | nein |
| `open-iam-access` · `AssignmentGate.kt` | Z. 74 `assign`, Z. 111 `end` | ohne Ledger (Teil 1) | nein; Z. 45 nennt andere Grenzen |
| `blf-persistence-postgresql` · `PostgresUnitOfWork.kt` | Z. 76 `CONFLICT_STATES` | `23505` als `CONFLICT` (Teil 2) | ja, Z. 73 |
| `referenzanwendung/src/main/resources/schema/durchstich.sql` | Z. 74, 185, 198, 239 `CREATE TABLE IF NOT EXISTS iam_…` | Tabellen von IAM-Modulen im Schema der Anwendung (Teil 3) | teilweise: `PostgresStores.kt` Z. 263 nennt Tabellen aus der Datenbank statt aus Schemaressourcen |
| `blf-api` · `Audit.kt`; `blf-security` · `ChainedAuditWriter.kt` | `val tenantId: TenantId`; `put("tenantId", …)` und Kettenwurzel | kein Ereignis der Installation, nicht die übrigen Felder von `AuditEvent` (Teil 4b; die Zeilen zu Teil 4 sind mit `slice-055` entfallen) | nein |

## Verifikation (nach Auflösung)

- [ ] Jeder der vier Teile und Teil 4b ist nach seinem Trigger aufgelöst und in der Geschichte vermerkt (Teil 4 ist es).
- [ ] Je Zusage ein Fall, rot unter Mutation (Review von `slice-053`).
- [x] Je Zusage aus `slice-055` ein Fall, rot unter Mutation (Review von `slice-055`: M1 bis M10; Closure: drei
      Mutationen am `AssignmentGate`).
- [ ] `slice-053` und `slice-055` liegen in `done/`.
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notizen von [`slice-039`](../planning/done/wave-010-durchstich/slice-039-identitaet-bis-zur-datenbank.md) und [`slice-040`](../planning/done/wave-010-durchstich/slice-040-eigene-regel-weist-rolle-zu.md) §7 |
| 2026-12-02 | Erweitert um die Form des Audit-Ereignisses; Spezifikation entschieden, Code folgt nicht | Spezifikation `SPEC-123`, `SPEC-314`, `SPEC-441` |
| 2026-12-02 | Geltungsbereich um drei Tabellen und die Prozessbefehle erweitert; Trigger je Teil | [Review der Carveouts](../../reviews/2026-12-02-carveouts-wave-010.md) F-3, F-5, F-9 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-03 | Teil 4 aufgelöst für die Felder von `AuditEventDraft`, Rest als Teil 4b: `slice-055` führt `governance` nach `SPEC-314` Nr. 4 b) und c) samt `transition` (auch bei Abweisung), speichert sie als kanonisches JSON, `content` nach `SPEC-123` a) (1) bis (3) mit festen Vektoren, `drift` mit `count` als Zahl und `found` als Wahrheitswert (Review: neun von zehn Mutationen rot, die zehnte äquivalent). Teil 4b führt `installationId` und die übrigen Felder von `AuditEvent`, Träger die Zeile `wave-003-persistenz` der Roadmap | [Verifikation von `slice-055`](../../reviews/2026-12-03-slice-055-verifikation.md) V-2, V-4, [Review](../../reviews/2026-12-03-slice-055.md) F-2 |
