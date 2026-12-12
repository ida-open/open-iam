# Slice slice-395: Logik der Referenzanwendung aus dem Durchstich ziehen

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
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-395`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `referenzanwendung` führt (9 `@Test` in 5 Klassen), läuft gegen Fakes
in `make test` seines Moduls und nicht mehr im Quellsatz `durchstich`. Der Slice ist ein Folge-Slice von `slice-385` aus
dem Schnitt je Modul in §3 von `slice-383`. Welche Stufe ein Fall hat, auch ein übernommener, folgt dem Ergebnis zu R-6
in §4 und steht je Fall in §3 („Stufe je Fall“); ein Fall der Stufe E2E bleibt im Durchstich bei `slice-389`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (`slice-384`, `slice-387`, `slice-388` und die
  Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul mit WIP-Limit eins
  (`tools/repo/coverage/untergrenzen.txt`, `SPEC-539`); ein Hinweis von `make coverage-check` auf eine höhere
  Untergrenze bleibt stehen.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice; ein
  Fall, der ihn bräuchte, bleibt bis dahin im Durchstich und steht in §6.
- Keine E2E-Fälle — `slice-389`.
- Keine Unit-Fälle anderer Module — `slice-385` und die übrigen Folge-Slices nach dem Schnitt von `slice-383`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Jeder Fall aus §3 hat seine Stufe nach dem Ergebnis zu R-6 in §4 (Tabelle „Stufe je Fall“): ein Unit-Fall läuft
      in `make test` gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt, außer die Tabelle nennt ihn zugleich
      E2E; ein Fake eines Ports mit Vertragsfällen im Testkit besteht sie (Nr. 1 a)). Jeder E2E-Fall steht wortgleich
      in §3 von [slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md). Beleg: Verifikation
      DoD
      Nr. 1, Umzugsbilanz `PASS` (§7).
- [x] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung; je Fall wird eine Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet,
      in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); jede Zelle „gehalten von“ über Verdrahtung
      belegt eine Mutation der Komposition, die den Fall gegen PostgreSQL rot macht. Beleg: §3 „Mutationen“, V1 bis V3
      der Verifikation (§7).
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
      Beleg: §7 „Belege mit Commit“.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Beleg: §7 „Review“.
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags. Beleg: §7 „Doku-Update“.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag. Beleg: §7 „Lerneintrag“.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen). Beleg: §7 „Risiken aus §6“.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/` | update | `BasiskompositionTest`: vier Konfigurationsfälle |
| `blf/core/blf-policy/src/test/` | update | `RightsChangeGuardTest`: zwei Fälle zum Kontext `PROCESSING` |
| `blf/testing/blf-testing/src/test/` | neu | `ModellKatalogTest` und `ModellWelt`: sechs Modellfälle |
| `blf/testing/blf-testing/build.gradle.kts` | update | `testImplementation(project(":blf-policy"))` |
| `referenzanwendung/src/durchstich/` | update, entfernt | verlagerte Fälle verlassen den Quellsatz; Helfer ohne Aufrufer entfallen |
| `docs/plan/planning/open/slice-389-…` | update | Träger der E2E-Fälle nennt sie in §3 |
| `harness/sensors/durchstich.md`, `docs/developer/bauen-und-testen.md` | update | Sätze zu den umgezogenen Fällen (`AGENTS.md` §4); die Zeile `make test` in `harness/README.md` nennt Modell, Ladeaudit und Policy schon |
| `docs/reviews/` | neu | Review und Verifikation |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- Die Datei-Liste je Modul übernimmt der Lauf aus der Zuordnungstabelle von `slice-383`; Reihenfolge: Core vor Adapter
  vor Referenzanwendung, im Core das Modul mit den meisten Unit-Fällen zuerst.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.
- Je Modul ein Commit; ein Modul, dessen Fälle nicht in den Lauf passen, wird zum Folge-Slice (§4).
- Schnitt nach dem Ergebnis zu R-6 in §4, je Fall nach seiner Bindung: allein Kern-Module in den Test-Task von
  `blf-testing`; Komposition oder IAM-Modul neben einem weiteren Modul ohne Port mit Vertragsfällen nach
  `referenzanwendung/src/test/`; Verdrahtung von `Basiskomposition` oder ein gebundenes Double außerhalb von
  `blf-testing` und den IAM-Modulen: E2E, bleibt im Durchstich für `slice-389` und steht mit Grund in §7.
- Übernommen aus `slice-392` (umgestuft von Unit `blf-process`, die Zusicherung bindet `open-iam-access`,
  `blf-engine` und den Prozesskern), aus `ProzessTest`: „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent
  in Huellform, Zuweisung und Entzug“.
