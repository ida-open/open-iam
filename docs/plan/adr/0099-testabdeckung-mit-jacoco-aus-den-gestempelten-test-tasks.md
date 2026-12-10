# ADR-0099: Testabdeckung mit JaCoCo aus den gestempelten Test-Tasks

**Status:** Accepted

**Datum:** 2026-12-10

**Autor:** Claude (Architect)

**Bezug:** keine Anforderung des Lastenhefts; die Abdeckung ist ein Werkzeug der Entwicklung, keine Zusage an den
Auftraggeber. [ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](0057-laufzeitversionen-je-baustein.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)

**Schärft:** [`SPEC-537`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-538`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-539`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-024`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-294`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)

Die drei neuen Kennungen sind hier reserviert; die Spezifikation legt sie mit dieser ADR an:

| Kennung | Ort | Inhalt |
|---|---|---|
| `SPEC-537` | §7, Zeile `make coverage-check`, `make coverage-fixtures` mit eigener Anmerkung | Werkzeug, Messgegenstand, Aggregation, gemessene Einheiten, Messdatei beim Stempel, Konfiguration mit Ausnahmen, Bericht, Exit-Codes, Fixture-Satz, Grenze (Nr. 1 bis 10) |
| `SPEC-538` | §3, `COVERAGE_LINE_TARGET` | Ziel 80 % Zeilen je Modul, keine Schwelle (Nr. 7) |
| `SPEC-539` | §3, `COVERAGE_LINE_FLOOR` | Untergrenze der Zeilen je Modul, Regel und Werte (Nr. 7) |

Fortgeschrieben, ohne neue Kennung: `SPEC-513` Anm. 6 (Messdatei in der Beleggruppe, Fixture-Satz
`fixtures-coverage-check`), `SPEC-024` (`make test` misst die Einheiten nach Nr. 4), `SPEC-294` Anm. 3 (ein Pin der
Untergrenzen).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Weder Spezifikation noch Build führen ein Werkzeug oder eine Schwelle für die Abdeckung von Zeilen oder Zweigen durch
Tests. `AGENTS.md` §3.6 nennt Coverage unter den Schwellen, die nur eine ADR senkt; eine Schwelle, die man senken
könnte, gibt es bisher nicht.

`make test` fährt je Gradle-Projekt mit Tests und je JDK ab seinem Übersetzungsziel einen Test-Task
([ADR-0057](0057-laufzeitversionen-je-baustein.md)), heute auf JDK 21 und 25. Jeder ist eine Einheit mit Stempel
([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 a)); eine Einheit mit passendem Stempel fährt nicht
und liefert damit auch keine Messdaten. [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)
Nr. 2 legt für zwei Einheiten den Bericht ihrer Fälle neben den Stempel, bei unverändertem Format des Stempels.
Tests mit Testumgebung liegen im Quellsatz `durchstich` und laufen außerhalb von `make gates`
([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)). Was der Build bezieht, trägt Version und
Prüfsumme ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 1); `gradle/verification-metadata.xml`
prüft heute keine Signaturen.

Gemessen ([`belege/0099/`](belege/0099/README.md), ein Erkundungslauf ohne Stempel, nur JDK 21, Test-Task `test` je
Projekt, Gradle direkt, JaCoCo 0.8.15 per Init-Skript): ohne Messung 303 s, mit Messung und Bericht je Modul 315 s,
also rund 4 % mehr. Die Auswertung aller Ausführungsdaten gegen den Hauptcode jedes Moduls brauchte 12 s samt Start von
Gradle. Zeilen insgesamt 76,7 %, Zweige 54,6 %. Je Modul streuen die Werte von 0 % (`blf-archive-postgresql`, nur durch
Durchstiche geprüft) bis 100 %. Allein durch die eigenen Tests gemessen, fällt ein Modul oft weit ab, weil seine Tests
in einem anderen Modul liegen:

| Modul | Zeilen, eigene Tests | Zeilen, alle Tests |
|---|---|---|
| `open-iam-api` | 14,0 % | 71,7 % |
| `open-iam-access-types` | 8,7 % | 100 % |
| `blf-api` | 54,2 % | 91,7 % |
| `blf-engine` | 51,1 % | 64,2 % |
| `blf-model` | ohne Test-Task (Tests in `blf-model-tests`) | 78,3 % |

Vorgaben des Operators: JaCoCo, verglichen mit Kover und Mutationstest; kein Mutationstest in `make gates`; alle
Testläufe von `make test` zählen gegen jedes Modul; das Gate prüft Zeilen, Zweige werden berichtet; Sperrklinke je
Modul mit Ziel 80 %; Testkits und Module ohne Hauptcode ausgenommen; die Durchstiche misst ein eigener Lauf außerhalb
von `make gates`; das Gate bremst die Entwicklung nicht spürbar.

Annahmen: Der Kotlin-Compiler erzeugt bei gleichen Eingängen und gepinnten Werkzeugen dieselben Klassendateien
(Grundlage der Klassen-Kennung von JaCoCo); ein schreibender Mensch plus Agenten, Linux x86_64, kein CI-Runner.

## Entscheidung

Wir wählen **JaCoCo mit Messdaten neben dem Stempel der Einheit auf dem Übersetzungsziel, aggregiert über alle
gemessenen Einheiten, und eine Sperrklinke der Zeilen je Modul** (Werkzeug C, Messort M4).

1. **Werkzeug.** JaCoCo 0.8.15: der Agent im Test-JVM, Auswertung über `org.jacoco.core` und `org.jacoco.report`. Der
   Build bezieht `org.jacoco.agent`, `org.jacoco.ant`, `org.jacoco.core` und `org.jacoco.report` samt der
   ASM-Bibliotheken (`org.ow2.asm`), die sie ziehen, von Maven Central; die Version steht in
   `gradle/libs.versions.toml`, die Prüfsummen in `gradle/verification-metadata.xml`. Kover und ein Mutationstest
   kommen nicht in `make gates`.
2. **Messgegenstand.** Die Hauptquellen (Quellsatz `main`, Kotlin und Java) jedes Gradle-Projekts. Gezählt werden
   Zeilen und Zweige, wie JaCoCo sie zählt; das Gate prüft die Zeilen, der Bericht nennt beide. Testquellen, der
   Quellsatz `durchstich`, `build-logic` und Werkzeuge sind nie Gegenstand.
3. **Aggregation.** Die Ausführungsdaten aller gemessenen Einheiten zählen gegen den Hauptcode jedes Moduls; eine Probe
   gilt als ausgeführt, wenn eine Einheit sie ausführte. Ein Test misst damit den Code, den er erreicht, gleich in
   welchem Modul er liegt.
4. **Gemessene Einheiten (JDK-Matrix).** Je Projekt misst allein die Einheit auf seinem Übersetzungsziel:
   `test-<Projekt>-jdk<z>`, `<z>` ist die Ausnahme des Artefakts in `gradle/jvm-targets.properties`, sonst `default`.
   Die Einheiten der übrigen JDK fahren ohne Agent, ihre Daten werden nicht zusammengeführt. Auf jeder JDK läuft
   derselbe Bytecode mit denselben Tests; eine zweite Messung fügte allein Pfade hinzu, die nur unter einer anderen JDK
   laufen.
5. **Messdatei neben dem Stempel.** Der Lauf einer gemessenen Einheit legt nach beobachtetem `PASS` mit ihrem Stempel
   `stempel/<Kennung>.abdeckung` ab: die Ausführungsdaten in Textform ohne Sitzung, also ohne Rechner und Zeit —
   Format-Version, Kennung, Eingangs-Hash der Einheit, dann je Klasse in Byte-Ordnung ihres Namens Klassen-Kennung,
   Name und Proben. Die genaue Form legt `SPEC-537` fest. Das Format des Stempels bleibt (vier Zeilen); wie bei den
   Berichten nach [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2 passt ein Stempel
   nicht, dessen Messdatei fehlt oder einen anderen Hash nennt: Die Einheit fährt. Eine übernommene Einheit liefert
   ihre Messdatei, eine gefahrene die frische. Trifft die Stichprobe
   ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8) eine gemessene Einheit, schreibt ihr Lauf die
   Messdatei neu; eine Abweichung zur vorigen ist kein Befund. Eine nicht stempelbare Einheit fährt in jedem Lauf, ihre
   Messdatei liegt unter `build/`, nicht unter `stempel/`. Die Messdatei ist kein Eingang des Hashes.
