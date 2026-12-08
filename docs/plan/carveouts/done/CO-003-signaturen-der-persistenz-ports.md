# CO-003: Signaturen von RecordStore und TenantRegistry

**Status:** Aufgelöst.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02. **Aufgelöst:** 2026-12-03.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `blf-api` (`Persistence.kt`): `RecordStore.find`, `RecordQuery.index`, `TenantRegistry.list`; ihre
Umsetzung in `blf-persistence-postgresql` und ihre Aufrufer.

**Folge-Slice:** [`slice-052`](../../planning/done/wave-002-ports/slice-052-signaturen-der-persistenz-ports.md), Umfang von
`wave-002-ports`.

**Abgedeckte Befunde:**
[Review von `slice-041`](../../planning/done/wave-010-durchstich/archive.zip) F-6 (Plan §3 Nr. 10);
[Review von `slice-040`](../../planning/done/wave-010-durchstich/archive.zip) F-5.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Die Signaturen der Ports legt
`wave-002-ports` fest und als Signaturstand ab (Meilenstein M2). Der Durchstich lief vor ihr und baute allein, was der
Weg aufruft (`wave-010-durchstich` §6). Eine Zusammenführung jetzt änderte `blf-api` vor diesem Stand, und die Welle
zöge dieselben Aufrufer ein zweites Mal nach.

Fachlich wirkt die Abweichung nicht: `index` als Pflicht verlangt eine Angabe, die die Spezifikation mit dem
Primärschlüssel vorbelegt. `list` lässt `DELETED` fest aus, und beide Aufrufer (`RecalculationRunner`, `ProcessKernel`)
brauchen genau diese Auswahl.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

`slice-052` liegt in `done/`, und in `Persistence.kt` gilt: `RecordStore` führt ein `find` mit `RecordQuery`,
`RecordQuery.index` ist optional, `TenantRegistry.list` nimmt `state`.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `blf-api` · `Persistence.kt` | Z. 108 und Z. 114: zwei `fun find` in `RecordStore` | ein `find` nach `SPEC-446` Nr. 3 | nein; Z. 117 meint die Grenze einer Abfrage |
| `blf-api` · `Persistence.kt` | Z. 122 `val index: String` | Pflicht statt `index?` (`SPEC-446` Nr. 3 f)) | nein |
| `blf-api` · `Persistence.kt` | Z. 42 `fun list(tx: Transaction)` | ohne `state?` (`SPEC-441` Nr. 3 e)) | nein |
| `blf-persistence-postgresql` · `PostgresStores.kt` | Z. 59 `override fun list` | `WHERE state <> 'DELETED'` fest | nein |

## Verifikation (nach Auflösung)

- [x] Fall je Form von `find` und `list`; die Aufrufer folgen.
- [x] `slice-052` liegt in `done/`.
- [x] `make gates` grün.
- [x] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notizen von [`slice-041`](../../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) und [`slice-040`](../../planning/done/wave-010-durchstich/slice-040-eigene-regel-weist-rolle-zu.md) §7 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-03 | Aufgelöst: `slice-052` führt ein `find` mit `RecordQuery.index?` und `TenantRegistry.list(tx, state?)`, die Worker fragen `ACTIVE` (je rot unter Mutation; Review und Verifikation) | [Verifikation von `slice-052`](../../../reviews/2026-12-03-slice-052-verifikation.md) |
