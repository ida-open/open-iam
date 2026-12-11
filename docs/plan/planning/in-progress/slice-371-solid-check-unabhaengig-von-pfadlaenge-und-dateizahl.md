# Slice slice-371: `make solid-check` unabhängig von Pfadlänge und Dateizahl

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — keine offene Welle trägt die Gates selbst; die
Welle verlangt `make gates` grün auf `main` und lässt mit ihren Fällen die Prüfmenge wachsen, die das Gate bricht
(Begründung in [Welle §4](../wave-011-testabdeckung.md#4-slices-in-dieser-welle)).

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md)

**Berührte Spec-Stellen:** SPEC-081 (Exit-Codes, „fehlende Tools … dürfen nicht als Erfolg gelten“) · SPEC-077 und
SPEC-111 (Regeln, unverändert) · SPEC-080 (Ausnahmen, unverändert) · SPEC-121 Nr. 4 (Exit 2). Vertrag des Gates:
[`harness/sensors/solid-check.md`](../../../../harness/sensors/solid-check.md).

**Verantwortlich:** Claude (Zweig `slice-371`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Prüfer von `make solid-check` übergibt Detekt die Prüfmenge so, dass weder die Pfadlänge des
Arbeitsbaums noch die Zahl der Kotlin-Dateien an eine Grenze des Betriebssystems stößt; Befunde, Bericht und Exit-Codes
bleiben dieselben.

**Befund** (W-3 aus dem Report `2026-12-11-slice-330-verifikation-r2.md` unter `docs/reviews/` auf Zweig `slice-330`,
das Wesentliche hier): `tools/repo/solid/pruefer/detekt/build.gradle.kts` übergibt Detekt alle Kotlin-Pfade als **ein**
`--input`-Argument, mit `:` verbunden, jeder absolut mit der Wurzel davor. Linux begrenzt ein einzelnes Argument auf
131072 Bytes (`MAX_ARG_STRLEN`); darüber startet die JVM nicht, `make solid-check` endet mit Exit 2 und damit
`make gates`. Die Länge wächst mit Dateizahl × (Länge der Wurzel + Pfad). Zählung des Planners am Stand `e3fd19785`
(`git ls-files` wie `tools/repo/solid-check.sh`, ohne Lauf des Werkzeugs): 893 Kotlin-Dateien; Argument im Hauptklon
`/Development/ida-open/open-iam` 121499 Bytes, im Arbeitsbaum `open-iam-plan-371` 129536 Bytes. Je Zeichen der Wurzel
kommen 893 Bytes hinzu: Ein Arbeitsbaum `open-iam-slice-<NNN>` liegt nach dieser Zählung rund 132200 Bytes und damit
schon heute über der Grenze (die Verifikation maß im Arbeitsbaum von `slice-330` 898 Pfade mit 131107 Bytes; die
Abweichung klärt der Implementer mit der Liste, die das Skript wirklich schreibt); im Hauptklon reicht der Rest für
etwa 60 weitere Dateien. Jeder parallele Lauf nach `AGENTS.md` §6 ist damit
blockiert; die Modul-Slices aus `wave-011-testabdeckung` lassen die Prüfmenge weiter wachsen.

**Optionen** — die Wahl trifft der Implementer und nennt sie mit Begründung in §3, bevor er Code schreibt. Braucht die
Wahl eine Entscheidung mit Architektur-Wirkung (etwa eine Änderung der Prüfmenge oder ein anderes Werkzeug), ist das
eine ADR und die Rückführung aus §4.

- **(a) Argumentdatei** (`@datei`, Expansion durch den Argument-Parser von Detekt, in 1.x JCommander): hebt die Grenze
  ganz auf, die Liste steht in einer Datei wie die von Konsist (`solid.liste`). Trade-off: Ob die gepinnte Version
  `2.0.0-alpha.6` (`gradle/libs.versions.toml`) das kann, ist offen; der Implementer prüft es am Werkzeug, nicht an der
  Doku der 1.x. Die Expansion trennt in der Datei womöglich an Leerraum; Pfade mit Leerzeichen bekommen dann einen
  Fall oder eine Abweisung wie heute `:`.
- **(b) relative Pfade** (Wurzel ist `workingDir` und `--base-path`): kleinster Diff, die Wurzel fällt aus der Länge.
  Trade-off: verschiebt die Grenze nur — die Dateizahl bleibt der Treiber; bei rund 100 Bytes je Pfad bricht das Gate
  wieder bei etwa 1300 Dateien. Allein gewählt, braucht sie einen Trigger in §6.
- **(c) Verzeichnisse statt Dateiliste**, mit Ausschlüssen: kurze Eingabe, unabhängig von der Dateizahl. Trade-off:
  Detekt bestimmt dann die Prüfmenge selbst; ignorierte und nicht versionierte Dateien, `docs/`, `tools/`, `.harness/`
  und Build-Verzeichnisse müssen genau so herausfallen wie bei `git ls-files -co --exclude-standard`, sonst prüft das
  Gate eine andere Menge als Konsist (`Suppression.java` liest genau die Liste). Ausschlüsse über die
  Detekt-Konfiguration sind nach dem Vertrag des Gates Exit 2; sie müssten Argumente sein. Zwei Wege zur Prüfmenge
  driften.
- **(d) mehrere Detekt-Läufe über Teilmengen**, jede unter der Grenze: kein Wechsel der Übergabeform. Trade-off: mehrere
  JVM-Starts (Dauer, `make gates` steht unter dem Trigger von
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)), mehrere `detekt.xml` sind zu einer
  zusammenzuführen, der Schnitt der Teilmengen hängt selbst an einer Byte-Rechnung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Regelmenge, Schwellen (`tools/repo/solid/detekt.yml`, SPEC-178 bis SPEC-181) und Ausnahmen
  (`tools/repo/solid/ausnahmen.txt`) — der Slice ändert die Übergabe, nicht was geprüft wird; jede Lockerung braucht
  eine ADR (`AGENTS.md` §3.6).
- Keine Änderung der Prüfmenge (welche Dateien `tools/repo/solid-check.sh` wählt) — sie ist Vertrag des Gates; nur die
  Form, in der sie Detekt erreicht, wechselt. Option (c) muss genau diese Menge erzeugen.
- Keine Pfade mit `:` oder Zeilenumbruch — `tools/repo/solid-check.sh` weist sie vorher ab, das bleibt; ob die gewählte
  Form `:` danach zulassen könnte, ist ein anderer Vorgang.
- Kein Wechsel der Detekt-Version — ein neuer Pin ist eine eigene Änderung mit Prüfsummen und Herkunftsprüfung nach
  `AGENTS.md` §3.1; trägt nur eine andere Version Option (a), geht die Frage an den Menschen (Rückführung §4).
- Keine Änderung an `make architecture-check` und den übrigen Gates — ob dort dieselbe Grenze droht, ist eine
  Beobachtung für §7, kein Gegenstand.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung):
      Ein Beispiel unter `tools/repo/solid/fixtures/` oder ein Lauf in `make solid-fixtures` belegt eine Eingabe, deren
      Übergabe nach der heutigen Form über 131072 Bytes läge (etwa eine lange Wurzel oder eine erzeugte Liste), und
      liefert denselben Befund wie dieselbe Prüfung mit kurzer Eingabe. Der Lauf wird rot, wenn die Übergabe auf die
      heutige Form (ein Argument) zurückgeht (Gegenprobe, Ergebnis in §3).
