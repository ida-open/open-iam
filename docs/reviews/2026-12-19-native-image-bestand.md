# Bestandsaufnahme: Hauptquellen im nativen Image — 2026-12-19

**Art:** Messung ohne Bewertung einer Änderung. Gefragt ist, welche Stelle der Hauptquellen in einem mit GraalVM
Native Image gebauten Programm Metadaten braucht (Reflection, Proxies, Ressourcen, Dienste) oder dort still anders
läuft. Kein Produktionscode, kein Build, kein natives Image: Auf dem Messrechner liegt kein `native-image`
(`which native-image` ohne Treffer), und `tools/repo/tool-pins.txt` pinnt allein Temurin 21 und 25. Was hier über das
Verhalten im nativen Image steht, ist deshalb aus dem Quelltext abgeleitet; wo es auf Verhalten von GraalVM beruht,
das nicht gemessen ist, steht **Annahme** mit dem Ausgang, wenn sie nicht hält.

**Gegenstand:** Zweig `lh-nativ`, Stand `6e2b9c1ef` (liegt auf `main`). Gelesen sind die Hauptquellsätze
`src/main` aller Gradle-Projekte mit Quellen unter `blf/`, `iam/` und `referenzanwendung/`, ohne Testquellen, ohne
`build-logic` und ohne die Beispielbäume unter `docs/` und `tools/`. Die Projekte `blf-messaging-kafka`,
`blf-messaging-nats`, `blf-process-temporal`, `blf-observability-otel`, `blf-security-oidc`,
`blf-spring-boot-starter` und `blf-micronaut` haben noch keine Quellen (nur `build.gradle.kts`) und sind nicht
gemessen.

**Modell:** claude-opus-5-5 · **Rolle:** Architect · **Datum:** 2026-12-19

## Messbefehle

Alle im Arbeitsbaum, ohne Netz:

```sh
# Module mit Hauptquellen, Zahl der Dateien und Zeilen, Ressourcen
find . -type d -path '*/src/main' | grep -v -e /build/ -e ^./docs -e ^./tools -e ^./build-logic
find <modul>/src/main -type f ! -name '*.kt' ! -name '*.java'

# Reflection, Proxies, Dienste, Ressourcen, Treiber, dynamische Klassen
PAT='java\.lang\.reflect|kotlin\.reflect|Proxy\.|newProxyInstance|InvocationHandler|getMethod|getDeclared|'\
'Class\.forName|forName\(|\.constructors|newInstance|ServiceLoader|getResource|getSystemResource|ClassLoader|'\
'isAccessible|setAccessible|MethodHandle|LambdaMetafactory|Unsafe|DriverManager|ObjectInputStream|'\
'ObjectOutputStream|java\.io\.Serializable|defineClass|java\.beans|findAnnotation|sealedSubclasses|objectInstance|'\
'memberProperties|callBy|isAnnotationPresent|getAnnotation|declaringClass|recordComponents|declaredFields'
grep -rnE "$PAT" <modul>/src/main --include=*.kt --include=*.java

# Sicherheitsdienste, Truststore, JFR, Systemeigenschaften
grep -rnE '(Signature|KeyFactory|KeyStore|MessageDigest|Cipher|SSLContext|TrustManagerFactory|CertificateFactory)'\
'\.getInstance\(' <modul>/src/main
grep -rnE 'jdk\.jfr|System\.getProperty' <modul>/src/main

# Daten des JDK, virtuelle Threads, Normalisierung, Initialisierung statischer Felder
grep -rnE 'ZoneId\.|ofVirtual|Normalizer\.normalize|SecureRandom\(' <modul>/src/main --include=*.kt
grep -rn 'companion object' <modul>/src/main --include=*.kt | wc -l
grep -rn 'by lazy' <modul>/src/main --include=*.kt | wc -l

# Bibliotheken: native-image-Metadaten in den Jars des Gradle-Caches des Repos
C=.cache-gradle/caches/modules-2/files-2.1
unzip -l $C/org.postgresql/postgresql/42.7.7/*/postgresql-42.7.7.jar | grep -E 'META-INF/(native-image|services)'
unzip -l $C/org.snakeyaml/snakeyaml-engine/2.10/*/snakeyaml-engine-2.10.jar | grep META-INF/
unzip -l $C/org.jetbrains.kotlin/kotlin-stdlib/2.4.21/*/kotlin-stdlib-2.4.21.jar | grep META-INF/
```

