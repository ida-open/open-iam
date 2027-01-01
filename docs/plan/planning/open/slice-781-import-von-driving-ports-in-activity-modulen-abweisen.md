# Slice slice-781: Module mit Activities ohne Driving Ports prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Slice liegt vor dem
ersten Release in `done/`; `wave-004-kern` schließt ohne ihn, und er wartet nicht auf deren Closure.

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) (Ende des Kontexts)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 d) · `SPEC-299` Nr. 2 g) · `SPEC-082` (`ARCH-NEG-19`) · `SPEC-057`
(`SEC-57`) — gelesen, nicht geändert.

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

**Ziel:** Eine Anwendung weist mit einem Unit-Test nach, dass kein Modul ihrer Activities einen Driving Port nennt, und
`make architecture-check` hält die Hauptquellen dieses Repos frei von Activities.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-776-plan-review.md), F-2): aus
[slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md). Erst mit
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) gibt es `ProcessActivity` und ein Modul mit einer
Activity.

**Ist:** `SPEC-082` sagt, dass `architecture-check` `ARCH-NEG-19` nicht abweist; das Review hält die Regel. Zur Laufzeit
sperrt [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md)
jede ändernde Operation, unabhängig von
dieser Regel.

**Festgelegt** (Architect, 2026-12-25): Das Modul einer Activity ist der Ort, aus dem die Klasse der registrierten
Activity geladen ist, ein Klassenverzeichnis oder ein JAR. Das Testkit bietet einen Prüfaufruf für den Unit-Test der
Anwendung; er liest jede Klasse an diesem Ort und meldet jede, die einen Driving Port nennt, auch einen lesenden. In
diesem Repository enthält kein Hauptquellsatz eine Activity.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Sperre zur Laufzeit — [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md).
- Keine Ausführung einer Activity — [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md).
- Keine Erkennung eines Hilfsmoduls, das die Activity ruft und selbst einen Port nennt, und keines erst zur Laufzeit
  gebildeten Namens — hingenommene Grenze; die Sperre zur Laufzeit wirkt auch dort.
- Keine Erkennung eines Aufrufs über REST oder aus einem anderen Prozess — `SPEC-401` Nr. 3 d) nimmt diese Grenze hin.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Testkit:** Einstieg in `blf-testing` und Ergänzung in `open-iam-testing`. T1 bis T6 sind belegt, ihre Mutationen
      rot.