- [x] Die Befundmenge auf `main` ist unverändert: `befunde.txt` und `solid-check.json` aus `make solid-check` vor und
      nach dem Diff am selben Stand der Quellen sind gleich (als Multimenge; Vergleich und Stand in §3).
- [x] `make gates` ist in einem Arbeitsbaum `/Development/ida-open/open-iam-slice-371` grün (heute dort rot, §1).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: [`harness/sensors/solid-check.md`](../../../../harness/sensors/solid-check.md) (Prüfer, Beispiele,
      Grenze — der Satz zu „Pfad mit `:`“ bleibt richtig) und die Zeile von `make solid-check` und `make solid-fixtures`
      in `harness/README.md` §Sensors im selben Commit (`AGENTS.md` §4); der Stempel von `fixtures-solid-check` entsteht
      allein durch den Lauf (`AGENTS.md` §3.8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/solid/pruefer/detekt/build.gradle.kts` | update | Übergabe der Prüfmenge an Detekt nach der gewählten Option aus §1; Kommentar zu `:` nachziehen |
| `tools/repo/solid-check.sh` | update | Exit 2 vor den Werkzeugen auch für Leerraum in einem Pfad der Prüfmenge und für `:` oder Leerraum in der Wurzel; die Argumentdatei trennt an Leerraum (unten). `tools/repo/gradle.sh` bleibt unverändert |
| `tools/repo/solid-fixtures.sh`, `tools/repo/solid/fixtures/` | update | Liefer-Punkt 1 nach [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung): Eingabe über der Grenze (Boundary), gleicher Befund (Happy), Gegenprobe mit der heutigen Form (Negative) |
| [`harness/sensors/solid-check.md`](../../../../harness/sensors/solid-check.md), `harness/README.md` §Sensors | update | Doku-Update der DoD |
| `tools/repo/environment-inventory.txt` | update | `tar` und `ln` nennen `tools/repo/solid-fixtures.sh` als Nutzer (Teil (4) kopiert die Wurzel mit `tar` und legt Verknüpfungen an) |

Der Implementer ergänzt vor dem Code: gewählte Option mit Begründung (bei (a) der Beleg, dass die gepinnte Version
`@datei` expandiert, am Werkzeug geprüft), den Weg zur langen Eingabe im Beispiel und den Stand, an dem er die Berichte
vor und nach dem Diff vergleicht. Die Zählung aus §1 wiederholt er am Start-Stand.

**Ergänzung des Implementers (vor dem Code):**

- **Zählung am Start-Stand `c97ee46f0`** (Liste wie `tools/repo/solid-check.sh`, Dateien, die es gibt): 893
  Kotlin-Dateien; das `--input`-Argument ist im Hauptklon 121499 Bytes, im Arbeitsbaum
  `/Development/ida-open/open-iam-slice-371` 130429 Bytes, also knapp unter 131072. Der Planner zählte am älteren
  Stand `e3fd19785` mit einer Wurzel, die drei Zeichen länger war; die Verifikation von `slice-330` zählte fünf
  Dateien mehr. Rot wird es hier mit der nächsten Datei von rund 650 Bytes oder einem Arbeitsbaum mit einem Zeichen
  mehr im Namen.
- **Gewählt: Option (a), Argumentdatei.** Beleg am geladenen Artefakt im Gradle-Cache, ohne Netz: das JAR detekt-cli
  2.0.0-alpha.6 parst mit JCommander 1.85 (die Klasse dev.detekt.cli.JCommanderKt ruft `new JCommander`,
  `setProgramName`, `parse`, aber nicht `setExpandAtSign`; Vorgabe ist die Expansion). `javap -c` von
  `JCommander.readFile` im JAR jcommander 1.85: je Zeile `split("\\s")`, leere Zeilen und Zeilen, die getrimmt mit `#`
  beginnen, fallen weg; keine Quotierung. Ein Probelauf im Klon am Start-Stand bestätigt die Expansion (unten). Keine
  andere Version, keine ADR.
- **Form:** Der Task `detekt` schreibt vor dem Start `--input` und in die zweite Zeile die Kotlin-Pfade, absolut, mit
  `:` verbunden, in eine Datei in seinem `temporaryDir`; auf der Befehlszeile steht `@<datei>` statt
  `--input <liste>`. Die Zeichenkette der Eingaben ist dieselbe wie heute, nur ihr Träger wechselt. Relative Pfade
  scheiden aus: Detekt löst sie gegen das physische Arbeitsverzeichnis auf und relativiert gegen die logische
  `--base-path`; unter einer Wurzel hinter einer symbolischen Verknüpfung meldete der Probelauf damit Dateien
  „außerhalb der Prüfmenge“ (Exit 2).
- **Folge der Trennung an Leerraum:** Ein Pfad mit Leerraum oder eine Wurzel mit Leerraum würde zerteilt; eine Wurzel
  mit `:` zerteilt schon heute. `tools/repo/solid-check.sh` weist alle drei vor den Werkzeugen mit Exit 2 ab, wie
  heute einen Pfad mit `:`. Eine Zeile, die mit `#` beginnt, entsteht nicht: Die Pfadzeile beginnt mit `/`.
- **Beispiel über der Grenze** in `tools/repo/solid-fixtures.sh` als Teil (4): Der Lauf baut unter seinem
  Arbeitsverzeichnis eine Wurzel aus den Dateien, die das Gate liest (`tools/repo/solid-check.sh`,
  `tools/repo/gradle.sh`, `tools/repo/tool-pins.txt`, `tools/repo/solid/pruefer/`, `gradle/libs.versions.toml`,
  `gradle/jvm-targets.properties`, `gradle/wrapper/`, `gradlew`, die Verknüpfung `.harness/state/tools`), mit
  `git init`. Darin liegt unter drei Verzeichnissen mit je 200 Zeichen eine Kopie von `H02_Funktionslaenge.kt` und so
  viele Dateien ohne Befund, bis die Pfade in der heutigen Form über 131072 Bytes ergeben; der Lauf prüft die Länge
  selbst. Erwartet: Exit 1 und genau die Befundzeile von `H02` aus Teil (1), mit dem langen Verzeichnis statt des
  kurzen. Dazu je für sich mit Exit 2 vor den Werkzeugen: ein Pfad mit Leerraum, ein Pfad mit `:` (bisher ohne Fall),
  die Wurzel über eine Verknüpfung mit Leerraum im Namen. Alle Dateien des Beispiels sind Stempel-Eingänge von
  `fixtures-solid-check`.
- **Gegenprobe:** `tools/repo/solid-fixtures.sh` mit der heutigen Form von `build.gradle.kts` in einer Wegwerfkopie
  muss rot sein (Teil (4) Exit 2 statt 1).
- **Vergleich der Berichte:** Klon von `c97ee46f0` unter einer kurzen Wurzel (Verknüpfung in das Scratch-
  Verzeichnis), `solid-check.sh` vorher und nachher über dieselben Quellen; einmal am Stand, einmal mit eingespielten
  Befunden (eine neue Datei mit `@Suppress`, zu langer Funktion und zu breiter Schnittstelle, eine bestehende Datei
  mit zu komplexer Funktion). Verglichen werden stdout, `befunde.txt`, `solid-check.json`, `solid-check.xml`,
  `detekt.xml`, `suppression.txt` byteweise.
- **Gelesen wurden:** SPEC-081, SPEC-121 Nr. 4 (keine Änderung; die Gründe für Exit 2 zählt allein der Vertrag des
  Gates in [`harness/sensors/solid-check.md`](../../../../harness/sensors/solid-check.md) auf).

**Ergebnisse des Laufs** (Belege für Liefer-Punkt 1 und 2):

- **Vergleich der Berichte** am Stand `c97ee46f0`, Klon unter einer kurzen Wurzel, vorher (heutige Form) und nachher
  (Diff dieses Slice angewandt), über dieselben Quellen: am Stand Exit 0 und 0 Befunde in beiden Läufen; mit den
  eingespielten Befunden Exit 1 und dieselben 4 Befunde (`MAX_CYCLOMATIC_COMPLEXITY`, `SOLID-SUP-01`,
  `MAX_LINES_PER_FUNCTION`, `MAX_FUNCTIONS_PER_INTERFACE`) in beiden Läufen. stdout, `befunde.txt`,
  `solid-check.json`, `solid-check.xml`, `detekt.xml` und `suppression.txt` sind in beiden Paaren byteweise gleich
  (`cmp`).
- **Beispiel über der Grenze:** `tools/repo/solid-fixtures.sh` Teil (4) misst 131307 Bytes (202 Kotlin-Dateien unter
  der Wurzel des Laufs) und endet mit der Befundzeile von `H02`; der ganze Lauf Exit 0.
- **Gegenprobe heutige Form:** derselbe Lauf mit `build.gradle.kts` vom Start-Stand im Klon: Exit 1, Teil (4) meldet
  Exit 2 („A problem occurred starting process … java“, `solid-check: der Lauf von Detekt und Konsist scheiterte`).
- **Gegenprobe Abweisung:** ohne die beiden neuen Zweige in `tools/repo/solid-check.sh` (Wurzel mit `:` oder Leerraum,
  Kotlin-Pfad mit Leerraum) ist der Lauf rot: die drei Fälle enden erst nach dem Start der Werkzeuge mit Exit 2 und
  ohne ihre Meldung. Ohne den bestehenden Zweig für `:` im Pfad ist der Fall „Pfad mit `:`“ ebenso rot.
- **Gegenprobe Leerraumzeichen** (nach dem Code-Review): Beide Muster in `tools/repo/solid-check.sh` auf das
  Leerzeichen verengt, ist der Lauf rot; die Fälle Kotlin-Pfad mit Tab, mit Wagenrücklauf und Wurzel mit Tab enden erst
  nach dem Start der Werkzeuge.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): sofort — der Slice hat keinen Vorgänger, und er blockiert jeden parallelen
