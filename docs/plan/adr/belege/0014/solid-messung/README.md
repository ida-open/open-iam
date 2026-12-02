# Messung: Welche Detekt-Regeln trennen SOLID-Anzeichen am Bestand?

Stand: 2026-12-02. Faktenlage für den Architect und den Menschen. Hier wird nichts entschieden und kein Gate
geändert. Beleg zu [ADR-0014](../../../0014-solid-und-architecture-fitness-functions.md) nach
[MR-001](../../../../../../harness/conventions/MR-001-belege-der-adrs.md), Auftrag
[slice-099](../../../../planning/in-progress/slice-099-solid-regelsatz-messung.md), Bezug
[LH-FA-20](../../../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) und
[LH-QA-19](../../../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).

**Eine Metrik bleibt ein Indikator, kein Beweis**
([ADR-0014](../../../0014-solid-und-architecture-fitness-functions.md)).
Ein Wert über der Schwelle sagt „hier lohnt ein Blick“, nicht „hier ist SOLID verletzt“; ein Wert darunter belegt
nichts.

## 1. Methode

- **Prüfmenge:** wie `make solid-check`: 86 Kotlin-, 0 Java-Dateien (14 091 Zeilen), Haupt- und Testquellen
  gleichermaßen. Als *Testquelle* zählt hier ein Pfad mit `/src/test/`, `/src/durchstich/`, `/testing/` oder ein Name
  auf
  `Test.kt` bzw. `TestBase` (26 Dateien nach dem Pfad `/src/test/`, dazu die Durchstich-Tests).
- **Werkzeug:** Detekt 2.0.0-alpha.6 aus dem Prüfer des Repos (`tools/repo/solid/pruefer`), Konfiguration in einer Kopie
  außerhalb des Repos; `tools/repo/gradle.sh solid` unverändert mit eigenem Konfigurationspfad, für die Laufzeit der
  Detekt-CLI mit dem Klassenpfad des Prüfers direkt. Rohdaten und Konfigurationen liegen neben diesem Bericht.
- **Messkonfiguration:** alle Kandidaten aktiv, Schwellen so niedrig, dass jede Funktion einen Wert trägt
  (`konfig-messung-niedrige-schwellen.yml`, erzeugt mit `mkconfig.py.txt`); die Befundzahl je Schwelle folgt daraus
  (Regel meldet bei Wert **über** der Schwelle: 6 Befunde bei `CyclomaticComplexMethod` 15 stimmen mit dem Gate
  überein).
  Die eingebauten Pfad-Ausschlüsse der Detekt-Standardkonfiguration (Tests) sind in der Messkonfiguration entfernt,
  denn das Gate lehnt `excludes` ab; die Reihe „tdswire-Linie“ (§4) lässt sie stehen und sagt es.
- **Typauflösung:** Das Gate fährt Detekt im Modus `light`. Etliche Kandidaten brauchen Typauflösung (`--analysis-mode
  full`
  mit `--classpath`) und liefern im Gate nichts, darunter `LongParameterList`, `UnsafeCast`, `CanBeNonNullable`,
  `ForbiddenMethodCall`, `NestedScopeFunctions`, `ElseCaseInsteadOfExhaustiveWhen`. Gemessen wurden sie mit den
  übersetzten Klassen des Repos und einem Teil der Bibliotheken; fehlende Typen drücken Zählungen eher nach unten.
- **Laufzeit:** Wandzeit des **Detekt-Laufs allein** (JVM-Start und Kotlin-Parser eingeschlossen), Median von drei
  bzw. fünf Läufen, warm, `light`; getrennt davon der Lauf des ganzen Gates. Grundlast ohne aktive Regel: **2,85 s**.
  Jede einzelne Regel kostet in `light` 0 bis 0,3 s darüber (`zeiten-je-regel.txt`, Streuung ±0,15 s: nicht trennbar).
  Gesamt-Gate: `make solid-check` 9,7 bis 10,0 s warm (zwei Läufe), davon der Gradle-Lauf des Prüfers (`gradle.sh
  solid`)
  8,0 s, davon Detekt etwa 3,2 s; der Rest ist Gradle-Start, Konsist und Projektaufbau.
- **Ausnahmen** zählt das Gate je Paar (Regel, Datei)
  ([SPEC-080](../../../../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)); „neue Ausnahmen“ heißt
  hier neue Paare, die nicht schon eine der sieben
  bestehenden decken.

