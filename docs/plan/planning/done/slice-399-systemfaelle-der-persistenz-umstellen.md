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

- [x] Systemfälle: Jeder Fall der Liste aus §1 liegt im Integrations-Quellsatz und nicht mehr im Quellsatz
      `durchstich`, oder geht mit Träger an die E2E (`slice-389`). Zustandsraum ist die Liste; §3 nennt je Fall
      Quelle, Ziel, Paar und die Satztabelle seiner Zusicherungen (je Zusicherung Fall im Integrationssatz oder
      Ausnahme mit Grund). Je Klasse macht eine Mutation, die den Durchstich-Fall rot machte, den Integrationsfall rot.
- [x] Paare: Jedes Migrations-DDL der umgezogenen Fälle ist ein Paar mit Ableitung in `make test` und in der
      Generator-Einheit.
- [x] Persistenz unter „Umgestellte Adapter“ und nicht mehr unter „Teilweise umgestellte Adapter“, mit Zeile in der
      Historie der Spezifikation (Architect).
- [x] `make gates` grün; die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und belegt
      `make stempel-check`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (Fälle, `altformen/`) | neu, update | Systemfälle |
| `…/blf-persistence-postgresql/src/test/` (`DdlFixtureQuellen`, Testtypen) | neu, update | Paare `schemaableitung`, `upgrade-vorher`, `listenobjekt`, Migrationspaare; `Provisionierungsauftrag`, `Principalpaar` (Kante 2), `Kettenglieder` (Kante 3) |
| `referenzanwendung/src/durchstich/` | entfernt, update | umgezogene Fälle |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Verweis auf das verschobene frühere Prozessschema |
| `referenzanwendung/src/test/`, `referenzanwendung/build.gradle.kts` | neu, update | Kopien gegen Durchstich und Core, Kopplung der Testtypen |
| `spec/specification.md` (`SPEC-542` Anm. 10 Nr. 9, Historie) | update | Persistenz unter „Umgestellte Adapter“ |
| `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | Inhalt von Einheit und Durchstich |
| `stempel/` | update | Stempel der Läufe |
| `…/src/integration/fixtures/ddl/{auftrag-*,berechnungsstand*}/` | neu | Paare und Migrationspaare des neunten Teils |
| `tools/repo/integration-test.sh` (`ddl`, `ddl-schreiben`), Task `ddlAbleitung`, `DdlFixtureQuellen` | update | Migrationspaar nach `SPEC-542` Anm. 10 Nr. 8: Ableitung beider Schemas, `schema migrate` mit Rückweg, Vergleich von `up.sql` und `down.sql` |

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

**Dritter Teil: Kante 2 der Provisionierung und Fälle allein mit Kante 4** (20 Fälle in 5 Klassen; Stufe je Fall
Integration, keiner braucht Worker oder Prozess des Core). Zusicherungen je Fall unverändert außer den Ausnahmen
unten; ausgetauscht ist der Aufbau, ohne `Basiskomposition`:

- `PersistenzSignaturenTest` 8 → `PersistenzSignaturenIntegrationTest` (Move): `referenzschema` ohne Mandanten.
- `NeuberechnungTest` 1 („RecordStore schreibt allein …“) → `PersistenzSignaturenIntegrationTest`: die Zeile von
  `blf_rule_package_sequence`, die im Durchstich die Aktivierung eines Pakets schreibt, legt der Fall mit SQL an.
- `ProvisionierungsspeicherTest` 7 → `ProvisionierungsspeicherIntegrationTest` (Move): `referenzschema` ohne
  Mandanten mit der Altform `durchstich-objekte.sql`.
- `DurchstichTest` 1 („der Persistenzadapter aendert …“) → `ObjektUndRelationsspeicherIntegrationTest`: die Identität
  legt `ObjectStore.insert` an statt der Befehlsport der Komposition.
- `PostgresPseudonymVaultDurchstichTest` 3 („Rollen trennen …“, „Bereich und Zahlengrenzen …“, „Kollisionen …“) →
  `PostgresPseudonymVaultIntegrationTest`: `referenzschema` mit `PostgresVaultSetup` und eigenen Logins; die Rechte
  auf `obj_identity` braucht allein der Commit mit der Objektmutation, der mit seinen zwei Nachbarn als E2E im
  Durchstich bleibt.

Der Move-Commit des dritten Teils enthält die zwei ganzen Klassen; Git erkennt sie als Umbenennung (100 %). Die übrigen
drei Herkunftsklassen sind geteilt.

Ersatz für Kante 2 ist der Testtyp `Provisionierungsauftrag` unter `src/test/` der Persistenz (neben
`DdlFixtureQuellen`, damit ihn die Referenzanwendung sieht): Er schreibt den Satz von `iam_provisioning_order` mit
`blf-api` und `blf-model`. Kopplung: `ProvisionierungsauftragKopplungTest` der Referenzanwendung hält in `make test`
`satz()`, `veraenderlich()`, Kennungen und Schlüssel gegen `ProvisioningRecords` für einen offenen Auftrag und einen
geprüften mit Zuordnung und Nachweis, deren Texte U+0000 tragen.

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht unverändert im Integrationsfall):

- „der Auftrag gibt sein CauseSet … zurück“: Statt `ProvisioningRecords.order(…).causes` liest der Fall die Spalte
  `causes` und hält sie gegen `CauseSetCodec.write` und `CauseSetCodec.read`; das Modul liest `causes` mit derselben
  Funktion, das Decodieren ist Unit des Moduls.
- „Sollzustand und Verifikation erhalten freie Zieltexte …“: Statt des decodierten Auftrags hält der Fall den
  gelesenen Satz gegen `satz()` des geprüften Auftrags, Spalte für Spalte; die Gleichheit von `satz()` und
  `ProvisioningRecords.record` hält die Kopplung.

**Offen:** keine Fälle nach dem achten Teil.

Die zehn Fälle `I P` aus `RecalculationStandUpgradePostgresTest` 5, `PostgresRecalculationDurchstichTest` 2 und
`AuditVerifierDurchstichTest` 3 trägt der neunte Teil (Review F-1, F-2): sechs ziehen in die Integration der
Persistenz, die drei Fälle von `AuditVerifier…` bleiben mit Stufe Unit des Core und Träger `slice-393` im Durchstich,
„d migrate erhaelt alte Auftraege …“ bleibt mit Stufe E2E und Träger `slice-389`.

**Halt nach dem dritten Teil: Migrations-DDL hatte keine Form nach Nr. 8** (aufgelöst: `SPEC-542` Anm. 10 Nr. 8
nennt das Migrationspaar, vierter Teil). Sechs der offenen Fälle
(`PostgresRecalculationDurchstichTest` 2, `AccessReadUpgrade…`, `PseudonymKeyStore…`, `RegistryLegacy…` und das
Upgrade in `RecalculationStandUpgradePostgresTest`) installieren ein DDL, das der Generator mit `schema migrate` aus
zwei neutralen Schemas erzeugt (`up.sql`, `down.sql`). `SPEC-542` Anm. 10 Nr. 8 kennt allein das Paar aus
`schema.yaml` und `schema.sql` über `schema generate`, und die Generator-Einheit vergleicht nur diese Form. Ein
Migrationspaar (zwei neutrale Schemas, Hin- und Rückweg) ist eine Erweiterung von Nr. 8 und der Generator-Einheit,
also eine Festlegung der Gates über den Slice hinaus; sie gehört vor dem Code zum Architect
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 8). Die Fälle mit Kante 3 brauchen feste
Kettenglieder statt `ChainedAuditWriter` (Hash und Signatur je Glied mit Kopplungsfall gegen den Core); das trägt ein
eigener Teil. Die Persistenz bleibt unter „Teilweise umgestellte Adapter“.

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

**Ergebnis des dritten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make gates` Exit 0; `make integration-test-blf-persistence-postgresql` Exit 0, `ddl-blf-persistence-postgresql`
  übernommen, `integration-blf-persistence-postgresql-jdk21` gelaufen `PASS`: `PersistenzSignaturenIntegrationTest` 9,
  `ProvisionierungsspeicherIntegrationTest` 7, `PostgresPseudonymVaultIntegrationTest` 3,
  `ObjektUndRelationsspeicherIntegrationTest` 12, `PersistenzVertragsfaelleTest` 12 Fälle grün.
