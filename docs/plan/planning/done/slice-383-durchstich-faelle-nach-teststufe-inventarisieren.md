# Slice slice-383: Durchstich-Fälle nach Teststufe inventarisieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](wave-012-teststufen.md).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (§Übergang, Schritt 2; Nr. 7) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** — (das Ergebnis steht in diesem Plan, nicht in der Spezifikation).

**Verantwortlich:** Claude (Zweig `slice-383`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Datei des Quellsatzes `durchstich` der Referenzanwendung hat ihre Stufe nach Nr. 1 von
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) mit einem Satz Grund, die Fixtures, die ein Fall außerhalb
seiner Stufe liest, sind gelistet, und eine Regel beim Start eines Slice lässt jeden Plan, der neue Fälle im Quellsatz
`durchstich` plant, deren Stufe nennen. Das Ergebnis steht in §3 dieses Plans und bestimmt die Schnitte von
`slice-384`, `slice-385`, `slice-387`, `slice-388` und `slice-389`. Der Slice ist ein Planner-Durchgang ohne Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Umzug eines Tests und keine Änderung an Code oder Testdatei — die Umzüge tragen `slice-384`, `slice-385`,
  `slice-387`, `slice-388` und `slice-389`; getrennt bleiben Zuordnung und Umzug je für sich prüfbar.
- Keine Zuordnung in der Spezifikation — die ADR legt das Ergebnis in den Slice-Plan; es ist ein Zeitstand, der mit den
  Umzügen verschwindet.
- Keine Bewertung der Fälle über die Stufe hinaus (Lücke, Doppelung, schwache Zusicherung) — die Abdeckung der
  Festlegungen trägt `slice-342`; ein Befund steht in §6 mit Träger, nicht als Änderung.
- Keine Dauer als Schwelle — die Messung beschreibt den Ausgangsstand für den Trigger-Audit der ADR, sie entscheidet
  nichts.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Zuordnung: Die Tabelle in §3 nennt je Datei des Quellsatzes `durchstich` die Stufe (Unit mit Modul · Integration
      mit Adapter · E2E) oder, bei einer Hilfsklasse, die Klassen, die sie nutzen; je Zeile ein Satz Grund nach Nr. 1
      der ADR. Eine Klasse mit Fällen verschiedener Stufen ist je Methode geteilt. Summen je Stufe: Zahl der `@Test` und
      Dauer aus den JUnit-Berichten eines Laufs der drei Durchstich-Targets auf dem genannten Startstand.
- [x] Kanten: §3 listet jedes Fixture, das ein Fall außerhalb seiner Stufe liest (Dateien unter `src/test/` eines
      Moduls, Testtypen, Compose- und Schemadateien), mit lesendem Fall, und jeden Adapter mit Integrationsfällen außer
      Archiv, Persistenz und Keycloak; für jeden solchen Adapter liegt ein Folge-Slice dieser Welle in `open/`, oder §3
      begründet, warum seine Fälle E2E sind.
- [x] Angleichung nach Nr. 7 der ADR (Folgepflicht des Planners): Schritt 12 von `.claude/commands/implement-slice.md`
      trägt die Regel, nach der ein Slice, der neue Fälle im Quellsatz `durchstich` plant, vor dem ersten Code deren
      Stufe in §3 nennt und einen Adapterfall vor der Umstellung seines Adapters dort als „Integration“ markiert; die
      offenen Pläne bleiben unverändert (Begründung in §3).
- [x] Befund R-5 aus `docs/reviews/2026-12-11-slice-382-review-r3.md`: §3 nennt für `POL-E2E-019` (`SPEC-399`) die Stufe
      nach seiner Bindung.
- [x] Befund R-6 aus `docs/reviews/2026-12-11-slice-382-review-r3.md`: §3 ordnet einen Test mehrerer Module ohne
      Testumgebung und einen Test zweier Adapter ohne Core einer Stufe zu und meldet dem Architect, was `SPEC-542` Anm.
      10 Nr. 1 dafür braucht.
- [x] `make gates` grün. Der Diff ändert allein Dokumente; die Closure fährt keine Durchstiche
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt für Diffs außerhalb
      der Doku). Der Messlauf des ersten Liefer-Punkts ist Messung, kein Closure-Beleg.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| dieser Plan, §3 | update | Zuordnungstabelle, Kanten, Summen je Stufe |
| `docs/plan/planning/open/` | neu | Folge-Slices für weitere Adapter mit Integrationsfällen, falls die Inventur welche findet |
| `docs/plan/planning/open/` slice-385, slice-390 | update | Schnitt je Modul; Stufe von `POL-E2E-019` in der Matrix |
| `docs/plan/planning/open/` slice-392 bis slice-395 | neu | Folge-Slices von slice-385 je Modul |
| `docs/plan/planning/done/wave-012-teststufen.md` | update | §4 nennt die Folge-Slices |
| `.claude/commands/implement-slice.md` | update | Regel für neue Durchstich-Fälle beim Start eines Slice |

- Gegenstand ist `referenzanwendung/src/durchstich/` am Startstand, Commit in §3; Dateien, die bis zur Closure
  dazukommen, trägt der Lauf nach. Kandidaten nach Namen beim Planen: Archiv (`ArchiveDurchstichTest`), Persistenz
  (`Postgres*DurchstichTest`, `Registry*`, Speicher-Tests), Keycloak (`KeycloakDurchstichTest`,
  `BetreibergebundenesKeycloakZielTest`), E2E (`GanzerWegTest`, `DurchstichTest`). Der Name entscheidet nicht; Nr. 1 der
  ADR sagt, dass die Stufe folgt aus dem, was der Test bindet.
- Die Zählung der `@Test` und die Dauern stammen aus einem einzigen Lauf der drei Durchstich-Targets; Einzelwerte je
  Klasse kommen aus den JUnit-Berichten dieses Laufs.
