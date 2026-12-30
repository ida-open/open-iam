# Slice slice-316: Explizite Archivabschaltung und Wiederanschluss anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
Boundary (Ablage abgeschaltet) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).

**Berührte Spec-Stellen:** SPEC-123 · SPEC-411 Nr. 2, 3 und 10 · SPEC-428 Nr. 1, 3 a), d) bis g), 4 und 5
· SPEC-352 Nr. 2, 6 · SPEC-354 · SPEC-422 · SPEC-446 Nr. 1, Nr. 3 und Nr. 5 · SPEC-341 Nr. 1 i) · SPEC-085 (E2E-029) ·
SPEC-057 (SEC-70) · SPEC-362 Nr. 5 · SPEC-222 Nr. 5 · SPEC-256 Nr. 1 und 11 a) · SPEC-542 Anm. 10 Nr. 7 und 8 ·
SPEC-441 Nr. 7 · SPEC-120 (`PORT_NOT_CONFIGURED`) · ARCH-NEG-29 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-316)

**Autor:** Codex (Planner). **Datum:** 2026-12-09, Matrix und Startbedingung am 2026-12-22 (Claude, Planner).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Referenzinstallation kann die Ablage ausdrücklich über die Betriebsrichtlinie abschalten
und wieder anbinden. Bericht, Kette und ausstehende Archivarbeit zeigen den tatsächlichen Betriebszustand.

**Abgrenzung**

- Aktive Archivwiederanwendung ist der Standard und liegt bei
  [Slice 315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md). Die explizite Abschaltung
  ist ein
  eigenständiger Betriebsmodus nach SPEC-411 Nr. 10.
- Der Slice entscheidet nicht für Betreiber über die Abschaltung. Er liefert deren spezifizierte Konfiguration
  und die verifizierten Betriebsfolgen.
- Kein `FrameworkLifecycle.initialize` mit Zustand und vollständigem Bericht — das baut
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
  Hier führt die Komposition den
  Teil `archive` (`ArchiveReport`) neben dem vorhandenen `pendingArchiveEntries`, und 522 übernimmt beide in den
  Bericht.
- Kein Mandantenlöschlauf und damit kein `purge`: Er hat im Hauptcode noch keinen Aufrufer. „Mandant wird ohne `purge`
  `DELETED`“ aus E2E-029 belegt
  [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md), sobald `wave-005-iam` den Lauf baut (§6).
- Kein Einschränkungsprotokoll bei abgeschalteter Ablage (SPEC-983 Nr. 2, SPEC-984) — Träger ist
  [slice-534](../open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md).
- Kein `ArchiveMarkRepairPort` bei abgeschalteter Ablage (SPEC-978 Nr. 2 a)) — den Port und den Fall baut
  [slice-590](../open/slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md).
- Keine Abweisung mit `blf-decision` (SPEC-646 Nr. 1 c)) — das Modul gibt es noch nicht.
- Kein `E2E-043` und kein Zugriff vor und während der Initialisierung (`SEC-70`) — beides braucht den Lebenszyklus aus
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- START-E2E-004 — die Integrationen für Spring Boot und Micronaut gibt es noch nicht; Träger ist
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Initialisierung prüft Policy, Begründung, `INSTALLATION_ID` und die Aktiv-/Portkombinationen
      nach SPEC-411 Nr. 10. Das aktive Profil ohne erforderliche Bindung bleibt abgewiesen.
- [x] Die abgeschaltete Initialisierung erfasst den Zustand im Bericht, Log und Installationsaudit und
      erhält die ausstehenden Löschungen und Vermerke in der Datenhaltung. E2E-029 belegt die wiederholte
      Initialisierung mit gültiger Abschaltung.
- [x] Die Wiederanbindung wendet mit der aktiven Ablage die vorgesehenen Daten erneut an und behandelt
      den gespeicherten Abschaltzustand und Rückstand nach SPEC-411 Nr. 10 e).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Das ist eine Vorgabe des Operators vom 2026-12-22
      nach dem roten Closure-Lauf von slice-315; die E2E-Läufe an der Closure bleiben geschuldet. Nach §3 ist das hier
      der Fall.
