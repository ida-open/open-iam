# Slice slice-486: Klassen-Kennung der Messdatei bei inkrementeller Übersetzung entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD.

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** SPEC-537, SPEC-513.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Architect entscheidet über den ersten Re-Evaluierungs-Trigger von
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), der an der Closure von
`wave-011-testabdeckung` eingetreten ist: Auf `main` (`b9f5d0294`) übernahm `make gates` die Stempel
`test-blf-persistence-postgresql-jdk21` und `test-referenzanwendung-jdk21` mit passendem Hash, und `make coverage-check`
endete mit Exit 2 und dem Befund `fremde-kennung` für `PostgresOutboxStore` (Messdatei `096ebf266e6b5efb`, übersetzte
Klasse `55283bde72c76837`). Die Klasse war in der Arbeitskopie inkrementell neu übersetzt, ihre Quelle unverändert seit
`81e2bd207`. Ein frischer Worktree auf `3ff282526` übersetzte dieselbe Klasse passend, und `make coverage-check` war
grün. Zu entscheiden ist, ob die Annahme gleicher Klassendateien bei gleichem Eingang für inkrementelle Übersetzung
trägt, und wenn nicht, welcher Weg sie herstellt (etwa Übersetzung ohne inkrementellen Zustand für gestempelte
Einheiten, Kennung aus dem Stempellauf oder Entzug des Stempels bei fremder Kennung).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Stempeln oder Messdateien von Hand — `AGENTS.md` §3.8.
- Keine Senkung einer Untergrenze — `AGENTS.md` §3.6.

## 2. Definition of Done

- [ ] Die Ursache ist mit einer reproduzierbaren Probe belegt (inkrementelle gegen frische Übersetzung derselben
      Quelle, Klassen-Kennung je Lauf).
- [ ] Eine Folge-ADR oder die begründete Bestätigung von
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      mit Grenze ist `Accepted`; ein Bau-Slice liegt als
      Datei vor, falls die Entscheidung Code verlangt.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` | neu | Folge-ADR zur Klassen-Kennung |
| `docs/plan/adr/belege/` | neu | Probe der Übersetzungsläufe |

## 4. Trigger

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `build-logic/` oder `tools/repo/coverage/`.

- `in-progress` → `next`: Die Probe reproduziert die abweichende Kennung nicht; der Planner entscheidet mit dem
  Operator, ob der Fall als Einzelfall bestätigt wird.
- `in-progress` → `open`: Ein anderer Lauf ändert den Messort nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).

## 5. Closure-Trigger

Die Entscheidung ist angenommen, die DoD bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zur Entscheidung kann `make gates` in einer Arbeitskopie mit inkrementellem Zustand rot sein, ohne dass der
  Stand fehlerhaft ist. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.



## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist eine Entscheidung über ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
