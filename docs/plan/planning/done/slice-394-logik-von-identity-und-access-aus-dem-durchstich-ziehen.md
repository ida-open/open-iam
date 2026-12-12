# Slice slice-394: Logik von Identity und Access aus dem Durchstich ziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang Schritt 4) ·
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) (Nr. 2) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-394`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `open-iam-identity` und `open-iam-access` führt (17 `@Test` in 3
Klassen) und der nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 Unit seines Moduls ist, läuft gegen die gebundenen Doubles in `make test` seines Moduls und nicht mehr im
Quellsatz `durchstich`; jeder übrige Fall bleibt dort und hat in §3 seinen Träger. Der Slice ist ein Folge-Slice von
`slice-385` aus dem Schnitt je Modul in §3 von `slice-383`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (`slice-384`, `slice-387`, `slice-388` und die
  Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`. **Ausnahme:** `AccessSourcesContractTest` „Rollenquelle übergeht beendete Zuweisungen“ und
  „Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“. Sie schließen die Lücke aus Review F-2: Nach
  dem Umzug hielt kein Fall in `make test` die Zustandsfilter von `RecordEffectiveRoles` und `RecordPlannedAccess`,
  weil die Kataloge nur geplante Sätze ohne Ende anlegen. Nachgetragen an der Closure (Verifikation V-1).
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul mit WIP-Limit eins
  (`tools/repo/coverage/untergrenzen.txt`, `SPEC-539`); ein Hinweis von `make coverage-check` auf eine höhere
  Untergrenze bleibt stehen.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice; ein
  Fall, der ihn bräuchte, bleibt bis dahin im Durchstich und steht in §6.
- Keine E2E-Fälle — `slice-389`.
- Keine Unit-Fälle anderer Module — `slice-385` und die übrigen Folge-Slices nach dem Schnitt von `slice-383`.
- Keine Fälle, die neben der Logik ihres Moduls die Komposition, die Engine oder das andere Modul binden — nach
  Nr. 2 c) der ADR keine Unit des Moduls; sie übernehmen
  [slice-395](../open/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) und
  [slice-389](../open/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md) (§3).
- Keine Fälle von `open-iam-identity` und keine Kante in dessen Build-Datei — das Double des `RecordStore` weist die
  Schemaressource des Moduls beim Laden ab (Schlüssel allein aus `tenant_id`), und eine neue Form des Doubles ist
  nach §1 kein Umzug; sie trägt
  [slice-406](../in-progress/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Modul `open-iam-access`: Jeder Fall, den §3 als „Unit access“ stuft, läuft in `make test` des Moduls gegen die
      gebundenen Doubles und ist aus dem Quellsatz `durchstich` entfernt (Nr. 1 a)). Jeder übrige der 17 Fälle aus
      `slice-383`, darunter die Fälle von `open-iam-identity` (§1), bleibt dort und nennt in §3 seinen Träger.
