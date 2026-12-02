# CO-008: Gebaute Abweichungen des Durchstichs (Sammel-Carveout)

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichungen fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** die Code-Stellen der Tabelle unten in `blf-api`, `blf-model`, `blf-engine`, `blf-process`,
`blf-rules`, `blf-catalog`, `blf-persistence-postgresql`, `open-iam-provisioning`, `open-iam-access` und im Schema der
Referenzanwendung.

**Folge-Slice:** je Punkt in der Tabelle:
[`slice-051`](../planning/open/slice-051-provisionierung-schreibt-ihr-audit.md),
[`slice-052`](../planning/open/slice-052-signaturen-der-persistenz-ports.md),
[`slice-054`](../planning/open/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md),
[`slice-055`](../planning/open/slice-055-audit-ereignis-nach-der-spezifikation.md); bedingt `slice-057`; für die Gruppen
A bis D sind Kennungen beim Koordinator angefragt.

**Abgedeckte Befunde:** [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) R-1 bis R-23
ohne R-8, R-11, R-22 und R-24; F-16 und F-23.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Jede Stelle hat der Durchstich
gebaut, damit der Weg läuft; jede ändert ihr Folge-Slice ohnehin, eine Korrektur vorher baute sie zweimal.

**Maß:** Aufgenommen ist jeder Punkt, an dessen Stelle der Code anders handelt als die Spezifikation, gleich ob eine
Liste „benannt statt gebaut“ ihn führt. Was fehlt, ohne anders zu handeln, ist keine Abweichung; es trägt die Welle,
deren Zeile in der Roadmap den Gegenstand führt.

Wirkung über die Form hinaus haben R-4 (ein Konto bliebe nach dem Austritt aktiv) und R-6 (eine verlorene Anlage endet
in Quarantäne statt in der Erstübernahme). R-4 ist im Durchstich nicht erreichbar: `open-iam-identity` führt keinen
Übergang aus `ACTIVE`.

R-23 ist eine Abweichung erst, wenn [ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) angenommen
und die Spezifikation nachgezogen ist; bis dahin ist der Punkt ein bedingter Teil dieses Carveouts.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Je Punkt der Tabelle: Er ist aufgelöst, wenn sein Folge-Slice in `done/` liegt und dessen Review die Stelle als konform
mit der Spec-Stelle belegt; die Geschichte vermerkt es. Für R-23 gilt der Punkt erst ab
„[ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) Accepted und Spezifikation nachgezogen“,
aufgelöst ist er mit `slice-057` in `done/`. Nach `done/` geht der Carveout, wenn jeder Punkt aufgelöst ist.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der Code.
Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt. Die Tabelle
ist zugleich die Zuordnung Punkt → Ausgang für die Closure von `wave-010-durchstich`.