## 2. Tabelle: Buchstabe, Regel, Befunde, Schwelle, Urteil

„Befunde“ am Bestand bei der Schwelle des Gates bzw. Detekt-Standard; „≤5“ ist die Schwelle, bei der die Regel höchstens
fünf Befunde im Bestand hat (Bestand heute: 8 Befunde in 7 Funktionen, sieben Ausnahmen). Zeit ist der Zuschlag zur
Grundlast. „typ“ = nur mit Typauflösung.

| Bst. | Regel | Befunde | Schwelle ≤5 (Befunde) | Zeit | Urteil |
|---|---|---|---|---|---|
| S | `CyclomaticComplexMethod` | 6 bei 15 (Gate); 9 bei 14; 31 bei 10 | 16 (5) | +0,0 s | trennscharf; im Gate |
| S | `CognitiveComplexMethod` | 10 bei 15; 4 bei 19; 21 bei 10 | 19 (4) | +0,1 s | trennscharf, aber dieselben vier Dateien wie die zyklomatische |
| S | `LongMethod` | 2 bei 60 (Gate); 4 bei 50; 11 bei 40 | 47 (5) | +0,2 s | trennscharf; im Gate |
| S | `LargeClass` | 0 bei 600 (Gate); 3 bei 300; 16 bei 200 | 300 (3) | +0,2 s | rauschig unter 600: zwei der drei sind Testklassen |
| S | `NestedBlockDepth` | 0 bei 4; 3 bei 3; 33 bei 2 | 3 (3) | +0,1 s | trennscharf, eine Datei neu |
| S | `ComplexCondition` | 1 bei 3; 11 bei 2 | 3 (1) | +0,1 s | trennscharf, aber nur eine Stelle |
| S | `TooManyFunctions` je Klasse | 13 über 11; 7 über 20; 2 über 26 | 25 (4) | +0,1 s | rauschig: Treffer sind Testklassen mit vielen `@Test` |
| S | `TooManyFunctions` je Objekt | 4 über 11; 1 über 15 | 11 (4) | +0,1 s | trennscharf, vier Stellen (`RulePackageReader` 18) |
| S/D | `LongParameterList` (typ) | Konstruktor 5 über 9, 6 über 8; Funktion 3 über 6 | 9 / 6 | +17,5 s | trennscharf, aber nur mit Typauflösung |
| S | `ReturnCount` | 17 bei 2; 6 bei 3; 3 bei 4 | 4 (3) | +0,1 s | rauschig bei 2 (Wächter-Returns), Stil |
| S | `ThrowsCount` | 23 bei 2; 12 bei 3; 8 bei 4 | >4 | +0,0 s | rauschig, Stil |
| – | `StringLiteralDuplication` | 170 bei 2; 36 bei 5 | >5 | +0,2 s | nutzlos für SOLID (DRY, nicht SRP) |
| – | `MethodOverloading`, `LabeledExpression`, `DestructuringDeclarationWithTooManyEntries` | 0 bei Standard; 11/22/62 bei 1 | – | +0,0 s | nutzlos: kein Prinzip, im Bestand 0 |
| – | `NamedArguments` (typ), `MaxChainedCallsOnSameLine` (typ), `NestedScopeFunctions` (typ) | 1623 / 963 / 141 | – | – | nutzlos: Stil |
| – | `ClassOrdering`, `DataClassContainsFunctions`, `UseIfInsteadOfWhen` | 29 / 8 / 3 | – | +0,1 s | nutzlos: Stil |
| I | `TooManyFunctions` je Interface | 0 bei 11 (Gate); 2 bei 3; 6 bei 2 | 3 (2) | +0,0 s | rauschig unter 11: beide Funde sind kohärente Ports |
| I | `ComplexInterface` | 0 bei 10; 0 bei 6; 2 bei 4; 13 bei 1 | 4 (2) | +0,0 s | wie oben; zählt Funktionen und Eigenschaften |
| O | `ElseCaseInsteadOfExhaustiveWhen` (typ) | 3 | 3 | – | rauschig: `else -> Unit` über Enum-Zustände |
| O | `InstanceOfCheckForException` (typ) | 2 | 2 | – | rauschig: `is` in `catch`, Formel des Bestands |
| L | `NotImplementedDeclaration` | 0 | – | +0,1 s | Wächter ohne Fund; kostenlos |
| L | `UnsafeCast` (typ), `EqualsWithHashCodeExist` | 0 / 0 | – | +0,0 s | Wächter ohne Fund |
| L | `CastToNullableType` (typ) | 8 | – | – | rauschig |
| D | `LateinitUsage`, `UtilityClassWithPublicConstructor` | 0 / 0 | – | +0,0 s | Wächter ohne Fund |
| D | `AbstractClassCanBeInterface`, `CanBeNonNullable` (typ) | 0 / 0 | – | – | Wächter ohne Fund |
| D | `UnsafeCallOnNullableType` (typ) | 67 | – | – | rauschig; überwiegend Tests (`!!`), kein Prinzip |
| D | `ForbiddenImport` mit `includes` | 21 in der Probe, 5 echte | – | +0,0 s | siehe §5: a-check trägt es schon |
| – | `SwallowedException`, `TooGenericExceptionCaught` | 24 / 17 | – | +0,1 s | nutzlos für SOLID (Fehlerbehandlung) |
| – | `ForbiddenComment`, `OptionalAbstractKeyword`, `LoopWithTooManyJumpStatements`, `RethrowCaughtException`, `ExceptionRaisedInUnexpectedLocation`, `TooGenericExceptionThrown`, `ExpressionBodySyntax`, `ThrowingExceptionsWithoutMessageOrCause` | je 0 | – | +0,0 s | ohne Fund, ohne Prinzip: streichen |