- Plan-Angleichung: Kandidaten sind die Pläne, deren Text den Quellsatz `durchstich` oder einen Durchstich-Fall nennt;
  die Suche läuft über den Text, die Liste steht in §7.

### Ergebnis: Zuordnung am Startstand

Startstand ist `main` `907164c25`. Der Quellsatz hat 90 Kotlin-Dateien: 71 Testklassen mit 442 `@Test` und einer
`@TestFactory`, 19 Hilfsklassen, dazu 11 Ressourcen. Grundlage ist Nr. 1 der ADR (`SPEC-542` Anm. 10 Nr. 1): Die Stufe
folgt aus dem, was die Zusicherung eines Falls bindet, nicht aus Name, Ort oder Target. Angewandt heißt das:

- **Integration** (Adapter): Die Zusicherung betrifft das Verhalten eines Adapters gegen sein System: SQL, Schema,
  Sperre, Rechte der Logins, Fehlerantwort. Was der Fall heute nur zum Aufbau nutzt (Komposition, Schemaableitung,
  Core-Typ, zweiter Adapter), ist eine Kante (unten), keine Bindung.
- **Unit** (Modul): Die Zusicherung betrifft Logik und hält gegen einen Fake, weil sie kein Verhalten des Systems
  braucht. Das Modul ist das, dessen Test-Task den Fall fährt; liegt die Logik in zwei Core-Modulen ohne gemeinsame
  Abhängigkeit, ist es `referenzanwendung` (R-6 unten).
- **E2E**: Die Zusicherung braucht Core und Adapter gegen das System zugleich (Transaktion über Schreibvorgänge des
  Core, Sperrfolge zwischen Workern, Replikate, Lease, Neustart einer JVM) oder die Komposition selbst (Verdrahtung,
  Start, Werkzeuge der Referenzanwendung).

Die Tabelle ist der Schnitt für die Umzüge, kein Urteil über die einzelne Zusicherung. Zeigt sich beim Umzug, dass
ein Fall anders bindet, nennt der umziehende Slice ihn mit Grund in seinem §3 und gibt ihn an den Slice der Stufe.

Legende: `U` Unit mit Modul — `policy`, `engine`, `security`, `catalog`, `process` sind die Projekte `blf-*` unter
`blf/core/`, `access` und `identity` die Projekte `open-iam-*` unter `iam/application/`, `ref` ist
`referenzanwendung`. `I P` Integration der Persistenz (`blf-persistence-postgresql`), `I A` des Archivs
(`blf-archive-postgresql`), `I K` des Keycloak-Connectors (`open-iam-connector-keycloak`). `E` E2E. Die Zahl zählt
`@Test`.

