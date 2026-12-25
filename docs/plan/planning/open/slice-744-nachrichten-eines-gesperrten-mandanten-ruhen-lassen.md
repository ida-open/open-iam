# Slice slice-744: Nachrichten eines gesperrten Mandanten ruhen lassen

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
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) ·
[ADR-0227](../../adr/0227-nachrichten-eines-gesperrten-mandanten.md)

**Berührte Spec-Stellen:** `SPEC-301` Nr. 5 b) und Nr. 6 c) · `SPEC-462` Nr. 6 c) bis g) · `SPEC-486` Nr. 1 · `SPEC-446`
Nr. 1 und Nr. 5 · `SPEC-402` Nr. 3 c) · `SPEC-428` Nr. 3 h) · `SPEC-492` Nr. 3 e) · `SPEC-1009` · `SPEC-057`
(`SEC-92`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Mit Messaging-Adapter quittieren beide Rollen eine Nachricht eines gesperrten Mandanten. Nichts geht verloren,
nichts wirkt vor dem Aufheben der Sperre, und kein anderer Mandant wartet.

**Ist, geprüft am Code von `main` am 2026-12-25:**

- `processBrokerHandler` in `Basiskomposition.kt` prüft den Zustand des Mandanten nicht: In der Sperre werden Instanzen
  angelegt, vorgemerkt und abgebrochen. `CalculationBrokerRole` antwortet `RETRY`.
- Die Komposition bindet beide Rollen, sobald `calculationMessaging` gesetzt ist; die Rolle `process` ist nicht
  abwählbar.
- Dieses Repo hat keinen Messaging-Adapter: `blf-messaging-nats` und `blf-messaging-kafka` haben allein eine
  Build-Datei, und `calculationMessaging` ist ohne Angabe leer. Gesetzt wird es nur in Tests. Eine Anwendung mit eigenem
  Adapter träfe die Lücke heute.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `MSG-E2E-011` am echten Broker und kein verteilter Lauf zu `SEC-92` —
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) baut die Adapter.
- Kein Ruhen ohne Messaging-Adapter —
  [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) (Instanzen) und
  [slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) (Verbraucher).
- Kein Schritt für vorhandene Entwicklungsdatenbanken — sie werden neu angelegt; ein Release gibt es nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Empfang:** Beide Rollen quittieren im gesperrten Mandanten nach dem Commit; Aufträge ruhen, Ereignisse für
      Prozesse stehen als ruhende Ereignisse fest (B1, B2, B3, B8).
- [ ] **Nach dem Aufheben:** `PROCESS_RESTING_EVENT` verarbeitet jedes ruhende Ereignis genau einmal, auch nach der
      Frist; ein scheiterndes hält keines auf und wird gezählt (B4, B5, B6, B9, B10, B11, B12).
- [ ] **Löschlauf:** Mit dem Mandanten entfallen ruhende Ereignisse und Aufträge (B7).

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
- [ ] Die Anwenderdokumentation nennt, was mit Nachrichten eines gesperrten Mandanten geschieht und wie ein dauerhaft
      scheiterndes Ereignis auffällt.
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
| `blf/ports/blf-api/src/main/` (`Work.kt`), `tools/repo/ports/signaturstand.txt` | update | Arbeit `PROCESS_RESTING_EVENT`; Signaturstand mit `make port-signaturen-schreiben` |
| `blf/core/blf-process/src/main/` (`ProcessKernel.kt`, `ProcessWorker.kt`) | update | Festhalten, Verarbeiten, Aufruf vor `PROCESS_STEP` und `PROCESS_WAKE` |
| `blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml` | update | Tabelle `blf_process_resting_event` mit Index `occurred_at` |
| `blf/core/blf-engine/src/main/` (`CalculationBrokerRole.kt`) | update | Aufträge anlegen statt `RETRY`; ohne Wirkung ab `erasureStartedAt` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | `processBrokerHandler` liest den Zustand unter geteilter Sperre; Arbeit gebunden |
| `blf/testing/blf-testing/src/` (`BackgroundWorkScenarios.kt`, `MemoryBackgroundWork.kt`, `CalculationBrokerRoleTest.kt`, neue Fälle) | update / neu | neue Arbeit im Vertrag; „im gesperrten Mandanten bleibt die Neuberechnung offen“ erwartet danach B1 |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Neutrales Schema und DDL mit `make integration-ddl-schreiben-blf-persistence-postgresql`; B3, B4, B7, B8 |
| `referenzanwendung/src/test/` (`ReferenzschemaTest.kt`), `referenzanwendung/src/durchstich/` | update | Tabelle im Sollbestand; B12 mit dem Broker-Double |
| `docs/user/betrieb-messaging.md`, `docs/user/mandanten-verwalten.md`, `docs/user/auftraege-und-warteschlangen.md` | update | Wirkung der Sperre auf Nachrichten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Vorbild:** `EventProcessing.kt` in `blf-engine` hat Sperrfolge (Rechtezähler geteilt, dann Mandantensatz geteilt),
Wiederholung mit Backoff und das Weiterlaufen der übrigen Zeilen schon gebaut. Die neue Arbeit folgt derselben Form und
zählt über denselben Zähler, den [slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) dort
einführt.