Nicht in der Tabelle: `UseDataClass` (typ, 14), `ReplaceSafeCallChainWithRun` (typ, 10),
`AbstractClassCanBeConcreteClass` (typ, 1), `UnnecessaryAbstractClass` (heißt in dieser Version
`AbstractClassCanBeConcreteClass` bzw. `AbstractClassCanBeInterface`; die Detekt-Regel mit dem alten Namen gibt es
nicht).
Eine Regelgruppe „design“ gibt es in 2.0.0-alpha.6 nicht; die Regeln stehen in `style`, `complexity` und
`potential-bugs`.

## 3. Qualität: gelesene Fundstellen

Gelesen wurde je Regel an mindestens drei Stellen, ob der Fund ein echter Hinweis auf einen S- oder I-Verstoß ist.

- **`CyclomaticComplexMethod`/`CognitiveComplexMethod`/`LongMethod`:**
  `RuleChecker.typeOf` (28/28): eine `when`-Kette über Operator-Namen, in der jede Operatorart einen Zweig trägt und
  dieselbe Funktion Lesemenge sammelt und Typen prüft — **echter Hinweis**, S und O (ein neuer Operator ändert die
  Funktion). `OrderProcessor.Attempt.run` (24/24, 44 Zeilen): liest, entscheidet das Ziel in sechs Fällen, ruft den
  Konnektor, bildet vier Ausgänge ab — **echter Hinweis** auf S. `JsonReader.number` (22/26): die Zahlengrammatik von
  JSON als Folge von `if` — **harmlos**, die Grammatik ist selbst verzweigt; ein Umbau machte sie nicht besser.
- **`LargeClass` 300:** `ProvisioningTest`, `NeuberechnungTest` (Testklassen, je viele Fälle) und `Steuerung`
  (Messwerkzeug unter `referenzanwendung/src/messung`) — **kein SOLID-Hinweis** im Produktcode; die Regel kann Tests
  nicht
  ausnehmen, weil das Gate `excludes` ablehnt.
- **`TooManyFunctions` je Interface 3:** `RecordStore` (`get`, `insert`, `update`, zweimal `find`) und
  `RecalculationStore` (`find`, `findByCause`, `insert`, `update`, `due`): je ein Datensatz-Port mit zusammengehörigen
  Operationen und derselben Mandanten-Konvention — **kein ISP-Verstoß**, sondern Rauschen; die Schwelle 11 des Gates ist
  nicht zu lasch gewählt, der Bestand hat keine breite Schnittstelle (größte: 5).
- **`LongParameterList` (Konstruktor):** `RecalculationRunner` (12 Parameter: sieben Mitspieler, fünf Einstellwerte),
  `ProcessKernel` (11), `ObjectComponent` (12), `RulePackageCatalog` (10) — **echter Hinweis** auf eine Klasse mit
  vielen
  Aufgaben und auf fehlende Parameterobjekte; etwa die Hälfte der Parameter sind Einstellwerte mit Vorgabe.
