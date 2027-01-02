# Belege zu ADR-0070

Wegwerf-Probe zu [ADR-0070](../../0070-eingecheckte-stempel-je-pruefeinheit.md) (Proposed): Halten Stempel nach der
ADR, also bedeutet ein unveränderter Eingangs-Hash gleiche Eingaben, und ändert jede relevante Änderung den Hash der
betroffenen Einheiten? Die Skripte setzen die Nummern 2, 4, 6 und 7 der ADR so wörtlich wie möglich um; sie sind keine
Umsetzung der ADR und kein Gate. Proben vom 2026-12-01.

Abweichung von den Regeln der Ablage ([`README.md`](../README.md)): Die Proben laufen auf dem Rechner, nicht in einem
Container, weil sie Gradle und die JDKs aus `.harness/state/tools` brauchen
([ADR-0063](../../0063-gepinnte-werkzeuge-und-testumgebungen.md)); einziges Image ist a-check, über den Digest aus
`a-check.mk`. Die Skripte ändern nur Klone in einem übergebenen Arbeitsverzeichnis.

## Aufruf

| Skript | Zweck | Aufruf |
|---|---|---|
| [`stempel.sh`](stempel.sh) | Einheiten, Eingangs-Hash, Stempel schreiben und entscheiden | `stempel.sh [-C klon] einheiten` · `hash <e>` · `dateien <e>` · `hashes` · `task <e>` · `schreibe <e> <dir>` · `entscheide <e> <dir>` |
| [`determinismus.sh`](determinismus.sh) | Versuch a | `determinismus.sh <quelle> <arbeitsverzeichnis>` |
| [`orakel.sh`](orakel.sh) | Versuch b, Gradle als Orakel der Test-Einheiten | `orakel.sh <quelle> <arbeitsverzeichnis> [mutation ...]`; `orakel.sh mutationen` |
| [`architektur.sh`](architektur.sh) | Eingänge von `architecture-check` und Fixture `ARCH-NEG-02` | `architektur.sh <quelle> <arbeitsverzeichnis>` |
| [`faelschung.sh`](faelschung.sh) | Versuch c, roter Test unter passendem Stempel | `faelschung.sh <quelle> <arbeitsverzeichnis>` |

`STEMPEL_DATEIEN=versioniert` (Default) nimmt `git ls-files`, `STEMPEL_DATEIEN=mit-neuen` nimmt
`git ls-files -co --exclude-standard`; der Wert geht in den Hash ein. `ORAKEL_STATE` nennt das `.harness/state`, auf das
die Klone zeigen (Default der Hauptbaum). Laufzeit auf dem Rechner unten: `hashes` 2,5 s, ein Lauf von `gradle.sh test`
ohne Up-to-date-Sperre 10 bis 40 s, `orakel.sh` mit allen Mutationen etwa 30 Minuten.

## Umgebung

| Größe | Wert |
|---|---|
| Commit | `4294f29fac1697e73cd78b1e5406940f86054c0c` (Zweig `test-stempel`) |
| Rechner | Linux 7.0.0-44-generic x86_64, 8 Kerne; `find` ist GNU findutils 4.10.0 (korrigiert, siehe unten), `sha256sum` ist uutils coreutils 0.10.0, GNU Awk 5.3.2, bash 5.3.9, git 2.53.0 |
| JDK | `jdk21` 21.0.13.1, `jdk25` 25.0.5.1 aus `tools/repo/tool-pins.txt`; `supported=21,25`, `default=21` |
| Gradle | 9.9.3 (Wrapper) |
| a-check | v0.24.0, `sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` |
| `stempel.sh` | SHA-256 `fa539a87c75fb2b5735e18bbb83ebba1808548619d3986ec83bc592c7cc12805`; alle Hashes der Ausgaben gehören zu diesem Stand |

Korrektur beim Ablegen der Angriffsrunde: Hier stand `find` als bfs 4.1.1. Das ist die Shell-Funktion `find` der
interaktiven Werkzeug-Shell; `bash stempel.sh` ruft `/usr/bin/find`, GNU findutils 4.10.0
([`angriffe-w3/README.md`](angriffe-w3/README.md) §Determinismus über Rechner). Die Ausgaben ändert das nicht.

