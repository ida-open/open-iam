# Slice slice-111: Zeilen der Hauptquellen auf höchstens 120 Zeichen umbrechen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:** [LH-QA-25](../../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)
(Wartbarkeit; die Zeilenlänge ist ein Lesbarkeits-Maß am Code des Frameworks),
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) (der Bestand an
Befunden der Zeilenlänge liegt in der Messung dieser Anforderung),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** —

**Verantwortlich:** —

**Autor:** Planner. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Kotlin-Zeilen der Hauptquellen des ausgelieferten Frameworks (`src/main` unter `blf/` und `iam/`) werden auf
höchstens 120 Zeichen umbrochen, ohne Verhalten zu ändern. Grund ist die Lesbarkeit. Vorbehaltlich der Entscheidung
der Zeilen-Grenze als Regel schaltet der Slice zur Umsetzung der Entscheidung zu weiteren Detekt-Regeln die Regel
`MaxLineLength` (120) danach ohne Ausnahmeliste ein; ohne diesen Umbruch bräuchte sie eine lange Liste.

**Bestand (gemessen):** In den Hauptquellen liegen rund 326 bis 343 Zeilen über 120 Zeichen in 47 Dateien (die
Spanne kommt aus dem Zählweg, Punkt (1) legt ihn fest); 42 Zeilen über 140, die längste hat 168. Die größte
Konzentration: `RulePackageCatalog.kt` 35, `PostgresStores.kt` 30, `KeycloakTarget.kt` 28, `PackageApprovals.kt` 25,
`OrderProcessor.kt` 23. Quelle: [Messbericht](../../adr/belege/0014/solid-messung/README.md) §4, Rohdaten
`befunde-tdswire-linie-leicht.txt` (394 `MaxLineLength`-Befunde in Haupt, einschließlich Referenzanwendung und
Messung; deshalb liegt die Zahl über der oben genannten).

**Prüfmenge — offene Entscheidung (Architect):** Vorschlag: `src/main` unter `blf/` und `iam/` und `src/main` der
Referenzanwendung, soweit es Code der Prüfmenge von `make solid-check` ist; die Prüfmenge des Umbruchs ist so die
der späteren Regel, sonst bliebe die Regel ohne Ausnahmeliste rot. Entscheidet der Architect anders, ändert sich nur
der Umfang von Punkt (1); die Zahl in Punkt (3) folgt der Entscheidung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Regel im Gate einschalten — gehört dem Slice zur Umsetzung dieser Entscheidung; ob die Regel gilt, ist dort
  entschieden, nicht hier. Dieser Slice misst nur.
- Ein Formatierer oder ktlint mit Pin — ein neues Werkzeug braucht Pin und Prüfform (AGENTS.md §3.1) und würde mehr
  als Zeilen ändern; hier gilt Handarbeit.
- Testquellen, `src/messung`, `src/durchstich`, `tools/`, `docs/`, `harness/`, Markdown — außerhalb der Prüfmenge der
  späteren Regel; die Testquellen tragen 358 weitere Befunde und bleiben Bestand, solange die Regel sie nicht
  erfasst.
- Umbenennungen, Umbauten, Extraktionen — der Slice ändert kein Verhalten und keine Struktur; ein Umbruch, der eine
  Umformung verlangt, bleibt stehen und wird in §7 genannt.
- Wortlaut von Kommentaren (AGENTS.md §3.7) — sie werden nur umbrochen, nicht umgeschrieben.

## 2. Definition of Done

- [ ] **(1)** Alle Zeilen der Prüfmenge sind höchstens 120 Zeichen lang, in kleinen, reviewbaren Gruppen (je Datei
      oder je Modul ein Commit), von Hand, ohne Verhaltensänderung. Die Messung ist Detekt `MaxLineLength` 120 als
      reine Messung (CLI-Lauf wie in `slice-099`, nicht im Gate); die Einstellungen `excludeImportStatements`,
      `excludePackageStatements` und `excludeCommentStatements` werden vor dem ersten Umbruch aus der gepinnten
      Version gelesen und mit ihrem Wert im Slice festgehalten (Vorschlag: Import und Package ausgenommen, Kommentare
      nicht). Lange Zeichenketten werden an Fugen umbrochen, die den Wert nicht ändern.
- [ ] **(2)** Verhaltensgleichheit: `make test` grün (alle Test-Tasks, auch die mit neuem Stempel); ein Vergleich der
      Klassendateien vor und nach dem Umbruch (Bytecode ohne Zeilennummern) nur, wenn er mit den gepinnten Werkzeugen
      ohne neue Abhängigkeit machbar ist, sonst benennt §7, dass er fehlt und warum.
- [ ] **(3)** Messung nach dem Umbruch: 0 Zeilen über 120 Zeichen in der Prüfmenge; die Zahl und der Zählweg stehen in
      §7 (eine kleine Zahl braucht keine Beleg-Datei).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist (hier nicht erwartet).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung angefallen ist ebenfalls eine
      Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| 47 Dateien unter `src/main` von `blf/` und `iam/` (Bestand oben) | update | nur Umbruch; die größten fünf zuerst nennen, den Rest in Gruppen je Modul |
| `src/main` der Referenzanwendung, soweit Prüfmenge | update | wenn die offene Entscheidung „ja“ lautet |
| `stempel/` | update | Test-Task-Stempel ändern sich mit dem Eingang; schreibt allein `make test` (AGENTS.md §3.8) |

Dieselbe Ursache für alle Dateien: eine Begründung, keine je Datei.

## 4. Trigger

**Start** (`next` → `in-progress`): auf aktuellem `main`, nach Closure von `slice-110`, `slice-106` und `slice-107`
oder nach Ankündigung im Kanal der Maschinen. `slice-110` ändert `PackageApprovals.kt` (25 Zeilen betroffen), die
anderen Slices berühren gleiche Module; bauen Maschinen parallel viel in `blf/` und `iam/`, wartet der Start.

**Rückführungen:**

- `in-progress` → `open`: Der Architect verwirft die Zeilen-Grenze als Regel (die Entscheidung dazu wird nicht
  angenommen); der Umbruch verliert dann seinen Grund.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Merge-Konflikte mit parallelen Slices in denselben Dateien — **Ausgang:** Der Umbruch läuft in einem Zug auf
  aktuellem `main` und wird kurz gehalten; Start nach den oben genannten Slices oder nach Ankündigung. Bei Closure.
- Viele Test-Task-Stempel ändern sich — erwartet; sie schreibt allein `make test`, nie von Hand — **Ausgang:** bei
  Closure.
- Zeichenketten und Kommentare über 120 Zeichen: Eine Zeichenkette darf ihren Wert nicht ändern, ein Kommentar
  seinen Wortlaut nicht (§3.7) — **Ausgang:** bei Closure; was nicht ohne Umformung geht, steht in §7.
- Der Zählweg weicht ab (326 bis 343): Zeichen oder Bytes, Behandlung von Import-, Package- und Kommentarzeilen —
  **Ausgang:** mit Punkt (1).
- Die Prüfmenge ist offen (§1) — **Ausgang:** Entscheidung des Architects vor dem Start.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine einschlägige gefunden.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
