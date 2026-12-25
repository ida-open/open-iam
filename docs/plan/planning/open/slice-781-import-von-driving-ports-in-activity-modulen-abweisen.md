# Slice slice-781: Import von Driving Ports in Activity-Modulen abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) (Ende des Kontexts)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 d) · `SPEC-082` (`ARCH-NEG-19`) · `SPEC-057` (`SEC-57`) — `SPEC-082` ändert
sich mit der Festlegung (§4).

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

**Ziel:** Importiert ein Modul, das eine Activity enthält, einen Driving Port, weist die Architekturprüfung es ab, in
diesem Repository und mit dem Testkit auch in Anwendungen.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-776-plan-review.md), F-2): aus
[slice-776](slice-776-driving-ports-im-kontext-einer-activity-sperren.md). Erst mit
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) gibt es `ProcessActivity` und ein Modul mit einer
Activity.

**Ist:** `SPEC-082` sagt, dass `architecture-check` `ARCH-NEG-19` nicht abweist; das Review hält die Regel. Zur Laufzeit
sperrt [slice-776](slice-776-driving-ports-im-kontext-einer-activity-sperren.md) jede ändernde Operation, unabhängig von
dieser Regel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Sperre zur Laufzeit — [slice-776](slice-776-driving-ports-im-kontext-einer-activity-sperren.md).
- Keine Erkennung eines Aufrufs über REST oder aus einem anderen Prozess — `SPEC-401` Nr. 3 d) nimmt diese Grenze hin.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Regel:** `make architecture-check` weist den Import ab; das Beispiel `ARCH-NEG-19` ist in `make
      architecture-fixtures` rot (G5).
- [ ] **Testkit:** Eine Anwendung kann dieselbe Regel an ihren Modulen prüfen (T1).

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
| `.a-check.yml`, `tools/repo/architecture/` mit Beispiel | update / neu | Regel und rotes Beispiel zu `ARCH-NEG-19` |
| Testkit für Anwendungen (Ort: Festlegung folgt, §4) | neu | dieselbe Regel für Module einer Anwendung |
| `spec/specification.md`, `SPEC-082` | update, vor dem Bau durch den Architect | Satz, dass `architecture-check` `-19` nicht abweist, entfällt |
| `harness/README.md` §Sensors, `harness/sensors/architecture-check.md` | update | Beschreibung der Regel |
| `docs/user/eigenen-adapter-schreiben.md` | update | Prüfung in der eigenen Anwendung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G5 | Modul einer Activity importiert einen Driving Port; Gegenprobe: dasselbe Modul ohne den Import; ein Modul ohne Activity mit dem Import | Befund `ARCH-NEG-19`; keiner; keiner. Woran das Modul erkannt wird: Festlegung folgt (§4) | `make architecture-fixtures` | Regel entfällt; Regel trifft jedes Modul |
| T1 | Anwendung mit Activity, die einen Driving Port importiert; Gegenprobe ohne Import | Prüfung aus dem Testkit scheitert und nennt die Stelle; Gegenprobe gelingt. Form: Festlegung folgt (§4) | Unit | Festlegung folgt (§4) |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 3 d): kein Import eines Driving Ports; Regel aus dem Testkit für Anwendungen | G5; T1 |
| `SPEC-401` Nr. 3 d), übrige Sätze | Ausnahme: [slice-776](slice-776-driving-ports-im-kontext-einer-activity-sperren.md) |
| `SEC-57`, Teil Import | G5 |
| [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md), Fitness Function, Zeile zu `ARCH-NEG-19` | G5 |
| DoD Regel / Testkit | G5 / T1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Architect hat festgelegt, woran ein Modul einer Activity zu erkennen ist und in
welcher Form das Testkit die Regel für Anwendungen liefert; `SPEC-082` ist auf `main` angepasst, und §3 führt G5 und T1
ohne „Festlegung folgt“.

**Start** (`next` → `in-progress`): [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) liegt in
`done/`. Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau
eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt; `SEC-57` ist erst damit ganz
belegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Regel im Testkit (T1) geht als eigener Slice danach.
- `in-progress` → `open` (blockiert): a-check kann das Merkmal nicht ausdrücken; der Architect entscheidet.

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
