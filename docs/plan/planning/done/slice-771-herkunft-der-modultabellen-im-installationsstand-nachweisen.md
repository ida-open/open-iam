# Slice slice-771: Herkunft der Modultabellen im Installationsstand nachweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 4 und Nr. 6

**Berührte Spec-Stellen:** `SPEC-256` Nr. 1 · `SPEC-428` Nr. 8 b) bis g) · `SPEC-441` Nr. 9 (`PERS-CT-33`) · `SPEC-446`
· `SPEC-514` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-771.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Installationsstand nennt je Artefakt alle physischen Tabellen, auch Historie und frühere Layouts. Das
Austragen entfernt einen Eintrag nur, wenn dieser Nachweis vollständig ist und jede zugeordnete Tabelle leer.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md)): Teil A aus
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).

**Ist, gelesen am 2026-12-25:** `ModuleRegistry.deregister` prüft die Tabellen, die das Modul in der eingesetzten
Version anlegt (`PostgresInstallationModules`). Daten in einer früheren oder nur historischen Tabelle sieht der Lauf
nicht; nach dem Austragen erreicht sie auch das Löschen eines Mandanten nicht mehr. Einen Aufrufer außerhalb der Tests
gibt es nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Schutz gegen gleichzeitig schreibende Prozesse —
  [slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md) baut den Port,
  [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) bindet ihn.
- Keine Änderung an `Basiskomposition.kt` — sie bindet erst
  [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).
- Kein Löschen früherer Tabellen — DDL führt der Betreiber nach `SPEC-256` aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Nachweis:** Die Bereitstellung schreibt Schema und Nachweis in einer Transaktion; der Start ändert ihn nicht.
- [x] **Bestand:** Migration und Restore übernehmen fortgeführte Tabellen gegen das Inventar des Ausgangsstands. Ohne
      vollständige Zuordnung gibt es keinen Nachweis.