- [x] Der Diff ändert Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf dem
      Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] **Security-Fall:** Aus `SEC-70` (`SPEC-057`) laufen in `make e2e-embedded` die Teile „Ablage ohne Begründung,
      still oder zur Laufzeit abschalten“, „Restore ohne Angabe“ und „Datenbank der Datenhaltung als Ablage“ (S1 bis
      S4), je mit roter Mutation und `@spec`-Tag, der den Teil nennt. „Vor und während der Initialisierung zugreifen“
      trägt [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md)
      mit dem Lebenszyklus, den
      Lauf in der weiteren Komposition
      [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/` (`ArchivePolicy`), Signaturstand | neu, update | Richtlinienobjekt nach SPEC-411 Nr. 10; `make port-signaturen-schreiben` |
| `blf/core/blf-engine/src/main/` (Prüfung der Angaben; Zustand der abgeschalteten Ablage über `RecordStore`) | neu | SPEC-411 Nr. 10 a) und e) |
| `StoredAuditVerifier.kt` in der Kettenzone von `blf-security` | update | Kennung bei jedem Start mit Ablage prüfen (SPEC-354) |
| `tools/repo/process-proof/soll.tsv` und Beschreibung | update | JVM-Formen der Konstruktoren mit den Archivangaben |
| `blf/core/blf-engine/src/main/resources/META-INF/open-iam/schema/blf-engine.yaml` | update | Tabelle `blf_installation_archive_state`, eine Zeile |
| `referenzanwendung/src/main/.../komposition/` (`Basiskomposition.kt`, `ArchiveTransport.kt`, `IdentityArchiveStartup.kt`) | update | Bindung ohne Ablage, Schritt e) vor f), Audit, WARN, `ArchiveReport`, Zählung ohne Transport |
| DDL-Fixtures der Persistenz, `DdlFixtureQuellen.kt`, `NeutralesUpgradeIntegrationTest.kt`, `Formtabellennachweis.kt` | update | Generierte Modultabelle und Migrationspaar |
| `referenzanwendung/src/test/` (`ArchivstartTest`, `ArchivbetriebTest`, `ModulstartDatenbank`, `KompositionsStartTest`, `ManifestWiringTest`, `ReferenzschemaTest`, `ReferenzschemaOfflineProfileTest`, `RestoreStartReihenfolgeTest`, `BasiskompositionTest`, `ProvisioningModuleStartTest`, `SperrfolgeAmPortTest`), `blf/core/blf-engine/src/test/` | update, neu | Zellen A und T (Unit) |
| `RecordDurableMarkLedger.kt` in Identity, `ArchiveProbe.kt` im Testquellsatz des Ablageadapters | update | Zähler der Vermerke vom Transport lösen, W3 mit gezieltem Lesefehler |
| `blf/testing/blf-testing/` (`LifecycleScenarios.kt`, `MemoryLifecycle.kt`, `EntryDefect`, `EntryViolationTest`) | update | Begründung im Lebenszyklusvertrag FLC-SC-04 |
| `referenzanwendung/src/durchstich/` (`ArchivabschaltungPostgresTest`, `ArchivePostgresFixture`) | neu | E2E-029, Zellen E |
| `docs/user/betrieb-restore.md`, `docs/user/komposition.md`, `harness/README.md` §Sensors, Sensoren für Test, Vertrag, Integration und Durchstich | update | Abschalten, Wiederanschluss und Grenzen für Betreiber; Beschreibung des neuen Falls |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle; Stempel aus den Läufen |

**Angaben.** Die Komposition nimmt die zwei Schlüssel `archive.disabled` und `archive.disabledJustification` als
Konfiguration und `ArchivePolicy` als Angabe im Code. Fehlt eine Seite, gilt die andere; führen beide, müssen beide
Felder gleich sein. `parameter` nennt den Schlüssel, der falsch ist, bei einem angebundenen Port `archive.disabled`.

### Matrix

Teststufen: **U** = Unit (`make test`), **V** = Vertrag gegen das Double (`make test`), **E** = `make e2e-embedded`.

**Prüfung vor jedem Zugriff auf die Datenhaltung** (SPEC-428 Nr. 3 a)). Jede Abweisung legt kein Ereignis, keinen
Zustand und keine Bindung an.

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| A1 | keine Ablage gebunden, keine Angabe oder allein eine Begründung | `PORT_NOT_CONFIGURED` mit dem Port | U, E | fehlende Ablage gilt als Abschaltung |
| A2 | abgeschaltet, ohne Begründung | `ARCHIVE_CONFIGURATION_INVALID` | U, V (vorhanden), E | Begründung nicht verlangt |
| A3 | abgeschaltet, Begründung leer, mit 129 Zeichen, mit Leerzeichen, mit Umlaut | wie A2 | U, V, E (eine) | Länge bzw. Zeichenmenge nicht geprüft |
| A4 | abgeschaltet, Begründung mit 1 und mit 128 Zeichen, jedes erlaubte Sonderzeichen | gültig | U, V | Grenze um eins verschoben; ein Zeichen fehlt in der Menge |
| A5 | Begründung ohne Abschaltung mit gebundener Ablage | `ARCHIVE_CONFIGURATION_INVALID` | U, V | Begründung ohne Abschaltung übergangen |
| A6 | abgeschaltet und gebunden: Löschprotokoll, Vermerke, je allein an der Komposition; `ArchiveDatabaseConfiguration` an der Prüfung im Kern, die als Eingang nennt, welche Bindungen vorliegen | `ARCHIVE_CONFIGURATION_INVALID` | U, E (eine) | je Bindung die Prüfung entfernt |
| A7 | Konfiguration und Code verschieden: `disabled`; allein die Begründung | `ARCHIVE_CONFIGURATION_INVALID` | U | Code gewinnt still; Begründung nicht verglichen |
| A8 | beide gleich; allein Konfiguration; allein Code | gültig, gleiche Wirkung | U | eine Seite übergangen |
| A9 | abgeschaltet, `INSTALLATION_ID` fehlt, ist ungültig | `INSTALLATION_CONFIGURATION_INVALID` | U, E (eine) | Kennung allein bei einer Allowlist geprüft |
| A10 | nicht abgeschaltet, allein eine der zwei nötigen Ablagen gebunden | `PORT_NOT_CONFIGURED` mit dem fehlenden Port | U (vorhanden) | Pflicht entfällt für `DurableMarkArchive` auch ohne Abschaltung |
| A11 | Bindung vorhanden, Ablage nicht erreichbar | `ARCHIVE_UNAVAILABLE`, nie Abschaltung | U (vorhanden) | Verbindungsfehler gilt als Abschaltung |

**Abgeschaltete Initialisierung und Wiedereinschalten.** Zustand davor (Zeile in `blf_installation_archive_state`) mal
Angabe:

| Zelle | Zustand davor, Angabe | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| T1 | keine Zeile, abgeschaltet | Zeile mit `disabledAt` und Begründung; `Disabled(justification)`; ein WARN; ein `ARCHIVE_DISABLED` in der Kette der Installation mit `objectRef`, `archiveChange`, `EXECUTED` und `system`/`bootstrap` | U, E | Ereignis fehlt; WARN fehlt; Ereignis in der Kette eines Mandanten |
| T2 | Zeile, abgeschaltet, dieselbe Begründung | wieder Bericht, WARN und ein weiteres Ereignis; weiter eine Zeile | U, E | Meldung allein beim ersten Mal; zweite Zeile |
| T3 | Zeile, abgeschaltet, andere Begründung | Bericht und Ereignis mit der neuen Begründung; eine Zeile | U | alte Begründung gemeldet |
| T4 | Zeile, Ablage gebunden | Zeile entfernt; `Enabled(reenabled = true)`; ein WARN; danach Anwenden, danach Transport; kein `ARCHIVE_DISABLED` | U, E | Zeile bleibt; Transport vor dem Anwenden |
| T5 | keine Zeile, Ablage gebunden | `Enabled(reenabled = false)`, kein WARN | U, E | `reenabled` immer wahr |
| T6 | Schreiben von Zeile oder Ereignis scheitert | Initialisierung scheitert, keines von beiden steht, kein Worker läuft | U | Zeile und Ereignis in getrennten Transaktionen; Fehler verschluckt |

**Betrieb während der Abschaltung:**

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| B1 | Objekt löschen; Vermerk setzen und beenden | gelingt; je ein ausstehender Eintrag; Löschprotokoll, Vermerk und `ClosedMark` in der Datenhaltung | E | ausstehender Eintrag allein mit gebundener Ablage |
| B2 | Start mit ausstehenden Einträgen aus A und B | `pendingArchiveEntries` nennt die volle Zahl; nichts wird angewandt | U, E | Zählung 0 bei Abschaltung; allein ein Mandant gezählt |
| B3 | ältester Eintrag älter als 300 s | kein `blf.archive.pending.age`, kein Logeintrag zum Rückstand, kein Transport-Thread | U | Metrik bleibt angemeldet; Logeintrag bleibt |
| B4 | Abschaltung mit registrierter `identity` | `DurableMarkArchive` ist keine Pflicht, die übrigen Ports bleiben es | U | Pflicht bleibt; alle Ports entfallen |

**Restore, Wiedereinschalten über die Abschaltung hinweg, mehrere Instanzen und `SEC-70`:**

| Zelle | Aufbau | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| R1 | abgeschaltet, mit Restore-Angabe, Kette der Installation vorhanden | `AUDIT_RESTORE` und Prüfpunkt stehen vor `ARCHIVE_DISABLED`; `applyRestore` lief; `auditVerification` je Kette | U, E | Zustand der Ablage vor den Restore-Schritten geschrieben |
| R2 | wie R1, danach mit Ablage und derselben Angabe | kein zweites `AUDIT_RESTORE`; `reenabled`; Anwenden nach den Restore-Schritten | U | Abschaltung überspringt die Restore-Schritte |
| W1 | Sperrvermerk mit Ablage gesetzt und übertragen; abgeschaltet beendet; wieder mit Ablage gestartet, zweimal | Vermerk bleibt beendet, `ClosedMark` steht; das `CLEAR` steht genau einmal in der Ablage | E | Anwenden fragt `ClosedMark` nicht |
| W2 | Objekt abgeschaltet gelöscht, Start mit Ablage, danach allein die Datenhaltung auf den Stand vor der Löschung zurücksetzen und starten | Löschung wieder angewandt | E (Teil von E2E-029) | ausstehender Eintrag beim Wiedereinschalten verworfen |
| W3 | Zeile vorhanden, Ablage gebunden und erreichbar, Lesen beim Anwenden scheitert; danach erneuter Start | erster Start `ARCHIVE_UNAVAILABLE` mit `WARN`, kein Transport, Rückstand unverändert; zweiter wendet an und überträgt, `reenabled = false` | U | Rückstand mit der Zeile entfernt |
| M1 | zwei Instanzen starten gleichzeitig abgeschaltet | beide gelingen; eine Zeile; je Instanz ein `ARCHIVE_DISABLED` | E | Einfügen ohne Rücksicht auf eine vorhandene Zeile |
| M2 | zwei Instanzen starten gleichzeitig mit Ablage, Zeile vorhanden | beide gelingen; genau eine meldet `reenabled` und `WARN` | E | Lesen und Entfernen ohne Sperre |
| S1 | weder Ablage noch Abschaltung; Abschaltung ohne Begründung | A1, A2 | E | siehe dort |
| S2 | nach dem Start fällt die Ablage aus | Löschen gelingt, Eintrag steht aus, `blf.archive.pending.age` bleibt gemeldet; keine Zeile, kein `ARCHIVE_DISABLED` | E | Ausfall schaltet ab |
| S3 | Ablage zeigt auf die Datenbank der Datenhaltung | `ARCHIVE_CONFIGURATION_INVALID`, nichts geschrieben | E | Prüfung auf `blf_tenant` entfernt |
| S4 | gelöschtes Objekt und beendete Sperre in der Ablage, Datenhaltung zurückgesetzt, Start ohne Restore-Angabe | beides wirkt vor der ersten Anfrage | E, soweit nicht belegt | Anwenden nur mit Angabe |

W1 setzt und beendet Vermerke über `durableMarkLedger` der Komposition samt fachlichem Datensatz; einen Driving Port
dafür gibt es in `wave-004-kern` nicht.

**Reihenfolge des Starts:** `IdentityArchiveStartup.initialize` behält eine Reihenfolge für beide Betriebsarten: Ablage
erreichbar (nur gebunden), Module eintragen, Restore-Schritte, Zustand der Ablage mit Ereignis in **einer** Transaktion
der Installation, Anwenden (nur gebunden), Prüfung der Ketten. Die Zeile wird unter ausschließlicher Sperre gelesen und
geschrieben oder entfernt.

**E2E-029** als ein Lauf: A1, A2, A3, A6 und A9 je einmal; zwei gültige Starts (T1, T2); Sicherung; B1 in A, B2;
Datenhaltung auf die Sicherung zurücksetzen, die Löschung ist rückgängig (SPEC-411 Nr. 10 f)); erneut löschen und
Vermerk setzen; zwei Starts mit Ablage (T4, T5), jeder ausstehende Eintrag steht genau einmal in der Ablage; allein die
Datenhaltung zurücksetzen, der nächste Start wendet beide an. Rote Mutationen zusätzlich: Wiedereinschalten verwirft den
Rückstand; Anwenden bleibt nach dem Wiedereinschalten aus.

### Satztabelle

| Satz | Träger |
|---|---|
| SPEC-411 Nr. 10, Schlüssel, Default, Richtlinienobjekt und Form der Begründung | A3, A4, A7, A8 |
| SPEC-411 Nr. 10 a) | A1, A2, A3, A5, A6, A7, A9 |
| SPEC-411 Nr. 10 b) „bei jeder Initialisierung“ | T1, T2, T3 |
| SPEC-411 Nr. 10 c) Ports, Schreiben, Anwenden | B2, B3, B4; `purge` Ausnahme: slice-458 |
| SPEC-411 Nr. 10 d) | B1, B2, B3; Einschränkungsprotokoll Ausnahme: slice-534 |
| SPEC-411 Nr. 10 e) | T1, T4, T5 |
| SPEC-411 Nr. 10 f) Restore während der Abschaltung | E2E-029; die übrigen Sätze Ausnahme: Pflichten des Betreibers, `docs/user/betrieb-restore.md` |
| SPEC-411 Nr. 2 Zählung „auch `DELETED`“ | Ausnahme: vorhandene Fälle zu `pendingCount`, unverändert |
| SPEC-428 Nr. 3 a) Reihenfolge der Prüfungen | A1 bis A10; Ports vor Konfiguration: A1 mit zusätzlich falscher Begründung in einem Fall |
| SPEC-428 Nr. 3 e) vor f) | T4 |
| SPEC-352 Nr. 6, SPEC-123 `archiveChange` nur bei `ARCHIVE_DISABLED` | T1, T4 |
| SPEC-354 Pflicht bei abgeschalteter Ablage und Bindung an die bestehende Kette | A9, T4, T5, W3 |
| SPEC-446 Nr. 1 und Nr. 5, eine Zeile je Installation | T1, T2, T3 |
| [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Ablage abgeschaltet) | A1, T1, E2E-029 |
| E2E-029 „Mandanten löschen“, „der Mandant wird `DELETED`“ | Ausnahme: slice-458 |
| START-E2E-004 | Ausnahme: slice-512 |
| SPEC-428 Nr. 3 d) vor e), g) bei abgeschalteter Ablage | R1, R2 |
| SPEC-428 Nr. 5, mehrere Instanzen | M1, M2; verschiedene Einstellungen Ausnahme: Grenze nach SPEC-411 Nr. 10 f), Anleitung |
| SPEC-362 Nr. 5, `ClosedMark` auch bei abgeschalteter Ablage | W1 |
| SEC-70, je Teil | S1 bis S4; „vor und während“ Ausnahme: [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| E2E-043 | Ausnahme: [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |

### Abgleich vor dem Bau am 2026-12-30

- `IdentityInitializationPorts.portPlan` hat die Gruppe für das Archiv schon. In der Komposition beziehen
  `requireBaseStartupPorts` und die Teilnehmer dieselbe Entscheidung. A5 ohne Bindung gehört wegen des Vorrangs
  der Portprüfung zu A1 (SPEC-428 Nr. 3 a)). Bei widersprüchlicher Abschaltangabe verlangt mindestens eine Seite
  die Abschaltung, A7 prüft diese Kombination als Konfigurationsfehler.
- Die Referenzanwendung bindet das Schema von `blf-engine` über die Modulressource. Die neue Tabelle entsteht dort
  und über das Migrationspaar `archive-state-upgrade`. Die JDBC-Probe des Starts liest auch den leeren Zustand.
  `RecordStore.get` sperrt den leeren Schlüssel. Kein neuer Persistenzport.
- Die Startwerte kommen über `archiveConfiguration` (Schlüssel als Text) und `archivePolicy`. Für die Abschaltung
  muss die Komposition die Installationskennung ausdrücklich erhalten. Das aktive Profil behält die Referenzkennung.
- Für den Schritt e) bezieht der Start eine weitere Transaktion. Die Start- und Schemafälle zählen diese
  Ausleihe, den Registrierungsaufruf in der Erweiterungsfunktion sowie die Tabelle in beiden Profilen mit.
  Beim Anwenden entsteht für eine wiederholte Objektlöschung ein neuer ausstehender Protokolleintrag.
- Der Verifier prüft bei jedem Start mit aktiver Ablage die Bindung der Installation über den Kopf der Kette in der
  Transaktion des Zustands. Die Engine erhält die Prüffunktion. Die beiden Konstruktorformen der Komposition
  führen die Archivangaben im JVM-Nachweis.
- Das H10-Fixture für die Formtabellen richtet die Tabellen von `blf-engine` aus dem Nachweis ein. Deren Umfang
  enthält auch den Abschaltzustand. Die Zuordnung und die Tabellen im Testbestand müssen übereinstimmen.
- `RecordDurableMarkLedger.pendingCount` ist für die Komposition sichtbar. Der Transport und der Start verwenden
  denselben Zähler über Modulgrenzen hinweg.
- Gelesen wurden auch
  der Plan zu slice-315, das Planreview und die Beobachtung aus §8. Zu den Grenzen von 315 kommt hier der
  Abschaltweg hinzu. Bericht des gesamten Lebenszyklus, Löschen des Mandanten und weitere Protokolle bleiben bei §1.
- **Benannt statt gebaut** sind die übrigen Grenz- und Negativfälle zur Objektmutation und zu Löschhindernissen,
  zur Autorisierung, Sperre, Frist, Rücknahme, Schlüsselvernichtung und Wiederherstellung von Mandanten sowie
  Messung der Wiederherstellungsziele und Ausfall weiterer Kompositionen. Die drei Lieferpunkte betreffen allein
  Abschaltung, sichtbare Folgen und Wiederanschluss. Die Löschung vor der ersten Anfrage mit eigener Datenbank
  belegen W2 und S4, den Startabbruch bei Ausfall A11 und W3.

### Überschneidungen

| Slice | Gemeinsam | Folge |
|---|---|---|
| [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md), [slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md), [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) | `Basiskomposition.kt` | gehen voraus; [slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) und [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) dürfen tauschen |
| [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) | `Basiskomposition.kt`, `IdentityArchiveStartup.kt` | folgt; seine Bindung umhüllt den hier geordneten Startweg |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt auf `main`, und kein anderer Slice ändert zugleich `Basiskomposition.kt`. Reihenfolge an dieser Datei:
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) (sein letzter Schritt),
[slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
dieser
Slice, danach
der Teil von [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md),
der die Kompositionen bindet.
[slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) und
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) dürfen
tauschen;
dieser Slice liegt in jedem Fall vor
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md), weil
dessen Bindung den hier geordneten Startweg umhüllt. Das
[Planreview](../../../reviews/2026-12-25-slice-316-plan-review.md) ist eingearbeitet, die Nachschau bestanden. Der
Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-280, slice-073 und slice-615.

**Bindung nach außen:** Dieser Slice liegt vor
[slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md)
in `done/`; 522 übernimmt `archive` und `pendingArchiveEntries` in den Bericht.

**Rückführungen**

- `in-progress` → `next`: Der Zustand der abgeschalteten Ablage braucht über die Tabelle hinaus eine Änderung am Port
  der Persistenz; sie geht in einen eigenen Slice davor.
- `in-progress` → `open`: Wiederanwendung oder Installationsaudit sind nicht aufrufbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Bindungsfehler der aktiven Ablage könnte als Abschaltung fehlgedeutet werden (Zellen A1, A10, A11).
  **Ausgang:** entfallen. A1 und A10 weisen fehlende Ports ab. A11 weist eine unerreichbare Ablage ab.
  S2 prüft, dass auch ein späterer Ausfall das aktive Profil erhält.
- E2E-029 bleibt ohne den Teil zum Löschen des Mandanten unvollständig; die Abdeckungsmatrix führt den Fall nur mit
  dieser Grenze im KDoc. **Ausgang:** eingetreten. Den Teil „ohne `purge` nach `DELETED`“ trägt
  [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md) §1.
- Eine Datenhaltung aus der Entwicklung ohne die neue Tabelle startet nicht. Es gibt kein Release. Mit einem
  Vorwärtsskript legt `make module-origin-migrate` sie an und schreibt einen eingerichteten Nachweis der Modultabellen
  fort; der Implementer nennt im Bericht, ob das Skript entsteht. **Ausgang:** entfallen. Das generierte Paar
  `archive-state-upgrade` mit `up.sql` und `down.sql` besteht den Schemaabgleich. Für vorhandene Datenhaltungen
  beschreibt die [Anleitung](../../../user/betrieb-restore.md) die Migration vor dem Start in beiden Profilen.

Fragen an den Architect: keine.

## 7. Closure-Notiz

**Ergebnis am 30.12.2026.** Die Referenzanwendung unterstützt die ausdrückliche Abschaltung für die Installation.
`ArchiveSettings.kt` prüft in `validate` Verweis, Kennung und Bindungen. `ArchiveState.kt` hält in `record`
Zustand und Installationsaudit in derselben Transaktion. Jeder abgeschaltete Start meldet die Entscheidung
im Bericht und als Warnung. In `IdentityArchiveStartup.kt` führt `initialize` beim Wiederanschluss die
Wiederanwendung nach dem Entfernen der Abschaltzeile aus. Die [Betriebsanleitung](../../../user/betrieb-restore.md)
beschreibt die Grenze beim Restore während der Abschaltung. Einträge, die dabei aus der Datenhaltung verschwinden,
erreichen die Ablage auch nach dem Wiederanschluss nicht mehr.

**Was funktioniert hat.** Die [Übergabe](../../../reviews/2026-12-30-slice-316-uebergabe.md) ordnet
den Fällen die roten Gegenproben zu, darunter S1 bis S4 aus `SEC-70`. E2E-029 zeigt an PostgreSQL,
wie Löschung und Sperre beim Zurücksetzen ohne Ablage verloren gehen und wie sie nach erneutem Eintrag
und Wiederanschluss das nächste Zurücksetzen überstehen.
Die [Verifikation](../../../reviews/2026-12-30-slice-316-verifikation.md) bestätigt die drei Lieferpunkte,
die [Validierung](../../../reviews/2026-12-30-slice-316-validierung.md) den beschriebenen Betreiberbedarf.

**Was anders lief.** Das [Review](../../../reviews/2026-12-30-slice-316-review.md) fand zwei hohe,
drei mittlere und einen niedrigen Befund. Nach dem Wiederanschluss konnte ein weiterer Start mit fremder
Kennung die Prüfung der bestehenden Kette überspringen. `ArchiveState.enable` prüft die Bindung jetzt
auch bei fehlender Abschaltzeile. Die [Nachschau](../../../reviews/2026-12-30-slice-316-nachschau.md)
bestätigt die Korrekturen F-1 bis F-6.

**Lerneintrag für den Steering Loop.** Wenn ein Start den Übergang speichert, bevor das Anwenden scheitern
kann, muss der Test den nächsten Start aus dem bereits gespeicherten Zustand prüfen. In `ArchivbetriebTest`
wechselt deshalb nach einem Lesefehler und nach einem gelungenen Wiederanschluss jeweils die Kennung.
Beide Fälle verlangen die Abweisung der fremden und prüfen danach den Start mit der ursprünglichen Kennung.

**Folge-Slices und Risiken.** §6 schließt die Risiken der Bindung und der Migration. Den ausstehenden
Mandantenfall übernimmt slice-458. Für den vollständigen Lebenszyklusbericht und den Zugriff vor und während
der Initialisierung bleibt slice-522 zuständig. Die übrigen Grenzen und Träger stehen in §1.

**Beobachtungs-Register.** [wave-004-kern](../wave-004-kern.md) prüft die drei Paarungen und bewertet
T3 aus [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md). Die Durchstiche dauerten zusammen
2059 s ohne Wartezeit, davon 28,91 s für die sechs Fälle von `ArchivabschaltungPostgresTest`.

- [Bindung der Installation](../observations/BEO-ALL/auslassung-ohne-benennung/evidence/slice-316.md)
- [Aussage der Starttests](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-316.md)
- [Anforderung am Durchstich](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-316.md)
- [Restore](../observations/BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle/evidence/slice-316.md)
- [Länge des Vertragsaufrufs](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-316.md)
- [Grenzwerte je Eingang](../observations/BEO-ALL/randwert-ohne-fall/evidence/slice-316.md)
- [Laufzeiten](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-316.md)

### Prüfungen des gemeinsamen Stands

Der zusätzliche Lauf `make e2e-embedded` vor dem Review bestand auf `64706ff25` mit Exit 0.
Nach den Korrekturen bestand er auf `8cae16e56` erneut mit Exit 0. Die Verifikation prüfte den Baum von
`d55a2b66d`. Bis `86973c18f` kamen aus slice-648 der ergänzte Prozessfall und die zugehörigen Texte hinzu.
Dort endete `make -k port-signaturen-schreiben test contract-test integration-test spec-abdeckung stempel-check gates`
mit Exit 0. Die 637 Vertragsfälle bestanden. Alle drei Integrationen und beide Generatoren hatten gültige Stempel.
Die [Matrix](../../../developer/spec-abdeckung.md) führt 4890 gekennzeichnete Fälle, 575 Festlegungen ohne
Nachweis im Gesamtprojekt und keinen Formbefund. Die Stempel aus dem Lauf stehen in `cfe49b8cb`.
Der Merge mit `1526f438a` behielt den geprüften Baum `59e6a88c726c60335a7ce4cc3b020860390c794d` bei.

Die Änderungen an der Referenzanwendung lösen nach `SPEC-542` Anm. 10 Nr. 7 beide Abschlussläufe aus.
Sie liefen nacheinander auf dem sauberen Stand `1e2c63f29656c9b7eb54580de8aa3d7346010169`.
Die Wartezeit zählt ab der ersten Anfrage. Der RAM-Bedarf enthält die Dienste.

| Target | Commit | Start MEZ | Exit | Bestanden | Wartezeit | Laufzeit | RAM |
|---|---|---|---|---|---|---|---|
| `make e2e-embedded` | `1e2c63f29` | 12:51:33 | 0 | 459 von 459 | 0,573 s | 1834 s | 6 GiB |
| `make keycloak-e2e-embedded` | `1e2c63f29` | 13:22:13 | 0 | 15 von 15 | 0,344 s | 225 s | 6,5 GiB |

Der Rechner 82Y3 mit Intel Core i9-13900H hatte 20 logische CPUs und 33.362.550.784 Byte RAM.
Nach Reserve von zwei Kernäquivalenten und 2 GiB betrug das gemeinsame RAM-Budget 31.215.067.136 Byte.
Beim Start waren nach Reserve 13.778.870.272 bzw. 16.398.602.240 Byte verfügbar. Pro Scope galten 300 % CPU
und 3 GiB, für PostgreSQL 200 % und 1 GiB, je Archiv 100 % und 512 MiB, für Keycloak 200 % und 1,5 GiB.
Embedded reservierte vier Archivplätze, Keycloak zwei. Die Scope-Messung ergab 729,751 s CPU-Zeit und
3,079 s Drosselung für Embedded sowie 185,512 s und 5,643 s für Keycloak.

Die [Paarversuche](../../adr/belege/0239/README.md) belegen den Parallelbetrieb nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
Die Läufe nutzten getrennte Arbeitsbäume, Gradle-Ablagen und Compose-Projekte. Mit beiden überlappten
zeitweise `make e2e-embedded` für slice-304, `make test`, `make docs-check`, `make docs-check-host` und
`make -k test contract-test integration-test spec-abdeckung stempel-check gates`. Während Embedded liefen
auch die beiden E2E-Targets von slice-648, `make groessenmarke` und `make -k solid-check docs-check-host umzugsbilanz`.
Während Keycloak liefen außerdem `make environment-check-repo d-check-verify build-tools-verify` und
`make docs-check-host stempel-check`.

Der Nachzug der Abschlussdokumentation von slice-648 aus `ae7163319` in `fbca486d8` änderte gegenüber
`1e2c63f29` ausschließlich Markdown unter `docs/`. Matrix und Stempel sind bytegleich.
Die Läufe bleiben damit nach `SPEC-542` Anm. 10 Nr. 6 b) und 7 gültig.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-30 im [Register](../observations/README.md)
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` geprüft. Die Vertragsfälle prüfen die Kombinationen
von Betriebsrichtlinie und gebundenen Ports, die Durchstiche den Zustand nach Abschaltung und Wiederanschluss.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
