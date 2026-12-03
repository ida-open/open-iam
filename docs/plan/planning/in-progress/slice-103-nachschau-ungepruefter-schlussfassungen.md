# Slice slice-103: Nachschau der ungeprüften Schlussfassungen von slice-035 und slice-037

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-239` Nr. 2 d) · `PSEUDO-E2E-019` · `SPEC-506` Nr. 4, 5 · `SF-E2E-002`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-103`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein anderer Kontext prüft die Fassungen, die mit der Closure geschlossen wurden, ohne dass ein Review sie
las, und die zwei fehlenden Belege des Registers liegen vor.

Befunde: Verifikation `slice-035` HIGH-1; `slice-037` V-1 und V-4; `slice-038` V-2. Ausgang je Befund: Nachtrag in der
Closure-Notiz von `wave-010-durchstich`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Korrekturen: Der Slice liefert einen Bericht; Befunde gehen an Slices (Spec-Fassung nach Befund: `slice-101` bzw.
  `slice-102` oder ein neuer).
- Die Lastenheft-Entscheidungen zu p) und zu den Abschwächungen (`slice-035` MEDIUM-2, `slice-037` V-3) — Operator.

## 2. Definition of Done

- [ ] Review-Bericht zur Schlussfassung von `SPEC-239` Nr. 2 d) („nie `VERIFIED`“), `PSEUDO-E2E-019` und der
      Anwenderdoku (`slice-035`, Closure-Commit `195ab3c`).
- [ ] Review-Bericht zur Korrektur N1 bis N3 von `slice-037`
      ([LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
      [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) und f),
      `SPEC-506` Nr. 5, `SF-E2E-002`), insbesondere mehrere Beschäftigungsverhältnisse, Zeitzone des Laufs und
      Auswahlregel nach `SPEC-506` Nr. 4.
- [ ] `evidence/slice-037.md` in `BEO-ALL/empfehlung-auf-ungepruefter-annahme` (Voraussetzung „Mandant mit Employee
      Central“) und `evidence/slice-038.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` (Korrektur von
      [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) erzeugte K1 bis K4).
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
| `docs/reviews/2026-12-03-slice-103-nachschau.md` | neu | ein Bericht in zwei Teilen (Schlussfassung `slice-035`, Korrektur `slice-037`) nach `.harness/skills/reviewer.md`, eigener Kontext |
| `docs/reviews/2026-12-03-slice-103-nachschau-folgelauf.md` | neu | Folgelauf nach dem Start-Trigger (§4): Ausgang der Befunde an den Stellen von `slice-101` und `slice-102`, ihre Nacharbeit nach der Verifikation, `spec/architecture.md` |
| `docs/plan/planning/observations/BEO-ALL/` | update | zwei Dateien `evidence/`: `empfehlung-auf-ungepruefter-annahme/evidence/slice-037.md`, `korrektur-erzeugt-neue-luecke/evidence/slice-038.md` |

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-101` und `slice-102` liegen in `done/`: Dann steht die Fassung, die sie
schreiben, und der Lauf liest sie einmal.

**Vorarbeit:** Am 2026-12-02 las je ein Reviewer die Fassungen auf dem Stand von `main` vor `slice-101` und
`slice-102` (`docs/reviews/2026-12-02-slice-035-schlussfassung.md` und `-037-`). Beide Berichte sind Eingang dieser
Slices (F-2 bis F-6 und F-7 aus dem Bericht zu 035, F-1 bis F-7 aus dem Bericht zu 037). Der Lauf nach dem Start-Trigger
liest die dann geltende Fassung neu und schließt die zwei Register-Dateien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die zwei Berichte tragen mehr als einen Lauf — ein Slice je Gegenstand.
- `in-progress` → `open` (blockiert): Ein Bericht nennt ein HIGH — der Slice geht nach `open/`, bis die Spezifikation
  es trägt.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Prüflauf liest die Fassung nicht unabhängig von den Slices, die sie schrieben —
  **Ausgang:** entfallen: Der Bericht entstand in einem Kontext ohne die Läufe von `slice-035`, `slice-037`,
  `slice-101` und `slice-102`; der Vorbehalt „gleiche Maschine, anderer Kontext“ (Modul 8) steht im Kopf des Berichts
  und bleibt.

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
