# Abdeckung von `make architecture-check` durch a-check v0.24.0

Stand: 2026-12-01. Faktenlage für den Architect. Hier wird nichts entschieden. Gelesen wurden
`tools/repo/architecture-check.sh`, `architecture-fixtures.sh`, `.a-check.yml`, `tools/repo/architecture/*.txt`, alle
Dateien unter `build-logic/…/build/architecture/`, `harness/sensors/architecture-check.md`, die 48 Fixtures, SPEC-061,
-076, -080, -081, -082, -279, ADR-0014, ADR-0067, ADR-0068 und das Handbuch v1.48 zum Pin v0.24.0. Das Image
`ghcr.io/pt9912/a-check@sha256:188ae45c…` lief netzlos auf eigenen Mini-Bäumen unter `probe/`.

## 1. Was der Gradle-Teil heute tut (Kurzbild)

`architecture-check.sh` startet a-check per `docker run` (das liegt schon außerhalb von Gradle) und danach den
Gradle-Task `architectureCheck`. Der Task hat drei Teile:

1. Die **Vorprüfung** läuft in der Konfigurationsphase. Dafür wird `build-logic` übersetzt, der Projektcode nicht. Sie
   prüft den Prüfaufbau, den Modulgraph aus dem *ausgewerteten* Gradle-Modell (`ProjectDependency`/
   `ExternalModuleDependency` je Konfiguration außer `test*`), den Quelltext per Regex und überführt die
   a-check-Befunde.
2. Der **Bytecode** (ArchUnit) läuft nur, wenn die Vorprüfung nach Ausnahmen keinen offenen Befund hat. Dann hängt der
   Task an `classes` aller Module, d. h. **der Projektcode wird mit Kotlin übersetzt**.
3. **Ausnahmen und Bericht**: Ausnahmen nach SPEC-080 anwenden (Deckung, Ablauf), dazu JSON, JUnit XML und `exit-code`
   nach SPEC-081.

## 2. Abdeckungstabelle

Legende Spalte 3: „nein“ heißt, die Prüfung braucht keine Übersetzung. „ja“ heißt, sie hängt heute am Bytecode.
Legende Spalte 6: **voll** = a-check erkennt den Fall mit vorhandenen Mitteln. **teilweise** = nur einen Teil der Fälle,
oder nur mit merklichem Preis. **nein** = mit vorhandenen Mitteln nicht. Keine Zeile erreicht a-check samt Regel-ID nach
ADR-0068/SPEC-279. Die Regel-ID ist eine eigene Zeile (Nr. 13).

