# Slice slice-426: Integrationsfälle von Persistenz, Archiv und Keycloak-Connector mit Tags versehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1, Nr. 3
c) und Nr. 5) · [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 und Nr. 4 a)) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Integrationsfälle der PostgreSQL-Persistenz, des Archivs und des Keycloak-Connectors tragen ihre
Festlegungen als `@spec` im KDoc, soweit sie sie prüfen: 32 Dateien mit 151 Fällen in drei Gruppen (Stand 2026-12-13).
Zusammen ist eine Datei mit 6 Fällen schon mit `@spec`, 15 Dateien mit 96 Fällen nennen eine Kennung im Kommentar
(nicht jede prüft der Fall), 16 Dateien mit 49 Fällen keine; dazu elf Hilfsdateien ohne Fall.

1. Audit, Auditkette, Tresor und Signaturen: `AuditPruefLesebildIntegrationTest`, `AuditSchreibpfadIntegrationTest`,
   `AuditLesepfadIntegrationTest`, `AuditSupplementIntegrationTest`, `AuditCheckpointSignaturenIntegrationTest`,
   `KetteMitDriftIntegrationTest`, `PostgresPseudonymVaultIntegrationTest` und `PersistenzSignaturenIntegrationTest` —
   acht Dateien mit 30 Fällen; vier Dateien mit 18 Fällen nennen heute eine Kennung im Kommentar, vier mit 12 Fällen
   keine.
2. Objekt-, Relations- und Datensatzspeicher, Sperren, Zähler, Befehlsspeicher, Provisionierungsspeicher und Registry:
   `ObjektUndRelationsspeicherIntegrationTest`, `RecordstoreUndMandantensatzIntegrationTest`,
   `ProvisionierungsspeicherIntegrationTest`, `PostgresRecordValuesIntegrationTest`,
   `PostgresRecordMigrationIntegrationTest`, `PostgresCounterStoreIntegrationTest` (trägt ein `@spec`),
   `PostgresCommandStoreIntegrationTest`, `PostgresCommandLockIntegrationTest`, `PostgresTenantLockIntegrationTest`,
   `RegistryObjectPortIntegrationTest`, `ObjectVersionProvenanceIntegrationTest`, `DezimallistenIntegrationTest` und
   `PrincipalLinkIntegrationTest` — 13 Dateien mit 60 Fällen; sechs Dateien mit 47 Fällen nennen heute eine Kennung im
   Kommentar, sieben mit 13 Fällen keine.
3. Outbox, Neuberechnungsspeicher, Schema und Upgrades der Persistenz, Archiv und Keycloak-Connector:
   `OutboxUndNeuberechnungsspeicherIntegrationTest`, `PostgresOutboxStoreIntegrationTest`,
   `PostgresRecalculationIntegrationTest`, `PortableRecalculationBlocksIntegrationTest`,
   `PostgresSchemaIntegrationTest`, `NeutralesUpgradeIntegrationTest`, `AuftragsspeicherUpgradeIntegrationTest`,
   `BerechnungsstandUpgradeIntegrationTest`, `PersistenzVertragsfaelleTest` (Vertragsfälle; der Tag ist nicht nötig,
   ein Tag nur, wo der Fall mehr nennt als die `ruleId`), `ArchiveIntegrationTest` und `KeycloakIntegrationTest` — elf
   Dateien mit 61 Fällen; sechs Dateien mit 37 Fällen nennen heute eine Kennung im Kommentar, fünf mit 24 Fällen keine.

Der Slice trägt den Gegenstand von `slice-427` und `slice-428`: Alle drei Gruppen brauchen dieselbe Testumgebung
(`make integration-test` mit Docker) und denselben Lauf der Closure, und kein Start-Trigger einer Gruppe hängt an einem
Slice der anderen.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt), `slice-427` und `slice-428` (Gegenstand, §3 und DoD sind hier zusammengeführt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix.
- Keine Tags in den Dateien ohne Fall (`AuditSupplementVectors.kt`, `PruefpunktBytes.kt`, `CommitFehler.kt`,
  `SatzspeicherTabellen.kt`, `PolicyDatenSicht.kt`, `MitPersistenzUmgebung.kt`, `PersistenzTestumgebung.kt`,
  `OutboxZeilen.kt`, `ArchiveTestumgebung.kt`, `KeycloakTestumgebung.kt`, `KeycloakZiel.kt`) — sie sind Hilfsdateien des
  Quellsatzes; ein Tag an einer Klasse ohne Fall gilt für keinen Fall und das Werkzeug meldet ihn als Hinweis. Ihre
  Kennungen im Kommentar bleiben, wie sie sind.
- Kein Tag für eine Kennung, die der Fall nicht prüft; `SPEC-542` (Rahmen der Stufe) ist keine Festlegung, die ein
  Fall prüft, wenn er allein den Rahmen nutzt — der Tag nennt, was der Fall belegt, nicht, womit er läuft.
- Kein Ergebnis in der Matrix: Integration zählt getaggt, nicht bestanden
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 c)); ob und wie das
  Ergebnis lesbar wird, trägt
  [slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md), nicht dieser
  Slice.