Jeder Treffer ist von Hand am Quelltext gelesen; Treffer, die nur den Namen einer Klasse für eine Meldung bilden,
stehen unten gesondert.

## Umfang

| Teil | Module mit Hauptquellen | Dateien | Zeilen | Ressourcen |
|---|---|---|---|---|
| `blf/` | 11 (Modell, API, sechs Kern-Module, Persistenz, Archiv, Testkit) | 397 | 60 389 | 10 |
| `iam/` | 10 (Ports, Domäne, drei Anwendungsmodule, drei Typmodule, Keycloak, Testkit) | 121 | 19 276 | 6 |
| `referenzanwendung/` | 1 | 23 | 2 618 | 5 |

Externe Laufzeit-Bibliotheken der Hauptquellen: der PostgreSQL-Treiber 42.7.7 (`runtimeOnly` in Persistenz und
Archiv) und SnakeYAML Engine 2.10 (Persistenz, Referenzanwendung), dazu die Kotlin-Standardbibliothek. Der
Keycloak-Connector nutzt allein `java.net.http`, kein Client-Jar.

## Ergebnis in Zahlen

| Klasse | `blf/` | `iam/` | `referenzanwendung/` | zusammen |
|---|---|---|---|---|
| Stiller Fehlschlag: Ursachen (S1, S6) | 2 | 0 | 0 | 2 |
| davon Folgestellen von S1 (S2 bis S5) | 4 | 0 | 0 | 4 |
| Kann ohne Fehler anders laufen (A1 bis A5) | 5 | 2 | 0 | 7 |
| Lauter Fehlschlag (L1 bis L17, R1, R2) | 17 | 0 | 13 | 30 |
| Ziele der Typregistratur (Typmodule mit Provider-Eintrag) | 0 | 1 | 0 | 1 |
| Diagnose (JFR), meldet sich als ungültig (D1, D2) | 2 | 0 | 0 | 2 |

A3 und A5 zählen in `blf/` und in `iam/` je einmal. R1 sind fünf Ressourcenzugriffe, R2 acht Aufrufe
von `DriverManager`.

Gezählt ist je Zeile der Tabellen unten; eine Zeile fasst Aufrufe einer Datei mit demselben Ziel zusammen (die
Annotationszugriffe in `ClassReader.kt` sind eine), R1 und R2 zählen je Aufruf. Ohne Metadatenbedarf, nicht gezählt:
31 Stellen, die allein `Class.getName`/`getSimpleName` für eine Meldung lesen (20 davon im Testkit), die
Eigenschaftsreferenzen `KProperty1` in `blf-api` (`AuditOrganisationFields.kt:57-77`, ohne `kotlin-reflect`),
`System.getLogger` und die Sicherheitsdienste mit festem Algorithmusnamen.

**Dynamische Klassen:** keine im eigenen Code. Kein `defineClass`, kein `MethodHandle`, kein `LambdaMetafactory` von
Hand, keine Java-Serialisierung (`ObjectInputStream`/`Serializable` ohne Treffer), kein `Class.forName` im eigenen
Code, `kotlin-reflect` steht in keinem Hauptquellsatz. **Annahme:** Die `invokedynamic`-Aufrufe, die der
Kotlin-Compiler für Lambdas und das Verketten von Text erzeugt, löst das Werkzeug beim Bau auf; sonst scheitert der
Bau oder der Aufruf laut.

**Weitere Annahmen ohne eigene Zählung:**

- **Initialisierung:** Klassen werden zur Laufzeit initialisiert. Initialisiert der Bau sie, stehen Werte statischer
  Felder im Image, etwa der `SecureRandom` in `KeycloakTarget.kt:654`; die Hauptquellen führen 145 `companion object`
  und 17 `by lazy`. Ein beim Bau festgehaltener Zufallszustand wäre still derselbe in jedem Start.