- **`NestedBlockDepth` 3:** `RuleChecker.typeOf` (dieselbe Funktion wie oben), `Pruefung.kette` und
  `Steuerung.gegenprobe` (Messwerkzeug) — ein Fund neu, zwei redundant bzw. nicht im Produktcode.
- **`ElseCaseInsteadOfExhaustiveWhen`:** `KeycloakTarget.differences` (`when (obj.state)` mit `else -> Unit` über den
  Zuständen `ACTIVE`/`DISABLED`) und zwei in `Doubles.kt` (Test) — **kein OCP-Hinweis**, der Rest ist bewusst ignoriert.
- **`InstanceOfCheckForException`:** `ProcessKernel:238` und `RecalculationRunner:154`: `failure is TransactionFailed &&
  failure.kind == …` in einem `catch (RuntimeException)` — ein Muster, kein Verstoß.

## 4. tdswire-Linie (Alternative E): Standardkonfiguration ohne Senkung

Reihe „Standard plus drei Stellvertreter“: `--build-upon-default-config`, nichts abgeschaltet, keine laxere Schwelle,
kein Pfad-Ausschluss von uns, keine Baseline; dazu aktiv `CognitiveComplexMethod`, `ComplexInterface`,
`NotImplementedDeclaration` (`konfig-tdswire-linie.yml`; die vier Schwellen des Gates entsprechen den Standardwerten
bis auf `CyclomaticComplexMethod` 14 statt 15). ktlint ist nicht Teil der Reihe (§7).
`konfig-tdswire-linie.yml` ist eine Nachbildung nach der Beschreibung der Referenz (Standardkonfiguration ohne
Senkung plus die drei Regeln), keine Kopie der Datei der Referenz; deren ForbiddenImport- und ktlint-Teile fehlen.

| Messung | Befunde | Haupt | Test | Paare (Regel, Datei) = Ausnahmen | Wandzeit Detekt |
|---|---|---|---|---|---|
| leicht (wie das Gate, `light`) | 1113 | 660 | 453 | 164 | 4,6 s (Median von 3) |
| mit Typauflösung (`full`) | 1168 | 692 | 476 | 200 | 22,9 s; davon 17,5 s Grundlast der Analyse |

Dazu kommt für die Typauflösung das Übersetzen: 38 s für `classes testClasses` (offline, ohne Tests). Ein Gradle-Task
`detektMain`/`detektTest` gibt es in diesem Repo nicht (der Prüfer ruft die CLI); die Laufzeit steht darum als
CLI-Lauf, getrennt von Gradle-Start (etwa 4,8 s im Gate) und Kompilierung.

Befunde je Regel (leicht), Haupt/Test: `MaxLineLength` 394/358 (zusammen 752, Grenze 120), `MagicNumber` 170/42 (212),
`FunctionNaming` 0/39, `SwallowedException` 24/0, `ThrowsCount` 23/0, `ReturnCount` 9/8, `TooGenericExceptionCaught`
12/1, `TooManyFunctions` 6/5, `CognitiveComplexMethod` 10/0, `CyclomaticComplexMethod` 9/0, `LongMethod` 2/0,
`ComplexCondition` 1/0, `ComplexInterface` 0, `NotImplementedDeclaration` 0. Mit Typauflösung kommen 55 hinzu:
`LongParameterList` 16, `UnsafeCallOnNullableType` 15, `UseOrEmpty` 5, `UnnecessaryNotNullOperator` 4,
`SpreadOperator` 3, `ImplicitDefaultLocale` 3 und fünf weitere Regeln mit höchstens 2.

- **Die Standardkonfiguration bringt eigene Pfad-Ausschlüsse mit:** 16 Regeln tragen `excludes` auf Testpfade (darunter
  `MagicNumber`, `TooManyFunctions`, `TooGenericExceptionCaught`, `UnsafeCallOnNullableType`, `LateinitUsage`). Die
  Prüfung des Gates liest nur `tools/repo/solid/detekt.yml` und sähe sie nicht; die Testzahlen oben sind deshalb eine
  Untergrenze (ohne Ausschluss wären es mehr: `MagicNumber`, `TooManyFunctions` und `TooGenericExceptionCaught` zählten
  dann auch in Tests).