- [x] **Austragen:** `deregister` liefert `DEREGISTERED` nur bei ganzem Nachweis und Leere, sonst `IN_USE` mit
      unverändertem Verzeichnis.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresInstallationModules.kt`, `PostgresSchema.kt`, neu `ModuleOriginProof.kt` und `PostgresModuleInventory.kt`), Adaptergrundschema und DDL-Stände | update | Nachweis je Artefakt mit allen Tabellen; Prüfung beim Austragen |
| Ersteinrichtung (`replay-layouts.sql`), `PostgresReplayCatalogSetup.kt`, `ProcessActivationInstallation.java`, `PostgresValueFormUpgrade.kt`, neu `ProvisioningScript.kt`, Nachrüstung der Lauftabelle aus [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) | update | Schema und Nachweis in einer Transaktion über eine gemeinsame Funktion; Übernahme gegen das Inventar des Ausgangsstands und den Systemkatalog |
| `blf/testing/blf-testing/` (`MemoryInstallationManifestStore.kt`), `ModuleRegistryTest.kt`, `InstallationModulesIntegrationTest.kt`, `ModuleRegistryPostgresTest.kt` | update | Fälle H1 bis H13 |
| `blf/testing/blf-testing/src/main/` (`InstallationManifestContract.kt`) | update | Aufbau von `PERS-CT-33` richtet den Nachweis ein; dazu ein Fall ohne Nachweis, der keine Leere belegt |
| `DdlFixtureQuellen.kt`, `src/integration/fixtures/ddl/` | update | Tabelle des Nachweises im Grundschema und Migrationspaar davor/danach; alle Stände mit Grundschema neu erzeugt (`make integration-ddl-schreiben-blf-persistence-postgresql`) |
| `referenzanwendung/src/main/` (`ReferenceModuleRegistry.kt`, `Referenzschema.kt`, `BlfModelComposition.kt`), `repo.mk`, `tools/repo/` | update | Zuordnung aus denselben Layouts; Werkzeugwege der Übernahme und der Fortschreibung |
| `tools/repo/process-proof/` | update | Sollform des Prozessaktivierungs-Upgrades mit dem Schritt vor dem Commit |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Nachweis für einen vorhandenen Bestand einrichten |
| `docs/user/betrieb-restore.md` | update | Austragen, Nachweis und Übernahme nach einem Restore |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| H1 | Ersteinrichtung, Modul leer | `DEREGISTERED`, Nachweis bleibt | Integration | Nachweis beim Austragen entfernt |
| H2 | Zeile in der aktuellen Tabelle, allein im zweiten Mandanten | `IN_USE` | Integration | allein ein Mandant gelesen |
| H3 | Zeile allein in einem früheren Layout bzw. allein in der Historie | `IN_USE` | Integration | allein aktuelle Deklaration gelesen |
| H4 | Nachweis fehlt, auch weil seine Tabelle fehlt, nennt das Artefakt nicht, ist widersprüchlich oder von einem anderen Stand; Tabellen leer | je `IN_USE` | Integration | fehlende Zuordnung zählt als leer |
| H5 | Artefakt nachweislich ohne Tabellen | `DEREGISTERED` | Integration | wie unbekannt behandelt |
| H6 | Tabelle von zwei Artefakten getragen, belegt | beide `IN_USE` | Integration | allein dem ersten zugeordnet |
| H7 | Migration mit unvollständigem Ausgangsinventar; Schemaänderung scheitert; übergebenes Skript beendet die Transaktion, auch mit einem Fehler danach | kein neuer Nachweis; Schema und Nachweis unverändert; bei beendeter Transaktion Abbruch mit Anweisung an den Betreiber, Nachweis unverändert | Integration | Nachweis in eigener Transaktion; Ende der Transaktion nicht geprüft |
| H8 | Sicherung ohne Nachweis zurückgespielt | `IN_USE`, bis die Übernahme mit dem Inventar des Sicherungsstands gelingt | Integration | Katalog der aktuellen Anwendung genügt |
| H9 | Übernahme oder Migration, während in der Datenbank eine Tabelle mit einem der Präfixe des Frameworks steht, die weder das Grundschema noch die Zuordnung nennt | kein Nachweis; der Fehler nennt die Tabelle; Schema und Nachweis unverändert | Integration | allein geprüft, ob genannte Tabellen vorhanden sind |
| H10 | je Upgrade-Target aus den Festlegungen unten, vorher mit Nachweis; danach eine Zeile allein in der neuen Tabelle | Nachweis führt die neue Tabelle; `deregister` ist `IN_USE` | Integration | Target schreibt den Nachweis nicht fort |
| H11 | Komposition mit weiterem Modul startet und trägt es ein | Nachweis unverändert; Austragen des nicht nachgewiesenen Moduls ist `IN_USE` | Integration | Eintragen ergänzt den Nachweis |
| H12 | Übernahme oder Migration, deren Zuordnung eine noch bestehende Tabelle ihrem bisherigen Artefakt entzieht | Fehler nennt Tabelle und Artefakt; Schema und Nachweis unverändert | Integration | Entzug nicht geprüft |
| H13 | Übernahme oder Migration, die eine belegte Tabelle einem Artefakt zuordnet, das nicht im Modulverzeichnis steht, auch ohne gültigen Nachweis davor; Gegenprobe: leere Tabelle bzw. eingetragenes Artefakt | Fehler nennt Tabelle und Artefakt, Stand unverändert; Gegenprobe gelingt | Integration | Belegung bzw. Verzeichnis nicht geprüft |

**Vollständigkeit in beide Richtungen:** Die Bereitstellung liest unter ihren Sperren die vorhandenen Tabellen aus dem
Systemkatalog (`PostgresCatalogDigest.tables`). Jede mit einem Präfix nach `SPEC-256` Nr. 5 (`obj_`, `rel_`, `pfm_`,
`pfv_`, `blf_`, `iam_`, `ext_`) steht entweder im Adaptergrundschema oder in der Zuordnung; sonst entsteht kein
Nachweis. Start und Austragen lesen den Systemkatalog nicht.

**Bauform (Ergänzung des Implementers, 2026-12-25):**

- Der Nachweis ist eine Zeile der Grundschema-Tabelle `blf_installation_module_origin`: die kanonische Zuordnung, die
  Prüfsumme des Bestandskatalogs (`blf_installation_replay_catalog`), mit dem sie bereitgestellt wurde, und eine
  Prüfsumme über beides. So ist „anderer Stand“ in H4 ohne Systemkatalog erkennbar.
- `PostgresModuleInventory` bildet die Zuordnung aus den `CurrentModuleLayout`. Mehrere Layouts eines Artefakts, das
  geltende und frühere, ergeben zusammen seine Tabellen. Ein Artefakt ohne Tabellen steht darin mit eigener Zeile (H5).
- `PostgresReplayCatalogSetup.adoptModules` ist die Übernahme; `adopt` verlangt eine Datenbank ohne Bestandskatalog und
  reicht dafür nicht. Sie verlangt wie `adopt` das Inventar des Sicherungsstands und die Migrationsunterlage getrennt.
- `migrate` nimmt Ausgangs- und Zielzuordnung entgegen. Besteht ein Nachweis und fehlen sie oder weicht die
  Ausgangszuordnung ab, bricht die Migration ab. `migrateModules` tut dasselbe für DDL, das allein Tabellen von
  Ressourcen ändert.
- Die Lauftabelle aus [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) hat bisher nur eine
  Anleitung und kein Werkzeug. Dafür entstehen `make module-origin-upgrade` (Übernahme) und
  `make module-origin-migrate` (DDL eines Schemapaars mit Fortschreibung).
- H12 und H13 belegen zwei Sätze aus `SPEC-256` Nr. 1, die der Satztabelle fehlten.
- H13 gilt auch ohne gültigen Nachweis davor; dann zählt jede Tabelle als neu zugeordnet. Führt der Bestand noch kein
  Modulverzeichnis, ist kein Modul ausgetragen, und die Prüfung entfällt.
- Jedes übergebene DDL (`adopt`, `adoptModules`, `migrate`, `migrateModules`, Formtabellen der Werte) läuft über
  `ProvisioningScript`: Ein Sicherungspunkt davor belegt danach, dass die Transaktion noch dieselbe ist, auch nach einem
  Fehler im Skript. Das DDL der Prozessaktivierung weist `CreateOnlyProcessSchema` schon vorher ab, wenn es anderes als
  die Anlage der zwei Tabellen enthält. Festgeschriebenes nimmt der Abbruch nicht zurück; Meldung und Anleitung nennen
  dem Betreiber den Weg über die Sicherung.
- Der Nachweis der Prozessaktivierung entsteht durch einen direkten Aufruf in `ProcessActivationInstallation.install`
  zwischen DDL und Commit. Ein übergebener Rückruf bräche die Ortsregel von `make process-proof-check`.

**Quelle der Zuordnung:** Die Zuordnung entsteht aus denselben `CurrentModuleLayout` je Artefakt, die
`referenceModuleRegistry` aus Providern, Snapshots und Ressourcen bildet, und aus den Tabellen des Ausgangsinventars.
Der Aufbau ohne Typregister führt Rollen und Konten ohne Artefakt; für ihn entsteht kein Nachweis, und das Austragen
ist dort `IN_USE`, bis [slice-610](../open/slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md)
ihn ablöst.

**Prüfung beim Austragen:** `inspect` nimmt als Solldomäne die Vereinigung aus dem Nachweis des Artefakts und der
aktuellen Deklaration. Fehlt der Nachweis oder nennt er eine Tabelle der Deklaration nicht, endet `inspect` mit
`ManifestUnreadable`; `deregister` macht daraus schon heute `IN_USE`. Port, Signaturstand und `ModuleRegistry` bleiben
unverändert.

**Schreibwege des Nachweises,** alle über eine gemeinsame Funktion der Bereitstellung in der Transaktion ihres DDL:
Ersteinrichtung (`replay-layouts.sql` bzw. sein Gegenstück), `PostgresReplayCatalogSetup.adopt` und `migrate`,
`make process-activation-upgrade`, `make value-form-upgrade` und die Nachrüstung der Lauftabelle aus
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md). Ein Target, das nur Spalten oder
Tabellen des Grundschemas ändert, lässt den Nachweis stehen. Fehlt der Nachweis vor dem Lauf, legt keines ihn an; das
tut allein die Übernahme.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-256` Nr. 1: Nachweis je Artefakt mit Historie und früheren Layouts | H1, H3, H5, H6 |
| `SPEC-256` Nr. 1: Schema und Nachweis in einer Transaktion | H7 |
| `SPEC-256` Nr. 1: Vergleich mit dem physischen Schema | H9 |
| `SPEC-256` Nr. 1: Registrierung in der Laufzeit verändert den Nachweis nicht | H11 |
| `SPEC-256` Nr. 1: bestehende Tabellen behalten ihre Zuordnung | H12 |
| `SPEC-256` Nr. 1: keine Zuordnung von Daten an ein ausgetragenes Artefakt | H13 |
| `SPEC-256` Nr. 1: Ausschluss laufender Bindungen und Werkzeugläufe bei einer Änderung | Ausnahme: [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md); bis dahin gilt die Anleitung, alle Instanzen anzuhalten |
| `SPEC-441` Nr. 9, `PERS-CT-33`: ohne Nachweis keine Leere | H4, Vertragsfall in beiden Adaptern |
| `SPEC-428` Nr. 8 b): Leerheit über alle Mandanten, `IN_USE` | H2, H3, H4 |
| `SPEC-428` Nr. 8 b): Ausschluss laufender Schreiber | Ausnahme: [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) |
| [ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 4: unvollständiger Nachweis verhindert das Austragen | H4, H7, H8, H9 |
| DoD Nachweis / Bestand / Austragen | H1, H5, H7, H11 / H7 bis H10 / H1 bis H6 |

**Gesehene rote Mutationen** (Wegwerfkopie, 2026-12-25; ohne Mutation waren alle Fälle grün):

| Zelle | Mutation am Code | rot |
|---|---|---|
| H1 | Ersteinrichtung schreibt keinen Nachweis; Austragen entfernt ihn; Nachweis im Modellprofil weggelassen | H1; Fall des Modellprofils in `ReferenzschemaOfflineProfileTest` |
| H2 | Zeilen des zweiten Mandanten nicht gelesen | H2 |
| E2E: ohne Nachweis bleibt das leere Modul eingetragen | fehlender Nachweis fällt auf die Deklaration des Moduls zurück | `ModuleRegistryPostgresTest`, Fall zum Austragen mit dem echten `deregister` |
| H3 | allein die geltende Deklaration geprüft; Historie ausgelassen; allein ein Layout je Artefakt | je Fall von H3, `PostgresModuleInventoryTest` |
| H3, Tabelle ohne Schemaressource | allein die geltende Deklaration geprüft | Fall mit der von Hand übernommenen Tabelle |
| H4 | je einzeln: ohne Nachweis, nicht genanntes Artefakt, fehlende deklarierte Tabelle, Prüfsumme, Stand | je Fall von H4; Vertragsfall in beiden Adaptern, `ManifestLayoutJdbcTest` |
| H5 | Artefakt ohne Tabellen fehlt in der Zuordnung | H5 |
| H6 | gemeinsame Tabelle allein beim ersten Artefakt | H6 |
| H7 | je Weg (`migrate`, `migrateModules`, `adoptModules`) DDL vorab festgeschrieben; Ausgangszuordnung nicht verglichen; nicht fortgeschrieben; fehlender Nachweis angelegt | je Fall von H7 |
| H7, Ende der Transaktion | je einzeln ohne `ProvisioningScript`: `adopt`, `adoptModules`, `migrate`, `migrateModules`, Formtabellen; Prüfung nach gelungenem bzw. nach gescheitertem Skript entfernt; verlorener Sicherungspunkt nicht erkannt; fester Name des Sicherungspunkts; Meldung ohne den Fehler des Skripts (M3 der Verifikation); Fehler nicht als Ursache | `BereitstellungsskriptIntegrationTest`, Fall je Weg; für `adopt` `ReplayCatalogIntegrationTest` |
| H8 | Übernahme ohne Vergleich; ungültiger Nachweis sperrt die Übernahme | je Fall von H8 |
| H9 | je Präfix ausgelassen; geteilte Tabelle übersehen; fehlende genannte Tabelle nicht gesperrt | je Fall von H9 |
| H10 | Prozessaktivierung, Formtabellen und `migrateModules` je ohne Fortschreibung; Bestandskatalog auch ohne Nachweis verlangt; DDL vorab festgeschrieben; Formtabelle allein bei einem Artefakt; fehlende Tabelle des Nachweises bricht ab | je Fall von H10 |
| H11 | Eintragen verändert den Nachweis; nicht genanntes Artefakt gilt als leer | H11 |
| H12 | je Weg den Entzug nicht geprüft; entfernte Tabelle behält ihre Zuordnung | je Fall von H12 |
| H13 | Belegung, Leere bzw. Verzeichnis nicht beachtet; erste Übernahme nicht geprüft | je Fall von H13 |
| Speicher-Double | ohne Nachweis; ohne deklarierte Tabelle; ohne früheres Layout | `ModuleRegistryTest`, `ContractGateTest` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt auf `main`. Das
[Planreview](../../../reviews/2026-12-25-slice-771-plan-review.md) ist eingearbeitet, die Nachschau bestanden. Der
Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-296.

**Berührungen:** [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) ändert
`DdlFixtureQuellen.kt` und die DDL-Stände und geht voraus. Dieser Slice darf vorher beginnen, erzeugt die Stände aber
erst nach dem Merge von [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) und nimmt
dessen Lauftabelle auf. [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md)
ergänzt danach eine
Tabelle in `blf-engine.yaml` und erzeugt die Stände neu.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md)
  beginnt; `provenEmpty`