- [x] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung; je Fall wird eine Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet,
      in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-access/build.gradle.kts` | update | Kante `testImplementation(testFixtures(project(":blf-testing")))` ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 a)) |
| `iam/application/open-iam-access/src/test/kotlin/io/github/pt9912/openiam/iam/access/AccessMemory.kt` | neu | gebundene Doubles `MemoryRecordStore` (Schemaressource des Moduls), `MemoryObjectStore`, `MemoryUnitOfWork`; zählt die Aufrufe der Quelle |
| `iam/application/open-iam-access/src/test/kotlin/io/github/pt9912/openiam/iam/access/AccessSourcesContractTest.kt` | neu | ISO-01 der Rollen- und der Vormerkungsquelle, Zustandsfilter beider Quellen |
| `iam/application/open-iam-access/src/test/kotlin/io/github/pt9912/openiam/iam/access/RoleResponsibilitiesTest.kt` | neu | Abweisung nicht kanonischer Owner-Paare |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/AccessReadDurchstichTest.kt`, `AccessSourcesContractDurchstichTest.kt` | update | verlagerte Fälle und Helfer ohne Aufrufer entfernt |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` (Zeile `make test`), `harness/sensors/durchstich.md` | update | Ort der Kataloge |
| `docs/plan/planning/open/slice-395-…`, `slice-389-…`, `slice-406-…` (neu), `docs/plan/planning/wave-012-teststufen.md` | update, neu | Träger der Fälle, die bleiben |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

### Lauf: Stufe je Fall

Stand der Quelle ist `main` `6094ebf52`. Gelesen wurden Nr. 1 und Nr. 7 von
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), Nr. 2 bis 4 von
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
`SPEC-304` Nr. 1 (`ISO-01`), `SPEC-308` Nr. 1 b) (`owners` kanonisch), `SPEC-388` Nr. 1 e), `SPEC-542` Anm. 10 und
`SPEC-544` Anm. 11, die drei Durchstich-Klassen, `Basiskomposition.accessReads` und `identityReads`, die
Quellen von `open-iam-access` und `open-iam-identity` und `RecordDeclarations` der Test-Fixtures. Der Diff ändert
keine Spec-Stelle.

Zwei Befunde des Laufs bestimmen den Schnitt:

- **Die Kante löst Gradle auf** (Risiko 3 aus
  [slice-404](../done/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md)): `:open-iam-access:test` übersetzt
  gegen `testFixturesJar` von `blf-testing` und sieht dessen Hauptquellen mit den Vertragsfällen.
- **Das Double lädt die Schemaressource von `open-iam-identity` nicht.** `RecordDeclarations.load()` bricht ab mit
  „`iam_org_revision`: Primärschlüssel ohne tenant_id an erster Stelle oder ohne fachliche Spalte“; dieselbe Form
  (`primary_key: [tenant_id]`) tragen `iam_principal_state`, `iam_tenant_time_zone` und `iam_source_revision`. Damit
  lädt kein Test-Task, der `open-iam-identity` auf dem Klassenpfad hat, das Double. Träger:
  [slice-406](../in-progress/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md).

Stufe nach Nr. 1 von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und Nr. 2 von
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md);
„Unit access“ zieht in diesem Slice um, alle übrigen bleiben im Durchstich und haben den genannten Träger, der den Fall
in §3 namentlich führt:

| Durchstich-Fall | Stufe | Grund | Träger |
|---|---|---|---|
| `AccessSourcesContractDurchstichTest` „Rollenquelle hält den ISO-01-Katalog in PostgreSQL“ | Unit access | Vertragsfall des Ports gegen `RecordEffectiveRoles` | dieser Slice |
| … „Vormerkungsquelle hält den ISO-01-Katalog in PostgreSQL“ | Unit access | Vertragsfall des Ports gegen `RecordPlannedAccess` | dieser Slice |
| `AccessReadDurchstichTest` „Owner-Paare verlangen die kanonische Schreibweise“ | Unit access (Inventur: identity) | die Abweisung liegt in `RoleResponsibilities` vor jedem Aufruf von `RoleOwnerSource` | dieser Slice |
| … „Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“ | Unit `referenzanwendung` | bindet die Anträge über `Basiskomposition.accessReads` und liest Tabellen von identity | `slice-395` |
| … „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ | Unit `referenzanwendung` | `PORT_NOT_CONFIGURED` der Komposition, Anträge über sie | `slice-395` |
| … „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ | Unit `referenzanwendung` | `RoleOwnerSource` der Komposition über identity | `slice-395` |
| `AccessSourcesContractDurchstichTest` „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“ | Unit `referenzanwendung` | Owner über identity, verbunden in der Komposition | `slice-395` |
| `PrincipalIdentityDurchstichTest` „fachliche Personenanlage schreibt Objekt und Lifecycle einmalig“ | Unit `referenzanwendung` | Objektport der Engine mit Berechtigung | `slice-395` |
| … „direkte Organisationsanlage wird ohne Fachänderung erfasst“ | Unit `referenzanwendung` | Objektport der Engine, Audit | `slice-395` |
| … „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“ | Unit `referenzanwendung` | Objektport der Engine, Audit | `slice-395` |
| … „geführtes Attribut bleibt unverändert und die freie Änderung hält die Person des Principals fest“ | Unit `referenzanwendung` | Objektport der Engine, Audit, Outbox | `slice-395` |
| … „Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten“ | Unit `referenzanwendung` | Audit der Abweisung in `ReferenceIdentityReads` | `slice-395` |
| … „Lesesicht bindet Typregistratur und listet die registrierte Relation“ | Unit `referenzanwendung` | `PORT_NOT_CONFIGURED` der Komposition, Objektport der Engine | `slice-395` |
| … „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ | Unit `referenzanwendung` | Audit der Abweisung in `ReferenceIdentityReads` | `slice-395` |
| … „gewöhnliche Relation wartet auf Revision und legt den Ruheeintrag im Commit ab“ | E2E | Wartekante einer zweiten Transaktion in PostgreSQL über die Engine | `slice-389` |
| … „Ruhenssicht bewahrt die Stellung nach dem Umhängen und liefert Relationen in Eingabereihenfolge“ | Unit identity | `RecordPrincipalIdentity`, `RecordDormancy`; Double lädt das Schema nicht | `slice-406` |
| … „Objektlesepfad verlangt die erfasste Mandantenzeitzone“ | Unit identity | `RecordIdentityDirectory` über `RecordPrincipalIdentity.resolve`; Double lädt das Schema nicht | `slice-406` |

Doubles: `MemoryRecordStore`, `MemoryObjectStore` und `MemoryUnitOfWork` aus den Test-Fixtures, je mit Vertragsfällen
in `MemoryContracts`. Kein eigener Fake eines Ports: `OpenAccessRequests` und `RoleOwnerSource` sind Schnittstellen des
Moduls ohne Vertragsfälle; die Zählung in `AccessMemory` ist ein Verzierer, der an die Doubles weiterreicht, wie die
Zählung der JDBC-Anweisungen im Durchstich.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `AccessSourcesContractDurchstichTest` „Rollenquelle hält den ISO-01-Katalog in PostgreSQL“ | `AccessSourcesContractTest` „Rollenquelle hält den ISO-01-Katalog über den Satzspeicher der Schemaressource“ | `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“ (Weg über Komposition und PostgreSQL, Filter `ENDED`) |
| `AccessSourcesContractDurchstichTest` „Vormerkungsquelle hält den ISO-01-Katalog in PostgreSQL“ | `AccessSourcesContractTest` „Vormerkungsquelle hält den ISO-01-Katalog über den Satzspeicher der Schemaressource“ | `AccessReadDurchstichTest` „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ (Weg über Komposition und PostgreSQL, Filter `valid_to` und `state == SCHEDULED`) |
| `AccessReadDurchstichTest` „Owner-Paare verlangen die kanonische Schreibweise“ | `RoleResponsibilitiesTest` „Owner-Paare verlangen die kanonische Schreibweise“ | `AccessReadDurchstichTest` „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ |

