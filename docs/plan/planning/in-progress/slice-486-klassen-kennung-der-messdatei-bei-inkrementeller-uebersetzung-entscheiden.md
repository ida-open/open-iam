# Slice slice-486: Klassen-Kennung und Schreiben der Messdatei bei gleichem Eingang entscheiden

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

**Verantwortlich:** Claude (Implementer), Zweig slice-486.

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

**Zweiter Gegenstand: Messdatei der Stichprobe** (Fund auf `main` `b63020241`, 2026-12-22). Zwei Läufe von `make gates`
endeten mit Exit 0, und derselbe Commit war danach nicht pushbar:

- Die Stichprobe folgt dem Hash des Arbeitsbaums; auf demselben Stand trifft jeder Lauf wieder
  `test-referenzanwendung-jdk21` (`SPEC-513` Anm. 8 Nr. 6).
- Ihre Messdatei weicht bei gleichem Eingang und gleichem Stempel ab, und der Lauf schreibt sie neu (Nr. 2, letzter
  Satz).
- Der Gate-Nachweis deckt damit einen Baum, den kein Commit trägt, und der Pre-Push-Hook weist ab. Nach dem
  Wiederherstellen der committeten Messdatei (`.claude/commands/implement-slice.md` Schritt 18) passt der Nachweis
  nicht mehr.

Zu entscheiden ist, ob ein Stichprobenlauf mit `PASS` und unverändertem Stempel die Messdatei schreibt, und wenn ja, wie
Nachweis, Hook und Schritt 18 dann zusammenpassen. Der Architect entscheidet ohne Vorfestlegung durch diesen Plan.
Beide Gegenstände hängen an derselben Annahme, dass gleicher Eingang gleiche Messung ergibt; deshalb ein Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Stempeln oder Messdateien von Hand — `AGENTS.md` §3.8.
- Keine Lockerung des Pre-Push-Hooks und kein `--no-verify` als Ausweg — `AGENTS.md` §3.6.
- Kein Umbau der Entscheidung in Code — verlangt sie ihn, trägt ihn ein Bau-Slice (§2).
- Keine Senkung einer Untergrenze — `AGENTS.md` §3.6.

## 2. Definition of Done

- [ ] Die Ursache ist mit einer reproduzierbaren Probe belegt (inkrementelle gegen frische Übersetzung derselben
      Quelle, Klassen-Kennung je Lauf).
- [ ] Der zweite Gegenstand ist mit zwei Läufen auf demselben Stand belegt: gleiche Stichprobe, abweichende Messdatei,
      gleicher Stempel, Ergebnis des Pre-Push-Hooks vor und nach dem Wiederherstellen.
- [ ] Zu beiden Gegenständen gilt: Eine Folge-ADR oder die begründete Bestätigung von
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
| `docs/plan/adr/` | neu | Folge-ADR zur Klassen-Kennung und zum Schreiben der Messdatei |
| `spec/specification.md` (`SPEC-513` Anm. 8 Nr. 2) | update, falls die Entscheidung es verlangt | Satz zur Messdatei der Stichprobe |
| `.claude/commands/implement-slice.md` Schritt 18 | update, falls die Entscheidung es verlangt | Regel zur Messdatei bei gleichem Stempel |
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

- Bis zur Entscheidung kann ein Commit trotz grüner Gates nicht pushbar sein, solange die Stichprobe eine Einheit mit
  schwankender Messung trifft. Jeder weitere Commit, auch einer allein an Doku, ändert die Wahl. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.



## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist eine Entscheidung über ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet. Der zweite Gegenstand ist die Beobachtung
`BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` (Beleg slice-315); ihr Stand nennt diesen Slice als Träger.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