**Zustandsraum:** Rolle × Mandant (aktiv, gesperrt, vorgemerkt, Löschlauf begonnen) × Zustellung (erste, erneute) ×
Frist beim Aufheben (offen, abgelaufen).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | `recalculation`, Mandant gesperrt bzw. vorgemerkt | `ACKNOWLEDGE`; Aufträge angelegt, keiner übernommen, kein Wert geändert; nach dem Aufheben je Auftrag eine Berechnung | Unit | `RETRY`; Quittung ohne Aufträge |
| B2 | `process`, ebenso; daneben wartende Instanz, passende Definition und festgelegter Abbruch | `ACKNOWLEDGE`; ein ruhendes Ereignis; keine neue, geänderte oder abgebrochene Instanz, kein Audit, kein `ExpectedEvent` | Unit | Zustand nicht geprüft |
| B3 | dieselbe Nachricht zweimal in der Sperre; Abbruch vor dem Commit | ein Eintrag; nach dem Abbruch keine Quittung und kein Eintrag | Unit, Integration | Eintrag in eigener Transaktion; Eintrag ohne Prüfung auf Vorhandensein eingefügt |
| B4 | `RESUME` bzw. `CANCEL_DELETION`; zwei Worker zugleich; `SUSPEND` zwischen Auswahl und Verarbeitung | jedes Ereignis wirkt genau einmal, Eintrag entfernt, Urheber aus dem Eintrag; bei erneutem `SUSPEND`: Eintrag bleibt, Instanz unverändert | Unit, Integration | Entfernen in eigener Transaktion; Eintrag nach der Sperre nicht erneut gelesen; Zustand allein bei der Auswahl geprüft |
| B5 | Aufheben nach Ablauf der Frist, Zeile der Outbox entfernt | das Ereignis wirkt | Unit | Frist bei der Verarbeitung erneut geprüft |
| B6 | (a) vor der Sperre verarbeitet, in der Sperre erneut zugestellt; (b) nach dem Aufheben erneut zugestellt und verarbeitet, bevor das ruhende an der Reihe war | (a) kein ruhendes Ereignis; (b) eine Wirkung, und das ruhende ist mit derselben Transaktion entfernt | Unit | (a) vorhandener `ExpectedEvent` beim Empfang nicht beachtet; (b) ruhendes nicht mit entfernt |
| B7 | Löschlauf mit ruhenden Ereignissen; Nachricht nach `erasureStartedAt`, Zeile der Outbox noch da | kein ruhendes Ereignis und kein Auftrag bleibt; `ACKNOWLEDGE` ohne Wirkung | Unit, Integration | Tabelle nicht im Löschlauf; `erasureStartedAt` nicht geprüft |
| B8 | Empfang und `SUSPEND` bzw. `RESUME` zugleich, über eine Barriere gesteuert: Die erste Seite hält nach ihrer Sperre an, bis die Datenbank die zweite als wartend ausweist oder diese ihre Sperre erhalten hat; mit Zeitgrenze | der Empfang sieht genau einen Zustand; keine Verklemmung, kein liegen gebliebenes Ereignis | Integration | Mandantensatz ohne Sperre gelesen |
| B9 | ein ruhendes Ereignis scheitert dauerhaft, Gruppengröße 1; zweiter Mandant | es bleibt und wird nach dem Backoff erneut versucht; spätere und der zweite Mandant laufen im selben Aufruf bzw. den folgenden weiter; je Versuch plus 1 in `blf.events.processing.failed` und eine Warnung | Unit | Ausnahme beendet den Lauf; immer nur die erste Gruppe; gescheiterte Verarbeitung nicht gezählt |
| B10 | Definition, deren Wirkbeginn nach `occurredAt` liegt | keine Instanz (SPEC-005 Nr. 6) | Unit | `occurredAt` durch den Zeitpunkt der Verarbeitung ersetzt |
| B11 | ruhendes auslösendes Ereignis; nach `RESUME` wird das erwartete Ereignis derselben Korrelation neu zugestellt und zuerst verarbeitet; danach das ruhende | eine Instanz, der Warteschritt ist erfüllt | Unit | `ExpectedEvent` bei der Zustellung nach dem Aufheben nicht festgehalten |
| B12 | `SEC-92`: Ereignisse ohne wartende Definition, mehrfach, um die Frist und in der Sperre; dazu ein ruhendes über die Frist hinaus, dessen erste Verarbeitung nach `RESUME` scheitert | je `eventId` ein Eintrag allein mit den Feldern von `ExpectedEvent` bzw. `RestingEvent`; der abgelaufene wird entfernt, der ruhende erst nach der Verarbeitung | E2E (`make e2e-embedded`, Broker-Double) | Eintrag trägt ein weiteres Feld; Ablauf entfernt auch ruhende |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-301` Nr. 6 c): Quittieren, Aufträge und Ereignisse ruhen | B1, B2 |
| `SPEC-462` Nr. 6 g): Festhalten, Felder, je `eventId` einmal | B2, B3, B12 |
| Nr. 6 g): Verarbeiten nach dem Aufheben, Zustand und Eintrag erneut gelesen | B4 |
| Nr. 6 g): vorhandener `ExpectedEvent`; ruhendes derselben `eventId` | B6 |
| Nr. 6 g), `SPEC-402` Nr. 3 c): Frist allein beim Empfang | B5 |
| Nr. 6 g), `SPEC-492` Nr. 3 e), `SPEC-1009`: Wiederholung, Zähler, Logeintrag | B9 |
| Nr. 6 g): Reihenfolge nicht zugesagt | Ausnahme: beschreibt eine Hinnahme |
| `SPEC-462` Nr. 6 c) bis f): `ExpectedEvent` und Wirkbeginn | B10, B11, B12 |
| `SPEC-486` Nr. 1: Arbeit, Geltungsraum, Gruppen | B4, B9; Vertrag `BGW-SC` |
| `SPEC-301` Nr. 5 b), `SPEC-446` Nr. 5: Löschumfang und Tabelle | B7; Sollbestand in `ReferenzschemaTest` |
| `SPEC-428` Nr. 3 h): Wiederaufnahme nach dem Start | B4, mit Neustart vor der Verarbeitung |
| `SEC-92` | B12; verteilter Lauf: Ausnahme, [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [ADR-0227](../../adr/0227-nachrichten-eines-gesperrten-mandanten.md), Fitness Function | `RETRY` B1, B2; Zustand B2, B4; Transaktionen B3; Frist B5; `ExpectedEvent` B6; Zähler B9; Löschlauf B7; `SEC-92` B12; `MSG-E2E-011`: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Empfang / Nach dem Aufheben / Löschlauf | B1, B2, B3, B8 / B4 bis B6, B9 bis B12 / B7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md)
(Zähler) und [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) liegen in `done/`;
[slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) ist es schon.
slice-296 ändert ebenfalls `ProcessKernel.kt`. Das Planreview liegt unter `docs/reviews/` und ist eingearbeitet, und der
Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt: Dort entsteht der erste
Messaging-Adapter dieses Repos, und die Rolle `process` ist mit ihm immer gebunden.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Löschlauf (B7) geht mit seinem Teil der Persistenz in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Festhalten oder Verarbeiten passt in keine Stelle der Sperrreihenfolge aus
  `SPEC-386` Nr. 6; der Architect entscheidet.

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

- **Eigener Adapter einer Anwendung:** Wer vor diesem Slice einen eigenen Messaging-Adapter bindet, hat die Lücke. Es
  gibt noch kein Release. — **Ausgang:** bei der Closure.
- **B8 braucht eine Barriere mit Zeitgrenze an PostgreSQL:** Sie wartet, bis die Datenbank die zweite Seite als wartend
  ausweist, nicht auf eine feste Zeit. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-process`,
`blf-engine`, die Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