- Übernommen aus `slice-394` (umgestuft von Unit `open-iam-access` bzw. `open-iam-identity`: der Fall bindet neben
  der Logik seines Moduls die Komposition, die Engine oder das andere Modul, nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit des Moduls): `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen prüfen das halboffene
  Intervall vor dem Arbeiter“, „Vormerkungen stammen aus den Access-Sätzen des Mandanten“, „Owner-Paare bleiben bei
  mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“; `AccessSourcesContractDurchstichTest`
  „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“; `PrincipalIdentityDurchstichTest` „fachliche
  Personenanlage schreibt Objekt und Lifecycle einmalig“, „direkte Organisationsanlage wird ohne Fachänderung erfasst“,
  „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“, „geführtes Attribut bleibt
  unverändert und die freie Änderung hält die Person des Principals fest“, „Objektlesepfad verwendet die Zuordnung und
  erfasst Abweisungen am Mandanten“, „Lesesicht bindet Typregistratur und listet die registrierte Relation“,
  „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“. Die beiden ersten halten
  zugleich den Weg der Rollen- und der Vormerkungsquelle über die Komposition und PostgreSQL, die die Kataloge in
  `open-iam-access` nicht prüfen, und die Zustandsfilter beider Quellen (`ENDED` der Rollen; `valid_to` und
  `state == SCHEDULED` der Vormerkungen), die die Kataloge nicht anlegen; die Filter halten in `make test` zusätzlich
  zwei Fälle von `AccessSourcesContractTest`. Die Fälle lesen die Tabellen von `open-iam-identity`; deren
  Schemaressource lädt das Double erst mit
  [slice-406](../done/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md).
- Zu klären, aus der Verifikation von slice-404: `blf_record_values` in
  `referenzanwendung/src/durchstich/resources/META-INF/open-iam/schema/durchstich-record-values.yaml` deklariert einen
  Index über `json` ohne `type: equality`. Das gebundene Double des `RecordStore` weist diese Form beim Laden ab
  (`SPEC-446` Nr. 3 f)), und die Spec nennt für den Adapter keine Ordnung von `json` in einem solchen Index. Zieht ein
  Fall mit dieser Deklaration in eine Unit-Stufe, entscheidet dieser Slice über die Deklaration oder geht an den
  Architect. Dieselbe Datei führt `tenant_id` in allen sechs Tabellen ohne `max_length: 64` und verletzt damit
  `SPEC-256` Nr. 11; das Double weist sie schon daran ab (Prüfung des Architects in §4 von
  [slice-406](../done/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md)).
- Übernommen aus `slice-402`, nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit eines Kern-Moduls (Katalog mit Compiler, Policy, Objektport oder Engine), oder sie prüfen die
  Verdrahtung in `Basiskomposition`, die sich ohne PostgreSQL nicht bauen lässt. Die Fälle stehen mit voller Prüfung
  im Durchstich, bis dieser Slice sie umzieht:

  | Fall | gebunden |
  |---|---|
  | `TenantModelPostgresTest` „ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“ | Modellkatalog, Compiler, Objektport |
  | `TenantModelPostgresTest` „Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung“ | Modellkatalog, Compiler, `app.policy.check` (`blf-policy`) |
  | `TenantModelPostgresTest` „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“ | Modellkatalog, `app.policy.decide` (`blf-policy`), Objektport, Audit der Komposition |
  | `TenantModelPostgresTest` „Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ | Modellkatalog, Policy |
  | `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | Katalog, `blf-policy`, Engine |
  | `TenantPolicyRuleDurchstichTest` „fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad“ | Katalog, `blf-policy`, Engine |
  | `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette“ | `Basiskomposition`: Katalog und Engine; nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an |
  | `NeuberechnungTest` „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“ | `Basiskomposition`: Katalog und Engine; nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an |
  | `TenantAllowlistPostgresTest` „Mandanten gesperrt, geloescht und getrennt“ | `Basiskomposition`: `TenantAllowlist` mit `initialized::get`; nach `close()` ist `allowlistPort` `NOT_INITIALIZED` |
  | `TenantAllowlistPostgresTest` „Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln“ | `Basiskomposition`: Parameter `allowlist` als Altschlüssel des Katalogs |
- Übernommen aus `slice-403`, nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) keine Unit der Engine (Modellkatalog und `blf-policy`), dazu die Verdrahtung in `BlfModelComposition`. Die
  Fälle stehen mit voller Prüfung im Durchstich, bis dieser Slice sie umzieht:

  | Fall | gebunden |
  |---|---|
  | `ModelRecalculationPostgresTest` „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ | Modellkatalog, Schreibrecht des Modells aus `blf-policy`, Sperrfolge der SQL-Anweisungen der Abweisung (Rechtezähler `SHARED` vor dem Kettenkopf) |
  | `ModelRecalculationPostgresTest` „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ | Integritätsprüfung der Quittung im Modellkatalog, Rechtequelle der Komposition (`POLICY_UNAVAILABLE` ohne Modell), Audit der Komposition |

- Ebenfalls aus `slice-403`: Drei Fälle laufen dort als Unit-Fall in `blf-testing` und prüfen im Durchstich die
  Verdrahtung in `Basiskomposition`, die kein anderer Fall hält. Nach dem Ergebnis zu R-6 a) in §4 sind sie E2E; sie
  stehen in §3 von [slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md), nicht hier.

### Stufe je Fall

Startstand der Quelle ist `main` `3ced2ce65`; jede Zusicherung wird gegen `git show` dieses Stands gelesen. Gelesen
wurden `SPEC-542` Anm. 10 Nr. 1, `SPEC-061`, `SPEC-386` Nr. 7 b), `SPEC-388` Nr. 1 a), `SPEC-041`, `SPEC-336` und
`SPEC-494`. Der Schnitt folgt dem Ergebnis zu R-6 in §4: Die Stufe folgt aus dem, was die Zusicherung bindet.

- **Unit `referenzanwendung`** (`referenzanwendung/src/test/`, Klasse `BasiskompositionTest`): Prüfungen von
  Konfiguration und Installationswerten, die `Basiskomposition` vor der ersten Verbindung abweist. Die Verbindung ist
  ein Lambda, das scheitert; kein Port mit Vertragsfällen wird gebaut.
- **Unit `blf-policy`** (Test-Task von `blf-policy`, Klasse `RightsChangeGuardTest`): Die zwei Fälle zum Kontext
  `PROCESSING` rufen allein `ModelRightsChangeGuard.check`; ihre Zusicherung ist Logik eines Moduls (`SPEC-386`
  Nr. 7 b), `SPEC-388` Nr. 1 a)). Ihr Ort ist der eigene Test-Task des Moduls, nicht `blf-testing`: Sie binden kein
  zweites Modul. Die Doubles sind die von `GuardWorld`, Ports ohne Vertragsfälle des Testkits.
- **Unit `blf-testing`** (Test-Task von `blf-testing`, neue Klasse `ModellKatalogTest` über einer Welt
  `ModellWelt`): Die sechs Modellfälle binden allein Module des Kerns: `RulePackageCatalog` (`blf-catalog`) mit
  `TenantModelPolicy` (`blf-policy`) als Compiler, für zwei Fälle dazu `ObjectComponent` (`blf-engine`), `SchemaQuery`
  (`blf-catalog`), `DefaultAuthorizationStep` und `ChainedAuditWriter` (`blf-security`). Ports mit Vertragsfällen
  kommen aus den Test-Fixtures (`MemoryUnitOfWork`, `MemoryRecordStore` über den Schemaressourcen des Klassenpfads,
  `MemoryTenantRegistry`, `MemoryCounterStore`, `MemoryAuditLog` und `MemoryAuditChainStore` über `SatzWelt`,
  `MemoryObjectStore`, `MemoryOutboxStore`, `MemoryCommandStore`, `MemoryPolicyData` mit `PolicyDataSourceContract`);
  lokal sind allein Ports ohne Vertragsfälle: `AuthorizationStep` (ein Schritt, der einen Kontext mit Identität ohne
  Audit abweist; das Audit der Komposition hält der Durchstich) und `AuditWriter` mit eingespieltem Fehler.
  `blf-testing` bekommt `testImplementation(project(":blf-policy"))`; die Allowlist von `make architecture-check`
  führt die Kante schon.
- **E2E, bleibt im Durchstich, Träger
  [slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md)** (wortgleich in §3 dort): jeder
  Fall,
  der die Verdrahtung einer Komposition prüft und dessen Verdrahtung kein verbliebener Fall hält, und jeder Fall, der
  Logik eines IAM-Moduls neben einem weiteren Modul prüft und dafür Ports mit Vertragsfällen braucht (Akzeptierte
  Negative in §4).

| Fall | Stufe | Grund |
|---|---|---|
| `BetreibergebundenesKeycloakZielTest` „doppelte Ziel-IDs werden vor der Betreiberübergabe abgewiesen“ | Unit `referenzanwendung` | Abweisung im Bau der Komposition vor Datenhaltung und Provider |
| `ProzessBrokerDurchstichTest` „Broker-Prozessbetrieb verlangt einen Intake vor dem Start“ | Unit `referenzanwendung` | Bindungsprüfung vor der ersten Verbindung |
| `ProzessKorrelationDurchstichTest` „ungueltige Installationswerte erreichen die Datenhaltung nicht“ | Unit `referenzanwendung` | Installationswert `CORRELATION_ID_TOKEN_MAX_LENGTH` (`SPEC-494`) vor der ersten Verbindung |
| `RegistryObjectPortDurchstichTest` „Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung“ | Unit `referenzanwendung` | Startprüfung der Registrierung vor der ersten Verbindung |
| `ProzessRechtePostgresTest` „im Kontext PROCESSING ist das Verlaengern einer Zuweisung mit erlaubtem Berechtigungsnamen kein Beenden“ | Unit `blf-policy` | Logik des Wächters |
| `ProzessRechtePostgresTest` „im Kontext PROCESSING laesst der Rechtevergleich allein das Beenden zu“ | Unit `blf-policy` | Logik des Wächters |
| `TenantModelPostgresTest` „Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung“ | Unit `blf-testing` | Katalog und Compiler |
| `TenantModelPostgresTest` „Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ | Unit `blf-testing` | Reihenfolge im Katalog; die Abweisung der Identität durch die Komposition hält ein verbliebener Fall |
| `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | Unit `blf-testing` | Katalog und Compiler; die Quelle baut keine Komposition |
| `TenantPolicyRuleDurchstichTest` „fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad“ | Unit `blf-testing` | wie davor |
| `TenantModelPostgresTest` „ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“ | Unit `blf-testing`, dazu E2E | Logik in Katalog, Policy, Objektport und Kette; im Durchstich bleibt die Ladeabweisung über den Objektport der `BlfModelComposition` |
| `TenantModelPostgresTest` „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“ | Unit `blf-testing`, dazu E2E | wie davor, dazu der Schemaport der Komposition |
| `ProzessRechtePostgresTest` „die Verarbeitung weist einer fremden Identitaet die Rolle zu, der eigenen nicht“ | E2E | Zuweisungsschranke aus `open-iam-access` mit Prozesskern, Wächter und Meldung an den Sollzustand über `Basiskomposition`; braucht Ports mit Vertragsfällen |
| `ProzessRechtePostgresTest` „die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt“ | E2E | wie davor; hält den Wächter der Komposition mit Rollen- und Personenquelle |
| `ProzessRechtePostgresTest` „eine Erlaubnis mit dem Berechtigungsnamen der Rolle ist kein Verbot, die eigene Zuweisung endet“ | E2E | wie davor |
| `ProzessTest` „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent in Huellform, Zuweisung und Entzug“ | E2E | `open-iam-access`, Engine und Prozesskern über `Basiskomposition`; braucht Ports mit Vertragsfällen |
| `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“ | E2E | Rollenquelle aus `open-iam-access` über die Komposition und PostgreSQL |
| `AccessReadDurchstichTest` „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ | E2E | Vormerkungsquelle über die Komposition und PostgreSQL |
| `AccessReadDurchstichTest` „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ | E2E | `open-iam-identity` und `open-iam-access` über die Komposition |
| `AccessSourcesContractDurchstichTest` „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“ | E2E | Quellen der Komposition gegen PostgreSQL |
| `PrincipalIdentityDurchstichTest` „fachliche Personenanlage schreibt Objekt und Lifecycle einmalig“ | E2E | `open-iam-identity` mit Engine über `Basiskomposition` |
| `PrincipalIdentityDurchstichTest` „direkte Organisationsanlage wird ohne Fachänderung erfasst“ | E2E | wie davor |
| `PrincipalIdentityDurchstichTest` „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“ | E2E | wie davor |
| `PrincipalIdentityDurchstichTest` „geführtes Attribut bleibt unverändert und die freie Änderung hält die Person des Principals fest“ | E2E | wie davor |
| `PrincipalIdentityDurchstichTest` „Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten“ | E2E | wie davor |
| `PrincipalIdentityDurchstichTest` „Lesesicht bindet Typregistratur und listet die registrierte Relation“ | E2E | wie davor |
| `PrincipalIdentityDurchstichTest` „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ | E2E | wie davor |
| `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette“ | E2E | Verdrahtung von Katalog und Engine in `Basiskomposition`; Logik in `RulePackageRejectionTest` |
| `NeuberechnungTest` „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“ | E2E | wie davor, dazu der Rechtezähler der Komposition |
| `TenantAllowlistPostgresTest` „Mandanten gesperrt, geloescht und getrennt“ | E2E | `TenantAllowlist` mit `initialized::get` in `Basiskomposition`; Logik in `TenantAllowlistCatalogTest` |
| `TenantAllowlistPostgresTest` „Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln“ | E2E | Parameter `allowlist` als Altschlüssel des Katalogs; Logik in `TenantAllowlistCatalogTest` |
| `ModelRecalculationPostgresTest` „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ | E2E | Sperrfolge der SQL-Anweisungen der Abweisung (Rechtezähler `SHARED` vor dem Kettenkopf) über `BlfModelComposition` |
| `ModelRecalculationPostgresTest` „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ | E2E | Rechtequelle der `BlfModelComposition` (`POLICY_UNAVAILABLE` ohne Modell) und ihr Audit |

