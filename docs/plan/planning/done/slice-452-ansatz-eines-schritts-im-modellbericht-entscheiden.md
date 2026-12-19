# Slice slice-452: Ansatz eines Schritts im Modellbericht entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode wie die übrigen Träger der Welle (etwa
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (4), der Satz zum Typ am Beginn des Wegs und zu den Schritten davor.

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von
[slice-433](../done/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md); Review F-2,
Ausnahme 2 in §3 des Plans). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Ansatz eines Schritts eines Wegs (`path[i].relation` einer Regel) liest nach `SPEC-387` Nr. 9 b) (4)
den Typ am Beginn, die Schritte davor und `direction` des eigenen Schritts (slice-558 §3, F42); Code und Fälle folgen.
Die Stelle ist beim Review (F-2) und in der Verifikation von slice-433 aufgefallen: Kein offener Slice trägt `SPEC-387`
Nr. 9 b) (4); der Plan von slice-433 führte sie als Abweichung ohne Träger und ließ die Closure den Slice anlegen.

**Die Abweichung:** Der Code liest für den Ansatz eines Schritts den ganzen eigenen Schritt (`ModelRelations.path`,
`step.checked`): `direction`, `repeat` und jedes unbekannte Feld desselben Schritts. (4) nennt für den Ansatz allein
den Typ am Beginn des Wegs und die Schritte davor; für `direction`, `repeat` und unbekannte Felder des eigenen Schritts
nennt (4) bei Aufnahme nichts.

**Festgelegt** (slice-558 §3, F42, 2026-12-18) in `SPEC-387` Nr. 9 b) (4): Der Ansatz liest den Typ am Beginn, die
Schritte davor und `direction` des eigenen Schritts (die Richtung bestimmt, ob Quelle oder Ziel der Relation der
Anfang ist), nicht `repeat` und kein anderes Feld; ohne Wert von `direction` entfällt er. Der Code liest zu viel und
ändert sich: `repeat` und unbekannte Felder des eigenen Schritts lesen den Ansatz nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle für Nachbarfelder anderer Einträge oder Felder — die belegt
  [slice-433](../done/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md); der Schritt
  selbst ist dort Ausnahme 2, die Schritte dahinter sind dort Nachbarn und bleiben es.
- Keine Änderung der Reihenfolge der Prüfungen nach Nr. 10 c) — sie hängt nicht am Ansatz.
- Keine Änderung an Lastenheft und Spezifikation — `SPEC-387` Nr. 9 b) (4) ist festgelegt; ein Widerspruch zum
  Lastenheft wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Angleichung: Hauptcode (`ModelRelations`) und Fälle stimmen mit `SPEC-387` Nr. 9 b) (4) überein; je Feld des
      eigenen Schritts (`direction`, `repeat`, unbekanntes Feld) belegt ein Fall, ob der Ansatz es liest: ein Fall mit
      Wert am Ansatz und Verstoß am Feld; jede Mutation „der Ansatz hängt vom Feld ab“ bzw. „der Ansatz hängt nicht vom
      Feld ab“ wird in einem eigenen Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4)) | gelesen | festgelegt in slice-558 (F42) |
| `blf/core/blf-policy/src/main/` (`ModelRelations`, `ModelPackageReader`) | update | der Ansatz liest `direction`, nicht den ganzen Schritt |
| `blf/core/blf-policy/src/test/` (`ModelRuleReadingTest`, `ModelReadings`, `ModelNeighbors`) | update | Fälle für `direction`, `repeat` und ein unbekanntes Feld des eigenen Schritts; in `ModelNeighbors` der Nachbar im selben Schritt |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 nennt je Feld des eigenen Schritts Fall und Mutation nach `SPEC-387` Nr. 9 b) (4).
- **Planänderung 2026-12-19** (Planner): Die Festlegung aus slice-558 (F42) ist eingearbeitet; die Lesarten bei
  Aufnahme entfallen.
- Die Fälle gehören in die Zellen R16 und R19 der Matrix von slice-433 (Weg einer Regel); der Schritt dahinter bleibt
  Nachbar.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-433 ist auf `main` gemergt; kein Slice in `in-progress/` ändert
`blf-policy` (Ort: die
Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Angleichung zieht eine Änderung weiterer Lese-Regeln nach sich; dann trennt
  der Planner sie ab.
- `in-progress` → `open` (blockiert): `SPEC-387` Nr. 9 b) (4) widerspricht einer Zusage des Lastenhefts (Change
  Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Hauptcode und Fälle entsprechen `SPEC-387` Nr. 9 b) (4), `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `SPEC-387` Nr. 9 b) (4) ändert den Code von `ModelRelations`; dann ändern sich die Stempel der Einheit
  `blf-policy` und jeder Einheit, die sie im Klassenpfad nennt.
  — **Ausgang:** entfallen: dieser Slice liefert nichts; das Risiko steht in §6 von
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).
- Die Angleichung berührt die Reihenfolge der Verstöße eines Schritts nach Nr. 10 c); dann prüft der Slice die
  Erwartung der Fälle von slice-433 an R16 und R19 gegen die neue Ordnung.
  — **Ausgang:** entfallen: dieser Slice liefert nichts; das Risiko steht in §6 von
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).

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

- **Gegenstand:** übernommen von
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md)
  — Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
  [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): beide ändern
  `ModelRelations`, den Weg einer Regel, zusammen sieben Dateien in `blf-policy`. Abweichung und Festlegung bleiben in
  §1 dieses Plans, auf den slice-377 zeigt; Gegenstand, §3 und DoD stehen dort. Dieser Slice hat nichts geliefert, die
  Liefer-Punkte der DoD bleiben leer.
- **Was ging anders als geplant:** Der Slice hatte einen Liefer-Punkt; allein trüge er den vollen Prozess für eine
  Datei des Hauptcodes, die slice-377 ohnehin ändert.
- **Steering-Loop-Eintrag:** Ein Schnitt ohne eigene Zusage und mit kleinem Diff geht in einen verwandten Slice
  derselben Welle — gezählt, nicht verkörpert; die Regel steht schon in `.claude/agents/planner.md` · seit slice-326.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen; die Zusammenlegung folgt dem
  freigegebenen Einordnungsbericht, kein Befund.
- **Folge-Slices:** keine.
- **Risiken aus §6:** jedes mit Ausgang *entfallen* in §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
`blf-policy` (Hauptcode und Tests), Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/spec-luecke-ohne-traeger` — die Klasse dieses Slice (Träger der Lücke aus slice-433);
`BEO-ALL/tragende-stelle-ohne-fall` — die festgelegte Stelle braucht je Feld einen Fall, der unter der Mutation rot
wird.

Alle berührten Sub-Areas GF.