## Weitere Proben

| Verzeichnis oder Datei | Inhalt |
|---|---|
| [`angriffe-w3/`](angriffe-w3/README.md) | Angriffsrunde eines zweiten Rechners auf `stempel.sh`: Determinismus über Rechner, harte Befunde H1 bis H6, Merge zweier Zweige |
| [`laufzeit.md`](laufzeit.md) | Laufzeit von `make gates` je Target ohne Stempel, Hochrechnung |
| [`messbericht-selbsttest-stempel.md`](messbericht-selbsttest-stempel.md) | Laufzeit von `make gates` je Target vor und nach den Stempeln der drei Selbsttests; Skripte und Protokolle in `selbsttest-stempel/` |
| [`messbericht-eingang-je-testklasse.md`](messbericht-eingang-je-testklasse.md) | Läufe der Integration mit und ohne Aufzeichnung, Rest der Laufzeit je Slice und Anteil der Gründe (slice-842); Belege in `eingang-je-testklasse/` |

## Was das Skript hasht

- **Einheiten (Nr. 2):** 43 — zwölf Test-Einheiten `test-<projekt>-jdk<n>` (sechs Projekte mit Dateien unter
  `src/test/`, je JDK 21 und 25), `architecture-check`, 30 Einheiten `fixture-<ID>`.
- **Eingangsmenge (Nr. 4):** wie in der ADR; Projektkanten aus dem Text `project(":…")` der `build.gradle.kts`, nicht
  aus dem Projektgraphen von Gradle. „Das Skript, das die Einheit fährt“ ist `tools/repo/gradle.sh`, bei den
  Architektur-Einheiten dazu `tools/repo/architecture-check.sh`, beim Fixture `tools/repo/architecture-fixtures.sh`.
- **Hash:** Format-Version, Kennung, Dateimengen-Variante, `uname -s -m`, bei Test-Einheiten die Pin-Zeile der JDK, der
  Inhalt von `stempel.sh`, je Datei Modus (aus dem Arbeitsbaum), SHA-256 und Pfad in `LC_ALL=C`-Ordnung.
- **Stempel (Nr. 6):** vier Zeilen `format`, `einheit`, `hash`, `ergebnis=PASS`; `entscheide` vergleicht byte-genau.

## Versuche

### a) Determinismus

[`ausgaben/determinismus.txt`](ausgaben/determinismus.txt): Zwei frische Klone, ein dritter mit `umask 077` und der
zweite nach `touch -d 2030-01-01` jeder Datei ergeben für alle 43 Einheiten byte-gleiche Stempel; `entscheide` im
zweiten Klon gegen die Stempel des ersten sagt 43-mal `uebernehmen`. Nicht geprüft: zwei Rechner, andere
Implementierungen von `find` und `sha256sum`.

### b) Gradle-Orakel der Test-Einheiten

In einem Klon ist `outputs.upToDateWhen { false }` entfernt; der zweite Grundlauf meldet jeden der zwölf Test-Tasks
`UP-TO-DATE`. Je Mutation: Hashes, `gradle.sh test`, gefahrene Test-Tasks (nicht `UP-TO-DATE`, nicht `NO-SOURCE`),
Rücknahme, Abgleichslauf. Befund: Gradle fährt eine Einheit, deren Hash (versioniert) gleich bleibt. Spalte „Hash“:
Zahl der Einheiten mit geändertem Hash, versioniert / mit-neuen, von 43. Rohausgaben unter
[`ausgaben/orakel/`](ausgaben/orakel/).