- **Virtuelle Threads:** `Thread.ofVirtual` in `blf-security` (`KeysWithinDeadline.kt:25`,
  `SystemRolesAtDecision.kt:36`) läuft im Image wie auf der JVM; sonst laut beim Start des Threads.
- **Normalisierung:** `Normalizer.normalize` mit den Unicode-Daten des JDK (`ObjectCommandContent.kt:79`,
  `PseudonymEqualityForms.kt:153` auf dem Weg der Pseudonymisierung, `KeycloakTarget.kt:730`) liefert im Image
  dieselbe Form wie auf der JVM derselben JDK-Version; fehlen die Daten, wäre das Ergebnis still ein anderes.

## Stellen mit stillem Fehlschlag

Das sind die Stellen, an denen eine fehlende Angabe kein Fehler wird, sondern ein anderes Ergebnis.

| # | Stelle | Art | Ziel bestimmbar? | Wirkung ohne Metadaten |
|---|---|---|---|---|
| S1 | `blf-persistence-postgresql` `PostgresUnitOfWork.kt:286-289` | `getMethod("getServerErrorMessage")`, `getMethod(getter)`, `Method.invoke` auf Klassen des Treibers, in `runCatching` | ja, je Treiberversion (`PSQLException`, `ServerErrorMessage`); das Framework kennt sie nicht zur Übersetzungszeit, der Treiber ist `runtimeOnly` | `runCatching` fängt auch `Error` und liefert `null` |
| S2 | `PostgresStores.kt:824-829` (Folge von S1) | Name von Constraint bzw. Spalte einer Verletzung | wie S1 | keine `RecordViolation`, die rohe `SQLException` geht weiter; die Spezifikation verlangt die `RecordViolation` mit dem Namen (SPEC-446 Nr. 3 g)) |
| S3 | `PostgresStores.kt:980` (Folge von S1) | eindeutige Verletzung einer Relation mit höchstens einem Ziel | wie S1 | die Verletzung zählt nicht als ungültige Relation |
| S4 | `PostgresRegisteredObjectStore.kt:328` (Folge von S1) | eindeutiges Attribut einer Verletzung | wie S1 | `StoreViolation(UNIQUENESS_VIOLATED)` ohne Attribut |
| S5 | `PostgresRegisteredObjectStore.kt:329` (Folge von S1) | Ausschluss gleicher Texte (`23P01`) | wie S1 | rohe `SQLException` statt `StoreViolation` |
| S6 | `blf-security` `AuditCheckpointSignatures.kt:47` | `Signature.getInstance(algorithm)` mit Namen aus einer Variablen, `GeneralSecurityException` wird `false` | ja, zwei Namen (`Ed25519`, `SHA256withECDSA`) | **Annahme:** Native Image nimmt einen Sicherheitsdienst auf, den der Bau als erreichbar sieht. Fehlt der Dienst, wird jede Absicherung dieses Verfahrens als ungültig gemeldet, ohne Fehler |

S1 bis S5 sind eine Ursache: ein Lesen per Reflection mit Verschlucken. Im JVM-Lauf liegt der Treiber im
Klassenpfad und der Weg trägt; im nativen Image hängt er an einer Angabe für Klassen eines Fremd-Jars, die weder das
Framework noch der Treiber mitbringt (unten, Bibliotheken).

## Stellen, die still anders laufen können