| Klasse | Stufe | Grund |
|---|---|---|
| `AccessReadDurchstichTest` | U access 2 · U identity 2 | Quellen lesen über den RecordStore |
| `AccessReadUpgradeDurchstichTest` | I P 1 | neutrales Upgrade des Access-Schemas; das Rücklesen ist Kante |
| `AccessSourcesContractDurchstichTest` | U access 3 | Quellen-Katalog ohne Systemverhalten |
| `ArchiveDurchstichTest` | I A 6 | Ablage gegen PostgreSQL: Rechte, TLS, Schlüsselprofil, Neustart |
| `AuditCheckpointPostgresSignaturesTest` | I P 1 | Signaturbytes überstehen Ablage und Rücklesen |
| `AuditLesepfadDurchstichTest` | U security 2 · I P 6 | Kettenverträge im Adapter; Ausstellerleser Core |
| `AuditSchreibpfadDurchstichTest` | I P 3 | Wurzel, Rohwerte, Rollback und Sperre am Kopf der Kette |
| `AuditSupplementDurchstichTest` | I P 2 | Bytes der Ergänzungen in beiden Ketten |
| `AuditVerifierDurchstichTest` | U security 6 · I P 3 · E 3 | Prüflogik Core; Lesebild System; Operator-JVM |
| `BetreibergebundenesKeycloakZielTest` | U ref 1 · E 2 | Komposition mit Bindung; Ziel-IDs ohne Datenbank |
| `BrokerIntakePostgresTest` | U engine 4 · E 6 | Abweisung Engine; Commit und Stopp mit PostgreSQL |
| `CalculationMessagingDurchstichTest` | E 4 | E2E-002 über beide Calculation-Kompositionen |
| `DurchstichTest` | I P 1 · E 12 | Driving Ports der Komposition bis zur Datenbank; Mandantenzeile Adapter |
| `GanzerWegTest` | E 1 | ganzer Weg mit PostgreSQL und Keycloak |
| `KetteMitDriftTest` | I P 1 | Spalten und Hash der Kette in PostgreSQL |
| `KeycloakDurchstichTest` | I K 1 · E 12 | Worker und Keycloak; Service-Account allein |
| `LocalRelationSchedulingDurchstichTest` | U engine 1 | Objektport findet Ausgangsobjekte über Kanten; Fake genügt |
| `ModelRecalculationPostgresTest` | U engine 3 · E 6 | Lease, Replikate und Outbox-Commit; Modellprüfungen Engine |
| `MultiRelationPathDurchstichTest` | I P 1 · E 2 | REG-E2E-016 über die Neuberechnung; Dezimalstrings Adapter |
| `MutationRightsBackgroundPostgresTest` | E 2 | Neuberechnung und Prozess über Komposition und Worker |
| `MutationRightsPostgresTest` | U policy 13 · E 3 | Rechteprüfung des Befehls; Standwechsel vor der Sperre E2E |
| `MutationRightsSourcesPostgresTest` | U policy 54 | Entscheidung über den eigenen Vorteil, ohne Systemverhalten |
| `NeuberechnungTest` | U catalog 2 · I P 1 · E 9 | Replikate, Lease, Sperre; Paket Katalog |
| `NumericExpressionsDurchstichTest` | U engine 4 | Auswertung und Fehlerpfade des Ausdrucks; Fake genügt |
| `ObjectDeletionCauseLockDurchstichTest` | E 1 | Sperrfolge der Urheber zwischen Engine und PostgreSQL |
| `ObjectDeletionCleanupDurchstichTest` | E 1 | Bereinigung des Befehls in der echten Transaktion |
| `ObjectMutationLockDurchstichTest` | E 3 | Sperren zweier Objektbefehle in PostgreSQL |
| `ObjectVersionProvenancePostgresTest` | I P 1 · E 3 | Upgrade-Werkzeuge der Anwendung; Beleg Adapter |
| `ObjektUndRelationsspeicherTest` | I P 11 | Speicheroperationen des Adapters |
| `OperatorBindingPostgresTest` | U security 3 · E 6 | Vertragsfälle Security; Commit und Restore E2E |
| `OutboxUndNeuberechnungsspeicherTest` | I P 8 | Speicheroperationen des Adapters |
| `PersistenzSignaturenTest` | I P 8 | Signaturen der Persistenz-Ports |
| `PortableRecalculationBlocksDurchstichTest` | I P 5 | Vermerke, Seitengrenze und Mandant im Adapter |
| `PostgresCommandLockDurchstichTest` | I P 2 | Sperren des Command-Schlüssels |
| `PostgresCommandStoreDurchstichTest` | I P 3 | Vertragsfälle des CommandStore |
| `PostgresCounterStoreDurchstichTest` | I P 6 | Zähler und Transaktionssperren |
| `PostgresOutboxStoreDurchstichTest` | I P 8 | Outbox-Vertrag und Altzeilen |
| `PostgresPolicyDataSourceDurchstichTest` | I P 1 | PDS-CT auf der Lesesicht |
| `PostgresPseudonymVaultDurchstichTest` | I P 4 · E 3 | VLT-CT, Rollen, Grenzen; Commit mit dem Objektbefehl E2E |
| `PostgresRecalculationDurchstichTest` | I P 9 | Vertrag, Upgrade und Ursachen des Auftragsspeichers |
| `PostgresRecordMigrationDurchstichTest` | I P 3 | Vorschritt und Prozessschema der Migration |
| `PostgresRecordValuesDurchstichTest` | I P 6 | Spaltenwerte und Sperren des RecordStore |
| `PostgresSchemaDurchstichTest` | I P 1 · E 1 | abgeleitetes Schema Adapter; Produktdatenbank der Komposition E2E |
| `PostgresTenantLockDurchstichTest` | I P 1 | Sperre des Mandanten |
| `PostgresTenantRegistryDurchstichTest` | I P 1 | Vertrag des Mandantenspeichers |
| `PrincipalIdentityDurchstichTest` | U identity 10 · I P 1 · E 5 | Lesesicht Identity; Start mit Archiv E2E |
| `ProvenanceUpgradeCatalogTest` | E 2 | Upgrade-Werkzeug der Referenzanwendung gegen PostgreSQL |
| `ProvisionierungsspeicherTest` | I P 7 | Speicheroperationen der Provisionierung im Adapter |
| `ProzessArbeitsTest` | U process 2 · E 3 | zwei Worker, Verlust, Neustart; Auswahl und Cleanup Prozess |
| `ProzessBrokerDurchstichTest` | U ref 1 · E 2 | Routing der Komposition; Intake ohne Datenbank |
| `ProzessKorrelationDurchstichTest` | U ref 1 · E 4 | E2E-046 über Objektport, Bestand, Broker und Prozess |
| `ProzessLadeauditDurchstichTest` | E 4 | Ladeabweisung über Rollback und Lease |
| `ProzessRechtePostgresTest` | U ref 5 · E 2 | Schranke und Prozesskern sind zwei Core-Module; Rollback E2E |
| `ProzessTest` | U process 3 · E 15 | Worker, Schranke und Auftrag in einer Transaktion |
| `PseudonymKeyStoreDurchstichTest` | U security 2 · I P 1 · E 2 | Siegellogik Security; Warten E2E |
| `RecalculationCatchupDurchstichTest` | U engine 2 · E 2 | Gruppen und Ruhe Engine; Quellsperre und zwei Läufe E2E |
| `RecalculationPriorityPostgresTest` | E 2 | E2E-053, konkurrierende Rückschreibvorgänge |
| `RecalculationStandUpgradePostgresTest` | I P 5 | Upgrade des Berechnungsstands liegt im Adapter |
| `RecordstoreUndMandantensatzTest` | I P 14 | RecordStore-Operationen und Mandantensatz |
| `RegistryLegacyDurchstichTest` | I P 1 · E 1 | Übertragung über den Objektport E2E; Revisionsupgrade Adapter |
| `RegistryObjectPortDurchstichTest` | U engine 2 · U ref 1 · I P 3 · E 2 | Wächter, Prüfung, Ablage, Writer |
| `RegistryStoreContractDurchstichTest` | I P 1 | Vertragsfälle auf der abgeleiteten Datenbank |
| `RegistryTextUpgradeDurchstichTest` | E 1 | Upgrade-Werkzeug der Referenzanwendung gegen PostgreSQL |
| `RelationPathDurchstichTest` | U engine 2 | Läufer wertet einen Auftrag aus; Fake genügt |
| `RuleActivationPostgresTest` | U engine 1 · E 7 | E2E-053 über Neustart, Worker und Rollback; Entwurf Engine |
| `RuleActivationProcessTest` | E 1 | neue JVM nach Prozessabbruch |
| `SourcePseudonymEqualityDurchstichTest` | E 1 | Quellwächter (Core) mit Tresorlesesicht (Adapter) |
| `TenantAllowlistPostgresTest` | U catalog 7 · E 4 | Allowlist-Logik Katalog; Replikate und Auditfehler E2E |
| `TenantModelPostgresTest` | U policy 7 · E 7 | Compiler und Policy; Sperren, Rollback und Lesestand E2E |
| `TenantPolicyGraphDurchstichTest` | U policy 2 · E 4 | Wegauswertung Policy; Fremdcommit und Sperren E2E |
| `TenantPolicyRuleDurchstichTest` | U policy 3 · E 2 | Regeln und Fachcodes Policy; Werte aus PostgreSQL E2E |