- Kein strenger Modus — Re-Evaluierungs-Trigger der ADR, nach dem letzten Nachtag-Slice.
- Kein Umbenennen von Fällen und keine Änderung der Fixtures, des DDL oder der Compose-Datei — die Eingänge der
  Generator-Einheit bleiben unberührt, nur der Quellsatz `src/integration/kotlin` ändert sich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Tags: Jeder Fall der Dateien aus §3, der eine Festlegung prüft, trägt sie als `@spec`
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Vertragsfälle von
      `PersistenzVertragsfaelleTest` tragen keinen Tag, weil der Bericht ihre Kennung liefert (`SPEC-545` Anm. 12 Nr. 2
      b)), und ein Fall, der keine Festlegung prüft, trägt keinen Tag; §7 nennt beide mit Datei.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form; die Matrix liegt mit Commit vor, erzeugt
      nach dem letzten Merge von `main` in den Zweig.
- [ ] Läufe: `make gates` grün; `make integration-test` Exit 0 mit gültigem Stempel jeder berührten
      Integrationseinheit, die Stempel sind committet; `make stempel-check` nennt keine Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| 30 Dateien unter `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/` (Gruppe 1: acht, Gruppe 2: 13, Gruppe 3: neun; Liste in §1 und in der Tabelle unten) | update | Tag-Form und Zuordnung nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `ArchiveIntegrationTest.kt` unter `blf/adapters/driven/blf-archive-postgresql/src/integration/` | update | dito |
