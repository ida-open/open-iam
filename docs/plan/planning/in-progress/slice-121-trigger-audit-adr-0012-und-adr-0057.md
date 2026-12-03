# Slice slice-121: Trigger-Audit von ADR-0012 und ADR-0057

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md).

**Berührte Spec-Stellen:** — (nur gelesen)

**Verantwortlich:** w3 (Zweig slice-121)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Re-Evaluierungs-Trigger von [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) und
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) (beide `Accepted`) sind am heutigen Bestand gelesen; je
ADR steht fest: bestätigt, oder eingetreten mit Folge-ADR. Kein Trigger-Audit einer Welle-Closure hat sie geprüft;
der Nachtrag in `done/wave-010-durchstich-results.md` überlässt es dem „nächsten Audit“, ohne dass ein Artefakt ihn
trägt.

Befunde: Nachverifikation `slice-038` I-4. Rolle: Architect.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Wortlauts einer `Accepted`-ADR — die Hard Rule (`AGENTS.md` §3.5); ein eingetretener Trigger
  führt zur Folge-ADR mit `Supersedes`, der Slice schreibt sie nur, wenn der Trigger eintrat.
- Trigger, die Netz, Release oder Betrieb brauchen (etwa der Anteil unveränderter Artefakte zweier Releases von
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md)) — sie sind ohne Release nicht messbar; der
  Ausgang nennt sie „nicht prüfbar, Bedingung: erstes Release“.
- Der Bau von `blf-micronaut` — `wave-007-kompositionen`.

## 2. Definition of Done

- [ ] Je Trigger beider ADRs eine Zeile in der Closure-Notiz: Messgröße, gelesener Bestand, Ergebnis (bestätigt ·
      eingetreten · nicht prüfbar mit Bedingung).
- [ ] Ist ein Trigger eingetreten, liegt die Folge-ADR vor; sonst nennt die Closure-Notiz „bestätigt“.
- [ ] Der Satz zu `slice-038` I-4 in `done/wave-010-durchstich-results.md` nennt `slice-121` statt „nächster Audit“.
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
| `docs/plan/planning/done/wave-010-durchstich-results.md` | update | Satz zu `slice-038` I-4 nennt den Träger |
| `docs/plan/adr/NNNN-….md` | neu, nur bei eingetretenem Trigger | Folge-ADR mit `Supersedes`, Index nachziehen |
| `docs/reviews/<datum>-slice-121-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

## 4. Trigger

**Start** (`next` → `in-progress`): Beide ADRs stehen auf `Accepted` und keine Folge-ADR zu ihnen liegt vor
(beobachtbar: keine ADR unter `docs/plan/adr/` trägt im Kopf ein `Supersedes` auf eine der beiden).

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Ein Trigger verlangt eine Messung, die kein vorhandenes Gate liefert — der
  Punkt wird ein Slice für die Messung.
- `in-progress` → `next` (zu groß): Beide Audits ergeben je eine Folge-ADR — eine ADR je Slice.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Ein Trigger ist eingetreten, und die Folge-ADR ändert eine Zusage — **Ausgang:** bei Closure; der Fall geht an
  den Operator, die Folge-ADR bleibt `Proposed`.
- Ein Trigger ist nur mit einem Release prüfbar — **Ausgang:** weiter offen; die Closure-Notiz nennt die Bedingung,
  die Closure von `wave-008-release` liest ihn.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