| # | Prüfung (heute im Gradle-Teil) | Spec/Regel-ID | Übersetzen? | a-check-Mittel | Grenze laut Handbuch (Zitat, §) | Machbarkeit |
|---|---|---|---|---|---|---|
| 1 | Prüfaufbau: jedes Gradle-Projekt hat genau eine Rolle; `rollen.txt` ↔ `settings.gradle.kts` (Exit 2) | SPEC-279 Nr. 2, SPEC-121 Nr. 4 | nein | layers (Rolle = Schicht-Glob); shapes `mode: exact` auf `settings.gradle.kts` pinnt die Modulliste | Abdeckungs-Hinweis: „Das ist **kein Befund**: der Exit-Code ändert sich dadurch nicht.“ (§2) | teilweise |
| 2 | Prüfaufbau: `kanten.txt` ↔ Modulliste | SPEC-061 | nein | shapes (`files`-Glob je Modul muss treffen) | „Exit-Code 2 statt eines stillen Grüns, wenn: ein `files`-Glob keine Datei trifft“ (§4). Ein neues Modul ohne Eintrag bleibt unbemerkt | teilweise |
| 3 | Prüfaufbau: Modul liegt im Verzeichnis seiner Rolle (`verzeichnisse.txt`) | SPEC-279 Nr. 2 | nein | layers: die Rolle *ist* das Verzeichnis-Glob | – (entfällt bei einer Quelle) | voll |
| 4 | Prüfaufbau: Verzeichnis mit `build.gradle.kts` außerhalb der Modulliste (Exit 2) | – (VERZEICHNIS-AUSSERHALB) | nein | keins | Globs „kennen bewusst keine Negation“ (§4, `exclude`); Abdeckung nur als Hinweis (§2) | nein |
| 5 | Prüfaufbau: Rollen und zweite Rollen gleich den Tabellen in SPEC-279 Nr. 2 und 2 b) (liest die Spec) | SPEC-279 Nr. 2 | nein | keins | a-check liest nur Quellen und `.a-check.yml` (§1) | nein |
| 6 | Prüfaufbau: `.a-check.yml` nennt jedes Modul unter `resolution.roots` und jede Technik unter `tech` | ADR-0014, ADR-0068 | nein | keins (Auflösungs-Hinweis nur bei Totalausfall) | „ist nur **ein Teil** Ihrer Schichten falsch konfiguriert, sagt a-check nichts“ (§2) | nein |
| 7 | Ausnahmen gültig: Felder vollständig, Datum, `ruleId` des Gates, Scope nennt ein Modul, keine Ausnahme für HEX-02 im Kern, `exceptionId` eindeutig (Exit 2) | SPEC-080, SPEC-076 b) | nein | keins (`allow`, `markers.ignore_symbols` haben weder Frist noch Owner) | ignore_symbols ist eine Allowlist ohne Frist (§3.5). ADR-0014: „eine Unterdrückung allein in der a-check-Konfiguration ist keine Ausnahme“ | nein |
| 8 | Modulgraph: jede Projektkante gegen die Matrix; Regel-ID nach Rollen (HEX-01/03/04/05, SPEC-061, SPEC-076.e/.f/.g/.d) | SPEC-061, SPEC-076, SPEC-279 Nr. 3 | nein | shapes: je Modul eine Regex über den `dependencies`-Block (Probe a2) | „a-check prüft **Text nach Normalisierung**, nicht die Gradle-Semantik: Was ein erlaubtes Plugin selbst einträgt, sieht es nicht — dafür braucht es eine Prüfung im Build.“ (§4) | teilweise |
| 9 | Modulgraph: Zyklen (Tarjan) | SPEC-076 a), HEX-01 | nein | shapes, nur implizit: ist jede Kante an die azyklische Matrix gebunden, entsteht kein Zyklus | kein Zyklus-Begriff im Handbuch; Regel-Liste §3.4 | teilweise |
| 10 | Modulgraph: Fremdkoordinaten gegen `technik.txt` je Rolle; Typmodul nur `org.jetbrains.kotlin`, BOM keine | HEX-02/03/04, SPEC-076.d, SPEC-061 | nein | shapes-Allowlist je Modul (Probe a: `a6`, `a7`) | wie Nr. 8. Dazu Regex: „automatisch verankert“, „sehen Text, keine Bestandteile“ (§4). Für TOML (Versionskatalog) gibt es keinen Dialekt | teilweise |
| 11 | Quelltext: Paket `adapter.driving`/`.driven` nur in Modulen mit zweiter Rolle | SPEC-279 Nr. 2 c) → HEX-01 | nein | constructs (Probe b: `Ausloeser.kt`) | „Treffer in Kommentaren zählen nicht“; Strings sind Heuristik-Grenze (§3.4, §4) | voll |
| 12 | Quelltext: Schnittstelle mit Port-Namen aus SPEC-279 Nr. 1 außerhalb der Port-Module; die Namensliste wird aus der Spec gelesen | HEX-05, SPEC-279 Nr. 7 a) | nein | constructs mit Namensliste als Regex (Probe b: `Entscheidung.kt`) | wie Nr. 11. Die Namensliste steht statisch in `.a-check.yml` | voll |
| 13 | Überführung: Exit/Form der a-check-Ausgabe; Befund → HEX-ID aus den Rollen beider Enden (Paket → Modul aus dem Quelltext); ohne Zuordnung Exit 2 | ADR-0014, ADR-0068, SPEC-121 Nr. 4 | nein | keins | Ausgabe ist `pfad:zeile: regel: meldung` (§2); a-check hat feste Regelnamen (§3.4) | nein |
| 14 | Bytecode: Klassenkante zu einem anderen Modul ohne Import (voll qualifizierter Name, Supertyp), auch in ein Paket der zweiten Rolle | HEX-01/03/04/05 | ja | constructs je Paketmuster; für Pakete der zweiten Rolle voll (Probe b: `Planer.kt`). Allgemein nur mit einer Konvention Paket = Modul | „a-check extrahiert Importe text-heuristisch“ (§2); FQN ohne Import ergibt keine Kante (Probe c) | teilweise |
| 15 | Bytecode: Technik-Paket ohne Import (FQN, transitiv, inferiert) im Hexagon und in fremden Adaptern | HEX-02/03/04, SPEC-076 a)/c) | ja | constructs je Technik-Präfix (Probe b: `Verbindung.kt`, `B1Fqn.kt`) | „Zeichenketten-Literale bleiben in allen Sprachen die bekannte Heuristik-Grenze“ (§4); Kotlin-Standardimport `java.lang.*` und inferierte Typen stehen nicht im Text | teilweise |
| 16 | Bytecode: Schnittstelle eines Adaptermoduls, die ein anderes Modul (außer der Komposition) implementiert oder aufruft | HEX-05, SPEC-279 Nr. 5 | ja | keins: Art „Schnittstelle“ und Nutzung sind nicht erkennbar. Die Importkante selbst meldet a-check, aber nicht als HEX-05 | „Es liest Importe text-basiert (kein vollständiger Parser je Sprache)“ (§7) | nein |
| 17 | Bytecode: Nutzung an der Grenze — Schnittstelle aus Kern/Anwendungsschicht (nicht Port-Modul) wird außerhalb implementiert oder aufgerufen; im Domain-Modell nur die Implementierung; ein Typverweis zählt nicht | HEX-05, ADR-0067 Nr. 7 b), SPEC-279 Nr. 5 | ja | keins | wie Nr. 16 | nein |
| 18 | Bytecode: Typmodul hängt nur an der geschlossenen Liste (JDK-Datentypen nach SPEC-254, Kotlin, Annotationen aus `blf-api`) | SPEC-076.d (ARCH-NEG-12) | ja | Importkanten: iam-types-Schicht; Fremdtypen: constructs nur als Blacklist (Probe b: B1, B6) | „Für eine Schicht-Blacklist außerhalb der Rolle `port` gibt es derzeit kein Werkzeug; das ist eine bekannte Lücke“ (§4). Eine Allowlist für Typen fehlt ganz; RE2 kennt kein Lookahead | teilweise |
| 19 | Ausnahmen anwenden: Deckung über `ruleId`+Modul+Pfadpräfix; eine abgelaufene bleibt Befund, dazu ein eigener Befund `SPEC-080` | SPEC-080 | nein | keins | wie Nr. 7 | nein |
| 20 | Bericht: JSON + JUnit XML + `exit-code`, Prüfmenge (Module, Kanten, Quelldateien, Klassen), `bytecode RUN/SKIPPED` | SPEC-081, SPEC-075 | nein (Zähler „Klassen“: ja) | keins | Befunde „auf stdout als `pfad:zeile: regel: meldung`“ (§2); a-check „**schreibt nie** in Ihr Repository“ (§1) | nein |

