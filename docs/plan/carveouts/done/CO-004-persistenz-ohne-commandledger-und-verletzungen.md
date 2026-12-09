# CO-004: Persistenzweg ohne CommandLedger, RecordViolation, Schemaressource und Audit-Form

**Status:** Aufgelöst.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-09. **Aufgelöst:** 2026-12-09.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation.
Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** Persistenzweg und Audit-Form. Teil 4b umfasst den produktiven Verifier
und die Governance-Hashprojektion nach SPEC-123 und SPEC-314 Nr. 4 c).

**Folge-Slice:**
[slice-265](../../planning/done/wave-003-persistenz/slice-265-alle-audit-feldgruppen-in-postgresql-fortschreiben.md)
belegt die PostgreSQL-Speicherform.
[slice-273](../../planning/done/slice-273-audit-verifier-und-kanonische-governance.md) trägt die Einbindung
des Verifiers und die Governance-Hashform in `wave-004-kern`.

**Beleg für die aufgelösten Teile 1 bis 3:**
[slice-053](../../planning/done/wave-003-persistenz/slice-053-commandledger-verletzungen-und-schemaressource.md)
§7 und [Verifikation](../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md).

**Abgedeckte Befunde:**
[`slice-039`](../../planning/done/wave-010-durchstich/slice-039-identitaet-bis-zur-datenbank.md)
§7, Liste Nr. 1, und [Review](../../planning/done/wave-010-durchstich/archive.zip) F-13; [Review von
`slice-040`](../../planning/done/wave-010-durchstich/archive.zip) F-8,
[Verifikation](../../planning/done/wave-010-durchstich/archive.zip) V-1,
[Nachschau](../../planning/done/wave-010-durchstich/archive.zip) N-2;
[`slice-041`](../../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §3 Nr. 10 (Schemaressource);
[`slice-042`](../../planning/done/wave-010-durchstich/slice-042-prozess-weist-rolle-zu-und-entzieht.md) §3 zu
`SPEC-401`
Nr. 3 (kein `CommandLedger` ); [Review der Carveouts](../../../reviews/2026-12-02-carveouts-wave-010.md) F-3;
Audit-Form:
[Review von `slice-039`](../../planning/done/wave-010-durchstich/archive.zip) F-10, [Verifikation von
`slice-042`](../../planning/done/wave-010-durchstich/archive.zip) V-1 und V-2, [Verifikation von
`slice-044`](../../planning/done/wave-010-durchstich/archive.zip) V-1 und V-2, [Review von
`slice-044`](../../planning/done/wave-010-durchstich/archive.zip) F-2.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Der Audit-Codec trägt die bereits ausgelieferten Felder, einschließlich Installationskette und eigener
Kettenwurzel. Er lehnt Entwürfe mit den übrigen Feldgruppen bis zur produktiven Speicherbindung ab.
Die vollständige Rückleseform und der produktive Verifier bilden zusammen den verbliebenen Trigger.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Der Carveout hat vier Teile und den Rest 4b mit je eigenem Trigger. Ein Teil ist aufgelöst, wenn sein Trigger
eingetreten und im Review des tragenden Slice belegt ist; die Geschichte vermerkt es. Nach `done/` geht der
Carveout,
wenn alle Teile aufgelöst sind.

1. **`CommandLedger`** (Träger `slice-053`): `blf-api` deklariert `lookup` und `record`. Principal-Anlage
   und -Änderung in `ObjectComponent` sowie `ASSIGN_ROLE` und `END_ASSIGNMENT` über `ProcessKernel` nutzen die
   Umsetzung in `blf-security`. Die Aufzeichnung liegt atomar mit der Wirkung in `blf_command` des Produktwegs.
   Der Nachweis unterscheidet Principal-Replay mit Inhaltsvergleich und erneuter Erlaubnis vom Replay eines
   Prozessbefehls mit seinem ersten Ergebnis auch bei geändertem Inhalt.
2. **`RecordViolation`** (Träger `slice-053`): Die Datenbankbelege halten die Namen nach SPEC-446 Nr. 3 g),
   einschließlich des Teilfalls zum eindeutigen Index aus `PERS-CT-09` . `insert` gegen einen belegten
   Primärschlüssel
   liefert `RecordViolation(primary_key)`, bei einem vorab festgeschriebenen Datensatz wie innerhalb derselben
   Transaktion. `insertIfAbsent` liefert bei Belegung `false`. Konkurrierende Neuanlagen liefern das
   Belegungsergebnis der jeweiligen Operation oder `CONFLICT`.
   [slice-059](../../planning/done/wave-003-persistenz/slice-059-werte-und-typen-der-datenhaltung.md) trägt die
   Schlüsselsperren
   von `PERS-CT-09` nach CO-008 R-7.
3. **Schemaressourcen** (Träger `slice-053`): Der produktive Durchstich installiert alle fünf IAM-Tabellen aus
   den Ressourcen ihrer Module. Ihre fünf Definitionen entfallen in `durchstich.sql`.
4. **Audit-Form** (Träger `slice-055`; aufgelöst für die Felder von `AuditEventDraft`, Geschichte 2026-12-03):
   `governance` hat die Struktur nach `SPEC-314` Nr. 4 b) samt `transition` und kommt aus `blf_audit` verlustfrei
   zurück, und `ChainedAuditWriter.content` folgt `SPEC-123` Manipulationserkennung a) (1) bis (3) für diese Felder.