Zur Frage aus der Verifikation von slice-404 (`durchstich-record-values.yaml`): Kein Fall mit dieser Deklaration zieht
in eine Unit-Stufe; die Deklaration bleibt im Quellsatz, den
[slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md) überführt, und die Frage geht mit
ihm
dorthin (§3 dort).

Zusicherungen, die die Unit-Fälle halten, und ihre Entsprechung:

| Fall | Zusicherung des Durchstich-Falls | Entsprechung |
|---|---|---|
| Doppelte Ziel-IDs | zwei Ziele `keycloak` gleicher Kennung: `CONNECTOR_CONFIGURATION_INVALID`, ohne Verbindung und ohne Provider | Ziel, gleicher Aufruf |
| Broker-Prozessbetrieb | `processEventsFromBroker` ohne Intake: `InitializationFailed` mit `PORT_NOT_CONFIGURED` und Port `MessageIntakePort`, ohne Verbindung | Ziel, gleicher Aufruf |
| Installationswerte | `35`, `129` und `keine-zahl`: `INSTALLATION_CONFIGURATION_INVALID` mit Parameter `CORRELATION_ID_TOKEN_MAX_LENGTH`, ohne Verbindung | Ziel, gleicher Aufruf |
| Provisionierungstyp | Registrierung mit dem Provisionierungstyp ohne Wächter: `PORT_NOT_CONFIGURED` mit Port `DerivedEffectGuard`, ohne Verbindung | Ziel, gleicher Aufruf |
| Verlängern | aktives Modell, Verbot nennt `reports.export`, die Rolle trägt `reports.read`: Verlängern im Kontext `PROCESSING` ist `Reject(POLICY_UNAVAILABLE)`, Beenden derselben Zuweisung durch den Handelnden der eigenen Identität `Allow({0})` | Ziel über `GuardWorld`; Modell und Rollen der Komposition im Rest |
| Allein das Beenden | ohne Handelnde ist das Beenden `Allow({})`; Relation, Objekt, Rolle, Vermerk, neue Zuweisung, Zuordnung, Principal-Zuordnung, schon beendete Zuweisung, Anfrage und Ausnahme daneben sind je `Reject(POLICY_UNAVAILABLE)` | Ziel, alle zehn Abwandlungen |
| Historische Signaturen | ein Autorenentwurf ohne Freigabe besteht `check` mit allen Prüffällen; nach Austausch der Signatur des Erstellers in der Quittung ist `check` `RejectedModelLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` und dem Digest des Stands; kein aktives Modell | Ziel; die Quittung ändert `ModellWelt.changeReceipt`, eine Kopie von `KatalogWelt.changeReceipt`, im Satzspeicher |
| Aktivierungsform | ohne Recht `ACCESS_DENIED`, mit Identität `IDENTITY_CONTEXT_MISMATCH`, mit Recht und ungültigen Feldern `SCHEMA_VALIDATION_FAILED`, unbekannte Version `RULE_PACKAGE_INTEGRITY_FAILED`; Nachweis mit ungültiger Fassung der Freigaberegel `SCHEMA_VALIDATION_FAILED` mit Audit `RECEIVED` und Digest; aktives Modell unverändert | Ziel; die Abweisung der Identität liefert der lokale Schritt wie die Komposition |
| Dezimalgrenze | vier Prüffälle mit `10000.00` und `0.001` in `amount` und `amounts` bei `@Decimal(precision = 6, scale = 2)`: `checkCandidate` nennt genau einen Inhaltsfehler mit Feldpfad, `submit` ist `RULE_PACKAGE_REJECTED` | Ziel, Typ über `TypeRegistry.register` |
| Relationsziel | ohne und mit leerem `target`: genau der Inhaltsfehler `POLICY_RELATION_TARGET_MISSING` mit Regel und Feldpfad, `submit` mit demselben Code und Regel und Pfad in der Meldung | Ziel |
| Defekter Inhalt | Inhalt der Quittung des aktiven Stands ersetzt: Objektlesen `POLICY_UNAVAILABLE`, genau ein Audit `LOADED` mit Korrelation des Aufrufs, Akteur `system`/`catalog`, Grund `RULE_PACKAGE_INTEGRITY_FAILED`, Digest, ohne Autor; aktiver Digest unverändert; scheitert das Audit, `PERSISTENCE_UNAVAILABLE` und kein zweites `LOADED` | Ziel über `ObjectComponent`, `DefaultAuthorizationStep` und `decideForAuthorization` |
| Fremder Nachweis | Geltungsraum der gespeicherten Signaturen ersetzt: `decide` ist `FAILED` mit `POLICY_UNAVAILABLE` und abgewiesenem Stand; Objektlesen und Schemaliste je `POLICY_UNAVAILABLE` mit je einem `LOADED` mit Grund `RULE_PACKAGE_SCOPE_MISMATCH` und ihrer Korrelation; aktiver Digest unverändert | Ziel über `ObjectComponent` und `SchemaQuery` |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `BetreibergebundenesKeycloakZielTest` „doppelte Ziel-IDs werden vor der Betreiberübergabe abgewiesen“ | `BasiskompositionTest` „doppelte Ziel-IDs werden vor der Betreiberübergabe abgewiesen“ | Ziel hält alles |
| `ProzessBrokerDurchstichTest` „Broker-Prozessbetrieb verlangt einen Intake vor dem Start“ | `BasiskompositionTest` „Broker-Prozessbetrieb verlangt einen Intake vor dem Start“ | Ziel hält alles |
| `ProzessKorrelationDurchstichTest` „ungueltige Installationswerte erreichen die Datenhaltung nicht“ | `BasiskompositionTest` „ungueltige Installationswerte erreichen die Datenhaltung nicht“ | Ziel hält alles |
| `RegistryObjectPortDurchstichTest` „Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung“ | `BasiskompositionTest` „Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung“ | Ziel hält alles |
| `ProzessRechtePostgresTest` „im Kontext PROCESSING ist das Verlaengern einer Zuweisung mit erlaubtem Berechtigungsnamen kein Beenden“ | `RightsChangeGuardTest` „im Kontext PROCESSING ist das Verlaengern einer Zuweisung mit erlaubtem Berechtigungsnamen kein Beenden“ | `ProzessRechtePostgresTest` „die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt“ |
| `ProzessRechtePostgresTest` „im Kontext PROCESSING laesst der Rechtevergleich allein das Beenden zu“ | `RightsChangeGuardTest` „im Kontext PROCESSING laesst der Rechtevergleich allein das Beenden zu“ | `ProzessRechtePostgresTest` „die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt“ |
| `TenantModelPostgresTest` „Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung“ | `ModellKatalogTest` „Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung“ | `TenantModelPostgresTest` „ausgeliefertes Modell und Compiler entscheiden mit dem echten Objektwert“ |
| `TenantModelPostgresTest` „Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ | `ModellKatalogTest` „Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“ | `TenantModelPostgresTest` „Fehler bei Prueffaellen Identitaet und Audit aendern den Modellstand nicht“ · `TenantModelPostgresTest` „ausgeliefertes Modell und Compiler entscheiden mit dem echten Objektwert“ |
| `TenantPolicyRuleDurchstichTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | `ModellKatalogTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | Ziel hält alles |
| `TenantPolicyRuleDurchstichTest` „fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad“ | `ModellKatalogTest` „fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad“ | Ziel hält alles |

