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

- [x] **(1)** Alle Zeilen der Prüfmenge sind höchstens 120 Zeichen lang, in kleinen, reviewbaren Gruppen (je Datei
      oder je Modul ein Commit), mit einem Umbruch-Werkzeug im Scratchpad und anschließender Handnacharbeit, ohne
      Verhaltensänderung. Die Messung ist Detekt `MaxLineLength` 120 als reine Messung (CLI-Lauf wie in `slice-099`,
      nicht im Gate); die Einstellungen `excludeImportStatements`, `excludePackageStatements` und
      `excludeCommentStatements` werden vor dem ersten Umbruch aus der gepinnten Version gelesen und mit ihrem Wert im
      Slice festgehalten (Vorschlag: Import und Package ausgenommen, Kommentare nicht). Lange Zeichenketten werden an
      Fugen umbrochen, die den Wert nicht ändern. *(Wortlaut „von Hand“ vor der Closure auf §3 angeglichen,
      Verifikation V-4; §7.)*
- [x] **(2)** Verhaltensgleichheit: `make test` grün (alle Test-Tasks, auch die mit neuem Stempel); ein Vergleich der
      Klassendateien vor und nach dem Umbruch (Bytecode ohne Zeilennummern) nur, wenn er mit den gepinnten Werkzeugen
      ohne neue Abhängigkeit machbar ist, sonst benennt §7, dass er fehlt und warum. *(Der Vergleich war machbar und ist
      in der Verifikation gefahren, §3.)*
- [x] **(3)** Messung nach dem Umbruch: 0 Zeilen über 120 Zeichen in der Prüfmenge; die Zahl und der Zählweg stehen in
      §7 (eine kleine Zahl braucht keine Beleg-Datei).
- [x] `make gates` grün (Closure-Lauf auf `706b447a`, §7).
- [x] Review durchgeführt, Report unter `docs/reviews/` (`.harness/skills/reviewer.md`), kein Self-Review
      (`docs/reviews/2026-12-03-slice-111.md`, `9d6bdb18`).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist: nicht berührt (§7).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung angefallen ist ebenfalls eine
      Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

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
Parameter und Argumente je Zeile mit Schlusskomma, sofern die Grenze von `LongMethod` (60 Zeilen) es zulässt: an
`ObjectComponent.write` ist belegt, dass je Zeile `MAX_LINES_PER_FUNCTION` rot färbte (Probe der Verifikation); an den
übrigen rund 25 gepackten Stellen (Review F-4) ist es einzeln nicht geprüft (§6). Verkettungen vor dem Punkt,
Bedingungen hinter `||`/`&&`, lange Zeichenketten an Leerzeichen mit `+` (derselbe konstante Wert), Kommentare an
Wortgrenzen, einzeilige KDoc-Blöcke als mehrzeilige. Kein Literal wird verändert. Ein Fehler des Werkzeugs betraf ein
Schlusskomma in einer Gruppierungsklammer (§7).

**Beleg für „Verhalten gleich“ ist der Wächter, nicht die Tests.** Der Wächter („Umbruch ändert nichts“, Scratchpad,
nicht im Repo) vergleicht je Datei die Fassung vor und nach dem Umbruch: Leerraum außerhalb von Zeichenketten entfernt,
hinzugefügte Schlusskommas vor `)`, `]`, `}` und Zeichenketten-Fugen `" +` entfernt, Kommentare getrennt nach Entfernen
von Leerraum, `*` und `/`. Ergebnis: 55 von 55 Dateien gleich (46 davon geändert); der Reviewer hat den Wächter
unabhängig nachgebaut und kommt auf 46 von 46. Der Wächter ist rot gesehen (ein Leerzeichen in einer umbrochenen
Zeichenkette färbt ihn rot; der Reviewer fand mit ihm 19 von 19 Mutationen). Die Tests tragen den Umbruch nur an
8 von 18 verhaltensändernden Mutationen des Reviewers; die zehn blinden Stellen sind Lücken der Testabdeckung, die
dieser Slice nicht schließt (§6). Der Wächter liegt nicht im Repo, und sein Beleg gilt nur für diesen Diff: Ein
Umbruch-Slice ist einmalig, deshalb kommt kein Skript ins Repo und kein künftiger Wächter daraus.