Summen je Stufe. Eine Klasse zählt in jeder Stufe, in der sie Fälle hat; 30 der 71 Klassen sind je Methode geteilt
(unten). Die `@TestFactory` in `TenantAllowlistPostgresTest` ist Unit von `catalog` und in der Zahl nicht enthalten.
Die Dauer ist die Summe der Fallzeiten je Stufe aus den JUnit-Berichten des Messlaufs (unten); Aufbau und Abbau einer
Klasse (`@BeforeAll`, Datenbank, Komposition) sind darin nicht enthalten.

| Stufe | Ziel | Klassen | `@Test` | Dauer s |
|---|---|---|---|---|
| Unit | `slice-385`, `slice-392` bis `slice-395` | 28 | 151 | 349,7 |
| Integration Persistenz | `slice-386`, `slice-387` | 35 | 131 | 127,5 |
| Integration Archiv | `slice-384` | 1 | 6 | 21,4 |
| Integration Keycloak | `slice-388` | 1 | 1 | 0,1 |
| E2E | `slice-389` | 40 | 153 | 164,5 |
| Summe | | 71 | 442 | 663,2 |

Messlauf: `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` nacheinander auf dem
Startstand im Arbeitsbaum dieses Slice, am 2026-12-11, alle Exit 0; Wandzeit 839 s, 65 s und 61 s, zusammen 965 s.
Die Berichte nennen 71 Klassen ohne Fehler und ohne übersprungenen Fall; die Summe der Klassenzeiten ist 731,9 s, die
Differenz zur Summe der Fallzeiten ist Aufbau je Klasse. Die Unit-Dauer enthält die sechs dynamischen Fälle der
`@TestFactory` (3,1 s für `catalog` insgesamt). Auffällig: Die 79 Fälle von `blf-policy` brauchen 295,6 s, fast die
Hälfte der Fallzeit, weil jeder Fall von `MutationRightsSourcesPostgresTest` ein Modell über PostgreSQL aktiviert.

Bestand je Adapter:

- **Persistenz** (`blf-persistence-postgresql`): 131 Fälle in 35 Klassen, 107 davon in 23 Klassen ganz, 24 in 12
  geteilten Klassen. Ziel `slice-387`, das DDL-Fixture davor `slice-386`.
- **Archiv** (`blf-archive-postgresql`): 6 Fälle, allein `ArchiveDurchstichTest`. Ziel `slice-384`.
- **Keycloak** (`open-iam-connector-keycloak`): 1 Fall, „der Service-Account trägt …“ (Rechtegrenze gegen Keycloak
  allein). Die übrigen 12 Fälle von `KeycloakDurchstichTest` und `GanzerWegTest` laufen über Worker, PostgreSQL und
  Keycloak und sind Integrations-E2E nach
  [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e). Vertragsfälle und
  Fehlerantworten des Connectors allein gegen Keycloak hat der Quellsatz nicht; `slice-388` schreibt sie, statt sie
  umzuziehen.
- **Weitere Adapter: keine.** Der Klassenpfad des Quellsatzes hat als Adapter allein Persistenz, Archiv und Keycloak.
  Der Brokereingang läuft gegen `ProbeBrokerPublisher` im Speicher, der Dateizugang `DateiSecretProvider` ohne
  Testumgebung. Die Upgrade-Werkzeuge `RegistryTextUpgrade`, `RegistryTextUpgradePlan` und
  `ObjectVersionProvenanceUpgrade` binden PostgreSQL, liegen aber in `referenzanwendung/src/main/` und sind kein
  Adapter; Nr. 1 b) schließt `:referenzanwendung` aus dem Klassenpfad der Integration aus. Ihre 6 Fälle sind deshalb
  E2E (`ObjectVersionProvenancePostgresTest` 3, `ProvenanceUpgradeCatalogTest` 2, `RegistryTextUpgradeDurchstichTest`
  1). Das Upgrade des Berechnungsstands liegt dagegen im Adapter (`PostgresRecalculationStandUpgrade`) und ist
  Integration. Ein Folge-Slice für einen weiteren Adapter entsteht nicht.

Teilung je Methode. Genannt ist der Anfang des Methodennamens; „übrige“ sind die nicht genannten Fälle der Klasse.

- `AccessReadDurchstichTest` — U identity: „Owner-Paare bleiben …“, „Owner-Paare verlangen …“; übrige U access.
- `AuditLesepfadDurchstichTest` — U security: „Ausstellerleser …“; übrige I P.
- `AuditVerifierDurchstichTest` — I P: „Seiten und Schlusskopf …“, „PostgreSQL erhält Signaturzeit …“, „leere Ketten
  bleiben …“; E: „die produktive Prüfung …“, „Operator-JVM …“; übrige U security.
- `BetreibergebundenesKeycloakZielTest` — U ref: „doppelte Ziel-IDs …“; übrige E.
- `BrokerIntakePostgresTest` — U engine: „Transportfelder …“, „historischer Body Digest …“, „Brokeradapter verifiziert
  …“, „gleichzeitige Brokerpruefungen …“; übrige E.
- `DurchstichTest` — I P: „der Persistenzadapter aendert …“; übrige E.
- `KeycloakDurchstichTest` — I K: „der Service-Account …“; übrige E.
- `ModelRecalculationPostgresTest` — U engine: „signiertes Modell mit Schreibrecht …“, „fehlendes Modell und
  nachgewiesener …“, „identisch gebundener Principal …“; übrige E.
- `MultiRelationPathDurchstichTest` — I P: „Objektspalte und Historie …“; übrige E.
- `MutationRightsPostgresTest` — E: „Modellwechsel zwischen Vorbereitung …“, „Aktivierung eines Regelpakets zwischen …“,
  „wiederholter Standwechsel …“; übrige U policy.