| `KeycloakIntegrationTest.kt` unter `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` | update | dito |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| Persistenz, Quellsatz `integration`: Audit, Tresor, Signaturen | Test-Slices der Persistenz ändern `src/test`, nicht `src/integration`: [slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) | alle Fälle der acht Dateien | jetzt; drei Gruppen, ein Lauf `make integration-test` |
| Persistenz, Quellsatz `integration`: Objekte, Datensätze, Sperren, Zähler | [slice-338](../open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md), [slice-347](../open/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md), [slice-348](../open/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) ändern `src/test` | alle Fälle der 13 Dateien | jetzt |
| Persistenz, Archiv, Connector: Quellsatz `integration` | [slice-341](../open/slice-341-postgresql-archiv-abdecken.md), [slice-349](../open/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md), [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md), [slice-339](../open/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md) ändern `src/test` | alle Fälle der elf Dateien | jetzt |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`232675949`, 2026-12-13) mit `git ls-files` über die in §1
genannten Dateien und die Hilfsdateien daneben in `src/integration` von `blf-persistence-postgresql`,
`blf-archive-postgresql` und `open-iam-connector-keycloak` (`.kt` und `.java`); Fälle sind die Zeilen mit `@Test`,
`@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang (Messbefehl je Datei:
`grep -cE '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'`), Kennungen die `LH-`, `SPEC-` und
Katalog-Kennungen im Text der Datei. Summe: 32 Dateien mit Fall (151 Fälle), davon 1 mit `@spec` (6 Fälle), 15 mit
Kennung im Kommentar (96) und 16 ohne Kennung (49); 11 Hilfsdateien ohne Fall. Je Gruppe: 8 Dateien mit 30 Fällen,
13 mit 60, 11 mit 61. Der Lauf misst am Start neu (Schritt 12 von `implement-slice.md`); weicht die Messung ab, gilt
sie, und §1 und die DoD ziehen im selben Commit nach.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `AuditPruefLesebildIntegrationTest.kt` | 6 | 0 | SPEC-222 | wie Spalte davor; Stelle am Start zu messen |
| `AuditSchreibpfadIntegrationTest.kt` | 3 | 0 | — | am Start zu messen |
| `AuditLesepfadIntegrationTest.kt` | 5 | 0 | — | am Start zu messen |
| `AuditSupplementIntegrationTest.kt` | 2 | 0 | SPEC-123 SPEC-441 | wie Spalte davor; Stelle am Start zu messen |
| `AuditCheckpointSignaturenIntegrationTest.kt` | 1 | 0 | — | am Start zu messen |
| `KetteMitDriftIntegrationTest.kt` | 1 | 0 | SPEC-123 SPEC-441 | wie Spalte davor; Stelle am Start zu messen |
| `PostgresPseudonymVaultIntegrationTest.kt` | 3 | 0 | — | am Start zu messen |
| `PersistenzSignaturenIntegrationTest.kt` | 9 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-402 SPEC-441 SPEC-446 | wie Spalte davor; Stelle am Start zu messen |
| `AuditSupplementVectors.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `PruefpunktBytes.kt` | 0 | — | SPEC-222 | kein Fall, kein Tag-Ziel |
| `CommitFehler.kt` | 0 | — | SPEC-087 SPEC-441 | kein Fall, kein Tag-Ziel |
| `ObjektUndRelationsspeicherIntegrationTest.kt` | 12 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-441 | wie Spalte davor; Stelle am Start zu messen |
| `RecordstoreUndMandantensatzIntegrationTest.kt` | 14 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-441 SPEC-446 | wie Spalte davor; Stelle am Start zu messen |
| `ProvisionierungsspeicherIntegrationTest.kt` | 7 | 0 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-300 SPEC-446 | wie Spalte davor; Stelle am Start zu messen |
| `PostgresRecordValuesIntegrationTest.kt` | 6 | 0 | PERS-CT-14 | wie Spalte davor; Stelle am Start zu messen |
| `PostgresRecordMigrationIntegrationTest.kt` | 3 | 0 | — | am Start zu messen |
| `PostgresCounterStoreIntegrationTest.kt` | 6 | 1 | SPEC-441 | Tags vorhanden; Rest am Start zu messen |
| `PostgresCommandStoreIntegrationTest.kt` | 2 | 0 | — | am Start zu messen |
| `PostgresCommandLockIntegrationTest.kt` | 2 | 0 | SPEC-443 | wie Spalte davor; Stelle am Start zu messen |
| `PostgresTenantLockIntegrationTest.kt` | 1 | 0 | — | am Start zu messen |
| `RegistryObjectPortIntegrationTest.kt` | 4 | 0 | — | am Start zu messen |
| `ObjectVersionProvenanceIntegrationTest.kt` | 1 | 0 | — | am Start zu messen |
| `DezimallistenIntegrationTest.kt` | 1 | 0 | — | am Start zu messen |
| `PrincipalLinkIntegrationTest.kt` | 1 | 0 | — | am Start zu messen |
| `SatzspeicherTabellen.kt` | 0 | — | SPEC-446 | kein Fall, kein Tag-Ziel |
| `PolicyDatenSicht.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `MitPersistenzUmgebung.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `PersistenzTestumgebung.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `OutboxUndNeuberechnungsspeicherIntegrationTest.kt` | 8 | 0 | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-441 | wie Spalte davor; Stelle am Start zu messen |
| `PostgresOutboxStoreIntegrationTest.kt` | 7 | 0 | — | am Start zu messen |
| `PostgresRecalculationIntegrationTest.kt` | 6 | 0 | — | am Start zu messen |
| `PortableRecalculationBlocksIntegrationTest.kt` | 5 | 0 | — | am Start zu messen |
| `PostgresSchemaIntegrationTest.kt` | 1 | 0 | [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) | wie Spalte davor; Stelle am Start zu messen |
| `NeutralesUpgradeIntegrationTest.kt` | 3 | 0 | SPEC-542 | wie Spalte davor; Stelle am Start zu messen |
| `AuftragsspeicherUpgradeIntegrationTest.kt` | 2 | 0 | — | am Start zu messen |
| `BerechnungsstandUpgradeIntegrationTest.kt` | 4 | 0 | — | am Start zu messen |
| `PersistenzVertragsfaelleTest.kt` | 13 | 0 | PERS-CT-16 SPEC-081 SPEC-542 | wie Spalte davor; Stelle am Start zu messen |
| `OutboxZeilen.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ArchiveIntegrationTest.kt` | 6 | 0 | SPEC-411 SPEC-542 | wie Spalte davor; Stelle am Start zu messen |
| `ArchiveTestumgebung.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `KeycloakIntegrationTest.kt` | 6 | 0 | SPEC-135 SPEC-212 SPEC-220 SPEC-450 SPEC-542 | wie Spalte davor; Stelle am Start zu messen |
| `KeycloakTestumgebung.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `KeycloakZiel.kt` | 0 | — | SPEC-299 | kein Fall, kein Tag-Ziel |

Kosten der Läufe: Der Eingang einer Integrationseinheit sind der Rahmen, die Verzeichnisse der Hülle und die Dateien
der Compose-Datei ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `tools/repo/stempel.sh`); der
Quellsatz `src/integration` liegt im Projektverzeichnis. Ein Kommentar dort macht den Stempel der Einheiten des
Projekts ungültig — die Integrationseinheit und die Test-Einheit `test-<Projekt>-jdk<z>` samt Einheiten, die das
Projekt im Klassenpfad nennen. Erwartet, nicht belegt: `make test` fährt sie neu, `make stempel-check` nennt die
Integrationseinheiten, und die Closure fährt `make integration-test` mit Docker (je Projekt `make
integration-test-<Projekt>`), die Stichprobe eingeschlossen, und committet die Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Die Generator-Einheit `ddl-<Projekt>` ändert
sich nicht, solange kein neutrales Schema und kein DDL berührt wird. Kein E2E-Lauf: Der Diff liegt nicht unter
`referenzanwendung/` und nicht im Rahmen.

- Vorgehen: Eine Kennung im KDoc oder Kommentar wird `@spec`, wo der Fall sie prüft
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5). Nennt der Kommentar
  keine Kennung, ordnet der Lauf den Fall der Festlegung zu, die er belegt — aus dem Namen der Klasse und des Falls
  gegen den Wortlaut der Stelle, nicht aus dem Ist; ist keine Festlegung zu benennen, bleibt der Fall ohne Tag, und §7
  nennt ihn. Die Zuordnung ist Urteil; deshalb liest das Review jeden neu gesetzten Tag vollständig gegen den
  Wortlaut. Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen: Der Slice schreibt keinen Fall.
- Ein Fall der Persistenz, der ein Vertragsfall (`PERS-CT-<NN>`, `VLT-CT-<NN>`) ist, braucht den Tag nicht: Der
  Bericht von `make contract-test` liefert die Kennung. Ein Tag mit derselben Kennung wiederholte sie.
- `PERS-CT-14` steht im Namen von `PostgresRecordValuesIntegrationTest`, ist aber keine taggbare Kennung: Die Tabelle
  der Vertragsfälle in `SPEC-441` ist eingerückt, das Werkzeug liest allein die erste Spalte einer nicht eingerückten
  Tabelle und meldet einen Tag mit ihr als `nicht-definiert`. Der Fall trägt die `SPEC-`-Stelle, die er prüft; die
  Entscheidung über die eingerückte Tabelle trägt
  [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).
- Der Fall `AuditChainStore erfüllt die Kettenverträge einschließlich PERS-CT-16` in `PersistenzVertragsfaelleTest`
  prüft, dass der Bericht den Vertragsfall `PERS-CT-16` enthält; die Kennung ist als Katalog-Kennung nicht taggbar, weil
  die Tabelle in `SPEC-441` eingerückt ist (Träger der Entscheidung:
  [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)).
  Der Fall braucht den Tag nicht; ein Tag mit `SPEC-`-Kennung nennt nur, was er über die `ruleId` hinaus prüft.
- Messung am Start: Zahl der Fälle und Kennungen je Datei mit `grep`; Stand der Messung 2026-12-13: siehe §1.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` liegt auf `main`; kein Slice dieser Gruppe wartet. Kein Slice in `in-progress/`
ändert den Quellsatz `src/integration` oder die Testquellen der drei Projekte in großem Umfang (Ort: die Pläne in
`in-progress/`, derzeit
[slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)
für `blf-persistence-postgresql` und `blf-archive-postgresql`). Docker steht für die Closure bereit; die Closure fährt
einen Lauf `make integration-test` für alle drei Integrationseinheiten und keinen zweiten schweren Lauf zugleich.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung der Fälle ohne Kennung oder das Review der 151
  Fälle passt nicht in einen Lauf; dann teilt der Planner nach den drei Gruppen aus §1.
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert dieselben Dateien in großem Umfang oder hält
  Docker für sich; dieser Slice wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, `make gates` ist grün, und jede
