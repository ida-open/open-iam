# Belege zu ADR-0074

Stand: 2026-12-22, alle Proben mit v0.26.0 neu gefahren (die erste Fassung vom 2026-12-02 mit v0.25.0 hält `git`).
Proben zu [ADR-0074](../../0074-was-architecture-check-von-a-check-uebernimmt.md), die auf der
Probe [`../0014/a-check-issues/probe-0.25/`](../0014/a-check-issues/probe-0.25/README.md) aufbauen; abgelegt nach
[MR-001](../../../../../harness/conventions/MR-001-belege-der-adrs.md).

Image: `ghcr.io/pt9912/a-check@sha256:dee4e097e106c1c2d2ab909ee8cec41e285b86a9a9ac19354d03b90b2cfa81db` (v0.26.0, der
Pin in `a-check.mk`). Aufruf: `bash docs/plan/adr/belege/0074/lauf.sh`; braucht Docker, git, python3 und bc, kein Netz
(`--network none`, der Baum nur lesend eingehängt). `bash lauf.sh zeit` misst allein die Dauer. Jede Probe läuft über
eine Kopie des eingecheckten Baums (`git archive HEAD`), die `.a-check.yml` des Repositories bleibt unverändert;
`<probe>.out`, `.err` und `.exit` liegen neben dem Skript. „Neue Konfiguration“ heißt die bestehende mit
`qualified_names: [kotlin]` zusätzlich zu den Einträgen, die sie schon hat
(darunter die vier für `java.sql`, `javax.sql`, `javax.naming` und `com.sun.jndi`), `allowed_imports` für die Schicht
`iam-types` mit den Typen aus SPEC-254, die ein Import voraussetzt, und den Paketen von `blf-api` und der Typmodule,
und `coverage: fail`
ohne `build_edges`. Die Ableitung je Probe steht im Kopf der Funktion `konfig` in `lauf.sh`.