Nicht gezählt, weil sie mit dem Bytecode entfallen: Werkzeugfehler „Modul hat Quelltext, aber keine Klassendateien“ und
die Reihenfolge „Bytecode nur nach Vorprüfung ohne offenen Befund“.

**Zählung: 20 Prüfungen — voll 3 (Nr. 3, 11, 12), teilweise 8 (Nr. 1, 2, 8, 9, 10, 14, 15, 18), nein 9 (Nr. 4, 5, 6, 7,
13, 16, 17, 19, 20).** Auch bei „voll“ fehlt die Regel-ID: `construct-leak` und `shape-unlisted` stehen nicht in der
Menge `A_CHECK_REGELN` der Überführung, und ihre Zeilen tragen kein `import`. Heute endet jeder solche Befund deshalb
als „Befund ohne Zuordnung“ mit Exit 2.

## 3. Proben (alle unter `probe/`, je Verzeichnis `.a-check.yml`, `out.txt`, `err.txt`, `exit.txt`)

### (a) shapes auf `build.gradle.kts` — `probe/a-shapes/`, `probe/a2-shapes-regex/`

Die Allowlist ist der `plugins`-Block und der `dependencies`-Block von `blf-engine`, einmal literal, einmal als Regex
über die Matrixzeile: `dependencies\{((api|implementation)\(project\(":(blf-api|blf-model|blf-rules)"\)\);?)*\}`.

