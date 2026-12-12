# Slice slice-399: Systemfälle der Persistenz umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), Nr. 8, §Übergang Schritt 5) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 8 und Nr. 9 · `SPEC-256`.

**Verantwortlich:** Claude (Zweig `slice-399`).

**Autor:** Claude (Planner). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Persistenz ist vollständig umgestellt: Die Systemfälle, die `slice-383` ihr als Integration zuordnet
(Stufe `I P`), laufen in ihrem Integrations-Quellsatz gegen PostgreSQL ohne Komposition und nicht mehr im Quellsatz
`durchstich`; jedes Migrations-DDL, das sie brauchen, ist ein Paar nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 8; die Persistenz steht unter „Umgestellte Adapter“.

**Übernimmt** aus
[slice-397](../done/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
(Rückführung „zu groß“, §3 „Plan des Laufs“ dort):

- die Liste der offenen Fälle: Tabelle von `slice-383` mit Stufe `I P` ohne die Läufe aus §3 von `slice-387` und ohne
  `PostgresPolicyDataSourceDurchstichTest` — rund 120 Fälle in 32 Klassen;
- die Kanten Nr. 1 bis 7 aus §3 von `slice-383` (`ChainedAuditWriter`, Typen aus `iam.provisioning` und
  `iam.identity`, Komposition und Schemaableitung, `ArchivePostgresFixture`), je Klasse durch einen Ersatz ohne
  Komposition zu lösen;
- den Schnitt nach Paaren: Die Fälle eines Migrations-DDL ziehen mit ihrem Paar um;
- die Risiken „Worker oder Prozess des Core“ und „Einheit wird lang“ aus §6 dort.

Am Ende verschiebt der Slice die Persistenz aus „Teilweise umgestellte Adapter“ in „Umgestellte Adapter“
(`SPEC-542` Anm. 10 Nr. 9) mit Zeile in der Historie; ab seiner Closure gilt für sie die Ausnahme von den
Durchstichen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein E2E-Fall — was über die Komposition läuft, bleibt im Durchstich bis `slice-389`.
- Keine Änderung am Hauptcode des Adapters — ein Befund gegen den Vertrag bekommt einen Träger in `open/`.
- Kein Vertragsfall für die Sequenz von `audit-log` — kein Port macht sie sichtbar (§6 von `slice-397`).
- Keine Unit-Fälle der Persistenz gegen Fakes — `wave-011-testabdeckung`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Systemfälle: Jeder Fall der Liste aus §1 liegt im Integrations-Quellsatz und nicht mehr im Quellsatz
      `durchstich`, oder geht mit Träger an die E2E (`slice-389`). Zustandsraum ist die Liste; §3 nennt je Fall
      Quelle, Ziel, Paar und die Satztabelle seiner Zusicherungen (je Zusicherung Fall im Integrationssatz oder
      Ausnahme mit Grund). Je Klasse macht eine Mutation, die den Durchstich-Fall rot machte, den Integrationsfall rot.
- [ ] Paare: Jedes Migrations-DDL der umgezogenen Fälle ist ein Paar mit Ableitung in `make test` und in der
      Generator-Einheit.
- [ ] Persistenz unter „Umgestellte Adapter“ und nicht mehr unter „Teilweise umgestellte Adapter“, mit Zeile in der
      Historie der Spezifikation (Architect).
- [ ] `make gates` grün; die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und belegt
      `make stempel-check`.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (Fälle, `altformen/`) | neu, update | Systemfälle |
| `…/blf-persistence-postgresql/src/test/` (`DdlFixtureQuellen`) | update | Paar `schemaableitung` |
| `referenzanwendung/src/durchstich/` | entfernt, update | umgezogene Fälle |
| `referenzanwendung/src/test/`, `referenzanwendung/build.gradle.kts` | neu, update | Kopien gegen den Durchstich |
| `spec/specification.md` (`SPEC-542` Anm. 10 Nr. 9, Historie) | — (offen) | Zeile der Persistenz (Architect) |
| `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | Inhalt von Einheit und Durchstich |
| `stempel/` | update | Stempel der Läufe |

### Plan des Laufs (Implementer, 2026-12-12)

**Rückführung „zu groß“ eingetreten, nach dem ersten Teil.** Die Liste aus §1 hat 123 Fälle in 32 Klassen: 131 Fälle
`I P` der Tabelle von [slice-383](../done/slice-383-durchstich-faelle-nach-teststufe-inventarisieren.md), ohne die
sieben Läufe aus §3 von [slice-387](../done/slice-387-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
und ohne `PostgresPolicyDataSourceDurchstichTest`. Geschnitten nach Paaren trägt dieser Lauf das Paar `grundschema`:
29 Fälle in 7 Klassen, ohne Kante nach §3 von `slice-383` außer der Schemaableitung (Kante Nr. 4), die das Fixture
ersetzt. Die übrigen 94 Fälle bleiben im Quellsatz `durchstich` (Tabelle „Offen“); die Persistenz bleibt unter
„Teilweise umgestellte Adapter“.

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): jeder Fall dieses Teils ist
Integration der Persistenz; keiner braucht Worker oder Prozess des Core, keiner geht an die E2E.

**Umfang dieses Teils** (Paar je Fall `grundschema`; Quelle `…DurchstichTest`, Ziel `…IntegrationTest` im
Integrations-Quellsatz; Zusicherungen je Fall unverändert, Aufbau ohne Komposition):

| Stamm von Quelle und Ziel | Fälle | Ersatz im Aufbau |
|---|---|---|
| `PostgresTenantLock` | 1 | Fixture statt `installDerivedSchema` |
| `PostgresCommandLock` | 2 | ebenso |
| `PostgresCommandStore` | 2 | ebenso |
| `PostgresCounterStore` | 6 | ebenso |
| `PortableRecalculationBlocks` | 5 | ebenso |
| `PostgresOutboxStore` | 7 | Mandanten der Vorlage; Altform `bytea` |
| `PostgresRecalculation` (6 von 8) | 6 | Fixture statt `installDerivedSchema` |

Satztabelle der Zusicherungen: Jede Zusicherung der 29 Fälle steht unverändert im Integrationsfall; ausgetauscht ist
allein der Aufbau. Ausnahme mit Grund: Der Fall „Vorhandene bytea-Zeile …“ legte die Altform der Outbox mit
`Basiskomposition.schema()` auf der Datenbank des Durchstichs an; er legt sie jetzt aus der Kopie
`altformen/outbox-bytea.sql` (Abschnitt `blf_outbox` des Durchstich-DDL der Referenzanwendung) auf einer leeren
Datenbank an. Die Kopie ist handgeschrieben und kein Erzeugnis des Generators, also kein Paar nach Nr. 8.

**Bau:** `MitPersistenzUmgebung` gibt allen Klassen der Einheit eine Testumgebung je Lauf; der Store der Wurzel
schließt sie. `PersistenzTestumgebung` ist öffentlich und hat `leereDatenbank` und `altform`. Im Durchstich bleiben von
`PostgresRecalculationDurchstichTest` die zwei Fälle auf Migrations-DDL.

**Zweiter Teil: Gruppen 1 und 2** (40 Fälle in 5 Klassen; Stufe je Fall Integration, keiner braucht Worker oder
Prozess des Core). Zusicherungen je Fall unverändert; ausgetauscht ist allein der Aufbau, ohne `Basiskomposition`:

- `RecordstoreUndMandantensatz` 14: leere Datenbank, Altform `durchstich-mandant.sql` (Mandantentabelle des
  Durchstich-DDL mit Textfeldern und SQL-Array) und die eigenen Satztabellen des Falls; Modulressource aus der Kopie
  `ddl/schemaableitung/module/durchstich-record.yaml` statt aus dem Klassenpfad des Durchstichs.
- `PostgresRecordValues` 6: leere Datenbank statt `createProbeDatabase`, Modulressource ebenso.
- `PostgresSchema` 1 von 2 (der Fall „abgeleitetes Schema trennt Mandanten …“): neues Paar `schemaableitung` aus dem
  Snapshot `schemaAbleitungTypes` und der Modulkopie statt `TypeRegistry` und `installDerivedSchema`; der Fall hält
  zusätzlich `schema.yaml` des Paars gegen seine Ableitung. Der Fall zur Produktdatenbank (`E`) bleibt im Durchstich.
- `ObjektUndRelationsspeicher` 11: `grundschema` ohne Mandanten und Altform `durchstich-objekte.sql` (Tabellen
  `identity`, `role`, `account` mit Historie und die drei Relationen des Durchstich-DDL; nach der Zeile `-- Ergaenzung`
  die Herkunftsspalte der Historie, die der Durchstich aus `legacy-history-provenance.yaml` migriert).
- `OutboxUndNeuberechnungsspeicher` 8: `grundschema` ohne Mandanten.

Die Altformen bestehen aus Abschnitten, die Byte für Byte in `schema/durchstich.sql` der Referenzanwendung stehen.
`DurchstichAltformTest` hält in `make test` jeden Abschnitt jeder Altform, auch `outbox-bytea.sql`, dagegen und die
Modulkopie gegen die Ressource des Durchstichs; `DdlFixtureCoreTest` hält den Snapshot `schemaAbleitungTypes` gegen
die Typregistratur der Testtypen `SchemaAbleitungTestTypes` und `schema.yaml` des Paars gegen die Ableitung.

**Grenze des ersten Move-Commits:** Er enthält sechs Klassen, nicht sieben: `PostgresRecalculation` ist geteilt (neue
Klasse in der Integration, die Durchstich-Klasse behält zwei Fälle), kein Move. Git erkennt die sechs als Umbenennung
(100 %); ebenso die vier ganzen Klassen des zweiten Teils. `PostgresSchema` ist wie `PostgresRecalculation` geteilt.

**Offen** (54 Fälle in 21 Klassen; Fälle je Klasse, dazu Paar oder Kante nach §3 von `slice-383`):

- `PersistenzSignaturenTest` 8, `ProvisionierungsspeicherTest` 7: Kanten 2 und 4.
- `PostgresRecordMigrationDurchstichTest` 3, `RecalculationStandUpgradePostgresTest` 5: Kante 2, Altform
  `record-types-legacy.sql`, `RecalculationPriorityFixture`.
- `PostgresRecalculationDurchstichTest` 2: Migrations-DDL aus `registry-text-v2.yaml`, Altform
  `recalculation-job-legacy.sql`.
- `AuditLesepfadDurchstichTest` 5, `AuditSchreibpfadDurchstichTest` 3, `AuditSupplementDurchstichTest` 2: Kante 3
  (`ChainedAuditWriter`), Altform `audit-writer-legacy.sql`.
- `AuditVerifierDurchstichTest` 3, `AuditCheckpointPostgresSignaturesTest` 1, `KetteMitDriftTest` 1: Kanten 1, 3, 4.
- `PostgresPseudonymVaultDurchstichTest` 3: Kante 4 (Rollen aus dem Durchstich-DDL).
- `AccessReadUpgradeDurchstichTest` 1, `PseudonymKeyStoreDurchstichTest` 1, `RegistryLegacyDurchstichTest` 1:
  Migrationspaare `*-upgrade-before`, Kanten 2, 3 und 5.
- `RegistryObjectPortDurchstichTest` 3, `ObjectVersionProvenancePostgresTest` 1: Kanten 4 und 7.
- `DurchstichTest`, `MultiRelationPathDurchstichTest`, `NeuberechnungTest`, `PrincipalIdentityDurchstichTest` je 1:
  Kante 4, bei `PrincipalIdentity…` dazu 2 und 5.

**Ergebnis des ersten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand des ersten Teils, danach
entfernt):

- `make gates` Exit 0; `make integration-test` Exit 0, `integration-blf-persistence-postgresql-jdk21` gelaufen `PASS`,
  die sieben Klassen mit 29 Fällen grün, `PersistenzVertragsfaelleTest` unverändert 12 Fälle.
- Im Durchstich, ein Lauf allein der Klasse: `PostgresRecalculationDurchstichTest` 2 Fälle grün.
- Mutation je Klasse im Hauptcode des Adapters, ein Lauf der Einheit, je Klasse genau der Fall rot, der die Zusage
  hält: Mandantensperre ohne geteilte Beratungssperre (Vorrang, Leser wartet nicht), Sperrschlüssel der Befehle ohne
  Operation (unabhängige Sperren), `purge` mit `<=` (Grenze), Zähler mit `limit >= 0` (Batch-Grenze), Surrogat im
  Ausgangswert erlaubt (Unicode), Textheader der Altform als JSON gelesen (`bytea`-Zeile), Seitenanker ohne
  Mandantenprüfung (Seitenanker). Dazu rot in `PersistenzVertragsfaelleTest` `PERS-CT-11`, `PERS-CT-17`, `ISO-06`,
  `ISO-07`.

**Ergebnis des zweiten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make gates` Exit 0; `make integration-test-blf-persistence-postgresql` Exit 0, beide Einheiten der Persistenz
  gelaufen `PASS`, die fünf Klassen mit 40 Fällen grün, `PersistenzVertragsfaelleTest` 12 Fälle;
  `make integration-ddl-schreiben-blf-persistence-postgresql` Exit 0, die vier bestehenden Paare unverändert.
- Im Durchstich, ein Lauf allein der Klasse: `PostgresSchemaDurchstichTest` 1 Fall grün; der Quellsatz übersetzt.
- Mutation je Klasse im Hauptcode, ein Lauf der Einheit, je Klasse genau der Fall rot, der die Zusage hält:
  `deletionDueAt` nicht gebunden (Mandantensatz), Zeitpunkt auf Millisekunden (acht Spaltenarten), `unique` erzeugt
  keinen Index (Schemaableitung), Löschmenge je Tabelle ohne Abzug (`eraseTenant` der Relationen), `countQuarantined`
  zählt `PENDING` (Zähler der Aufträge). Dazu rot in `PersistenzVertragsfaelleTest` vier Vertragsläufe.
- Kopien: ein geänderter Abschnitt von `durchstich-objekte.sql` und eine geänderte Modulkopie machen je den Fall von
  `DurchstichAltformTest` rot.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-398` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Fälle passen nicht in einen Lauf; dann teilt der Planner nach Paaren.
- `in-progress` → `open` (blockiert): Ein Systemfall braucht Worker oder Prozess des Core; er gehört dann in die E2E,
  und seine Zusicherung über den Adapter bekommt einen Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, `make gates` auf `main` grün, Stempel der Persistenz gültig, Closure-Notiz mit Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Systemfall braucht Worker oder Prozess des Core (Neuberechnung unter Sperre); Nr. 1 b) schließt den Core aus.
- Die Einheit wird lang, weil sie je Fall eine Datenbank anlegt; dann trifft der Trigger der ADR „Aggregat länger als
  alle E2E-Targets“.
- Eine Kante aus §3 von `slice-383` lässt sich ohne Komposition nicht ersetzen.
- Ein `PostgresRecordStore` erreicht mit `eraseTenant` allein die Tabellen seiner Module; die Bindung je Modul und
  den Austritt über alle Speicher trägt [slice-400](../open/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