- Im Durchstich übersetzt der Quellsatz (`make gates`); gefahren ist er nicht.
- Mutation je Herkunftsklasse im Hauptcode, ein Lauf der Einheit, je Klasse der Fall rot, der die Zusage hält:
  `TenantRegistry.list` nach ICU-Kollation statt Bytefolge (Signaturen: „list liefert ohne state …“, Erwartung
  `[B…, _…, a…]`, gelesen `[_…, a…, B…]`), Relation löschen ohne Versionsbedingung (Provisionierungsspeicher: „delete
  entfernt allein bei passender Version“), Satzbedingung ohne Mandant (`NeuberechnungTest`: „RecordStore schreibt
  allein …“), Objektänderung ohne Mandant (`DurchstichTest`: „der Persistenzadapter aendert …“), Tresor nimmt
  `refCount` 0 an (Tresor: „Bereich und Zahlengrenzen …“). Dazu rot in `PersistenzVertragsfaelleTest` die Verträge von
  Mandantenspeicher, Satzspeicher, Objekt und Relation sowie Tresor.
- Kopplung: `objectClass` im Testtyp geändert macht in `make test` beide Fälle von
  `ProvisionierungsauftragKopplungTest` rot (JDK 21 und 25).

**Vierter Teil: Migrationspaar und neutrale Upgrades.** Skript, Stempel und Probe kennen das Migrationspaar
(`before.yaml`, `after.yaml`, `up.sql`, `down.sql`): `integration-test.sh ddl` ruft `schema migrate` mit den Argumenten
aus `DerivedSchemaProbe` (Quelle `after.yaml`, Ziel `file:before.yaml`, Rückweg nach `down.sql`), vergleicht Hin- und
Rückweg je für sich mit Gegenprobe, und weist ein Verzeichnis ab, das Paar und Migrationspaar zugleich ist;
`ddl-schreiben` schreibt beide Schemas und beide DDL; `stempel.sh` nimmt die vier Dateien in den Eingang der
Generator-Einheit. `DdlFixtureQuellen.migrationen` leitet beide Schemas ab, `DdlFixtureTest` hält sie wie ein Paar.

Paar `upgrade-vorher`: `registryStoreTypes` und die drei früheren Modulschemas `*-upgrade-before` (aus dem Durchstich
verschoben, dort ohne weiteren Nutzer). Migrationspaare `access-read-upgrade`, `identity-revision-upgrade` und
`pseudonym-state-upgrade` führen je eines in das Modul unter `ddl/referenzschema/module/` über; die Kopplung dieser
Kopien an den Core hält `DdlFixtureCoreTest`. `NeutralesUpgradeIntegrationTest` trägt die drei Fälle
(`AccessReadUpgrade…` ganz, je einer aus `PseudonymKeyStore…` und `RegistryLegacy…`).

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht im Integrationsfall):

- Zugriff: Statt `accessReads()` der Basiskomposition (wirksame Rollen, unbeendete Zuweisungen, geplante) liest der
  Fall die Zuweisung mit dem Satzspeicher im Schema von `open-iam-access` und hält sie ohne `valid_to` gegen den
  Bestand, `valid_to` leer; das Lesen der Zuweisung ist Sache des Moduls und braucht die Komposition.
- Identität: Statt `RecordAssignmentRevision.advance` schreibt und liest der Fall den Revisionssatz mit dem
  Satzspeicher; das Objekt ist ein `contract_object` des Snapshots statt einer `identity` der Typregistratur.