| Fall | Datei | Ergebnis (Exit 1 gesamt) |
|---|---|---|
| a1 erlaubt | Original | kein Befund |
| a2 unerlaubte Kante | `+ implementation(project(":blf-persistence-postgresql"))` | `shape-unlisted` an Zeile 5. Die Meldung nennt den **ganzen** normalisierten Block `dependencies{…;…}`, nicht die neue Kante |
| a3 Kante über Variable in derselben Datei | `val ziel = "…"`, `project(ziel)` | zwei Befunde: `val ziel=…` und der Block |
| a4 Kante außerhalb des Blocks | `dependencies.add("implementation", project(…))` | `shape-unlisted` |
| a5 Kommentare, Umbrüche | `// implementation(…)`, `api(\n project(…)\n)`, `/* */` | kein Befund (Normalisierung trägt) |
| a6 Fremdkoordinate | `implementation("com.mysql:mysql-connector-j:9.1.0")` | `shape-unlisted` |
| a7 Versionskatalog | `implementation(libs.postgresql)` | `shape-unlisted` (die Koordinate hinter dem Alias sieht a-check nicht) |
| a8 Kante über Convention-Plugin | `build.gradle.kts` unverändert, `openiam.library.gradle.kts` trägt `"implementation"(project(…))` | **kein Befund** in `a-shapes`. In `a2-shapes-regex` wird der Plugin-Datei eine eigene Shape gegeben; dann meldet sie `shape-unlisted` |
| a9 Teilmenge, andere Reihenfolge | `implementation(blf-rules)`, `api(blf-api)` | mit der Regex kein Befund. Eine Matrixzeile lässt sich als eine Regex je Modul schreiben |

Ergebnis: Kanten in der geprüften Datei findet shapes in jeder Schreibweise, auch über eine Variable. Unsichtbar bleiben
Kanten aus Dateien ohne Shape: Convention-Plugins (heute `openiam.library` mit Logik), Wurzel-`build.gradle.kts`,
`settings.gradle.kts` (`gradle.beforeProject`), `apply(from=…)`, Init-Skripte. Das sagt das Handbuch selbst (§4, Zitat
in Nr. 8). Ein Befund nennt den Block, nicht die Kante. Die Regel-ID müsste ein Wrapper aus der Meldung ableiten, und
dafür bräuchte er wieder die Matrix.

### (b) constructs mit Regex auf voll qualifizierte Namen — `probe/b-constructs/`

`\bjava\.sql\.` bekommt als Zone den JDBC-Adapter. Geprüft wurde in einem Typmodul ohne Import, dazu Ports und Pakete.