liest den Nachweis.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Übernahme (H7 bis H9) geht in einen eigenen Slice; bis dahin gibt es für
  einen fortgeführten Bestand keinen Nachweis, und das Austragen endet mit `IN_USE`.
- `in-progress` → `open` (blockiert): Das Inventar eines Ausgangsstands lässt sich aus den Artefakten nicht bilden; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Unvollständige Zuordnungen nach einem Restore können auch ein leeres Modul blockieren; die Anleitung zeigt den Weg
  zum vollständigen Nachweis. — **Ausgang:** weiter offen und akzeptiert. Das Modul bleibt eingetragen, keine Daten
  entgehen dem Löschen eines Mandanten. `adoptModules` richtet den Nachweis aus den Unterlagen des Sicherungsstands
  ein, H8 belegt es. Fehlen diese Unterlagen, bleibt das Modul eingetragen.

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

**Closure am 2026-12-25,** beide E2E-Targets auf dem gemeinsamen Stand mit
[slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) mit Exit 0. Die Bereitstellung
schreibt, welche Tabellen zu welchem Modul gehören, in derselben Transaktion wie das Schema. `deregister` trägt ein
Modul allein aus, wenn dieser Nachweis vollständig und jede genannte Tabelle über alle Mandanten leer ist; sonst
bleibt der Eintrag mit `IN_USE`. Einen vorhandenen Bestand übernehmen `make module-origin-upgrade` und
`make module-origin-migrate`.

