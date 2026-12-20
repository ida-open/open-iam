# ADR-0133: Selbstbeschreibende Typmodule und mitgelieferte Angaben zum nativen Image

**Status:** Accepted

**Datum:** 2026-12-20

**Autor:** Claude (Architect)

**Bezug:** [`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-QA-31`](../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0002](0002-code-first-objektmodell.md) (Code-first-Objektmodell; diese ADR ändert, wie die Typregistratur die
Deklaration liest, nicht, was sie daraus ableitet),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) (Pin und Prüfform des Werkzeugs),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Regelform ohne Ausnahmeweg; die Zone der neuen Regel ist
Teil der Regel).

**Schärft:**
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1 a) bis c),
Nr. 4 a) bis c), f) und g), Nr. 5, Nr. 7, Nr. 12 und Nr. 13,
[`SPEC-995`](../../../spec/specification.md#spec-995--betrieb-im-nativen-image),
[`SPEC-996`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d) und i),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) (`ARCH-NEG-43`),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 3 g),
[`SPEC-432`](../../../spec/specification.md#spec-432--integrationen-für-spring-boot-und-micronaut) Nr. 5 und 8,
[`SPEC-199`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests) (Laufzeitmatrix),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2,
[`SPEC-089`](../../../spec/specification.md#spec-089--e2e-reportvertrag),
[`SPEC-487`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 4),
[`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 10, Targets mit Testumgebung),
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung) Nr. 1,
[`SPEC-280`](../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation) (Zeile
[`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image)),
[`ARC-063`](../../../spec/architecture.md#arc-063).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) (Lastenheftentwurf 0.112.0)
sagt
zu: Jedes erfasste Artefakt des Frameworks läuft in einem nativen Image einer Anwendung, je unterstützter
JDK-Version mit dem Native-Image-Werkzeug von GraalVM. Die Anwendung schreibt keine Metadaten zu Reflection, Proxies,
Ressourcen und Diensten des Frameworks, auch nicht für das Lesen ihrer Typmodule (a)). Im Image gelten dieselben
Ergebnisse und Fehler wie auf der JVM des Bau-JDK. Eine fehlende Angabe endet mit einem Fehler, nie mit einem anderen
Ergebnis (b)).

Grundlage sind die Bestandsaufnahme `docs/reviews/2026-12-19-native-image-bestand.md` und ihr Review
`docs/reviews/2026-12-19-native-image-review.md` (Bestand `6e2b9c1ef`). Die Bestandsaufnahme fand zwei Ursachen stiller
Fehlschläge, sieben Stellen, die still anders laufen können, und dreißig Stellen mit lautem Fehlschlag. Gemessen ist
das ohne `native-image`. Die Nummern unten (S, A, L, R, D) sind die des Berichts.

Kern ist das Lesen der Typmodule (SPEC-253 Nr. 4). Die Typregistratur in `blf-catalog` liest Konstruktoren, Felder,
Recordkomponenten, generische Signaturen und Annotationen per Java-Reflection (L1 bis L6). Konstruktorparameter und
Felder ordnet sie nach der Reihenfolge von `getDeclaredFields`, die die JVM nicht zusagt (A1). Fehlen im Image nur
Parameter- oder Feldannotationen, entsteht still ein anderer Snapshot, bis hin zu einem Attribut ohne Pseudonymisierung
(A2). Ob ein Attribut Pflicht ist, erkennt sie, indem sie den Konstruktor mit `null` aufruft. Gelesen werden die
Typklassen der Anwendung, die das Framework beim eigenen Übersetzen nicht kennt.

Die übrigen Stellen hängen an Fremdklassen und an Daten des JDK. Ein Serverfeld wird per `getMethod` aus Klassen des
Treibers gelesen, ein Fehlschlag still verschluckt (S1, Folgen S2 bis S5). Eine Signatur wird mit einem Verfahrensnamen
aus einer Variablen geholt, ein fehlender Dienst wird zu `false` (S6). Dazu kommen die Proxies um JDBC-Schnittstellen
(L7 bis L9), der `ServiceLoader` (A4), Ressourcen (L10 bis L13), das Laden des Treibers und `sslfactory` (L14, L15),
der Truststore (A3) und die Zeitzonenregeln (A5).