**Zusicherungen und Entsprechung.** Die Kataloge kommen aus dem Testkit (`EffectiveRoleSourceContract`,
`PlannedRelationSourceContract`, `ISO-01` nach `SPEC-304` Nr. 1); der Ziel-Fall fährt denselben Katalog mit
demselben Aufbau der Fixture, nur über die Doubles statt über PostgreSQL.

| Fall | Zusicherung des Durchstich-Falls | Entsprechung |
|---|---|---|
| Rollenquelle | `effective` vor, am und nach Beginn und Ende, unter A und B; `unended` mit Zuweisungen und offenem Antrag je Mandant; Identität allein in B, unbekannte Identität leer; abweichender Mandant `ScopeViolation` ohne Datenzugriff und ohne Kennung in der Meldung | Ziel, identischer Katalog; Datenzugriff gezählt an `RecordStore` und `ObjectStoreReads` statt an JDBC-Anweisungen |
| Rollenquelle | Anträge erreichen die Quelle über `Basiskomposition.accessReads(governance = true, …)`; Lesen über den Adapter von PostgreSQL | Rest: `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen …“ (`OpenAssignRequest` über die Komposition, Lesen über PostgreSQL) |
| Vormerkungsquelle | vorgemerkte und beantragte Relationen je Mandant, Ausschluss des eigenen Antrags, Identität allein in B, unbekannte Identität; abweichender Mandant ohne Datenzugriff | Ziel, identischer Katalog |
| Vormerkungsquelle | Anträge über die Komposition, Lesen über PostgreSQL | Rest: `AccessReadDurchstichTest` „Vormerkungen stammen …“ (gebundene Anträge, `PORT_NOT_CONFIGURED`, `TransactionFailed` `UNAVAILABLE`) |
| Vormerkungsquelle | Filter `valid_to` und `state == SCHEDULED`: der Katalog legt nur geplante Vormerkungen ohne Ende an und prüft sie nicht | Rest: `AccessReadDurchstichTest` „Vormerkungen stammen …“ (`ENDED`, `ACTIVE`, abgelaufen, am Ende); zusätzlich `AccessSourcesContractTest` „Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“ |
| Rollenquelle | Filter `ENDED`: der Katalog legt nur geplante Zuweisungen an und prüft ihn nicht | Rest: `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen …“ (`ENDED`); zusätzlich `AccessSourcesContractTest` „Rollenquelle übergeht beendete Zuweisungen“ |
| kanonische Schreibweise | Owner-Eintrag `["…", "…"]` mit Leerzeichen nach dem Komma (`SPEC-308` Nr. 1 b)): `ownersOf` wirft `BlfException` `POLICY_UNAVAILABLE` | Ziel, gleicher Eintrag, gleiche Erwartung |
| kanonische Schreibweise | Owner-Liste der Rolle über PostgreSQL und die Komposition gelesen; das Ändern der Rolle über `PostgresRegisteredObjectStore` war Aufbau, keine Zusage über Access | Rest: `AccessReadDurchstichTest` „Owner-Paare bleiben …“ (Owner-Liste über PostgreSQL und die Komposition) |

