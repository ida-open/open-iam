# Slice slice-711: Zustellung im Prozess ohne Messaging-Adapter bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ·
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) ·
[LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) ·
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md)
(Fitness Function, Zeile „E2E ohne Messaging-Adapter“) ·
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
(Fitness Function, `SEC-87` und `SEC-88`) ·
[ADR-0006](../../adr/0006-transaktionale-outbox.md) ·
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md)
(Abgrenzung) ·
[ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md)
(Abgrenzung)

**Berührte Spec-Stellen:** `SPEC-492` Nr. 1, 2, Nr. 3 b) bis g), Nr. 5, 6, Nr. 7 b) und c) · `SPEC-486` · `SPEC-402` Nr.
3 · `SPEC-428` Nr. 3 a) · `SPEC-429` Nr. 1 · `SPEC-441` Nr. 5 · `SPEC-386` Nr. 6 · `SPEC-301` Nr. 6 a) · `SPEC-166` ·
`SPEC-493` · `SPEC-1009` · `SPEC-128` · `SPEC-085` (`E2E-041`, `E2E-044`) · `SPEC-057` (`SEC-87`, `SEC-88`) — gelesen,
nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ohne Messaging-Adapter stellt der Prozess jedes Ereignis nach dem Commit an die angemeldeten Verbraucher zu,
auch nach Fehlern und Neustart. Ein Verbraucher, der nicht annimmt, hält weder andere Verbraucher noch Instanzen auf.

**Befund:** `EVENT_DELIVERY` steht allein in `Work.kt`. `unsent` und `markSent` haben in der Persistenz eine Umsetzung
und im Kern keinen Aufrufer; `sentAt` entsteht deshalb nie. Scheitert die Verarbeitung einer Zeile für die wartenden
Instanzen, gibt es kein Zahlensignal: `EventProcessing` zählt nicht, und seine Warnung nennt weder `event_type` noch
`correlation_id`, ohne Fehlercode dagegen den Klassennamen der Ausnahme
([Review](../../../reviews/2026-12-25-spec-492-verarbeitung-signal-review.md), „Abstand des Codes“).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Wartende Instanzen fortsetzen und `handledAt` setzen (`EVENT_PROCESSING`, `SPEC-492` Nr. 3 a)) —
  [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) (I1 bis I3,
  I5 bis
  I13), am 2026-12-24 vorgezogen, weil slice-296 erst danach schließen kann. Hier bleiben I4, der Zustellteil von I5 und
  das Signal einer gescheiterten Verarbeitung (I14).
- Das Merkmal der Installation anlegen und entfernen (`SPEC-492` Nr. 7 a), d), e), `deliveryReturn`) — das löst erst
  ein Prozess mit Messaging-Adapter aus, und den bringt
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md). Tabelle, geteilte Sperre und die
  Wirkung eines vorhandenen Datensatzes (Nr. 7 b), c)) liegen hier, damit die Transaktionen der Zustellung danach
  unverändert bleiben.
- Verbraucher neben einem Messaging-Adapter mit Erklärung (`SPEC-492` Nr. 8) — ohne Adapter gibt es sie nicht;
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- `SEC-86`, `SEC-89`, `SEC-99` und `SEC-101` — sie laufen verteilt;
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Aufträge der Neuberechnung und neue Instanzen — sie entstehen weiter im Commit der Mutation (`SPEC-492` Nr. 3).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Verbraucher:** `EVENT_DELIVERY` stellt jedem Verbraucher jede Zeile seiner Typen mindestens einmal zu, hält
      wartende Instanzen nicht auf, und nichts wird verworfen (I4, I5, Z1 bis Z11).
- [ ] **Signal der Verarbeitung:** Jede gescheiterte Verarbeitung einer Zeile für die wartenden Instanzen zählt in
      `blf.events.processing.failed` und erzeugt eine Warnung (I14).
- [ ] **Szenarien:** `E2E-041`, `E2E-044`, `SEC-87` und `SEC-88` laufen in `make e2e-embedded` (X1 bis X4).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Die Anwenderdokumentation nennt Anmeldung, mehrfache Zustellung und die Pflicht gleicher Verbraucher in allen
      Instanzen. `docs/user/auftraege-und-warteschlangen.md` sagt: Jeder gescheiterte Versuch, ein Ereignis für die
      wartenden Instanzen zu verarbeiten, zählt in `blf.events.processing.failed`; steigt der Wert weiter, hilft das
      Protokoll mit Ereignistyp und Korrelationskennung.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (`EVENT_DELIVERY` für `BackgroundWorkPort`, Anmeldung der Verbraucher, Zählung und `WARN`) | neu | I4, I5 und Z |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EventProcessing.kt` | update | Zähler `blf.events.processing.failed`; Warnung mit `event_type` und `correlation_id`, mit `code` allein bei einem Fehlercode (I14) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/BrokerIntakeBinding.kt` | update | Anmeldung mit und ohne Adapter aus einer Prüfung |