| Mutation | erwartet | Hash | Gradle fuhr | Befund | Überapprox. |
|---|---|---|---|---|---|
| Hauptquelle `blf-api` (Konstante) | alle 12 Test-Einheiten fahren | 43 / 43 | alle 12 | nein | 0 |
| Testquelle `blf-engine` (Konstante) | `blf-engine` fährt | 35 / 35 | `blf-engine` ×2 | nein | 2 (`blf-policy`) |
| Testressource `blf-engine` (neu, versioniert) | `blf-engine` fährt | 35 / 35 | `blf-engine` ×2 | nein | 2 (`blf-policy`) |
| Markdown in Testressourcen `blf-engine` | `blf-engine` fährt | 35 / 35 | `blf-engine` ×2 | nein | 2 (`blf-policy`) |
| build-logic, Kommentarzeile in der Konvention | Hash aller ändert sich | 43 / 43 | keine | nein | 12 |
| `gradle/libs.versions.toml`, Kommentar | Hash aller | 43 / 43 | keine | nein | 12 |
| `gradle/verification-metadata.xml`, Kommentar | Hash aller | 43 / 43 | keine | nein | 12 |
| `gradle/jvm-targets.properties`, Kommentar | Hash aller | 43 / 43 | keine | nein | 12 |
| `gradle.properties`, Kommentar | Hash aller | 43 / 43 | keine | nein | 12 |
| `settings.gradle.kts`, Kommentar | Hash aller | 43 / 43 | keine | nein | 12 |
| Doku unter `docs/` | nichts | 0 / 0 | keine | nein | 0 |
| Datei unter `tools/` (nicht Architektur) | nichts | 0 / 0 | keine | nein | 0 |
| `gradlew`, Kommentar | offen | 0 / 0 | keine | nein (Orakel blind) | 0 |
| Markdown im Projekt, ausserhalb der Ressourcen | nichts | 0 / 0 | keine | nein | 0 |
| Hauptquelle `open-iam-domain` | `open-iam-domain` fährt | 33 / 33 | `open-iam-domain` ×2 | nein | 0 |
| Testklasse in `blf-security` umbenannt | `blf-security` fährt | 33 / 33 | `blf-security` ×2 | nein | 0 |
| Testklasse in `blf-engine` gelöscht | `blf-engine` fährt | 35 / 35 | `blf-engine-jdk21`, rot | nein | 3 |
| Ausführungsrecht `Errors.kt` | Hash aller | 43 / 43 | keine | nein | 12 |
| CRLF in `Errors.kt` | Hash aller | 43 / 43 | keine | nein | 12 |
| neue, nicht versionierte Testklasse in `blf-security` | `blf-security` fährt | **0** / 33 | `blf-security` ×2 | **ja** | 0 |
| `TZ`, `LANG`, `LC_ALL` beim Gradle-Lauf | offen | 0 / 0 | keine | nein (Orakel blind) | 0 |

Zur gelöschten Testklasse: `blf-engine` behält `InMemory.kt`, Gradle 9 bricht ab („test sources present … did not
discover any tests“); `testJdk25` lief danach nicht mehr. Die Mutationen auf `docs/`, `tools/` und `gradlew` und die
Umgebung prüft das Orakel nicht: Gradle führt sie nicht als Eingang eines Test-Tasks.

### Architektur-Einheiten

Kein Orakel; stattdessen [`architektur.sh`](architektur.sh) mit echtem Lauf von `architecture-check` und des Fixtures
`ARCH-NEG-02` je Fall. Rohausgaben unter [`ausgaben/architektur/`](ausgaben/architektur/).

| Fall | Hash `architecture-check` versioniert / mit-neuen | Hash Fixture | `architecture-check` | Fixture `ARCH-NEG-02` | Befund |
|---|---|---|---|---|---|
| ohne Mutation | gleich / gleich | gleich | Exit 0 | OK | — |
| `spec/specification.md`: `blf-policy` aus der Kern-Zeile von SPEC-279 Nr. 2 | gleich / gleich | gleich | Exit 2, `ERROR rollen.txt: blf-policy ist Kern, SPEC-279 Nr. 2 nicht` | ABWEICHUNG | ja |
| `tools/repo/architecture/rollen.txt`: Zeile `blf-rules` gelöscht | gleich / gleich | gleich | Exit 2, zwei `ERROR` | ABWEICHUNG | ja |
| neue, nicht versionierte Quelle in `blf-engine` mit Spring-Import | gleich / geändert | gleich | Exit 1, `FAIL HEX-02 …` | ABWEICHUNG | ja (versioniert) |
| versionierte `build.gradle.kts` in einem Verzeichnis ohne Projekt | gleich / gleich | gleich | Exit 2, `ERROR … gehoert zu keinem Projekt` | ABWEICHUNG | ja |