### Durchsicht der Verdrahtung

Je entferntem Quellfall: über welchen Weg er die Logik erreichte und welche Zusicherung über eine Komposition er
hielt. Jede Zelle „gehalten von“ über Verdrahtung belegt eine Mutation der Komposition, die den genannten Fall gegen
PostgreSQL rot macht (Tabelle Mutationen).

| Quellfall | Weg im Durchstich | Zusicherung über die Komposition | gehalten von |
|---|---|---|---|
| vier Konfigurationsfälle | Konstruktor von `Basiskomposition`, Verbindung scheitert | Prüfung im Konstruktor; das Ziel ruft denselben Konstruktor | Ziel |
| Verlängern | `rightsChangeGuard` der `Basiskomposition` | Wächter mit Modell aus dem Katalog, Rollenquelle aus `open-iam-access`, Personenquelle aus `open-iam-identity` | `ProzessRechtePostgresTest` „die Verarbeitung beendet …“ |
| Allein das Beenden | `rightsChangeGuard` der `Basiskomposition` | wie davor | `ProzessRechtePostgresTest` „die Verarbeitung beendet …“ |
| Historische Signaturen | `app.policy.check` der `BlfModelComposition` | `TenantModelPolicy` liest Kandidaten über `catalog.modelCandidate` | `TenantModelPostgresTest` „ausgeliefertes Modell und Compiler …“ |
| Aktivierungsform | `app.catalog` der `BlfModelComposition` | Katalog mit `IdentityFreeAuthorization` und dem Audit der Komposition | `TenantModelPostgresTest` „Fehler bei Prueffaellen …“ (Identität), „ausgeliefertes Modell …“ (Audit `RECEIVED`) |
| Dezimalgrenze, Relationsziel | `TenantPolicyGraphFixture` baut Katalog und Policy direkt | keine | — |

