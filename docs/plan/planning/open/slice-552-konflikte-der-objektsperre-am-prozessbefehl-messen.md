# Slice slice-552: Konflikte der Objektsperre am Prozessbefehl messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 d) · `SPEC-386` Nr. 6

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Risiko aus §6 von [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md), an dessen
Closure ohne beobachteten Wert *weiter offen*. Der fällige `APPLY_COMMAND` unter `ObjectChanged.v2` sperrt das
auslösende Objekt `EXCLUSIVE`, bevor er die Versionen liest; eine gleichzeitige Mutation desselben Objekts wartet oder
endet nach `SPEC-401` Nr. 4 d) mit `CONFLICT` und wird wiederholt.

**Ziel:** Eine Messung an PostgreSQL nennt, wie oft Prozessbefehl und Objektmutation am selben Objekt in einem
festgelegten Lastprofil in `CONFLICT` enden und wie viele Wiederholungen bis zur Wirkung nötig sind. Vor der Messung
entscheidet der Mensch, ob eine Grenze gelten soll:
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
nennt Neuberechnung und Provisionierung, keine Prozessbefehle. Ohne Grenze ist der Ausgang der Messwert im Bericht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Grenze der Konfliktrate ohne Entscheidung des Menschen — sie wäre eine Zusage über das Lastenheft hinaus und
  bräuchte einen Change Request.
- Änderung der Sperrfolge — `SPEC-386` Nr. 6 und
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 legen sie fest; eine Änderung
  wäre eine Folge-ADR.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entscheidung des Menschen:** Grenze der Konfliktrate am Prozessbefehl ja oder nein; bei ja ein Change Request
      zu [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung).
- [ ] **Messung:** Lastprofil (Zahl der Objekte, Mutationen je Sekunde, Anteil der Mutationen mit Prozessbefehl) in §3,
      Lauf an PostgreSQL, Bericht mit Zahl der `CONFLICT`, Wiederholungen bis zur Wirkung und Dauer bis zur Wirkung
      im 95. Perzentil.

### Abnahme- und Closure-Pflichten

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben oder „keine Beobachtung angefallen“ in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Datei-Tabelle entsteht vor `next → in-progress`, nach der Entscheidung aus Liefer-Punkt 1.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Mensch hat über die Grenze nach Liefer-Punkt 1 entschieden; die Antwort steht
in §3.

**Rückführungen:**

- `in-progress` → `open`: Die Entscheidung verlangt eine Grenze, und der Change Request ist nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Messbericht liegt vor, Review und `make gates` grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Messung auf dem geteilten Rechner läuft unter Fremdlast (`BEO-ALL/messung-unter-fremdlast`) — **Ausgang:** bei
  Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register.

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/messung-unter-fremdlast` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