Was `architecture-check` liest (aus `tools/repo/architecture-check.sh` und `build-logic/…/architecture/`):

- a-check über den ganzen Arbeitsbaum, nur lesend eingebunden, gefiltert durch `exclude` in `.a-check.yml`: jede
  `.kt`- und `.java`-Datei ausserhalb von `build/`, `src/test/`, `build-logic/`, `tools/`, `gradle/`, `.harness/` und
  `docs/` — versioniert, neu oder ignoriert;
- `tools/repo/architecture/rollen.txt`, `verzeichnisse.txt`, `kanten.txt`, `technik.txt`, `ausnahmen.txt`;
- `spec/specification.md`, Abschnitt SPEC-279 (Ports, Tabelle der Rollen, Tabelle der zweiten Rollen);
- `.a-check.yml` als Text, `settings.gradle.kts`, jede `build.gradle.kts` der Projekte (Kanten auch auf externe
  Module) und jede `build.gradle.kts` im Baum ausserhalb versteckter Verzeichnisse und der übersprungenen Namen;
- Haupt-Quellen `src/main/kotlin` und `src/main/java` jedes Projekts und deren übersetzte Klassen (Bytecode);
- das Datum (`LocalDate.now(ZoneOffset.UTC)`) gegen `expiresAt` jeder Ausnahme.

Ein Fixture liest dazu `tools/repo/architecture-fixtures.sh`, sein Verzeichnis (`erwartet`, `baum/`, `aenderung.sh`)
und eine Kopie von `git ls-files -co --exclude-standard`: neue Dateien gehen ein, Dateien, die eine globale
Ignore-Regel des Rechners trifft, nicht. Die Eingangsmenge der ADR deckt davon `spec/specification.md`,
`tools/repo/architecture/*.txt`, fremde `build.gradle.kts`, neue und ignorierte Dateien und das Datum nicht; Testquellen
nimmt sie mit, ohne dass a-check oder der Task sie lesen.

### c) Gefälschter und verdeckter Stempel

[`faelschung.sh`](faelschung.sh); grüner Lauf, dann Stempel aller Einheiten. Volllauf heisst `gradle.sh test` mit der
Up-to-date-Sperre wie im Repository. Rohausgaben unter [`ausgaben/faelschung/`](ausgaben/faelschung/).

| Fall | `entscheide` `blf-security` | Volllauf | Befund nach Nr. 8 |
|---|---|---|---|
| rote Testklasse versioniert, alter Stempel | `fahren` | Exit 1, `:blf-security:test FAILED` | keiner (nicht übernommen) |
| rote Testklasse versioniert, Stempel von Hand (`schreibe` ohne Lauf) | `uebernehmen` | Exit 1 | `test-blf-security-jdk21` |
| rote Testklasse nicht versioniert, alter Stempel | `uebernehmen` | Exit 1 | `test-blf-security-jdk21` |
| Init-Skript im Gradle-User-Home setzt `openiam.jvm.test=99` | alle 12 `uebernehmen` | Exit 1, `:blf-api:test FAILED` | `test-blf-api-jdk21` |

Der Fall „von Hand“ ist der in der ADR akzeptierte; der Volllauf findet ihn. Die beiden letzten Fälle brauchen keine
Fälschung: Der Stempel ist echt, der Hash erfasst den Eingang nicht. In allen roten Läufen bricht Gradle nach dem ersten
roten Test-Task ab; `testJdk25` derselben Projekte lief nicht, der Volllauf nennt also nur eine der betroffenen
Einheiten.

### d) Ersparnis

| Änderung | übernommen | gefahren |
|---|---|---|
| reine Doku unter `docs/` | 43 von 43 | 0 |
| nur Hauptquelle in `open-iam-domain` | 10 von 43 (alle übrigen Test-Einheiten) | 33 (2 Test, `architecture-check`, 30 Fixtures) |

Jede Änderung in einem Projektverzeichnis fährt die 31 Architektur-Einheiten, weil sie alle Projekte als Eingang haben;
die Ersparnis liegt bei den Test-Einheiten.

## Befunde