### Mutationen

Je Zeile eine Mutation, einzeln angewandt im Wegwerfbaum des Stands `c79de83e1`, danach zurückgesetzt. Unit: Test-Task
mit Filter auf den Fall. Verdrahtung: Durchstich-Klasse mit Filter auf den Fall gegen PostgreSQL aus Compose; der
Basislauf derselben sechs Fälle ohne Mutation endet grün (ProzessRechte 2, TenantModel 4).

| Mutation | Stelle | Fall | Ergebnis |
|---|---|---|---|
| Doppelte `targetId` nicht prüfen | `Basiskomposition.binden` | `BasiskompositionTest` „doppelte Ziel-IDs …“ | rot |
| Brokerbindung nicht prüfen | `Basiskomposition` `init` | `BasiskompositionTest` „Broker-Prozessbetrieb …“ | rot |
| `CorrelationIdForm(null)` statt des Installationswerts | `Basiskomposition` | `BasiskompositionTest` „ungueltige Installationswerte …“ | rot |
| Typ `account` nicht prüfen | `Basiskomposition` `init` | `BasiskompositionTest` „Provisionierungstyp …“ | rot |
| `after?.ended == true` entfällt | `ModelRightsChangeGuard.endsAssignmentsOnly` | `RightsChangeGuardTest` „… Verlaengern …“ | rot |
| `accessException == null` entfällt | `ModelRightsChangeGuard.endsAssignmentsOnly` | `RightsChangeGuardTest` „… allein das Beenden zu“ | rot |
| Ladefehler des aktiven Modells als `null` | `RulePackageCatalog.activeModel` | `ModellKatalogTest` „ein defekter …“ | rot |
| Kandidat ohne Prüfung der Signaturen | `RulePackageCatalog.modelCandidate` | `ModellKatalogTest` „Compiler …“ | rot |
| `RULE_PACKAGE_INTEGRITY_FAILED` statt `RULE_PACKAGE_SCOPE_MISMATCH` | `PackageApprovals.checkBinding` | `ModellKatalogTest` „ein fremder …“ | rot |
| Form vor der Erlaubnis | `RulePackageCatalog.activate` | `ModellKatalogTest` „Aktivierungsform …“ | rot |
| Grenze für Dezimallisten entfällt | `ModelCaseReader.attributes` | `ModellKatalogTest` „signierte Modellprüffälle …“ | rot |
| Leeres Ziel ohne `MissingRelationTarget` | `ModelPackageReader.restrictedTarget` | `ModellKatalogTest` „fehlendes und leeres …“ | rot |
| Rollenquelle ohne nicht beendete Zuweisungen | `Basiskomposition.rightsGuard` | `ProzessRechtePostgresTest` „die Verarbeitung beendet …“ | rot |
| `modelCandidate` liefert `null` | `BlfModelComposition` | `TenantModelPostgresTest` „ausgeliefertes Modell …“ | rot |
| Katalog mit `DefaultAuthorizationStep` ohne `IdentityFreeAuthorization` | `BlfModelComposition` | `TenantModelPostgresTest` „Fehler bei Prueffaellen …“ | rot |
| Audit des Katalogs schreibt nichts | `BlfModelComposition` | `TenantModelPostgresTest` „ausgeliefertes Modell …“ | rot |
| Audit des Objektports schreibt nichts | `BlfModelComposition` | `TenantModelPostgresTest` „ein defekter …“ (bleibt E2E) | rot |

