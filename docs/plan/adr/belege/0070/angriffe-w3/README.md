# Angriffe auf die Stempel nach ADR-0070 (Proposed) — Gegenprobe von open-iam-w3

Stand: 2026-12-01. Gegenstand: `stempel.sh` aus `origin/test-stempel` `bdae93d` (SHA-256
`fa539a87c75fb2b5735e18bbb83ebba1808548619d3986ec83bc592c7cc12805`, byte-gleich zu w1), angewandt auf Klone von
`4294f29fac1697e73cd78b1e5406940f86054c0c`. Alle Klone, Stempel und Protokolle unter
`/tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel/` (`out/<angriff>/`
je Angriff: `bericht.txt`, `entscheidung`, `vorher`/`nachher`, `grund.log`, `lauf.log`; Treiber `bin/angriff.sh`,
Mutationen `m/`). Eigenes `.harness/state` im Scratchpad: JDKs als Verknüpfung (nur gelesen), Gradle-User-Home als
Kopie; `/Development/open-iam*` nicht geändert.

Vorgehen je Angriff (`bin/angriff.sh <name> <setup> <mutation> test|arch|keiner`): Klon, Setup committen, grüner
Grundlauf (`gradle.sh test` bzw. `architecture-check.sh`), `stempel.sh schreibe` für alle 43 Einheiten, Mutation,
Hashes (versioniert / mit-neuen), `entscheide` je Einheit, echter Lauf. „Befund“ heisst: `entscheide` sagt
`uebernehmen`, der echte Lauf derselben Einheit ist rot (oder: Eingang ändert das Ergebnis nachweisbar, Hash gleich).

## Determinismus über Rechner

| Größe | w1 (README) | w3 (gemessen) |
|---|---|---|
| Rechner | Linux 7.0.0-44-generic x86_64, 8 Kerne | Linux 7.0.0-44-generic x86_64, 8 Kerne |
| `find` im Skript | README: bfs 4.1.1 | **GNU findutils 4.10.0** — `bfs 4.1.1` ist die Shell-Funktion `find` der Claude-Code-Werkzeug-Shell (interaktiv, nicht exportiert); `bash stempel.sh` sieht `/usr/bin/find` = GNU 4.10.0. Die README-Angabe beschreibt also nicht das Werkzeug, das das Skript benutzt hat. |
| `sha256sum`, `sort`, `tr` | uutils coreutils 0.10.0 | uutils coreutils 0.10.0 |
| `xargs` | — | GNU findutils 4.10.0 |
| awk / bash / git | GNU Awk 5.3.2 / bash 5.3.9 / git 2.53.0 | identisch |
| Locale | — | `LANG=en_US.UTF-8`; Skript setzt `LC_ALL=C` |

Ergebnisse:

- `determinismus.sh` auf w3 gegen `4294f29`: Ausgabe **byte-gleich** mit `ausgaben/determinismus.txt` von w1 (43
  Einheiten, a = b = b nach `touch` = c mit `umask 077`, 43 × `uebernehmen`, Beispiel-Hash
  `043b3850…ecc1` für `test-blf-api-jdk21` identisch). w1 hat nur diesen einen Hash abgelegt; die übrigen 42 sind
  nicht über Rechner verglichen, nur über Klone auf w3.
- Andere Implementierungen auf w3 (gleicher Klon): GNU coreutils 9.7 (`sha256sum`, `sort`, `tr`, `uname` …) über
  PATH-Shim → alle 43 Hashes gleich; `env -i PATH=/usr/bin:/bin LANG=tr_TR.UTF-8` → gleich; `umask 0002` → gleich.
- **BusyBox 1.37 (`find`, `sha256sum`, `sort`, `tr`, `xargs`, `awk`, `sed`)** → alle 43 Hashes **anders**, Exit 0, keine
  Meldung. Ursache: BusyBox-`find` kennt `-printf` nicht; der Aufruf scheitert, `2>/dev/null` und `|| true` schlucken
  das, jede Datei geht als `fehlt - <pfad>` ein. Der Hash hängt dann nur noch an der Pfadliste. Folge siehe harter
  Befund H1.
- `git clone -c core.autocrlf=true`: 43 / 43 Hashes anders (Arbeitsbaum CRLF). Kein Übernahmefehler, aber keine
  Teilung zwischen Rechnern mit anderer Git-Konfiguration; die Konfiguration gehört zum Rahmen.
- Eine Datei mit Zeilenumbruch im Namen *irgendwo* im Repository (auch unter `docs/`) lässt `stempel.sh` für jede
  Einheit mit Exit 2 abbrechen — sicher (fährt), aber ein Dokument kann so jede Übernahme verhindern.