| # | Stelle | Was anders ist | Annahme und Ausgang |
|---|---|---|---|
| A1 | `blf-catalog` `ClassShape.kt:85-91` | Die Zuordnung Feld zu Konstruktorparameter folgt der Reihenfolge von `getDeclaredFields`; SPEC-253 Nr. 4 g) nennt „die Reihenfolge der Deklaration, in der die JVM sie liefert“ | **Annahme:** Das native Image liefert dieselbe Reihenfolge wie HotSpot beim Bau. Hält sie nicht, scheitert eine Klasse mit verschiedenen Feldtypen laut; bei zwei Feldern gleichen Typs (etwa `Role.name` und `Role.description`, beide `String`) werden Namen und Annotationen still vertauscht |
| A2 | `ClassShape.kt:79`, `:90`; `ClassReader.kt:79-107` | Annotationen an Klasse, Konstruktorparameter, Feld und Recordkomponente tragen `typeId`, `@Unique`, `@Indexed`, `@Size`, `@Range`, `@Decimal`, `@Calculated`, `@Pseudonymized`, `@Attribute`, `@Managed` | **Annahme:** Annotationen stehen je registriertem Element ganz oder gar nicht zur Verfügung. Fehlt die Klassenannotation, scheitert die Registrierung laut; fehlen nur Parameter- oder Feldannotationen, entsteht still ein anderer Snapshot, bis hin zu einem Attribut ohne Pseudonymisierung |
| A3 | `blf-archive-postgresql` `ArchiveTlsProfile.kt:58`; `iam` Keycloak `RevocationCheck.kt:50` | `TrustManagerFactory.init(null)` liest den Truststore der Plattform | **Annahme** nach der GraalVM-Dokumentation zur Zertifikatsverwaltung: Der Standard-Truststore wird beim Bau übernommen und lässt sich zur Laufzeit nur über `javax.net.ssl.trustStore` ersetzen. Dann gilt der Zertifikatsstand des Bau-JDK, nicht der des Rechners |
| A4 | `blf-catalog` `TypeRegistry.kt:36` | `ServiceLoader<TypeModuleProvider>` | **Annahme:** Native Image übernimmt die Einträge unter `META-INF/services` der Jars im Bau. Fehlt ein Eintrag, ist die Registratur leer, ohne Fehler beim Laden |
| A5 | `blf-model` `AuditIdentitySupplement.kt:53`; `open-iam-identity` `RecordIdentityDirectory.kt:111` | `ZoneId.of` mit gespeicherten Namen; die Regeln der Zeitzonen liest das JDK | **Annahme:** Das Image übernimmt die Zeitzonenregeln des Bau-JDK und ersetzt sie zur Laufzeit nicht. Gegen die JVM derselben JDK-Version gleich; ein Name, den erst ein neueres JDK kennt, wird im Image abgewiesen, auf der neueren JVM nicht |

## Stellen mit lautem Fehlschlag

Ziel bestimmbar heißt: Die Menge der Ziele steht beim Bau des Images fest. **Annahme für alle Zeilen dieses
Abschnitts** (L1 bis L17, R1, R2): Eine fehlende Angabe endet im Image mit einer Ausnahme oder einem Fehler; gemessen
ist das nicht. Erkennt das Werkzeug ein festes Ziel selbst, braucht die Stelle keine Angabe. Für L14 und R2 heißt das:
Nimmt das Werkzeug `META-INF/services/java.sql.Driver` des Treibers selbst auf (wie in A4 angenommen), findet
`DriverManager` den Treiber, und es gibt keinen Fehlschlag.

### `blf/` — Typregistratur (`blf-catalog`)

| # | Stelle | Art | Ziel bestimmbar? | Fehlschlag |
|---|---|---|---|---|
| L1 | `ClassShape.kt:62` | `getDeclaredConstructors` | ja: die Typklassen der Provider (fünf im IAM, dazu die der Referenzanwendung und jeder Anwendung) | **Annahme:** leere Liste, dann `TYPE_REGISTRATION_INVALID` „kein eindeutiger Konstruktor“ |
| L2 | `ClassShape.kt:38` | `Constructor.newInstance` (Pflichtfelder über den Nullwurf des Konstruktors) | ja | Fehler der Registrierung; `runCatching` um `isAccessible` (`:52`) verschluckt nur die Vorstufe |
| L3 | `ClassShape.kt:75`, `:78` | `getRecordComponents`, `getDeclaredField` (Java-Records) | ja | Fehler der Registrierung |
| L4 | `ClassShape.kt:88`; `TypeMapping.kt:23-55` | generische Signaturen (`List<String>`) | ja | ohne Signatur kein Datentyp, `TYPE_REGISTRATION_INVALID` |
| L5 | `ClassShape.kt:72` | `isAnnotationPresent(Metadata)` erkennt Kotlin-Klassen | ja | fehlt sie, gilt die Klasse als Java-Klasse; mit zwei Feldern gleichen Typs scheitert sie |
| L6 | `AttributeReader.kt:65`, `:155`; `ClassReader.kt:131` | `getEnumConstants` | ja | **Annahme:** kein Bedarf; sonst Fehler der Registrierung |

