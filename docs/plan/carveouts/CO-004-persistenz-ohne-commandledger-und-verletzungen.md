# CO-004: Persistenzweg ohne CommandLedger, RecordViolation, Schemaressource und Audit-Form

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-08.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `blf-engine` (`ObjectComponent.kt`: Principal-`create` und -`update`) und die Prozessbefehle
`ASSIGN_ROLE` und `END_ASSIGNMENT` (`ProcessKernel.kt`, `AssignmentGate.kt`), je ohne `CommandLedger`;
`blf-persistence-postgresql` (`PostgresUnitOfWork.kt`, `PostgresAuditLog`); Schema der Referenzanwendung
(`iam_identity_lifecycle`, `iam_target_pair`, `iam_provisioning_order`, `iam_account_creation`,
`iam_role_assignment`);
Schreiben, Lesen und Prüfung der Installationskette und weiterer Auditfelder.

**Folge-Slice:**
[`slice-053`](../planning/in-progress/slice-053-commandledger-verletzungen-und-schemaressource.md), Umfang von
`wave-003-persistenz`; für die Form des Audit-Ereignisses
[`slice-055`](../planning/done/wave-002-ports/slice-055-audit-ereignis-nach-der-spezifikation.md).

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

- Der Modulvertrag `CommandLedger` (`SPEC-440` Nr. 6, `SPEC-443`) steht mit Deklaration in `blf-api`,
  Umsetzung in `blf-security` und Anschluss der Aufrufer bei `slice-053` in `wave-003-persistenz`.
  Eine wiederholte Principal-Anlage oder -Änderung mit derselben `commandId` wird ohne Ledger neu ausgeführt.
  Der bisherige Prozesspfad sichert die Wirkung über `NO_EFFECT` und die gemeinsame Transaktion.
  Der Worker `RecalculateObject.v1` gehört zur Neuberechnung. Entscheidend sind Objektversion und Compare-and-Set
  auf `leaseVersion` im selben Commit, ohne Ledger-Aufzeichnung (SPEC-021, SPEC-004 i) und j), SPEC-443 Nr. 6 d)).
- `PostgresRecordStore.violation` bildet benannte Verletzungen eindeutiger Nicht-Primärschlüssel-Indizes,
  Fremdschlüssel, `check` und `required` auf `RecordViolation` ab. Bei `insert` mit belegtem Primärschlüssel
  und bei `23505` ohne auslesbaren Constraint reicht der Speicher die `SQLException` an
  `PostgresUnitOfWork` weiter, die sie als `CONFLICT` einstuft. Der Rest nach `SPEC-446` Nr. 3 g) ist die
  Abgrenzung eines `insert` gegen bereits belegten Primärschlüssel zur konkurrierenden Neuanlage.
- Die Referenzanwendung führt fünf Tabellen von IAM-Modulen in ihrer eigenen SQL-Ressource
  (SPEC-446 Nr. 2). `iam_identity_lifecycle` gehört zu `open-iam-identity`, `iam_role_assignment` zu
  `open-iam-access` und `iam_target_pair`, `iam_provisioning_order` sowie `iam_account_creation` zu
  `open-iam-provisioning`.
  [ADR-0060](../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 2 ist Accepted. Die Ableitung der Schemadatei
  (`SPEC-256`) baut erst `wave-003-persistenz`. Die Tabellen sind dieselben, allein ihr Ort weicht ab.
- Teil 4 ist für die mit `slice-055` belegten Felder aufgelöst. Die Installationskette und weitere Gruppen sind
  in `AuditEventDraft` deklariert. Der Writer verlangt weiterhin eine Mandantenkennung und leere zusätzliche
  Feldgruppen. Kanonisches Schreiben, verlustfreies Lesen und der Prüflauf bleiben der Auslöser von Teil 4b.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Der Carveout hat vier Teile und den Rest 4b mit je eigenem Trigger. Ein Teil ist aufgelöst, wenn sein Trigger
eingetreten und im Review des tragenden Slice belegt ist; die Geschichte vermerkt es. Nach `done/` geht der Carveout,
wenn alle Teile aufgelöst sind.

1. **`CommandLedger`** (Träger `slice-053`): `blf-api` deklariert `lookup` und `record`. Principal-Anlage
   und -Änderung in `ObjectComponent` sowie `ASSIGN_ROLE` und `END_ASSIGNMENT` über `ProcessKernel` nutzen die
   Umsetzung in `blf-security`. Die Aufzeichnung liegt atomar mit der Wirkung in `blf_command` des Produktwegs.
   Der Nachweis unterscheidet Principal-Replay mit Inhaltsvergleich und erneuter Erlaubnis vom Replay eines
   Prozessbefehls mit seinem ersten Ergebnis auch bei geändertem Inhalt.
2. **`RecordViolation`** (Träger `slice-053`): Die Datenbankbelege halten die Namen nach SPEC-446 Nr. 3 g),
   einschließlich des Teilfalls zum eindeutigen Index aus `PERS-CT-09`. `insert` gegen einen belegten Primärschlüssel
   liefert `RecordViolation(primary_key)`, bei einem vorab festgeschriebenen Datensatz wie innerhalb derselben
   Transaktion. `insertIfAbsent` liefert bei Belegung `false`. Konkurrierende Neuanlagen liefern das
   Belegungsergebnis der jeweiligen Operation oder `CONFLICT`.
   [slice-059](../planning/open/slice-059-werte-und-typen-der-datenhaltung.md) trägt die Schlüsselsperren
   von `PERS-CT-09` nach CO-008 R-7.