- `NeuberechnungTest` — U catalog: „ein fehlerhaftes Paket …“, „ohne Freigabe und mit fremden …“; I P: „RecordStore
  schreibt allein …“; übrige E.
- `ObjectVersionProvenancePostgresTest` — I P: „Beleg bleibt transaktionsgebunden …“; übrige E.
- `OperatorBindingPostgresTest` — U security: „die Betreiberbindungs-Vertragsfälle …“, „unbekannte Quellprofile …“,
  „Erklaerungen aendern …“; übrige E.
- `PostgresPseudonymVaultDurchstichTest` — E: „Objekt und Tresor sind vor Commit …“, „Nicht verfügbare …“; übrige I P.
- `PostgresSchemaDurchstichTest` — E: „Produktdatenbank enthält …“; übrige I P.
- `PrincipalIdentityDurchstichTest` — E: „registrierte Identität verlangt …“, „vorhandener Archivvermerk …“, „bereits
  gebundene Ablage …“, „vorhandene archivierte Löschung …“, „Personenprojektion enthält …“; I P: „exakte Eindeutigkeit
  …“; übrige U identity.
- `ProzessArbeitsTest` — U process: „Cleanup bearbeitet …“, „alte Auswahl …“; übrige E.
- `ProzessBrokerDurchstichTest` — U ref: „Broker-Prozessbetrieb verlangt …“; übrige E.
- `ProzessKorrelationDurchstichTest` — U ref: „ungueltige Installationswerte …“; übrige E.
- `ProzessRechtePostgresTest` — E: „derselbe Schritt …“, „ein scheiternder Mitschreiber …“; übrige U ref.
- `ProzessTest` — U process: „die Nachricht von RoleAssignmentChanged …“, „der Aufruf fuer einen Mandanten …“, „der
  Prozessport zeigt …“; übrige E.
- `PseudonymKeyStoreDurchstichTest` — U security: „MAC Leser …“, „Erstbindung rollt zurück …“; I P: „neutrales Upgrade
  …“; übrige E.
- `RecalculationCatchupDurchstichTest` — U engine: „Nachholen bindet …“, „gesperrter Mandant ruht …“; übrige E.
- `RegistryLegacyDurchstichTest` — I P: „neutrales Upgrade ergänzt …“; übrige E.
- `RegistryObjectPortDurchstichTest` — U ref: „Provisionierungstyp verlangt …“; U engine: „der Objektport zählt …“,
  „verwalteter Typ weist …“; I P: „portabler Zustand …“, „LIST vergleicht …“, „eine innerhalb desselben Mandanten …“;
  übrige E.
- `RuleActivationPostgresTest` — U engine: „Aktivierung weist gespeicherten Entwurf …“; übrige E.
- `TenantAllowlistPostgresTest` — E: „Zwei Replikate …“, „Auditfehler rollt …“, „ungueltiger Auditwert …“, „parallele
  Loeschung …“; übrige U catalog.
- `TenantModelPostgresTest` — U policy: „ein defekter aktiver Inhalt …“, „Compiler prueft historische …“, „kalter
  Modellkatalog …“, „ein fremder gespeicherter Nachweis …“, „Aktivierungsform wird erst …“, „Typfragen und konkretes
  Verbot …“, „Auswertungsgrenze hat …“; übrige E.
- `TenantPolicyGraphDurchstichTest` — U policy: „ruhende oder fremde Kante …“, „nicht lesbare Relation …“; übrige E.
- `TenantPolicyRuleDurchstichTest` — E: „Compiler und echter Aufruf …“, „signiertes Modell vergleicht Dezimalwerte …“;
  übrige U policy.

Hilfsklassen mit den Klassen, die sie nutzen, direkt oder über eine andere Hilfsklasse; in eckigen Klammern die Stufen
dieser Klassen. Abkürzung: `…DT` steht für `…DurchstichTest`, `…PT` für `…PostgresTest`.

- `ArchivePostgresFixture` [U, I A, I P, E] — 11 Klassen: AccessReadDT, AccessReadUpgradeDT, AccessSourcesContractDT,
  ArchiveDT, MutationRightsBackgroundPT, MutationRightsPT, MutationRightsSourcesPT, PrincipalIdentityDT,
  ProzessRechtePT, RegistryLegacyDT, SourcePseudonymEqualityDT.
- `AuditSupplementVectors` [I P] — 1 Klasse: AuditSupplementDT.
- `AuditVerifierPostgresFixture` [U, I P, E] — 3 Klassen: AuditCheckpointPostgresSignaturesTest, AuditLesepfadDT,
  AuditVerifierDT.
- `BrokerDigestProbe` [U, E] — 2 Klassen: BrokerIntakePT, DT.
- `BrokerIntakePostgresFixture` [U, E] — 5 Klassen: BrokerIntakePT, CalculationMessagingDT, ProzessBrokerDT,
  ProzessKorrelationDT, RecalculationCatchupDT.
- `CalculationGraphFixture` [U, E] — 4 Klassen: CalculationMessagingDT, ProzessBrokerDT, ProzessKorrelationDT,
  RecalculationCatchupDT.