Antworten des Operators zu [`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image)
vom 2026-12-19: GraalVM Community Edition; JDK 21 und 25; Testkit ausgenommen;
Typmodule der Anwendung eingeschlossen; die Angaben zum Treiber liefert das Framework mit; eine Grenze gibt es nur bei
Adaptern; Release-Gate je Release in CI, nicht in `make gates`. Vorgeschlagen hat der Operator, die Schnittstelle des
Typmoduls so zu erweitern, dass es seine Typen selbst beschreibt.

**Annahmen** (nicht gemessen, je mit Ausgang):

- **W1:** GraalVM Community Edition liefert für JDK 21 und für JDK 25 ein Native-Image-Werkzeug als Container-Image,
  das sich per Digest pinnen lässt. Hält das für eine JDK-Version nicht, greift der Satz des Lastenhefts zum fehlenden
  Werkzeug: Der Release-Nachweis weist es aus, und der native Lauf entfällt für diese Version.
- **W2:** Für die aktuelle und für die vorherige Kotlin-Version
  ([`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)) gibt es je eine
  KSP-Version. Hält das nicht, scheitert der Bau eines Kotlin-Typmoduls laut, bevor ein Image entsteht. Der Weg der
  Kotlin-Typmodule ist dann eine Folge-ADR.
- **W3:** Das Werkzeug übernimmt `META-INF/services` und `META-INF/native-image/**/reachability-metadata.json` aus
  jedem Jar des Klassenpfads. Hält das nicht, endet der betroffene Aufruf laut, und der native Lauf ist rot.
- **W4:** Der Standard-Truststore wird beim Bau übernommen und lässt sich zur Laufzeit über `javax.net.ssl.trustStore`
  ersetzen; die Zeitzonenregeln sind die des Bau-JDK. So beschreibt es die Dokumentation von GraalVM. Hält es nicht,
  zeigt das der TLS- bzw. Zeitzonenfall des nativen Laufs, und der Lauf ist rot.

## Entscheidung

Wir wählen **Typmodule, die sich selbst beschreiben: Ein Prozessor erzeugt die Beschreibung beim Übersetzen, und die
Typregistratur liest zur Laufzeit ohne Reflection. Jedes übrige Artefakt bringt die Angaben mit, die sein Code im
Image braucht. Nachgewiesen wird das im nativen Lauf als Release-Gate im gepinnten Container.**