- **Von den 1113 Befunden sind etwa 1000 keine SOLID-Anzeichen** (Zeilenlänge, Magic Number, Benennung,
  Fehlerbehandlung). SOLID-nah sind 33: `CognitiveComplexMethod` 10, `CyclomaticComplexMethod` 9, `LongMethod` 2,
  `ComplexCondition` 1, `TooManyFunctions` 11.
- **Wandzeit:** `light` bleibt mit 4,6 s Detekt allein (Gradle-Lauf etwa 9,4 s statt 8,0 s: +1,4 s);
  mit Typauflösung wären es 22,9 s allein — die Grenze von 10 s für das ganze Gate wäre um mehr als das Doppelte
  überschritten, ohne Kompilierung.
- **Ausnahmen:** 164 Paare im Modus `light`, 200 mit Typauflösung, gegenüber 7 heute; jede braucht Begründung, Frist und
  Genehmigung ([SPEC-080](../../../../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)). Die Zahl
  nähme
  zu, wenn Tests nicht ausgenommen werden dürfen (`excludes` ist im Gate unzulässig).

## 5. D, L und O: was Detekt nicht kann, was Konsist und a-check tragen

**Grenze von Detekt.** Detekt sieht eine Datei (Syntaxbaum, mit Typauflösung auch Typen), keinen Modulgraph und keine
Schichtzugehörigkeit. D (Abhängigkeitsrichtung), L (Verhalten einer Unterklasse gegenüber der Oberklasse) und O
(Erweiterbarkeit ohne Änderung) lassen sich nur an Indizien erkennen: Importe, `else`-Zweige, `is`-Ketten.

| Prinzip | Was Detekt anbietet | Befund am Bestand | Wer es besser trägt |
|---|---|---|---|
| D | `ForbiddenImport`, `ForbiddenMethodCall` (typ), `LateinitUsage` | `ForbiddenImport` mit `includes` je Schicht: 21 Funde, davon 16 JUnit in Tests, 5 echt (`java.security.MessageDigest`, `java.nio.ByteBuffer`, zweimal `java.nio.charset`, `java.io.DataInputStream` in `blf-model`) | a-check: `layers`/`edges`, `tech` und `constructs` in `.a-check.yml` prüfen Importe und ausgeschriebene Namen je Zone; Detekt braucht dafür `includes`, das das Gate ablehnt |
| L | `NotImplementedDeclaration`, `UnsafeCast` (typ), `EqualsWithHashCodeExist` | 0 / 0 / 0; `override fun … = error(…)` kommt nur in Testdoubles vor | Konsist (`override` ohne Rumpf, Rückgabe `Nothing` in `override`) |
| O | `ElseCaseInsteadOfExhaustiveWhen` (typ), `InstanceOfCheckForException` (typ) | 3 und 2, alle harmlos (§3) | Konsist (`when` über `sealed` mit `else`); mit Typen genauer |

**Grenze von `ForbiddenImport`:** Ein voll qualifizierter Name im Code umgeht es (`java.sql.Connection` ohne `import`);
a-check prüft ausgeschriebene Namen ausdrücklich mit (`constructs`). **Grenze von `ForbiddenMethodCall` und der
Typauflösung:** `--analysis-mode full` mit Klassenpfad; im Gate hieße das Übersetzen vor dem Prüfen (38 s) und 17,5 s
Analyse-Grundlast. Für den Architect: [ADR-0069](../../../0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](../../../0074-was-architecture-check-von-a-check-uebernimmt.md) legen Architektur allein in a-check; ein
zweiter Träger für Schicht-Importe in Detekt wäre eine zweite Quelle derselben Aussage.

**Konsist-Messung (billig, im Scratchpad):** Der Prüfstein `Messung.java.txt` (läuft im Prüfer, derselbe Klassenpfad wie
`Suppression`; Ergebnis `konsist-messung.txt`) zählt syntaktisch:

- **Konstruktor-Abhängigkeiten (SRP-Indikator):** Dienstklassen mit mindestens 10 Parametern: `ObjectComponent` 12,
  `RecalculationRunner` 12, `ProcessKernel` 11, `RulePackageCatalog` 10 (`Basiskomposition` 11 ist die Komposition und
  gehört dorthin). Datenklassen (`ProvisioningOrder` 22, `ProcessInstance` 14, `RecalculationJob` 13) zählt Detekt
  mit `ignoreDataClasses` nicht, Konsist müsste sie ausnehmen. Ohne Typauflösung, in einer Datei-Liste, im Zeitrahmen
  des Prüfers.