### `blf/` — Persistenz und Archiv

| # | Stelle | Art | Ziel bestimmbar? | Fehlschlag |
|---|---|---|---|---|
| L7 | `PostgresConnectionPool.kt:134`, `:148` | Proxy `Connection`, `Method.invoke` | ja, fest | laut |
| L8 | `PostgresPolicyBudget.kt:24`, `:44`, `:49` | Proxies für `Connection`, `Statement`, `PreparedStatement`, `CallableStatement`, `DatabaseMetaData`; `Method.invoke` | ja, fünf feste Schnittstellen | laut |
| L9 | `PostgresUnitOfWork.kt:210`, `:217`, `:255-266` | Proxy mit der Menge der `java.sql`-Schnittstellen, die die Klasse des Ergebnisses trägt; `Method.invoke` | nur je Treiber: die Menge folgt aus den Klassen des Treibers zur Laufzeit | laut (Proxy-Klasse nicht registriert) |
| L10 | `PostgresSchema.kt:66` | Ressource `META-INF/open-iam/postgresql-base.yaml` | ja | laut (`checkNotNull`) |
| L11 | `PostgresSchema.kt:99` | `ClassLoader.getResources("META-INF/open-iam/schema/<artefakt>.yaml")`, Namen vom Aufrufer | ja, als Muster | laut (`require` genau eine); **Annahme:** gleichnamige Ressourcen aus zwei Jars bleiben getrennt zählbar |
| L12 | `PostgresVaultSetup.kt:11` | Ressource `postgresql-vault.sql` | ja | laut |
| L13 | `blf-archive-postgresql` `PostgresArchive.kt:92` | Ressource `open-iam-archive.yaml` | ja | laut |
| L14 | `JdbcArchiveSessions.kt:19` | `DriverManager.getConnection`, Treiber über `META-INF/services/java.sql.Driver` | ja | laut („No suitable driver“) |
| L15 | `ArchiveSession.kt:107` | `sslfactory` als Klassenname; der Treiber erzeugt `ArchiveJdbcSocketFactory(Properties)` per Reflection | ja, fest | laut (Fehler des Treibers beim Verbinden) |

Die drei SQL-Ressourcen `postgresql-process-start-key.sql`, `postgresql-process-follow-up-key.sql` und
`postgresql-record-types.sql` liest kein Hauptquelltext; sie brauchen im Image nichts.

### `blf/` — Testkit (`blf-testing`)

| # | Stelle | Art | Ziel bestimmbar? | Fehlschlag |
|---|---|---|---|---|
| L16 | `RecordStoreContract.kt:67` | Ressource `record-probe.yaml` | ja | laut |
| L17 | `pki/TestPki.kt` | `com.sun.net.httpserver` (Modul `jdk.httpserver`) | ja | **Annahme:** läuft im Image; sonst laut beim Start der Test-PKI |

### `blf/` — Diagnose

| # | Stelle | Art | Wirkung |
|---|---|---|---|
| D1 | `blf-engine` `EngineJfr.kt:11-58` | eigenes JFR-Ereignis, nur bei gesetzten `openiam.recalculation.diagnostics.*` | ohne JFR im Image ist das Ereignis nicht aktiv; der Lauf meldet sich als ungültig (`ungueltig`) |
| D2 | `blf-persistence-postgresql` `PostgresJfr.kt` | wie D1 | wie D1 |

### `iam/`

Der eigene Code braucht keine Reflection. Bedarf entsteht an drei Stellen:

- Die drei Typmodule registrieren ihre Provider unter `META-INF/services` und nennen fünf Typklassen (`Role`,
  `AccessOffer`, `Identity`, `OrgUnit`, `Account`); gelesen werden sie von der Typregistratur (L1 bis L6, A1, A2, A4).
  Das ist die eine gezählte Stelle.