berührte Integrationseinheit hat einen gültigen Stempel nach `make integration-test`.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall ohne Kennung im Kommentar ist ein Urteil des Laufs, kein Umformen: Ein falscher Tag behauptete einen
  Nachweis, den es nicht gibt (`BEO-ALL/test-belegt-nicht-was-sein-name-sagt`). Das Review liest jeden gesetzten Tag
  gegen den Wortlaut; ein zweifelhafter Fall bleibt ohne Tag.
- Integration zählt in der Matrix getaggt, nicht bestanden: Die Spalte zeigt Tags, keinen Lauf. Das Ergebnis trägt
  [slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md); bis dahin steht
  die Zahl neben dem Hinweis der Matrix.
- Docker und Speicher: `make integration-test` ist ein schwerer Lauf; er läuft allein und mit gedeckeltem Speicher.
- Der Slice bündelt drei Gruppen mit 32 Dateien in einem Review; die Befundzahl wächst mit der Zahl der Fälle, nicht der
  Lieferpunkte. Das Review liest jede Gruppe einzeln. Reicht ein Lauf nicht, teilt der Planner nach Gruppen (§4).
- Die Matrix im Repo ist nach einem Merge von `main` veraltet; sie wird neu erzeugt, nie von Hand gelöst.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen des Quellsatzes `integration`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