- Pseudonymstand: Statt `RecordPseudonymKeyStore` und `PseudonymSealBinding.acquire` zählt der Fall die Zeilen der
  Schlüssel- und Siegeltabelle (leer) und schreibt und liest einen Siegelsatz mit dem Satzspeicher; die Siegellogik
  ist Unit des Moduls `blf-security`.

**Ergebnis des vierten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make gates` Exit 0 (`integration-probe` ohne Abweichung, `DdlFixtureTest` mit den Migrationspaaren);
  `make integration-ddl-schreiben-blf-persistence-postgresql` Exit 0, die fünf bestehenden Paare unverändert;
  `make integration-test-blf-persistence-postgresql` Exit 0, beide Einheiten gelaufen `PASS`,
  `NeutralesUpgradeIntegrationTest` 3 Fälle grün, die Einheit 104 Fälle.
- Im Durchstich, je Klasse ein Lauf allein mit `--tests`, alle grün: `PseudonymKeyStoreDurchstichTest` 4,
  `RegistryLegacyDurchstichTest` 1, `PostgresPseudonymVaultDurchstichTest` 3, `NeuberechnungTest` 11,
  `DurchstichTest` 12 Fälle (die letzten drei gekürzt im dritten Teil).
- Generatorvergleich (`integration-test.sh ddl` am Wegwerf-Stand): unverändert Exit 0; ein geändertes Byte in
  `down.sql` von `pseudonym-state-upgrade` Exit 1 mit Meldung zu `down.sql`; ein geänderter Tabellenname in `up.sql`
  von `access-read-upgrade` Exit 1 mit Meldung zu `up.sql`.
- Ableitung: ein geändertes Byte in `after.yaml` von `identity-revision-upgrade` macht in `DdlFixtureTest` genau
  `identity-revision-upgrade/after.yaml` rot.
- Klasse: `valid_to` mit `DEFAULT now()` im Hinweg von `access-read-upgrade` macht genau „Upgrade des Zugriffs …“ rot.
- Probe: vier Mutationen an einer Kopie von `integration-test.sh` machen je ihre Fälle rot: Quelle und Ziel von
  `schema migrate` vertauscht (Aufruf), Vergleich des Rückwegs entfernt (Rückweg weicht ab, Gegenprobe des Rückwegs),
  Gegenprobe ausgeschaltet (alle drei Gegenproben), Prüfung „Paar und Migrationspaar zugleich“ entfernt (dieser Fall).

**Fünfter Teil: Kante 2 und Migrations-DDL von Vorschritt und Neuberechnung** (10 Fälle in 3 Klassen). Stufe je Fall:

- `PostgresRecordMigrationDurchstichTest` 3 → `PostgresRecordMigrationIntegrationTest` (Move): Integration. Leere
  Datenbank mit der Altform `record-types-legacy.sql` (aus dem Durchstich verschoben, dort ohne weiteren Nutzer; keine
  Kopie, `DurchstichAltformTest` führt sie als Altform ohne Abschnitt). Den Prozess ergänzt der Hinweg des
  Migrationspaars `process-waiting-upgrade`: Ausgang ist das frühere Prozessschema `process-waiting-upgrade-before.yaml`
  unter `ddl/upgrade-vorher/module/` (verschoben aus `blf-process-before-waiting.yaml`, Verweis in
  `docs/referenzanwendung/registry-text-upgrade.md` nachgezogen), Ziel die Kopie von `blf-process` unter
  `ddl/referenzschema/module/`; `upgrade-vorher` trägt es als viertes früheres Modul.
- `RecalculationStandUpgradePostgresTest` 5 und `PostgresRecalculationDurchstichTest` 2 hat der neunte Teil neu
  eingestuft; die folgenden zwei Einträge sind der Stand des fünften Teils.
- `RecalculationStandUpgradePostgresTest` 5: E2E, bleiben im Durchstich. Der Aufbau läuft über Regelfreigabe und
  -aktivierung der Komposition (`RecalculationPriorityFixture.activate`, `Basiskomposition`), der erste Fall dazu über
  den Worker der Neuberechnung (`claim`, `process`).
- `PostgresRecalculationDurchstichTest` 2: E2E, bleiben im Durchstich. Der erste Fall installiert
  `Basiskomposition.schema()`. Der zweite migriert den früheren Stand der Adaptertabelle `blf_recalculation_job` aus
  `registry-text-v2.yaml`; den leitet der Adapter nicht ab (`deriveExtension` weist eine Modulressource mit
  Adaptertabelle ab), und Nr. 8 a) kennt für ein eingefrorenes Schema keine Ableitung außer einer ausgelieferten
  Ressource. Ein Migrationspaar dafür wäre eine neue Form der Ableitung und damit eine Festlegung über den Slice hinaus
  (Architect, [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 8).

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht unverändert im Integrationsfall):

- Zieldokumente: Statt `TargetObjectJson.read` und `TargetObjectJson.grant` (Modul `open-iam-provisioning`, Kante 2)
  liest der Fall `desired` und `verification` mit `JsonReader` und hält die Zuordnung als Map; der gespeicherte Text
  gleicht weiter Zeichen für Zeichen dem der Altform. Das Decodieren ist Unit des Moduls.
- Katalog: Statt gegen die Datenbank des Durchstichs (Durchstich-DDL der Referenzanwendung mit Ergänzung) hält der
  Fall die fünf Tabellen ohne Audit gegen eine Kopie von `referenzschema` und die zwei Audit-Tabellen gegen ihren
  Katalog vor dem Vorschritt, ohne `correlation_id`, deren Form er gesondert prüft. Die Audit-Tabellen der Altform
  führen Spalten des Durchstich-DDL (`tenant_id` und `occurred_at` als Text), die der Vorschritt nicht berührt und das
  Grundschema des Adapters anders führt.

**Ergebnis des fünften Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make gates` Exit 0; `make integration-ddl-schreiben-blf-persistence-postgresql` Exit 0, geändert allein
  `upgrade-vorher` (viertes früheres Modul) und neu `process-waiting-upgrade`;
  `make integration-test-blf-persistence-postgresql` Exit 0, beide Einheiten `PASS`,
  `PostgresRecordMigrationIntegrationTest` 3 Fälle grün, die Einheit 107 Fälle.
