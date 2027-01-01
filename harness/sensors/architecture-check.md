# `make architecture-check` — weist verbotene Abhängigkeiten mit Datei, Zeile und Regel ab

## Vertrag

Rot heißt: Ein Import, in Kotlin auch ein ausgeschriebener Name ohne Import, ein Textmuster im Quelltext oder eine
Anweisung in einer Build-Datei verletzt eine Regel aus `.a-check.yml`, eine Quelldatei liegt in keiner Schicht, oder
eine Build-Datei mit genauer Sollform weicht von ihr ab (Exit 1).
Exit 2 heißt Werkzeugfehler: a-check
endet mit 2 (kaputte Konfiguration, ein `files`-Glob trifft nichts), docker startet nicht (Exit 125 bis 127), oder
`.a-check.yml` trägt einen der fünf abgewiesenen Schlüssel nach
[`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag): `allow` auf oberster Ebene,
`markers.ignore_symbols`, `ignore_configurations`, `acknowledge` oder `exceptions` — das prüft das
Aufrufskript vor dem Start von a-check, in jeder Quotung; `allow` gilt nur in einer einzeiligen Zeile unter `shapes`
(`  - {files: …}`) als Allowlist, und ein Escape in doppelten Anführungszeichen, ein komplexer Schlüssel (`? `), ein
Anker, ein Alias oder ein Merge ist ebenfalls Exit 2, weil jede dieser Formen einen der Schlüssel verbergen kann.
Ebenso Exit 2 sind ein Schlüssel oberster Ebene außerhalb der geschlossenen Liste in `SPEC-080`, eine erste Zeile mit
Inhalt, die nicht genau `version: 1` lautet, und ein anderes Zeilenende als LF (CR, U+0085, U+2028, U+2029). Die Liste
steht im Aufrufskript als `oberste_schluessel`, ihre Schlüssel gelten dort nur ohne Anführungszeichen.
Unter `layers:`, das allein in seiner Zeile steht, ist je Zeile nur eine ganze Schicht zulässig,
`  <name>: {globs: ["…"], role: app|port|adapter}`, auch mit `direction`, ohne `"` und `\` in einem Glob; alles andere
ist Exit 2, weil eine Zeichenkette über einen Zeilenumbruch `acknowledge` verbergen kann.
Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; Regeln nach
[`SPEC-076`](../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) und
[`SPEC-279`](../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis); Entscheidung
[ADR-0069](../../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](../../docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md). Das Gate läuft in `make gates`
nach `make a-check-verify` ([Sensor](environment-check.md)), ohne Gradle und ohne Netz.

Bericht: je Befund eine Zeile `pfad:zeile: regel: meldung` auf stdout und in
`build/reports/architecture-check/a-check.txt`, Hinweise von a-check in `a-check.err` daneben
([`SPEC-081`](../../spec/specification.md#spec-081--ci-gates-und-reports)). Die Regel ist der Regelname von a-check
(`app-impurity`, `wrong-direction`, `lateral-adapter`, `construct-leak`, `forbidden-construct`, `import-unlisted`,
`layer-unassigned`, `shape-unlisted`, `shape-differs` u. a.), keine
Kennung `HEX-nn`. Eine Ausnahme gibt es nicht
([`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag)).

## Prüfer und Regelquellen

Ein Prüfer, a-check (Image per Digest aus `a-check.mk`, mit der UID des Aufrufers, nur lesend), über den Arbeitsbaum.
Generierte Gradle-Quellen unter `.cache-gradle/` liegen außerhalb des Scanbereichs.

| Regel | Prüft | Ort in `.a-check.yml` |
|---|---|---|
| Schichten und Kanten | Importe gegen die Richtung der Schichten (`HEX-01`, `-03`, `-04`, Kanten in Typmodule) | `layers`, `edges` |
| Technik | Importe von Frameworks, Treibern, Clients und Exportern außerhalb ihres Adapters (`HEX-02`) | `tech` |
| Name ohne Import (Kotlin) | Ein ausgeschriebener Name, der mit dem `package_base` beginnt oder ein Muster der Technik trifft, zählt wie ein Import (`HEX-02`, `SPEC-076`) | `qualified_names` |
| Abdeckung | Jede gescannte Quelldatei liegt in einer Schicht (`SPEC-279` Nr. 2) | `coverage` |
| Port-Namen | Schnittstelle, deren Name mit einem Namen aus `SPEC-279` Nr. 1 beginnt (auch ein Teil eines Ports, `SPEC-441` Nr. 10 a)), außerhalb von `blf-api`, `blf-provisioning-api` und `open-iam-api` (`HEX-05`) | `constructs` |
| Worker-Bindung | In den Paketen `adapter.driving` der Module mit Workern kein Driven Port aus `SPEC-279` Nr. 1, in `blf-process` dazu kein `ProcessStepPort` (`HEX-03`, `SPEC-279` Nr. 2 d)) | `forbidden_constructs` |
| Zweite Rolle | Paket `adapter.driving`/`.driven` nur in den Modulen aus `SPEC-279` Nr. 2 b); Import oder Name in ein solches Paket nur aus solchen Paketen | `constructs` |
| JDK-Technik ohne Import | ausgeschriebene Namen aus `java.sql`, `javax.sql`, `javax.naming`, `com.sun.jndi` außerhalb ihrer Adapter; hält Java und in Kotlin den Namen in einem Vorlagen-Ausdruck, sonst in Kotlin ein zweiter Befund neben `app-impurity` | `constructs` |
| Audit-Persistenztypen | Explizite Typnamen der beiden Ports und PostgreSQL-Klassen außerhalb ihrer Rollenpfade (`ARCH-NEG-29`, `ARCH-NEG-30`, `SPEC-082`) | `constructs` |
| Pseudonym-Schlüssel und Tresor | `PseudonymKeyProvider`, `PseudonymVault` und `PostgresPseudonymVault` außerhalb von `blf-api`, `blf-engine`, `blf-security`, Persistenz, Testkit, den beiden Integrationen, dem Durchstich und dem Paket `komposition` der Referenzanwendung (`ARCH-NEG-11`, `SPEC-082`) | `constructs` |
| Aufruf von `keys` | Name `keys` vor `(`, auch nach Leerraum, und der Verweis `::keys` außerhalb der Hauptquellsätze von `blf-security` und `blf-testing` und des E2E-Quellsatzes der Referenzanwendung, auch in der Komposition und im Quellsatz `src/messung`; ausgenommen ist die Deklaration nach `fun`, auch mit Typparametern (`ARCH-NEG-11`, `SPEC-082`) | `constructs` |
| Prozessschritt | `ProcessStepPort` außerhalb von `blf-api`, `blf-process`, `blf-process-temporal`, Testkit, dem Durchstich und dem Paket `komposition` der Referenzanwendung (`ARCH-NEG-20`, `SPEC-454` Nr. 9) | `constructs` |
| Importe der Typmodule | Geschlossene Liste nach `SPEC-076` d) in `iam/types/`, in Kotlin und Java | `allowed_imports` |
| Sperrliste der Typmodule | Pakete und Aufrufe nach `SPEC-076` d) in `iam/types/`, für ausgeschriebene Namen; ein gesperrter Import ist auch hier ein Befund | `constructs` |
| Abgabe an einen Thread | `suspend`, Coroutinen, Start eines Threads, Executor, `CompletableFuture`, `ForkJoinPool`, `parallelStream` in Hauptquellen unter `blf/` außer den Zonen nach `ARCH-NEG-40` a) (`SPEC-082`) | `constructs` |
| Allowlist je Build-Datei | `plugins` und `dependencies` jedes Moduls: Projektkanten der Matrixzeile (`SPEC-061`), Fremdkoordinaten bzw. Katalog-Aliasse des Moduls | `shapes` |
| Modulliste | `settings.gradle.kts` gleich `tools/repo/architecture-settings.gradle.kts` (nach Normalisierung) | `shapes`, `mode: exact` |
| Referenzanwendung | `referenzanwendung/build.gradle.kts` gleich `tools/repo/architecture-referenzanwendung.gradle.kts` (normalisiert); Test-Fixtures-Kante gemäß [ADR-0140](../../docs/plan/adr/0140-speichergebundene-kompositionsproben.md) | `shapes`, `mode: exact` |

Zyklen fängt die Allowlist: Jede erlaubte Kante zeigt nach innen. Gradle bricht bei einem Projektzyklus unter
`make test` zusätzlich ab; darauf stützt sich das Gate nicht.

## Ein Modul oder eine Kante nachtragen

Eine erlaubte Kante kommt als Ziel in die Regex der Zeile ihres Moduls unter `shapes` (`…project\(":(blf-api|…)"…`),
eine Fremdkoordinate oder ein Katalog-Alias als weiterer Zweig derselben Regex. Ein neues Modul braucht vier Stellen in
einem Diff: seine Zeile in `settings.gradle.kts` und in der Sollform `tools/repo/architecture-settings.gradle.kts`, eine
Zeile unter `shapes` und seine Wurzeln unter `resolution`; liegt es außerhalb der Verzeichnisse der Schichten, dazu eine
Schicht unter `layers` mit ihren `edges`. Eine neue Schicht außerhalb von `iam/types/` kommt in die Zone der Sperrliste
der Typmodule. Die Liste der Importe unter `allowed_imports` führt die Typen nach `SPEC-254`, die ein Import
voraussetzt, und die Pakete von `blf-api` und der Typmodule; ein weiterer Eintrag verlangt eine Änderung von `SPEC-076`
d). Jeder Diff an `.a-check.yml` oder an der Sollform ist eine Änderung der Architekturregel und wird gegen
[ADR-0069](../../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) gelesen: Eine Zone, ein
`exclude` oder ein Regex-Zweig für eine einzelne Datei, ein Symbol oder eine verbotene Kante ist eine Ausnahme und
unzulässig.

Eine neue oder geänderte verbietende Zeile unter `tech`, `constructs`, `allowed_imports`, `implements`,
`forbidden_constructs` oder in der Allowlist unter `shapes` erhält im selben Slice ein Beispiel, wenn sie einen bisher
unbelegten Fall nach `SPEC-082` prüfbar macht. Das Beispiel trifft genau diese Zeile. Fall und erwarteter Befund stehen
in der Spezifikation und in der Befundmenge. Das Review liest die Zuordnung nach Nr. 1 der
[ADR-0073](../../docs/plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) und Nr. 6 der
[ADR-0074](../../docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md).

Die vollständigen Regeln ARCH-NEG-41 und ARCH-NEG-42 samt neutralen Beispielen und tatsächlicher
Hauptquellsatz-Ermittlung laufen in der [ungestempelten Testbindung](test.md#vollständige-einzelschreiberprüfung)
nach [ADR-0155](../../docs/plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md).
Die Sollform des Build-Skripts von `blf-testing` hält ihre Eingabebindung und Ausführung.
Die Sollform der Referenzanwendung hält den [Abgleich der Ereignistabelle](test.md#ereignistypen-des-frameworks)
in der JVM-Matrix mit der Spezifikation als Eingang. B41 führt dieselbe Bindung.

## Beispiele

`make architecture-fixtures` (in `make gates`) legt `tools/repo/architecture/beispiele/baum/` über eine Kopie dessen,
was a-check im Arbeitsbaum liest, fährt `architecture-check` einmal und vergleicht die Befunde als Multimenge der
Zeilen `pfad:zeile: regel` mit `tools/repo/architecture/beispiele/erwartet.txt`; jede erwartete Zeile nennt ihr
Beispiel. Eine Build-Datei im Baum ersetzt die des Moduls ganz; jedes Beispiel bringt die Klassen mit, auf die es zeigt.
Danach endet das Aufrufskript für jede Schreibweise der Schlüsselprobe vor dem Start von a-check mit Exit 2 und mit
der Meldung der Prüfung, der die Schreibweise zugeordnet ist; fällt eine Prüfung weg, ist die Probe rot, auch wenn
eine andere die Form noch abweist. Die Probe führt die fünf Schlüssel in Formen, die a-check annimmt, darunter
ungequotet, in Anführungszeichen und als Escape: `allow`, `markers.ignore_symbols`, `ignore_configurations` unter
`build_edges` und `exceptions` am Ende und am Anfang der Konfiguration, `exceptions` auch nach einem Kommentar und
jedem der vier Zeilenenden, dazu `cycles` als Schlüssel außerhalb der Liste und zwei ganze Konfigurationen, die ihn
einrücken (`version` am Ende, Flow-Mapping), `acknowledge` in der Zeile der Schicht `kern-port`, als Escape auch
zwischen zwei Werten mit Apostroph und nach einer Zeichenkette über einen Zeilenumbruch.
Der Lauf prüft die Kennungen B01 bis B<n> aus `erwartet.txt` gegen `beispiele_soll` im Skript. Er ordnet jede Datei
`B<nr>*` im Baum einer Kennung zu und prüft, dass jede Build-Datei im Baum in einer erwarteten Zeile steht.
Einträge `pfad:0: ohne-befund` binden grüne Gegenproben an denselben Lauf. Die Datei muss im Beispielbaum
liegen. Ein zusätzlicher Befund verletzt den Multimengenvergleich.
Fall nach [`SPEC-082`](../../spec/specification.md#spec-082--negative-architecture-fixtures):

| Nr. | Fall | Datei (Modul) | Befund |
|---|---|---|---|
| 1–5 | `ARCH-NEG-01` | `B01Spring.kt` bis `B05Jpa.kt` (`blf-rules`) | `app-impurity` |
| 6 | `ARCH-NEG-14` | `B06KernZuAdapter.kt` (`blf-engine`) | `app-impurity` |
| 7 | `ARCH-NEG-09` | `B07KernZuIam.kt` (`blf-engine`) | `wrong-direction` |
| 8 | `ARCH-NEG-15` | `B08DrivingZuDriven.kt` (`blf-spring-boot-starter`) | `lateral-adapter` |
| 9 | `ARCH-NEG-16` | `B09DrivenZuDriving.kt` (`blf-persistence-postgresql`) | `lateral-adapter` |
| 10 | `ARCH-NEG-17` | `B10PortName.kt` (`blf-policy`) | `construct-leak` |
| 11 | `ARCH-NEG-02` | `build.gradle.kts` von `blf-api` mit Kante zu `blf-engine` | `shape-unlisted` |
| 12 | `ARCH-NEG-10` | `build.gradle.kts` von `open-iam-provisioning` mit SCIM-Client | `shape-unlisted` |
| 13 | `ARCH-NEG-08` | `B13Exporter.kt` (`open-iam-identity`) | `app-impurity` |
| 14 | `ARCH-NEG-18` | `build.gradle.kts` von `open-iam-access` mit Kante zu `open-iam-governance` | `shape-unlisted` |
| 15 | `ARCH-NEG-21` | `B15DomainZuEngine.kt` (`open-iam-domain`) | `wrong-direction` |
| 16 | `ARCH-NEG-22` | `B16ConnectorZuFachmodul.kt` (`open-iam-connector-keycloak`) | `wrong-direction` |
| 17 | JDK-Technik ohne Import | `B17JdbcOhneImport.kt` (`blf-engine`) | `app-impurity` und `construct-leak` an derselben Zeile |
| 18 | `ARCH-NEG-12` | `B18Datei.kt`, `B18Netz.kt`, `B18Prozess.kt` (je Typmodul) | `construct-leak` |
| 19 | zweite Rolle | `B19ZweiteRolle.kt` (`blf-engine`) | `construct-leak` |
| 20 | `ARCH-NEG-23` | `B20Worker<Modul>.kt` (Paket `adapter.driving` von `blf-engine`) | `forbidden-construct` |
| 21 | `ARCH-NEG-23` | `B21Worker<Modul>.kt` (Paket `adapter.driving` von `blf-process`) | `forbidden-construct` |
| 22 | `ARCH-NEG-23` | `B22Worker<Modul>.kt` (Paket `adapter.driving` von `blf-security`) | `forbidden-construct` |
| 23 | `ARCH-NEG-24` | `B23Worker<Modul>.kt` (Paket `adapter.driving` von `open-iam-identity`) | `forbidden-construct` |
| 24 | `ARCH-NEG-24` | `B24Worker<Modul>.kt` (Paket `adapter.driving` von `open-iam-access`) | `forbidden-construct` |
| 25 | `ARCH-NEG-24` | `B25Worker<Modul>.kt` (Paket `adapter.driving` von `open-iam-governance`) | `forbidden-construct` |
| 26 | `ARCH-NEG-24` | `B26Worker<Modul>.kt` (Paket `adapter.driving` von `open-iam-provisioning`) | `forbidden-construct` |
| 27 | `ARCH-NEG-25` | `B27Kubernetes.kt` (`blf-rules`) | `app-impurity` |
| 28 | `ARCH-NEG-26` | `build.gradle.kts` von `blf-catalog` mit Kante zu `blf-policy` | `shape-unlisted` |
| 29 | `ARCH-NEG-17` | `B29PortTeilname.kt` (`blf-policy`) | `construct-leak` |
| 30 | `ARCH-NEG-27` | `build.gradle.kts` von `blf-testing` mit den Plugins der Zeile des Moduls und Kante zu `open-iam-api` | `shape-unlisted` |
| 31 | `ARCH-NEG-28` | `build.gradle.kts` von `open-iam-testing` mit Kante zu `open-iam-identity` | `shape-unlisted` |
| 32 | `ARCH-NEG-17` | `B32PortNamen.kt` (`open-iam-access`), je eine Schnittstelle mit einem der zwölf Namen in `constructs` | zwölf `construct-leak` |
| 33 | `ARCH-NEG-29` | `B33AuditKetteAlias.kt`, `B33AuditKetteFqn.kt`, `B33Nachbarrolle.kt` und der erlaubte Kettenpfad | `construct-leak` an Alias, FQN und Nachbarpfad. Die Kettenrolle und `MutableList.remove` bleiben grün. |
| 34 | `ARCH-NEG-30` | `B34AuditAppendAlias.kt`, `B34AuditKotlinText.kt`, `B34AuditJavaText.java` und die erlaubten Schreiber | `construct-leak` an Alias, Kotlin-Interpolation und Java-String. Kotlin-Literal, zentraler Schreiber und `AuditWriter` bleiben grün. |
| 35 | `ARCH-NEG-29`, `ARCH-NEG-30` | `B35AusserhalbVerdrahtung.kt`, `B35ErlaubteVerdrahtung.kt`, `B35GespiegelterPfad.kt` | `construct-leak` je konkretem Typ auf derselben Zeile außerhalb der Verdrahtung. Verdrahtung und Spiegelpfad bleiben grün. |
| 36 | `ARCH-NEG-31` | `build.gradle.kts` von `blf-archive-postgresql` mit `integrationImplementation` zu `blf-engine` | `shape-unlisted` |
| 37 | `ARCH-NEG-33` | `build.gradle.kts` von `open-iam-governance` mit `implementation` auf die Test-Fixtures von `blf-testing`; Gegenprobe `build.gradle.kts` von `open-iam-identity` mit `testImplementation` darauf | `shape-unlisted`; die Gegenprobe bleibt grün |
| 38 | `ARCH-NEG-34` | `build.gradle.kts` von `blf-testing`, zweiter Block mit `testFixturesImplementation` zu `blf-engine`; dritter Block mit `snakeyaml-engine` als Gegenprobe | `shape-unlisted` |
| 39 | `ARCH-NEG-35` | dieselbe Build-Datei ohne die Herausnahme der Varianten; die Zeile von `blf-testing` führt `unused: fail` | `shape-unused` an der Zeile von `blf-testing` in `.a-check.yml` |
| 40 | `ARCH-NEG-40` | `B40Coroutine.kt` (`blf-engine`) mit einer `suspend`-Funktion; ein Bezeichner, der mit `suspend` beginnt, `suspend` in einer Zeichenkette und `Thread.ofVirtual` in einem Kommentar; `B40Nachbar.kt` und `B40Frist.kt` (`blf-security`) mit derselben Zeile `Thread.ofVirtual` im Paket `fristnah` und im Paket `frist` | `construct-leak` an der `suspend`-Funktion und im Paket `fristnah`; die übrigen bleiben grün |
| 41 | `ARCH-NEG-33` | `build.gradle.kts` der Referenzanwendung weicht von der Sollform nur an der Konfiguration der zusätzlichen Test-Fixtures-Kante ab | `shape-differs`; der reguläre Build-Stand ist Gegenprobe im Architektur-Check |
| 42 | `ARCH-NEG-11` | `B42ConnectorSchluessel.kt` (Alias im Connector), `B42TresorFqn.kt` und `B42TresorText.kt` (`open-iam-access`, ausgeschrieben und als Zeichenkette), `B42LesepfadSchluessel.kt` (`blf-policy`), `B42TresorAlias.kt` und `B42TresorJava.java` (Paket `kompositionsnah` der Referenzanwendung); Gegenproben `B42Erlaubt*.kt` in fünf Zonen und `B42NurKommentar.kt` | `construct-leak` je Zeile mit einem der Namen; die Gegenproben bleiben grün |
| 43 | `ARCH-NEG-20` | `B43RestAlias.kt` und `B43RestJava.java` (Pakete `kompositionsnah.rest` und `rest` der Referenzanwendung), `B43WorkerEngine.kt`, `B43WorkerAccess.kt` und `B43WorkerProcess.kt` (Paket `adapter.driving`), `B43IntegrationSpring.kt` und `B43IntegrationMicronaut.kt` (beide Integrationen), `B43SchrittText.kt` (`open-iam-access`, als Zeichenkette); Gegenproben `B43Erlaubt*.kt` in `blf-process`, `blf-process-temporal`, Durchstich und Verdrahtung | `construct-leak`, für `blf-process` `forbidden-construct`; die Gegenproben bleiben grün |
| 44 | `ARCH-NEG-12` | `B44Import.kt`, `B44ImportFormen.kt` und `B44ImportJava.java` (`open-iam-access-types`): Import von `AtomicLong`, `InstantSource`, `java.util.*`, `kotlin.collections.List` und in Java `Map`; Gegenprobe `B44ErlaubteImporte.java` mit jedem Eintrag der Liste | `import-unlisted` je Import; die Gegenprobe bleibt grün |
| 45 | Quelldatei ohne Schicht | `B45OhneSchicht.kt` und `B45OhneSchichtJava.java` unter `ohne-schicht/` | `layer-unassigned` an Zeile 1 |
| 46 | `ARCH-NEG-12` | `build.gradle.kts` je Typmodul mit Kante zu `blf-persistence-postgresql` (`SEC-26` (a)) | `shape-unlisted` je Build-Datei |
| 47 | `ARCH-NEG-11`, Aufruf von `keys` | `B47Schluesselbestand.kt` (`blf-engine`): Aufruf mit Punkt, Verweis, impliziter Empfänger, Leerraum vor der Klammer, Umbruch nach dem Punkt; ohne Befund in ihr die Eigenschaft `keys`, `mac` und die Deklarationen mit und ohne Typparameter. `B47Randformen.kt` (`blf-engine`): nach `->`, nach `>`, nach einem Wort, im Rumpf einer Deklaration `keys`, Erweiterungsfunktion, Name in Backticks, Vorlagen-Ausdruck. `B47SchluesselbestandJava.java`: Aufruf, Verweis, Deklaration. Je eine Klasse in `blf-policy`, in der Persistenz, in `open-iam-access`, im Paket `komposition` der Referenzanwendung und im Paket `blf.testing` von `blf-engine`. Gegenprobe `B47ErlaubterBestand.kt` in `blf-security` | `construct-leak` je Fundstelle; die Gegenproben bleiben grün |
| 48 | `ARCH-NEG-38` | `B48PortZuIam.kt` (`blf-provisioning-api`) mit einem Import aus `io.github.pt9912.openiam.iam`; `build.gradle.kts` von `blf-provisioning-api` mit Kante zu `blf-model`, die Kante zu `blf-api` bleibt grün | `wrong-direction`, `shape-unlisted` |
| 49 | `ARCH-NEG-39` | `build.gradle.kts` von `blf-engine` mit Kante zu `blf-provisioning-api` | `shape-unlisted` |
| 50 | `ARCH-NEG-23`, `ARCH-NEG-24` | `B50Worker<Modul>.kt` je Modul mit Workern: Import von `TargetConnector` im Paket `adapter.driving` | je Datei `forbidden-construct` und `wrong-direction` |

Ändert sich, was ein Beispiel trifft, ändert sich `.a-check.yml`, und die erwartete Menge zieht im selben Diff nach.

**Stempel.** Die Beispiele sind die Prüfeinheit `fixtures-architecture-check` mit dem Stempel
`stempel/fixtures-architecture-check`
([ADR-0070](../../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 b) und 4 b);
[`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6). Ihr Eingang ist allein der
Prüfer: `.a-check.yml`, beide Sollformen, der Wert von `A_CHECK_REF`, `tools/repo/architecture-check.sh`,
`tools/repo/architecture-fixtures.sh`, `tools/repo/architecture/beispiele/` und `tools/repo/stempel.sh`. Das Target
läuft nach `make test` über `tools/repo/stempel.sh satz fixtures-architecture-check`: Bei passendem Stempel übernimmt
es das Ergebnis als `PASS` mit Herkunft, sonst fährt es den Lauf und schreibt nach `PASS` den Stempel. Eine Änderung
an Projektquellen fährt die Beispiele nicht. Trotz passendem Stempel fahren sie allein, wenn `STICHPROBE` sie nennt;
ist der Lauf dann nicht `PASS`, löscht er den Stempel und endet mit Exit 1. Grenze: Ein Verstoß in einer Projektquelle
steht auch in der Befundmenge der Beispiele, die Kopie enthält ihn; solange der Stempel übernommen wird, meldet ihn
allein `make architecture-check`, das nie gestempelt ist.
Jeder Fixture-Satz hat neben sich einen ungestempelten Lauf oder ein Verify seines Werkzeugs in `make gates`; hier sind
es `make architecture-check` und `make a-check-verify`. Ein übernommener Stempel macht `make gates` deshalb nicht grün,
wenn das Image von a-check fehlt oder eine andere als die gepinnte Version meldet.

## Grenze — was das Grün nicht abdeckt

Die akzeptierten Negative aus
[ADR-0069](../../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](../../docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen:

1. **Kein Bytecode:** Inferierte Typen sieht kein Prüfer. Ein ausgeschriebener Name ohne Import, der weder mit dem
   `package_base` beginnt noch ein Muster der Technik trifft (`java.util.concurrent.Executor`), bleibt ohne Befund,
   soweit ihn kein Textmuster nennt; in Java gilt das für jeden ausgeschriebenen Namen. Den Import einer Kotlin-Klasse
   in einer Java-Datei löst a-check nicht auf: Die Kante zwischen den Modulen hält die Allowlist der Build-Datei, einen
   Verstoß allein gegen die Rolle hinter einer erlaubten Kante das Review. Ein Port ohne Namen
   aus `SPEC-279` Nr. 1, den eine Klasse außerhalb des Hexagons implementiert oder aufruft, und die Schnittstelle eines
   Adaptermoduls bleiben ohne Befund; das hält das Review.
2. **Textmuster und Namen:** Ein Muster trifft auch eine Zeichenkette (Fehlbefund ohne Ausnahmeweg); ein über Zeilen
   umbrochener Name trifft keines und zählt auch nicht als Import. In einem Vorlagen-Ausdruck (`${…}`) sieht a-check
   einen ausgeschriebenen Namen allein über ein Textmuster. Ein gepunkteter Ausdruck, dessen Teil ein Muster der
   Technik enthält (`settings.datadog.url`), ist in Kotlin ein Befund wie ein Import, ohne Ausnahmeweg; die Abhilfe ist
   ein anderer Bezeichner.
3. **Typmodule:** Für Importe ist die Liste geschlossen. Als ausgeschriebener Name bleiben unentdeckt: ein JDK-Typ, den
   weder die Sperrliste noch ein Muster der Technik nennt, ein Name aus `java.lang` außer den gesperrten, ein gesperrter
   Name als bloßer Typ ohne Aufruf und ein inferierter Typ. Dass ein Typmodul aus `blf-api` allein Annotationen,
   Provider und Beschreibung nutzt, hält das Review. Die Zone der Sperrliste ist ein
   Teilstring des Dateipfads: Trifft einer ihrer Einträge einen Pfad unter `iam/types/` — auch über ein Paket wie
   `…openiam.iam.domain…` in einem Typmodul —, ist die Sperrliste für diese Datei still aus. Logik im Typmodul prüft
   nicht dieses Gate, sondern [`make test`](test.md#logik-in-den-typmodulen).
4. **Allowlist:** Kanten aus einem Plugin unter `build-logic/`, der Wurzel-Build-Datei, `apply(from = …)` und dem
   Versionskatalog (ein Alias trägt die Koordinate nicht) sieht sie nicht; ein Befund nennt den ganzen Block, nicht die
   Kante. Die genaue Referenz-Sollform hält die reviewte Build-Datei; den aufgelösten Klassenpfad prüft das Review.
   Ihre Testressourcen schließen die neutrale historische Standträger-Layoutdatei des Durchstichs ein.
5. **Prüfaufbau:** Ein Modul ohne Quelldatei, dem die Schicht fehlt, und eine fehlende Wurzel unter `resolution` meldet
   a-check nicht; die Sollform zwingt nur einen Diff neben `.a-check.yml`. Rollen und Port-Namen gleicht kein Lauf gegen
   die Spezifikation ab.
6. **Ausnahmen:** Geprüft werden die fünf Schlüssel und die Liste der obersten Schlüssel nach `SPEC-080`. Ein anderer
   Schlüssel unterhalb der obersten Ebene, der etwas aus der Prüfung nimmt, ein Wert von `exclude`, `composition_root`
   oder `languages`, eine erweiterte Zone oder ein Regex-Zweig fällt allein im Review auf.
7. **Nicht geprüft:** `HEX-06`; dazu, dass allein `open-iam-access` Zuweisungen und Ausnahmen
   schreibt (`SPEC-076` e)): Das hält das Review.
8. **Worker-Bindung:** Geprüft wird der Name, nicht der Aufruf, und nur der Driven Port; jeder Driving Port außer
   `ProcessStepPort` ist zulässig (`SPEC-279` Nr. 4 zu `HEX-03`). Der Eintrag hat die Form `api.<Name>`. Nicht geprüft
   sind ein Sternimport des Port-Pakets, ein Port ohne Namen (inferierter Typ), ein Port-Name in einem Unterpaket, der
   Worker eines Prozess-Adapters und der Consumer eines Messaging-Adapters; ein Typ des Port-Pakets, dessen Name mit
   einem Eintrag beginnt, und eine Zeichenkette mit der Form sind ein Fehlbefund ohne Ausnahme. Die Listen unter
   `forbidden_constructs` führen dieselben Driven Ports; kein Lauf gleicht sie gegen die Aufzählung in `SPEC-279` Nr. 1
   ab, das Review hält sie.
9. **Zeile unter `shapes` eines neuen Moduls:** Fehlt sie, prüft `make architecture-check` die Build-Datei des Moduls
   nicht und meldet nichts. Für `blf-testing` und `open-iam-testing` meldet es allein `make architecture-fixtures`: Das
   Beispiel des Moduls (Nr. 30, 31) verliert seinen erwarteten Befund. Für ein Modul ohne Beispiel meldet es kein Gate.

10. **Audit-Rollen:** Die Prüfung sieht explizite Typnamen zeilenweise. `strings: ignore` maskiert
    Kotlin-Literale und lässt Kotlin-Interpolation als Code stehen. Java-Strings bleiben prüfbar. Die Zonen
    treffen Pfadteile mit Segmentende. Der Spiegelpfad zeigt, dass derselbe Teil auch unter fremder Wurzel gilt.
    Bei Methodenaufrufen in erlaubten Zonen und bei inferierten, als Alias-Fassade oder aus der Verdrahtung
    weitergereichten Empfängern hält das Review die Rollen. Dazu zählen das Archivieren und Entfernen durch
    die Aufbewahrung, `removeCheckpoints` beim Löschen einer ganzen Mandantenkette sowie `saveCheckpoint`
    im jeweiligen Prüfpunkt- oder Restore-Verfahren (`SPEC-222`, `SPEC-441` Nr. 7, `SPEC-482`).
11. **Abgabe an einen Thread (`ARCH-NEG-40` b)):** Eine Abgabe über ein Konstrukt außerhalb des Musters sieht die
    Regel nicht. Ob Code in den Zonen ohne Befund (Testkit, `adapter.driving`, Paket `frist` von `blf-security`) auf
    einem anderen Thread eine Prüfung beim Laden in einem Vorgang erreicht, sieht sie ebenfalls nicht; beides hält das
    Review.
12. **Pseudonym-Schlüssel, Tresor und Prozessschritt (`ARCH-NEG-11`, `ARCH-NEG-20`):** Geprüft wird der Name je Zeile,
    auch in einer Zeichenkette, mit der Lücke nach Nr. 13; ein gleichnamiger fremder Typ ist ein Fehlbefund ohne
    Ausnahme. Welcher Teil von `blf-engine` und `blf-security` die Pseudonym-Ports nennt, sieht die Prüfung nicht: Den
    Lesepfad außerhalb von `ARC-061` in diesen Modulen hält das Review. Ohne Befund bleiben auch ein inferierter Typ,
    ein aus der Verdrahtung weitergereichtes Objekt, ein `typealias` oder eine Unterschnittstelle, die eine Datei in
    einer Zone deklariert und eine Datei außerhalb unter dem neuen Namen nutzt, und eine Datei, deren Pfad in einer
    Zone liegt oder sie spiegelt, etwa ein REST-Adapter im Paket `komposition`; auch das hält das Review.
13. **Kommentarzeichen in einer Zeichenkette:** a-check entfernt Kommentare vor der Suche und liest dabei `"""` nicht
    als Klammer über mehrere Zeilen. Steht in einer mehrzeiligen Rohzeichenkette (Kotlin) oder einem Textblock (Java)
    ein `/*`, etwa im Pfadmuster `/api/**`, sieht die Suche ab dort bis zum nächsten `*/`, sonst bis zum Dateiende,
    nichts; nach einem `//` darin fehlt der Rest der Zeile, auch Code hinter dem schließenden `"""`. Dasselbe gilt in
    Kotlin für eine Zeichenkette in einer Vorlage (`"${"/*"}"`). Betroffen sind jedes Muster unter `constructs` ohne
    `strings: ignore`, in Java auch die mit diesem Schalter, und die Listen unter `forbidden_constructs`. Ein Befund
    bleiben der Import des Namens, weil vor ihm höchstens die Zeichenkette einer Datei-Annotation steht, und in Kotlin
    die Muster zu `ARCH-NEG-29`, `ARCH-NEG-30` und `ARCH-NEG-40`. Unentdeckt bleibt damit der ausgeschriebene Name und
    die Nutzung nach einem Sternimport; das hält das Review.
14. **Aufruf von `keys` (`ARCH-NEG-11`):** Der Prüfer kennt den Typ des Empfängers nicht. Ein Fehlbefund ohne Ausnahme
    sind eine gleichnamige Funktion eines anderen Typs, eine Erweiterungsfunktion `keys`, in Java die Deklaration und
    eine Zeichenkette sowie in Kotlin die Deklaration mit einer Klammer in ihren Typparametern (`fun <T : () -> Unit>
    keys(`) oder mit dem Namen in Backticks; die Abhilfe ist ein anderer Name. Ohne Befund bleiben eine Funktion von
    `blf-security`, die den Bestand unter anderem Namen herausgibt, in Java ein Zeilenumbruch zwischen `keys` und `(`,
    der Aufruf über Reflexion und eine Datei, deren Pfad eine der drei Zonen spiegelt. Dass die Komposition der Engine
    die Quelle im Dekorator übergibt, sieht die Prüfung nicht.

Für Regeln außerhalb des Ausdrucksvermögens von a-check hält
[ADR-0073](../../docs/plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
Nr. 3 drei Ausgänge fest. Ein Test mindert die Grenze mit nachgewiesenen Eingängen. Eine akzeptierte Regel
hat Begründung und Wiedervorlage und steht gegebenenfalls im Reviewer-Skill. Ein offener Test bekommt seinen
Träger im Lifecycle. Kundenspezifische Entscheidungen in Connectoren hält das Review; Logik in Typmodulen weist
[`make test`](test.md#logik-in-den-typmodulen) ab.
Ein vom Review übersehener Verstoß löst die erneute Bewertung der Prüfmöglichkeit aus.

Die geschlossene Build-Form von `blf-testing` führt ausdrücklich die Quelle der Engine-Java-Kerne und die
zugehörige Test-Eingabebindung der Manifest-Kernfitness. Der Architektur-Fixture-Satz enthält diese beiden
zugelassenen Anweisungen. Die Referenz-Sollform hält den produktiven Klassenpfad als Eingabe ihrer JVM-Prüfung.