**Mutation je Fall** (DoD Punkt 2): in einem Wegwerf-Arbeitsbaum des committeten Stands, je Mutation ein Lauf von
`:open-iam-access:test` mit `--tests` der beiden Klassen; Erwartung: der genannte Fall rot. Die Mutation trifft
Produktionscode, den auch der Durchstich-Fall ausführt. Gelaufen auf `1f962ae3b`:

| Mutation | Stelle | Ergebnis |
|---|---|---|
| Ende des Intervalls geschlossen (`at <= validTo`) | `RecordEffectiveRoles.effective` | rot: Rollenquelle („effective unter A am Ende“) |
| Mandantenprüfung nach dem ersten Datenzugriff | `RecordEffectiveRoles.effective` | rot: Rollenquelle („Datenzugriff vor der Abweisung“) |
| Mandantenprüfung entfernt | `RecordPlannedAccess.planned` | rot: Vormerkungsquelle („Datenzugriff vor der Abweisung“) |
| ausgeschlossener Antrag nicht weitergegeben | `RecordPlannedAccess.planned` | rot: Vormerkungsquelle („planned ohne die gemeinsame Anfrage“) |
| Vergleich mit der kanonischen Schreibweise entfernt | `RoleOwnerPrincipal` | rot: „Owner-Paare verlangen die kanonische Schreibweise“ |
| Filter `valid_to` abgelaufener Vormerkungen entfernt | `RecordPlannedAccess.planned` | grün: der Katalog führt keine abgelaufene Vormerkung, der Durchstich-Fall führte denselben Katalog; kein Verlust, Lücke des Testkits (§6) |

Nach dem Review, gelaufen auf `bae3ef31e` mit den Fällen „Rollenquelle übergeht beendete Zuweisungen“ und
„Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“:

| Mutation | Stelle | Ergebnis |
|---|---|---|
| Filter `valid_to` abgelaufener Vormerkungen entfernt | `RecordPlannedAccess.planned` | rot: „Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“ |
| Ende der Vormerkung geschlossen (`at <= valid_to`) | `RecordPlannedAccess.planned` | rot: derselbe Fall |
| Filter `state == SCHEDULED` entfernt | `RecordPlannedAccess.planned` | rot: derselbe Fall |
| Filter `ENDED` entfernt | `RecordEffectiveRoles.entries` | rot: „Rollenquelle übergeht beendete Zuweisungen“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Läuft neben `slice-384`, `slice-385`, `slice-386`,
`slice-387`, `slice-388` und den übrigen Folge-Slices, soweit die Module verschieden sind. Dazu liegt
[slice-404](../done/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md)
in `done/`.
Diese Bedingung ist erfüllt: slice-404 ist geschlossen, der Start ist frei. Die Kante
`testImplementation(testFixtures(project(":blf-testing")))` setzt dieser Slice in die Build-Datei von `open-iam-access`
([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 a): mit dem Slice, der die Fälle des Moduls umzieht); die von `open-iam-identity` setzt `slice-406`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Gegenstand eines Moduls passt nicht in den Lauf; dann
  teilt der Planner nach Modulen.
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger (Architect bzw.
  eigener Slice), und der Fall bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die drei Durchstich-Targets enden auf dem Closure-Stand mit Exit
0, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fake weicht vom Adapter ab, und der verlagerte Fall prüft das Verhalten des Fakes statt der Zusage; bis die
  Integration seines Adapters dieselben Vertragsfälle fährt, sieht das kein Lauf.
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Outbox im selben Fall).
- Ein verlagerter Fall hebt die Zeilenabdeckung eines Moduls, dessen Slice in `wave-011-testabdeckung` noch aussteht;
  dessen Ist beim Start ist höher als im Plan genannt.
- Die Reste der verlagerten Kataloge (Weg über die Komposition und PostgreSQL) halten Durchstich-Fälle, die
  `slice-395` übernimmt; zieht `slice-395` sie um, ohne den Weg über PostgreSQL zu halten, fehlt er.
- Das Double weist mit der Schemaressource von `open-iam-identity` eine weitere Form ab, die ein Modul deklariert; ob
  damit der Re-Evaluierungs-Trigger von
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  („ein drittes Mal“) erreicht ist, prüft der Architect vor dem Start von `slice-406`.
- Die Kataloge legen nur geplante Sätze ohne Ende an; die Zustandsfilter von `RecordPlannedAccess` (`valid_to`,
  `state == SCHEDULED`) und von `RecordEffectiveRoles` (`ENDED`) prüfen sie nicht. Im Durchstich halten sie
  `AccessReadDurchstichTest` „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ bzw. „Rollen aus
  Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“; in `make test` halten sie die beiden Fälle
  „Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“ und „Rollenquelle übergeht beendete
  Zuweisungen“ (Mutationen in §3 rot). Fälle im Testkit für diese Filter sind nicht Gegenstand dieses Slice.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** Die Kante auf die Test-Fixtures von `blf-testing` löst Gradle in `open-iam-access` auf
  (Risiko 3 von [slice-404](../done/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md) entfallen). Drei Fälle
  ziehen aus dem Quellsatz `durchstich` in `make test` von `open-iam-access` und fahren dort denselben Katalog des
  Testkits gegen die gebundenen Doubles; die Umzugsbilanz zählt 3 bilanzpflichtige Fälle ohne Befund (1975 → 1977
  Fälle, zwei davon neu). Die 14 übrigen Fälle stehen wortgleich bei ihren Trägern slice-395, slice-389 und
  slice-406.