**Klassendateien:** Der Vergleich übersetzter Klassen aus DoD (2) war machbar und ist gefahren, in der Verifikation
(`docs/reviews/2026-12-03-slice-111-verifikation.md`): Der Wrapper `gradlew` mit den Optionen von
`tools/repo/gradle.sh` übersetzt die Hauptquellen beider Stände in je 31 Sekunden, `javap -c -p` (ohne `-l`, also ohne
Zeilennummern) liegt in der gepinnten JDK. Ergebnis: 337 Klassen in 15 Modulen, 324 gleich im Wortlaut von `javap`;
13 weichen ab. Nach einem Normalisierer sind 12 gleich (zusätzliche `nop` an Zeilenwechseln inline expandierter
Funktionen, verschobene Slot-Nummern und Sprungziele, `?.` über einen Zeilenwechsel, `ldc_w` statt `ldc`); die
dreizehnte, `ProcessKernel`, hat `ifnonnull` im Basisstand und `ifnull` plus `goto` nach dem Umbruch, von Hand gelesen
mit gleicher Semantik. Die Klassen der Referenzanwendung (13) sind bytegleich. Aussage: gleich bis auf Formen, die der
Übersetzer aus der Zeilenlage ableitet. **Grenze:** Der Normalisierer ist ein Scratchpad-Werkzeug der Verifikation,
nicht im Repo; er nummeriert Slots nach Erstauftreten und könnte den Tausch zweier gleichartiger lokaler Variablen
übersehen; die Erklärungen der Formen sind aus den Unterschieden gelesen, nicht aus dem Übersetzer belegt.

**Mutationsprobe:** keine am Repo-Code; der Slice schafft kein Verhalten und keinen neuen Wächter im Repo. Die Regel
`MaxLineLength` schaltet dieser Slice nicht ein (siehe §1); sie ist Sache des Slice zur Umsetzung der Entscheidung zu
den Detekt-Regeln, die [ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) als `Proposed`
führt.

**Beleg-Stand:** Der Umbruch liegt auf `main` in den Commits `slice-111: <modul>: …` (`git log --oneline
--grep=slice-111`), der Plan-/Stempel-Commit ist `e150ffcb`. Der Beleg des Bauers („`make gates` und die drei
Durchstiche grün“) lief auf `6f1aa6ed`, den der folgende Rebase ersetzte: Der Commit liegt im Objektspeicher der
Arbeitsbäume, ist aber kein Vorfahr von `origin/main` und liegt auf keinem Zweig des Remote, ein frischer Klon kann ihn
nicht nachfahren. Der Beleg dieser Closure ist ein neuer Lauf auf `706b447a`, einem Vorfahr von `origin/main` (§7).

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

- Merge-Konflikte mit parallelen Slices in denselben Dateien — **Ausgang:** entfallen. Der Umbruch lief in 15 Commits
  auf `main`; der Diff gegen die Basis enthält allein die 46 Dateien (Verifikation, „Plan §3 gegen den Diff“), Code
  anderer Slices kam in der Prüfmenge nicht dazu, und kein Konflikt ist aufgetreten.
- Viele Test-Task-Stempel ändern sich — **Ausgang:** eingetreten, ohne Folge. 28 Stempel (14 Projekte mit Tests, je
  zwei JDKs) änderten sich mit dem Eingang; keiner ist von Hand geschrieben: Der Closure-Lauf nahm 26 der 28 Einheiten
  über den Stempel (`uebernommen`), zwei fuhr die Stichprobe (`stichprobe`), alle `PASS`; `stempel-check` grün.
- Zeichenketten und Kommentare über 120 Zeichen: Eine Zeichenkette darf ihren Wert nicht ändern, ein Kommentar
  seinen Wortlaut nicht (§3.7) — **Ausgang:** entfallen. Kein Fall blieb stehen: 0 Zeilen über 120 in 55 Dateien; der
  Token-Vergleich (Wächter, Review, Verifikation) fand 46 von 46 Dateien gleich, der Kommentarwortlaut ist gleich.
- Der Zählweg weicht ab (326 bis 343) — **Ausgang:** entfallen, mit Punkt (1) geklärt: Der Messbericht zählte vor
  neuem Code, der Bestand am 2026-12-03 sind 469 Zeilen (Detekt) bzw. 473 (Python, ohne Raw-String-Ausnahme) in 46 von
  55 Dateien (§3).
