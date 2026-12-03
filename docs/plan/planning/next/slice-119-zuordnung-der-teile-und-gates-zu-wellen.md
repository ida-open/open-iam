# Slice slice-119: Zuordnung der Teile „für den Bau“ und der sieben Gates zu Wellen in der Roadmap

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene).

**Berührte Spec-Stellen:** — (nur gelesen)

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-119`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Jeder Befund der Tabelle „Die übrigen für den Bau, je Teil“ in `done/wave-009-spec-review-results.md`, den
kein Slice trägt, nennt als Träger eine Welle der Roadmap („liest vor dem Bauen“), und die Roadmap führt die sieben
Gates `threat-model-check`, `supply-chain-check`, `dependency-check`, `library-first-e2e`, `release-evidence-check`,
`publication-check` und `api-compatibility-check` im Umfang einer Welle. Heute sagt die Ergebnisnotiz: „Die Zuordnung
steht aus“, und die Zeile von `wave-008-release` nennt keines der Gates; das Makefile führt sie nicht.

Befunde: Nachverifikation `slice-016` V-8 (die Gates), `slice-014` V-6 und `slice-017` V-10 (Zuordnung Teil zu Welle,
soweit ihn kein Slice trägt). Ausgang je Befund: eine Zeile im Abgleich der Closure-Notiz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Befunde, die ein Slice schon trägt (`slice-009`, `slice-018`, `slice-051`, `slice-094` bis `slice-098`,
  `slice-100`, `slice-101`) — ein zweiter Träger wäre doppelter Anspruch; der Abgleich nennt sie und rührt sie nicht an.
- Der Bau der Gates — Gegenstand der Welle, der sie zugeordnet werden; hier ändert sich allein die Roadmap.
- Eine Änderung der Spezifikation — gelesen, nicht geändert.
- Die ungelesenen Teile der Spec-Reviews — Entscheidung des Menschen (E4 der Inventur
  `docs/reviews/2026-12-03-nacharbeit-inventur.md`), nicht dieser Slice.

## 2. Definition of Done

- [ ] Abgleich: Eine Tabelle in der Closure-Notiz ordnet jedes MEDIUM der Teile „Gates, Release, Lieferkette“,
      „Persistenz und Restore“, „Threat Model, Sicherheitsfälle, Nachweise“ und „Leistung, Usability, Observability,
      Keycloak-E2E“ einem Slice (mit Zustand) oder einer Welle zu; Befunde, die ein Slice in `done/` behob, sind als
      erledigt markiert.
- [ ] Roadmap: Die Zeilen der Wellen, die die Teile bauen, tragen „liest vor dem Bauen“ mit den Kennungen; der Umfang
      der Welle, die die sieben Gates baut, nennt sie; eine Zeile im Drift-Log nennt die Umplanung.
- [ ] Nachtrag in `done/wave-009-spec-review-results.md`, Abschnitt „Zuordnung Teil → Welle“: Die Zuordnung steht
      dort oder verweist auf die Roadmap, der Satz „steht aus“ entfällt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/planning/in-progress/roadmap.md` | update | Spalte „Wichtigstes“ der Wellen, Drift-Log |
| `docs/plan/planning/done/wave-009-spec-review-results.md` | update | Nachtrag zu „Zuordnung Teil → Welle“ |
| `docs/reviews/<datum>-slice-119-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

## 4. Trigger

**Start** (`next` → `in-progress`): Kein anderer Slice in `in-progress/` ändert `roadmap.md` (beobachtbar: keine
Roadmap-Zeile in dessen §3), damit der Abgleich nicht gegen eine wechselnde Tabelle läuft.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Ein Gate lässt sich keiner Welle zuordnen, weil die Spezifikation es keiner
  Komponente zuweist — das ist eine Spec-Lücke und ein eigener Slice, keine Entscheidung in der Roadmap.
- `in-progress` → `next` (zu groß): Der Abgleich ergibt mehr als drei Liefer-Punkte je Welle — der Punkt wird
  geteilt, eine Welle je Slice.

## 5. Closure-Trigger

DoD vollständig, Abgleich und Roadmap stimmen überein, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Ein MEDIUM passt zu keiner Welle — **Ausgang:** bei Closure; der Abgleich nennt es mit Begründung und legt einen
  Slice in `open/` an.
- Die Umplanung widerspricht der Reihenfolge der Wellen — **Ausgang:** bei Closure; die Zeile im Drift-Log nennt den
  Grund.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` und
`BEO-ALL/uebergebener-befund-ohne-traeger` treffen den Gegenstand; der Slice berührt sie nicht.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