- `DeletionRuleProbe` [E] — 2 Klassen: ObjectDeletionCauseLockDT, ObjectDeletionCleanupDT.
- `DerivedSchemaProbe` [U, I A, I P, E] — 56 Klassen: AccessReadDT, AccessReadUpgradeDT, AccessSourcesContractDT,
  ArchiveDT, AuditCheckpointPostgresSignaturesTest, AuditLesepfadDT, AuditSchreibpfadDT, AuditSupplementDT,
  AuditVerifierDT, BrokerIntakePT, CalculationMessagingDT, LocalRelationSchedulingDT, ModelRecalculationPT,
  MultiRelationPathDT, MutationRightsBackgroundPT, MutationRightsPT, MutationRightsSourcesPT, NumericExpressionsDT,
  ObjectDeletionCauseLockDT, ObjectDeletionCleanupDT, ObjectMutationLockDT, ObjectVersionProvenancePT,
  OperatorBindingPT, PortableRecalculationBlocksDT, PostgresCommandLockDT, PostgresCommandStoreDT,
  PostgresCounterStoreDT, PostgresOutboxStoreDT, PostgresPolicyDataSourceDT, PostgresPseudonymVaultDT,
  PostgresRecalculationDT, PostgresRecordMigrationDT, PostgresRecordValuesDT, PostgresSchemaDT, PostgresTenantLockDT,
  PostgresTenantRegistryDT, PrincipalIdentityDT, ProvenanceUpgradeCatalogTest, ProzessBrokerDT, ProzessKorrelationDT,
  ProzessRechtePT, PseudonymKeyStoreDT, RecalculationCatchupDT, RecalculationPriorityPT, RecalculationStandUpgradePT,
  RegistryLegacyDT, RegistryObjectPortDT, RegistryStoreContractDT, RegistryTextUpgradeDT, RelationPathDT,
  RuleActivationPT, RuleActivationProcessTest, SourcePseudonymEqualityDT, TenantModelPT, TenantPolicyGraphDT,
  TenantPolicyRuleDT.
- `Mandanten` [U, I P, I K, E] — 28 Klassen: AccessReadDT, AuditLesepfadDT, DurchstichTest, GanzerWegTest, KeycloakDT,
  MutationRightsBackgroundPT, MutationRightsPT, MutationRightsSourcesPT, NeuberechnungTest,
  ObjektUndRelationsspeicherTest, OutboxUndNeuberechnungsspeicherTest, PersistenzSignaturenTest,
  PortableRecalculationBlocksDT, PostgresCounterStoreDT, PostgresRecalculationDT, PostgresSchemaDT,
  PostgresTenantRegistryDT, PrincipalIdentityDT, ProvisionierungsspeicherTest, ProzessArbeitsTest, ProzessKorrelationDT,
  ProzessLadeauditDT, ProzessRechtePT, ProzessTest, PseudonymKeyStoreDT, RecordstoreUndMandantensatzTest,
  RegistryObjectPortDT, TenantAllowlistPT.
- `ModelWritePermissionFixture` [U, E] — 1 Klasse: ModelRecalculationPT.
- `MutationRightsFixture` [U, E] — 3 Klassen: MutationRightsBackgroundPT, MutationRightsPT, MutationRightsSourcesPT.
- `MutationRightsModel` [U, E] — 3 Klassen: MutationRightsBackgroundPT, MutationRightsPT, MutationRightsSourcesPT.
- `ProzessRechteFixture` [U, E] — 1 Klasse: ProzessRechtePT.
- `RecalculationPriorityFixture` [I P, E] — 2 Klassen: RecalculationPriorityPT, RecalculationStandUpgradePT.
- `RegistryStoreTestTypes` [U, I P, E] — 6 Klassen: ObjectDeletionCauseLockDT, ObjectMutationLockDT,
  ObjectVersionProvenancePT, ProzessKorrelationDT, RegistryObjectPortDT, RegistryStoreContractDT.
- `RegistryTextEqualityProbe` [E] — 1 Klasse: RegistryTextUpgradeDT.
- `RegistryTextUpgradePlanProbe` [E] — 1 Klasse: RegistryTextUpgradeDT.
- `TenantPolicyGraphFixture` [U, E] — 2 Klassen: TenantPolicyGraphDT, TenantPolicyRuleDT.
- `TenantPolicyGraphModel` [U, E] — 2 Klassen: TenantPolicyGraphDT, TenantPolicyRuleDT.

Kanten — was ein Fall außerhalb seiner Stufe liest und beim Umzug ersetzt werden muss:

1. **Testdatei eines Core-Moduls:** `blf/core/blf-security/src/test/resources/audit-checkpoint-signatures.tsv`, von
   `referenzanwendung/build.gradle.kts` in die Ressourcen des Quellsatzes kopiert; gelesen von
   `AuditCheckpointPostgresSignaturesTest` (I P). Nach Nr. 1 b) und Nr. 2 b) liegt kein Core-Projekt im Eingang der
   Einheit; die Datei braucht eine Kopie im Integrations-Quellsatz oder einen Ort außerhalb des Core.
2. **Typen aus dem Core als Testtypen:** `iam.provisioning` (`ProvisioningRecords`, `ProvisioningOrder`, `OrderState`,
   `Verification`, `TargetObjectJson`) in `PersistenzSignaturenTest`, `ProvisionierungsspeicherTest`,
   `PostgresRecordMigrationDurchstichTest` und `RecalculationStandUpgradePostgresTest`; `iam.identity`
   (`RecordAssignmentRevision`) im Upgrade-Fall von `RegistryLegacyDurchstichTest` (alle I P). Die Integration
   braucht dafür Testtypen im eigenen Quellsatz.
3. **Logik aus dem Core als Schreiber oder Prüfer:** `ChainedAuditWriter` (`blf-security`) in
   `AuditSchreibpfadDurchstichTest`, `AuditLesepfadDurchstichTest`, `AuditSupplementDurchstichTest`,
   `KetteMitDriftTest` und `AuditVerifierPostgresFixture`; `AuditVerificationComposition` (Referenzanwendung) in
   `AuditCheckpointPostgresSignaturesTest`; das Rücklesen über `accessReads` (Core `open-iam-access`) in
   `AccessReadUpgradeDurchstichTest`. Die Integration schreibt feste Kettenglieder über den Port und liest über ihn
   zurück.