- Die Prüfmenge ist entschieden (§1) — **Ausgang:** entfallen, der Architect nimmt die Referenzanwendung heraus.
- Zehn von 18 verhaltensändernden Mutationen des Reviewers an umbrochenen Stellen bleiben mit den Tests grün
  (Beispiele: `OBJECT_CREATE` zu `OBJECT_UPDATE` im umbrochenen `authorize`, `forUpdate = true` zu `false`,
  `LockMode.EXCLUSIVE` zu `SHARED`, ein Leerzeichen in einer SQL-Fuge, `.replace("+", "%20")` entfernt): Lücken der
  Testabdeckung, die dieser Slice nicht schließt; für diesen Diff trug der Wächter (§3), den Bytecode der
  Klassenvergleich. **Ausgang:** weiter offen, im Register als `BEO-ALL/tragende-stelle-ohne-fall`
  (`evidence/slice-111.md`). Träger der Fälle sind die Zeilen der Roadmap, die die Module führen: `wave-003-persistenz`
  (`blf-persistence-postgresql`, `blf-engine`), `wave-004-kern` (`blf-process`) und `wave-005-iam`
  (`open-iam-provisioning`). **Ohne Träger** bleibt der Connector für Keycloak (`open-iam-connector-keycloak`, M16 und
  die `Grants`): keine Zeile der Roadmap führt ihn ausdrücklich; diese Closure legt dafür keinen Slice an (Auftrag),
  die Entscheidung liegt beim Operator (§7). Trigger: ein Umbruch oder eine Änderung an diesen Stellen.
- Der Klassenvergleich aus DoD (2) fehlt — **Ausgang:** entfallen, er ist gefahren (§3, Verifikation): 337 Klassen,
  12 von 13 abweichenden nach Normalisierung gleich, `ProcessKernel` von Hand gelesen.
- SQL-Zeichenketten sind mitten im Ausdruck gebrochen (etwa `table_name " + "= ?`): eine Lesbarkeitsgrenze, kein Fehler
  (Review F-3) — **Ausgang:** entfallen. Der Wert ist gleich (Wächter, Klassenvergleich); was bleibt, ist eine
  Lesbarkeitsform ohne Wirkung auf Verhalten, die jeder Umbruch einer SQL-Zeichenkette an einer Fuge hat.
- Gepackte Argumente an rund 25 Stellen statt je Zeile (Review F-4) — **Ausgang:** entfallen. Die Grenze von
  `LongMethod` ist an `ObjectComponent.write` belegt (je Zeile: `MAX_LINES_PER_FUNCTION` rot); an den übrigen Stellen
  ist sie einzeln nicht geprüft, aber die Form ist eine Stilfrage ohne Wirkung auf Verhalten, und `make solid-check` in
  `make gates` hält die Schwelle.
- Funktionslängen nähern sich `LongMethod` (60 Zeilen), etwa `ObjectComponent.write` und `PostgresStores.append`
  (Review F-7) — **Ausgang:** entfallen. Ein Überschreiten färbt `make solid-check` und damit `make gates` rot, ohne
  dass jemand es bemerken müsste; die Annäherung allein ist kein Risiko, das einen Träger braucht. Der Bestand unter
  den Schwellen gehört `slice-064` in `open/`.
- Die Regel `MaxLineLength` ist nicht eingeschaltet (§1) — **Ausgang:** weiter offen; Träger ist der Halbsatz in der
  Zeile von `wave-008-release` in der [Roadmap](../in-progress/roadmap.md) (§7), Trigger
  [ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) `Accepted`. Bis dahin hält allein das
  Review die Zeilenlänge.

Grenzen des Belegs (Review und Verifikation):

- Der Wächter und der Normalisierer des Klassenvergleichs sind Scratchpad-Werkzeuge ohne Platz im Repo: Der Reviewer
  baute den Wächter unabhängig nach (46 von 46), die Verifikation einen eigenen Lexer (46 von 46) und den Normalisierer;
  „Normalisierer“ ist das eigene Werkzeug der Verifikation, kein geprüfter Dritter (§7).
- Review und Verifikation liefen auf derselben Maschine in anderem Kontext (Modul 8); die Closure ist keine
  Review-Rolle für ihre eigene Notiz.

## 7. Closure-Notiz

**Vorbehalt:** Review (`docs/reviews/2026-12-03-slice-111.md`, `9d6bdb18`, 0 HIGH, 1 MEDIUM, 1 LOW, 5 INFO) und
Verifikation (`docs/reviews/2026-12-03-slice-111-verifikation.md`, `706b447a`, 0 HIGH, 1 MEDIUM, 3 LOW, 4 INFO) liefen
auf derselben Maschine in anderem Kontext (Modul 8). Diese Notiz hat keinen Reviewer: kein Reviewer der eigenen
Notiz. Die Nacharbeit nach dem Review (`467b73e2`, nur Plan und Doku) hat die Verifikation gelesen; die Nachzüge dieser
Closure (V-2 bis V-7, §2, §3, §6, §8) liest niemand außer dem Planner.