4b. **Rest der Audit-Form:**
   [slice-265](../../planning/done/wave-003-persistenz/slice-265-alle-audit-feldgruppen-in-postgresql-fortschreiben.md)
   trägt die Speicherform.
   Die Lesart zu leeren Objekten und Listen liegt in `wave-004-kern`.
   Ein Ereignis der Installation mit `installationId` und eigener Kettenwurzel sowie die übrigen Felder von
   `AuditEvent` nach `SPEC-123` (`decisionId`, `evaluations`, `lifecycle`,
   `chainMaintenance` u. a.) sind in `AuditEventDraft` ausdrückbar. Die W003-Strecke schreibt sie kanonisch und
   liest sie vollständig zurück. W004 bindet `AuditVerifier` ein und weist die Behandlung leerer Objekte und Listen
   im Lesepfad nach.

## Geltungs-Konfiguration

Review und Verifikation prüfen die Ausnahme und halten den Beleg für ihre Auflösung.

| Datei | Stelle | Grenze |
|---|---|---|
| [`wave-004-kern`](../../planning/in-progress/roadmap.md) | Bindung von `AuditVerifier` | Periodische Prüfung und Lesart leerer Strukturen |

## Verifikation (nach Auflösung)

- [x] Teil 4b ist nach seinem Trigger aufgelöst und in der Geschichte vermerkt. Teile 1 bis 4 sind aufgelöst.
- [x] Je Zusage der Teile 1 bis 3 ein Gegenfall (Verifikation von `slice-053`).
- [x] Je Zusage aus `slice-055` ein Fall, rot unter Mutation (Review von `slice-055`: M1 bis M10; Closure: drei
      Mutationen am `AssignmentGate`).
- [x] `slice-053` und `slice-055` liegen in `done/`.
- [x] `make gates` grün.
- [x] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notizen von [`slice-039`](../../planning/done/wave-010-durchstich/slice-039-identitaet-bis-zur-datenbank.md) und [`slice-040`](../../planning/done/wave-010-durchstich/slice-040-eigene-regel-weist-rolle-zu.md) §7 |
| 2026-12-02 | Erweitert um die Form des Audit-Ereignisses; Spezifikation entschieden, Code folgt nicht | Spezifikation `SPEC-123`, `SPEC-314`, `SPEC-441` |
| 2026-12-02 | Geltungsbereich um drei Tabellen und die Prozessbefehle erweitert; Trigger je Teil | [Review der Carveouts](../../../reviews/2026-12-02-carveouts-wave-010.md) F-3, F-5, F-9 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-03 | Teil 4 aufgelöst für die Felder von `AuditEventDraft`, Rest als Teil 4b: `slice-055` führt `governance` nach `SPEC-314` Nr. 4 b) und c) samt `transition` (auch bei Abweisung), speichert sie als kanonisches JSON, `content` nach `SPEC-123` a) (1) bis (3) mit festen Vektoren, `drift` mit `count` als Zahl und `found` als Wahrheitswert (Review: neun von zehn Mutationen rot, die zehnte äquivalent). Teil 4b führt `installationId` und die übrigen Felder von `AuditEvent`, Träger die Zeile `wave-003-persistenz` der Roadmap | [Verifikation von `slice-055`](../../planning/done/wave-002-ports/archive.zip) V-2, V-4, [Review](../../planning/done/wave-002-ports/archive.zip) F-2 |
| 2026-12-08 | Weiter aktiv. Ledger, produktive Fehlerabbildung und Schemaressourcen liegen bei `slice-053`. Teil 4b betrifft Schreiben und Lesen in W003 sowie den Prüfpfad in W004. | [Audit der Port-Welle](../../planning/done/wave-002-ports-results.md#carveout-audit) |
| 2026-12-08 | Teile 1 bis 3 aufgelöst. PostgreSQL belegt Ledger, strukturierte Fehlerabbildung und die installierten IAM-Modulressourcen. Teil 4b bleibt aktiv. | [Verifikation](../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md) auf `f4f0eca3` |
| 2026-12-08 | Der Speicheranteil von Teil 4b ist belegt. Beide Ketten lesen die vollständigen Feldgruppen online und im Archiv. Die Verifier-Bindung bleibt offen. | [Verifikation von Slice 265](../../../reviews/2026-12-08-slice-265-verifikation.md) |
| 2026-12-09 | Weiter aktiv für die Verifier-Bindung und die Governance-Hashform in Teil 4b. Beide Ketten lesen die gespeicherten Feldgruppen. Slice 273 trägt den verbleibenden Prüfpfad. | [Audit der Persistenzwelle](../../planning/done/wave-003-persistenz-results.md#carveout-audit) |
| 2026-12-09 | Teil 4b aufgelöst. Die produktive Prüfung liest beide Ketten, rekonstruiert die Governance-Hashform und belegt Prüfpunkt-Signaturen nach dem Rücklesen sowie Betreiber-Befunde mit Scope und Exit-Code. | [Nachverifikation von Slice 273](../../../reviews/2026-12-09-slice-273-verifikation-r2.md) |