- [ ] **Repo:** Regel und Beispiel zu `ARCH-NEG-19`. T7 ist belegt.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| neue Klasse in `blf-testing`, Ergänzung in `open-iam-testing` | neu | Einstieg, Liste der Ports als Klassenreferenzen, Lesen der Klassendateien ohne neue Abhängigkeit |
| `.a-check.yml`, `tools/repo/architecture-fixtures.sh`, Beispiele unter `tools/repo/architecture/`, `harness/sensors/architecture-check.md` | update | `ARCH-NEG-19` |
| Vollständigkeitsfall in `referenzanwendung/src/test/` | update | Beide Listen zusammen gleichen den Driving Ports, die G6 aus [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) einordnet (`DrivingPorts`, gehalten von `DrivingPortInventoryTest`) |
| `docs/user/komposition.md`, `docs/user/autorisierung-einrichten.md` | update | eigenes Modul für Activities, Aufruf der Prüfung, Grenzen; dazu: „Enthält das Modul Kotlin und Java, legt Gradle beide getrennt ab: Übergeben Sie dann auch das zweite Klassenverzeichnis, oder prüfen Sie das gebaute JAR. Sonst bleibt eine Verletzung dort unbemerkt.“ |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `stempel/` | update | Matrix, Beschreibung der Regel, Stempel aus den Läufen |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | Modul mit Activity ohne Driving Port, als Verzeichnis und als JAR | kein Befund | Unit | jede Klasse gilt als Befund |
| T2 | Port genannt in der Activity, in einer anderen Klasse desselben Orts, allein als Parametertyp, allein als Feldtyp, allein als Typargument eines Felds, je Verzeichnis und JAR | je ein Befund mit Ort, Klasse und Port | Unit | allein die Klasse der Activity gelesen; allein Aufrufe gelesen; Signatur nicht gelesen |
| T3 | Port aus `open-iam-api` | Befund über `open-iam-testing`; `blf-testing` allein meldet keinen | Unit | Ergänzung fehlt |
| T4 | leere Liste; Activity ohne lesbaren Ort; Ort ohne Klasse | Fehler des Aufrufs | Unit | leere Menge besteht |
| T5 | zwei Activities aus zwei Orten, eine verletzt; Verletzung allein am zusätzlich genannten Ort; Activity in Kotlin, Port allein in einer Java-Klasse desselben Moduls, je mit zweitem Verzeichnis und als JAR | je genau ein Befund | Unit | allein der erste Ort gelesen; zusätzlicher Ort übergangen |
| T6 | ein Driving Port kommt hinzu, ohne in einer Liste zu stehen | Fall wird rot | Unit, `referenzanwendung` | Port aus der Liste entfernt |
| T7 | Klasse in `open-iam-access` setzt `ProcessActivity` um, Kotlin mit Alias und Java; Gegenprobe im Kommentar | Befund; ohne Befund | `make architecture-fixtures` | Regel entfällt; Modul in die erlaubten Orte aufgenommen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 3 d): Kein Modul einer Activity nennt einen Driving Port; Modul ist der Ort der Klasse | T1, T2 |
| `SPEC-401` Nr. 3 d), übrige Sätze | Ausnahme: [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) |
| `SPEC-299` Nr. 2 g): jede Klasse am Ort jeder Activity, weitere Orte; Meldung mit Ort, Klasse und Port | T2, T5 |
| `SPEC-299` Nr. 2 g): Ports je Testkit | T3, T6; Ports aus `blf-provisioning-api`: Ausnahme, [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); mit den Driving Ports dort wird T6 rot, bis sie in der Liste stehen. Das Port-Modul aus [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) führt allein einen Driven Port |
| `SPEC-299` Nr. 2 g): Fehler des Aufrufs | T4 |
| `SPEC-299` Nr. 2 g): Grenze | Ausnahme: hingenommen (§1); Anwenderdokumentation |
| `SPEC-082`, `ARCH-NEG-19` | T1 bis T5 für Anwendungen; T7 für dieses Repository |
| `SEC-57`, Teil zum Modul einer Activity | T2, T7 |
| [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md), Fitness Function, Zeile zu `ARCH-NEG-19` | T7 (a-check); T1 bis T6 (Testkit) |
| DoD Testkit / Repo | T1 bis T6 / T7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `SPEC-401` Nr. 3 d), `SPEC-299` Nr. 2 g), `SPEC-082` und `SEC-57` nennen auf `main`
das Modul einer Activity, den Einstieg des Testkits und `ARCH-NEG-19` in dieser Form. Erfüllt am 2026-12-25.

**Start** (`next` → `in-progress`): [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) und
[slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md)
liegen in `done/`. Kein Slice in
`in-progress/` ändert `.a-check.yml` (Ort: die Pläne in `in-progress/`). Das
[Planreview](../../../reviews/2026-12-25-slice-781-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor das erste Release erscheint; `SEC-57` ist erst damit ganz
belegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Testkit (T1 bis T6) geht als eigener Slice danach.
- `in-progress` → `open` (blockiert): a-check drückt T7 mit dem Mittel zu `ARCH-NEG-20` nicht aus. Geprüft ist das nur
  durch Lesen der Konfiguration.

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

- Bis zu diesem Slice hält allein das Review den Import fern; ein lesender Port bliebe auch zur Laufzeit erreichbar. —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Architekturregeln und
das Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
