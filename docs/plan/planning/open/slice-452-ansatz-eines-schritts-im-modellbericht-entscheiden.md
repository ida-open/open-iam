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
[slice-446](slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (4), der Satz zum Typ am Beginn des Wegs und zu den Schritten davor.

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von
[slice-433](../in-progress/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md); Review F-2,
Ausnahme 2 in §3 des Plans). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für den Ansatz eines Schritts eines Wegs (`path[i].relation` einer Regel) steht danach eine Entscheidung
des Architects, welche Felder desselben Schritts er liest. Die Stelle ist beim Review (F-2) und in der Verifikation von
slice-433 aufgefallen: Kein offener Slice trägt `SPEC-387` Nr. 9 b) (4); der Plan von slice-433 führte sie als
Abweichung ohne Träger und ließ die Closure den Slice anlegen.

**Die Abweichung:** Der Code liest für den Ansatz eines Schritts den ganzen eigenen Schritt (`ModelRelations.path`,
`step.checked`): `direction`, `repeat` und jedes unbekannte Feld desselben Schritts. (4) nennt für den Ansatz allein
den Typ am Beginn des Wegs und die Schritte davor; für `direction`, `repeat` und unbekannte Felder des eigenen Schritts
nennt (4) nichts. Der Satz „jede andere liest allein das Feld, an dem sie steht“ trägt die Lesart nicht.

- Lesart A: Der Ansatz liest nur den Typ am Beginn und die Schritte davor, wie (4) sagt. Der Code liest zu viel; die
  Entscheidung verlangt eine Änderung von `ModelRelations` (Hauptcode) und je Feld des eigenen Schritts einen Fall, in
  dem der Ansatz einen Wert trägt, während `direction`, `repeat` oder ein unbekanntes Feld daneben einen Verstoß hat.
- Lesart B: Der Ansatz liest auch `direction` des eigenen Schritts, weil er an ihr hängt (die Richtung bestimmt, ob
  Quelle oder Ziel der Relation der Anfang ist), ohne `repeat` und ohne unbekannte Felder. (4) nennt `direction` dann
  als Leser; `repeat` und unbekannte Felder des eigenen Schritts lesen den Ansatz nicht, und der Code ändert sich dafür.
- Beide Lesarten sind Fragen an den Architect; dieser Plan entscheidet keine. Eine dritte Antwort (Lesart C: der Code
  bleibt und (4) nennt „den ganzen eigenen Schritt“) ist ebenfalls Sache des Architects.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — Sache des Architects.
- Keine Fälle für Nachbarfelder anderer Einträge oder Felder — die belegt
  [slice-433](../in-progress/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md); der Schritt
  selbst ist dort Ausnahme 2, die Schritte dahinter sind dort Nachbarn und bleiben es.
- Keine Änderung der Reihenfolge der Prüfungen nach Nr. 10 c) — sie hängt nicht an der Lesart.
- Keine Änderung des Lastenhefts — keine Lesart steht dort; ein Widerspruch wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung: Der Architect legt eine der Lesarten fest; die Festlegung steht in `spec/specification.md`
      (`SPEC-387` Nr. 9 b) (4)), ohne ADR und Slice im Text.
- [ ] Angleichung: Hauptcode (`ModelRelations`) und Fälle stimmen mit der Entscheidung überein; je Feld des eigenen
      Schritts (`direction`, `repeat`, unbekanntes Feld) belegt ein Fall, ob der Ansatz es liest: ein Fall mit Wert am
      Ansatz und Verstoß am Feld; jede Mutation „der Ansatz hängt vom Feld ab“ bzw. „der Ansatz hängt nicht vom Feld
      ab“ wird in einem eigenen Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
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
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4), Historie) | update | je Lesart: die Felder des eigenen Schritts, die der Ansatz liest |
| `blf/core/blf-policy/src/main/` (`ModelRelations`, `ModelPackageReader`) | update (bedingt) | nur wo die Entscheidung das Ist ändert (Lesart A oder B) |
| `blf/core/blf-policy/src/test/` (`ModelRuleReadingTest`, `ModelReadings`, `ModelNeighbors`) | update | Fälle für `direction`, `repeat` und ein unbekanntes Feld des eigenen Schritts; in `ModelNeighbors` der Nachbar im selben Schritt |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: der Architect entscheidet; der Plan wird um die Lesart fortgeschrieben (Fälle und Mutationen je Feld).
- Die Fälle gehören in die Zellen R16 und R19 der Matrix von slice-433 (Weg einer Regel); der Schritt dahinter bleibt
  Nachbar.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat eine Lesart zu `SPEC-387` Nr. 9 b) (4) für den Ansatz eines
Schritts festgelegt, und slice-433 ist auf `main` gemergt; kein Slice in `in-progress/` ändert `blf-policy` (Ort: die
Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Entscheidung zieht eine Änderung weiterer Lese-Regeln nach sich; dann trennt
  der Planner sie ab.
- `in-progress` → `open` (blockiert): Eine Lesart verlangt eine Änderung des Lastenhefts (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Lesart des Architects steht in der Spezifikation, Hauptcode und Fälle entsprechen ihr, `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Lesart A oder B ändert den Code von `ModelRelations`; dann ändern sich die Stempel der Einheit `blf-policy` und
  jeder Einheit, die sie im Klassenpfad nennt.
- Die Entscheidung berührt die Reihenfolge der Verstöße eines Schritts nach Nr. 10 c); dann prüft der Slice die
  Erwartung der Fälle von slice-433 an R16 und R19 gegen die neue Ordnung.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, `blf-policy` (bedingt Hauptcode), Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/spec-luecke-ohne-traeger` — die Klasse dieses Slice (Träger der Lücke aus slice-433);
`BEO-ALL/tragende-stelle-ohne-fall` — jede Lesart braucht je Feld einen Fall, der unter der Mutation rot wird.

Alle berührten Sub-Areas GF.