| Punkt | Quelle/Befund | Code-Stelle | Abweichung | Spec-Stelle | Folge-Slice | Grenze im Code |
|---|---|---|---|---|---|---|
| R-1 | `slice-039` §7 Nr. 13; Verifikation V-1, V-2 | `blf-engine` · `ObjectComponent.kt` Z. 144 `checkForm` | prüft die UUID-Form statt der Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH` | `SPEC-494` | Gruppe D (Kennung angefragt) | ja, Z. 142 |
| R-2 | Verifikation `slice-039`, Nachtrag | `durchstich.sql` Z. 65, 219, 273 `correlation_id text` | Spalte ohne Längengrenze | `SPEC-042` h) | Gruppe A (Kennung angefragt) | nein |
| R-3 | `slice-039` §7 Nr. 14 | `blf-api` · `Persistence.kt` Z. 56 `class CauseSet` | allein der Principal als freie Art, ohne `origins` und `actors` | `SPEC-402` Nr. 1, 2 | [`slice-052`](../planning/open/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-4 | `slice-041` §3 Nr. 1 | `open-iam-provisioning` · `DesiredStateRecorder.kt` Z. 83 | Sollzustand stets `ACTIVE`, Lebenszyklus nicht gelesen | `SPEC-341` Nr. 1 a), `SPEC-225` Nr. 2, 3 | Gruppe B (Kennung angefragt) | ja, Z. 46 |
| R-5 | `slice-041` §3 Nr. 3 | `open-iam-provisioning` · `ProvisioningOrder.kt` Z. 86 `PAIR_TABLE`; `durchstich.sql` Z. 185 | externe Kennung am Paar auch für Identitäten, ohne `everManaged` | `SPEC-451` Nr. 4, `SPEC-253` Nr. 10 | Gruppe B (Kennung angefragt) | nein |
| R-6 | `slice-041` §3 Nr. 8 | `open-iam-provisioning` · `OrderProcessor.kt` Z. 128 bis 129 | verlorene Anlage endet `QUARANTINED` mit `SCOPE_VIOLATION`; ohne `lockShared`, `recordCreation` | `SPEC-365` | Gruppe B (Kennung angefragt) | nein |
| R-7 | `slice-041` §3 Nr. 10 | `blf-persistence-postgresql` · `PostgresStores.kt` Z. 457 `bind`, Z. 268 `get` | Werte als Text, Zeit in ms, JSON als Text; `get` sperrt keinen fehlenden Schlüssel | `SPEC-470` Nr. 4, `SPEC-446` Nr. 3 d) | Gruppe A (Kennung angefragt) | nein |
| R-9 | `slice-041` §3 Nr. 14; Review F-1 | `open-iam-provisioning` · `OrderProcessor.kt` Z. 131 `it !in ref.mapping.positiveList` | Positivliste nach Gleichheit von `TargetGrant` | `SPEC-452` Nr. 2 e) | [`slice-051`](../planning/open/slice-051-provisionierung-schreibt-ihr-audit.md) | nein |
| R-10 | `slice-041` §3 Nr. 15; Review F-10 | `open-iam-provisioning` · `OrderStateMachine.kt` Z. 11 `LEASE`, Z. 64 | Lease wird während der Bearbeitung nicht verlängert | `SPEC-119` Nr. 3 | [`slice-054`](../planning/open/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) | nein |
| R-12 | `slice-042` §3; Review F-5 (a) | `blf-api` · `Process.kt` Z. 81 `class CommandRejected` | Abweisung als Ausnahme mit Ereignis statt nach Vertrag | `SPEC-401` Nr. 3 | [`slice-052`](../planning/open/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-13 | `slice-042` §3; Review F-5 (b) | `blf-model` · `RulePackage.kt` Z. 118 `val COMMANDS` | Felder der Befehle als feste Tabelle statt aus `ProcessDeclarations` | `SPEC-457` | [`slice-052`](../planning/open/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-14 | `slice-042` §3; Review F-5 (c) | `open-iam-access` · `AssignmentGate.kt` Z. 164, 181 | `RoleAssignmentChanged.v1` ohne `validFrom` | `SPEC-465` Nr. 4 | [`slice-055`](../planning/open/slice-055-audit-ereignis-nach-der-spezifikation.md) | teilweise: Z. 45 nennt „Gültigkeit“ |
| R-15 | `slice-042` §3; Review F-5 (d) | `blf-process` · `ProcessKernel.kt` Z. 178 `records.find(tx, tenantId, TABLE, due)` | Übernahme fälliger Instanzen ohne `EXCLUSIVE` | `SPEC-454` Nr. 11 | Gruppe C (Kennung angefragt) | nein |
| R-16 | `slice-042` §3; Review F-5 (e) | `open-iam-access` · `AssignmentGate.kt` Z. 111 `end` | `END_ASSIGNMENT` ohne Sperre der Identität; Sperre statt `assignmentRevision` | `SPEC-309` Nr. 3 a) | Gruppe C (Kennung angefragt) | ja, Z. 45 |
| R-17 | `slice-042` §3 | `blf-process` · `ProcessKernel.kt` Z. 138, 177, 184 `toEpochMilli` | Zeit in ms, Kennungen und `UUID` als Text | `SPEC-454` Nr. 11, `SPEC-268` | Gruppe A (Kennung angefragt) | nein |
| R-18 | `slice-042` §3, Fortgeschrieben | `blf-api` · `Process.kt` Z. 41 `StepEvaluation.evaluate` | ohne Parameter `correlationId` | `SPEC-457` | [`slice-052`](../planning/open/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-19 | `slice-040` §3 | `blf-rules` · `RuleChecker.kt` Z. 99, 168 | `RULE_PACKAGE_REJECTED` für Gültiges außerhalb der gelesenen Teilmenge | `SPEC-460`, `SPEC-461` Nr. 1, 3 bis 5 | Gruppe D (Kennung angefragt) | teilweise: Z. 118 nennt die Teilmenge |
| R-20 | `slice-040` §3 | `blf-catalog` · `RulePackageCatalog.kt` Z. 184 `standContent` | Laden scheitert ohne Ereignis | `SPEC-041` i) | Gruppe D (Kennung angefragt) | nein |
| R-21 | `slice-040` §3 | `blf-engine` · `RecalculationRunner.kt` Z. 67 | andere Arbeit endet mit `SCHEMA_VALIDATION_FAILED` | `SPEC-486` | Gruppe D (Kennung angefragt) | nein |
| R-23 | `slice-042` §7 Nr. 2, `slice-044` Nr. 1; Nachtrag F-23 | `blf-process` · `ProcessKernel.kt` Z. 214 `is Step.ApplyCommand` | wertet beim Befehl nicht unter Sperre neu aus; Abweichung erst ab Annahme | `SPEC-462` Nr. 2 c) | `slice-057` (bedingt; Datei legt w1 an) | nein |

Gruppen ohne Kennung: A Werte und Typen der Datenhaltung (Umfang `wave-003-persistenz`); B Konto und Sollzustand der
Provisionierung; C Sperren an Prozess-Läufer und Zuweisung; D Prüfungen von Kern und Regelpaket.

## Verifikation (nach Auflösung)

- [ ] Jeder Punkt ist aufgelöst und in der Geschichte vermerkt.
- [ ] Je Punkt ein Fall, rot unter Mutation (Review des Folge-Slice).
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md), Restliste |