- **Was hat funktioniert:** Port, Signaturstand und `ModuleRegistry` blieben unverändert; der Adapter prüft den
  Nachweis hinter `inspect`. Ein Dump trägt den Nachweis mit den Tabellen desselben Stands, H8 fährt das mit `pg_dump`
  und `pg_restore`.
- **Was ging anders als geplant:**
  - Ein übergebenes Skript mit eigenem `COMMIT` hob die gemeinsame Transaktion auf, und nichts bemerkte es (Review
    F-1). Die Prüfung über einen Sicherungspunkt mit festem Namen ließ sich noch umgehen (V-1); der Name ist jetzt je
    Aufruf zufällig, und der Abbruch trägt den Fehler des Skripts als Ursache (V-2).
  - Die Upgrade-Läufe verlangten zuerst einen Bestandskatalog, auch wo weder er noch ein Nachweis besteht. Sie laufen
    dort jetzt ohne beide weiter (`161c2354a`, Mutation bei H10).
  - Der neue E2E-Fall war im ersten vollen Lauf rot: Er trug die Module nach dem Austragen erneut ein und brach dabei
    ab. `ca7cb5d9f` stellt den Aufbau um; der gezielte Lauf ist grün und unter seiner Mutation rot.
- **Review und Verifikation:** [Planreview](../../../reviews/2026-12-25-slice-771-plan-review.md) eingearbeitet,
  [Review](../../../reviews/2026-12-25-slice-771-review.md) frei,
  [Verifikation](../../../reviews/2026-12-25-slice-771-verifikation.md) frei. F-1 bis F-3 und V-1 bis V-3 sind
  behoben. Für eine Tabelle, die allein der Nachweis nennt und die physisch fehlt, gibt es keinen eigenen Fall; der
  Code liest sie auf demselben Weg wie die geprüfte.