Die Rollenquelle ohne nicht beendete Zuweisungen lässt `ProzessRechtePostgresTest` „eine Erlaubnis …“ grün; der Fall
hält deshalb keine Zelle.

Fälle des Quellsatzes `durchstich` je berührter Klasse, `3ced2ce65` → `c79de83e1`: `BetreibergebundenesKeycloakZielTest`
3 → 2, `ProzessBrokerDurchstichTest` 3 → 2, `ProzessKorrelationDurchstichTest` 5 → 4,
`RegistryObjectPortDurchstichTest` 3 → 2, `ProzessRechtePostgresTest` 8 → 6, `TenantModelPostgresTest` 13 → 11,
`TenantPolicyRuleDurchstichTest` 5 → 3; im Quellsatz 218 → 208.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Dazu hat der Architect R-6 a) bis c) aus §3 von
`slice-383` beantwortet: was `SPEC-542` Anm. 10 Nr. 1 für einen Test mehrerer Module ohne Testumgebung, für einen Test
zweier Adapter ohne Core und für ein Werkzeug der Referenzanwendung gegen PostgreSQL ohne Core sagt. Läuft neben
`slice-384`, `slice-385`, `slice-386`, `slice-387`, `slice-388` und den übrigen Folge-Slices, soweit die Module
verschieden sind. Für die aus `slice-394` übernommenen Fälle, die Tabellen von `open-iam-identity` lesen, liegt
[slice-406](../done/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md) in `done/`.

**Ergebnis der Prüfung (Architect, 2026-12-12): aus Spec und ADRs ableitbar, keine Folge-ADR, keine Präzisierung der
Spezifikation.** Grundlage ist `SPEC-542` Anm. 10 Nr. 1 nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1: Jeder Test gehört genau einer Stufe an, und sie
folgt aus dem, was er bindet. a) ist ohne Testumgebung; b) ist genau ein Adapter gegen sein System ohne Komposition, und
Nr. 2 lässt die Konfiguration mit `:referenzanwendung`, einem Projekt des Core oder einem zweiten Adapter im Klassenpfad
scheitern. Was mit Testumgebung weder a) noch b) ist, ist E2E; so schließt Nr. 1 c) selbst („weder a) noch b) und damit
E2E“).

- **R-6 a), mehrere Module ohne Testumgebung: Unit.** Ohne System ist es nicht b), ohne Testumgebung nicht c). „Gegen
  Fakes“ gilt für Ports und Systeme: Ein Port mit Vertragsfällen im Testkit läuft gegen sein gebundenes Double, echte
  Klassen der gebundenen Module sind zulässig. Den Ort lassen Nr. 1 a) (letzter Satz) und
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) offen; er folgt aus den zulässigen Kanten, als Test-Task von `make test`, der alle gebundenen Module sieht:
  - Allein Module unter `blf/core/`: der Test-Task von `blf-testing`. Er bindet jedes Kern-Modul ein und sieht die
    gebundenen Doubles.
  - Mit der Komposition oder mit einem IAM-Modul neben einem weiteren Modul: der Test-Task von `referenzanwendung`
    (`referenzanwendung/src/test/`, gestempelt). Die gebundenen Doubles erreicht er nicht: `SPEC-061` lässt die Kante
    auf die Test-Fixtures von `blf-testing` allein den vier IAM-Modulen der Anwendungsschicht zu. Dort ist ein Fall
    Unit, wenn er keinen Port mit Vertragsfällen im Testkit braucht, etwa die Prüfungen von Konfiguration und
    Installationswerten unter `U ref`.
  - `Basiskomposition` baut ihre Adapter selbst über JDBC (`PostgresUnitOfWork`, `PostgresRecordStore` und weitere);
    ohne PostgreSQL entsteht sie nicht, und eine Naht dafür ist ein Umbau des Hauptcodes (§1). Ein Fall, dessen
    Zusicherung die Verdrahtung in `Basiskomposition` ist, bindet Core, Persistenzadapter und PostgreSQL: **E2E** nach
    Nr. 1 c). Er bleibt im Quellsatz `durchstich`, den Nr. 9 für E2E offenhält, fährt an der Closure nach
    [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) mit und gehört zu
    `slice-389`.
