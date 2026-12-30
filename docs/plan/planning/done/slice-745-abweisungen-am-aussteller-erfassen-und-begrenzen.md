# Slice slice-745: Abweisungen am Aussteller erfassen und begrenzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — die Welle trägt die Obergrenze der Abweisungen in §4.

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) f) ·
[ADR-0093](../../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 2 e) (`IssuerRejectionPort`, `IRP-SC-01` bis `IRP-SC-03`) · `SPEC-352` Nr. 7 ·
`SPEC-128` · `SPEC-256` Nr. 1 · `SPEC-420` · `SPEC-441` Nr. 1 a), Nr. 2 e) · `SPEC-442` Nr. 3 · `SPEC-445` ·
`SPEC-386` Nr. 6 · `SPEC-446` Nr. 3 b), d), f), Nr. 5 · `SPEC-082` (Struktur-Fitness der Prozesswirkung) ·
`SPEC-455` Nr. 4 und 5 · `SPEC-486` Nr. 1 bis Nr. 4 · `SPEC-533` bis `SPEC-536` · `SEC-112` bis `SEC-114` · `E2E-056` —
`SPEC-352` Nr. 7 c) bis f), `SEC-112` (b) und `E2E-056` (b) präzisiert, `SPEC-500` für Uhrenversatz herangezogen.

**Verantwortlich:** Codex (slice-745)

**Autor:** Claude (Planner). **Datum:** 2026-12-24, fortgeschrieben am 2026-12-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Driving Adapter erfasst über `IssuerRejectionPort` jede Abweisung am Aussteller. Je Aussteller und Fenster
stehen höchstens `ISSUER_REJECTION_LIMIT` Abweisungen einzeln im Audit der Installation, die weiteren in einem
Sammelereignis.

**Herkunft:** [wave-004-kern](../wave-004-kern.md) §4 ordnet die Obergrenze diesem Slice zu.
`slice-179` trägt die Art `ISSUER_REJECTION_SUMMARY` und die Mittel im Testkit.


**Bestand:**

- Schon da sind der Port, das Feld `rejectionSummary` im Audit-Ereignis samt Kodierung, die Szenarien `IRP-SC-01` bis
  `IRP-SC-03`, die Fixture `IssuerRejectionSummaryFixture` und das Double.
- In `blf-security` führen `IssuerRejections.kt` und `RejectionCounters.kt` den Port und die Tabelle
  `blf_installation_issuer_rejection`. `IssuerRejections.runDue` und `IssuerRejectionWorker` tragen die
  Hintergrundarbeit. `IssuerRejections.capture` meldet die Metrik, `RejectionLimits` prüft Zahl und Fenster.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Adapter, der den Port aufruft: Der OIDC-Adapter hat noch keinen Hauptcode.
  [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) baut ihn mit `ISO-09`, `SEC-112`
  und `SEC-114` in der Basiskomposition.
- Kein Zählen der Mandantenverwaltung (`path` `TENANT_ADMINISTRATION`):
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) baut sie. Der Weg ist
  `TenantRejectionRecorder` (`SPEC-440` Nr. 6 n)); Vertrag, Umsetzung und Aufruf baut slice-510. Hier entsteht die
  Erfassung so, dass sie Ereignis und `path` als Eingabe nimmt.
- `SEC-113` und `E2E-056` und die Läufe der weiteren Komposition: Sie brauchen beide Wege,
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) trägt sie.
- Keine Festlegung zu Zeichen in `principalId`, die ein Audit-Ereignis nicht führen kann —
  [slice-747](../open/slice-747-texte-von-aussen-im-audit-ereignis-je-vertrag-festlegen.md). Bis dahin endet
  `record` mit `PERSISTENCE_UNAVAILABLE`.