- **Was ging anders als geplant:** Das Review fand, dass nach dem Umzug kein Fall in `make test` die Zustandsfilter
  der beiden Quellen hielt (F-2). Die Nacharbeit fügte zwei Fälle hinzu, obwohl §1 neue Fälle ausschloss, und zog §3
  erst nach dem Code nach (`bae3ef31e` vor `cd973b05a`); §1 blieb stehen, bis die Verifikation es fand (V-1). Der
  Operator nahm die beiden Fälle als Ausnahme an; §1 trägt sie seit der Closure mit Begründung. Das Double des
  `RecordStore` weist die Schemaressource von `open-iam-identity` ab; dessen Fälle trägt slice-406.
- **DoD-Belege:**
  - Umzug (DoD 1): `AccessSourcesContractTest` (zwei Kataloge, zwei Filterfälle) und `RoleResponsibilitiesTest` in
    `make test` (`test-open-iam-access-jdk21`/`-jdk25` `PASS` im Lauf von `make gates` unten), aus dem Quellsatz
    `durchstich` entfernt (`make durchstich` 214 Fälle statt 217). Träger der übrigen 14 in §3 „Stufe je Fall“.
  - Kein Verlust (DoD 2): Tabelle „Fall → Ziel“ und Zusicherungstabelle in §3; Mutationen M1 bis M5 und N1 bis N4
    des Implementers, V1 bis V4 der Verifikation auf `15df4fd26` in einem Wegwerf-Arbeitsbaum, je genau ein Fall rot.
  - `make gates` und Läufe der Closure: unten.
- **Doku-Update:** `docs/developer/bauen-und-testen.md`, `harness/README.md` (Zeile `make test`),
  `harness/sensors/durchstich.md`.
- **Review:** [Review](../../../reviews/2026-12-12-slice-394-review.md), nachgearbeitet in `bae3ef31e` (Code) und
  `cd973b05a` (Pläne).
  - F-1 (MEDIUM, DoD-Zeile sagt zu, was der Plan ausschließt): behoben, die Zeile nennt allein `open-iam-access`.
  - F-2 (LOW, Restträger einer Zusicherung nicht benannt): behoben, zwei Filterfälle in `make test`, Halter in §3
    und §6.
  - F-3 (LOW, Abhängigkeit in §3 genannt, im Start-Trigger nicht): behoben, §4 von
    [slice-395](../open/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) verlangt slice-406 in
    `done/`.
  - F-4 (LOW, Kommentar nennt einen Gegenstand, den die Stelle nicht hat): behoben im KDoc.
  - F-5 (INFO, Verzierer statt Fake): ohne Handlung.
  - F-6 (INFO, Diagnose der Abweisung trägt; Sichtung in slice-406 nachholen): behoben, §8 von slice-406 sichtet.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-394-verifikation.md), DoD am Code erfüllt.
  - V-1 (LOW, §1 schließt neue Fälle aus, die Nacharbeit liefert zwei): behoben an der Closure, Ausnahme in §1 nach
    Entscheidung des Operators.
  - V-2 (INFO, Risiko 3 eingetreten): Ausgang unten.
  - V-3 (INFO, Zusicherungszeile „geändert“ ohne Halter): behoben, die Zeile in §3 nennt das Lesen als Zusicherung
    und das Ändern als Aufbau.
- **Belege mit Commit:** `git merge main` ohne Änderung, `main` bei `6094ebf52` = Basis des Zweigs. Alle Läufe auf
  `52da8c6fc`, nacheinander, mit `systemd-run … MemoryMax`:
  - `make gates` (12G) Exit 0 in 128 s: `contract-test` 556 Fälle `PASS`, `umzugsbilanz` `PASS` mit 3
    bilanzpflichtigen Fällen und 0 Befunden, `stempel-check` gültig, `open-iam-access` Zeilen 86.9 %.
  - `make durchstich` (8G) Exit 0 in 292 s, 214 Fälle, 0 rot.
  - `make durchstich-keycloak` (8G) Exit 0 in 74 s, 12 Fälle, 0 rot.
  - `make durchstich-ganzer-weg` (8G) Exit 0 in 58 s, 1 Fall.
  - `make contract-test` (8G) Exit 0 in 24 s, 556 Fälle `PASS`, übernommen.
  - `make stempel-check` (8G) Exit 0 in 31 s, keine Integrations- oder Generator-Einheit ohne gültigen Stempel;
    `make integration-test` lief deshalb nicht.