3. **Schemaressourcen** (Träger `slice-053`): Der produktive Durchstich installiert alle fünf IAM-Tabellen aus
   den Ressourcen ihrer Module. Ihre fünf Definitionen entfallen in `durchstich.sql`.
4. **Audit-Form** (Träger `slice-055`; aufgelöst für die Felder von `AuditEventDraft`, Geschichte 2026-12-03):
   `governance` hat die Struktur nach `SPEC-314` Nr. 4 b) samt `transition` und kommt aus `blf_audit` verlustfrei
   zurück, und `ChainedAuditWriter.content` folgt `SPEC-123` Manipulationserkennung a) (1) bis (3) für diese Felder.
4b. **Rest der Audit-Form:**
   [slice-265](../planning/open/slice-265-alle-audit-feldgruppen-in-postgresql-fortschreiben.md) trägt die Speicherform.
   Die Lesart zu leeren Objekten und Listen liegt in `wave-004-kern`.
   Ein Ereignis der Installation mit `installationId` und eigener Kettenwurzel sowie die übrigen Felder von
   `AuditEvent` nach `SPEC-123` (`decisionId`, `evaluations`, `lifecycle`,
   `chainMaintenance` u. a.) sind in `AuditEventDraft` ausdrückbar. Die W003-Strecke schreibt sie kanonisch und
   liest sie vollständig zurück. W004 bindet `AuditVerifier` ein und weist die Behandlung leerer Objekte und Listen
   im Lesepfad nach.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `blf-engine` · `ObjectComponent.kt` | Principal-`create` und -`update` | ohne Ledger (Teil 1) | ja |
| `blf-process` · `ProcessKernel.kt` | Z. 273 `context(instance, step)` | Prozessbefehle ohne Ledger (Teil 1) | nein |
| `open-iam-access` · `AssignmentGate.kt` | Z. 74 `assign`, Z. 111 `end` | ohne Ledger (Teil 1) | nein; Z. 45 nennt andere Grenzen |
| `blf-persistence-postgresql` · `PostgresStores.kt` und `PostgresUnitOfWork.kt` | `violation` und `CONFLICT_STATES` | `insert` mit belegtem Primärschlüssel und `23505` ohne auslesbaren Constraint liefern `CONFLICT` (Teil 2). | ja, KDoc von `PostgresRecordStore` |
| `referenzanwendung/src/main/resources/schema/durchstich.sql` | fünf `CREATE TABLE IF NOT EXISTS iam_…` und zugehörige Indizes | Tabellen von IAM-Modulen im Schema der Anwendung (Teil 3) | teilweise: `PostgresStores.kt` nennt den Katalogpfad für Mandantentabellen |
| `blf-security` · `ChainedAuditWriter.kt` | `tenantForEncoding` | verlangt `tenantId` und leere weitere Feldgruppen (Teil 4b) | ja |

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
| 2026-12-03 | Teil 4 aufgelöst für die Felder von `AuditEventDraft`, Rest als Teil 4b: `slice-055` führt `governance` nach `SPEC-314` Nr. 4 b) und c) samt `transition` (auch bei Abweisung), speichert sie als kanonisches JSON, `content` nach `SPEC-123` a) (1) bis (3) mit festen Vektoren, `drift` mit `count` als Zahl und `found` als Wahrheitswert (Review: neun von zehn Mutationen rot, die zehnte äquivalent). Teil 4b führt `installationId` und die übrigen Felder von `AuditEvent`, Träger die Zeile `wave-003-persistenz` der Roadmap | [Verifikation von `slice-055`](../planning/done/wave-002-ports/archive.zip) V-2, V-4, [Review](../planning/done/wave-002-ports/archive.zip) F-2 |
| 2026-12-08 | Weiter aktiv. Ledger, produktive Fehlerabbildung und Schemaressourcen liegen bei `slice-053`. Teil 4b betrifft Schreiben und Lesen in W003 sowie den Prüfpfad in W004. | [Audit der Port-Welle](../planning/done/wave-002-ports-results.md#carveout-audit) |