4. **Komposition und Schemaableitung:** `Basiskomposition` (auch `.schema`, `.registry`), `Referenzschema` und
   `DerivedSchemaProbe` (`installDerivedSchema`, `generatePostgresDdl`, `runSchemaGenerator` mit dem Image des
   Generators über Docker) in jeder Klasse mit I P, in `ArchiveDurchstichTest` über `ArchivePostgresFixture`. Ersatz
   ist das DDL-Fixture nach Nr. 8 (`slice-386`) und ein Aufbau ohne Komposition.
5. **Zweiter Adapter als Startbedingung:** `ArchivePostgresFixture` in `AccessReadUpgradeDurchstichTest` und
   `RegistryLegacyDurchstichTest` (I P) — die Komposition startet nur mit Ablage; die Zusicherung nennt das Archiv
   nicht.
6. **Ressourcen des Quellsatzes über zwei Stufen:** `resources/schema/registry-text-v2.yaml` liest
   `PostgresRecalculationDurchstichTest` (I P) und `RegistryTextUpgradeDurchstichTest` (E);
   `resources/META-INF/open-iam/schema/durchstich-record.yaml` lesen `RecordstoreUndMandantensatzTest`,
   `PostgresRecordValuesDurchstichTest`, `PostgresSchemaDurchstichTest` (I P, E) und `OperatorBindingPostgresTest`
   (U, E). Die übrigen Ressourcen liest je eine Stufe: `record-types-legacy.sql`, `blf-process-before-waiting.yaml`,
   `recalculation-job-legacy.sql`, `audit-writer-legacy.sql`, `audit/supplement-vectors.tsv` und die drei
   `*-upgrade-before.yaml` gehören zu I P, `registry-text-v1.yaml` zu E.
7. **Testtypen der Typ-Module:** `open-iam-access-types` und `open-iam-provisioning-types` hängen nur über
   `testImplementation` der Referenzanwendung am Quellsatz; `RegistryStoreTestTypes` und `iam.types` nutzen Fälle
   aller drei Stufen (Hilfsklassen oben). Nr. 1 b) nennt Typ-Module nicht; die Integration gibt sie als Snapshot nach
   Nr. 8 a).
8. **Compose-Dateien:** `referenzanwendung/compose.yaml` (PostgreSQL), `referenzanwendung/compose-archive.yaml`
   (Ablage mit TLS) und `referenzanwendung/compose-keycloak.yaml` tragen heute die Fälle aller drei Stufen; eine
   Integrationseinheit hat nach Nr. 2 c) ihre eigene Compose-Datei.

Randformen aus dem Review r3 von `slice-382`:

- **R-5, `POL-E2E-019` (`SPEC-399`):** Bindung sind die Vertragsfälle des Testkits gegen die Beispiel-Policy im
  Speicher (`OWN-ADAPTER-04`, `blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielPolicy.kt`). Stufe
  nach Nr. 1 d): **Unit**, gefahren im Test-Task von `blf-testing` in `make test`. Im Quellsatz `durchstich` liegt
  kein Fall dazu. Die Zeile in `SPEC-399` führt ihn als E2E-Szenario; die Korrektur ist Wortlaut des Architect, und
  `slice-390` nimmt die Stufe in die Matrix (§3 dort).
- **R-6 a), Test mehrerer Module ohne Testumgebung:** Bestand sind die Fälle `U ref` der Tabelle (9, etwa
  „doppelte Ziel-IDs …“ in `BetreibergebundenesKeycloakZielTest`, Komposition ohne Datenbank) und
  `referenzanwendung/src/test/`. Zuordnung: **Unit**, Modul `referenzanwendung`, in `make test`. Meldung an den
  Architect: Nr. 1 a) sagt „Logik eines Moduls gegen Fakes“. Für die Zuordnung braucht es den Satz, dass das Modul das
  Projekt ist, dessen Test-Task den Fall fährt, und dass echte Klassen seiner Abhängigkeiten ohne Testumgebung
  zulässig sind.
- **R-6 b), Test zweier Adapter ohne Core gegen eine Testumgebung:** Im Bestand nennt keine Zusicherung zwei Adapter.
  Wo zwei geladen sind (Kante 5), ist der zweite Startbedingung der Komposition; Zuordnung: **Integration** des
  Adapters, den die Zusicherung nennt, der zweite fällt beim Umzug weg. Meldung an den Architect: Nr. 1 b) und c)
  brauchen für einen künftigen Fall mit zwei Adaptern eine Stufe (Integration mit dem zweiten als Fake oder E2E auch
  ohne Core). Bis dahin gilt für ihn die Rückführung nach §4 dieses Plans.
- **R-6 c), Werkzeuge ohne Core:** Werkzeuge der Referenzanwendung gegen PostgreSQL ohne Core (die Upgrade-Werkzeuge
  oben) sind weder b) (kein Adapter-Projekt) noch wörtlich c) (kein Core). Zugeordnet als **E2E**, weil sie Teil der
  Komposition sind und über deren Targets laufen; Meldung an den Architect mit R-6.

Schnitt von `slice-385` (Start-Bedingung dort): 151 Unit-Fälle in acht Modulen, je Fall eine Mutationsprobe — das
trägt kein Lauf. Geschnitten wird je Modul. `slice-385` behält `blf-policy`, das Core-Modul mit den meisten Fällen; je
zwei kleine Module eines Bereichs teilen sich einen Folge-Slice, weil sie zusammen kleiner sind als `blf-policy`.
„Je Modul ein Commit“ bleibt. `referenzanwendung` steht allein, weil ihr Start an der Antwort auf R-6 a) hängt.

| Slice | Module | `@Test` | Klassen |
|---|---|---|---|
| `slice-385` | `blf-policy` | 79 | `MutationRightsSources…`, `MutationRights…`, `TenantModel…`, `TenantPolicy…` (2) |
| `slice-392` | `blf-engine`, `blf-process` | 24 | 10 Klassen, Teilung oben |
| `slice-393` | `blf-security`, `blf-catalog` | 22 | 6 Klassen, dazu die `@TestFactory` |
| `slice-394` | `open-iam-identity`, `open-iam-access` | 17 | `AccessRead…`, `AccessSources…`, `PrincipalIdentity…` |
| `slice-395` | `referenzanwendung` | 9 | 5 Klassen |

