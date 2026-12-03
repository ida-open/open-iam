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
höchstens 120 Zeichen umbrochen, ohne Verhalten zu ändern. Grund ist die Lesbarkeit. Der Slice schaltet die Regel
`MaxLineLength` (120) nicht ein; der Umbruch ist ihre Voraussetzung, ohne ihn bräuchte sie eine lange Ausnahmeliste.
Träger der Regel ist ein Halbsatz der Roadmap, den der Planner in der Closure setzt: „schaltet `MaxLineLength` 120
ein, sobald
[ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md)
angenommen ist; Nachweis im Slice; Trigger: `Accepted` dieser ADR“. Bis dahin hält allein das Review die
Zeilenlänge.

**Bestand (gemessen am 2026-12-03, Zählweg und Zahlen in §3):** 469 Zeilen über 120 Zeichen in 46 von 55 Dateien der
Prüfmenge; der [Messbericht](../../adr/belege/0014/solid-messung/README.md) §4 nannte 326 bis 343 in 47 Dateien, weil
seither Code dazukam.

**Prüfmenge:** `src/main` unter `blf/` und `iam/` (55 Dateien). Die Referenzanwendung gehört nicht dazu, sie ist kein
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

**Vorgehen:** ein Zug auf `main` mit einem Umbruch-Werkzeug im Scratchpad (nicht im Repo) und Handnacharbeit;
Parameter und Argumente je Zeile mit Schlusskomma, außer wo die Grenze von `LongMethod` (60 Zeilen) es verbietet,
Verkettungen vor dem Punkt, Bedingungen hinter `||`/`&&`, lange Zeichenketten an Leerzeichen mit `+` (derselbe
konstante Wert), Kommentare an Wortgrenzen, einzeilige KDoc-Blöcke als mehrzeilige. Kein Literal wird verändert.

**Beleg für „Verhalten gleich“ ist der Wächter, nicht die Tests.** Der Wächter („Umbruch ändert nichts“, Scratchpad,
nicht im Repo) vergleicht je Datei die Fassung vor und nach dem Umbruch: Leerraum außerhalb von Zeichenketten entfernt,
hinzugefügte Schlusskommas vor `)`, `]`, `}` und Zeichenketten-Fugen `" +` entfernt, Kommentare getrennt nach Entfernen
von Leerraum, `*` und `/`. Ergebnis: 55 von 55 Dateien gleich (46 davon geändert); der Reviewer hat den Wächter
unabhängig nachgebaut und kommt auf 46 von 46. Der Wächter ist rot gesehen (ein Leerzeichen in einer umbrochenen
Zeichenkette färbt ihn rot; der Reviewer fand mit ihm 19 von 19 Mutationen). Die Tests tragen den Umbruch nur an
8 von 18 verhaltensändernden Mutationen des Reviewers; die zehn blinden Stellen sind Lücken der Testabdeckung, die
dieser Slice nicht schließt (§6). Der Wächter liegt nicht im Repo, und sein Beleg gilt nur für diesen Diff: Ein
Umbruch-Slice ist einmalig, deshalb kommt kein Skript ins Repo und kein künftiger Wächter daraus.

**Klassendateien:** Der Vergleich übersetzter Klassen aus DoD (2) ist nicht gefahren. Er brauchte den Übersetzungslauf
beider Stände mit Entfernen der Zeilennummern-Tabellen; ein Weg mit den gepinnten Werkzeugen ohne neue Abhängigkeit ist
nicht gesucht worden. Der Wächter ersetzt ihn für diesen Diff (§6).

**Mutationsprobe:** keine am Repo-Code; der Slice schafft kein Verhalten und keinen neuen Wächter im Repo. Die Regel
`MaxLineLength` schaltet dieser Slice nicht ein (siehe §1); sie ist Sache des Slice zur Umsetzung der Entscheidung zu
den Detekt-Regeln, die [ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) als `Proposed`
führt.

**Beleg-Stand:** Der Umbruch liegt auf `main` in den Commits `slice-111: <modul>: …` (`git log --oneline
--grep=slice-111`), der Plan-/Stempel-Commit ist `e150ffcb`. `make gates` und die drei Durchstiche liefen grün auf
Commit `6f1aa6ed`, den der folgende Rebase ersetzte und der auf `main` nicht auflöst; `git diff --stat 6f1aa6ed
e150ffcb -- iam blf stempel` ist leer, Quellen und Stempel sind gleich, seither kam nur Markdown dazu.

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
- Zehn Mutationen des Reviewers an umbrochenen Stellen bleiben mit den Tests grün (Beispiele: `OBJECT_CREATE` zu
  `OBJECT_UPDATE` im umbrochenen `authorize`, `forUpdate = true` zu `false`, `LockMode.EXCLUSIVE` zu `SHARED`, ein
  Leerzeichen in einer SQL-Fuge, `.replace("+", "%20")` entfernt): Lücken der Testabdeckung, die dieser Slice nicht
  schließt; für diesen Diff trägt der Wächter (§3) — **Ausgang:** weiter offen als Grenze; Trigger: ein Umbruch oder
  eine Änderung an diesen Stellen. Träger der Fälle sind die Zeilen der Roadmap, die die Module führen:
  `wave-003-persistenz` (`blf-persistence-postgresql`, `blf-engine`), `wave-004-kern` (`blf-process`) und
  `wave-005-iam` (`open-iam-provisioning`); den Connector für Keycloak führt keine Zeile ausdrücklich, dafür gibt es
  keinen Träger.
- Der Klassenvergleich aus DoD (2) fehlt (§3) — **Ausgang:** weiter offen als Lücke; Trigger: ein Weg zum Vergleich
  ohne neue Abhängigkeit.
- SQL-Zeichenketten sind mitten im Ausdruck gebrochen (etwa `table_name " + "= ?`): eine Lesbarkeitsgrenze, kein
  Fehler; der Wert ist gleich (Wächter) — **Ausgang:** hingenommen.
- Funktionslängen nähern sich `LongMethod` (60 Zeilen), etwa `ObjectComponent.write` und `PostgresStores.append` —
  Beobachtung ohne Träger; Trigger: ein `FAIL` von `LongMethod`.
- Die Regel `MaxLineLength` ist nicht eingeschaltet (§1) — **Ausgang:** weiter offen; Träger ist der Roadmap-Halbsatz
  der Closure, Trigger [ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) `Accepted`.