Arbeitsbaum. Das WIP-Limit von `wave-011-testabdeckung` (ein Slice in `in-progress/`) gilt für ihn nicht: Es schützt
`tools/repo/coverage/untergrenzen.txt` und SPEC-539, die dieser Slice nicht berührt. Der Anspruchs-Commit liegt auf
`main` vor der Arbeit; der Lauf arbeitet im Arbeitsbaum `/Development/ida-open/open-iam-slice-371`. Bis zur Lösung
fährt er `make gates` zusätzlich im Hauptklon, wo das Gate heute noch grün ist.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Keine der Optionen (a) bis (d) hält die Prüfmenge gleich,
  ohne Prüfmenge, Werkzeug oder Version zu wechseln; dann folgt eine ADR (Architect), und der Slice wird danach neu
  geschnitten.
- `in-progress` → `open` (blockiert): Nur eine andere Detekt-Version trägt eine tragfähige Option; der Pin wartet auf
  die Entscheidung des Menschen nach `AGENTS.md` §3.1.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Liefer-Punkte sind belegt (Beispiel mit Gegenprobe, Vergleich der Berichte, `make gates` im Arbeitsbaum
`open-iam-slice-371`), `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review, Verifikation und den
Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die gepinnte Detekt-Version `2.0.0-alpha.6` ist eine Vorabversion; ihr Argument-Parser kann sich von dem der 1.x
  unterscheiden (Trennzeichen der Eingaben, Expansion von `@datei`). Der Kommentar im Build nennt `:` als Trennzeichen;
  der Implementer prüft die Annahme am Werkzeug, nicht an der Doku.
  **Ausgang: entfallen** — die Expansion von `@datei` ist am gepinnten Artefakt gelesen (JCommander 1.85, Vorgabe an,
  Detekt schaltet sie nicht ab; Code-Review, Eingangs-Kontext) und am Lauf belegt (Verifikation G1 bis G4); die
  Trennung an Leerraum weist `tools/repo/solid-check.sh` ab (G5, G6). Ein Wechsel der Version ändert
  `gradle/libs.versions.toml`, einen Stempel-Eingang von `fixtures-solid-check`, und fährt Teil (4) neu.
- Option (b) oder (d) lassen eine Grenze bestehen. Wer eine davon wählt, nennt die verbleibende Grenze als Zahl in der
  Sensor-Beschreibung §Grenze, mit Trigger.
  **Ausgang: entfallen** — gewählt ist Option (a); die Länge der Argumentdatei hängt an keiner Grenze der
  Befehlszeile, eine Restgrenze mit Trigger gibt es nicht.
- Andere Werkzeuge mit Pfadlisten in der Befehlszeile (etwa der Aufruf von a-check in `make architecture-check`) können
  dieselbe Grenze treffen; der Slice ändert sie nicht (§1) und meldet einen Fund als Beobachtung.
  **Ausgang: entfallen** — das Code-Review hat die übrigen Aufrufe gelesen (Negativbefund „Andere Werkzeuge mit
  derselben Grenze“): `make architecture-check` übergibt a-check das Verzeichnis per Mount, der Task `suppression`
  eine Datei, `tools/repo/stempel.sh` hasht über `xargs -0`. Das einzige zusammengefügte Einzelargument ist `-cp` in
  `tools/repo/coverage-check.sh`, `tools/repo/coverage-fixtures.sh` und `tools/repo/durchstich-abdeckung.sh`; es wächst
  mit der Zahl der Werkzeug-JARs, nicht mit Prüfmenge oder Wurzel. Ein Fund für das Register entsteht nicht.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Option (a) trug in der gepinnten Version ohne Wechsel von Werkzeug, Version oder
  Prüfmenge: Detekt erhält die Pfade über eine Argumentdatei, die Zeichenkette der Eingaben ist dieselbe wie vorher.
  Die Wahl war vor dem Code am Artefakt im Gradle-Cache belegt (`javap` von detekt-cli und JCommander), nicht an der
  Doku der 1.x. Befunde und Berichte sind alt gegen neu byteweise gleich, am Stand und mit eingespielten Befunden
  (§3, Verifikation G4). Keine Rückführung aus §4, keine ADR.
- **Was ging anders als geplant:** Die Argumentdatei teilt an Leerraum, und Detekt reicht die Teile still an
  `freeCompilerArgs` weiter, statt abzubrechen (F-2, G5). Daraus wurden zwei Abweisungen vor den Werkzeugen
  (Kotlin-Pfad mit Leerraum, Wurzel mit `:` oder Leerraum), die §1 nicht vorsah; sie machen das Gate strenger, nicht
  lockerer (Verifikation, Entscheidungs-Konformität). Die Fälle dazu nutzten zuerst nur das Leerzeichen (F-3).
- **Liefer-Punkt 3** (Auflage A-1): Die Klammer „heute dort rot“ traf am Start-Stand `c97ee46f0` nicht zu; das
  Argument lag im Arbeitsbaum `open-iam-slice-371` bei 130429 Bytes, unter 131072 (§3, Zählung am Start-Stand). Der
  Punkt ist erfüllt, trennt aber alte und neue Form nicht. Die Unterscheidung tragen Liefer-Punkt 1 (Teil (4) von
  `make solid-fixtures`, mit der alten Form rot, G2) und G3 der Verifikation (Wurzel
  `/Development/ida-open/open-iam-verify-371`, alte Form 131322 Bytes und Exit 2, neue Form Exit 0).
- **Doku-Update:** [`harness/sensors/solid-check.md`](../../../../harness/sensors/solid-check.md) und die Zeilen von
  `make solid-check` und `make solid-fixtures` in `harness/README.md` §Sensors (`02fa85d7f`, `c37cbb3e7`); Stempel von
  `fixtures-solid-check` aus dem Lauf (`96a88c346`).
- **Review:** [Code](../../../reviews/2026-12-11-slice-371-code.md) — 0 HIGH, 0 MEDIUM, 1 LOW, 4 INFO; F-1 bis F-4
  behoben in `c37cbb3e7`, F-5 ohne Aktion (Hinweis an die Verifikation).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-371-verifikation.md) — DoD erfüllt bis auf die
  Closure-Pflichten, Auflagen A-1 bis A-4, alle in dieser Notiz; V-1 (LOW) unter Liefer-Punkt 3, V-2 (INFO) im
  Register.
- **Belege mit Commit:** Die Verifikation fuhr auf `96a88c346` im Arbeitsbaum `/Development/ida-open/open-iam-slice-371`
  `make gates` (Exit 0, 68 s) und nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 a) `make durchstich` (Exit 0, 432 Fälle, 778 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 74 s) und
  `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 49 s), je ohne Fehlschlag. Nach dem Merge von `main` (`24b8b0967`, nur
  Rollen-Typen unter `.claude/agents/`) lief `make gates` auf `4f40a9101` im selben Arbeitsbaum mit Exit 0 in 86 s:
  `solid-check` mit 893 Kotlin- und 4 Java-Dateien, 0 Befunde; `fixtures-solid-check` übernommen (`fbd19b60…`); kein
  Diff unter `stempel/`. Danach ändern sich allein Dokumente unter `docs/` und `harness/README.md` §Sensor-Belege.