| Fall | Ergebnis |
|---|---|
| B1 `val wert: java.sql.Timestamp` ohne Import (Form von TYPMODUL-JDK) | `construct-leak` |
| `Verbindung.kt` `java.sql.Connection` im Kern (Form von BYTECODE-JDBC) | `construct-leak` |
| B2 derselbe Name in `//`, `/* */`, KDoc | kein Befund |
| B3 String `"java.sql.Timestamp"` | **Befund (Fehlbefund)** |
| B4 Raw-String über Zeilen | **Befund (Fehlbefund)** |
| B5 `java\n.sql\n.Timestamp` (Typ über Zeilen umbrochen) | **kein Befund**, auch nicht mit `java\s*\.\s*sql\s*\.`. Gematcht wird je Zeile. Ob Kotlin die Form übersetzt, ist nur aus der Grammatik geschlossen (`NL*` um `.`), nicht übersetzt geprüft |
| B6 `Thread?` ohne FQN (Kotlin importiert `java.lang.*` implizit) und `java.lang.ProcessBuilder` | nur der FQN meldet, `Thread` nicht (Form von TYPMODUL-JAVA-LANG) |
| B7/B8 `import java.sql.Timestamp` (auch `as Zeit`) | `app-impurity` aus `tech` **und** `construct-leak`, also doppelt |
| `fun interface PolicyPort` in `blf-policy`, Zone Port-Module | `construct-leak`; dieselbe Deklaration in `blf-api` meldet nicht |
| `package …rules.adapter.driving` in `blf-rules` (`^\s*package\s+[\w.]*\.adapter\.driv(ing\|en)\b`) | `construct-leak` (`^` greift je Zeile); `blf-engine` (erlaubt) meldet nicht |
| `Planer.kt` mit FQN `…engine.adapter.driving.Arbeiter` (Zone `/adapter/driving/`) | `construct-leak` (Form von BYTECODE-ZWEITE-ROLLE) |

Eine `construct-leak`-Zeile nennt nur das Muster und die Zone, nicht das getroffene Symbol.

### (c) FQN ohne Import als Kante — `probe/c-fqn/`, `probe/c2-fqn-literal/`

Kern (`app`) und Driven Adapter, `resolution` fixed-root wie im Repo.

| Fall | Ergebnis |
|---|---|
| C1 Rückgabetyp `io…persistence.Speicher` ohne Import | **keine Kante, kein Befund** |
| C2 Supertyp `: io…persistence.Verbindungsquelle` ohne Import | **keine Kante, kein Befund** |
| C3 `import …persistence.Speicher` | `app-impurity` |
| C4 `import …persistence.*` | `app-impurity` (Symbol `…persistence.`) |
| C5 Import in das Paket `adapter.driving` desselben Moduls, Schicht-Glob `blf/core/blf-engine/**/adapter/driving/**` | **kein Befund** (Glob mit `**` in der Mitte löst als Ziel nicht auf, §3.4) |
| C5 mit literalem Glob `…/fixture/engine/adapter/driving/**` | `app-impurity` |

Ergebnis: a-check zählt nur Importzeilen als Kante. Ein voll qualifizierter Name ohne Import ist für die Schicht-Regeln
unsichtbar. Erreichbar ist er nur über constructs (b), ohne Schichtbezug.

## 4. Was zwingend außerhalb von a-check bleibt — und ob ohne Übersetzen machbar

| Teil | Zeilen | Ohne Kotlin-Übersetzen des Projektcodes machbar? |
|---|---|---|
| Bericht JSON/JUnit/`exit-code`, Prüfmenge | 20 | ja: Text aus a-check-Ausgabe und Tabellen. Nur der Zähler „Klassen“ entfiele |
| Ausnahmen (Gültigkeit, Deckung, Ablauf, `SPEC-080`-Befund) | 7, 19 | ja: reine Tabellenlogik über Befundzeilen |
| Regel-ID HEX-01…05 / SPEC-061 / SPEC-076.x und Auswertung der Ausgabe | 13 (auch für 8–12) | ja: Rollentabelle, Paket → Modul aus `package`-Zeilen, Matrix. Für shapes müsste die Kante aus der Blockmeldung geparst werden |
| Prüfaufbau gegen Spec-Tabellen, verwaiste Build-Dateien, Vollständigkeit von `.a-check.yml` | 4, 5, 6 | ja: Text |
| Alles, was Typauflösung braucht: implementiert/ruft auf (16, 17), Art „Schnittstelle“, `java.lang.*`-Standardimport und inferierte Typen (Rest von 15, 18), geschlossene Typ-Allowlist (18) | 15–18 | **nein**: Dafür braucht es übersetzten Code (Bytecode) oder einen Kotlin-Parser mit Typauflösung, der selbst Kotlin-Compiler-Technik wäre |
| Kanten, die erst die Gradle-Auswertung zeigt (Plugins, andere Skripte) | Rest von 8–10 | Gradle-Konfigurationsphase ja (übersetzt `build-logic`, nicht den Projektcode), reiner Text nein |

