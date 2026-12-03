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

**Verantwortlich:** w3 (Zweig slice-111)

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

**Prüfmenge:** `src/main` unter `blf/` und `iam/` (47 Dateien). Die Referenzanwendung gehört nicht dazu, sie ist kein
ausgeliefertes Artefakt; die Prüfmenge des Umbruchs ist die der späteren Regel, sonst bliebe die Regel ohne
Ausnahmeliste rot.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Regel im Gate einschalten — gehört dem Slice zur Umsetzung dieser Entscheidung; ob die Regel gilt, ist dort
  entschieden, nicht hier. Dieser Slice misst nur.
- Ein Formatierer oder ktlint mit Pin — ein neues Werkzeug braucht Pin und Prüfform (AGENTS.md §3.1) und würde mehr
  als Zeilen ändern; hier gilt Handarbeit.
- Referenzanwendung, Testquellen, `src/messung`, `src/durchstich`, `tools/`, `docs/`, `harness/`, Markdown —
  außerhalb der Prüfmenge der späteren Regel; die Testquellen tragen 358 weitere Befunde und bleiben Bestand,
  solange die Regel sie nicht erfasst.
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
| 46 von 55 Dateien unter `src/main` von `blf/` und `iam/` | update | nur Umbruch; ein Umbruch-Lauf über alle Dateien, danach Handnacharbeit der Fälle, die er nicht trifft |
| `stempel/` | update | Test-Task-Stempel ändern sich mit dem Eingang; schreibt allein `make test` (AGENTS.md §3.8) |

Dieselbe Ursache für alle Dateien: eine Begründung, keine je Datei.

**Messung vor dem Umbruch** (frischer `main`, Stand `e3ad1744`): Prüfmenge sind 55 Kotlin-Dateien unter `src/main`
von `blf/` und `iam/` (`git ls-files`), 46 davon tragen Zeilen über 120 Zeichen. Zählweg: Detekt 2.0.0-alpha.6
`MaxLineLength` 120 mit den Standardwerten der gepinnten Version (`excludeImportStatements: true`,
`excludePackageStatements: true`, `excludeCommentStatements: false`, `excludeRawStrings: true`), CLI-Lauf über
`tools/repo/gradle.sh solid` mit einer Konfiguration außerhalb des Repos, Zeichen gezählt; Ergebnis 469 Befunde.
Die Python-Zählung in Zeichen ohne Raw-String-Ausnahme kommt auf 473 Zeilen (67 über 140, die längste hat 176). Die
Zahl im Bestand oben (326 bis 343) ist überholt, weil seither Code dazukam; die Messung ist die Quelle. Größte
Konzentration: `OrderProcessor.kt` 64, `KeycloakTarget.kt` 41, `RulePackageCatalog.kt` 35, `PostgresStores.kt` 31,
`PackageApprovals.kt` 27.

**Vorgehen:** ein Zug auf `main` mit einem Umbruch-Werkzeug im Scratchpad (nicht im Repo) und Handnacharbeit; Parameter
und Argumente je Zeile mit Schlusskomma, Verkettungen vor dem Punkt, Bedingungen hinter `||`/`&&`, lange
Zeichenketten an Leerzeichen mit `+` (derselbe konstante Wert), Kommentare an Wortgrenzen, einzeilige KDoc-Blöcke
als mehrzeilige. Kein Literal wird verändert.

**Wächter „Umbruch ändert nichts“** (Scratchpad, nicht im Repo): je Datei Fassung vor und nach dem Umbruch
vergleichen, Leerraum außerhalb von Zeichenketten entfernt, hinzugefügte Schlusskommas vor `)`, `]`, `}` und
Zeichenketten-Fugen `" +` entfernt, Kommentare getrennt nach Entfernen von Leerraum, `*` und `/`; Ergebnis 55 von 55
Dateien gleich. Der Wächter ist rot gesehen: Ein Leerzeichen in einer umbrochenen Zeichenkette (`ist mehr` zu
`istmehr`) färbt ihn rot.

**Mutationsprobe:** keine; der Slice schafft kein Verhalten und keinen neuen Wächter im Repo, die bestehenden Tests
sind der Beweis. Die Regel `MaxLineLength` schaltet dieser Slice nicht ein (siehe §1, „Ausdrücklich NICHT“); sie
ist Sache des Slice zur Umsetzung der Entscheidung zu den Detekt-Regeln, die
[ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) als `Proposed` führt.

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
- Die Prüfmenge ist entschieden (§1) — **Ausgang:** entfallen, der Architect nimmt die Referenzanwendung heraus.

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
