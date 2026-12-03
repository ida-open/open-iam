# Slice slice-102: Befunde der SuccessFactors-Spezifikation ohne Träger

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md).

**Berührte Spec-Stellen:** `SPEC-505` Nr. 5, 7 · `SPEC-507` Nr. 5 · `SPEC-508` · `SPEC-225` Nr. 8 · `SPEC-137` Nr. 11
· `docs/plan/adr/belege/0066/`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-102`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Befunde des Reviews von `slice-037`, die dieser dem Slice überließ, „der den Adapter baut“, haben je
einen Ausgang vor dem Bau; die zwei Zahlen von `SPEC-505` stehen im Einklang mit ihrem Beleg, und der Beleg ist neu
erzeugbar.

Befunde: Verifikation `slice-037` V-2, V-5, V-6. Ausgang je Befund: Nachtrag in der Closure-Notiz von
`wave-010-durchstich`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Annahme von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) und die Entscheidung über die
  Abschwächungen von [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)
  (V-3) — Architect und Operator.
- Der Bau des Adapters — `wave-006-adapter`; hier allein die Spezifikation, die er liest.
- Die Nachschau der Korrektur zu N1 bis N3 — `slice-103`.

## 2. Definition of Done

- [ ] M2 bis M7, L1, L2, L4 bis L6 und N4 des Reviews von `slice-037` (im Archiv von `wave-010-durchstich`) haben je
      Befund einen Ausgang: Fassung in der Spezifikation, Slice, oder entfallen mit Grund. Darunter `SPEC-508` (Fälle
      für OData-Literale, DTD, „höchstens ein Schreiben je Person“), `SPEC-507` Nr. 5 gegen `SPEC-137` Nr. 11,
      `SPEC-225` Nr. 8.
- [ ] `customPageSize` 1000 (`SPEC-505` Nr. 5) und die Grenze von 300 000 Sätzen je Abfrage (Nr. 7) stehen im Einklang
      mit dem abgelegten Auszug, oder der Wert nennt seinen anderen Grund.
- [ ] Die Textfassung des Handbuchs, aus der `auszug.py` den Beleg erzeugt, ist mit Erzeugungsweg abgelegt (README von
      `belege/0066`), oder der Beleg nennt die Grenze.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-505`, `SPEC-507`, `SPEC-508`, `SPEC-225`) | update | Punkte 1 und 2 |
| `docs/plan/adr/belege/0066/` | update | Punkt 3 |

## 4. Trigger

**Start** (`next` → `in-progress`): kein Hindernis; vor dem Start von `wave-006-adapter`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Zahl der Befunde in Punkt 1 trägt mehr als einen Lauf — Teilung nach
  Spec-Abschnitt.
- `in-progress` → `open` (blockiert): Ein Befund hängt an der Annahme von
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md).

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Korrektur erzeugt eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`, bei `slice-037` schon zweimal) —
  **Ausgang:** bei Closure; `slice-103` liest die Schlussfassung der Welle der SuccessFactors-Kennungen mit.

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
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