Zu den Fixtures, aus dem Code gelesen und nicht gemessen: `dependsOn(classes)` greift nur, wenn die Vorprüfung nach
Ausnahmen ohne offenen Befund ist. Heute übersetzen damit der Lauf auf dem Arbeitsbaum und **18 der 48 Fixtures** den
Projektcode: BYTECODE-JDBC, BYTECODE-ZWEITE-ROLLE, HEX-05-ADAPTER-SCHNITTSTELLE, HEX-05-ADAPTER-SCHNITTSTELLE-KERN,
HEX05-GRENZE-DOMAIN, HEX05-GRENZE-KOMPOSITION, TYPMODUL-JDK, TYPMODUL-JAVA-LANG und alle zehn GEGENPROBE-*. Alle 48
übersetzen dazu `build-logic`, und zwar je Kopie: `build/` ist in `.gitignore` und wird nicht mitkopiert, Gradle läuft
mit `--no-daemon`. Fällt der Bytecode weg, kommen alle Fixtures ohne Übersetzen des Projektcodes aus. Fällt der ganze
Gradle-Teil weg und tragen Text-Werkzeuge Vorprüfung, Ausnahmen und Bericht, übersetzt kein Fixture mehr Kotlin.

Spec-Bindung (Fakt, keine Wertung): SPEC-076 verlangt „Bytecode-/Import-Abhängigkeiten“, SPEC-279 Nr. 3 HEX-01 „auf
Gradle-Ebene und im Bytecode“. Nr. 5 und ADR-0067 Nr. 7 b) definieren den Port über implementiert/ruft auf. ADR-0014
(Accepted) wählt Gradle-Projektgraph und ArchUnit als Träger. Ein Wegfall berührt diese Stellen.

## 5. Was bei Wegfall des Bytecode-Teils an Prüfschärfe verloren ginge

| Fixture (heute rot) | Befund heute | ohne Bytecode | mit constructs ersetzbar? |
|---|---|---|---|
| BYTECODE-JDBC | HEX-02 `java.sql.Connection` (FQN) | grün | ja (Probe b). Preis: Fehlbefund in Strings, Überführung muss `construct-leak` zuordnen |
| BYTECODE-ZWEITE-ROLLE | HEX-01 Kante in `adapter.driving` (FQN) | grün | ja (Probe b, `Planer.kt`), oder literale Globs je Paket (Probe c2) |
| TYPMODUL-JDK | SPEC-076.d `java.sql.Timestamp` | grün | ja, als Blacklist (`java\.sql\.`) |
| TYPMODUL-JAVA-LANG | SPEC-076.d `java.lang.Thread`, `ProcessBuilder` (FQN) | grün | nur in der FQN-Form; `Thread` ohne FQN nicht (Probe b, B6). Eine geschlossene Liste gibt es nicht |
| HEX-05-ADAPTER-SCHNITTSTELLE | HEX-05: Testkit implementiert Adapter-Schnittstelle (FQN) | grün (SPEC-061 durch Ausnahme gedeckt) | nein |
| HEX-05-ADAPTER-SCHNITTSTELLE-KERN | HEX-05 neben gedecktem HEX-01 | grün (Exit 0) | nein |
| HEX05-GRENZE-DOMAIN | HEX-05: Adapter implementiert Schnittstelle aus `blf-model` | grün | nein |
| HEX05-GRENZE-KOMPOSITION | HEX-05: Komposition ruft Schnittstelle aus `open-iam-identity` | grün | nein |