- **Was hat funktioniert:** Der Umbruch lief in 15 Commits je Modul; 46 von 55 Dateien geändert, nichts außerhalb von
  `src/main` und den 28 Stempeln. Der Wächter („Umbruch ändert nichts“, Scratchpad) war rot gesehen und fand 19 von 19
  Mutationen des Reviewers; zwei weitere Lexer (Review, Verifikation) kamen unabhängig auf 46 von 46 Dateien gleich.
  Die Verifikation fuhr den Klassenvergleich, den der Plan als „nicht gesucht“ führte: 337 Klassen in 15 Modulen,
  13 weichen im Wortlaut von `javap -c -p` ab, 12 davon nach Normalisierung gleich, `ProcessKernel` von Hand
  (`ifnonnull` gegen `ifnull` plus `goto`, gleiche Semantik), die Referenzanwendung bytegleich.
- **Was ging anders als geplant:**
  - Der Bestand war überholt: 469 Zeilen (Detekt) bzw. 473 (Python) in 46 von 55 Dateien statt 326 bis 343 in 47 des
    Messberichts, weil seither Code dazukam; die Messung gilt, nicht die Zahl des Berichts.
  - Werkzeugfehler im Umbruch-Werkzeug: ein Schlusskomma in der Gruppierungsklammer. Und an
    `ObjectComponent.write` verbot die Grenze von `LongMethod` die Form „je Zeile“, die der Plan vorgab (Review F-4,
    Verifikation V-7).
  - Die Tests tragen „Verhalten gleich“ nicht: Sie sind an zehn von 18 verhaltensändernden Mutationen blind. Der
    Wächter, nicht die Tests, trägt die Gleichheit; der Klassenvergleich trägt sie ein zweites Mal.
  - Der Plan führte den Klassenvergleich als „nicht gesucht“, obwohl die Bedingung der DoD („machbar mit den gepinnten
    Werkzeugen ohne neue Abhängigkeit“) erfüllt war (31 Sekunden je Stand); die Verifikation zog ihn nach (V-2).
  - Der Beleg des Bauers lief auf `6f1aa6ed`, keinem Vorfahr von `origin/main` (Review F-5, V-6); der Plan nannte ihn
    „auf `main` nicht auflöst“, richtig ist „liegt nicht auf `main`“ (§3 berichtigt).
  - Der Betreff von `467b73e2` hat 146 Zeichen (V-8). Genannt, nicht geändert, der Commit ist gepusht.
- **Präzisierungen vor der Closure:** DoD (1) sagte „von Hand“, §3 beschreibt ein Umbruch-Werkzeug mit Handnacharbeit
  (V-4): DoD angeglichen. §3, §6 und §8 sagen den Klassenvergleich nach (V-2). Die Grenzen aus Review F-1 und F-6 zogen
  von §8 nach §6 mit je einem Ausgang (V-3). F-4 ist in §3 und §6 behandelt (V-7).
- **Beleg (V-1):** `make gates`, `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`, je
  Exit 0, im Closure-Arbeitsbaum auf `706b447a` (Vorfahr von `origin/main`, Arbeitsbaum sauber vor und nach den Läufen),
  nacheinander, Docker frei vor dem Start: `make gates` 58 s, `make durchstich` 18 s, `make durchstich-keycloak` 39 s,
  `make durchstich-ganzer-weg` 32 s. Das Gate nahm die Test-Einheiten über den Stempel (28 Stempel `PASS`, zwei als
  Stichprobe gefahren): ein Lauf von `make test` an dieser Stelle belegt die Stempel und deren Stichprobe, nicht jeden
  Test-Task neu; die Verifikation fuhr zwei Module je zwei JDKs selbst (33 und 227 Tests, 0 Fehler).
- **Messung (DoD 3):** 0 Zeilen über 120 Zeichen in den 55 Dateien der Prüfmenge. Zählweg: Python in Zeichen, jede
  Zeile aller 55 Dateien aus `git ls-files` (`src/main` unter `blf/` und `iam/`), Importe und `package` mitgezählt,
  ohne Ausnahme für Raw-Strings (strenger als Detekt); längste Zeile 120. Vorher 473 (Python) bzw. 469 (Detekt
  2.0.0-alpha.6, Standardwerte der gepinnten Version).