- Mutation am Vorschritt `postgresql-record-types.sql`, ein Lauf der Einheit, je genau der Fall rot, der die Zusage
  hält: `visible_until` ohne `AT TIME ZONE 'UTC'` („Vorschritt hält alte UUID Zeiten …“, Sitzung `America/New_York`);
  `payload` von `blf_audit` ohne Default („… ergeben den Katalog einer Neuinstallation“, Audit-Tabellen gegen ihren
  Stand vor dem Vorschritt). Der Bericht der Vertragsfälle fehlt im Wegwerf-Lauf ohne Berichtsverzeichnis
  (`executionError` in `PersistenzVertragsfaelleTest`), kein Befund der Mutation.

**Sechster Teil: Kanten 4 und 7 am registrierten Objektspeicher** (4 Fälle in 2 Klassen; Stufe je Fall Integration,
keiner braucht Worker oder Prozess des Core). Aufbau auf je einer Kopie von `referenzschema` ohne Mandantenzeilen, mit
dem Snapshot `registryStoreTypes` statt der Typregistratur aus `RegistryStoreTestTypes` und `OrgUnit`; beide
Herkunftsklassen sind geteilt, ihre übrigen Fälle sind Unit oder E2E nach `slice-383`:

- `RegistryObjectPortDurchstichTest` 3 → `RegistryObjectPortIntegrationTest`: „portabler Zustand …“, „LIST vergleicht
  …“, „eine innerhalb desselben Mandanten …“.
- `ObjectVersionProvenancePostgresTest` 1 → `ObjectVersionProvenanceIntegrationTest`: „Beleg bleibt
  transaktionsgebunden …“.

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht unverändert im Integrationsfall):

- „portabler Zustand …“ und „LIST vergleicht …“: Statt `commands.create` und `queries.get` der Komposition legt der
  Speicher die Objekte mit `insert` an und liest sie mit `find`; der Fall hält die Mikrosekunde als Grenze des
  Speichers (Nanosekunden geschrieben, Mikrosekunden gelesen). Die Prüfung der Werte vor dem Speicher ist Sache des
  Objektports im Core.

**Ergebnis des sechsten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make integration-test` Exit 0, vier Einheiten `PASS` (Archiv neu gelaufen, Persistenz übernommen);
  `make gates` Exit 0; `make integration-test-blf-persistence-postgresql` Exit 0, `RegistryObjectPortIntegrationTest`
  3 und `ObjectVersionProvenanceIntegrationTest` 1 Fall grün, die Einheit 111 Fälle.
- Im Durchstich, je Klasse ein Lauf allein mit `--tests`, beide grün: `RegistryObjectPortDurchstichTest` 5,
  `ObjectVersionProvenancePostgresTest` 3 Fälle.
- Mutation je Klasse im Hauptcode, ein Lauf der Einheit, je genau der Fall rot, der die Zusage hält: `typeOf` nimmt
  zwei Treffer im Mandanten an (`check(found.size <= 2)`, „eine innerhalb desselben Mandanten …“); `record` ohne
  Bedingung der in dieser Transaktion geschriebenen Version („Beleg bleibt transaktionsgebunden …“). Wie im fünften
  Teil fehlt der Bericht der Vertragsfälle im Wegwerf-Lauf (`executionError`).

**Halt nach dem sechsten Teil.** Offen waren die 17 Fälle der Liste „Offen“; die Fälle mit Kante 3 (Audit) brauchten
feste Kettenglieder mit Kopplungsfall gegen den Core und tragen den siebten Teil.

**Siebter Teil: Kanten 1 und 3 an den Audit-Ketten** (15 Fälle in 6 Klassen; Stufe je Fall Integration, keiner
braucht Worker oder Prozess des Core). Aufbau auf je einer Kopie von `grundschema` ohne Mandantenzeilen oder auf einer
leeren Datenbank mit Altform; die Glieder schreibt statt `ChainedAuditWriter` der Testtyp `Kettenglieder` unter
`src/test/` der Persistenz über den Port `AuditLog` (Vorgänger aus Kopf oder Wurzel, Hash aus `blf-model`):

- `AuditSchreibpfadDurchstichTest` 3 → `AuditSchreibpfadIntegrationTest` (Move).
- `AuditSupplementDurchstichTest` 2 → `AuditSupplementIntegrationTest` (Move, mit `AuditSupplementVectors` und
  `audit/supplement-vectors.tsv`).
- `KetteMitDriftTest` 1 → `KetteMitDriftIntegrationTest` (Move).
- `AuditLesepfadDurchstichTest` 5 von 7 → `AuditLesepfadIntegrationTest`; die zwei Fälle des Ausstellerlesers (U
  security, `slice-393`) bleiben im Durchstich.
- `AuditCheckpointPostgresSignaturesTest` 1 → `AuditCheckpointSignaturenIntegrationTest` (Move), Vektoren als Kopie
  `audit/checkpoint-signatures.tsv` bei den Fixtures (Kante 1).
- `AuditVerifierDurchstichTest` 3 → neue Klasse `AuditPruefLesebildIntegrationTest` mit den Zusagen des Adapters;
  die drei Fälle bleiben unverändert im Durchstich (Liste oben; neunter Teil: Träger `slice-393`).

Kopplung in `make test`: `AuditKopplungCoreTest` der Referenzanwendung hält die Glieder von `Kettenglieder` gegen
`ChainedAuditWriter` (beide Ketten, leerer und belegter Kopf, Abbruch an denselben Entwürfen ohne Glied) und die Kopie
der Vektoren Byte für Byte gegen `audit-checkpoint-signatures.tsv` von `blf-security`. `DurchstichAltformTest` hält die
neue Altform `durchstich-audit.sql` (Audit-Abschnitte des Durchstich-DDL) gegen `schema/durchstich.sql`;
`audit-writer-legacy.sql` ist handgeschrieben und steht in `OHNE_KOPIE`.

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht unverändert im Integrationsfall):

- Altfälle in Schreib- und Lesepfad: Statt `Basiskomposition.schema()` erweitert die Altform `durchstich-audit.sql`
  die Altform `audit-writer-legacy.sql`; beide Stände sind dieselben Abschnitte des Durchstich-DDL.
- „Altzeile und exakte Fachwerte …“: Statt `StoredAuditVerifier` (Core) liest der Fall die Kette über
  `verificationRecords` in einer schreibfreien Transaktion und hält Alt- und Folgeglied als lesbar in Kettenfolge; die
  Prüfung über diesem Lesebild ist Logik des Core.
- `KetteMitDrift…`: Ohne Mandantenzeile (die Audit-Tabellen haben keinen Fremdschlüssel); `occurred_at` liest der
  Fall als Zeitstempel der Spalte des Grundschemas statt als Text des Durchstich-DDL.
- Feste Signaturen: Statt `AuditVerificationComposition` prüft der Fall jede Signatur nach dem Rücklesen mit JCA über
  unabhängig gebildete Bytes (`PruefpunktBytes`) und hält die um eine Nanosekunde geänderte Signaturzeit als
  ungültig; die Befunde `CHECKPOINT_SEQUENCE_GAP` und `CHECKPOINT_HEAD_MISMATCH` des synthetischen Kopfs sind Logik
  des Core.
- Die drei Fälle von `AuditVerifier…`: Ihre Zusicherungen sind Befunde von `StoredAuditVerifier` (`HASH_MISMATCH`,
  `CHAIN_BROKEN`, `RESTORE_GAP`, `TENANT_UNKNOWN`, `NOT_INITIALIZED`), kein anderer Fall hält `CHAIN_BROKEN` und
  `NOT_INITIALIZED`. Ein Umzug ohne den Verifier verlöre sie; die Fälle bleiben deshalb, bis `slice-393` die Prüflogik
  in die Unit-Stufe zieht (neunter Teil: Stufe Unit des Core, Träger `slice-393`). Der Integrationsfall hält, was der
  Adapter dazu beiträgt: ein Lesebild für Seiten,
  Prüfpunkte und Kopf trotz gleichzeitigem Append und Archivwechsel, die geänderte Zeile lesbar mit falschem Hash, die
  beschädigte als `Damaged` an ihrer Stelle bei fehlschlagendem gewöhnlichem Lesen, die Lücke nach dem Löschen,
  Prüfpunkte mit großen Sequenzen und Signaturzeit exakt und signaturgültig, leere Ketten ohne Kopf-Anlage und die
  Abweisung von `lockHead` im schreibfreien Adapter.

**Ergebnis des siebten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make integration-test-blf-persistence-postgresql` Exit 0; `make gates` Exit 0 mit `AuditKopplungCoreTest` 3 und
  `DurchstichAltformTest` 3 Fällen grün.