- **Konkrete Klasse als Konstruktor-Abhängigkeit (DIP-Indikator):** 13 Treffer in `src/main`
  (`konsist-messung.txt`, Zeilen `KONKRET`), davon fünf echt in vier Dienstklassen: `RecalculationRunner` →
  `RuleStands` und `ObjectComponent`, `ObjectComponent` → `RecalculationScheduler`, `ProcessStepEvaluation` und
  `RecalculationScheduler` → `RuleStands`. Die übrigen acht sind Fehltreffer aus drei Wertklassen: `CauseSet` (sechs
  Mal, in `OutboxEntry`, `RecalculationJob`, `TriggerEvent`, `ProcessCommandContext`, `Writer`, `ProcessInstance`),
  `BlfException` (`AuditedRejection`) und `Failed` (`GrantPlan`). Die Regel braucht eine Wertklassen-Erkennung oder
  eine Zulassungsliste.
- **Ports mit mehr als n Funktionen:** 6 Interfaces haben 3 oder mehr, 2 haben 5 (`RecordStore`, `RecalculationStore`);
  dieselbe Aussage wie `TooManyFunctions`, kein Gewinn gegenüber Detekt.
- **Klasse implementiert ein Interface und importiert fremde Schichten:** nicht gemessen; benannt: Konsist kennt Importe
  und Supertypen je Klasse, a-check kennt die Schichten und prüft die Importe je Zone — die Kante „Schicht A importiert
  Schicht B“ ist in a-check schon ausgedrückt (`edges`).
- **Technik-Importe in Kern, Domäne und Anwendung:** 0 Treffer (`java.sql`, `javax`, `org.postgresql`, `java.net`,
  `org.slf4j`, `com.fasterxml`, `io.ktor`) per Textsuche; der Bestand ist hier sauber, die Regel hielte ihn.

## 6. Empfehlung

**Regelsatz (neun Regeln, `konfig-empfehlung.yml`, `light`):** die vier des Gates unverändert
(`CyclomaticComplexMethod` 15, `LongMethod` 60, `LargeClass` 600, `TooManyFunctions` je Interface 11) und fünf neue:
`CognitiveComplexMethod` 19, `NestedBlockDepth` 3, `ComplexCondition` 3, `ComplexInterface` 6 (0 Befunde),
`NotImplementedDeclaration` (0 Befunde).

| Messung | Befunde | Paare | neue Ausnahmen | Detekt allein | `gradle.sh solid` |
|---|---|---|---|---|---|
| heute (vier Regeln) | 8 | 7 | – | 3,2 s | 8,0 s |
| Empfehlung (neun Regeln) | 16 | 15 | 8 | 3,3 s | 8,2 bis 8,4 s |

Die acht neuen Ausnahmen: `CognitiveComplexMethod` in vier Dateien (`RuleChecker`, `JsonReader`, `OrderProcessor`,
`Steuerung` — dieselben Funktionen, die schon `CyclomaticComplexMethod` trifft), `NestedBlockDepth` in drei
(`RuleChecker`, `Pruefung`, `Steuerung`), `ComplexCondition` in einer (`PackageJson`). Sechs davon liegen in Dateien,
die
heute schon eine Ausnahme tragen. Die Gate-Laufzeit wächst um etwa 0,2 s; `make solid-check` bleibt bei 9,7 bis 10,0 s,
das heißt **am Rand der Grenze von 10 s**
([slice-005](../../../../planning/done/wave-001-geruest-und-gates/slice-005-solid-check.md) §6) — das
Gate hat heute schon keinen Spielraum, und jede Regel mit Typauflösung (+17,5 s Grundlast) liegt außerhalb.

*Was bewusst fehlt:* `LargeClass` unter 600 und `TooManyFunctions` unter 11 (rauschig, §3); `LongParameterList`
(trennscharf, aber nur mit Typauflösung) — der Konstruktor-Zähler von Konsist liefert dieselbe Aussage ohne
Übersetzen und ohne Grundlast; alle Stil- und Fehlerbehandlungs-Regeln.

**Zielwert je Buchstabe** (was der Bestand im Zielzustand trüge; nicht die Schwelle des Gates):