| `blf/core/blf-engine/src/main/resources/META-INF/open-iam/schema/blf-engine.yaml`, DDL und neutrale Schemas der Persistenz | update | `blf_installation_messaging`, aus den neutralen Daten erzeugt |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt`, Signaturstand der Ports, Persistenzadapter und Testkit | update | geteilte Sperre und Lesen des Merkmals, mit Vertragsfall |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` und ihr Worker | update | `EVENT_DELIVERY` und Verbraucher eingebunden; `EVENT_PROCESSING` bindet slice-735 |
| `blf/core/blf-engine/src/test/`, `blf/testing/blf-testing/src/test/`, `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | Fälle je Teststufe |
| `docs/user/`, `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Pflichten des Betreibers aus Nr. 3 g); Matrix und Beschreibung |

**Größe:** etwa 7 Kotlin-Dateien im Hauptcode und eine Tabelle.

I1 bis I3 und I6 bis I13 stehen in slice-735; die Nummern bleiben dort. Alle Zellen hier sind ungeprüft.

**Zustandsraum:** Zeile (`handledAt`, `sentAt` je gesetzt oder nicht) × Verbraucher des Typs (keiner, einer, zwei) ×
Antwort (`ACKNOWLEDGE`, `RETRY`, Ausnahme, Abbruch) × Mandant (aktiv, gesperrt) × Merkmal (fehlt, besteht) × Adapter
(keiner, gebunden).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I4 | Verbraucher nimmt dauerhaft nicht an; daneben eine wartende Instanz mit passendem Ereignis | die Instanz läuft weiter, `handledAt` ist gesetzt, die Zeile bleibt ohne `sentAt` | Unit | Zustellung und Verarbeitung in einer Schleife |
| I5 | gesperrter Mandant, daneben ein aktiver, Zustellteil | die Zustellung an Verbraucher folgt `SPEC-301` Nr. 6 a) wie der Versand; `sentAt` entsteht nicht, solange `handledAt` fehlt; der aktive Mandant läuft | Unit | `sentAt` ohne `handledAt` in der Sperre |
| I14 | die Verarbeitung einer Zeile für die wartenden Instanzen scheitert zweimal, gelingt dann; daneben andere Zeilen; Gegenproben: ruhende Zeile, von einem anderen Lauf verarbeitete Zeile, Ausfall der Datenhaltung | Zähler plus 2 mit `event_type`; je eine Warnung mit `event_id`, `event_type`, `tenant_id` und `correlation_id`, ohne `consumer`, Inhalt und Text der Ausnahme; `code` nur, wenn die Ausnahme einen trägt; die anderen Zeilen laufen weiter; keine Gegenprobe zählt | Unit | gescheiterte Verarbeitung nicht gezählt; Klassenname der Ausnahme als `code`; Ausfall gezählt |
| Z1 | Anmeldung: `consumerId` außerhalb des Musters, doppelt; `types` leer oder unbekannt; Adapter gebunden ohne Erklärung | je `EVENT_CONFIGURATION_INVALID`, die Initialisierung scheitert; Grenzwerte 1 und 64 Zeichen gelingen | Unit | je Verstoß: Prüfung entfällt |
| Z2 | Hülle | `type`, `tenantId`, `messageId`, Trace-Kontext und `body` byte-gleich wie in der Zeile; keine Urheber | Unit | `body` neu geschrieben; Urheber im Header |
| Z3 | zwei Verbraucher, einer nimmt an | der andere erhält die Zeile erneut; `sentAt` erst nach beiden | Unit | `sentAt` nach der ersten Annahme |
| Z4 | `RETRY`, Ausnahme, Abbruch | erneute Zustellung mit Backoff, ohne Höchstzahl; ein `java.lang.Error` erreicht den Aufrufer | Unit | nach einer Höchstzahl verworfen; `Error` verschluckt |
| Z5 | mehr offene Zeilen als eine Gruppe, älteste scheitert dauerhaft | die spätesten erreichen den annehmenden Verbraucher; danach beginnt der Umlauf bei der ältesten | Unit, Integration | immer nur die erste Gruppe |
| Z6 | kein Verbraucher des Typs | `sentAt` nach `handledAt`, vorher nicht | Unit | `sentAt` ohne `handledAt` |
| Z7 | `sentAt` gesetzt | Inhalt entfällt; die Zeile entfällt nach der Frist; keine erneute Zustellung | Integration | Inhalt bleibt |
| Z8 | gescheiterter Versuch | Zähler je Versuch mit `consumer`; ein `WARN` mit den fünf Feldern, ohne Inhalt und ohne Text der Ausnahme | Unit | Text der Ausnahme im Log |
| Z9 | vor `READY`, nach `shutdown`, mit Messaging-Adapter | kein Verbraucher gerufen, kein `sentAt`; die Verarbeitung der Instanzen dazu: I9 in slice-735 | Unit | Arbeit beginnt vor `READY` |
| Z10 | Merkmal besteht: vor dem Start; entsteht zwischen Lesen und Setzen | kein Verbraucher gerufen bzw. nichts gesetzt; ein `WARN` beim ersten Antreffen | Unit, Integration | Sperre ohne erneutes Lesen; Merkmal allein beim Start gelesen |
| Z11 | gesperrter Mandant, zwei Läufe; zwei Verbraucher haben die Zeile im ersten quittiert, `handledAt` fehlt weiter | je Verbraucher ein Aufruf: Solange `handledAt` fehlt, erhält ein Verbraucher, der eine Zeile quittiert hat, sie nicht bei jedem Lauf erneut | Unit | Quittung zählt erst mit `sentAt` |
| X1 | `E2E-041` | wie im Szenario, mit Neustart nach dem Commit vor der Zustellung und zweitem Aufbau mit Adapter; der Instanzteil allein: I10 in slice-735 | E2E | Worker nicht eingebunden |
| X2 | `E2E-044` | wie im Szenario | E2E | Umlauf endet nach der ersten Gruppe |
| X3 | `SEC-87` | beide Mandanten mit ihrer `tenantId`; weder Canary noch Pseudonym noch Urheber; der zweite Verbraucher erhält nichts | E2E | Typ des Verbrauchers nicht verglichen |
| X4 | `SEC-88` | jede Zeile bleibt mit Inhalt; Zähler und `WARN` je Versuch; `sentAt` nach der Annahme | E2E | Zeile nach mehreren Versuchen abgeschlossen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-492` Nr. 1 Anmeldung | Z1 |
| Nr. 2 Hülle | Z2, X3 |
| Nr. 3 a) wartende Instanzen | Ausnahme: [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md); dass Verbraucher sie nicht aufhalten: I4 |
| Nr. 3 b) Umlauf | Z5, X2 |
| Nr. 3 c), d) mindestens einmal, Backoff, kein Verwerfen | Z3, Z4, Z11 |
| Nr. 3 e) Signal | Verbraucher: Z8, X4; Verarbeitung, `SPEC-1009`: I14, X2 |
| Nr. 3 f) `sentAt` | Z3, Z6, Z7 |
| Nr. 3 g) gleiche Verbraucher in allen Instanzen | Ausnahme: Pflicht des Betreibers, steht in der Anwenderdokumentation |
| Nr. 4 Urheber, kein Prüfwert | Ausnahme: I1 in slice-735; die Hülle für Verbraucher trägt keine Urheber: Z2 |
| Nr. 5 gesperrter Mandant, Zustellung an Verbraucher | I5, Z11; Verarbeitung der Instanzen: I5 in slice-735 |
| Nr. 6 Lauf | Z9, X1 |
| Nr. 7 b), c) | Z10 |
| Nr. 7 a), d), e), Nr. 8 | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), weil sie einen Messaging-Adapter brauchen |
| Fälle zu `EVENT_DELIVERY` nach `SPEC-486` Nr. 5, aus [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) | Z4, I4, über die gemeinsame Behandlung aus slice-567; wer als Zweiter auf `main` geht, bindet den Worker an |
| [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md), Fitness Function, Zeile „E2E ohne Messaging-Adapter“ | X1, X2; `E2E-045` und `E2E-047` in [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md), Fitness Function, Zeilen „Security-Negativtests“: `SEC-87`, `SEC-88` | X3, X4 in `make e2e-embedded`; das Soll-Target der ADR ist nicht gebaut |
| [ADR-0006](../../adr/0006-transaktionale-outbox.md), Fitness Function, Zeile „Smoke der Basiskomposition“ | X1 (Neustart nach dem Commit) |
| DoD Verbraucher / Signal der Verarbeitung / Szenarien | I4, I5, Z1 bis Z11 / I14 / X1 bis X4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md)
liegt in `done/`, und
[slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) liegt in `done/` oder nicht in
`in-progress/`: Beide ändern den Worker.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das Nr. 7 a), d), e) und
Nr. 8 darauf aufsetzt, und bevor [slice-744](slice-744-nachrichten-eines-gesperrten-mandanten-ruhen-lassen.md) beginnt,
das den Zähler aus I14 mitbenutzt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Merkmal der Installation (Z10) geht mit seiner Tabelle in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Die geteilte Sperre auf das Merkmal passt in keine Stelle der Sperrreihenfolge
  aus `SPEC-386` Nr. 6; der Architect entscheidet.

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

- Bis [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) legt nichts das Merkmal an;
  Z10 stellt es im Test her. Der Fall belegt damit das Lesen, nicht das Anlegen — **Ausgang:** bei der Closure.
- Die Outbox-Zeilen vorhandener Bestände haben kein `sentAt`; der erste Lauf stellt sie alle zu. Es gibt kein Release,
  der Umlauf in Gruppen begrenzt die Last — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
die Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` (Festlegung und Szenario standen in der Spezifikation und in keinem
Plan).

Alle berührten Sub-Areas GF.