- Mutation je Klasse im Hauptcode, ein Lauf der Einheit, je der Fall rot, der die Zusage hält: Kopf ohne
  `FOR UPDATE` („der konkurrierende Installationsappend wartet …“, dazu PERS-CT-16 der Vertragsfälle); Archivpräfix
  mit `<>` statt `<` („das Archivpräfix ändert sich dauerhaft, monoton …“); `drift` als null geschrieben
  (`KetteMitDrift…` und „beide Audit-Ketten binden ihre Wurzel …“); Ergänzung als `{}` geschrieben
  (`AuditSupplement…` und „Altzeile und exakte Fachwerte …“); Signaturzeit beim Lesen um 1 ns verschoben
  (`AuditCheckpointSignaturen…`, zwei Fälle von `AuditPruefLesebild…` und zwei von `AuditLesepfad…`); beschädigte Zeile
  wirft statt `Damaged` („Seiten Prüfpunkte und Kopf bleiben … in demselben Lesebild“). Kopplung in `make test`:
  `Kettenglieder` ohne Vorgänger aus dem Kopf macht in `AuditKopplungCoreTest` „beide Schreiber legen … dieselben
  Glieder …“ rot. Wie im fünften Teil fehlt der Bericht der Vertragsfälle im Wegwerf-Lauf (`executionError`).

**Achter Teil: Kanten 2 und 4 an Dezimallisten und Principal-Paaren** (2 Fälle in 2 Klassen; Stufe je Fall
Integration, keiner braucht Worker oder Prozess des Core). Beide Herkunftsklassen sind geteilt, ihre übrigen Fälle
sind Unit oder E2E nach `slice-383`:

- `MultiRelationPathDurchstichTest` 1 („Objektspalte und Historie …“) → `DezimallistenIntegrationTest` auf dem neuen
  Paar `listenobjekt` aus dem Snapshot `listenobjektTypes` statt `Referenzschema.registry` und `Basiskomposition`. Der
  Typ liegt als Testtyp `ListenobjektTestTypes` unter `src/test/` der Referenzanwendung; die zwei E2E-Fälle im
  Durchstich nutzen ihn statt ihres privaten Typs, und `DdlFixtureCoreTest` hält Snapshot und `schema.yaml` dagegen.
- `PrincipalIdentityDurchstichTest` 1 („exakte Eindeutigkeit …“) → `PrincipalLinkIntegrationTest` auf `referenzschema`
  ohne Mandantenzeilen. Kein neues Paar: `iam_principal_link` liegt mit der Modulkopie von `open-iam-identity` schon
  in `referenzschema`, und der Fall braucht keine Identitäten als Objekte (kein Fremdschlüssel). Die Spalten des
  Paars schreibt der Testtyp `Principalpaar` unter `src/test/` der Persistenz (Kante 2); `PrincipalpaarKopplungTest`
  der Referenzanwendung hält ihn gegen `PrincipalPair` des Moduls. Kante 5 (`ArchivePostgresFixture`) braucht der
  Fall nicht.

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht unverändert im Integrationsfall):

