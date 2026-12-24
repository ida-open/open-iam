# `make solid-check` — weist Inline-Suppression, Wartezeiten der Wanduhr in Testquellen und überschrittene Schwellen ab

## Vertrag

Rot heißt: Eine Kotlin- oder Java-Datei trägt Inline-Suppression (`SOLID-SUP-01`), eine Datei der Zone wartet auf der
Wanduhr (`SOLID-ZEIT-01`), oder eine Funktion, Klasse oder Schnittstelle überschreitet eine Schwelle aus
`tools/repo/solid/detekt.yml`, ohne dass eine gültige Ausnahme sie deckt (Exit 1). Exit 2 heißt Werkzeugfehler oder
ungültiger Prüfaufbau, und das Gate prüft ihn **vor** dem Start der Werkzeuge: eine Ausnahme mit leerem Feld, ohne acht
Felder, mit fremder Regel, mit einer Datei außerhalb der Prüfmenge, mit ungültigem Tag, doppelter `exceptionId` oder
ohne offenen Slice in `reviewIssue`;
eine Konfiguration, die `excludes`, `includes` oder `ignoreAnnotated` nennt, den Regelsatz `complexity` oder eine der
vier Regeln nicht genau einmal mit `active: true` führt oder mit `TooManyFunctions` mehr als Schnittstellen begrenzt;
eine Prüfmenge ohne Kotlin-Datei, mit einem Pfad mit `:` oder Zeilenumbruch oder mit einem Kotlin-Pfad mit Leerraum;
eine Wurzel des Repositorys mit `:` oder Leerraum. Danach ist Exit 2, wenn Gradle, Detekt oder Konsist scheitert, ein
Bericht fehlt, Konsist nicht genau die genannten Dateien liest oder Detekt eine unbekannte Regel meldet. Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; `make` selbst meldet
jeden Fehlschlag eines Rezepts mit 2. Regeln nach
[`SPEC-077`](../../spec/specification.md#spec-077--solid-heuristik-und-review-record) und
[`SPEC-111`](../../spec/specification.md#spec-111--solid-regelmatrix); Entscheidung
[ADR-0014](../../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), für `SOLID-ZEIT-01`
[ADR-0106](../../docs/plan/adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3, für den auflösenden Slice einer Ausnahme
[ADR-0221](../../docs/plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md).

`make solid-check` steht in `make gates`, nach den Prüfungen von Umgebung und Versionen. Überschreitungen im Bestand
decken befristete Ausnahmen in `tools/repo/solid/ausnahmen.txt`.

Bericht unter `build/reports/solid-check/` ([`SPEC-081`](../../spec/specification.md#spec-081--ci-gates-und-reports)):
je Befund eine Zeile `pfad:zeile: regel ergebnis [exceptionId]` auf stdout, `befunde.txt`
(`regel|modul|datei|zeile|ergebnis|exceptionId`), `solid-check.json` mit `gate`, `status` und `befunde[]`, je Befund
`ruleId`, `modul`, `datei`, `zeile`, `ergebnis` und `exceptionId` (`null` ohne Ausnahme), `solid-check.xml` als JUnit
XML, dazu die Rohberichte `detekt.xml`, `suppression.txt` und `wartezeit.txt`. Modul ist das Verzeichnis vor `/src/` im
Pfad. Ein Befund mit gültiger Ausnahme trägt `PASS` und deren `exceptionId`, einer mit abgelaufener `FAIL` und deren
`exceptionId`, auch wenn daneben eine gültige für dieselbe Regel und Datei steht. Eine abgelaufene Ausnahme ohne Befund
blockiert ebenso ([`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag)): Sie steht als `FAIL`
mit Zeile 0.

## Prüfer, Prüfmenge und Regeln

Prüfmenge sind die Kotlin- und Java-Dateien aus `git ls-files -co --exclude-standard` außer unter `docs/`, `tools/` und
`.harness/`, Test- und Hauptquellen gleichermaßen. Detekt und Konsist laufen in einem eigenen Gradle-Build,
`tools/repo/solid/pruefer`, gestartet über `tools/repo/gradle.sh solid`, netzlos; die Versionen stehen im Katalog
`gradle/libs.versions.toml`, die Prüfsummen in `tools/repo/solid/pruefer/gradle/verification-metadata.xml`
(`make build-checksums`, `make build-fetch`). Detekt erhält die Kotlin-Pfade in einer Argumentdatei (`@<datei>`), die
der Task `detekt` schreibt: Zeile 1 `--input`, Zeile 2 die Pfade als `<Wurzel>/<Pfad>`, mit `:` verbunden. Ihre Länge
hängt an keiner Grenze der Befehlszeile, weder an der Länge der Wurzel noch an der Zahl der Dateien. Detekt trennt die
Zeilen der Datei an Leerraum; deshalb weist das Gate Leerraum in einem Kotlin-Pfad und in der Wurzel ab, wie `:`.
Fehlt eines der gepinnten Artefakte im Cache, endet `make solid-check` mit Exit 2 und damit `make gates`; der Stempel
von `fixtures-solid-check` kann dabei übernommen sein, denn der Zustand der Werkzeuge ist kein Eingang eines Stempels
([ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Konsequenzen).

| Regel-ID | Prüft | Werkzeug und Ort |
|---|---|---|
| `SOLID-SUP-01` | jede Annotation `Suppress` oder `SuppressWarnings` in Kotlin, auch voll qualifiziert, über einen Import-Alias oder einen `typealias` (auch in Ketten), an jeder Stelle des Syntaxbaums: Datei, Deklaration, Accessor, Parameter, Ausdruck | Konsist liest und parst, geprüft wird sein Syntaxbaum; `tools/repo/solid/pruefer/src/main/java/solid/Suppression.java` |
| `SOLID-SUP-01` | `@SuppressWarnings` in Java, auch voll qualifiziert und mit Leerraum oder Zeilenumbruch zwischen den Teilen; Kommentare, Zeichenketten, Zeichen und Textblöcke entfernt ein Vorlauf | Textmuster in `tools/repo/solid-check.sh` |
| `SOLID-ZEIT-01` | in der Zone (Pfade mit `/src/test/` und `/src/testFixtures/`, Hauptquellen unter `blf/testing/*/` und `iam/testing/*/`) jeder Aufruf `sleep` auf `Thread`, `TimeUnit.<Einheit>` oder einer statisch importierten Einheit, ohne Empfänger nach einem Import von `java.lang.Thread.sleep` oder `java.lang.Thread.*`, jeder Aufruf `settle`, und `await`, `get`, `poll`, `tryAcquire`, `tryLock` und `awaitTermination` mit einem Argument, das `TimeUnit`, `Duration` oder eine Einheit von `TimeUnit` nennt; gemeldet wird die Zeile des Aufrufs mit Empfänger. Träger der Wanduhr und ohne Befund ist `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractClock.kt` | Kotlin: Syntaxbaum von Konsist, `tools/repo/solid/pruefer/src/main/java/solid/Wartezeit.java`; Java: Textmuster in `tools/repo/solid-check.sh` nach demselben Vorlauf, ohne Deklarationen |
| `MAX_CYCLOMATIC_COMPLEXITY` | zyklomatische Komplexität einer Funktion über `allowedComplexity` | Detekt `CyclomaticComplexMethod` |
| `MAX_LINES_PER_FUNCTION` | Zeilen einer Funktion über `allowedLines`, ohne Leer- und Kommentarzeilen | Detekt `LongMethod` |
| `MAX_LINES_PER_CLASS` | Zeilen einer Klasse über `allowedLines`, ohne Leer- und Kommentarzeilen | Detekt `LargeClass` |
| `MAX_FUNCTIONS_PER_INTERFACE` | nicht private Funktionen einer Schnittstelle über `allowedFunctionsPerInterface` | Detekt `TooManyFunctions` |

Die wirksamen Schwellen stehen allein in `tools/repo/solid/detekt.yml`; ihre Anfangswerte sind
[`SPEC-178`](../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../spec/specification.md#3-defaults-und-konstanten), und jede Lockerung braucht eine ADR (`AGENTS.md`
§3.6). Detekt fährt nur diese vier Regeln; jede andere ist aus, und meldet Detekt eine, endet das Gate mit Exit 2.

## Ausnahmen

`tools/repo/solid/ausnahmen.txt`, je Zeile eine Ausnahme mit den acht Feldern aus
[`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag):
`exceptionId|ruleId|scope|owner|rationale|approvedBy|expiresAt|reviewIssue`. `ruleId` ist eine der vier Schwellen oder
`SOLID-ZEIT-01`,
`scope` eine Datei der Prüfmenge, `expiresAt` ein Tag `JJJJ-MM-TT`, gültig bis einschließlich (UTC). Eine Ausnahme deckt
jeden Befund ihrer Regel in ihrer Datei. Für `SOLID-SUP-01` gibt es keine: Eine Ausnahme von einer Linter-Regel steht in
dessen zentraler Konfiguration, und eine Inline-Suppression bleibt ein Befund
([`SPEC-111`](../../spec/specification.md#spec-111--solid-regelmatrix)). Ein Ausschluss über die Konfiguration von
Detekt ist Exit 2, keine Ausnahme.

`reviewIssue` ist die Kennung `slice-<Nummer>` des einen Slice, der die Ausnahme auflöst, mit mindestens drei Ziffern,
ohne Pfad und Titel. Er ist offen, wenn sein Plan `<Kennung>-*.md` unmittelbar in `open/`, `next/` oder `in-progress/`
unter `docs/plan/planning/` liegt und keiner mit dieser Kennung unter `done/`, auch nicht in einem Wellen-Ordner. Sonst
endet das Gate mit Exit 2 und nennt Ausnahme und Slice. Bevor der Plan nach `done/` geht, ist die Zeile entfernt oder
nennt einen anderen offenen Slice.

`bash tools/repo/solid-check.sh --nur-ausnahmen` hält allein die Ausnahmen gegen diese Regeln, ohne Ablauf,
Konfiguration und Werkzeuge, und lässt den letzten Bericht stehen. `make docs-check-host` ruft es bei jedem Lauf
([`docs-check.md`](docs-check.md#ausnahmen-von-make-solid-check)).

## Beispiele

`make solid-fixtures` (in `make gates`) fährt `solid-check` einmal allein über `tools/repo/solid/fixtures/beispiel/`,
mit `tools/repo/solid/fixtures/ausnahmen.txt`, dem festen Tag 2030-06-15 und `Z04` als Träger der Wanduhr, und
vergleicht die Befundzeilen als Multimenge mit `tools/repo/solid/fixtures/erwartet.txt`; jede Zeile nennt ihren Fall,
der Fall ist der Anfang des Dateinamens. Derselbe Lauf zählt in `solid-check.json` je Schlüssel der Feldmenge die
Vorkommen im ganzen Bericht: `gate`, `status` und `befunde` einmal, die Schlüssel eines Befunds so oft wie der Lauf
Befundzeilen hat; weicht eine Zahl ab, ist `make solid-fixtures` rot. Dazu läuft jede ungültige Ausnahme, jede
Konfiguration mit Ausschluss oder abgeschalteter Regel und eine Prüfmenge allein aus Java aus
`tools/repo/solid-fixtures.sh` für sich und muss vor den Werkzeugen mit Exit 2 enden; eine Konfiguration mit einer
fremden Regel (`MagicNumber`) endet nach den Werkzeugen mit Exit 2.

Den Stand der Slices stellt der Lauf in einem eigenen Planungsverzeichnis (`--planung`). `A-GUELTIG`, `A-GUELTIG-NEBEN`
und `Z-GUELTIG` nennen je einen Slice in `open/`, `next/` und `in-progress/`. `E08-FORM` bis `E16-PFAD` enden vor den
Werkzeugen mit Exit 2 und nennen Ausnahme und Grund: falsche Form, auch mit Titel oder Pfad, Plan fehlt, abgeschlossen,
archiviert, Nummer nur Anfang einer anderen, offen und abgeschlossen zugleich, Plan in einem Unterordner von `open/`.
Mit `--nur-ausnahmen` enden die Ausnahmen der Beispiele trotz abgelaufener mit Exit 0 und `E10-DONE` mit Exit 2, ohne
Werkzeuge und mit unverändertem Bericht.

Die Grenzprobe richtet in diesem gestellten Baum einen eigenen Gradle-Cache ein. Im Vollgate wird der Startbestand
nach `solid-check` und `stempel-probe` aus dem Checkout kopiert.

Dazu baut der Lauf unter seinem Arbeitsverzeichnis eine Wurzel aus den Dateien, die das Gate liest (die beiden Skripte
`tools/repo/solid-check.sh` und `tools/repo/gradle.sh`, `tools/repo/tool-pins.txt`, `tools/repo/solid/pruefer/`,
`tools/repo/solid/detekt.yml`, Katalog, Wrapper, `gradle.properties` und JDK-Ziele von Gradle, die Verknüpfung zu den
Werkzeugen), mit `git init`. Darin liegen unter einem Verzeichnis aus drei Teilen mit je 200 Zeichen eine Kopie von
`H02` und so viele Dateien ohne Befund, dass die Kotlin-Pfade als `<Wurzel>/<Pfad>`, mit `:` verbunden, mehr als
131072 Bytes ergeben, die Grenze eines einzelnen Arguments unter Linux; der Lauf misst die Länge an der Liste von git.
`solid-check` muss dort mit Exit 1 und genau der Befundzeile von `H02` enden. Je ein Kotlin-Pfad mit Leerzeichen, Tab
und Wagenrücklauf, ein Pfad mit `:`, eine Wurzel mit Leerzeichen, eine mit Tab und eine mit `:` (die Wurzeln über eine
Verknüpfung) enden für sich vor den Werkzeugen mit Exit 2 und der Meldung ihres Grundes. Ohne Fall bleiben die übrigen
Leerraumzeichen (`\v`, `\f`) und eine Datei, die Konsist nicht liest.

| Fall | Belegt |
|---|---|
| `S01` | `@Suppress` an einer Funktion, die ohne ihn `LongMethod` träfe: der Befund ist `SOLID-SUP-01`, Detekt schweigt |
| `S02` | `@file:Suppress` |
| `S03` | `@kotlin.Suppress` und ein Import-Alias von `Suppress` |
| `S04` | `@SuppressWarnings` und `@java.lang.SuppressWarnings` in Kotlin, an Konstruktorparameter, Parameter, lokaler Variable und Variable einer lokalen Funktion |
| `S05` | Kommentar und Zeichenkette ohne Befund |
| `S06` | Getter, Parameter eines Setters, Kette von `typealias`, annotiertes `object` als Ausdruck (Detekt schweigt dort), annotierter Ausdruck |
| `S07` | `typealias` auf `` `Suppress` `` und `` kotlin.`Suppress` ``, Alias-Name in Backticks, `` @`Suppress` `` |
| `J01` | Java: einfach, voll qualifiziert, mit Leerraum nach `@`; Kommentarzeilen und Text hinter `//` ohne Befund |
| `J02` | Java: hinter einem Blockkommentar auf derselben Zeile und nach `*/`, `@` und Name über zwei Zeilen, hinter einer Zeichenkette mit `//`, hinter einem Zeichen `'"'`; in Zeichenkette und Textblock ohne Befund |
| `J03` | Java: mehr als 200 Zeichen Kommentar bzw. 210 Leerzeilen zwischen `@` und Name |
| `H01` bis `H04` | je Schwelle ein Fall darüber (rot) und einer genau auf ihr (ohne Befund); `H04` dazu eine Klasse mit 30 Funktionen ohne Befund |
| `H05` | Messweise: 60 Codezeilen mit Leer- und Kommentarzeilen dazwischen, ohne Befund |
| `A01` | gültige Ausnahme, `expiresAt` ist der Tag des Laufs: `PASS` mit `exceptionId` |
| `A02` | abgelaufene Ausnahme (`ARCH-NEG-06`, [`SPEC-082`](../../spec/specification.md#spec-082--negative-architecture-fixtures)): `FAIL` mit `exceptionId` |
| `A03` | abgelaufene Ausnahme auf einer Datei ohne Befund: `FAIL` mit Zeile 0 und `exceptionId` |
| `A04` | abgelaufene und gültige Ausnahme nebeneinander für dieselbe Regel und Datei: `FAIL` mit der abgelaufenen |
| `Z01` | `ARCH-NEG-32`, Kotlin in `src/test/`: `Thread.sleep`, voll qualifiziert, `TimeUnit.<Einheit>.sleep`, `settle`, `await` mit `TimeUnit` und mit statisch importierter Einheit, `get`, `poll` über mehrere Zeilen, `tryAcquire`, `tryLock`, `awaitTermination` |
| `Z02` | Java in `src/test/`: `Thread.sleep`, `TimeUnit.<Einheit>` und `.sleep` über zwei Zeilen, `settle`, `await` mit Frist; Kommentar, Zeichenkette, `await()` ohne Frist und die Deklaration `settle` ohne Befund |
| `Z03` | gedeckte Ausnahme zu `SOLID-ZEIT-01`: `PASS` mit `exceptionId` |
| `Z04` | Träger der Wanduhr mit `Thread.sleep`: ohne Befund |
| `Z05` | `await()` ohne Frist, Warten über eine Uhr mit `Duration`, Kommentar und Zeichenkette: ohne Befund |
| `Z06` | `Thread.sleep` in `src/main/` außerhalb der Zone: ohne Befund |
| `Z07` | Kotlin: `sleep` nach `import java.lang.Thread.sleep` und `MILLISECONDS.sleep` nach Import der Einheit |
| `Z08` | Java: dieselben Formen nach `import static` |
| `Z09` | Kotlin: `sleep` einer eigenen Funktion ohne Import aus `Thread`: ohne Befund |
| `Z10` | Java: `sleep` einer eigenen Methode ohne statischen Import aus `Thread`: ohne Befund |
| `Z11` | `ARCH-NEG-32` in `src/testFixtures/`: `Thread.sleep` in einem Double der Test-Fixtures |

Der Fixture-Satz `fixtures-solid-check` liest allein den Prüfer; sein Stempel
([ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) hängt an `tools/repo/solid/detekt.yml`,
`tools/repo/solid/pruefer/`, `tools/repo/solid/fixtures/`, den beiden Skripten, der Cache-Bindung
`tools/repo/bind-worktree-tools.sh`, dem Start von Gradle (`tools/repo/gradle.sh`, `gradlew`, `gradle/wrapper/`,
`gradle.properties` der Wurzel, `gradle/jvm-targets.properties`, `tools/repo/tool-pins.txt`), an
`gradle/libs.versions.toml` und an `tools/repo/stempel.sh`.

Jeder Fixture-Satz hat neben sich einen ungestempelten Lauf oder ein Verify seines Werkzeugs in `make gates`; hier
ist es `make solid-check`, das über die Projektquellen nie gestempelt läuft. Ein übernommener Stempel macht `make gates`
deshalb nicht grün, wenn Detekt oder Konsist fehlen.

## Grenze — was das Grün nicht abdeckt

- Ein `typealias` auf `Suppress`, der außerhalb der Prüfmenge steht, ist unbekannt.
- Kotlin-Skripte (`*.kts`) liest Konsist nicht; Build-Dateien der Module hält die Allowlist von
  `make architecture-check` (`shapes`), die Build-Logik und die Wurzel-Build-Datei hält niemand.
- Das Java-Textmuster kennt keine Unicode-Escapes im Quelltext (`\u0040` für `@`); eine Annotation, die erst ein
  Prozessor erzeugt, sieht es nicht.
- Ein Ausschluss über eine andere Stelle von Detekt als die genannten Schlüssel, etwa eine geänderte Messweise
  (`ignoreSimpleWhenEntries`, `nestingFunctions`), erkennt die Prüfung der Konfiguration nicht; sie ist eine Änderung
  der Toolkonfiguration und läuft durchs Review.
- Konsist lässt Dateien unter dem Build-Verzeichnis der Wurzel aus; ein Paket `build` unter `src/` liest es. Liest
  Konsist nicht genau die genannten Dateien, endet das Gate mit Exit 2, statt still weniger zu prüfen.
- Eine gültige Ausnahme ohne Befund bleibt stumm: Sie erscheint nicht im Bericht, und bis zu ihrem Ablauf deckt sie
  jeden neuen Befund ihrer Regel in ihrer Datei. Nur eine abgelaufene Ausnahme ohne Befund meldet sich (Zeile 0).
- Eine Lockerung eines Werts in `tools/repo/solid/detekt.yml` lässt `make solid-check` grün, wenn der Bestand danach
  keinen Befund mehr trägt; rot wird `make solid-fixtures`, weil der rote Fall aus `H01` bis `H04` fehlt. Ändert
  derselbe Diff Wert, Beispiel und `erwartet.txt`, bleiben beide grün; dann hält allein das Review die Regel, dass
  jede Lockerung eine ADR braucht.
- Die Prüfung der Feldmenge zählt je Schlüssel die Vorkommen im ganzen Bericht und ordnet keines einem Befund zu.
  Sie prüft weder Werte, Typen noch den Aufbau des JSON: Ein Feld mit falschem Wert oder Typ, ein zusätzlicher
  Schlüssel, ein JSON ohne schließende Klammer und ein Ausgleich (ein Befund ohne, ein anderer mit doppeltem
  Schlüssel) bleiben unbemerkt; `solid-check.xml` trägt die Menge nicht. Sie liest allein den Bericht des Laufs der
  Beispiele (Status `FAIL`); ein Bericht mit Status `PASS` oder `ERROR` hat keinen Fall. Die Zuordnung je Befund braucht
  einen JSON-Parser, den das Inventar nicht führt. Trigger: ein Fehlbefund oder ein Schlüsselfehler, den die Zählung
  durchließ.
- Die Suche nach `excludes`, `includes` und `ignoreAnnotated` in `tools/repo/solid/detekt.yml` liest aus einer Pipe mit
  `grep -q` unter `pipefail`. Übersteigt die Datei den Puffer der Pipe (64 KiB), kann ein früher Treffer verloren gehen
  und das Gate grün bleiben. Wer `tools/repo/solid-check.sh` ändert, stellt die Suche auf eine Variable um wie in
  `tools/repo/architecture-check.sh`.
- Ob der Slice in `reviewIssue` die Ausnahme inhaltlich auflöst, prüft das Gate nicht; das hält das Review.
- `approvedBy` ist freier Text; gegen einen Kreis der Genehmigenden prüft das Gate nicht.
- `SOLID-ZEIT-01` prüft Namen, keine Typen: Ein Warten über eine Hilfsfunktion mit anderem Namen, ein
  `Condition.awaitNanos`, ein `join` mit Frist und eine Frist in einer Variablen (`latch.await(frist)`) treffen die
  Regel nicht; ein `get` mit einem Schlüssel vom Typ `Duration` trifft sie. Das hält das Review
  ([ADR-0106](../../docs/plan/adr/0106-steuerbare-uhr-im-testkit.md) §Konsequenzen). Das Java-Muster hält einen Namen
  mit einem Bezeichner davor für eine Deklaration. Ein `sleep` oder eine Einheit, die unter einem Alias importiert
  ist, trifft die Regel nicht; ebenso ein `sleep` ohne Empfänger in einer Klasse, die von `Thread` erbt, und ein
  `sleep` auf einer Variablen, die eine Einheit hält.
- Die Regel `SOLID-ISP-01` (Breite einer Schnittstelle) steht in der Fitness Function von
  [ADR-0014](../../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md) bei Konsist; der Lauf zählt sie mit
  Detekt, weil Detekt die Schwelle je Datei misst. Das ist Umsetzung, die Regel und ihre Schwelle gelten unverändert;
  der Wortlaut der ADR nennt das Werkzeug.