## Tabelle

Spalte „Hash“: Einheiten mit geändertem Hash, versioniert / mit-neuen, von 43 (Details in `out/<name>/bericht.txt`).

| Mutation | erwartet | Hash | beobachtet | Befund |
|---|---|---|---|---|
| **B — Kanten** | | | | |
| Setup: `blf-security` erhält `val engine = ":blf-engine"` + `testImplementation(project(engine))`, Test ruft `stempelProbe()` aus `blf-engine`; Mutation: `stempelProbe()` liefert 2 statt 1 | `blf-security` fährt | 35 / 35 (ohne `test-blf-security-*`) | `test-blf-security-jdk21` `uebernehmen`, `:blf-security:test FAILED` | **ja (H2)** |
| dieselbe Kante aus `build-logic` (`if (project.name == "blf-security") dependencies { "testImplementation"(project(":blf-engine")) }`) | `blf-security` fährt | 35 / 35 | `uebernehmen`, `:blf-security:test FAILED` | **ja (H2)** |
| dieselbe Kante als `testImplementation(project(path = ":blf-engine"))` | `blf-security` fährt | 35 / 35 | `uebernehmen`, `:blf-security:test FAILED` | **ja (H2)** |
| `testFixtures(project(":blf-engine"))` + `java-test-fixtures`, Mutation in `src/testFixtures` | `blf-security` fährt | 37 / 37 (mit `test-blf-security-*`) | `fahren`, rot | nein |
| **B — Dateinamen** | | | | |
| Testressourcen in `blf-engine` mit Leerzeichen, Tab, Backslash, `äöü€`, führendem Leerzeichen, Doppel-Leerzeichen, `*`, CR; je Datei Inhalt geändert | Hash ändert sich | je Datei: anders | uutils und GNU `sha256sum -z` liefern identische Zeilen, Pfade korrekt; Hash ändert sich in allen 8 Fällen | nein |
| Dateiname mit Zeilenumbruch | — | Abbruch | `stempel.sh: ein Pfad enthaelt einen Zeilenumbruch`, Exit 2 für jede Einheit | nein (sicher) |
| **B — Symlinks** | | | | |
| versionierte Testquelle in `blf-security` als Symlink auf Datei **ausserhalb** des Repositorys; Mutation nur am Ziel (Repository unverändert, `git status` leer) | `blf-security` fährt | 0 / 0 | 43 × `uebernehmen`, `:blf-security:test FAILED` (`StempelLinkTest > link() FAILED`) | **ja (H3)** |
| dieselbe als relativer Symlink auf die nur in der Mutation angelegte Datei docs/probe/StempelLinkTest.kt (im Repository, ausserhalb jeder Eingangsmenge); Mutation am Ziel, committet | `blf-security` fährt | 0 / 0 | 43 × `uebernehmen`, `:blf-security:test FAILED` | **ja (H3)** |
| **B — Merge** | | | | |
| Zweig A ändert `open-iam-domain`, Zweig B `blf-engine`, beide schreiben alle Stempel, Merge | Test-Einheiten übernommen, wo Eingänge eines Zweigs | — | Merge-Konflikt in allen **31** Architektur-Stempeln (jede Projektänderung ändert sie), keiner bei Test-Stempeln; danach 12 `uebernehmen` (alle Test-Einheiten, korrekt), 31 `fahren` | nein (Kosten, s. u.) |
| A ändert `blf-engine`, B fügt Textkante `blf-security → blf-engine` hinzu | `blf-security` fährt | — | ohne Konflikt an Test-Stempeln; `test-blf-security-*` `fahren` | nein |
| wie vor, Kante als Variable | `blf-security` fährt | — | `test-blf-security-*` `uebernehmen` | ja (Folge von H2, nicht des Merge) |
| A ändert `blf-engine`-Hauptquelle, B Testquelle `blf-policy` | Konflikt an `test-blf-policy-*` | — | Konflikt an `test-blf-policy-jdk21/25` und 31 Architektur-Stempeln | nein |
| **C — Laufzeit und generierte Quellen** | | | | |
| Test in `blf-security` liest `File("../../../spec/lastenheft.md")`; Mutation in `spec/lastenheft.md`, committet | `blf-security` fährt | 0 / 0 | 43 × `uebernehmen`, `StempelSpecTest > spec() FAILED` | **ja (H4)** |
| Test liest projekteigenes `NOTIZ.md` (Markdown ausserhalb der Ressourcen, nach Nr. 4 kein Eingang) | `blf-security` fährt | 0 / 0 | 43 × `uebernehmen`, `StempelNotizTest > notiz() FAILED` | 43 × `uebernehmen`, `StempelNotizTest > notiz() FAILED`_BEFUND |
| `sourceSets.test { resources.srcDir(rootProject.file("docs/probe-res")) }`; Mutation an der nur in der Mutation angelegten Datei docs/probe-res/probe.txt | `blf-security` fährt | 0 / 0 | 43 × `uebernehmen`, `StempelResTest > res() FAILED` (Ressourcen-Verzeichnis per Build-Skript ausserhalb des Projekts) | 43 × `uebernehmen`, `StempelResTest > res() FAILED` (Ressourcen-Verzeichnis per Build-Skript ausserhalb des Projekts)_BEFUND |
| generierte Quellen | — | — | heute keine Erzeugung in `build-logic` oder den Build-Skripten (`srcDir`, `generated` gesucht); die Klasse „Quelle ausserhalb des Projektverzeichnisses“ ist der Fall `srcDir` darüber | nicht anwendbar |
| Umgebungsvariable / System-Property / Uhrzeit im Test | — | — | nicht erneut gemessen; Gradle reicht die Umgebung an die Test-JVM durch, `BuildNachweisTest` liest `openiam.jvm.test` (gesetzt aus `build-logic`, gehasht). Deckt w1 #5 und #8 | (w1) |
| **C — Architektur** | | | | |
| versionierte `blf/core/streu/Technik.kt` (in keinem Projektverzeichnis, im a-check-Glob `blf/core/**`) mit Spring-Import | `architecture-check` fährt | **0 / 0** | Grundlauf Exit 0; danach `architecture-check` `uebernehmen`, echter Lauf Exit 2: `ERROR a-check: Befund ohne Zuordnung zu einer Regel-ID: blf/core/streu/Technik.kt:3: app-impurity: Application importiert org.springframework.context.ApplicationContext` | Grundlauf Exit 0; danach `architecture-check` `uebernehmen`, echter Lauf Exit 2: `ERROR a-check: Befund ohne Zuordnung zu einer Regel-ID: blf/core/streu/Technik.kt:3: app-impurity: Application importiert org.springframework.context.ApplicationContext`_BEFUND |
| Fixture `ARCH-NEG-02/erwartet` geändert | Fixture fährt | 1 / 43 | nur `fixture-ARCH-NEG-02` | nein |
| Fixture `ARCH-NEG-01-spring/baum/…` geändert | Fixture fährt | 1 / 43 | nur `fixture-ARCH-NEG-01-spring` | nein |
| `a-check.mk` Digest, `.a-check.yml` | 31 Architektur-Einheiten | 31 / 43 | wie erwartet | nein |
| **`repo.mk` setzt `A_CHECK_REF := ghcr.io/pt9912/a-check:v0.23.0`** (versioniert) | 31 Architektur-Einheiten | **0 / 43** | `make` exportiert danach `A_CHECK_REF=ghcr.io/pt9912/a-check:v0.23.0` (geprüft mit `make --eval 'zeige: ; @echo $(A_CHECK_REF)' zeige`); a-check läuft mit anderem Image, Hash `architecture-check` vor/nach `bb2273f8…42fe` gleich. Rot nicht gemessen (kein zweites Image, kein Netz) | **ja (H5)** |
| `A_CHECK_DIGEST=sha256:0000 make …` (Umgebung, `?=` in `a-check.mk`) | — | 0 / 0 | `A_CHECK_REF=…@sha256:0000` | ja, Rahmen (wie w1 #5/#8) |
| `Makefile`, `harness/mk/*.mk` | — | 0 / 0 | Rezept von `make test` etc. ungehasht; heute ohne Argumente | Teil von H5 |
| `architecture-check.sh` / `architecture-fixtures.sh` / `build-logic/…/Bytecode.kt` / `gradle.sh` | 31 / 30 / 43 / 43 | wie erwartet | wie erwartet | nein |
| **C — Git und Arbeitsbaum** | | | | |
| `skip-worktree` bzw. `assume-unchanged` auf `Errors.kt`, dann Änderung im Arbeitsbaum | alle | 43 / 43 | Inhalt kommt aus dem Arbeitsbaum, Hash ändert sich | nein |
| `chmod +x` bei `core.fileMode=false` (Git sieht es nicht) | alle | 43 / 43 | Modus aus dem Arbeitsbaum | nein |
| `.gitattributes` `* text eol=crlf`, neu ausgecheckt | alle | 43 / 43 | Arbeitsbaum CRLF; Gradle und Hash lesen denselben Arbeitsbaum. Nach Entfernen der Regel bleibt der Arbeitsbaum CRLF bei sauberem `git status` — Hash weiterhin anders als ein frischer Klon (sicher, aber nicht teilbar) | nein |
| **Werkzeug-Implementierung** | | | | |
| `find`/`sha256sum`/… aus BusyBox; Mutation `Errors.kt` mit Syntaxfehler (`BROKEN SYNTAX {{{`) | alle fahren | **0** (Hash `c2e52c46…81cb` vorher und nachher) | `test-blf-api-jdk21` hätte `uebernehmen` gesagt; mit uutils `dc6b1fa4…2642` | **ja (H1)** |

## Stichproben der Befunde von w1 auf w3

- w1 #1 (nicht versionierte Testklasse in `blf-security`): Hash `test-blf-security-jdk21` gleich — bestätigt.
- w1 #2 (`spec/specification.md`, SPEC-279 Kern-Zeile): Hash `architecture-check` gleich — bestätigt.
- Determinismus (w1 Versuch a): byte-gleich, siehe oben.
- Nicht erneut geprüft: #3–#10.

## Gegencheck D

Kante über `testFixtures` (Mutation nur in `blf-engine`): 6 von 12 Test-Einheiten übernommen
(`blf-api`, `blf-model`, `open-iam-domain`, je JDK 21/25) — sie erreichen `blf-engine` nicht, Gradle hätte sie mit
dem Up-to-date-Urteil ebenfalls nicht gefahren; 6 gefahren (`blf-engine`, `blf-policy`, `blf-security`). Die 31
Architektur-Einheiten fahren bei jeder Projektänderung (wie w1). Reine Doku-Änderung: 43 / 43 übernommen (Fall
Symlink auf `docs/` zeigt das nebenbei).

## Harte Befunde (neu gegenüber w1) und Vorschläge

**H1 — Die Hash-Funktion degeneriert still, wenn ein Werkzeug scheitert.** BusyBox-`find` (ohne `-printf`) lässt jede
Datei als `fehlt` eingehen; Exit 0, Hash nur über Pfade; jede Inhaltsänderung wird übernommen. Dasselbe Muster greift
bei jedem Fehler in `abdruecke` (stderr verworfen, `|| true`).
Vorschlag: Die Hash-Funktion bricht ab (Exit 2, Einheit fährt), wenn eine Datei der Liste nicht `f`, `x` oder `l` ist
oder keine Prüfsumme hat — `fehlt` nur für eine Datei, die `test -e` bestätigt nicht existiert; Werkzeuge und ihre
Version in den Rahmen bzw. in `make environment-check`; `make stempel-fixtures` mit einer Mutation „Inhalt ändern“,
die unter jedem zulässigen Werkzeugsatz einen anderen Hash ergeben muss. Die README-Angabe „find ist bfs 4.1.1“ ist
zu korrigieren (GNU findutils 4.10.0).

**H2 — Projektkanten ausserhalb des Textmusters `project("…")`.** Variable, Kante aus `build-logic`, benanntes
Argument `project(path = …)`: jeweils roter Test unter übernommenem Stempel. w1 nennt die Grenze; gemessen ist jetzt,
dass sie rote Einheiten übernimmt, und dass sie auch eine Kante aus dem gehashten `build-logic` trifft (der Hash von
`build-logic` ändert sich beim Einführen der Kante, nicht bei späteren Änderungen am Ziel).
Vorschlag: Die Hülle kommt, wie Nr. 4 verlangt, aus Gradle (aufgelöster Test-Laufzeit-Klassenpfad je Test-Task:
`ProjectComponentIdentifier` aller Konfigurationen `testRuntimeClasspath` bzw. des Tasks `testJdk<n>`), nicht aus
Text; dazu eine Gegenprüfung in `make stempel-check`, die je Einheit die Projektmenge aus Gradle mit der gehashten
vergleicht und bei Abweichung `fahren` erzwingt.

**H3 — Symbolische Links werden als Linktext gehasht, Gradle liest das Ziel.** Ziel ausserhalb des Repositorys (Repo
unverändert, `git status` leer) oder in `docs/`: roter Test, 43 × `uebernehmen`.
Vorschlag: Symlinks unter Eingangspfaden verbieten (Hash-Funktion bricht ab) oder dem Link folgen und den Inhalt des
Ziels hashen, mit Abbruch, wenn das Ziel ausserhalb des Repositorys liegt. Fixture in `make stempel-fixtures`.

**H4 — Tests lesen zur Laufzeit Dateien ausserhalb ihrer Eingangsmenge.** Relativer Pfad auf `spec/` (und, siehe
Tabelle, projekteigenes Markdown bzw. Ressourcen-Verzeichnis ausserhalb des Projekts). Die ADR führt „verdeckter
Eingang“ als akzeptiertes Negativ bis zum Volllauf; gemessen ist, dass das ohne Fälschung und ohne Werkzeug-Zustand,
allein aus versioniertem Inhalt, einen echten Stempel für einen roten Stand übernimmt — anders als die Uhrzeit, die
die ADR als einziges Beispiel nennt.
Vorschlag: Rahmen aus Nr. 5 um das Dateisystem erweitern: Test-Tasks mit `workingDir` in `build/tmp/<task>` und
eine Regel „ein gestempelter Test liest nur seinen Klassenpfad“ (Prüfung: Fixture, das einen Lesezugriff auf
`../` rot macht, etwa über einen `SecurityManager`-Ersatz bzw. Java-Agent oder eine read-only Bind-Kopie nur der
Eingangsmenge); Quell- und Ressourcenverzeichnisse aus Gradle (`sourceSets.*.allSource.srcDirs`,
`resources.srcDirs`) statt „Projektverzeichnis“, mit Abbruch bei einem Verzeichnis ausserhalb des Projekts; den
Ausschluss „Markdown ausserhalb der Ressourcen“ streichen oder auf Dateien beschränken, die kein Source-Set nennt.

**H5 — Make-Ebene ist kein Eingang.** `repo.mk` (versioniert) kann `A_CHECK_REF` nach dem Einbinden von `a-check.mk`
neu setzen; a-check läuft dann mit anderem Image, alle 31 Architektur-Hashes bleiben gleich. Ebenso übernimmt
`A_CHECK_DIGEST` aus der Umgebung (`?=`).
Vorschlag: „Das Skript, das die Einheit fährt“ als Kette fassen: `Makefile`, `repo.mk`, `a-check.mk`, die
eingebundenen `harness/mk/*.mk` in die Menge der Architektur-Einheiten (bzw. aller Einheiten), oder besser: der
Hash bindet den *aufgelösten* Wert `A_CHECK_REF` (und `?=` in `a-check.mk` wird `:=`, damit die Umgebung ihn nicht
überschreibt).

**H6 — a-check prüft mehr Baum, als die Architektur-Einheit hasht.** Eine versionierte Quelle unter `blf/core/`,
aber in keinem Projektverzeichnis, liegt im Glob `blf/core/**` von `.a-check.yml`; `architecture-check` kippt von
Exit 0 auf 2, der Hash bleibt gleich. Verwandt mit w1 #4 (`build.gradle.kts` ausserhalb der Projekte), aber eine
andere Klasse: Quelltext statt Build-Datei, und die Grenze ist der a-check-Scope (`languages` minus `exclude`), nicht
die Vorprüfung.
Vorschlag: Eingangsmenge der Architektur-Einheiten = jede `.kt`/`.java`-Datei, die `.a-check.yml` erfasst (alle
Pfade minus `exclude`), statt „Projektverzeichnisse“; gleiche Menge für die Fixtures.

**Kosten (kein Übernahmefehler):** Zwei Zweige, die verschiedene Projekte ändern, kollidieren an allen 31
Architektur-Stempeln — der Trigger „mehr als fünf Merge-Konflikte allein an Stempeldateien in einer Welle“ wird mit
dem ersten Merge paralleler Zweige ausgelöst. Mit w1-Vorschlag 6 (Architektur-Einheiten ohne `src/test/`) bleibt das,
solange beide Zweige Hauptquellen ändern.

## Nicht geprüft

- Hashes über zwei *verschiedene* Rechner ausser dem einen von w1 abgelegten Hash; beide Rechner haben denselben
  Werkzeugsatz, ein abweichender Rechner (andere Distribution) ist nur über Shims simuliert.
- Datum gegen `expiresAt` (w1 #6), `gradlew` (#7), `--continue` (#9), Übersetzen ohne Einheit (#10) — nicht wiederholt.
- Git-Submodule (Gitlink `160000` ginge als `andere` ohne Inhalt ein — nur aus dem Code abgeleitet, nicht gemessen).
- H5 mit tatsächlich anderem a-check-Image (kein zweites Image lokal, kein Netz).
- Ein Fixture-Lauf (`architecture-fixtures.sh`) unter Mutation; nur Hash-Ebene.