- **Risiken aus §6** (Auflage A-2): alle drei entfallen, je mit Begründung in §6 — Vorabversion (Expansion am Werkzeug
  und am Lauf belegt), Option (b) oder (d) (nicht gewählt), andere Werkzeuge (Negativbefund des Code-Reviews).
- **Steering-Loop-Eintrag (neuer Sensor):** Teil (4) von `make solid-fixtures` prüft eine Prüfmenge, deren Übergabe in
  der alten Form über der Grenze eines einzelnen Arguments läge, mit Befund wie bei kurzer Eingabe; dazu die Fälle für
  Leerraum und `:` in Pfad und Wurzel. Die Lehre für Werkzeug-Übergaben (Auflage A-4, Klassen aus Review und
  Verifikation): Wechselt die Form, in der ein Gate seinem Werkzeug die Prüfmenge übergibt, belegen Fälle jede
  Zerlegung, die das Werkzeug an der neuen Form vornimmt, mit jedem Trennzeichen einzeln (F-3 „Randform eines Wächters
  ohne Fall“); ob das Werkzeug jede Datei liest, prüft das Gate bei Detekt nicht (V-2 „Eingangsmenge eines Werkzeugs
  ungeprüft“, F-2 „Folge einer Werkzeug-Eigenschaft nicht an der Stelle genannt“). Eine Vorbedingung der DoD wird am
  Ausgangsstand gemessen, nicht hochgerechnet (V-1 „DoD-Punkt mit nicht zutreffender Vorbedingung“). Eine Zeile des
  Sensor-Index nennt je Fallgruppe die Stelle, aus der ihr Ausgang folgt (F-1 „Spec-Kennung in Sensor-Zeile zu weit
  gefasst“). Verkörpert ist allein der Sensor; die Lehren sind Beobachtungen unter der Schwelle.
  liegt in `harness/README.md §Sensor-Belege`.
