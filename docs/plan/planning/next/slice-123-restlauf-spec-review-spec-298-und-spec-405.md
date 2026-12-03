# Slice slice-123: Restlauf des Spec-Reviews über SPEC-298 und SPEC-405

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Berührte Spec-Stellen:**
[SPEC-298](../../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
·
`SPEC-405` (Tabellenzeile der REST-Pfade unbestimmter Werte; trägt keine eigene Überschrift) — nur gelesen.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-123`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** `SPEC-298` und `SPEC-405` sind im Sinne von
[MR-005](../../../../harness/conventions/MR-005-spec-review.md) gegen das Lastenheft gelesen; je Abschnitt steht ein
Befund oder ein Negativbefund im Review-Report. Beide hat in den Spec-Reviews von `wave-009-spec-review` kein Lauf
gelesen (Nachverifikation `slice-016` V-1). Gebiet: **31 Zeilen** in `spec/specification.md` — `SPEC-298` 30 Zeilen
(Überschrift bis zur Leerzeile vor `SPEC-429`, ermittelt mit `awk`), `SPEC-405` 1 Tabellenzeile; weit unter der
Grenze von 3.000 Zeilen des Leitfadens. Der Review-Lauf folgt `.harness/skills/reviewer.md` §Spec-Review; Rolle
Reviewer.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen ungelesenen Stellen (fünf Kennungen des Lastenhefts ohne Negativbefund, zwölf Pflichtfall-Reihen) — sie
  liest die bauende Welle vor dem Bauen (Roadmap, „liest vor dem Bauen“); ein Review ohne Diff vor dem Bau wäre dort
  unverhältnismäßig.
- Das Beheben der Befunde — ein Befund bekommt seinen Ausgang im Report (Träger, Nachtrag oder akzeptiert); ein Slice
  mit Änderungen in `spec/` entsteht je Befundgruppe.

## 2. Definition of Done

- [ ] Review-Report unter `docs/reviews/` mit Befund oder Negativbefund je `SPEC-298` und `SPEC-405` gegen die
      zugeordneten Anforderungen, Ungeprüftes genannt.
- [ ] Je Befund ein Ausgang mit Träger (Slice in `open/`, Nachtrag oder akzeptiert).
- [ ] Der Nachtrag in `done/wave-009-spec-review-results.md` nennt den Stand beider Abschnitte.
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/reviews/<datum>-slice-123-….md` | neu | Report des Spec-Reviews (Reviewer, nicht der Planner) |
| `docs/plan/planning/done/wave-009-spec-review-results.md` | update | Nachtrag zum Stand beider Abschnitte |

## 4. Trigger

**Start** (`open` → `next`): Entscheidung des Operators; der Slice hängt an keiner Welle.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Zuordnungen von `SPEC-298` und `SPEC-405` verlangen das Lesen weiterer
  Abschnitte jenseits von 3.000 Zeilen — dann Teilung nach Leitfaden.

## 5. Closure-Trigger

DoD vollständig und `make gates` ist grün.

## 6. Risiken und offene Punkte

- Der Lauf liest eine Abhängigkeit (etwa den Broker nach `SPEC-298` Nr. 3) nicht mit — **Ausgang:** bei Closure;
  der Report nennt sie unter „Ungeprüft“.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` trifft den Gegenstand; der
Slice schneidet das Gebiet klein und setzt keinen Zähler.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