6. **Gate.** `make coverage-check` läuft in `make gates` nach `make test`. Es liest je gemessener Einheit die Messdatei
   samt Herkunft (`gelaufen`, `stichprobe`, `uebernommen`, `nicht-stempelbar`, wie
   [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 3) und wertet sie gegen die
   Hauptklassen aus, die derselbe `make gates` übersetzt hat. Der Bericht folgt
   [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) (JSON und JUnit XML): je Modul Zeilen
   und Zweige mit gedeckt und gesamt, Untergrenze, Abstand zum Ziel, Ergebnis, die Herkunft je Einheit. Exit 0: jedes
   Modul hält seine Untergrenze. Exit 1: ein Modul liegt darunter, mit Modul, Ist und Untergrenze. Exit 2,
   Werkzeugfehler, nie grün: eine gemessene Einheit ohne `PASS` oder ohne Messdatei; Messdaten einer Klasse, deren
   Kennung nicht zur übersetzten Klasse gleichen Namens passt; ein Modul mit Hauptcode ohne Eintrag in der
   Konfiguration; ein Eintrag ohne Modul oder ohne Hauptcode; eine unlesbare Konfiguration oder Messdatei.
7. **Sperrklinke je Modul.** Die Untergrenze der Zeilen ist das größte Vielfache von 5 unter dem aggregierten Ist-Wert,
   bei einem Ist von 0 % die 0. Ziel aller Module sind 80 % Zeilen; das Ziel ist keine Schwelle, der Bericht nennt den
   Abstand. Die Anfangswerte ergibt die Regel aus dem ersten Lauf des Gates auf dem Stand, der es einführt, nicht aus
   der Erkundung. Die Werte stehen in der Spezifikation (`SPEC-539`) und in der Konfiguration, die das Gate liest; ein
   Pin des Moduls `pinsync` von d-check hält beide gleich. Anheben schreibt Spezifikation und Konfiguration fort, ohne
   ADR; Senken braucht eine ADR (`AGENTS.md` §3.6). Ergibt die Regel für ein Modul eine höhere Untergrenze als die
   geltende, nennt der Bericht das als Hinweis, Exit 0.
8. **Ausnahmen**, geschlossen, in der Konfiguration mit Grund: `blf-testing` und `open-iam-testing`, Testkits mit
   Testcode in `src/main`, Grund `testkit` — ihre Abdeckung misst Testcode, nicht Produktcode. Ein Modul ohne
   Hauptcode hat nichts zu messen und steht nicht in der Konfiguration. Jede weitere Ausnahme ist eine Senkung und
   braucht eine ADR.
9. **Adapter mit Durchstichen.** Für `blf-persistence-postgresql`, `blf-archive-postgresql` und `referenzanwendung`
   hält das Gate die Untergrenze aus den Tests ohne Testumgebung nach Nr. 7 — eine Sperrklinke, kein Maß ihrer
   Prüfung. Die Abdeckung durch die Durchstiche misst ein eigener Lauf außerhalb von `make gates`, mit demselben
   Werkzeug an den Tasks des Quellsatzes `durchstich`; er berichtet, hat keine Schwelle und ist nie gestempelt
   ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)). Er bekommt seinen Eintrag in der
   Spezifikation mit seinem Bau.
10. **Fixture-Satz.** `fixtures-coverage-check` ist ein Fixture-Satz nach
    [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) und wird Einheit mit seiner Nennung in
    `SPEC-513`; `make coverage-fixtures` fährt ihn. Fälle: ein Modul unter seiner Untergrenze (Exit 1), eines genau auf
    ihr (Exit 0), eine fehlende Messdatei und eine fremde Klassen-Kennung (je Exit 2).