- **Beobachtungs-Register** (Auflage A-3): `BEO-ALL/tragende-stelle-ohne-fall` (F-3;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-371.md); verkörpert) · neu
  `BEO-ALL/eingangsmenge-eines-werkzeugs-ungeprueft` (V-2, F-2;
  [Beleg](../observations/BEO-ALL/eingangsmenge-eines-werkzeugs-ungeprueft/evidence/slice-371.md); 1×) · neu
  `BEO-ALL/dod-vorbedingung-nicht-am-ausgangsstand-gemessen` (V-1;
  [Beleg](../observations/BEO-ALL/dod-vorbedingung-nicht-am-ausgangsstand-gemessen/evidence/slice-371.md); 1×) · neu
  `BEO-ALL/sensor-zeile-nennt-spec-stelle-die-sie-nicht-traegt` (F-1;
  [Beleg](../observations/BEO-ALL/sensor-zeile-nennt-spec-stelle-die-sie-nicht-traegt/evidence/slice-371.md); 1×) · neu
  `BEO-ALL/gate-ergebnis-haengt-an-der-wurzel-des-arbeitsbaums` (Befund aus §1;
  [Beleg](../observations/BEO-ALL/gate-ergebnis-haengt-an-der-wurzel-des-arbeitsbaums/evidence/slice-371.md); 1×).
  - **Zur offenen Frage aus §8:** Der Befund zählt nicht unter `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`. Deren
    Identität ist die Richtung „Arbeitsbaum grün, Hauptklon rot“; hier war es umgekehrt, und eine `observation.md`
    wird nicht umgeschrieben. Er steht als eigene Beobachtung, die beide nennen einander. Gefunden hat ihn die
    Verifikation von `slice-330` (W-3); gezählt wird er hier, die Closure von `slice-330` zählt ihn nicht ein zweites
    Mal.
  - **V-2 als Beobachtung, nicht als Slice in `open/`:** Ein Fehler liegt nicht vor. Die Eigenschaft „keine Eingabe
    geht verloren“ hält die Abweisung von Leerraum, und ihre Fälle werden rot, wenn sie fehlt oder enger wird (G5,
    G6). Ein Slice bräuchte einen Weg, die von Detekt gelesene Menge zu beobachten; den kennt kein Beleg dieses Laufs,
    und ohne ihn hätte er keine prüfbare Zusage. Kippen kann die Eigenschaft mit einer anderen Version von Detekt; die
    ist nach `AGENTS.md` §3.1 eine eigene Änderung, und sie fährt Teil (4) neu (§6). Ein zweites Auftreten, etwa bei
    einem anderen Werkzeug, zählt im Register; ab 3× folgt Regel oder Sensor.
  - **Ohne Register-Eintrag:** F-4 (das Inventar führt jedes Werkzeug, nur die Lesehilfe „Nutzer“ war unvollständig;
    `BEO-ALL/werkzeug-eines-skripts-ohne-inventar` meint ein fehlendes Werkzeug, das lag nicht vor) und F-5 (Hinweis
    ohne Klasse).
  - **Lese-Schritt:** Kein Eintrag erreicht mit diesem Slice die Schwelle von 3×, der nicht schon verkörpert ist.
- **Folge-Slices:** keine.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt im Prüfer von
`make solid-check` unter `tools/repo/`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 gesichtet.
`BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` (offen, 2×) liegt nahe, beschreibt aber die umgekehrte Richtung
(der Worktree bleibt grün, der Hauptbaum rot); hier zeigt sich der Fehler allein im Arbeitsbaum mit längerer Wurzel.
Ob der Fund als weiterer Beleg dort oder als eigene Beobachtung zählt, entscheidet die Closure.

Alle berührten Sub-Areas GF.