Auch die Gegenproben GEGENPROBE-TYPVERWEIS, -DOMAIN-AUFRUF, -KOMPOSITION, -VERTRAG-FACHMODULE und -TYPMODUL bleiben
grün, sagen dann aber nichts mehr aus: Sie prüfen, dass der Bytecode *nicht* zu viel meldet.
Bei GEGENPROBE-AUSNAHME fällt die
dritte PASS-Zeile (Quelle Bytecode) weg. Von den SPEC-082-Fällen geht kein ARCH-NEG-* verloren; alle ARCH-NEG-Fixtures
werden heute vor dem Bytecode rot. Verloren gingen die Nachweise zu HEX-05 nach SPEC-279 Nr. 5 / ADR-0067 Nr. 7 b), also
die Folgepflicht-Fälle von ADR-0067, und zu SPEC-076 d) für FQN- und implizite JDK-Typen. Allgemein ginge die
Absicherung gegen FQN-Kanten zwischen Modulen ohne Import verloren. Der Compiler deckt sie zum Teil: Ohne Projektkante
übersetzt ein solcher Code nicht (ADR-0067 §Fitness Function, Zeile „Compiler“). Innerhalb erlaubter, aber
rollenwidriger Kanten deckt er nichts, etwa bei transitiv erreichbaren Modulen oder Paketen der zweiten Rolle.

## 6. Fehlende Funktionen in a-check (Material für Issue-Entwürfe)

Vorab ins Handbuch geschaut: §10 (Änderungshistorie bis 1.48) führt **keine** der Lücken als geplant. Ausdrücklich als
Grenze oder Abgrenzung genannt sind: Gradle-Semantik („dafür braucht es eine Prüfung im Build“, §4 shapes), die
Schicht-Blacklist außerhalb `port` („bekannte Lücke“, §4), der Abdeckungs-Hinweis als „kein Befund“ (§2), Ziele unter
Globs mit `**` in der Mitte (§3.4, Handbuch 1.34), Strings als Heuristik-Grenze (§4, §6) und der Modus `namespace`
(„reserviert und noch nicht implementiert“, §4). §7 begründet die Textheuristik mit „hermetisch und schnell“. Ein Issue
zur Typauflösung stößt damit an eine Designgrenze. Ausdrücklich abgelehnt ist nichts davon.