11. **Herkunft.** Der Plan des einführenden Laufs nennt je Komponente Version, Repository und Signaturprüfung, bevor
    die Prüfsumme committet wird (`AGENTS.md` §3.1). Die Signaturen der JaCoCo- und ASM-Artefakte werden gegen den
    Schlüssel ihres Herausgebers geprüft. Kann Gradle sie nicht prüfen, ohne `verify-signatures` für alle Komponenten
    einzuschalten, prüft der Lauf sie bei der Aufnahme selbst und nennt Fingerabdruck und Ergebnis; ist eine nicht
    prüfbar, legt er sie dem Menschen vor. JaCoCo steht unter EPL-2.0, ASM unter BSD-3-Clause; beide sind Werkzeug des
    Builds und Teil keines veröffentlichten Artefakts.

Dass `make coverage-check` übernommene Messdaten auswertet, ist keine Lockerung: Die Schwelle ist neu, und ein
übernommenes Ergebnis ist ein Lauf mit gleichem Eingang ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)
Nr. 1).

## Verglichene Alternativen

**Werkzeug:**

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: keine Messung | Kein Aufwand, keine Laufzeit | Ungetesteter Code fällt nur im Review auf; `AGENTS.md` §3.6 nennt eine Coverage-Schwelle, die es nicht gibt |
| B — Kover (Gradle-Plugin von JetBrains) | Kennt Kotlin-Konstrukte (Inline-Funktionen, erzeugte Methoden) genauer; Prüfregeln mit Untergrenze je Projekt eingebaut; Aggregation über Projekt-Abhängigkeiten | Eigenes Plugin und eigener Agent mehr zu pinnen; seine Prüf-Tasks hängen an den Test-Tasks und fahren sie, gegen die Übernahme der Stempel; das Rohformat seiner Daten ist intern, eine Textform neben dem Stempel bräuchte eine nicht zugesagte Schnittstelle |
| **C — JaCoCo (gewählt)** | Das Gradle-Plugin `jacoco` liegt Gradle bei; stabiles Format der Ausführungsdaten und eine öffentliche Bibliothek zum Lesen, Schreiben und Auswerten, damit Textform und Aggregation in eigener Hand; gemessen: 4 % Mehrzeit, 12 s Auswertung | Zählt manche vom Kotlin-Compiler erzeugte Zeilen als ungedeckt, die Kover filtert; vier Artefakte plus ASM mit Prüfsumme und Signatur zu pflegen |
| D — Mutationstest (PIT) | Misst, ob Tests Fehler finden, nicht nur, ob sie Code ausführen | Laufzeit ein Vielfaches des Testlaufs, nicht gemessen; Kotlin-Unterstützung über ein Zusatz-Plugin; bremst die Entwicklung. Ob und wann ein Mutationslauf außerhalb von `make gates` läuft, entscheidet der Operator gesondert |

**Messort bei Stempeln und JDK-Matrix:**