| Probe | Der Baum zeigt | Ergebnis |
|---|---|---|
| `repo-alt`, `repo-neu`, `repo-schalter` | der Baum ohne Beispiele, bestehende und neue Konfiguration; `schalter`: die neue, dazu `strings: ignore` an jedem Eintrag unter `constructs` | je Exit 0, 0 Befunde |
| `beispiele-alt`, `beispiele-neu`, `beispiele-schalter` | die Beispiele 1 bis 41; neu dazu `B42Import.kt` (Import außerhalb der Liste) und `B43OhneSchicht.kt` (Quelldatei in keiner Schicht) | B17 trägt zusätzlich zum `construct-leak` einen `app-impurity` an derselben Zeile; B42 ist `import-unlisted`, B43 `layer-unassigned`; die übrigen Zeilen sind gleich bis auf die Zeilennummer eines `shape-unused` in der verlängerten `.a-check.yml` |
| `typmodul-alt`, `typmodul-neu`, `typmodul-sperr` | ein Typmodul mit fünf Dateien: erlaubte Importe, ein Import außerhalb der Liste, gesperrte Importe, ausgeschriebene Namen, eine Zeichenkette; `sperr` mit den Paketen der Sperrliste als `forbidden_constructs` | `Erlaubt.kt` ohne Befund; `Unlisted.kt` allein `import-unlisted`; `Gesperrt.kt` `import-unlisted` und `construct-leak`; `Fqn.kt`: `java.util.concurrent.Executor` ohne Befund; `Zeichen.kt` in jeder Konfiguration ein Befund |
| `typmodul-liste`, `typmodul-liste-ohne-api` | ein Typmodul in Kotlin und eines in Java mit allen Typen aus SPEC-254 (Kotlin: `List`, `Long`, `enum` ohne Import; Java: dazu `java.util.List`); ein Kotlin-Typmodul mit Importen aus der Standardbibliothek und mit Wildcard; eine Java-Datei mit `java.util.Map`; eine Java-Datei mit einem Import aus `blf-api` (`JavaApi.java`); eine Java-Datei mit einem Kotlin-`enum` aus einem Unterpaket des eigenen Typmoduls (`JavaEigen.java`); ein Kotlin-Wildcard auf `blf.api`; `ohne-api` ohne die Pakete von `blf-api` und der Typmodule in der Liste | `Spec254.kt` und `Spec254Java.java` ohne Befund; `kotlin.collections.List`, `kotlin.jvm.JvmInline`, `java.util.*` und `java.util.Map` je `import-unlisted`; `JavaApi.java`, `JavaEigen.java` und `ApiWildcard.kt` ohne Befund, die beiden Java-Dateien ohne die Pakete in der Liste `import-unlisted` (Java löst gegen Kotlin-Ziele nicht auf) |
| `java-kante` | im Kern der Import einer Kotlin-Klasse der IAM-Anwendungsschicht, in einer Java-Datei und in einer Kotlin-Datei | allein die Kotlin-Datei `wrong-direction` |
| `java-rolle` | ein Driving Adapter der Governance importiert eine Klasse der Hauptrolle von `open-iam-access` (Modulkante erlaubt), in Java und in Kotlin | allein die Kotlin-Datei `wrong-direction` |
| `literal-ohne`, `literal-mit` | im Kern die Zeichenkette `"sslfactory"` und ein Muster, das dieses Literal sucht, ohne und mit `strings: ignore` | ohne den Schalter ein `construct-leak`, mit ihm keiner |
| `zeichenkette-alt`, `zeichenkette-neu`, `zeichenkette-schalter` | im Kern `Class.forName` mit `java.sql.DriverManager`, `javax.naming.InitialContext` und einer Klasse aus `adapter.driving` und ein Fehlertext mit `java.sql.Connection`; im Typmodul `loadClass("java.net.Socket")` und `Class.forName("java.io.File")` | alt und neu dieselben sieben `construct-leak`; mit dem Schalter allein `Class.forName` im Typmodul |
| `java-alt`, `java-ohne-eintraege`, `java-doppelt`, `java-zone` | im Kern `java.sql.Connection` und `javax.naming.Context` ausgeschrieben ohne Import, in Kotlin als Typ (`K.kt` Zeile 3) und in einem Vorlagen-Ausdruck (`K.kt` Zeile 4), in Java als Feld (`J.java`), dazu Kafka im Vorlagen-Ausdruck (`V.kt`); bestehende Konfiguration, `qualified_names` ohne die vier Einträge, `qualified_names` mit den vier Einträgen unverändert (neue Konfiguration), `qualified_names` mit den vier Einträgen und der Zone `/src/main/kotlin/` | alt: Kotlin und Java `construct-leak`; ohne Einträge: Kotlin Zeile 3 `app-impurity`, Zeile 4 und Java ohne Befund; doppelt: Kotlin Zeile 3 je Name `app-impurity` und `construct-leak`, Zeile 4 `construct-leak`, Java `construct-leak`; zone: Kotlin Zeile 3 allein `app-impurity`, Zeile 4 ohne Befund, Java `construct-leak`; `V.kt` in keiner Konfiguration |
| `qualified-names-java` | `qualified_names: [kotlin, java]` | Exit 2: Sprache „java“ nicht unterstützt |
| `eigenschaftskette-neu`, `eigenschaftskette-eng` | im Kern ein Import aus `datadog.trace` und drei Ausdrücke, deren Teil ein `tech`-Muster trifft (`settings.datadog.datadog`, `x.org.h2`, `mydatadogClient.size`); mit dem Muster `datadog` als `^datadog\.` | neu vier `app-impurity`, jeder Ausdruck „importiert“; eng: der Import und `x.org.h2` |
| `processstepport-forbidden`, `processstepport-constructs` | `ProcessStepPort` in einem Driving Adapter, in der Referenzanwendung (`composition_root`) und im Worker des Prozess-Adapters | `forbidden_constructs` trifft allein den Driving Adapter; `constructs` mit Zone und `composition_root: forbid` trifft beide |
| `zyklen-repo`, `zyklen-beispiele` | `cycles: fail` über den Baum und über die Beispiele 1 bis 41 | Baum Exit 0; Beispiele zwei zusätzliche Zeilen `cycle` |
| `strict-repo`, `build-edges-repo` | `strict: true` und `build_edges` über den Baum | 64 `root-unmatched` (22 Kotlin, 42 Java); sechs `wrong-direction` aus Testkonfigurationen auf die Testkit-Module und zwei `layer-unassigned` an den BOMs |
| `abdeckung-ohne-schicht`, `ohne-schicht-ohne-schalter` | eine Quelldatei in einem Verzeichnis ohne Schicht, mit `coverage: fail` und ohne den Schalter | mit dem Schalter ein Befund `layer-unassigned`, ohne ihn ein Hinweis auf stderr und Exit 0 |
| `schluessel-ignore-ohne`, `schluessel-ignore-mit`, `schluessel-ignore-oben` | `build_edges` über alle Build-Dateien mit einer Kante aus `testImplementation` von `blf-rules` zu `open-iam-identity`; mit `ignore_configurations: ["test*"]` unter `build_edges`; derselbe Schlüssel auf oberster Ebene | ohne den Schlüssel `wrong-direction` an der Kante; mit ihm kein `wrong-direction`; oben Exit 2 (Feld unbekannt) |
| `schluessel-ack-port`, `schluessel-ack-app`, `schluessel-ack-oben` | `acknowledge: {port-scope: …}` an der Schicht `kern-port` (Rolle `port`), an der Schicht `kern` (Rolle `app`) und auf oberster Ebene | an der Port-Schicht angenommen (Exit 0, Hinweis „Quittierung ohne Anlass“, weil diese Schicht die Meldung nicht auslöst); an der App-Schicht und oben Exit 2 |
| `zeit.txt` | zwölf Läufe je Fall, abwechselnd: der Baum mit bestehender (`repo-alt`) und neuer Konfiguration (`repo-neu`), dazu der Baum des Commits `7a7216217` vom 2026-12-02 mit seiner eigenen Konfiguration (`repo-1202`); Kopf und Fuß nennen Last und laufende `make` | Median 5,6 s, 6,5 s und 1,2 s, unter Fremdlast; über der Grenze von 3 s schon mit der bestehenden Konfiguration |

**Was die Probe nicht belegt.** Die Probendateien unter `iam/types/` legt die Probe in der Kopie an; das Repository
führt kein Typmodul in Java. Die Liste von `allowed_imports` ist die der Probe; die Spezifikation führt sie in
SPEC-076 d).
Den Anlass der Port-Scope-Meldung, die `acknowledge` quittiert („Port-Glob(s) erreichen den App-Baum nicht“), erzeugt
dieser Baum nicht; die Wirkung von `acknowledge` folgt dem Meldungstext von a-check, der Fundort und die Form sind
geprobt.
Die Zeiten sind unter Fremdlast gemessen; sie taugen zum Vergleich der drei Fälle, nicht als Dauer auf einem ruhigen
Rechner. Der Anteil der Muster unter `constructs` ist eine Einzelmessung der Rechenzeit (`user`) mit der Binärdatei aus
dem Image, je Fall der kleinere von zwei Läufen unter Fremdlast: Baum vom 2026-12-02 0,33 s, bestehende Konfiguration
4,99 s, dieselbe ohne den Block `constructs` 1,66 s. Gescannt sind dabei 0,48 MB in 60
Dateien am 2026-12-02 und 5,86 MB in 717 Dateien heute (ohne Test-, Testkit- und Integrationsquellen).