- **R-6 b), zwei Adapter ohne Core gegen eine Testumgebung: E2E**, wenn die Zusicherung beide bindet. Wegen der
  Testumgebung ist es nicht a), wegen des zweiten Adapters nicht b). Ist der zweite nur Startbedingung der Komposition
  (Kante 5 in §3 von `slice-383`), entfällt er mit ihr: Die Integration des genannten Adapters lädt keine Komposition.
  Im Bestand bindet kein Fall zwei Adapter.
- **R-6 c), Werkzeug der Referenzanwendung gegen PostgreSQL ohne Core: E2E.** Wegen der Testumgebung ist es nicht a);
  das Werkzeug liegt in `referenzanwendung/src/main/`, und Nr. 2 lässt `:referenzanwendung` im Klassenpfad der
  Integration scheitern, also nicht b). Dazu passt Nr. 7: Jede Datei unter `referenzanwendung/` löst die E2E aus, eine
  Änderung am Werkzeug fährt die Targets, die es prüfen. Integration wird ein solcher Fall erst, wenn die Logik in das
  Adapter-Projekt zieht wie beim Upgrade des Berechnungsstands; das ist nicht Gegenstand dieses Slice. Die sechs Fälle
  der Upgrade-Werkzeuge aus `slice-383` gehören zu `slice-389`.

Akzeptierte Negative:

- Der Wortlaut von Nr. 1 c) nennt allein „Core und mindestens ein Adapter“; b) und c) oben folgen aus der
  Geschlossenheit der Stufen, nicht aus einem eigenen Satz. Die Spezifikation bleibt so, weil kein Fall im Bestand zwei
  Adapter bindet, die Werkzeuge an Nr. 2 eindeutig scheitern und die Zuordnung darüber hinaus das Review hält
  (Nr. 11). Eine Präzisierung mit eigener ADR wird fällig, wenn eine solche Zuordnung bestritten wird.
- Ein Fall, dessen Zusicherung Logik eines IAM-Moduls mit einem weiteren Modul ist und ein gebundenes Double braucht,
  hat in `make test` keinen Ort. Er bleibt im Durchstich und ist dort nach seiner Bindung E2E. Ein Ort mit Doubles im
  Test-Task von `referenzanwendung` lockert `SPEC-061` und braucht nach `AGENTS.md` §3.6 eine ADR; sie wird fällig,
  wenn ein Slice einen solchen Fall in `make test` braucht.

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
- Der Dezimalfall in `ModellKatalogTest` erwartet den Feldpfad `…attributes.amounts`; nennt der Pfad nach `SPEC-387`
  Nr. 9 b)(1) das Listenelement, wird die Erwartung beim Zusammenführen angepasst.
- Ein verlagerter Fall hebt die Zeilenabdeckung eines Moduls, dessen Slice in `wave-011-testabdeckung` noch aussteht;
  dessen Ist beim Start ist höher als im Plan genannt.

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

- **Was hat funktioniert:** Zehn Fälle des Quellsatzes `durchstich` laufen in `make test`: vier Prüfungen von
  Konfiguration und Installationswerten in `BasiskompositionTest` (`referenzanwendung`), zwei Wächterfälle im Kontext
  `PROCESSING` in `RightsChangeGuardTest` (`blf-policy`), vier Modellfälle in `ModellKatalogTest` (`blf-testing`, mit
  `ModellWelt` über die gebundenen Doubles). Zwei weitere Fälle stehen als „Unit, dazu E2E“ in beiden Stufen. Im
  Quellsatz 218 → 208 `@Test`, Umzugsbilanz bilanzpflichtig 10, Befunde 0. Kein `src/main` im Diff; neu ist allein die
  Kante `testImplementation(project(":blf-policy"))` in `blf-testing`. Die 23 Fälle der Stufe E2E stehen wortgleich in
  §3 von [slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md).
- **Was ging anders als geplant:** Nichts an Schnitt oder Stufen. Die Zelle „eine Erlaubnis …“ von
  `ProzessRechtePostgresTest` strich der Implementer vor dem Review, weil ihr Halter unter der Mutation der
  Rollenquelle grün blieb (§3 „Mutationen“).
- **Mutationen:** Unit B1 bis B4, G1, G2, M1 bis M6 und Verdrahtung K1 bis K5 im Wegwerfbaum des Stands `c79de83e1`,
  alle rot in ihrem Fall (§3). Dazu die Verifikation auf `e5c858fff`: V1 (`principalLinks.isEmpty()` in
  `ModelRightsChangeGuard.endsAssignmentsOnly` entfällt) rot in `RightsChangeGuardTest` „im Kontext PROCESSING …“;
  V2 (Grenze in `ModelCaseReader.attributes` nur für Listen) rot in `ModellKatalogTest` „signierte Modellprüffälle …“;
  V3 (Personenquelle in `Basiskomposition.rightsGuard` leer) rot in `ProzessRechtePostgresTest` „die Verarbeitung
  beendet …“ gegen PostgreSQL. V3 belegt die Personenquelle der Wächter-Zellen, K1 die Rollenquelle (Review I-3).
  Commit der Mutationstabelle (Review I-6): `c79de83e1` ist Vorfahr des Zweigs; es gibt kein Rebase, der Zweig geht
  mit `--no-ff` nach `main`, der Commit liegt damit auf dem Hauptzweig.