| Option | Pro | Contra |
|---|---|---|
| M1 — Allein die gefahrenen Einheiten messen | Kein Mechanismus am Stempel | Nach einer Doku-Änderung fahren zwei Einheiten der Stichprobe; der Wert eines Moduls hinge davon ab, welche Einheiten zufällig fuhren — kein Gate, nur Rauschen |
| M2 — Eigenes Target fährt in jedem `make gates` alle Test-Tasks der Ziel-JDK mit Messung neu | Keine Messdaten in Git; immer frisch | Rund 315 s je Lauf (gemessen), gegen die Vorgabe und den Trigger der [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (`make gates` über 60 s); jeder Test fährt zweimal |
| M3 — Dasselbe Target als eigene gestempelte Einheit | Fährt nur bei geändertem Eingang | Ihre Hülle sind alle Projekte: Fast jede Code-Änderung fährt alle Tests ein zweites Mal, rund 315 s |
| **M4 — Messdatei neben dem Stempel, nur das Übersetzungsziel (gewählt)** | Übernommene Einheiten kosten nichts; gefahrene rund 4 % mehr; gilt per Git in jedem Klon und Arbeitsbaum; das Muster der Berichte nach [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) trägt, Format des Stempels und Hash bleiben | Messdateien in Git, die sich mit jedem Lauf ihrer Einheit ändern; mehr Ablage im Abschluss von `make test`; Pfade allein unter einer anderen JDK zählen nicht |
| M5 — Messdaten im lokalen Cache je Hash, außerhalb von Git | Nichts in Git, kein Diff | Jeder neue Klon und jeder Arbeitsbaum eines parallelen Laufs (`AGENTS.md` §6) fährt einmal alle Einheiten; im Review unsichtbar, derselbe Einwand wie gegen Option B der [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) |
| M6 — Wie M4, aber jede JDK messen und zusammenführen | Erfasst Pfade, die nur unter einer JDK laufen | Doppelte Messdateien und Mehrzeit für Daten, die fast vollständig gleich sind; heute kein Modul mit eigenem Pfad je JDK bekannt |

## Konsequenzen

- Positiv: Jeder `make gates` prüft die Zeilen jedes Moduls mit Hauptcode, über alle Tests ohne Testumgebung. Eine
  übernommene Einheit kostet keine Messung; eine gefahrene rund 4 % mehr, dazu die Auswertung (gemessen 12 s samt Start
  von Gradle, im Gate zu messen).
- Positiv: Module, deren Tests anderswo liegen (`open-iam-api`, `blf-model`, die Typ-Module), werden an ihrer
  tatsächlichen Abdeckung gemessen.
- Negativ: Der erste Lauf nach der Einführung fährt jede Einheit: Die Änderung an `build-logic` und `gradle/` ändert
  den Hash jeder Einheit ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a)), und jeder Stempel einer
  gemessenen Einheit ist ohne Messdatei. Akzeptiert, einmalig wie bei
  [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).
- Negativ: Unter `stempel/` liegen Messdateien, die sich mit jedem Lauf ihrer Einheit ändern; eine Änderung an einem
  Kernmodul ändert fast alle. Ihre Größe ist nicht gemessen; Grenze im Trigger.
- Negativ, akzeptiert: Eine von Hand geänderte Messdatei mit passendem Hash hält, bis die Stichprobe die Einheit trifft
  oder ihr Eingang sich ändert; die Stichprobe überschreibt sie dann, sie meldet sie nicht. Grund: Ausführungsdaten
  können zwischen Läufen schwanken (Threads, Zeitgrenzen), ein Byte-Vergleich ließe die Stichprobe wackeln; die Datei
  macht keinen Test grün, nur ein Modul über seine Untergrenze; sie steht im Diff, und die Hard Rule `AGENTS.md` §3.8
  verbietet sie.
- Negativ, akzeptiert: Pfade, die nur unter einer anderen JDK als dem Übersetzungsziel laufen, zählen nicht. Grund:
  derselbe Bytecode und dieselben Tests; heute kein solcher Pfad bekannt; Trigger.
- Negativ, akzeptiert: Für die drei Adapter mit Durchstichen ist die Untergrenze im Gate niedrig
  (`blf-archive-postgresql` 0 %); sie hält nur, dass ihre Tests ohne Testumgebung nicht weniger decken. Grund: Ihr
  Code ist für die Testumgebung geschrieben, die nach
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) außerhalb von `make gates` läuft.
- Negativ, akzeptiert: Zeilenabdeckung misst Ausführung, nicht Prüfung; ein Test ohne Zusicherung zählt. Grund: Der
  Mutationstest, der das misst, bremst zu sehr (Option D); das Review liest die Tests.
- Negativ, akzeptiert: Das Anheben einer Untergrenze erzwingt kein Gate, der Bericht nennt es nur. Grund: Eine
  Anhebungspflicht in jedem Lauf zwänge jede Verbesserung in eine Änderung der Spezifikation im selben Commit; bis
  zur Anhebung bleibt Abstand, keine Lücke unter dem Bestand der Einführung.