| Bst. | Zielwert | Bestand heute |
|---|---|---|
| S | zyklomatisch ≤ 10, `LongMethod` ≤ 40, Konstruktor ≤ 8 Parameter | 31 über 10; 11 über 40; 5 Konstruktoren über 9 |
| O | kein `when` über `sealed` mit `else` in Produktcode | 3 mit `else` (Typauflösung), alle harmlos |
| L | keine `override` mit `error(…)`/`TODO()` in Produktcode, `NotImplementedDeclaration` 0 | 0 |
| I | Schnittstelle ≤ 8 Funktionen | größte hat 5 (0 über 8) |
| D | 0 Technik-Importe im Kern; 0 konkrete Dienstklassen als Konstruktor-Abhängigkeit | 0 und 5 (Konsist, dazu acht Fehltreffer aus drei Wertklassen) |

**Reihenfolge nach Kosten:** (1) die fünf neuen Detekt-Regeln, Kosten 8 Ausnahmen und 0,2 s; (2) ein Konsist-Stein für
Konstruktor-Abhängigkeiten, gleiche Laufzeitklasse wie die Unterdrückungsprüfung; (3) für D nichts in Detekt,
sondern in a-check.

## 7. Grenzen der Messung

- **Eine Metrik bleibt ein Indikator.** Ein Wert unter der Schwelle sagt nichts über Kohäsion; ein Fund ist ein Grund
  zum
  Lesen. Die Urteile gelten für diesen Bestand (86 Dateien) und sind keine Eigenschaft der Regel.
- **Typauflösung unvollständig:** Klassenpfad aus den Klassenverzeichnissen des Repos und einigen Bibliotheken; fehlende
  Typen lassen Funde ausfallen.
- **ktlint nicht gemessen:** Das Plugin `detekt-rules-ktlint-wrapper` und `ktlint` liegen weder im Gradle-Cache noch in
  `tools/repo/solid/pruefer/gradle/verification-metadata.xml`; ohne Netz (`make build-fetch`) und einen neuen Pin
  ([ADR-0063](../../../0063-gepinnte-werkzeuge-und-testumgebungen.md)) ist es nicht zu fahren. Das ist eine
  Randbemerkung, kein SOLID-Buchstabe (reine Format- und Stilregeln, nach tdswire etwa 90 Regeln); eine Zeile in der
  Tabelle mit Zahl und Zeit **fehlt**, bis ein Pin da ist. Offen für den Architect: ob die Messung nachgeholt wird.
- **Haupt/Test:** nach Pfad und Namen, nicht nach Gradle-Quellsatz.
- **Laufzeiten** sind Wandzeiten auf dem Rechner dieses Laufs; die Streuung beträgt ±0,15 s, ein Zuschlag je Regel unter
  0,3 s ist darum nicht belegt.
- **Nicht gebaut:** Kein Wert wurde in `tools/repo/solid/`, `repo.mk`, `spec/` oder `.d-check.yml` übernommen.

## 8. Rohdaten

| Datei | Inhalt |
|---|---|
| `befunde-gate-ist.txt`, `befunde-empfehlung.txt` | Befunde `pfad:zeile:regel`: Gate heute (8), Empfehlung (16) |
| `befunde-tdswire-linie-leicht.txt`, `befunde-tdswire-linie-typaufloesung.txt` | Reihe §4 (1113 bzw. 1168) |
| `befunde-typaufloesung-ohne-massenregeln.txt` | Regeln mit Typauflösung ohne `NamedArguments`, `MaxChainedCallsOnSameLine`, `LongParameterList`, `NestedScopeFunctions` |
| `werte-komplexitaet.txt`, `werte-toomanyfunctions.txt`, `werte-longparameterlist.txt` | Wert je Fund (zyklomatisch/kognitiv über 10, Zeilen über 30, Funktionen ab 5, Parameter ab 5) |
| `befunde-forbiddenimport-probe.txt`, `konfig-forbiddenimport-probe.yml` | Probe zu `ForbiddenImport` |
| `konsist-messung.txt`, `Messung.java.txt` | Konsist-Prüfstein und Ausgabe |
| `zeiten-je-regel.txt` | `Regel\|Wandzeit in s (Median von 3)\|Befunde` |
| `konfig-*.yml`, `mkconfig.py.txt` | Konfigurationen der Läufe und der Erzeuger der Messkonfiguration |