1. **Neue, nicht versionierte Dateien** gehen in Gradle, a-check und die Fixture-Kopie ein, nicht in einen Hash über
   `git ls-files`. Gemessen: Testklasse (b), Quelle mit verbotenem Import (Architektur), roter Test unter echtem Stempel
   (c). Mit `git ls-files -co --exclude-standard` ändert sich der Hash in allen drei Fällen; ignorierte Dateien (globale
   Ignore-Regel des Rechners) fehlen auch dann.
2. **`spec/specification.md` ist Eingang der Architektur-Einheiten** (Abschnitt SPEC-279). Die ADR sagt in Nr. 4,
   `spec/` sei kein Eingang und eine reine Doku-Änderung übernehme jede Einheit; gemessen kippt eine Änderung nur dort
   `architecture-check` von Exit 0 auf 2.
3. **`tools/repo/architecture/*.txt`** (Rollen, Verzeichnisse, Kanten, Technik, Ausnahmen) fehlen in der Eingangsmenge.
4. **`build.gradle.kts` ausserhalb der Projekte**: Die Vorprüfung sucht sie im ganzen Baum; die Eingangsmenge kennt nur
   Projektverzeichnisse, darum sieht keine Variante des Hashes sie.
5. **Gradle-User-Home** (`init.d/`, `gradle.properties` unter `.harness/state/tools/gradle`): Ein Init-Skript macht
   einen Test rot, alle zwölf Stempel bleiben gültig. Weder Repository noch Rahmen aus Nr. 5 erfassen diesen Zustand.
6. **Datum** bei `architecture-check`: Eine Ausnahme mit `expiresAt` kippt das Ergebnis ohne Änderung eines Eingangs.
   Nicht gemessen; heute steht keine Ausnahme in `ausnahmen.txt`, die Fixtures nutzen 2020 und 2099.
7. **`gradlew`** startet jeden Lauf, steht nicht in der Eingangsmenge (nur `gradle/wrapper/`); Gradle sieht es nicht,
   das Orakel ist hier blind.
8. **Umgebung**: `TZ`, `LANG`, `LC_ALL` ändern weder Hash noch Up-to-date-Urteil von Gradle. Heute hängt kein Test davon
   ab; erfasst ist sie erst mit dem Rahmen aus Nr. 5.
9. **Volllauf nennt nur die erste rote Einheit**: `gradle.sh test` läuft ohne `--continue`, Nr. 8 verlangt die Einheit
   je Befund.
10. **Übersetzen ohne Einheit**: `make test` übersetzt alle Artefakte samt Quellsatz `durchstich` der Referenzanwendung
    (`SPEC-024`). `architecture-check` übersetzt nur `main`; Projekte ohne Tests und `src/durchstich/` deckt keine
    stempelbare Einheit. Ein Übersetzungsfehler dort fiele unter Stempeln nicht auf. Aus dem Build abgeleitet, nicht
    gemessen.

## Überapproximationen

- Kommentar in build-logic, `libs.versions.toml`, `verification-metadata.xml`, `jvm-targets.properties`,
  `gradle.properties`, `settings.gradle.kts`, Ausführungsrecht und CRLF: Hash aller 43, Gradle fährt keinen Test (12 je
  Mutation). Erwartet nach Option F der ADR (Hash über Quelltext).
- Testquellen und Testressourcen erreichter Projekte: eine Änderung an den Tests von `blf-engine` fährt `blf-policy`
  (2 je Mutation); Gradle legt Testquellen eines anderen Projekts nicht auf den Klassenpfad.
- Testquellen in den Architektur-Einheiten: a-check und der Task lesen sie nicht, jede Teständerung fährt 31 Einheiten.

## Halten die Stempel?

Für die versionierten Eingänge der Test-Einheiten ja: Der Hash ist über Klone, `touch` und `umask` stabil, und keine
versionierte Mutation liess Gradle eine Einheit fahren, deren Hash gleich blieb. Nicht gegen neue Dateien, den Zustand
des Gradle-User-Home und die Umgebung, solange Nr. 5 nicht umgesetzt ist — dort übernimmt `entscheide` einen echten
Stempel für einen roten Stand. Für die Architektur-Einheiten nein: Die Eingangsmenge der ADR verfehlt vier Eingänge,
darunter `spec/specification.md`, den die ADR ausdrücklich ausnimmt.