- Negativ, akzeptiert: JaCoCo zählt manche vom Kotlin-Compiler erzeugte Zeile als ungedeckt. Grund: Die Untergrenzen
  kommen aus derselben Messung, die Sperrklinke trifft das nicht; das Ziel von 80 % ist in solchen Modulen schwerer.
- Folgepflicht (Spezifikation): `SPEC-537` bis `SPEC-539` anlegen; `SPEC-513` Anm. 6 um die Messdatei der
  Beleggruppe und den Fixture-Satz, `SPEC-024` um die Messung, `SPEC-294` Anm. 3 um den Pin der Untergrenzen
  fortschreiben; die Historie nennt es.
- Folgepflicht (Build und Harness): JaCoCo mit Version, Prüfsumme und Signaturprüfung nach Nr. 11; der Agent allein an
  den Test-Tasks nach Nr. 4; Ablage, Übernahme und Entzug der Messdatei im Abschluss von `make test` und ihre
  Prüfung in `make stempel-check`; `make coverage-check` und `make coverage-fixtures` in `repo.mk` mit Zeilen in
  `harness/README.md` §Sensors und einer Sensor-Beschreibung unter `harness/sensors/`; der Pin in `.d-check.yml`.
- Folgepflicht (eigener Bau): der Lauf der Durchstiche nach Nr. 9 mit seinem Eintrag in der Spezifikation.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| JaCoCo, Auswertung aller Messdateien | Jedes Modul mit Hauptcode außer den Ausnahmen nach Nr. 8 hält seine Untergrenze der Zeilen; darunter Exit 1 mit Modul, Ist und Untergrenze; fehlende Messdaten, fremde Klassen-Kennung, Modul ohne Eintrag, Eintrag ohne Modul Exit 2 | `make coverage-check` |
| Fixture-Satz `fixtures-coverage-check` | Unter der Untergrenze Exit 1, genau auf ihr Exit 0, fehlende Messdatei und fremde Klassen-Kennung je Exit 2 | `make coverage-fixtures` |
| Stempel-Prüfung | Eine Messdatei gehört zum Stempel einer gemessenen Einheit nach Nr. 4, im festen Format, ohne fremdes Feld; sonst rot | `make stempel-check` |
| d-check `pinsync` | Die Untergrenzen in der Spezifikation und in der Konfiguration des Gates sind gleich | `make docs-check` |
| Umgebung | JaCoCo und ASM in der gepinnten Version mit Prüfsumme, ohne Netz | `make build-tools-verify`, Build mit `gradle/verification-metadata.xml` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Messdatei mit passendem Hash eine Klassen-Kennung trägt, die nicht zur übersetzten Klasse passt (Messgröße: ein
  Fall) — dann trägt die Annahme gleicher Klassendateien bei gleichem Eingang nicht;
- `make coverage-check` im Mittel einer Welle länger als 15 s braucht, oder `make gates` den Trigger der
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (60 s) reißt und die Messung daran Anteil hat;
- die Messdateien unter `stempel/` zusammen mehr als 5 MB tragen;
- in einer Welle zwei ADRs eine Untergrenze senken — dann ist die Regel nach Nr. 7 zu knapp;
- ein Modul Code hat, der nur unter einer anderen JDK als seinem Übersetzungsziel läuft;
- JaCoCo eine JDK oder Kotlin-Version nicht trägt, die das Repo pinnt, oder Kover eine zugesagte Schnittstelle für
  seine Rohdaten bekommt;
- der Operator einen Mutationslauf einführt;
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) `Deprecated` wird oder abgelöst wird — dann fällt der
  Messort.

## Belege

[`belege/0099/`](belege/0099/README.md): Erkundungslauf mit Laufzeiten mit und ohne Messung, Abdeckung je Modul
allein und aggregiert, Init-Skripte und Protokolle. Nicht gemessen: JDK 25, ein Lauf über `make test` mit Stempeln,
die Größe einer Messdatei, die Auswertung ohne Start von Gradle, Streuung.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-10 | Proposed | — |
| 2026-12-10 | Accepted (Operator) | slice-320 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