- Keine Behandlung von `java.lang.Error` im Worker —
  [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
  Wer als Zweiter auf `main` geht,
  bindet den Worker an die Behandlung.
- Kein Einlesen der Werte aus Text (`E2E-056` (e): 1,5 und eine Dauer ohne Einheit) und kein `FrameworkLifecycle`: Der
  Kern nimmt Zahl und Dauer typisiert und prüft ihren Bereich; den Zustand trägt
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Erfassung:** `IssuerRejectionPort` hat eine Umsetzung in `blf-security`: Zähler je Aussteller mit festem
      Fenster, bis zur Zahl je Abweisung ein `ISSUER_TENANT_REJECTED`, darüber allein der Zähler, alles in einer
      Transaktion der Installation. `IRP-SC-01` bis `IRP-SC-03` laufen gegen sie.
- [x] **Sammelereignis:** `ISSUER_REJECTION_SUMMARY` entsteht je Aussteller und Fenster genau einmal, durch die
      Hintergrundarbeit oder die nächste Abweisung. Die `BGW-SC`-Szenarien laufen gegen die Umsetzung.
- [x] **Komposition:** Die Referenzkomposition bindet Port, Worker, Werte und Metrik `blf.issuer.rejections`; belegt mit
      PostgreSQL und in der Anleitung beschrieben.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Die Komposition bindet einen neuen Worker. Vor dem Review fährt der Implementer zusätzlich `make e2e-embedded`
      und nennt Exit und Commit im Bericht.
- [x] Die Änderungen an `referenzanwendung/` lösen nach `SPEC-542` Anm. 10 Nr. 7 die Läufe der Closure aus.
      Sie fährt alle bestehenden E2E-Targets nacheinander auf dem Stand für `main`. §7 nennt je Target Exit, Commit,
      Rechnerprofil, Limits, zeitgleiche Targets und Laufzeit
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
| `spec/specification.md` und [unabhängige Prüfung](../../../reviews/2026-12-29-slice-745-spezifikation.md) | update und neu | Ende, Zahl und Abschluss je Fenster, Zeitbereich bei Uhrenversatz |
| `IssuerPorts.kt` in `blf-api` | update | KDoc zum Zähler oberhalb der Zahl |
| `blf/core/blf-security/src/main/` (Paket für die Abweisungen am Aussteller) | neu | Zähler, Umsetzung von `IssuerRejectionPort`, Umsetzung von `BackgroundWorkPort` für `ISSUER_REJECTION_SUMMARY` |
| `blf/core/blf-security/src/main/` · `…/security/adapter/driving/` | neu | Worker: nach dem Start und im Abstand `ISSUER_REJECTION_CHECK_INTERVAL` |
| `blf/core/blf-security/src/main/resources/META-INF/open-iam/schema/blf-security.yaml` | update | Tabelle `blf_installation_issuer_rejection` mit `window_end`, `window_limit` und Index `summary_due_at` |
| `blf/core/blf-security/src/test/` | neu | Einstellungen und Worker |
| `blf/testing/blf-testing/src/test/` | neu | Einheitsfälle mit `SatzWelt`, `IssuerRejectionWindowTest` für Rücksprünge, geänderte Einstellungen, große Zahlen und Zählerüberlauf, `IssuerRejectionPersistenceTest` für Speicherantworten und Sperrfolge, Vertragsläufe `IRP-SC` und `BGW-SC` am Kern |
| `BackgroundWorkScenarios.kt`, `BackgroundWorkOwnershipTest.kt` in `blf-testing` | update | Ohne Mandantenarbeit prüft `BGW-SC-08` den Aufruf mit `INSTALLATION`. Bei `BGW-SC-03`, `BGW-SC-04`, `BGW-SC-06`, `BGW-SC-07` und `BGW-SC-09` weist der Bericht die fehlende Mandantenarbeit aus. |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryIssuerAudit.kt`) | update | Sammelereignis des Doubles mit `rejectionSummary`, gebundene Einstellungen und Zeitbereich des Überhangs |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (Fixtures unter `ddl/`, Fälle, die Tabellen aufzählen) | update | Neutrales Schema und DDL mit `make integration-ddl-schreiben-blf-persistence-postgresql` |
| `DdlFixtureQuellen.kt`, Migrationspaar, `NeutralesUpgradeIntegrationTest.kt`, `docs/referenzanwendung/registry-text-upgrade.md` | update | Tabelle im Bestand nachrüsten, Form wie in slice-280. Ist im Bestand ein Nachweis der Modultabellen eingerichtet, spielt der Betreiber das Paar mit `make module-origin-migrate` ein |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Port, Worker, Werte und Metrik binden, Startprüfung für Hintergrundarbeit und Restore in ein dateiprivates Objekt auslagern |
| `referenzanwendung/src/test/` (`ReferenzschemaTest.kt`, `Hintergrundarbeit.kt`) | update | Tabelle im Sollbestand, Worker im Beispiel |
| `referenzanwendung/src/durchstich/` | neu | Fälle mit PostgreSQL |
| `docs/user/komposition.md` | update | „Den Mandanten eines Aufrufs bestimmen“: Port und Worker binden, mit Beispiel nach der Form aus [slice-742](../done/slice-742-code-beispiele-in-der-anleitung-zur-komposition.md); das Beispiel zur Bindung selbst kommt aus [slice-805](../done/slice-805-weitere-beispiele-und-schaubilder-in-der-anleitung-zur-komposition.md) |
| `ModultabellenNachweisIntegrationTest.kt` | update | Fall je nachgerüsteter Tabelle: Der Nachweis der Modultabellen führt sie nach dem Paar (R20) |
| `tools/repo/process-proof/JvmProofPolicy.java`, `tools/repo/process-proof/soll.tsv` | update | Beide Konstruktoren der Basiskomposition und die ausgelagerte Startprüfung je JDK halten und die Differenz vor dem Fortschreiben prüfen |
| [Nachschau der JVM-Sollformen](../../../reviews/2026-12-29-slice-745-nachschau-jvm-sollformen.md) | neu | Unabhängiger Abgleich vor dem Fortschreiben der beiden Konstruktoren und der Startprüfung (R21) |
| [Nachschau der Integration](../../../reviews/2026-12-29-slice-745-integration-jvm-sollformen.md) | neu | Unabhängiger Abgleich beider Konstruktoren und der Startprüfung bei gemeinsamer Komposition mit der Pseudonymisierung (R21) |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Gelesen wurde** `SPEC-123`.

**Abgleich vor Code.** `PostgresRecordStore.get` ruft `RecordLocks.acquire` vor dem Lesen auch bei fehlender Zeile.
`SatzWelt` und `MemoryPersistence` laden die Tabellen des Klassenpfads über `RecordDeclarations.load`. Bei R20 bleibt
der Kern nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b) aus der Adapterintegration heraus.
Auf dem nachgerüsteten Stand ruft der Durchstich den Port und die Arbeit auf. Die Lieferpunkte bleiben auf den Kern
und die Komposition begrenzt. Die Abweisung vor Zugriff und der Prozessabbruch vor Erfassung liegen wie in §1 bei
slice-511. R2, R7 und R16 prüfen die Trennung der Ketten, R11 bis R13 den Ausfall.

**Zustandsraum:** Initialisierung (davor, `READY`) × Kennung der Installation (gültig, fehlt) × Zeile (keine, laufendes
Fenster unter, an und über der Zahl, beendetes Fenster ohne und mit `over_count`) × Zeit (vor Beginn, vor dem Ende,
genau am Ende, nach dem Ende, rückläufig) × Einstellungen (gleich, erhöht, gesenkt) ×
`tenantId` (vorhanden, fehlt) × Aussteller (derselbe, ein anderer) × Transaktion (gelingt, Konflikt, scheitert) ×
Auslöser des Sammelereignisses (Arbeit, nächste Abweisung, beide zugleich).

**Matrix.** „Vertrag“ läuft am Double und am Kern. Fenster 1 Stunde, Zahl 3, wo nichts anderes steht.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R1 | `record` vor der Initialisierung; ohne `INSTALLATION_ID` | `NOT_INITIALIZED`; `INSTALLATION_CONFIGURATION_INVALID`; je kein Ereignis und keine Zeile | Unit; ohne Kennung auch Vertrag | Prüfung entfällt; Zähler vor der Prüfung erhöht |
| R2 | Abweisungen 1 bis 3, mit und ohne `tenantId` | je ein `ISSUER_TENANT_REJECTED` mit `actor`, `correlationId`, `objectRef` `TENANT` ohne `version` (`id` leer ohne `tenantId`), `REJECTED`, `ACCESS_DENIED`, `installationId`; Ketten der Mandanten unverändert | Unit; Vertrag | `id` fehlt statt leer; Ereignis in der Kette des Mandanten; Akteur `system` |
| R3 | Abweisungen 4 und 5 im Fenster | kein Ereignis; `total` 5, `over_count` 2, `over_from` und `over_to` frühester und spätester Messwert der vierten und fünften, `summary_due_at` Beginn plus Fenster | Unit; Vertrag ohne die Spalten | Zahl um eins verschoben; `over_from` je Abweisung überschrieben; Fälligkeit ab der vierten |
| R4 | zwei Aussteller im selben Fenster; zwei Principals eines Ausstellers | je Aussteller ein eigener Zähler; die Principals teilen ihn | Unit; Aussteller auch Vertrag | gemeinsamer Zähler; Zähler je Principal |
| R5 | Abweisung 1 s vor dem Ende; genau am Ende; erste Abweisung zu einer ungeraden Uhrzeit | die erste zählt im alten Fenster; die zweite beginnt ein neues mit `window_start` gleich `now`, `total` 1; kein Raster | Unit; Ende auch Vertrag | Ende eingeschlossen; Fenster auf die volle Stunde gelegt; Fenster gleitet |
| R6 | Fenster zu Ende, `over_count` 2, die Arbeit lief nicht; nächste Abweisung | zuerst das Sammelereignis, dann das Ereignis der Abweisung, in einer Transaktion; bei `over_count` 0 kein Sammelereignis; das Ereignis der Abweisung trägt die `correlationId` des Aufrufs, das Sammelereignis eine andere | Unit; Reihenfolge auch Vertrag | Reihenfolge vertauscht; Sammelereignis mit `count` 0; Sammelereignis übernimmt die `correlationId` der auslösenden Abweisung |
| R7 | Inhalt des Sammelereignisses aus R6 und aus der Arbeit | `actor` `system` und `issuer-rejection-summary`, `objectRef` `ISSUER` ohne `version`, `REJECTED` ohne `reasonCode`, `count` 2, `from`, `to`; kein Principal, Mandant oder Weg; danach `over_count` 0 und `over_from`, `over_to`, `summary_due_at` leer; `correlationId` ist eine UUID und je Sammelereignis neu | Unit | `count` gleich `total`; Zeile nicht zurückgesetzt; Grund gesetzt; feste `correlationId` |
| R8 | Arbeit 1 s vor dem Ende; am Ende; ein zweites Mal; nach einem Ausfall über mehrere Fenster; Fensterwechsel zwischen Auswahl und Sperre | (0, falsch) ohne Ereignis; ein Sammelereignis; keines; das ausstehende genau einmal; neues Fenster unberührt | Unit | Fälligkeit zu früh; zweites Ereignis; keine Prüfung nach Sperre |
| R9 | Gruppengröße −1, 0, 1; fällige Zeilen gleich der Gruppengröße; eine mehr; verschiedene Fälligkeiten | unter 1 `EVENT_CONFIGURATION_INVALID` mit Parameter, ab 1 zulässig; `more` falsch; wahr, der nächste Aufruf bearbeitet den Rest; aufsteigend nach `summary_due_at` | Unit; Gruppen auch Vertrag | `more` immer falsch; Gruppe ohne Grenze; unsortiert; 0 zulässig; Parameter fehlt |
| R10 | `runDue` vor der Initialisierung; mit `TENANT` oder `ALL_TENANTS`; mit fremder Arbeit | `NOT_INITIALIZED`; `SCHEMA_VALIDATION_FAILED` | Unit | Geltungsraum nicht geprüft |
| R11 | Erfassen scheitert unter der Zahl; Zähler scheitert über der Zahl; Commit scheitert | je `PERSISTENCE_UNAVAILABLE`; Kette, Zeile und Metrik unverändert, Code im Log der Installation; der Platz unter der Zahl bleibt frei | Unit; unter der Zahl auch Vertrag | Fehler über der Zahl verschluckt; Metrik vor dem Commit; Fehlercode fehlt |
| R12 | Sammelereignis der Arbeit scheitert, danach nicht mehr; andere Zeilen derselben Gruppe | `PERSISTENCE_UNAVAILABLE`, Zeile unverändert; der nächste Lauf fügt genau eines an; schon festgeschriebene Zeilen bleiben | Unit | Zeile trotz Fehler zurückgesetzt; eine Transaktion für die ganze Gruppe |
| R13 | Konflikt im ersten Versuch; Konflikt bis zum fünften Versuch; Commit mit unbekanntem Ausgang | ein Ereignis, `total` und Metrik je einmal erhöht; `PERSISTENCE_UNAVAILABLE` ohne Wirkung; dabei `PERSISTENCE_UNAVAILABLE` ohne Wiederholung und ohne Metrik | Unit | keine Wiederholung; Metrik je Versuch; unbekannter Ausgang wird wiederholt |
| R14 | Metrik nach den Abweisungen 1 bis 5, nach dem Sammelereignis, ohne `ObservabilityPort` und mit einem, der wirft | `blf.issuer.rejections` 5 mit `issuer` und `path` `ISSUER`, ohne Principal und Mandant; das Sammelereignis zählt nicht; `record` gelingt | Unit | nur einzeln erfasste gezählt; Fehler der Telemetrie bricht ab |
| R15 | Zahl 0, −1, 1, große Zahlen in R27 und R28; Fenster 0, −1 s, 1 s | 0, −1 und 0, −1 s je `INSTALLATION_CONFIGURATION_INVALID` mit dem Parameter; 1 und 1 s gelten; Voreinstellung 100 und 1 Stunde | Unit | Grenze um eins verschoben; Parameter fehlt; andere Voreinstellung |
| R16 | zehn gleichzeitige Abweisungen aus zwei Instanzen, zuerst ohne Zeile; dazu Arbeit und Anfügen eines anderen Ereignisses an dieselbe Kette zugleich | genau 3 einzeln, `over_count` 7, danach ein Sammelereignis mit `count` 7; keine Verklemmung; Prüfung der Kette ohne Befund; `from` liegt nicht nach `to` | E2E (PostgreSQL), Unit für Folge von Sperre, Zeilenschreiben und Aufruf von `AuditWriter.append` | Zeile nicht gesperrt; fehlende Zeile nicht gesperrt; Kettenkopf vor der Zeile gesperrt; Uhr vor der Sperre gelesen |
| R17 | Neustart zwischen der zweiten und dritten Abweisung; Worker der Komposition nach dem Start und nach dem Abstand, mit gestellter Uhr | die dritte steht einzeln, die vierte nicht; das Sammelereignis entsteht ohne weiteren Aufruf | E2E (PostgreSQL) | Zähler im Speicher; Worker nicht gebunden |
| R18 | Worker: Aufruf scheitert, danach nicht mehr; `more` wahr; `close` | der Worker läuft weiter; ruft sofort erneut auf; endet | Unit | Faden endet nach dem Fehler; wartet trotz `more` |
| R19 | `BGW-SC-01` bis `BGW-SC-09` gegen Double und Kern, die allein `ISSUER_REJECTION_SUMMARY` führen, sowie gegen die Umsetzungen mit Mandantenarbeit | grün, Teil-Vermerk zur fehlenden Mandantenarbeit allein an `BGW-SC-03`, `BGW-SC-04`, `BGW-SC-06`, `BGW-SC-07` und `BGW-SC-09`. `BGW-SC-05` prüft die Abweisung von `ALL_TENANTS` und `TENANT` mit unveränderter Zeile (am Kern alle Spalten nach jeder Abweisung), `BGW-SC-08` vor `READY` ebenso `NOT_INITIALIZED` | Vertrag | Prüfung auf `READY` entfällt, `ALL_TENANTS` zugelassen, Teil-Vermerk zur fehlenden Mandantenarbeit auch bei Mandantenarbeit; nur `total` oder `over_count` nach Abweisung geändert |
| R20 | Bestand ohne `blf_installation_issuer_rejection`: Migrationspaar, danach vier Abweisungen und die Arbeit nach dem Ende des Fensters | die Tabelle steht mit Index, Fensterende und Höchstzahl; drei Ereignisse einzeln, ein Sammelereignis mit `count` 1; ein vorher eingerichteter Nachweis der Modultabellen führt sie bei `blf-security` | Integration (Paar, Index und Nachweis), E2E (Erfassung und Arbeit) | Paar fehlt; Index fehlt; Nachweis nicht fortgeschrieben |
| R21 | JVM-Form mit `RejectionLimits` und ausgelagerter Startprüfung | Haupt- und Maskenkonstruktor sowie `WorkAndRestoreSettings.validate` bleiben im Prüfumfang. Die Startprüfung der Pseudonymisierung geht voran. | `make process-proof-check` je JDK | Bisherige Sollform gegen die geänderten Konstruktoren und die neue Auswahl |
| R22 | Gesperrte Antwort für einen fremden Aussteller bei Erfassung und Sammlung | `PERSISTENCE_UNAVAILABLE`, unveränderte Zähler, Kette und Metrik, nur Code und Geltungsraum im Log | Unit | Vergleich der Aussteller entfällt |
| R23 | Zu lange Seite, doppelte Kennung, falsche Ordnung, abweichender Cursor, fehlende oder spätere Fälligkeit, widersprüchlicher Zähler | wie R22 vor der ersten Verarbeitung | Unit | Seitenlänge, Eindeutigkeit, Ordnung, Cursor oder Fälligkeit ungeprüft |
| R24 | Nach Sammelereignis am Ende E liest die nächste Instanz E minus 1 ms, die erste danach E | Einzelereignis mit Messwert der zweiten Uhr, neuer Beginn E, `total` 1, kein zweites Sammelereignis für das erste Fenster. Weitere Messwerte vor E zählen im neuen Fenster. | Unit und E2E (PostgreSQL) | Abschluss ignoriert oder Beginn vor E |
| R25 | Überhang zu Sekunden 2, 1, 4, 3, danach Hintergrundarbeit oder Abweisung am Ende | nach zwei Messungen 1 bis 2, am Ende 1 bis 4, Anzahl 4 in Zeile und Ereignis | Unit, umgekehrte Reihenfolge auch E2E (PostgreSQL) | erster statt frühester oder letzter statt spätester Messwert |
| R26 | Nach drei Abweisungen neue Instanz mit Zahl 4 und zwei Stunden oder Zahl 2 und einer halben Stunde | vierte Abweisung im Überhang, Sammelereignis zu E, danach gelten neue Zahl und Dauer | Unit, erhöhte Werte auch E2E (PostgreSQL) | Ende oder Zahl der neuen Instanz schon im laufenden Fenster |
| R27 | Zahl 2 147 483 648, Erfassung, erneutes Öffnen mit Zahl 1, Aufbau unmittelbar vor der gespeicherten Zahl | Zahl und zweite Einzelabweisung bleiben erhalten. Die letzte Abweisung an der Grenze steht einzeln, die nächste im Sammelereignis mit Anzahl 1. | Unit am Kern | Verengung auf 32 Bit beim Schreiben oder Lesen |
| R28 | Zahl und Zähler am Ende des Wertebereichs von `Long` | `Long.MAX_VALUE` gelingt noch, danach `PERSISTENCE_UNAVAILABLE` ohne Änderung an Zeile, Kette und Metrik | Unit am Kern | ungesicherte Erhöhung des Zählers |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 2 e): Pflicht des Adapters, `ACCESS_DENIED` vor jedem Zugriff, `ISO-09` | Ausnahme: [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) |
| `SPEC-300` Nr. 2 e): `record` ohne Sicherheitskontext; Felder des Ereignisses; `id` leer | R2 |
| `SPEC-300` Nr. 2 e): Fehler des Ports | R1, R11 |
| `IRP-SC-01` bis `IRP-SC-03` | Vertragszellen in R1 bis R6 und R11; der Teil-Vermerk an `IRP-SC-02` bleibt, die Nutzlast belegt R7 |
| `SPEC-352` Nr. 7 a): Schlüssel ist der Aussteller | R4; Weg der Verwaltung: Ausnahme, [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| Nr. 7 b), `SPEC-533`: Werte | R15, R27, R28; Form im Text der Konfiguration: Ausnahme, [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) mit `E2E-056` (e) |
| Nr. 7 c), `SPEC-500` CLK-CT-01: Fenster und Uhrenversatz | R5, R24 bis R27 |
| Nr. 7 d), `SPEC-446` Nr. 5: Tabelle und Index | R3, R24 bis R28; Sollbestand in `ReferenzschemaTest`; Bestand nachrüsten: R20 |
| Nr. 7 e), `SPEC-386` Nr. 6, `SPEC-446` Nr. 3 d): Reihenfolge der Schritte und Sperren | R2, R3, R5, R6, R16, R22, R24 bis R28 |
| Nr. 7 f): Sammelereignis | R6, R7, R24 bis R27 |
| Nr. 7 g), `SPEC-420`, `SPEC-486` Nr. 1 bis 3, `SPEC-536` | R8, R9, R10, R12, R16, R17, R18, R19. Nr. 1 a) bis c) betreffen nur Mandantenarbeit, die Sammelarbeit läuft allein mit `INSTALLATION`. |
| `SPEC-486` Nr. 4 | R19, gleichzeitige Aufrufe am Zähler zusätzlich in R16. Die Fälle für Mandantenarbeit einschließlich Nr. 4 a) laufen weiter an deren Umsetzungen. |
| Nr. 7 h), `SPEC-128`, `SPEC-441` Nr. 1 a), Nr. 2 e), `SPEC-442` Nr. 3 und `SPEC-445`: Ausfall bei der Abweisung | R11, R13, R28; Abbruch des Prozesses vor der Erfassung: Ausnahme, [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) mit `SEC-114` (e) |
| Nr. 7 i), `SPEC-455` Nr. 4 und 5 und `SPEC-535`: Metrik | R14, R28; `path` `TENANT_ADMINISTRATION`: Ausnahme, [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| Nr. 7 j): Zugehörigkeit | R2, R7, R16 |
| Nr. 7 k): Grenze | R27, R28 für die Wahl der Zahl bis zur technischen Grenze des Satzspeichers (`Long`). Die Hinnahme der Rate und des Informationsverlusts ist keine eigene Wirkung. |
| Nr. 7 l): Nachweis | `SEC-112` (a) bis (f): Kern in R2, R3, R5 bis R8, R16; über den Adapter [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md). `SEC-114` (a) bis (d): Kern in R11, R12, R17; über den Adapter [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md). `SEC-113`, `E2E-056`: Ausnahme, [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [ADR-0093](../../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) Fitness Function (`make test`, `make contract-test`) | Kern in `make test` mit R2 bis R15; `ISO-09`, `SEC-112` und `SEC-114` vollständig in [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md), `SEC-113` und `E2E-056` in [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `SPEC-441` Nr. 1 a), `SPEC-446` Nr. 3 b) und f) | R22, R23 |
| `SPEC-082` Struktur-Fitness, [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), [ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md) | R21 |
| DoD Erfassung / Sammelereignis / Komposition | R1 bis R6, R11, R13, R16, R22, R24 bis R28 / R6 bis R10, R12, R19, R22 bis R27 / R14, R15, R17, R18, R20, R24 bis R26 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegt in `done/`; er legt den
ersten Worker in `blf-security` an und ändert dieselbe Schemaressource und die Basiskomposition. `SPEC-352` Nr. 7 f)
nennt die neue UUID auf `main`. Das [Planreview](../../../reviews/2026-12-25-slice-745-plan-review.md) ist
eingearbeitet. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-280. Er hat
bestätigt, dass vorhandene Datenbanken die Tabelle nachgerüstet bekommen (F-4).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) und der Teil von
[slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Mandantenverwaltung
beginnen.
[slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) wartet nicht auf ihn.
Wer als Zweiter auf `main` geht, bindet den neuen Worker an die Behandlung.

**Berührungen — sie halten den Start nicht an; wer als Zweiter auf `main` geht, zieht nach:**

- [slice-743](../done/slice-743-freigabeschluessel-der-installation-uebernehmen.md) und jeder andere Slice, der
  eine Tabelle hinzufügt, schreibt dieselben Schema-Fixtures neu; sie werden neu erzeugt, nicht von Hand gemischt.
- [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
  [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) ändern `blf-security.yaml` und den
  Worker aus slice-280.
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md)
  bringt mit `AUDIT_CHECKPOINT` eine weitere Arbeit in das Modul.
- [slice-777](../done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
  trägt die Fehlerfälle in `BGW-SC-07` und die Fixture der Szenarien.
  [slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md)
  berührt `blf-security.yaml` und die Basiskomposition.
- [slice-715](../open/slice-715-hoechstzahl-der-transaktionsversuche-je-installation-einstellen.md) macht nach
  dieser Welle die Höchstzahl der Versuche einstellbar.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Worker und Komposition mit R17 und R18 gehen in einen eigenen
  Slice, wenn Erfassung und Hintergrundarbeit allein schon einen Lauf füllen.
- `in-progress` → `open` (blockiert): `RecordStore` sperrt eine fehlende Zeile der Installation nicht, wie `SPEC-352`
  Nr. 7 e) (1) es verlangt, und die Behebung ändert den Vertrag des Ports; der Architect entscheidet.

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

- **Weg der Mandantenverwaltung zum Zähler:** `SPEC-352` Nr. 7 e) verlangt Zähler und Ereignis in einer Transaktion,
  nennt für `open-iam-identity` aber keinen Port. — **Ausgang:** entfallen, festgelegt in `SPEC-440` Nr. 6 n).
- **`correlationId` des Sammelereignisses:** `SPEC-352` Nr. 7 f) sagt „bildet der Lauf, der es anfügt“. Ob das bei der
  nächsten Abweisung deren `correlationId` ist oder eine neue, war offen. — **Ausgang:** entfallen, festgelegt in
  `SPEC-352` Nr. 7 f).
- **Port ohne Aufrufer:** Bis [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) ruft kein
  Adapter des Frameworks den Port. Ein eigener Adapter der Anwendung kann ihn nutzen. — **Ausgang:** eingetreten.
  Der OIDC-Adapter in slice-511 übernimmt den Aufruf im Ablehnungsfall.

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

**Abgeschlossen am 29.12.2026.** Die Basiskomposition bindet `IssuerRejectionPort` an `IssuerRejections`.
Die Erfassung sperrt die Zeile des Ausstellers vor dem Uhrabruf. Der Zähler und die Ereignisse gehören
zur selben Transaktion der Installation, die Metrik folgt dem Commit. Die Hintergrundarbeit und die
nächste Abweisung prüfen unter derselben Sperre, ob ein Sammelereignis fällig ist. Bei
`total > window_limit` und `over_count == 0` ist es bereits geschrieben. Selbst eine nachgehende Uhr
eröffnet danach ein Fenster frühestens am bisherigen Ende.

**Prüfungen.** Der [Review](../../../reviews/2026-12-29-slice-745.md) ergab fünf Befunde.
Die [Präzisierung](../../../reviews/2026-12-29-slice-745-spezifikation.md) in `faab3e06d` hält fest, wie
die Instanzen bei Uhrenversatz ein Fenster schließen und den Zeitbereich bestimmen.
Die [Nachschau](../../../reviews/2026-12-29-slice-745-nachschau.md) bestätigte F-1 bis F-5 als behoben.
R24 bis R26 prüfen Abschluss, frühesten und spätesten Messwert und den Fortbestand der Einstellungen.
R22 und R23 erkennen einen fremden Schlüssel und fehlerhafte Seiten vor der Verarbeitung.
R19 prüft in `BGW-SC-05` und `BGW-SC-08` nach jeder Abweisung alle Spalten. Die Fälle für Mandantenarbeit
behalten ihren Teilvermerk am Port der Installation. Die
[Verifikation](../../../reviews/2026-12-29-slice-745-verifikation.md) deckte die Beschränkung auf
`Int.MAX_VALUE` auf. Die [Nachverifikation](../../../reviews/2026-12-29-slice-745-nachverifikation.md)
bestätigte die Korrektur von V-1 mit R27 und R28.

**Steering-Loop-Eintrag, neue Prüfungen in `make test`.** Ein kleiner Vorgabewert im Testkit verdeckte,
dass der Leser eine im Satzspeicher zulässige Fenstergrenze verwarf. R27 schreibt 2 147 483 648 am Kern,
öffnet mit der Einstellung 1 neu und prüft das alte Fenster bis zur ersten Abweisung über seiner Grenze.
R28 setzt den Zähler unmittelbar vor den letzten darstellbaren Wert. Erst der weitere Aufruf nach
`Long.MAX_VALUE` muss mit `PERSISTENCE_UNAVAILABLE` enden und Zeile, Audit und Metrik unverändert lassen.
Die Gegenproben verengen getrennt Schreiben und Lesen und lassen die Addition überlaufen.
Die Beschreibung der Prüfung liegt in `harness/sensors/test.md`.
Die Fälle stehen in
`blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/IssuerRejectionWindowTest.kt`.

**Validierung.** Der Validator bestätigte die Teilwirkung für Betrieb und Revision am Port.
Bei zehn parallelen Abweisungen und der Zahl drei standen drei Einzelereignisse und genau eine
Zusammenfassung über sieben in der geprüften Installationskette. Die beiden weiteren PostgreSQL-Fälle
belegen die Zuordnung bei Uhrenversatz und das Nachholen nach Nachrüstung und Neustart.
Die Zusammenfassung nennt Anzahl und Zeitbereich des Überhangs. Einzelne Personen und Mandanten sind
daraus nicht wiederherstellbar. Die Metrik beginnt pro Prozess neu.
Die [Anleitung](../../../user/komposition.md) beschreibt die Bindung und den Start des Workers.

**Grenzen.** Der Anschluss des Adapters mit `ISO-09`, `SEC-112` und `SEC-114` bleibt bei
[slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md).
Den gemeinsamen Zähler auf dem Verwaltungsweg prüft
[slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) in Z-1.
Beide Wege und die Eingabe aus Text gehören mit `SEC-113` und `E2E-056` zu
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
Für W3 übernimmt [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
den neuen Worker. Die Festlegung zu `principalId` und der Lebenszyklus bleiben nach §1 bei slice-747
und slice-522. Die drei Paarungen prüft die Wellen-Closure.

**Register.** Belege zur
[fehlenden Gegenprobe](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-745.md),
zum [Randwert](../observations/BEO-ALL/randwert-ohne-fall/evidence/slice-745.md) und zur
[Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-745.md)
sind ergänzt. Die [Welle](../wave-004-kern.md) prüft T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut.

**Gemeinsamer Stand.** Vor dem Review bestand `make e2e-embedded` auf `c68f09b94` mit Exit 0 und 394 Fällen.
Vor der Nachschau bestand der zusätzliche Lauf auf `fcfc09ab3` mit Exit 0 und 395 Fällen.
Die [erste Prüfung](../../../reviews/2026-12-29-slice-745-nachschau-jvm-sollformen.md) und der
[Abgleich nach der Zusammenführung](../../../reviews/2026-12-29-slice-745-integration-jvm-sollformen.md)
betreffen die Konstruktoren und die Startprüfung der Basiskomposition.
Mit dem Code von slice-168 aus `4aa80d7eb` bestanden `make test`, alle 626 Vertragsfälle,
alle fünf Integrations- und Generatoreinheiten sowie `make stempel-check`.
`make spec-abdeckung` zählte 4667 Fälle mit Kennung ohne Formbefund. Im Gesamtbestand blieben
579 Festlegungen ohne Nachweis. Auf `eecc5bc9d` bestand `make gates` einschließlich der Prüfung
von 3956 Prozessformen je JDK. Keines der 23 Module lag unter der Abdeckungsgrenze.
Die erzeugten Stempel und die [Matrix](../../../developer/spec-abdeckung.md) stammen vom gemeinsamen Stand.

### E2E-Läufe der Closure

Die Targets liefen nacheinander gemäß `SPEC-542` Anm. 10 Nr. 6 b) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Seit `4aa80d7eb` änderten sich auf `main` bis `251cf96ad` ausschließlich Markdown unter `docs/` und Stempel.
Der Abgleich behielt die Matrix und die Stempel des geprüften Baums bei.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `eecc5bc9d` | 0 | 415 | 0,073 s | 1487 s |
| `make keycloak-e2e-embedded` | `eecc5bc9d` | 0 | 15 | 0,047 s | 174 s |

Beide Läufe dauerten zusammen 1661 Sekunden. Der Rechner hat 20 logische CPUs und rund 31 GiB RAM.
Nach 2 GiB Reserve blieben rund 29 GiB für gemeinsame Buchungen. Je Scope galten 300 % CPU, 3 GiB RAM,
kein Swap und ein Zeitlimit von 3600 s. PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv 100 % und 512 MiB.
Embedded reservierte mit vier Archivplätzen 6 GiB. Mit zwei Archivplätzen und Keycloak (200 % und 1,5 GiB)
betrug die Reservierung 6,5 GiB. Die CPU-Limits galten je Scope und Dienst gemäß
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
Die [Paarversuche](../../adr/belege/0239/README.md) nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) belegen die Isolation der Arbeitsbäume,
Gradle-Ablagen, Berichte, Compose-Projekte, Ports, Netze und Volumes auf diesem Rechner.

Mit Embedded überschnitten sich für slice-168 `make e2e-embedded`, `make keycloak-e2e-embedded`,
`make docs-check-host` und `make slice-mv`. Für slice-448 liefen zeitweise
`make docs-check-host umzugsbilanz test contract-test integration-test spec-abdeckung stempel-check gates`,
beim Nachlauf zusätzlich `make process-proof-check` sowie in einer getrennten Kopie `make test`.
Für slice-704 lief `make docs-check-host`, für slice-740 begann `make slice-mv`.
Für slice-738 lief
`make port-signaturen-check test contract-test integration-test spec-abdeckung stempel-check gates`.
Mit Keycloak überschnitten sich die genannten gemeinsamen Läufe für slice-448 und slice-738 sowie
`make docs-check-host` für slice-740.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-security`, das
Testkit, die Fixtures der Persistenz, die Referenzanwendung und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) beim Start am 2026-12-29
erneut gesichtet. `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (diese Obergrenze ist
dort schon mit `slice-175` belegt), `BEO-ALL/dod-sagt-ungebautes-zu` (`ISO-09` und der Aufruf des Ports bleiben hier
ausdrücklich ausgeschlossen) und `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (`SEC-113` und `E2E-056` brauchen die
Mandantenverwaltung). Zu `BEO-ALL/hintergrundlauf-aendert-den-testaufbau` hält R17 die Uhr bis zur Prüfung des
Zählers fest. Zu `BEO-ALL/neuer-e2e-fall-vor-dem-vollen-lauf-nur-uebersetzt` laufen R16 und R17 vor dem Review.

Alle berührten Sub-Areas GF.