- **Lerneintrag, benannte Lücke:** Der Plan verlangte Schema und Nachweis in einer Transaktion, nannte aber das Skript
  des Betreibers nicht als Eingang, der sie beenden kann. Was eine Zusage trägt und von außen kommt, wird geprüft,
  nicht allein in der Anleitung verlangt.
- **Vorschläge für die Wellen-Closure, nicht eingetragen:** Führt ein Werkzeug übergebenes SQL in seiner Transaktion
  aus, nennt §3 eine Zelle, in der das Skript sie beendet. Kommt eine Prüfung zu einem bestehenden Upgrade-Weg, nennt
  §3 den Bestand, dem ihre Grundlage fehlt. Ein neuer E2E-Fall läuft einmal gezielt, bevor der volle Lauf startet.
- **Verkörpert:** nichts.
- **Beobachtungs-Register:** neu
  [voraussetzung-allein-in-der-anleitung](../observations/BEO-ALL/voraussetzung-allein-in-der-anleitung/evidence/slice-771.md)
  (F-1),
  [pruefung-verlangt-mehr-als-der-altbestand-hat](../observations/BEO-ALL/pruefung-verlangt-mehr-als-der-altbestand-hat/evidence/slice-771.md)
  und
  [neuer-e2e-fall-vor-dem-vollen-lauf-nur-uebersetzt](../observations/BEO-ALL/neuer-e2e-fall-vor-dem-vollen-lauf-nur-uebersetzt/evidence/slice-771.md).
  Weitere Belege:
  [Wächter-Zusage gilt am Rand nicht](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-771.md)
  (V-1) und [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-771.md)
  (V-3). `BEO-ALL/modultabellenherkunft-nach-restore-unbelegt` ist gestrichen: Der Beleg liegt mit H8 vor.
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger` ohne Beleg: Jede Ausnahme in §3 hat ihren Träger. F-2, F-3 und V-2 ohne
  Eintrag: im Slice behoben.
- **Folge-Slices:** keiner neu.
  [slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md)
  liest den Nachweis
  für `provenEmpty`, [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)
  sperrt laufende
  Schreiber und Werkzeugläufe aus. Ergänzt sind außerdem
  [slice-610](../open/slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md),
  [slice-745](../done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md),
  [slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md),
  [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md) und
  [slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md).
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Die Belege im Register liegen vor. Die Prüfung
  der Wellen-Closure steht aus.
- **Risiko aus §6:** weiter offen und akzeptiert; Ausgang dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make gates`, `make stempel-check` | `8f63ad1dd` | 0 |
| `make e2e-embedded`, voller Lauf vor der Korrektur des Falls | `31693e55d` | 1 |
| `make solid-check`, `make process-proof-check`, `make architecture-check`, `make test`, `make contract-test`, `make integration-test` auf dem gemeinsamen Stand | `d146a85f6` | 0 |
| `make stempel-check`, `make gates` auf dem gemeinsamen Stand | `30b9cff73` | 0 |
| `make e2e-embedded` auf dem gemeinsamen Stand | `09e5533b9` | 0 |
| `make keycloak-e2e-embedded` auf dem gemeinsamen Stand | `09e5533b9` | 0 |
| `make gates` auf `main` | `e60375221` | 0 |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Persistenz,
`blf-engine` und die Werkzeuge der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25 gegen das
[Register](../observations/README.md): `BEO-ALL/benannt-statt-gebaut-ohne-traeger`, an der Closure dazu
`BEO-ALL/modultabellenherkunft-nach-restore-unbelegt`.

Alle berührten Sub-Areas GF.