- **Doku-Update:** nein. Kein öffentlicher Vertrag berührt, keine Zeile von `harness/README.md` §Sensors, kein Target;
  der Roadmap-Halbsatz unten ist ein Träger für eine spätere Regel, kein Vertrag.
- **Roadmap (Entscheid):** kein neuer Slice für das Einschalten von `MaxLineLength`. Der Halbsatz steht in der Zeile
  von `wave-008-release` der [Roadmap](../in-progress/roadmap.md): „schaltet `MaxLineLength` 120 ein, sobald
  [ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) angenommen ist; Nachweis im Slice;
  Trigger: `Accepted` dieser ADR“. **Wahl:** keine Zeile nennt die ADR
  (`grep`), `slice-064` ist wellenlos und steht nur im Drift-Log; `wave-001-geruest-und-gates` liegt in `done/`; also
  `wave-008-release`. Der Operator kann die Zeile ändern. Bis zur Annahme der ADR hält allein das Review die Regel;
  ein Satz zur Zeilenlänge von Kotlin steht weder in `.claude/commands/implement-slice.md` noch im Reviewer-Skill und
  ist hier nicht geändert, nur genannt.
- **Register auf `dod-sagt-ungebautes-zu` geprüft:** trifft nicht. Der Plan führt keine Liste „Benannt statt gebaut“,
  keine DoD-Zeile sagt zu, was dort steht (Verifikation, Abschnitt „Abgleich“). V-4 (DoD „von Hand“ gegen §3) ist
  eine DoD-Zeile gegen den Plan, kein Fall der Klasse; kein Eintrag.
- **Steering-Loop-Eintrag:** Benannte Lücke, kein verkörperter Sensor und keine geschärfte Regel: Ein Umbruch-Slice
  trägt „Verhalten gleich“ am Wächter außerhalb des Repos; die Tests sind an zehn von 18 Mutationen blind, und der
  Klassenvergleich (`javap -c -p` beider Stände, 31 s je Stand mit den gepinnten Werkzeugen) war machbar und stand
  doch als „nicht gesucht“ im Plan. Beides bleibt ein Scratchpad-Werkzeug; im Repo liegt weder ein Wächter noch ein
  Skript, und kein Kommando des Repos schreibt vor, dass ein Umbruch den Klassenvergleich fährt. Das ist gezählt
  (Register unten), nicht verkörpert. **Grenze der Notiz:** Der Normalisierer des Klassenvergleichs ist das eigene
  Werkzeug der Verifikation (§6); die Gleichheit trägt zusammen mit dem Token-Vergleich.
- **Beobachtungs-Register (`../observations/`):** drei vorhandene Klassen zitiert, je eine Datei
  `evidence/slice-111.md`, kein Pfad neu: `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1: zehn Mutationen an
  umbrochenen Stellen bei grünen Tests), `BEO-ALL/bestandszahl-ohne-pruefung` (Plan nannte 326 bis 343 in 47 Dateien,
  Messung 469 bzw. 473 in 46; Review F-2) und `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Beleg auf `6f1aa6ed`,
  Review F-5, Verifikation V-6/V-1). Alle drei stehen auf `verkörpert`; die Schwelle 3× ist für sie kein Auslöser eines
  Lese-Schritts. Nicht eingetragen, weil einmalig und ohne Klasse im Register: Werkzeugfehler des Umbruch-Werkzeugs
  (Schlusskomma), DoD-Bedingung „machbar“ im Plan als „nicht gesucht“ geführt (Review-Klasse „DoD-Alternative offen bis
  Closure“); sie stehen hier, Zähler 0.
- **Folge-Slices:** keiner angelegt. Offen ohne Träger: der Connector für Keycloak bei den zehn blinden Mutationen
  (§6); zu entscheiden hat der Operator (eigener Slice in `open/` oder eine Zeile in `wave-006-adapter`). Für alles
  Übrige trägt eine Wellen-Zeile, `slice-064` oder die ADR (§6).
- **Risiken aus §6:** Ausgang je Risiko gesetzt: acht entfallen, eines eingetreten ohne Folge, zwei weiter offen
  (Mutationen, `MaxLineLength`), eines davon teils ohne Träger (Keycloak-Connector, siehe oben).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine einschlägige gefunden.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF. Die Grenzen aus Review und Verifikation stehen mit
ihrem Ausgang in §6.