Angleichung offener Pläne nach Nr. 7: Statt jeden Plan einzeln anzufassen, trägt eine Regel beim Start eines Slice die
Pflicht, in `.claude/commands/implement-slice.md` Schritt 12: Plant ein Slice neue Fälle im Quellsatz `durchstich`,
nennt sein §3 vor dem ersten Code deren Stufe, und ein Adapterfall vor der Umstellung seines Adapters ist dort als
„Integration“ markiert. Die Regel ersetzt das Anfassen der Pläne (Entscheidung des Menschen, 2026-12-11): Ein Plan
ändert sich vor seinem Start ohnehin, und die Regel greift genau dort, beim Plan vor Code.

Fragen an den Architect, je als Start-Bedingung des Slice, der die Antwort braucht: R-6 a) bis c) oben vor `slice-395`,
die Zeile `POL-E2E-019` in `SPEC-399` (R-5) vor `slice-390`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ist `Accepted`
(erfüllt). Läuft neben `slice-382`; keine weitere Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als ein Viertel der Klassen braucht eine Teilung je
  Methode, und die Zuordnung passt nicht in einen Lauf; dann teilt der Planner nach Adaptern und Core.
- `in-progress` → `open` (blockiert): Nr. 1 der ADR trägt die Stufe eines Falls nicht (etwa ein Fall über zwei Adapter
  ohne Komposition); dann entscheidet der Architect, bevor die Zeile entsteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make docs-check` ist auf `main` grün, und die Closure-Notiz nennt die Summen je Stufe und die
Regel beim Start eines Slice. Danach starten `slice-384` und `slice-385`.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall prüft Logik des Core nur über ein Verhalten der Datenbank (Sperre, Transaktion); seine Zuordnung zu Unit
  verlöre die Zusicherung, seine Zuordnung zu Integration bräuchte den Core im Klassenpfad, den Nr. 1 b) ausschließt.
  — **Ausgang: eingetreten.** Solche Fälle sind E2E (Abgrenzung in §3); sie ziehen mit `slice-389` um.
- Helfer und Fixtures werden von Fällen mehrerer Stufen genutzt; ihr Umzug zieht die Fälle anderer Slices mit.
  — **Ausgang: eingetreten.** 15 der 19 Hilfsklassen dienen mehr als einer Stufe (§3, Hilfsklassen und Kanten); der
  jeweils umziehende Slice ersetzt sie in seiner Stufe und lässt sie für die übrigen stehen.
- Ein offener Plan, der heute neue Durchstich-Fälle plant, startet vor seiner Angleichung.
  — **Ausgang: entfallen.** Die Regel in Schritt 12 von `.claude/commands/implement-slice.md` greift beim Start, vor
  dem ersten Code.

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

- **Ergebnis:** Die Zuordnung in §3 gibt jedem der 442 `@Test` im Quellsatz `durchstich` eine Stufe: Unit 151,
  Integration 138 (Persistenz 131, Archiv 6, Keycloak 1), E2E 153. Kein weiterer Adapter hat Integrationsfälle.
  `slice-385` behält `blf-policy`, `slice-392` bis `slice-395` tragen die übrigen Unit-Module.
- **Regel beim Start:** Schritt 12 von `.claude/commands/implement-slice.md` lässt einen Slice, der neue
  Durchstich-Fälle plant, deren Stufe vor dem ersten Code in §3 nennen; sie ersetzt die Angleichung der offenen Pläne
  (Entscheidung des Menschen, 2026-12-11).
- **Belege:** `make gates` Exit 0 auf `81a69e7c5` (Verifikation). Durchstiche entfallen: Der Diff ändert allein
  Dokumente ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); der Messlauf
  der drei Targets steht in §3 und ist Messung, kein Closure-Beleg.
- **Doku-Update:** kein öffentlicher Vertrag berührt.
- **Review:** [Bericht](../../../reviews/2026-12-11-slice-383-review.md), drei LOW, behoben in `81a69e7c5`.
  **Verifikation:** [bestanden](../../../reviews/2026-12-11-slice-383-verifikation.md); beide Auflagen sind erfüllt.
- **Träger der Fragen an den Architect:** R-5 (Zeile `POL-E2E-019` in `SPEC-399`) als Start-Bedingung von `slice-390`;
  R-6 a) bis c) als Start-Bedingung von `slice-395`.
- **Risiken aus §6:** je mit Ausgang dort.
- **Steering-Loop-Eintrag (geschärfte Regel, verkörpert):** Die Stufe eines Falls folgt aus seiner Zusicherung, nicht
  aus seinem Aufbau: 30 von 71 Klassen tragen Fälle zweier oder dreier Stufen, und Komposition oder Schemaableitung im
  Aufbau sind Kanten. Ein neuer Durchstich-Fall bekommt seine Stufe deshalb beim Plan vor Code, nicht nachträglich.
  — liegt in `.claude/commands/implement-slice.md` Schritt 12 · seit slice-383.
- **Beobachtungs-Register:** neu `BEO-ALL/exit-eines-gates-hinter-einer-pipe-verloren`
  ([Beleg](../observations/BEO-ALL/exit-eines-gates-hinter-einer-pipe-verloren/evidence/slice-383.md); 1×). Kein
  Eintrag erreicht mit diesem Slice 3×.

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
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — die Zuordnung nennt je Fall, was er bindet, damit der
Umzug es behält; `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall, dessen Wirkung erst mit allen Workern
auftritt, ist E2E; `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (offen, 2×) — der Messlauf gibt die Dauer je
Stufe; verkörpert und zu beachten: `BEO-ALL/bestandszahl-ohne-pruefung` — die Summen stehen im Plan, keine Zahl in einer
Sensor-Zeile.

Alle berührten Sub-Areas GF.