- **Risiken aus §6:**
  - Fake weicht vom Adapter ab: **entfallen** — die Fälle laufen gegen die gebundenen Doubles; `AccessMemory` reicht
    jeden Aufruf unverändert weiter (Review F-5).
  - Umzug verliert eine Zusicherung: **entfallen** — Zusicherungstabelle in §3, Umzugsbilanz ohne Befund,
    Verifikation DoD 2.
  - Zeilenabdeckung steigt über den Plan: **eingetreten** — `open-iam-access` 86.9 % bei Untergrenze 55 %; der
    Hinweis auf 85 % bleibt nach §1 stehen (V-2).
  - Reste der Kataloge über Komposition und PostgreSQL: **weiter offen** bis
    [slice-395](../open/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md), dessen §3 die Halter
    nennt.
  - Abweisung der Schemaressource von `open-iam-identity` und Re-Evaluierungs-Trigger von
    [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md):
    **weiter offen** bis
    [slice-406](../in-progress/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md); der Architect
    prüft den Trigger vor dessen Start.
  - Zustandsfilter ohne Fall im Katalog: **eingetreten** (Review F-2) und für die Quellen von `open-iam-access`
    behoben durch die beiden Filterfälle; die Lücke im Katalog des Testkits steht unten als Lerneintrag.
- **Lerneintrag (benannte Spec-Lücke):** Die Modulverträge `EffectiveRoleSource` und `PlannedRelationSource`
  (`SPEC-388` Nr. 1) sagen nicht beendete Zuweisungen bzw. vorgemerkte Zugriffe vor ihrem Ende zu; ihre Fälle nach
  `SPEC-304` Nr. 1 prüfen allein `ISO-01` und legen nur geplante Sätze ohne Ende an. Eine eigene Umsetzung ohne
  Zustandsfilter besteht den Katalog. Die Fälle in `open-iam-access` halten allein die ausgelieferte Umsetzung.
  Träger: keiner; ein Folge-Slice in `open/` oder die Annahme ist eine Entscheidung des Operators.
- **Beobachtungs-Register:**
  - Evidenz `slice-394` zu `BEO-ALL/plan-nach-code`
    ([Eintrag](../observations/BEO-ALL/plan-nach-code/observation.md)): Code der Nacharbeit vor §3, §1 bis zur
    Closure unverändert (V-1). **Dritter Beleg, die Schwelle 3 ist erreicht**; den Ausgang setzt der Lese-Schritt der
    Closure von `wave-012-teststufen`.
  - Evidenz `slice-394` zu `BEO-ALL/fake-eines-ports-ohne-vertragslauf`
    ([Eintrag](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/observation.md)): `SingleTable` und
    `Relations` in `RecordIdentityDirectoryTest` von `open-iam-identity`; Träger slice-406. Zwei Belege.
  - Neu: `BEO-ALL/double-weist-deklarierte-form-ab`
    ([Eintrag](../observations/BEO-ALL/double-weist-deklarierte-form-ab/observation.md)), ein Beleg.
  - Evidenz `slice-394` zu den verkörperten Einträgen `BEO-ALL/dod-sagt-ungebautes-zu` (F-1),
    `BEO-ALL/tragende-stelle-ohne-fall` (F-2) und `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-4). F-3 hat keinen
    passenden Eintrag; behoben, kein neuer.
  - `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (Sichtung §8): kein Beleg, die Umzugsbilanz hält den Umzug.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — der dritte Liefer-Punkt;
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall mit Wechselwirkung der Worker bleibt E2E;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fakes mit Fäden; verkörpert und zu beachten:
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`.

Alle berührten Sub-Areas GF.