- Dezimallisten: Statt `Basiskomposition` und Mandantenzeile schreibt und liest der Fall über den registrierten
  Objektspeicher in einer eigenen Transaktion; die Schema-Version ist leer wie im Snapshot.
- Principal-Paare: Statt `identityReads().principals.resolve` (Modul `open-iam-identity`) sucht der Fall wie das
  Modul über den Index `iam_principal_link_lookup` und vergleicht `principal_pair`; statt `app.commands.create`
  stehen zufällige Kennungen als `identity_id`, statt `keys.digest` ein SHA-256 aus Schlüsselkennung und Paar als
  `principal_key`. Die Auflösung über diesen Lesepfad ist Logik des Moduls.

**Ergebnis des achten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make gates` Exit 0 mit `DdlFixtureCoreTest` 9 und `PrincipalpaarKopplungTest` 1 Fall grün;
  `make integration-test` Exit 0, vier Einheiten `PASS` (Archiv als Stichprobe, Persistenz übernommen);
  `make integration-test-blf-persistence-postgresql` Exit 0, `DezimallistenIntegrationTest` 1 und
  `PrincipalLinkIntegrationTest` 1 Fall grün.
- Im Durchstich, je Klasse ein Lauf allein mit `--tests`, alle grün: `AuditLesepfadDurchstichTest` 2,
  `MultiRelationPathDurchstichTest` 2, `PrincipalIdentityDurchstichTest` 15 Fälle.
- Mutation je Klasse im Hauptcode, ein Lauf der Einheit, je genau der Fall rot, der die Zusage hält: Dezimalliste
  ohne Prüfung der kanonischen Zahl („Objektspalte und Historie lesen nur kanonische Dezimalstrings …“); SQLSTATE
  23P01 nicht als `RecordViolation` („exakte Eindeutigkeit speichert lange Principalpaare …“). JSON beim Lesen ohne
  Kanonisierung macht allein `PostgresRecordValuesIntegrationTest` rot, nicht den Fall der Principal-Paare.
  Kopplung in `make test`: `Principalpaar` mit Suchschlüssel aus der Kennung allein macht `PrincipalpaarKopplungTest`
  rot, `listen_ziel` mit `max` 2 im Snapshot „der Snapshot des Listenobjekts gleicht …“ in `DdlFixtureCoreTest`.

**Neunter Teil: die zehn Fälle `I P` aus Review F-1** (Plan vor Code; Stufe je Fall Integration, außer wo genannt;
ersetzt die Einstufung als E2E im fünften Teil):

- `PostgresRecalculationDurchstichTest` 2 → `AuftragsspeicherUpgradeIntegrationTest` (Move). Neue Paare aus Kopien:
  `auftrag-historisch` (Tabelle `blf_recalculation_job` aus der Kopie von `registry-text-v2.yaml`), `auftrag-aktuell`
  (`deriveExtension` des Adapters), Migrationspaare `auftrag-upgrade` (historisch → aktuell) und `auftrag-praezision`
  (ohne Restspalten → historisch). Statt `Basiskomposition.schema()` die Altform `durchstich-neuberechnung.sql`
  (Abschnitte des Durchstich-DDL), statt `recalculation-job-legacy.sql` aus dem Durchstich dessen Kopie unter
  `altformen/`. `DurchstichAltformTest` hält beide Kopien Byte für Byte gegen die Ressourcen des Durchstichs.
- `RecalculationStandUpgradePostgresTest` 4 von 5 → `BerechnungsstandUpgradeIntegrationTest` (neue Klasse, die
  Herkunft ist geteilt). Paare `berechnungsstand-vorher` (Referenzschema ohne `blf_recalculation_stand`) und
  `berechnungsstand` (`deriveExtension` dieser Tabelle); `DdlFixtureCoreTest` hält `berechnungsstand` gegen
  `Referenzschema.recalculationStands()`. Lebenszyklus, Quittung, Auftrag und Aktivierungsgruppe legt der Fall über
  Sätze und Auftragsspeicher an statt über Regelfreigabe der Komposition.
- „d migrate erhaelt alte Auftraege …“ bleibt im Durchstich, Stufe E2E: Er läuft Aufträge mit dem Worker der
  Neuberechnung (`claim`, `process`); Träger `slice-389` (dort in der DoD genannt). `PostgresRecalculationStandUpgrade`
  hat die vier Fälle oben in der Integration.
- `AuditVerifierDurchstichTest` 3: Stufe Unit des Core, Träger `slice-393`; die Fälle bleiben unverändert im
  Durchstich, bis `slice-393` sie übernimmt (dort in §1 namentlich genannt). Ihre Zusagen sind Befunde von
  `StoredAuditVerifier`, kein anderer Fall hält `CHAIN_BROKEN` und `NOT_INITIALIZED`; den Beitrag des Adapters hält
  `AuditPruefLesebildIntegrationTest` (siebter Teil).

Kopplung in `make test`: `DurchstichAltformTest` hält die Abschnitte von `durchstich-neuberechnung.sql` gegen
`schema/durchstich.sql` und die ganzen Kopien `recalculation-job-legacy.sql` und `registry-text-v2.yaml` Byte für
Byte gegen die Ressourcen des Durchstichs (`processTestResources` kopiert sie nach `durchstich/schema/`);
`DdlFixtureCoreTest` hält `berechnungsstand/schema.yaml` gegen `Referenzschema.recalculationStands()`.

Satztabelle, Ausnahmen mit Grund (jede übrige Zusicherung steht unverändert im Integrationsfall):

- `BerechnungsstandUpgrade…`: Lebenszyklus (`ACTIVE`) und Quittung mit Folgenummer legt der Fall als Sätze an, die
  Aktivierungsgruppe über `insertActivation`; die Regelfreigabe der Komposition entfällt, ebenso die Werte des Objekts
  und die Outbox, die der Upgrade-Einstieg nicht liest. Der Zielname im vierten Fall ist eine Sicht wie im Durchstich.
- `AuftragsspeicherUpgrade…`: Den Katalogvergleich bildet eine Abfrage auf `pg_attribute`, `pg_constraint` und
  `pg_index` der Tabelle `blf_recalculation_job` statt `RegistryTextUpgrade.catalogDigest` der Referenzanwendung. Sie
  prüft weniger Felder als `catalogDigest`, darunter keine Kollation;
  Rück- und Hinweg kommen aus dem Migrationspaar statt aus einem Generatorlauf im Fall.

**Ergebnis des neunten Teils** (Mutationen in einem Wegwerf-Arbeitsbaum auf dem Inhaltsstand, danach entfernt):

- `make integration-test-blf-persistence-postgresql` Exit 0 mit `AuftragsspeicherUpgrade…` 2 und
  `BerechnungsstandUpgrade…` 4 Fällen grün; `make integration-test` Exit 0, fünf Einheiten `PASS`; `make gates` Exit 0
  mit `DdlFixtureCoreTest` 10 und `DurchstichAltformTest` 4 Fällen grün.
- Im Durchstich, ein Lauf je Klasse: `RecalculationStandUpgradePostgresTest` 1 und `AuditVerifierDurchstichTest` 12
  Fälle grün (nach Rückkehr der drei Fälle).
- Mutationen, je der Fall rot, der die Zusage hält: Folgenummer `newer.sequence < older.sequence` im Auftragskonflikt
  („hoehere erledigte Berechnung …“, „vorinstallierte leere Zieltabelle …“); ohne die Fälle fehlender Quittung
  („fehlende historische Quittung …“); Restspalte ohne Ersatz 0 bei SQL-NULL (beide Fälle von
  `AuftragsspeicherUpgrade…`). Kopplung: geänderte Kopie `recalculation-job-legacy.sql` („jede ganze Kopie …“ in
  `DurchstichAltformTest`), geänderte Spalte in `berechnungsstand/schema.yaml` („der Berechnungsstand der Persistenz
  …“ in `DdlFixtureCoreTest`).

**Befund V-2 der Verifikation, Träger
[ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md)** (Proposed). Drei Paare der
Persistenz tragen einen früheren Stand, den der Adapter nicht mehr ableitet: `auftrag-historisch` (Ausschnitt aus der
Kopie von `registry-text-v2.yaml`), `auftrag-praezision` (Ausgang ohne die Restspalten) und `berechnungsstand-vorher`
(Referenzschema ohne `blf_recalculation_stand`). Grund:
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 8 a) kennt keine eingefrorene Form. Die
Spezifikation zieht nach Annahme der ADR durch den Menschen nach. Akzeptiertes Negativ: Bis die Folge-ADR angenommen
ist, sind die drei Paare nur über die Byte-Kopplung und b) gehalten, nicht über den Adapter. Das ist harmlos, weil sich
ein früherer Stand nicht mehr ändert und `auftrag-aktuell` den heutigen Stand über den Adapter hält.

**Erledigt:** Der Mensch hat
[ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md) angenommen; `SPEC-542`
Anm. 10 Nr. 8 a) führt die eingefrorene Kopie als dritte Form. Die drei Paare sind damit gedeckt.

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
  den Austritt über alle Speicher trägt
  [slice-400](../done/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md).
- `PostgresRecordStore` ohne Modulressourcen kommt allein in Testquellsätzen vor; die umgezogenen Durchstich-Fälle
  binden je Speicher die Modulressourcen, deren Tabellen er bedient (aus §6 von slice-400). Stand nach dem Merge von
  `main`: Die umgezogenen Fälle binden ihn an Modulkopien — `PostgresRecordValues…` an `durchstich-record` und
  `durchstich-record-values` (Kopie unter `ddl/schemaableitung/module/`, `DurchstichAltformTest` hält sie gegen die
  Ressource), `PrincipalLink…` an `open-iam-identity`, `Provisionierungsspeicher…` an `open-iam-provisioning`,
  `PersistenzSignaturen…` an `blf-catalog` und `open-iam-provisioning`; der Rollback-Fall des Audit-Schreibpfads
  schreibt statt in eine Probetabelle über `PostgresCounterStore`. Ohne Modulressourcen bleiben in der Integration
  allein Fälle, die den Konstruktor selbst prüfen (`PostgresSchemaIntegrationTest` „unconfigured“,
  `SatzspeicherTabellen`, der zweite aus `slice-400`). Im Durchstich nutzen ihn weiter die Fixtures
  `ProzessRechteFixture` und `MutationRightsFixture` und die Klassen `SourcePseudonymEqualityDurchstichTest`,
  `PrincipalIdentityDurchstichTest`, `ProzessLadeauditDurchstichTest`, `TenantAllowlistPostgresTest`, `ProzessTest`
  und `ProzessArbeitsTest`; darunter sind Fälle der Stufe E2E und in `PrincipalIdentityDurchstichTest` Fälle, die
  `slice-383` als Unit (`U identity`) führt, keiner der Stufe Integration der Persistenz.
- Die Kopie `recalculation-job-legacy.sql` im Quellsatz `durchstich` hat außer der Kopplung in `DurchstichAltformTest`
  keinen Nutzer mehr; sie entfällt mit `slice-389`.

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

- **Was hat funktioniert:** Die Fälle der Stufe `I P` liegen in der Integrationseinheit der Persistenz (135 Fälle),
  ohne Komposition: Jede Kante aus §3 von `slice-383` ersetzt ein Testtyp oder eine Kopie mit Kopplungsfall in
  `make test` (`Provisionierungsauftrag`, `Principalpaar`, `Kettenglieder`, Modul- und Altform-Kopien). Je Klasse
  machte eine Mutation im Hauptcode den Integrationsfall rot, die Mutation der Verifikation an
  `PostgresRecalculationStandUpgrade` ebenso. Die Persistenz steht unter „Umgestellte Adapter“.
- **Was ging anders als geplant:** Der Slice lief in neun Teilen. Frühere Schemastände (`auftrag-historisch`,
  `auftrag-praezision`, `berechnungsstand-vorher`) leitet der Adapter nicht mehr ab; ihre Form ging als
  [ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md) an den Menschen und ist
  angenommen.
- **Abweichung von DoD-Zeile 1:** Die Zeile kennt als Ausgang neben der Integration allein E2E mit Träger `slice-389`.
  Die drei Fälle von `AuditVerifierDurchstichTest` gehen an die Unit-Stufe des Core mit Träger
  [slice-393](../done/slice-393-logik-von-security-und-katalog-aus-dem-durchstich-ziehen.md) (dort in §1
  namentlich): Ihre Zusicherungen sind Befunde von `StoredAuditVerifier`; den Anteil des Adapters hält
  `AuditPruefLesebildIntegrationTest`. „d migrate erhaelt alte Auftraege …“ geht wie in der Zeile vorgesehen an die E2E
  mit Träger [slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md) (dort in der DoD).
- **Doku-Update:** `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md`,
  `docs/referenzanwendung/registry-text-upgrade.md`; `SPEC-542` Anm. 10 Nr. 8, Nr. 8 a) und Nr. 9 mit Historie.
- **Review:** [Review](../../../reviews/2026-12-12-slice-399-review.md). F-1 (MEDIUM, `I P`-Fälle allein im
  Durchstich trotz „Umgestellte Adapter“) behoben mit `BerechnungsstandUpgradeIntegrationTest` und
  `AuftragsspeicherUpgradeIntegrationTest`; F-2 (MEDIUM, Träger genannt, beim Träger nicht eingetragen) behoben in
  `slice-393` und, nach V-1, in `slice-389`; F-3 und F-4 (LOW) behoben; F-5 (INFO) ohne Aktion.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-399-verifikation.md), bestanden mit Auflagen.
  V-1 behoben (Träger `slice-389` eingetragen); V-2 durch
  [ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md) gedeckt (angenommen,
  `SPEC-542` Anm. 10 Nr. 8 a) nachgezogen); V-3 und V-4 behoben (Sensor-Satz und Planabsatz; engere Katalogmenge in
  der Satztabelle); V-5 als Risiko in §6 von `slice-389` eingetragen.
- **Belege mit Commit:** `main` (`7d0aae010`) ist Merge-Basis, `git merge --no-ff main` meldete „Bereits aktuell“.
  Auf `f1da704ef`: `make gates` Exit 0 (`contract-test` 556 Fälle PASS, `stempel-check` gültig) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nacheinander
  `make durchstich` (Exit 0, 304 Fälle, 0 rot, darin `RecalculationStandUpgradePostgresTest` 1 und
  `AuditVerifierDurchstichTest` 12 Fälle, 9 min 42 s) und `make durchstich-keycloak` (Exit 0, 12 Fälle). Auf
  `9a1d288be`, der gegenüber `f1da704ef` allein `docs/` und `spec/` ändert: `make durchstich-ganzer-weg` (Exit 0,
  1 Fall), `make contract-test` (Exit 0, 556 Fälle PASS), `make integration-test` (Exit 0, 5 Einheiten PASS, vier
  übernommen, `ddl-blf-archive-postgresql` als Stichprobe) und `make stempel-check` (Exit 0, keine Einheit ohne
  gültigen Stempel); kein Stempel änderte sich. Danach ändern die Commits des Zweigs allein `docs/`.
- **Risiken aus §6:**
  - Worker oder Prozess des Core: **eingetreten** — „d migrate …“ läuft Aufträge mit dem Worker der Neuberechnung und
    geht an die E2E (`slice-389`); den Anteil des Adapters halten die Fälle von `BerechnungsstandUpgrade…`.
  - Einheit wird lang: **entfallen** — die Integrationseinheit der Persistenz braucht für 135 Fälle 83 s Testzeit
    (Summe der Berichte), die drei Durchstiche zusammen über zehn Minuten; der Trigger von
    [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) trifft nicht.
  - Kante ohne Komposition nicht ersetzbar: **entfallen** — jede Kante ersetzt ein Testtyp oder eine Kopie mit
    Kopplungsfall; was im Durchstich bleibt, bleibt wegen Logik des Core (Worker, `StoredAuditVerifier`).
  - `eraseTenant` allein über die Tabellen seiner Module: **entfallen** — getragen von
    [slice-400](../done/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md), in `done/`.
  - `PostgresRecordStore` ohne Modulressourcen: **entfallen** — jeder umgezogene Fall bindet die Modulressourcen
    seiner Tabellen; die übrigen Nutzer sind Fälle der Stufen E2E und Unit im Quellsatz `durchstich`, die mit ihren
    Klassen nach den Zielen von `slice-389` und `slice-393` umziehen.
  - Ressource `recalculation-job-legacy.sql` ohne Nutzer: **weiter offen** — Träger
    [slice-389](../in-progress/slice-389-durchstich-in-die-e2e-targets-ueberfuehren.md), dort in §6 eingetragen.
- **Lerneintrag (geschärfte Regel, Review):** Die Klasse „ein Pflichtlauf entfällt, bevor seine Fälle umgezogen
  sind“ trat zum zweiten Mal auf (nach `slice-387`), diesmal über Fälle, deren Träger der Plan nannte, die Träger
  aber nicht eintrugen (F-1, F-2, V-1). Gefunden hat sie das Review, weil es jede Klasse der Inventur gegen den
  Quellsatz `durchstich` zählte, statt die Zahlen des Plans zu übernehmen. Daraus: Weist ein Slice einen Fall einem
  anderen Slice zu, trägt er ihn im selben Commit in dessen Plan ein, mit Fall, Stufe und Grund; eine Nennung allein
  im eigenen Plan ist keine Übergabe. Durchsetzung: Review.
- **Beobachtungs-Register:** Evidenz `slice-399` zu `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle`
  ([Eintrag](../observations/BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle/observation.md)), zweites
  Auftreten, Stand offen; kein Eintrag erreicht mit diesem Slice die Schwelle 3.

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