- **Doku-Update:** `harness/sensors/durchstich.md` und `docs/developer/bauen-und-testen.md`; die Zeile `make test` in
  `harness/README.md` nennt Modell, Ladeaudit und Policy schon. Kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-395-review.md), nicht merge-blockierend. F-1 (MEDIUM,
  `harness/sensors/durchstich.md` rechnete die Snapshot-Grenzen der Prüffälle weiter dem Durchstich zu) behoben, die
  Klasse vollständig nachgelesen; F-2 (LOW, `OhneIdentitaet` behauptete Gleichheit mit der Komposition), F-3 (LOW,
  Plan nannte andere Doubles als der Code), F-4 (LOW, KDoc nannte den Mandanten) behoben; I-5 umgesetzt; I-1 bis I-4,
  I-6 angenommen (I-4 und I-6 unten). Finding-Klassen: Sensor-Zeile nicht nachgezogen · Kommentar nennt eine
  Gleichheit, die nur zum Teil gilt · Plan nennt andere Doubles als der Code · Test-KDoc nennt eine Prüfung, die der
  Fall nicht hat.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-395-verifikation.md), nichts blockiert. V-1
  (drei Integrationsstempel ungültig) erledigt durch `make integration-test`, Stempel in `7d80e5e19`; V-2 (`main`
  weitergegangen) erledigt durch den Merge und die Läufe unten; I-1 angenommen, an slice-389.
- **Belege mit Commit:** `main` (`bfa8af1f8`) in `91e765656` gemergt, ohne Konflikt; der Merge bringt allein
  Planungsdokumente von slice-360. Auf `91e765656` mit Speicherdeckel: `make gates` Exit 0, 2 min 12 s, ohne geänderten
  Stempel. Danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), vor jedem Lauf kein anderes
  `make durchstich*` und kein `make integration-test*`: `make durchstich` Exit 0, 171 Fälle, 0 rot, 4 min 28 s;
  `make durchstich-keycloak` Exit 0, 12 Fälle, 1 min 14 s (daneben liefen zwei fremde `make gates`);
  `make durchstich-ganzer-weg` Exit 0, 1 Fall, 1 min 3 s; `make contract-test` Exit 0, 556 Fälle PASS, 20 s;
  `make integration-test` Exit 0, 5 Einheiten PASS, Archiv, Persistenz und Keycloak-Connector gelaufen, 3 min 28 s
  (davor wartete der Lauf auf ein fremdes `make durchstich`); `make stempel-check` Exit 0, 30 s, es nennt keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel. Der Arbeitsbaum trug dabei allein die Register-Einträge
  dieses Commits. `make gates` auf dem Endstand im Commit danach.
- **Risiken aus §6:**
  - Ein Fake weicht vom Adapter ab: **entfallen** — kein eigener Fake eines Ports mit Vertragsfällen; lokal sind allein
    `AuditWriter` und `AuthorizationStep` ohne Vertragsfälle (Review I-2), und das Audit der Abweisung, in dem
    `OhneIdentitaet` von der Komposition abweicht, hält der Fall im Durchstich (F-2).
  - Der Umzug verliert eine Zusicherung: **entfallen** — Review las jede Zusicherung der zehn Quellfälle gegen ihr
    Ziel ohne Verlust; jede Rest-Zelle über die Verdrahtung belegt eine Mutation gegen PostgreSQL (K1 bis K5, V3).
  - Feldpfad der Dezimalliste nach `SPEC-387` Nr. 9 b)(1): **weiter offen** — übergeben an
    [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md); slice-360 hält die Erwartung
    `….attributes.amounts` aus `ModellKatalogTest` dort fest (Review I-4).
  - Ein verlagerter Fall hebt die Zeilenabdeckung eines Moduls mit ausstehendem Slice der Testabdeckung:
    **eingetreten** — die Konfigurationsfälle decken in `stempel/test-referenzanwendung-jdk21.abdeckung` weitere
    Zeilen von `Basiskomposition`; [slice-351](../open/slice-351-basiskomposition-der-referenzanwendung-abdecken.md)
    liegt in `open/` und misst sein Ist beim Start. Keine Untergrenze angehoben, `make coverage-check` 0 Module unter
    der Untergrenze.
- **Lerneintrag (bestätigte Regel, Kandidat; Wiederholung einer verkörperten Klasse):**
  - Die Regel „Rest-Zelle über Verdrahtung durch Mutation belegen“, Kandidat aus slice-403 und hier DoD Nr. 2, hat
    gegriffen: Die Klasse „Abdeckung beim Umzug verloren“ trat nicht wieder auf, und der Implementer strich eine Zelle,
    deren Halter unter der Mutation grün blieb, bevor das Review sie sah. Nicht verkörpert; der Stand steht in
    `state.md` des Eintrags, die Entscheidung gehört in den Lese-Schritt der Closure der Welle.
  - „Sensor-Zeile nicht nachgezogen“ trat zum dritten Mal in dieser Welle auf (slice-402 F-2, slice-403 F-5, hier
    F-1), obwohl `AGENTS.md` §4 die Regel seit slice-321 auf die Sensor-Beschreibung schärft. Die Durchsetzung ist
    allein das Review; benannt als Lücke: Kein Lauf hält die Sätze einer Sensor-Beschreibung gegen die Fälle, die ein
    Slice umzieht. Nicht verkörpert.
- **Beobachtungs-Register:** Evidenz `slice-395` zu `BEO-ALL/target-zeile-hinter-dem-inhalt`
  ([Eintrag](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/observation.md)) für F-1;
  `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` ohne Evidenz, `state.md` vermerkt, dass die Mutationsregel hier
  ohne Befund blieb.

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