| # | Was fehlt (allgemein) | Hängt bei uns daran | Heute näherungsweise? Preis | Vorschlag für die Form in a-check |
|---|---|---|---|---|
| F1 | Maschinenlesbarer Bericht (JSON, JUnit XML) je Befund: Regel, Datei, Zeile, Quell- und Zielschicht, Symbol bzw. Muster, Ergebnis; dazu Prüfmenge (Dateien, Kanten, Schichten) | 20, 13 | nein; heute parst ein Wrapper `pfad:zeile: regel: meldung` | `--format text\|json\|junit` auf stdout (Repo bleibt read-only); stabile Feldnamen; ADR-0014 nennt das als Trigger |
| F2 | Ausnahmen als Vertrag: ID, Regel, Scope (Glob, optional Symbol), Owner, Begründung, Genehmiger, Ablaufdatum, Ticket; Befund bleibt sichtbar als „gedeckt“; abgelaufene/unbenutzte Ausnahme ist Befund; ungültige Exit 2; verbotene Kombinationen (Regel × Schicht) | 7, 19 | nein; `allow`/`ignore_symbols` ohne Frist und ohne Spur im Ergebnis | `exceptions: [{id, rule, scope, symbol?, owner, reason, approved_by, expires, ref}]`, `exceptions_forbidden: [{rule, layer}]`, `--today YYYY-MM-DD` für reproduzierbare Läufe; Befunde `exception-expired`, `exception-unused` |
| F3 | Regel-ID/Kategorie je Kante konfigurierbar statt fester Regelnamen; Befund nennt Quell- und Zielschicht | 13 (auch 8–12) | nein; externe Überführung mit eigener Rollentabelle und Paket → Modul | `rule_ids: [{from: <schicht\|rolle>, to: …, id: "…"}]` plus `id:` an `tech`, `constructs`, `shapes`; in jeder Befundzeile `id`, `from`, `to` |
| F4 | Voll qualifizierte Namen ohne Import als Kante (Typangaben, Supertypen, Ausdrücke), JVM-Sprachen | 14, 15, 18 | teilweise über constructs je Präfix: Strings Fehlbefund, Umbruch unsichtbar, kein Schichtbezug, `tech`-Liste doppelt | Option je Sprache `extract: {qualified_names: true}`: Tokenfolgen `a.b.C` außerhalb Kommentar/String, die unter `package_base` auflösen oder ein `tech`-Muster treffen, als Kante; im Grenz-Hinweis gemeldet, was nicht greift |
| F5 | Kanten aus Build-Dateien (Gradle `project(":x")`, Maven-Koordinaten) als Kanten zwischen Schichten, inkl. `tech` auf Koordinaten | 8, 10 | teilweise über shapes-Regex je Modul (Probe a2): Matrix je Modul als Regex kopiert, Befund nennt ganzen Block, Plugins unsichtbar | `build_edges: {dialect: gradle-kotlin, files: […], modules: {"<name>": "<pfad>"}}`: jede erkannte Kante läuft durch `edges`/`tech`; Unerkanntes in der Datei bleibt `shape-unlisted` (Kombination mit shapes) |
| F6 | Zyklen zwischen Schichten bzw. Modulen als eigene Regel | 9 | nur implizit über eine azyklische Allowlist | Regel `cycle` über die Kanten aus F5 und Importe, Meldung nennt den Zyklus |
| F7 | Abdeckung als Befund (Opt-in): Datei oder Modulverzeichnis ohne Schicht, `roots` ohne Treffer, Markerdatei (`build.gradle.kts`) außerhalb deklarierter Module | 1, 2, 4, 6 | nein; Hinweis ohne Exit-Wirkung (§2) | `coverage: fail` und `resolution.<sprache>.strict: true`; `modules: {marker: "build.gradle.kts", declared: […]}` → `module-undeclared` |
| F8 | Ziel-Auflösung für Schicht-Globs mit `**` in der Mitte (Paket-/Unterordner-Schichten innerhalb eines Moduls) | 11, 14 (Pakete der zweiten Rolle) | ja: literale Globs je Paket (Probe c2) setzen festen Paketpfad voraus; oder constructs (Probe b) | Zielschicht aus dem real aufgelösten Dateipfad gegen alle Globs bestimmen (die dateibewusste Auflösung aus §4 gibt es schon) |
| F9 | Schicht-Allowlist für Importe/Namen (geschlossene Liste erlaubter Fremdtypen je Schicht) und Blacklist für alle Rollen | 18 | teilweise: constructs als Blacklist; `forbidden_constructs` nur Rolle `port` (§4 „bekannte Lücke“) | `allowed_imports: {<schicht>: [muster…]}` → Befund `import-unlisted`; `forbidden_constructs` für jede Rolle |
| F10 | Typbezogene Kanten: Deklarationsart (Schnittstelle), „implementiert“ (Supertyp), „ruft auf“, Kotlin-Standardimporte (`java.lang.*`), inferierte Typen | 16, 17, Rest von 15/18 | nein | Teil 1, im Textmodell machbar: Deklarationsindex um Art und Supertypen erweitern (Kotlin-Deklarationen kennt a-check schon, §4 Split-Package), Regel `implements: [{iface_layer, impl_layer, id}]`. Teil 2 („ruft auf“, inferierte Typen) braucht Typauflösung, ein Bytecode-Backend (`.class`) oder Ähnliches — gegen §7; ein solches Backend erspart das Übersetzen nicht |
| F11 | Symbol im `construct-leak`-Befund (getroffener Text, nicht nur das Muster) | 11, 12, 15 (Zuordnung) | nein; Wrapper müsste die Zeile selbst lesen und das Muster erneut anwenden | Meldung `construct-leak: <muster>: <treffer>` bzw. Feld in F1 |

Nicht als a-check-Issue geeignet, weil projektspezifisch: Nr. 5 (Abgleich mit Tabellen der eigenen Spezifikation) und
die Namensliste der Ports aus SPEC-279 Nr. 1 (Nr. 12). Beides bliebe ein Text-Skript oder eine Doku-Gate-Regel.
