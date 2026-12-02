# CO-004: Persistenzweg ohne CommandLedger, RecordViolation und Schemaressource

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `blf-engine` (`ObjectComponent.kt`: `create`, `update`, `writeBack`); `blf-persistence-postgresql`
(`PostgresUnitOfWork.kt`); Schema der Referenzanwendung (`iam_identity_lifecycle`).

**Folge-Slice:** [`slice-053`](../planning/open/slice-053-commandledger-verletzungen-und-schemaressource.md), Umfang von
`wave-003-persistenz`.

**Abgedeckte Befunde:** [`slice-039`](../planning/done/slice-039-identitaet-bis-zur-datenbank.md) §3 Nr. 1 und
[Review](../../reviews/2026-12-01-slice-039.md) F-13; [Review von `slice-040`](../../reviews/2026-12-01-slice-040.md)
F-8, [Verifikation](../../reviews/2026-12-01-slice-040-verifikation.md) V-1,
[Nachschau](../../reviews/2026-12-01-slice-040-nachschau.md) N-2.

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
  Objekts abgesichert.
- `RecordViolation` (`SPEC-446` Nr. 3 g)) ist ebenso nicht deklariert. Der Adapter bildet `23505` auf `CONFLICT` ab: Ein
  Fehler des Aufrufers endet nach bis zu fünf Wiederholungen mit `PERSISTENCE_UNAVAILABLE` statt mit seinem Fehler; die
  Transaktion wird zurückgerollt, nichts wird geschrieben.
- `iam_identity_lifecycle` steht im Schema der Referenzanwendung statt in einer Schemaressource von `open-iam-identity`
  (`SPEC-446` Nr. 2). [ADR-0060](../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 2 ist Proposed, und die
  Ableitung der Schemadatei (`SPEC-256`) baut erst `wave-003-persistenz`. Die Tabelle ist dieselbe, allein ihr Ort
  weicht ab.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

`slice-053` liegt in `done/`, und es gilt: `ObjectComponent` schreibt Anlage, Änderung und Zurückschreiben über
`CommandLedger`; eine Verletzung eines eindeutigen Index endet mit `RecordViolation` (Fall nach `PERS-CT-09`);
`referenzanwendung/src/main/resources/schema/durchstich.sql` führt `iam_identity_lifecycle` nicht mehr.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme; die Stellen tragen keinen Verweis auf diesen Carveout.

| Datei | Zeile/Section | Wert |
|---|---|---|
| `blf-engine` · `ObjectComponent.kt` | `create`, `update`, `writeBack`; KDoc „Grenze: ohne `CommandLedger`“ | ohne Ledger, ohne `RecalculateObject.v1` |
| `blf-persistence-postgresql` · `PostgresUnitOfWork.kt` | `CONFLICT_STATES` | `23505` als `CONFLICT` |
| `referenzanwendung/src/main/resources/schema/durchstich.sql` | `CREATE TABLE IF NOT EXISTS iam_identity_lifecycle` | Tabelle eines IAM-Moduls im Schema der Anwendung |

## Verifikation (nach Auflösung)

- [ ] Je Zusage ein Fall, rot unter Mutation (Review von `slice-053`).
- [ ] `slice-053` liegt in `done/`.
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notizen von [`slice-039`](../planning/done/slice-039-identitaet-bis-zur-datenbank.md) und [`slice-040`](../planning/done/slice-040-eigene-regel-weist-rolle-zu.md) §7 |
