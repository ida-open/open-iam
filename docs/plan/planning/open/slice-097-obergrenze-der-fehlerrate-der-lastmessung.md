# Slice slice-097: Obergrenze der Fehlerrate der Lastmessung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle. Vorgesehen für `wave-008-release` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet) (Leistungsgate).

**Bezug:** [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) (Scope).

**Berührte Spec-Stellen:** `SPEC-203` Nr. 1

**Träger der Lastenheft-Änderung:**
[slice-129](../done/wave-002-ports/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md)
Punkt 3 (Option 2 mit 1 %, Lastenheft 0.100.0).

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ob das Leistungs-Gate eine Obergrenze der Fehlerrate kennt, steht in `SPEC-203` Nr. 1: Dort zählen Fehler mit
ihrer Dauer in die Perzentile, und die Fehlerrate steht nur im Bericht.
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) nennt weder eine Grenze noch schließt es sie aus.
Eine Grenze wäre eine Zusage über das Lastenheft hinaus; die Entscheidung dazu trifft der Mensch.

Befunde: Verifikation `slice-017` V-10 (M-9 des Reviews zu `slice-017`; Bericht im Archiv von
`wave-009-spec-review`). Ausgang: die Fassung in `SPEC-203` Nr. 1 und ein Pflichtfall, oder die ausdrückliche
Feststellung, dass keine Grenze gilt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Grenze der Fehlerrate ohne die Entscheidung des Menschen — die Spezifikation präzisiert das Lastenheft, sie
  erweitert es nie; wer eine Grenze will, braucht eine Änderung von
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) als Change Request mit Version-Bump.
- Der Rechtezähler im Bericht der Lastmessung — Gegenstand von `slice-070`, der dieselbe Nr. 1 ändert; dieser Slice
  läuft nach ihm (§4).
- Der Bau des Leistungs-Gates oder der Messung — kommt mit `wave-008-release`; hier ändert sich allein die
  Spezifikation.

## 2. Definition of Done

- [ ] Die Entscheidung des Menschen zur Obergrenze steht in §4 dieses Plans (Grenze mit Wert und Änderung von
      [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance), oder „keine Grenze“ mit Begründung);
      `SPEC-203` Nr. 1 sagt je nach Entscheidung, wie die Fehlerrate bewertet wird oder dass sie nicht bewertet
      wird.
- [ ] Gilt eine Grenze: Gegenprobe des Gates „Lauf, in dem jede Anfrage schnell scheitert“ mit Ergebnis `FAIL` als
      Pflichtfall; gilt keine: ein Satz in Nr. 1 und der Ausgang „akzeptiert“ als ADR mit Re-Evaluierungs-Trigger.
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
| `spec/specification.md` (`SPEC-203` Nr. 1) | update | Bewertung der Fehlerrate im Bericht |
| `spec/specification.md` (Pflichtfall) | update | Gegenprobe, nur bei Grenze |
| `docs/plan/adr/` (neue ADR, Index) | neu | „akzeptiert“ mit Re-Evaluierungs-Trigger, nur bei „keine Grenze“ |

Ansatz ergänzend zur Tabelle:

- Nur bei einer Grenze: `spec/lastenheft.md` ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance))
  ändert sich in einer eigenen, reviewten Änderung mit Version-Bump.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-070` liegt in `done/` (beide ändern `SPEC-203` Nr. 1: 070 den Satz zur
seriellen Grenze, dieser den zur Fehlerrate, im selben Absatz; nacheinander, nicht nebeneinander) und die
Entscheidung des Menschen zur Obergrenze ist in diesem Plan unter §4 nachgetragen. Ohne die Entscheidung bleibt der
Slice in `open/`.

**Stand 2026-12-04:** Die Entscheidung des Menschen liegt vor (NATS, „deine Empfehlungen“): Option 2, Grenze je
Operationsart bei 1 %; [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) trägt sie in Anforderung und
Gegenprobe seit Lastenheft 0.100.0 (Träger:
[slice-129](../done/wave-002-ports/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md)
Punkt
(c)). Offen ist die Spec-Folge dieses Slice: `SPEC-203` Nr. 1 führt die Fehlerrate noch ohne Zielwert und ohne
Pflichtfall. Der Slice bleibt in `open/`, bis `slice-070` in `done/` liegt (Reihenfolge oben). Die Festlegung zur
Fehlerrate, die ein Lauf vorab in `SPEC-203` schrieb, ist zurückgenommen — sie nahm die Entscheidung vorweg.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Grenze verlangt eine neue Metrik oder ein neues Gate — der Punkt geht als
  eigener Slice an die Zerlegung.
- `in-progress` → `open` (blockiert): Die Entscheidung des Menschen steht aus, oder
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) ist im Change Request.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

**Offene Entscheidung des Menschen: Obergrenze der Fehlerrate des Leistungs-Gates.**
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) nennt weder eine Grenze noch schließt es sie aus;
eine Grenze wäre eine Zusage über das Lastenheft hinaus (Draft 0.93.0: nur als eigene, reviewte Änderung mit
Version-Bump). Optionen:

1. **Keine Grenze.** Kein Lastenheft-Change; `SPEC-203` Nr. 1 sagt es ausdrücklich, ein Pflichtfall belegt es. Preis:
   Das Gate besteht auch einen Lauf, in dem jede Anfrage schnell scheitert. Trägt eine ADR „akzeptiert“ mit
   Re-Evaluierungs-Trigger.
2. **Grenze je Operationsart** (Vorschlag: Fehlerrate ab 1 % ist `FAIL`).
   [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) bekommt einen Satz in Anforderung und
   Gegenprobe, Version-Bump; die Spezifikation zieht `SPEC-203` Nr. 1 und einen Pflichtfall nach, in dem jede Anfrage
   schnell scheitert und das Gate `FAIL` meldet. Preis: eine Zusage mehr; ein Versionskonflikt zählt als Fehler.
3. **Fehler aus den Perzentilen nehmen und getrennt bewerten.** Widerspricht dem Satz „Fehler zählen mit ihrer Dauer“ in
   [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance); ändert eine vorhandene Zusage statt eine zu
   ergänzen.

**Empfehlung:** Option 2 mit 1 %. Die Zahl entscheidet der Mensch.

**Träger:** Die Lastenheft-Änderung von
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) ist Punkt 3 in
[slice-129](../done/wave-002-ports/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md),
mit den drei Optionen und einem Wortlaut-Vorschlag für Option 2.
**Ausgang:** entschieden: Option 2 mit 1 % (Lastenheft 0.100.0); die Spec-Folge (`SPEC-203` Nr. 1 mit dem Zielwert
1 % je Operationsart, Pflichtfall „Lauf, in dem jede Anfrage schnell scheitert“ mit Ergebnis `FAIL`, Gegenprobe an der
Grenze) liegt in diesem Slice. Die ADR „akzeptiert“ und der Satz „keine Grenze“ aus Option 1 entfallen.

- Die Entscheidung kippt die Zielwerte von [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) mit
  — **Ausgang:** bei Closure; die Zielwerte bleiben ausdrücklich Gegenstand dieses Slice nur, soweit die Fehlerrate
  sie berührt.
- Zwei Fassungen derselben Nr. 1 gegeneinander (`slice-070` und dieser Slice) — **Ausgang:** bei Closure; durch die
  Reihenfolge in §4 ausgeschlossen, sonst `BEO-ALL/korrektur-erzeugt-neue-luecke`.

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