- `open-iam-identity`, `open-iam-access` und `open-iam-provisioning` liefern je
  `META-INF/open-iam/schema/<artefakt>.yaml`; die Persistenz liest sie über L11. Sie zählen in den Ressourcen der
  Umfangstabelle und brauchen im Image eine Angabe zu Ressourcen.
- `open-iam-identity` liest gespeicherte Zeitzonen (A5).
- Der Keycloak-Connector liest den Truststore der Plattform (A3). `java.net.http`, `SSLContext` und
  `Locale.forLanguageTag("tr")` beim Vergleich von Schreibweisen brauchen nach Lesart des Quelltexts nichts;
  **Annahme:** Die Groß- und Kleinschreibung nach Gebietsschema läuft ohne Sprachdaten im Image.

### `referenzanwendung/`

| # | Stelle | Art | Fehlschlag |
|---|---|---|---|
| R1 | `BlfModelMeasurement.kt:23`; `Basiskomposition.kt:660`, `:668`, `:797`; `Referenzschema.kt:42` | Ressourcen unter `regelpakete/` und `schema/` | laut (`checkNotNull`) |
| R2 | `AuditChainVerification.kt:23`; `Referenzschema.kt:51`, `:52`, `:57`, `:68`, `:69`, `:75`, `:81` | `DriverManager.getConnection` | laut |

Die Referenzanwendung gibt ihren `ClassLoader` an die Persistenz (`BlfModelComposition.kt:98`, `:188`;
`Referenzschema.kt:21`, `:25`, `:31`; `Basiskomposition.kt:282`) und führt zwei eigene Provider
(`ReferenceIdentityTypes`, `NeutralTypes`), die sie direkt übergibt, nicht über den `ServiceLoader`; ihre Typklassen
liest dieselbe Registratur. `DateiSecretProvider.kt:110` und `AuditOperatorKeyFile.kt:80` holen eine `KeyFactory`
mit Namen aus der Datei; es gilt die Annahme von S6, ein fehlender Dienst endet dort aber laut.

## Bibliotheken

| Bibliothek | Version | `META-INF/native-image` im Jar | Bedarf aus diesem Bestand |
|---|---|---|---|
| PostgreSQL-Treiber | 42.7.7 | nein; das Jar trägt allein `META-INF/services/java.sql.Driver` und Lizenzen | S1, L9, L14, L15; was der Treiber selbst braucht, liegt nicht im Jar |
| SnakeYAML Engine | 2.10 | nein | keiner: `SchemaYamlReader` nutzt nur `Load` und den Ereignis-Parser, keine Abbildung auf Klassen |
| Kotlin-Standardbibliothek | 2.4.21 | nein | keiner ohne `kotlin-reflect` |

Ob für den Treiber Metadaten in einem externen Verzeichnis gepflegt werden (etwa im Reachability-Metadata-Repository
von GraalVM), ist ohne Netz nicht prüfbar und hier nicht festgestellt. `kotlin-reflect` 1.6.10 steht allein in
`gradle/verification-metadata.xml` als Abhängigkeit des Builds, nicht in einem Hauptquellsatz.

## Was die Messung nicht sagt

- Kein Lauf in einem nativen Image: Ob L1 bis L17 ohne Angaben scheitern und S6, A1 bis A4 so auftreten, zeigt erst
  ein Bau mit GraalVM. Die Annahmen oben sind die Stellen, die ein solcher Lauf zuerst prüft.
- Die sieben Projekte ohne Quellen (Messaging, Temporal, OpenTelemetry, OIDC, Spring Boot, Micronaut) und ihre
  Fremdbibliotheken sind nicht gemessen; ihr Bedarf entsteht mit ihrem Code.
- Die Typklassen einer Anwendung sind nicht Teil des Bestands; sie laufen durch dieselbe Registratur und haben
  denselben Bedarf wie die fünf IAM-Typen.
- Die Basiskomposition registriert ihre Typen direkt (`TypeRegistry.register`), nicht über den `ServiceLoader`, den
  die Spezifikation für die Initialisierung festlegt (SPEC-253 Nr. 4). Den Dienstweg (A4) prüft ein Lauf der
  Basiskomposition deshalb nicht; die Abweichung gehört zum Gebiet der Typdeklaration und ist hier nur genannt.