1. **Beschreibung statt Reflection (SPEC-253 Nr. 4 und Nr. 13).** `TypeModuleProvider.types` nennt die
   Beschreibungen seiner Typklassen (`TypeDescription`, `blf-api`) statt der Klassen. Sie entstehen beim Übersetzen des
   Typmoduls: in Kotlin-Modulen samt ihren Java-Quellen durch einen KSP-Prozessor, in Modulen allein in Java durch
   einen javac-Prozessor. Beide liegen im neuen Artefakt `blf-type-processor` und teilen Modell und Ausgabe. Typklassen,
   Provider und Diensteintrag schreibt die Anwendung wie bisher. Statt der Klassen nennt der Provider die erzeugten
   Beschreibungen; in die Build-Datei kommt der Prozessor.
   - a) **Der Prozessor schreibt ab, die Registratur urteilt.** Die Beschreibung hält die Tatsachen der Quelle fest:
     Sprache, binärer Name, Annotationen der Klasse mit ihren Werten, die Konstruktoren und je Parameter Name, JVM-Typ
     mit Typargument, Nullbarkeit aus der Quelle, die Konstanten eines `enum`, das Feld gleichen Namens und die
     Annotationen von Komponente, Parameter und Feld. Was der Prozessor nicht lesen kann, steht als Befund ohne Wert
     darin. Geprüft wird beim Übersetzen nichts. Alle Prüfungen nach SPEC-253 und SPEC-254 laufen wie heute bei der
     Registrierung, mit denselben Fehlercodes und Feldpfaden. So wird ein Versionssprung des Frameworks auch ohne
     neues Übersetzen des Typmoduls erkannt (SPEC-253 Nr. 8 d)).
   - b) **Zuordnung aus der Quelle.** Kotlin: die Parameter des Konstruktors mit den meisten Parametern in ihrer
     Reihenfolge, jeder eine Property mit Feld. Record: die Komponenten. Java-Klasse: Parameter und Feld gleichen
     Namens. Damit entfällt A1. Eine Java-Klasse mit zwei Feldern gleichen Typs ist lesbar, wenn ihre Parameter wie die
     Felder heißen; die Lesart in SPEC-253 Nr. 4 g), die sie abweist, entfällt.
   - c) **Pflicht aus der Quelle.** Pflicht ist ein Attribut eines primitiven Typs, mit `@Required` oder, in Kotlin,
     mit einem Typ, der nicht nullbar ist. Der Aufruf des Konstruktors mit `null` entfällt, und mit ihm die Annahme,
     der Compiler erzeuge die Prüfung. Ebenso entfällt der Befund „die Klasse lässt sich nicht mit gültigen Werten
     bauen“: Beim Registrieren wird nichts gebaut.
   - d) **Vollständigkeit.** Jede Beschreibung trägt ihre Formversion und den SHA-256 ihrer kanonischen Form; die
     Registratur rechnet ihn nach. Eine Beschreibung mit fehlendem oder geändertem Eintrag oder mit unbekannter
     Formversion ist `TYPE_REGISTRATION_INVALID` ihrer Typklasse. So endet eine fehlende Angabe zu einer Ergänzung,
     auch zur Pseudonymisierung, mit einem Fehler
     ([`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) b) und Gegenprobe);
     ein Attribut im Klartext entsteht nicht.
   - e) **Typisierter Zugriff.** Die Beschreibung trägt erzeugte Funktionen, die eine Instanz bauen und ein Attribut
     lesen. Ein gemeinsamer Bauschritt aus dem Prozessorartefakt ergänzt nach der Übersetzung synthetische
     Zugriffsmethoden im Bytecode der deklarierenden Klasse und bindet die Beschreibung daran (SPEC-253 Nr. 13 e)).
     So können auch private Konstruktoren und Felder ohne Getter direkt angesprochen werden. Derselbe verarbeitete
     Klassenbestand geht in Tests, Jar und Image. Die Mapper-Probe liest unterschiedliche Werte aus zwei gleich
     typisierten privaten Feldern zurück; eine vertauschte Zuordnung fällt auf.
   - f) **Laden.** Der Ladeweg bleibt `ServiceLoader<TypeModuleProvider>` (A4). Zusätzlich legt der Prozessor dem
     Typmodul die Angabe zum Konstruktor des Providers bei (`META-INF/native-image/…/reachability-metadata.json`);
     das Laden hängt so nicht allein an W3.
2. **Gleichheit beim Übergang
   ([`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung)).** Snapshot und
   Versionskennung bleiben eine Funktion der Deklaration (SPEC-255). Bevor der Reflection-Pfad entfällt, schreibt der
   Übergang mit ihm eine Referenzdatei: je Typ des Bestands die kanonische Form und die Version, die er heute
   registriert. Erfasst sind die drei IAM-Typartefakte, die Typmodule der Referenzanwendung, das Typmodul von
   `blf-decision`, sobald es besteht, und die gültigen Deklarationen der Tests von `blf-catalog`. Der neue Pfad muss
   sie byte-gleich ergeben, und ebenso Fehlercode und Feldpfad der ungültigen Deklarationen der Tests. Ausgenommen
   sind allein die Fälle, die 1 b) und 1 c) ändern. Die Referenzdatei bleibt als Regressionsfall in `make test`.
   Typmodule außerhalb des Repositorys ändern sich nur an diesen Fällen. Eine Java-Klasse, deren Parameter anders
   heißen als ihre Felder, wird abgewiesen statt gelesen. Ein Kotlin-Typmodul, das ohne die Prüfung nicht nullbarer
   Parameter übersetzt ist, ergibt Pflichtattribute statt nullbarer und damit eine neue Version, die SPEC-255 Nr. 3 als
   inkompatibel meldet. Vor dem ersten Release besteht keine Installation, deren Versionen daran hängen.