## Vorschläge an die Eingangsmenge (nicht in die ADR übernommen)

1. Dateimenge aus dem Arbeitsbaum, nicht aus dem Index: alle Dateien unter den Eingangspfaden ausser `build/`,
   `.gradle/`, `.kotlin/` — oder `entscheide` sagt `fahren`, sobald `git status --porcelain --ignored
   --untracked-files=all` unter einem Eingangspfad etwas anderes als Build-Ausgaben meldet.
2. Architektur-Einheiten: `tools/repo/architecture/` (ohne `fixtures/` bei `architecture-check`),
   `spec/specification.md` und die Liste aller `build.gradle.kts` des Baums in die Menge; den Satz „eine reine Änderung
   der Dokumentation übernimmt jede Einheit“ auf `docs/` beschränken.
3. Datum: Steht in `ausnahmen.txt` eine Ausnahme, gilt ein Stempel von `architecture-check` und der Fixtures nur bis
   zum frühesten `expiresAt`, oder das Datum geht in den Hash.
4. Rahmen aus Nr. 5 um den Werkzeugzustand erweitern: `gradle.sh` verweigert oder hasht `init.d/`, `init.gradle*` und
   `gradle.properties` im Gradle-User-Home.
5. `gradlew` in die Menge jeder Einheit; „das Skript, das die Einheit fährt“ als Kette benennen (`gradle.sh`,
   `architecture-check.sh`, `architecture-fixtures.sh`).
6. Erreichte Projekte nur mit `src/main/` und Build-Datei, nicht mit Testquellen; Architektur-Einheiten ohne
   `src/test/`.
7. Volllauf mit `--continue`, damit Nr. 8 jede rote Einheit nennt.
8. Positivliste: Übersetzen aller Artefakte samt `durchstich` als eigene Einheit oder immer gefahren.
9. Die Hash-Funktion legt ihre Serialisierung fest und hängt nicht an der Ausgabeform von `find` und `sha256sum` des
   Rechners; `make stempel-fixtures` bekommt je Befund oben eine Mutation.

## Grenzen der Probe

- Ein Rechner, eine Plattform; Determinismus über Rechner ist nicht geprüft.
- Projektkanten als Text; Kanten aus Variablen oder Plugins sieht `stempel.sh` nicht (die ADR verlangt den Graphen).
- Das Gradle-Orakel deckt nur Eingänge, die Gradle selbst verfolgt; `gradlew`, Umgebung und Datum prüft es nicht.
- `orakel.sh` verglich beim Lauf mit einem Fehler, der bei leerer Liste der gefahrenen Tasks die Überapproximation als 0
  zählte. Abgelegt sind `befund` und `ueberapproximation` aus den beim Lauf gespeicherten Listen mit dem behobenen
  Vergleich neu berechnet; die übrigen Felder sind wie gelaufen.
- `faelschung.sh` lief zweimal; im ersten Lauf setzte das Init-Skript die Eigenschaft vor der Konvention und blieb
  wirkungslos. Abgelegt ist der zweite Lauf mit `afterEvaluate`.
- Die Gradle-Protokolle liegen nicht bei.

## Für Angriffe

```bash
S=docs/plan/adr/belege/0070/stempel.sh
git clone <quelle> /tmp/k && ln -s <repo>/.harness/state /tmp/k/.harness/state
bash $S -C /tmp/k hashes >vorher
# Mutation in /tmp/k anwenden
bash $S -C /tmp/k hashes >nachher; diff vorher nachher
bash $S -C /tmp/k dateien test-blf-security-jdk21     # was eingeht
bash docs/plan/adr/belege/0070/orakel.sh <quelle> /tmp/o untracked-test tz   # einzelne Mutationen
```

Offen für Angriffe: Projektkanten über `testFixtures`, Plugins oder Variablen; Dateinamen mit Leerzeichen, Tab oder
Backslash; symbolische Links in Quellverzeichnissen; Merge zweier Zweige mit Stempeln; andere `find`- und
`sha256sum`-Implementierungen.
