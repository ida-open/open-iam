# Slice slice-097: Obergrenze der Fehlerrate der Lastmessung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) (Scope).

**Berührte Spec-Stellen:** `SPEC-203` Nr. 1

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-097`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ob das Leistungs-Gate eine Obergrenze der Fehlerrate kennt, steht in `SPEC-203` Nr. 1: Heute besteht ein
Lauf, in dem jede Anfrage schnell scheitert, weil Fehler mit ihrer Dauer in die Perzentile zählen und die Fehlerrate
nur im Bericht steht. [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) nennt weder eine Grenze
noch schließt es sie aus. Eine Grenze wäre eine Zusage über das Lastenheft hinaus; die Entscheidung dazu trifft der
Mensch.

Befunde: Verifikation `slice-017` V-10 (M-9 des Reviews zu `slice-017`; Bericht im Archiv von `wave-009-spec-review`).
Ausgang in zwei Teilen: (a) `SPEC-203` Nr. 1 hält den Ist-Zustand fest — die Fehlerrate hat keinen Zielwert, ein Lauf
mit überwiegend schnell scheiternden Anfragen besteht, solange beide p95 unter dem Zielwert liegen — und der Pflichtfall
`PERF-GATE-05` belegt es; das folgt aus [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) (Fehler
zählen mit ihrer Dauer, das Ergebnisprotokoll nennt die Fehlerrate) und sagt nichts darüber hinaus zu. (b) Ob eine
Grenze gelten soll, ist eine Zusage über das Lastenheft hinaus und liegt beim Menschen (§6), getragen von einem
Lastenheft-Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Grenze der Fehlerrate ohne die Entscheidung des Menschen — die Spezifikation präzisiert das Lastenheft, sie
  erweitert es nie; wer eine Grenze will, braucht eine Änderung von
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) als Change Request mit Version-Bump.
- Der Rechtezähler im Bericht der Lastmessung — Gegenstand von `slice-070`, der dieselbe Nr. 1 ändert; dieser Slice
  läuft nach ihm (§4).
- Der Bau des Leistungs-Gates oder der Messung — kommt mit `wave-008-release`; hier ändert sich allein die
  Spezifikation.

## 2. Definition of Done

- [x] `SPEC-203` Nr. 1 nennt: Die Fehlerrate hat keinen Zielwert und geht in keine Entscheidung des Gates ein; der
      Pflichtfall `PERF-GATE-05` (Lauf, in dem jede Anfrage schnell scheitert: `PASS`, Fehlerrate 1,0 im Bericht) steht
      in Nr. 8 und in der Zeile von [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) der
      Rückverfolgung; die Historie führt die Änderung.
- [ ] Die Frage „Grenze ja/nein“ steht in §6 mit Optionen, Empfehlung und Träger (ein Punkt des Lastenheft-Slice
      `slice-129`); die Antwort des Menschen entscheidet dieser Slice nicht und wartet nicht darauf.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-203` Nr. 1) | update | Fehlerrate ohne Zielwert; Bewertung eines Laufs mit schnellen Fehlern |
| `spec/specification.md` (`SPEC-203` Nr. 8) | update | Pflichtfall `PERF-GATE-05`, Zeile der Rückverfolgung zu [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance), Historie |

Ansatz ergänzend zur Tabelle:

- Das Gate behält sein Verhalten; die Spezifikation hält fest, was heute gilt. Das Lastenheft ändert dieser Slice nicht.
- Keine Anwenderdokumentation: `docs/user/` und `docs/developer/` nennen `make performance-test` nicht; wo der
  Anwender das Gate bedient, gibt es heute keine Stelle, die das Verhalten beschriebe.
- Keine ADR: Der Ist-Zustand ist keine Entscheidung; eine ADR trägt erst die Antwort des Menschen (§6, Option 1).

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-070` liegt in `done/` (beide ändern `SPEC-203` Nr. 1: 070 den Satz zur
seriellen Grenze, dieser den zur Fehlerrate, im selben Absatz; nacheinander, nicht nebeneinander). Die Entscheidung des
Menschen zur Obergrenze ist keine Bedingung des Starts; sie steht in §6 und geht an den Lastenheft-Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Grenze verlangt eine neue Metrik oder ein neues Gate — der Punkt geht als
  eigener Slice an die Zerlegung.
- `in-progress` → `open` (blockiert): `slice-070` wird zurückgeführt, und seine Fassung von `SPEC-203` Nr. 1 ändert
  sich unter diesem Slice.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

**Entscheidung des Menschen: Obergrenze der Fehlerrate des Leistungs-Gates.**
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) nennt weder eine Grenze noch schließt es sie aus;
eine Grenze wäre eine Zusage über das Lastenheft hinaus (Draft 0.93.0: nur als eigene, reviewte Änderung mit
Version-Bump). Optionen:

1. **Keine Grenze** (Ist-Zustand, `PERF-GATE-05` bleibt `PASS`). Kein Lastenheft-Change; Preis: Ein Release-Gate
   besteht auch dann, wenn jede Anfrage schnell scheitert; die Fehlerrate liest, wer den Bericht liest. Trägt eine ADR
   „akzeptiert“ mit Re-Evaluierungs-Trigger (etwa: ein Lauf besteht mit Fehlerrate über 1 %).
2. **Grenze je Operationsart** (Vorschlag: Fehlerrate ab 1 % ist `FAIL`).
   [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) bekommt einen Satz in Anforderung und
   Gegenprobe, Version-Bump; die Spezifikation zieht `SPEC-203` Nr. 1 und `PERF-GATE-05` (dann `FAIL`, Exit 1) nach.
   Preis: eine Zusage mehr; ein Versionskonflikt zählt als Fehler, ist bei gleichverteilten Zugriffen über eine Million
   Objekte aber selten.
3. **Fehler aus den Perzentilen nehmen und getrennt bewerten.** Widerspricht dem Satz „Fehler zählen mit ihrer Dauer“ in
   [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance); ändert eine vorhandene Zusage statt eine zu
   ergänzen.

**Empfehlung:** Option 2 mit 1 %. Ein Gate, das 100 % schnelle Fehler besteht, belegt die Zusage von
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) nicht; die Ergänzung ist klein und trifft keine
bestehende Zusage. Die Zahl entscheidet der Mensch.

**Träger:** ein Punkt des Lastenheft-Slice `slice-129` (offen, eigener Version-Bump) — Vorschlag an dessen
Verantwortliche: Punkt „Obergrenze der Fehlerrate
([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance))“ in dessen §6 zur Entscheidung aufnehmen; kein
neuer Slice. **Ausgang:** offen mit diesem Träger. Die Nachzüge der Option (Spezifikation, bei Option 1 die ADR) liegen
bei dessen Lauf.

**Keine Bedrohung des Produkts, sondern eine Zusage-Lücke des Gates:** Ein Lauf, der trotz hoher Fehlerrate besteht,
schadet keinem Angreifer-Ziel; deshalb kein Eintrag im Bedrohungsregister.

- Zwei Fassungen derselben Nr. 1 gegeneinander (`slice-070` und dieser Slice) — **Ausgang:** entfallen; `slice-070`
  liegt in `done/`, dieser Slice schreibt auf dessen Fassung fort.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/messaufbau-legt-offene-entscheidung-fest` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt
keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