3. **Serverfeld typisiert (S1 bis S5, SPEC-446 Nr. 3 g)).** `blf-persistence-postgresql` übersetzt gegen den Treiber
   in der dokumentierten Version (`implementation` statt `runtimeOnly`) und liest `PSQLException.serverErrorMessage`
   ohne Reflection. `runCatching` entfällt. Eine Ausnahme, die keine `PSQLException` ist, hat wie heute keinen Namen;
   eine fehlende Klasse endet laut.
4. **Signaturverfahren (S6).** Jedes Verfahren wird mit seinem Namen als Konstante am Aufruf geholt, je Zweig der
   geschlossenen Menge, damit der Bau den Dienst als erreichbar sieht. Ein nicht verfügbares Verfahren
   (`NoSuchAlgorithmException`) ist kein Prüfergebnis `false`; die Ausnahme des JDK geht weiter, ein Fehler der
   Laufzeit nach
   [`LH-QA-31`](../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen). Das gilt für die
   Prüfpunkte der Audit-Kette und für den Freigabenachweis der Regelpakete.
5. **JDBC-Proxies bleiben, mit mitgelieferten Angaben (L7 bis L9).** Die Proxies tragen die Beobachtung der
   Transaktion und die Grenze der Policy. Ein ausgeschriebener Wrapper je `java.sql`-Schnittstelle wäre mehr Code ohne
   anderes Verhalten. `blf-persistence-postgresql` liefert die Angaben zu den Proxyklassen und zum reflektiven Aufruf
   der Methoden der `java.sql`-Schnittstellen mit. Die festen Mengen von L7 und L8 stehen ausgeschrieben darin. Für L9
   sind es die Mengen, die die Regel nach `SQL_INTERFACES` für die Klassen des Treibers in der dokumentierten Version
   ergibt; ein Test in `make test` hält sie gegen das Treiber-Jar. Eine andere Treiberversion ist nach
   [`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) e) nicht Gegenstand; dort
   fehlt eine Proxyklasse laut.
6. **Ressourcen, Treiber und Socket-Fabrik (L10 bis L15).** Jedes Artefakt bringt die Angaben zu den Ressourcen mit,
   die es trägt oder liest; `blf-persistence-postgresql` nennt dazu das Muster `META-INF/open-iam/schema/*.yaml`.
   Fehlt eine Ressource, die das Framework liest, ist das `FRAMEWORK_RESOURCE_MISSING` (SPEC-996) statt eines
   `checkNotNull` ohne Code. Die Angaben zum Treiber in der dokumentierten Version bringen `blf-persistence-postgresql`
   und `blf-archive-postgresql` je selbst mit, dazu die Ablage den Konstruktor `ArchiveJdbcSocketFactory(Properties)`.
   Erzeugt werden die Angaben zum Treiber mit dem Agenten des Werkzeugs über die Vertrags- und Integrationsfälle im
   gepinnten Container.
7. **Truststore und Zeitzonen (A3, A5).** Der Code bleibt. Die Anwenderdokumentation nennt die Übernahme des
   Truststores beim Bau und den Weg über `javax.net.ssl.trustStore` zur Laufzeit. Maßstab für Zeitzonen ist die JVM
   desselben JDK-Builds. Der Vergleichslauf läuft deshalb auf der JVM des GraalVM-JDK im selben Container, nicht auf
   dem Temurin-JDK der übrigen Läufe.
8. **Initialisierung zur Laufzeit.** Kein Artefakt des Frameworks lässt eine eigene Klasse beim Bau initialisieren;
   seine Angaben enthalten kein `--initialize-at-build-time`. Das hält den Zufallszustand (`SecureRandom`) und jeden
   Zeitwert aus statischen Feldern aus dem Image.
9. **JFR-Diagnose (D1, D2).** Sie bleibt unverändert. In einem Image ohne JFR meldet sich die Diagnose der Messung
   als ungültig. Sie ist kein fachliches Ergebnis, sondern gehört zur Messung nach
   [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), die für den nativen Lauf
   nicht gilt.
10. **Werkzeug und Lauf (SPEC-995, SPEC-199, SPEC-487).** Je JDK-Version nach SPEC-199 läuft `native-image` von
    GraalVM Community Edition in einem Container, dessen Image per Digest in einer versionierten Compose-Datei
    gepinnt ist ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)). Am Rechner liegt kein solches Werkzeug,
    `tool-pins.txt` führt keins, `make build-tools-verify` prüft keins. Der native Lauf ist ein eigenes Target
    außerhalb von `make gates` und Release-Gate in CI. Er baut die Verdrahtung der Basiskomposition und die
    Testaufbauten der Messmethode als Image und fährt ihre Szenarien, dieselben Szenarien zudem auf der JVM desselben
    JDK, und vergleicht `normalizedResultDigest`. Jedes von der Basiskomposition ungebundene erfasste Artefakt
    braucht eine eigene E2E im nativen Testaufbau oder den zulässigen Grenznachweis. SPEC-995 Nr. 6 und 7
    verlangen den Abgleich mit dem Artefaktbestand und die Gegenproben zu TLS, Grenze und Treiberversion.
11. **Integrationen (SPEC-432).** Für Spring Boot (Verarbeitung beim Bau) und Micronaut (Verdrahtung beim Übersetzen)
    wird vor der Umsetzung festgestellt, ob die gepinnten Versionen im Image laufen. Läuft eine nicht, trägt die
    Integration die Grenze nach
    [`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) d) mit Grund. Das Laden
    der Typmodule hängt daran nicht mehr.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: Reflection bleibt, die Anwendung schreibt Metadaten | kein Aufwand im Framework | widerspricht [`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a); A1, A2 und S1 bleiben still |
| B — Beschreibung von Hand: ein DSL im Typmodul, dazu ein Test, der sie auf der JVM per Reflection mit der Klasse abgleicht | kein Prozessor, keine Abhängigkeit beim Bau | die Anwendung schreibt, was das Framework zum Lesen braucht, gegen a); jede Deklaration steht zweimal; der Abgleich läuft nur im Test der Anwendung |
| C — Reflection bleibt; `blf-catalog` liefert ein `Feature` von GraalVM, das beim Bau die Typklassen der Provider registriert | kleinste Änderung am Code; die Anwendung schreibt nichts | A1 bleibt Annahme, die Reihenfolge der Felder im Image ist nicht zugesagt; Kompilierabhängigkeit auf das SDK von GraalVM; JVM und Image lesen verschieden, die Gleichheit ist erst im nativen Lauf belegt; die Java-Klasse mit zwei Feldern gleichen Typs bleibt unlesbar |
| D — Der Prozessor erzeugt nur die Metadaten-Datei des Images; die Registratur liest weiter per Reflection | kleiner Prozessor, Registratur unverändert | A1 bleibt; JVM und Image lesen weiter verschieden; eine fehlende Angabe zu einer Parameterannotation bleibt still (A2), solange keine eigene Vollständigkeitsprüfung dazukommt |
| E — `kotlin-reflect` bzw. Kotlin-Metadaten zur Laufzeit | Namen und Nullbarkeit aus den Metadaten | weiter Reflection mit Metadatenbedarf; Java bleibt ungelöst; neue Laufzeitabhängigkeit |
| **F — Selbstbeschreibung durch einen Prozessor beim Übersetzen (gewählt)** | keine Reflection zur Laufzeit; JVM und Image lesen dasselbe; Reihenfolge und Namen aus der Quelle; eine fehlende Beschreibung ist ein Übersetzungsfehler, eine unvollständige ein Fehler der Registrierung; die Registratur ist ohne GraalVM testbar | neues Artefakt mit zwei Eingängen (KSP, javac), die gleich abschreiben müssen; Bruch der API von `TypeModuleProvider`; jedes Typmodul und jeder Test mit eigenen Typklassen braucht den Prozessor in der Build-Datei |

Für S1 stand Reflection mit mitgelieferter Angabe gegen den typisierten Zugriff. Die Angabe hinge je Version an Klassen
eines Fremd-Jars und hielte den stillen Pfad offen; der typisierte Zugriff schließt ihn um den Preis einer
Kompilierabhängigkeit auf den Treiber, den der Adapter ohnehin bindet. Für L7 bis L9 standen ausgeschriebene Wrapper
gegen Proxies mit Angaben. Die Wrapper wären Hunderte Methoden ohne anderes Verhalten, und die Gegenprobe des
Lastenhefts zum Proxy der Datenbankverbindung setzt eine solche Angabe voraus.

## Nachgerechnet

- **Zone der Regel.** Gesucht im Bestand `ce7afe3fd` mit dem Muster nach SPEC-076 i) über die Hauptquellsätze unter
  `blf/` und `iam/`. Treffer außerhalb des Testkits: `PostgresUnitOfWork.kt`, `PostgresConnectionPool.kt`,
  `PostgresPolicyBudget.kt`, `PostgresSchema.kt` und `PostgresVaultSetup.kt` (Persistenz); `PostgresArchive.kt`,
  `JdbcArchiveSessions.kt` und `ArchiveSession.kt` (`sslfactory`, Ablage); `TypeRegistry.kt`, `AttributeReader.kt`,
  `ClassReader.kt`, `ClassShape.kt` und `TypeMapping.kt` (Katalog). Die letzten vier verlieren ihre Treffer mit Nr. 1.
  Die verbleibenden Aufrufe wandern nach ihrer Verantwortung in die Paketverzeichnisse aus SPEC-076 i).
  Die Provider-Suche bleibt damit vom Lesen der Typbeschreibungen getrennt. `Types.kt` trifft allein im Kommentar, den
  a-check nicht liest.
  `AuditOrganisationFields.kt` nutzt `kotlin.reflect.KProperty1` aus der Standardbibliothek; das Muster nennt allein
  `kotlin.reflect.full` und `kotlin.reflect.jvm`.
- **Java-Klasse nach Namen (1 b)).** In den Tests von `blf-catalog` ist `JavaClassTypes.Ambiguous(second, first)` heute
  `TYPE_REGISTRATION_INVALID`; nach 1 b) ist sie lesbar, weil jeder Parameter ein Feld gleichen Namens und Typs hat.
  Dasselbe gilt für `JavaClassTypes.Mismatch(size, name)`. `Distinct` ergibt dieselben Namen wie heute, weil Parameter
  und Feld gleich heißen. Der Übergang (Nr. 2) führt die beiden ersten als die erwarteten Abweichungen.
- **Pflicht aus der Quelle (1 c)).** Die fünf Typklassen der IAM-Typartefakte sind Kotlin-`data class`, übersetzt mit
  der Standardeinstellung des Compilers; Nullwurf des Konstruktors und Nullbarkeit der Quelle stimmen dort überein.
  Belegt wird das durch die Referenzdatei des Übergangs, nicht hier.
- **Gegenproben des Lastenhefts.** Zu einer Ergänzung der Typdeklaration ausführbar nach 1 d) (Beschreibung ohne den
  Eintrag, Prüfsumme unverändert); zu einer Ressource nach Nr. 6; zu einem Proxy der Datenbankverbindung nach Nr. 5.
  Der typisierte Zugriff nach Nr. 3 benötigt keine Angabe zum Namen der Verletzung. Der native Fall mit der
  PostgreSQL-Verletzung prüft weiterhin den erwarteten Verletzungsnamen.

Die vom Operator gewählte Fassung des Lastenheftentwurfs nimmt Werkzeuge aus, die ausschließlich beim Bau laufen.
Das trifft auf `blf-type-processor` einschließlich des Bauschritts nach Nr. 1 e) zu. Bei den Gegenproben entfernt
der Lauf je Gegenstand eine tatsächlich mitgelieferte Angabe.

## Konsequenzen

- Positiv: Das Lesen der Typmodule geht auf der JVM und im Image denselben Weg. Die Gleichheit des Snapshots folgt aus
  dem Code statt aus der Vollständigkeit von Metadaten. A1, A2, S1 bis S5 und S6 schließen durch Konstruktion.
- Positiv: Eine Java-Klasse ohne Record mit zwei Feldern gleichen Typs ist lesbar, wie die Boundary von
  [`LH-QA-44`](../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) es verlangt.
- Negativ: Die API von `TypeModuleProvider` bricht. Vor dem ersten Release gibt es keine Referenzversion (SPEC-079);
  danach wäre das eine Versionsentscheidung. Jede Anwendung bindet den Prozessor ein, und die Anwenderdokumentation
  nennt das im Einstieg ([`LH-QA-31`](../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)).
- Negativ: Die zwei Eingänge des Prozessors können verschieden abschreiben. Dagegen steht ein Fall, der dieselben
  Java-Quellen durch beide schickt und gleiche Beschreibungen verlangt.
- Negativ: Die Angaben zum Treiber und die Proxymengen hängen an der dokumentierten Treiberversion. Ein Wechsel der
  Version erneuert sie; bis dahin ist der Abgleich in `make test` rot.
- Grenze, akzeptiertes Negativ: Die Diagnose mit JFR meldet sich im Image ohne JFR als ungültig (Nr. 9). Sie ist ein
  Mittel der Messung, kein Ergebnis einer Anforderung; eine eigene Folgepflicht entsteht daraus nicht.
- Grenze, akzeptiertes Negativ: Ein Typmodul, das ohne die Prüfung nicht nullbarer Parameter übersetzt wurde, ändert
  seine Version (Nr. 2). Im Bestand gibt es keins, und vor dem ersten Release besteht keine Installation.
- Grenze: Den erzeugten Code prüft `architecture-check` nicht, weil er unter `build/` liegt. Seine Form hält der Test
  des Prozessors, nicht die Regel für Typmodule.
- Folgepflicht: die Folge-Slices unten und die Anwenderdokumentation (Prozessor im Einstieg, Truststore,
  Treiberversion, Grenzen nach d)).

**Folge-Slices** (die Träger legt der Planner an):

1. Beschreibung und Prozessor: `TypeDescription` in `blf-api`, Artefakt `blf-type-processor` mit beiden Eingängen,
   Formversion und Prüfsumme, Fall beider Eingänge gegen dieselben Quellen, gemeinsamer Bytecode-Schritt für
   die Zugriffsmethoden und Mapper-Probe mit privaten Feldern ohne Getter.
2. Übergang der Registratur: Referenzdatei mit dem Reflection-Pfad schreiben, Registratur auf Beschreibungen
   umstellen, Reflection aus `blf-catalog` entfernen, Provider des Bestands und der Tests umstellen. Dazu gehört der
   Ladeweg der Basiskomposition über den `ServiceLoader`, den die Bestandsaufnahme als abweichend nennt.
3. Persistenz und Ablage: Serverfeld typisiert, Angaben zu Proxies, Ressourcen und Treiber mit Abgleich in
   `make test`, `FRAMEWORK_RESOURCE_MISSING`, Socket-Fabrik.
4. Sicherheitsdienste: Verfahren als Konstante je Zweig, `NoSuchAlgorithmException` nicht als `false` (`blf-security`,
   `blf-catalog`).
5. Regel `ARCH-NEG-43` in `.a-check.yml` mit Beispiel im Satz von `make architecture-fixtures`.
6. Nativer Lauf: Compose-Datei mit den Images je JDK, Targets, Testaufbau der Boundary mit Kotlin-Klasse, Java-Klasse
   und Record, Gegenproben, Bericht, CI-Job als Release-Gate, Vergleich mit der JVM desselben JDK.
7. Integrationen: Feststellung für Spring Boot und Micronaut im Image (SPEC-432 Nr. 8), gegebenenfalls die Grenze.
8. Anwenderdokumentation: Prozessor, Truststore, Treiberversion, Grenzen.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check, Muster unter `constructs` (`ARCH-NEG-43`, SPEC-076 i)) | Im Hauptquelltext unter `blf/` und `iam/` stehen Reflection, Proxies, Dienste, Ressourcen und reflektiv geladene Klassennamen allein in der Zone: den Paketen für JDBC-Technik, Ressourcen und Provider-Suche nach SPEC-076 i) und dem Testkit. Rot: `getDeclaredFields` in einer Datei von `blf-engine` | `make architecture-check`, `make architecture-fixtures` |
| Abgleich der Angaben je Artefakt | Persistenz: Proxymengen gleich der Regel über die Klassen des Treiber-Jars der dokumentierten Version, je gelesener Ressource ein Eintrag; Ablage: Ressource, Socket-Fabrik; kein `--initialize-at-build-time`. Rot: eine Ressource ohne Eintrag, eine fehlende Proxymenge | `make test` |
| Übergang der Typregistratur | Referenzdatei: kanonische Form und Version je Typ des Bestands, Fehlercode und Feldpfad je ungültiger Deklaration; Abweichung allein in den benannten Fällen. Rot: ein Eingang, der die Annotationen des Feldes nicht abschreibt (`@field:Pseudonymized`) | `make test` |
| Vollständigkeit der Beschreibung | Beschreibung ohne den Eintrag zur Pseudonymisierung, mit der alten Prüfsumme: `TYPE_REGISTRATION_INVALID`. Rot unter „Registratur rechnet die Prüfsumme nicht nach“ | `make test` |
| Zwei Eingänge des Prozessors | Dieselben Java-Quellen ergeben durch KSP und javac byte-gleiche Beschreibungen. Rot: ein Eingang ordnet Parameter nach Typ | `make test` |
| Nativer Lauf (SPEC-995) | je JDK-Version im gepinnten Container: Szenarien, Boundary, Negative und Gegenproben des Lastenhefts, Vergleich mit der JVM desselben JDK; Release-Gate in CI | `make native-e2e` (SPEC-995 Nr. 6), außerhalb von `make gates` |

## Re-Evaluierungs-Trigger

Erneut geprüft wird, sobald eines davon eintritt:

- Der Release-Nachweis weist für eine JDK-Version nach SPEC-199 kein Native-Image-Werkzeug von GraalVM Community
  Edition aus (W1).
- Für die aktuelle oder die vorherige Kotlin-Version gibt es keine KSP-Version (W2).
- Ein Artefakt des Frameworks braucht eine Stelle außerhalb der Zone von `ARCH-NEG-43`.
- Das Jar des Treibers in der dokumentierten Version bringt eigene Angaben unter `META-INF/native-image` mit.
- Ein nativer Lauf widerlegt W3 oder W4.
- Das Lastenheft ändert, welche Artefakte im Image laufen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed, Entwurf zum gemeinsamen Review mit dem Entwurf der Spezifikation | Operator-Auftrag 2026-12-19 |
| 2026-12-20 | Accepted nach Freigabe des gemeinsam geprüften Lastenheft-Patches und Spezifikationsentwurfs durch den Operator | [Design-Review](../../reviews/2026-12-20-adr-0133-design-review.md), [Nachschau](../../reviews/2026-12-20-adr-0133-design-review-nachschau.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
