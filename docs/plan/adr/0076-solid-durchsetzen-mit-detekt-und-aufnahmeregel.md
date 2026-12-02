# ADR-0076: SOLID durchsetzen: Träger je Prinzip und Aufnahmeregel für weitere Detekt-Regeln

**Status:** Proposed

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect)

**Bezug:**
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-179`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-180`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten),
[`LH-FA-20.a`](../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) verlangt durchsetzbare
SOLID-Regeln mit versionierten Schwellwerten und befristeten Ausnahmen;
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) legt die Träger fest.
`make solid-check` fährt heute Detekt mit vier Regeln (`CyclomaticComplexMethod` 15, `LongMethod` 60, `LargeClass`
600, `TooManyFunctions` je Interface 11; Anfangswerte
[`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) und Konsist mit `SOLID-SUP-01`. Die Prüfung der
Konfiguration in `tools/repo/solid-check.sh` verlangt genau diese vier Regeln mit `active: true` und weist jede andere
Regel als Exit 2 ab; `TooManyFunctions` zählt je Klasse, Objekt, Datei und Enum nichts
([Sensor](../../../harness/sensors/solid-check.md)).
Der Auftrag des Operators lautet: SOLID durchsetzen; Detekt kann mehr.

Der gepinnte Detekt (`2.0.0-alpha.6`, `gradle/libs.versions.toml`) führt in den Regelsätzen `complexity`, `style`,
`exceptions` und `naming` mehr Regeln, als das Gate fährt; die Namen und Gruppen der Kandidaten dieser ADR stehen in den
gepinnten Jars (`detekt-rules-complexity`, `detekt-rules-exceptions`, `detekt-rules-style`; die
[Proben](belege/0076/README.md) nennen die Klasse je Regel). Welche Regel am Bestand trennscharf ist, sagt eine Messung
mit dem gepinnten Detekt: der [Messbericht](belege/0014/solid-messung/README.md) samt Rohdaten daneben (86
Kotlin-Dateien) und die Proben zu den Fundstellen, die diese ADR gelesen hat. Sie füllen die Tabelle in
Nr. 3; die Schwellen stammen aus ihnen, die Ausgänge aus der Aufnahmeregel in Nr. 2. Eine Metrik bleibt ein Indikator:
Ein Fund heißt „hier lohnt ein Blick“, nicht „hier ist SOLID verletzt“. **Die Entscheidungen, die ein Mensch trifft,
trifft diese ADR nicht:** Sie stehen in Nr. 5 und gelten mit der Annahme durch den Operator. Bis dahin bleibt sie
`Proposed`.

Vorgaben des Operators wie in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md): ein Gate ausreichend statt perfekt, die einfachste
Form, ein Framework statt 80 % der Zeit mit Gates; Lücken stehen als akzeptiertes Negativ da, nicht als
Gate-Versprechen. Ein Gate, das „SOLID“ heißt, aber Größe und Verschachtelung prüft, behauptet mehr, als es hält;
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) hält fest, dass Größen- und Komplexitätsgrenzen
Indikatoren sind und die fachliche Entscheidung im Review fällt.

**Abhängigkeiten.** Die Zeile D in Nr. 1 nennt als Träger [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)
und trägt ohne [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md), das die Prüfform schärft; die
Beispiel-Pflicht, auf die Nr. 4 verweist, stammt aus
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md). Beide sind `Proposed`; die Annahme dieser
ADR vor ihnen ändert keine Aussage der Tabelle.

Die Kosten tragen drei Größen: Detekt läuft in einem Durchgang über die Prüfmenge (allein 2,85 s Grundlast, jede Regel
darüber unter 0,3 s, nicht von der Streuung zu trennen); `make solid-check` läuft über die Projektquellen nie
gestempelt und liegt warm je nach Rechner bei 7,0 bis 10,0 s (Messbericht 9,7 bis 10,0 s, Gradle-Lauf des Prüfers
8,0 s, Rechner und Kernzahl nicht genannt; sieben Läufe der Nachschau 7,0 s und fünf Läufe dieser ADR 8,3 s Median, je
acht Kerne, [Läufe](belege/0076/laufzeit.txt)), also bis an die Grenze von 10 s, die für das Gate auf dem Rechner des
Bauenden gilt (Nr. 2, Bedingung 5); der Fixture-Satz
`fixtures-solid-check` liest allein den Prüfer (`detekt.yml`, `pruefer/`, Fixtures, Skripte) und fährt nach
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) nur bei dessen Änderung.

## Entscheidung

Wir wählen **Option B: weitere Detekt-Regeln nach einer festen Aufnahmeregel, mit Schwellen aus der Messung am
Bestand, und die Träger-Tabelle als ehrliche Aussage, was `solid-check` hält und was nicht**. Kein neues Werkzeug und
kein neuer Pin; Detekt, Konsist und a-check laufen bereits. Von den Kandidaten der Messung besteht die Aufnahmeregel
eine Detekt-Regel (`NotImplementedDeclaration`) und ein Konsist-Stein (Konstruktor-Parameter); der Regelsatz wächst von
vier auf fünf Detekt-Regeln und den Stein. Die Standardkonfiguration ohne Senkung (Alternative E) ist keine Grundlage
dieser Stufe.

**1. Träger je Prinzip.** Die Spalte „Offen“ ist für O und L ein akzeptiertes Negativ (Nr. 4), für S, I und D
Review-Gegenstand.

| Prinzip | Träger heute und nach dieser ADR | Offen |
|---|---|---|
| S (SRP) | Detekt in `make solid-check`: Funktion (`CyclomaticComplexMethod`, `LongMethod`), Klasse (`LargeClass`); Konsist-Stein für Konstruktor-Parameter von Dienstklassen unter `blf/` und `iam/`; Designreview nach [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) | Ob eine Klasse einen Grund zur Änderung hat: fachlich, Review. Größe ist Indikator; Verschachtelung und zusammengesetzte Bedingungen (die Messung trug keine Regel, Nr. 3) und Parameterlisten von Funktionen (brauchen Typauflösung): Review; Konstruktoren unter `referenzanwendung/`: akzeptiertes Negativ, Nr. 4 |
| O (OCP) | Designreview nach [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record); in `make gates` kein Träger: der Prüffall `ARCH-NEG-07` ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) hat weder ein Beispiel noch eine Regel in `.a-check.yml`, [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) prüft den Connector-Fall nicht maschinell, und [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) nennt eine Entscheidung im Connector mit a-check nicht ausdrückbar | Erweiterung ohne Änderung und Kundenlogik im Connector: akzeptiertes Negativ, Nr. 4 |
| L (LSP) | Detekt `NotImplementedDeclaration` für `TODO()` und `NotImplementedError`; die Port-Contract-Fixtures (`SOLID-LSP-01`, [`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) kommen mit dem Bau von `make contract-test`: heute führt `make help` das Target nicht, und `blf/testing/blf-testing` trägt kein Fixture, das ein Adapter bestehen könnte | Verhalten außerhalb der Vertragsfälle und jede andere Form der Verweigerung (etwa `UnsupportedOperationException`): akzeptiertes Negativ, Nr. 4 |
| I (ISP) | Detekt `TooManyFunctions` je Interface (11); Review | Eigenschaften eines Ports (keine Regel trägt sie, Nr. 3) und ob ein Port use-case-orientiert geschnitten ist: Review |
| D (DIP) | `make architecture-check` mit a-check allein ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md); die Prüfform schärft [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md)): Allowlists der Build-Dateien, Importe, Textmuster je Schicht | Abhängigkeiten, die kein Import und kein Name im Quelltext zeigt (Bytecode, Reflexion); Kopplung innerhalb einer Schicht an eine konkrete Klasse (kein Träger, Nr. 3): Review |

ArchUnit und der Bytecode-Pfad aus [ADR-0014](0014-solid-und-architecture-fitness-functions.md) sind durch
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) abgelöst; die Zeile D nennt den Träger, der läuft. Die Zeile
L nennt `NotImplementedDeclaration` aus der Gruppe `exceptions` des Detekt-Satzes (nicht `style`).
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) führt für I eine Konsist-Zeile „öffentliche Ports sind
use-case-orientiert“; der Prüfer hat sie nie gebaut (der Sensor zählt `SOLID-ISP-01` mit `TooManyFunctions` je
Interface), und diese ADR baut sie nicht: Wie ein Port geschnitten ist, hängt am Use Case, den keine Quelltextregel
sieht; die Zeile I führt die Eigenschaft als Review.

**2. Aufnahmeregel.** Eine Detekt-Regel kommt in `detekt.yml`, wenn die Messung am Bestand mit dem gepinnten Detekt
alle fünf Bedingungen erfüllt:

1. *Buchstabe.* Die Regel trägt einen Buchstaben, den die Tabelle in Nr. 3 mit einem Satz begründet; eine Regel ohne
   Buchstaben bleibt aus, auch wenn sie billig ist.
2. *Keine Doppelung.* Sie trifft Stellen, die keine aufgenommene Regel schon trifft; eine Regel, die nur Fundstellen
   einer bestehenden wiederholt, bleibt aus.
3. *Trennschärfe.* Bei der gewählten Schwelle meldet sie am Bestand höchstens fünf Befunde. Die Schwelle ist die
   kleinste Zahl, die diese Grenze hält und keinen Fehlbefund (Bedingung 4) trägt; eine Regel ohne Schwelle, die mehr
   als fünf trifft, bleibt aus. Meldet sie bei der gewählten Schwelle keinen Befund, belegt der Bestand keine
   Trennschärfe, und sie kostet Konfiguration, Prüfung und Fixture: Sie kommt nur auf, wenn ihr Buchstabe sonst keinen
   Träger in `make gates` hat (Nr. 1). Unter mehreren solchen Regeln gewinnt die, die das Verhalten nennt, das der
   Buchstabe verbietet (die Verweigerung einer Operation des Ports), nicht ein Indiz; eine Regel mit Typauflösung
   scheidet nach Bedingung 5 aus.
4. *Echte Fundstellen.* Die Tabelle in Nr. 3 liest jeden Befund und nennt ihn *echt*, wenn die Fundstelle den Buchstaben
   zeigt (die Funktion oder Klasse trägt mehrere Aufgaben, die die Regel zählt), oder *Fehlbefund*, wenn der Wert aus
   der Form eines zusammenhängenden Gegenstands stammt (ein Prädikat, ein Parser, eine Abbildung, ein Rahmen aus
   Ressourcen- und Iterationsblöcken, private Hilfsfunktionen), aus Testcode oder aus einer Wertklasse. Das Messwerkzeug
   unter `referenzanwendung/` ist Quelltext der Prüfmenge wie jeder andere; „kein Produktcode“ ist kein Grund. Liegt der
   Fund in einer Funktion, die eine aufgenommene Regel schon trifft, ist er eine Doppelung (Bedingung 2). Eine Regel,
   die per Definition jedes Prädikat über der erlaubten Zahl an Teilen meldet (`ComplexCondition`), kann „ein Prädikat“
   nicht als Fehlbefund tragen, sonst hätte sie nie einen echten Befund; dort gilt der Fund als Fehlbefund, wenn die
   Teile eine einzige Prüfung bilden (die Präfixprüfung einer Byte-Order-Mark vergleicht drei Bytes nacheinander). Eine
   Regel mit einem Fehlbefund bekommt die nächsthöhere Schwelle, die ihn nicht mehr meldet, und prüft Bedingung 3 neu;
   sie bekommt keine Ausnahme dafür.
5. *Laufzeit.* Eine Regel erhöht die Wandzeit von `make solid-check` (warm, Median von fünf Läufen auf dem Rechner des
   Bauenden, der Kernzahl und Last nennt) um höchstens 0,3 s; der höchste Zuschlag je Regel am Bestand liegt bei 0,29 s
   (`zeiten-je-regel.txt` im Messbericht). Dazu gilt die Grenze des Gates von 10 s weiter, gemessen nach derselben
   Vorschrift; liegt das Gate mit der Regel darüber, entscheidet der Operator (Nr. 5, Punkt 5), nicht der Lauf. Die
   Wandzeit hängt am Rechner; die Werte, die dieser ADR vorliegen, stehen dort mit ihrem Rechner. Typauflösung liegt
   außerhalb.

Der Konsist-Stein ist keine Detekt-Regel und durchläuft dieselben Bedingungen: Er trägt S (1); keine aufgenommene Regel
zählt Konstruktor-Parameter, `LongParameterList` bleibt aus (2). Die Schwelle ist die kleinste, die höchstens fünf Funde
hält und keinen Fehlbefund trägt (3, 4): Bei „mehr als 8“ meldet er fünf, die vier Klassen mit 10 bis 12 Parametern und
`OutboxEntry` (9 Parameter; eine Zeile der Outbox, eine Wertklasse ohne `data` und damit ein Fehlbefund nach Bedingung
4), also gilt „mehr als 9“. Die Laufzeit (5) kennt erst der Bau; er misst den Zuschlag des Steins (Folgepflicht).

Befunde, die eine aufgenommene Regel am Bestand trotzdem trägt (höchstens fünf je Regel), deckt eine Ausnahme nach
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) mit Frist, Begründung und Genehmigung
des Operators; **wie viele Ausnahmen insgesamt tragbar sind, entscheidet der Operator** bei der Annahme dieser ADR (Nr.
5, Punkt 3), diese ADR setzt keine Zahl. Eine Regel, die die Bedingungen nicht erfüllt, steht in der Tabelle mit ihrem
Grund als „nicht aufgenommen“; eine Stufe „melden, nicht blockieren“ gibt es nicht, weil `solid-check` keine führt und
sie eine eigene Mechanik wäre. Eine spätere Anhebung einer aufgenommenen Schwelle ist eine Lockerung und braucht eine
ADR (`AGENTS.md` §3.6); die Schwellen der Tabelle sind vor der Annahme noch keine.

**3. Kandidaten und Ausgang.** Die Tabelle trägt die Messung des
[Berichts](belege/0014/solid-messung/README.md) (Detekt `2.0.0-alpha.6`, Modus `light`, Bestand: 8 Befunde der vier
Gate-Regeln, 7 Ausnahmen) und die [Proben](belege/0076/README.md), mit denen diese ADR die Fundstellen gelesen und
die Schwellen nachgemessen hat. Schwelle ist die kleinste, die höchstens fünf Befunde hält und keinen Fehlbefund trägt;
als Befund zählt ein Wert **über** der Schwelle. „Bedingung n“ nennt die Nummer aus Nr. 2, an der eine Regel
scheitert. Der Bericht empfiehlt neun Regeln (§6: die vier des Gates, `CognitiveComplexMethod`, `NestedBlockDepth`,
`ComplexCondition`, `ComplexInterface`, `NotImplementedDeclaration`); diese ADR nimmt davon eine auf und dazu den Stein,
weil die Aufnahmeregel, die der Bericht nicht kennt, die übrigen ausschließt. Das ist eine Abweichung vom Bericht, und
die Wahl dazwischen trifft der Operator (Nr. 5, Punkt 1).

| Regel (Satz) | Buchstabe und Grund | Schwelle | Befunde | Ausgang |
|---|---|---|---|---|
| `CyclomaticComplexMethod`, `LongMethod`, `LargeClass`, `TooManyFunctions` je Interface (`complexity`) | S, I: die vier Regeln des Gates | 15 / 60 / 600 / 11 | 6 / 2 / 0 / 0 | im Gate, unverändert ([`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis [`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) |
| `NotImplementedDeclaration` (`exceptions`) | L: ein Adapter, der eine Operation des Ports mit `TODO()` oder `NotImplementedError` verweigert, ist nicht tauschbar | keine | 0 | **aufgenommen**, Bedingung 3: ohne Fund, aber L hat in `make gates` sonst keinen Träger (`contract-test` führt `make help` nicht, ein Fixture besteht nicht); der Grund entfällt mit den Fixtures (Trigger); an Stelle der a-check-Regel (Nr. 4). Die Regel liegt im Jar `detekt-rules-exceptions`; unter `style:` bricht `validation: true` den Lauf ab |
| Konsist-Stein „Konstruktor-Parameter“ (Prüfer, neben `SOLID-SUP-01`) | S: ein Konstruktor mit vielen Kollaborateuren und Einstellwerten trägt mehrere Verantwortungen | mehr als 9 | 4: `ObjectComponent` 12, `RecalculationRunner` 12, `ProcessKernel` 11, `RulePackageCatalog` 10 | **aufgenommen**; echte Hinweise (Bericht §3). Der Stein zählt den Primärkonstruktor einer Klasse ohne `data`, `enum`, `sealed`, `value` und `abstract` in Hauptquellen (`/src/main/`) unter `blf/` und `iam/`; die Kompositionswurzel `Basiskomposition` (11 Parameter, einfache `class`) liegt unter `referenzanwendung/` und fällt aus dem Pfad, nicht aus einer Marke im Code. Ohne diesen Pfad meldet der Stein fünf Funde |
| `NestedBlockDepth` (`complexity`) | S: Verschachtelung zeigt mehrere Verantwortungen in einer Funktion | 3 (bei 4: 0) | 3: `RuleChecker.typeOf`, `Pruefung.kette`, `Steuerung.gegenprobe` | nicht aufgenommen, Bedingungen 2 und 4: `typeOf` trifft auch `CyclomaticComplexMethod` (Doppelung, Ausnahme der Datei vorhanden); `kette` und `gegenprobe` verschachteln `use`- und `forEach`-Blöcke um eine Schleife bzw. einen Lauf (Rahmen aus Ressourcen- und Iterationsblöcken, Fehlbefund); bei 4 null Befunde, und S hat Träger |
| `ComplexCondition` (`complexity`) | S: eine Bedingung mit vielen Teilen zeigt eine Entscheidung, die eine eigene Stelle verdient | 3 (bei 4: 0) | 1: `PackageJson.parse` | nicht aufgenommen, Bedingung 4: der Fund ist die Präfixprüfung auf eine Byte-Order-Mark (`bytes.size >= 3` und drei Bytevergleiche), ein zusammenhängendes Prädikat (Fehlbefund); die nächsthöhere Schwelle 4 meldet nichts, und Bedingung 3 lässt sie aus, weil S Träger hat |
| `ComplexInterface` (`complexity`) | I: breite Schnittstelle, zählt Funktionen und Eigenschaften | 5 (bei 4: 2, bei 1: 13) | 0 | nicht aufgenommen, Bedingungen 3 und 4: die zwei Funde bei 4 sind `RecordStore` und `RecalculationStore` mit je fünf Funktionen, kohärente Datensatz-Ports (Fehlbefund); bei 5 und 6 null Befunde, und I hat mit `TooManyFunctions` je Interface einen Träger |
| `CognitiveComplexMethod` (`complexity`) | S: Funktion trägt mehr, als ein Leser auf einmal hält | 19 (bei 15: 10) | 4: `RuleChecker.typeOf`, `JsonReader.number`, `OrderProcessor.Attempt.run`, `Steuerung` | nicht aufgenommen, Bedingung 2: dieselben vier Funktionen trifft `CyclomaticComplexMethod` (die Ausnahmen der vier Dateien führen sie als Befund) |
| `LongParameterList` (`complexity`) | S, D: viele Parameter | Konstruktor 9, Funktion 6 | 5 und 3 | nicht aufgenommen, Bedingung 5: nur mit Typauflösung (+17,5 s Analyse, 38 s Übersetzen), im Modus `light` ohne Befund; den Konstruktor-Teil trägt der Konsist-Stein, den Funktions-Teil trägt das Review |
| `TooManyFunctions` je Klasse und Datei (`complexity`) | S: viele Funktionen einer Klasse | 25 (bei 11: 13) | 4 | nicht aufgenommen, Bedingung 4: die Treffer sind Testklassen mit vielen `@Test`; das Gate lehnt `excludes` ab |
| `TooManyFunctions` je Objekt (`complexity`) | S: viele Funktionen eines Objekts | 11 | 0 mit `ignorePrivate: true` (Einstellung des Gates); 4 mit gezählten privaten Funktionen (Messung) | nicht aufgenommen, Bedingungen 3 und 4: gelesen sind die vier `RulePackageReader` 18 (Parser mit privaten Hilfsfunktionen), `ProvisioningRecords` 15 (Abbildung), `OrderStateMachine` 12 (Übergangsfunktionen einer Zustandsmaschine, 11 öffentliche) und `Steuerung` 15 (Ablauf des Messwerkzeugs, 2 öffentliche); alle vier zählen Funktionen, die das Gate nicht zählt (Fehlbefund) |
| `TooManyFunctions` je Interface unter 11 (`complexity`) | I: schmalere Schnittstelle | 3 | 2 | nicht aufgenommen, Bedingung 4: `RecordStore` und `RecalculationStore` sind kohärente Ports; die größte Schnittstelle hat 5 Funktionen |
| `LargeClass` unter 600 | S: große Klasse | 300 (bei 350: 1) | 3 | nicht aufgenommen, Bedingung 4: zwei Testklassen (Fehlbefund) und `Steuerung` des Messwerkzeugs (echt); keine Schwelle trennt `Steuerung` von `ProvisioningTest`, bei 350 bleibt allein diese |
| `ForbiddenImport` mit `includes` (`style`) | D: Technik-Import im Kern | je Schicht | 21, davon 5 echt | nicht aufgenommen, Bedingung 2: a-check prüft Importe und ausgeschriebene Namen je Zone schon; das Gate lehnt `includes` ab |
| Konsist: konkrete Klasse als Konstruktor-Parameter | D: Abhängigkeit von Konkretem statt vom Port | keine | 13 in Hauptquellen: 5 echt (`RuleStands` dreimal, `ObjectComponent`, `RecalculationScheduler`), 8 Fehltreffer aus drei Wertklassen (`CauseSet` sechsmal, `BlfException`, `Failed`) | nicht aufgenommen, Bedingung 4: braucht eine Wertklassen-Erkennung; Review, Trigger unten |
| `ElseCaseInsteadOfExhaustiveWhen`, `InstanceOfCheckForException` (typ) | O: Erweiterung ohne Änderung | – | 3 / 2 | nicht aufgenommen, Bedingungen 4 und 5: harmlose Muster, nur mit Typauflösung |
| `UnsafeCast` (typ), `EqualsWithHashCodeExist`, `LateinitUsage` | L, D: Indizien | – | 0 | nicht aufgenommen, Bedingung 3: null Befunde belegen keine Trennschärfe, und jede Regel kostet Konfiguration, Prüfung und Fixture; `NotImplementedDeclaration` ist die Ausnahme, weil L sonst keinen Träger hat und die Regel die Verweigerung einer Port-Operation selbst nennt, die drei hier sind Indizien (`UnsafeCast` braucht zudem Typauflösung) |

Ohne Buchstaben bleiben aus: `ReturnCount`, `ThrowsCount`, `MagicNumber`, `StringLiteralDuplication`,
`DataClassContainsFunctions`, `UtilityClassWithPublicConstructor`, `UseDataClass`, `UnnecessaryInheritance`,
`AbstractClassCanBeInterface`, `MethodOverloading`, `NamedArguments` und die Regeln der Sätze `naming`,
`potential-bugs`, `performance`, `comments` und `empty-blocks` sowie die übrigen der Gruppe `exceptions`: Sie messen
Stil, Lesbarkeit, Fehlerarten oder Laufzeit, keinen Grund zur Änderung und keine Abhängigkeitsrichtung.
`NotImplementedDeclaration` ist die eine Regel dieser Gruppe mit Buchstaben. `ReturnCount` und `ThrowsCount` sind
zusätzlich rauschig (`ReturnCount` 17 Befunde bei 2, `ThrowsCount` 23 bei 2). `ForbiddenSuppress` wiederholt
`SOLID-SUP-01` (Konsist) und bleibt aus. Die vier bestehenden Schwellen
([`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) und ihre Ausnahmen bleiben, wie sie sind;
die Ausnahmen laufen nach `tools/repo/solid/ausnahmen.txt` ab.

**Neue Befunde am Bestand:** vier, je ein Paar (Regel, Datei) nach
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag), alle vom Stein, in vier Dateien
ohne vorhandene Ausnahme; `NotImplementedDeclaration` meldet nichts. Damit stehen 11 Ausnahmen gegen 7 heute. Gemessen
ist `NotImplementedDeclaration` mit einem Zuschlag von etwa 0,1 s Detekt allein; der Stein läuft im Prüfer neben
`Suppression` und wird beim Bau gemessen (Nr. 5, Punkt 5).

**4. Akzeptierte Negative (O, L und der Rand des Steins).**

- *O, Erweiterung ohne Änderung.* Ob eine Änderung eine Erweiterung ist, hängt davon ab, was der Entwurf als
  Erweiterungspunkt vorsieht; das sieht kein Detekt-, Konsist- oder a-check-Muster, ohne bei jeder `when`-Verzweigung
  über einen versiegelten Typ falsch zu melden (die zwei Detekt-Kandidaten mit Typauflösung meldeten am Bestand nur
  Harmloses). Warum tragbar: Die zwei Stellen, an denen OCP im Produkt hängt —
  Kundenlogik deklarativ statt im Connector
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), Prüffall
  `ARCH-NEG-07`) und Ports als Erweiterungspunkt — hält das Designreview; `architecture-check` trägt `ARCH-NEG-07`
  nicht (Nr. 1), solange kein Beispiel und keine Regel dafür im Gate stehen.
- *L, Verhalten außerhalb der Vertragsfälle.* Substituierbarkeit ist eine Eigenschaft des Verhaltens; gezeigt wird sie
  durch die Vertragsfälle des Ports, nicht durch eine Quelltextregel. `NotImplementedDeclaration` fängt nur `TODO()` und
  `NotImplementedError`; eine Verweigerung per `UnsupportedOperationException` oder `error(…)` fängt keine Regel. Warum
  tragbar: Der Bestand trägt keinen Fund (null Befunde der Regel; `override fun … = error(…)` steht nur in Testdoubles).
  Bis die Port-Contract-Fixtures stehen (heute fehlen sie, Nr. 1), hält das Review jeden Adapter gegen den Vertrag
  seines Ports; danach besteht jeder Adapter dieselben Fälle
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), Happy Path), und was
  sie nicht abdecken, ist das Review des neuen Adapters. Die a-check-Regel für `UnsupportedOperationException` bleibt
  aus: Sie bräuchte ein Beispiel nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) und
  Pflege für einen Fall, den der Bestand nicht zeigt.
- *S, Konstruktoren unter `referenzanwendung/`.* Der Stein zählt dort nicht: Die Kompositionswurzel verdrahtet alle
  Bausteine und trägt 11 Parameter, ohne dass sie mehrere Verantwortungen trüge; das Messwerkzeug und die
  Durchstich-Tests liegen im selben Pfad. Warum tragbar: Eine Ausnahme je Wurzel müsste für einen Umbau stehen, den es
  nicht gibt, und eine Marke im Code wäre eine Suppression (`AGENTS.md` §3.2); der Pfad ist die einfachste Erkennung.
  Das Review hält Konstruktoren dort.

Die Negative gelten bis zu den Triggern unten; ein Review-Befund zu O oder L ist bisher nicht gemeldet (die Suche
nach `OCP` und `LSP` unter `docs/plan/` außerhalb der ADRs findet keinen Treffer).

**5. Entscheidungen des Operators bei der Annahme.** Diese ADR schlägt vor; sie trifft die folgenden Entscheidungen
nicht. Jede Antwort ändert die Tabelle in Nr. 3 nicht, solange sie den Vorschlag bestätigt; eine abweichende Antwort ist
vor der Annahme in diese Datei einzuarbeiten (sie ist `Proposed`), danach eine Folge-ADR.

1. *Regelsatz.* Der Messbericht empfiehlt neun Regeln (§6); der Vorschlag weicht davon ab: die vier Gate-Regeln,
   `NotImplementedDeclaration` und der Konsist-Stein. Optionen, je Regel mit Folge für die Ausnahmen (11 im Vorschlag):
   (a) der Vorschlag; (b) zusätzlich `NestedBlockDepth` 3, Folge: drei weitere Ausnahmen (14 insgesamt), Bedingung 4
   ist für diese Regel gelockert, denn zwei der drei Funde sind Fehlbefunde und einer eine Doppelung;
   (c) zusätzlich `CognitiveComplexMethod` 19, Folge: vier weitere Paare (15), Bedingung 2 gelockert, keine neue Stelle;
   (d) zusätzlich `ComplexCondition` 3, Folge: eine weitere Ausnahme (12), Bedingung 4 gelockert, denn der Fund ist ein
   Fehlbefund; (e) zusätzlich `ComplexInterface` 5 (der Bericht nennt 6), Folge: keine Ausnahme (11), aber Bedingung 3
   gelockert (null Befunde, I hat einen Träger) und eine Regel mehr in Konfiguration, Prüfung und Fixture; (f) der Satz
   des Berichts (neun Regeln mit seinen Schwellen) und der Stein, Folge: 19 Ausnahmen (7 heute, 8 neue des Berichts,
   4 des Steins), die Bedingungen 2, 3 und 4 je für die Regeln gelockert, die sie ausschlossen. Der Operator kann jede
   Zusammenstellung von (b) bis (f) wählen; jede ändert die Aufnahmeregel für die jeweilige Regel.
2. *Schwellen.* Vorschlag: je Regel die kleinste Schwelle mit höchstens fünf Befunden und ohne Fehlbefund (Nr. 3).
   Strenger heißt mehr Ausnahmen (zyklomatisch 10: 31 Funde, `LongMethod` 40: 11 Funde); die Zielwerte je Buchstabe des
   Berichts (§6) bleiben Beobachtung und sind keine Schwelle dieser ADR.
3. *Vier neue Ausnahmen und ihre Zahl.* Vorschlag: die vier Paare des Steins, befristet bis 2027-03-31 wie die sieben
   bestehenden, 11 insgesamt; Umbau der Konstruktoren ist die eigentliche Antwort. Optionen: (a) der Vorschlag; (b)
   Schwelle des Steins „mehr als 10“, Folge: drei Funde und 10 Ausnahmen, `RulePackageCatalog` (10 Parameter) bleibt
   unter der Schwelle und ohne Träger; (c) eine Obergrenze für die Zahl gleichzeitiger Ausnahmen, die der Operator als
   Zahl setzt, Folge: ein Trigger mit dieser Zahl statt der fünf je Regel; (d) Umbau vor der Annahme: die vier
   Konstruktoren werden umgebaut, bevor der Stein ins Gate kommt, Folge: keine neue Ausnahme (7 insgesamt), der Stein
   folgt dem Umbau, und bis dahin hat S für Klassen keinen Träger außer `LargeClass` und Review. Jede Ausnahme trägt ein
   `reviewIssue`; ohne einen Plan, der die vier Umbauten nennt, ist die Zeile nach
   [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) ungültig (Folgepflicht in den
   Konsequenzen).
4. *Typauflösung.* Vorschlag: nein. Sie kostet 38 s Übersetzen und 17,5 s Analyse, der Modus `light` des Gates liefert
   mit ihr nichts. Option: ein eigenes Target außerhalb von `make gates`, Folge: eine eigene Entscheidung mit Pin und
   Laufzeit.
5. *Zielkonflikt: Grenze der Laufzeit.* Die Grenze von 10 s gilt für `make solid-check` als Median von fünf warmen
   Läufen auf dem Rechner des Bauenden, der Kernzahl und Last nennt. Die Werte hängen am Rechner
   ([Läufe](belege/0076/laufzeit.txt)): Messbericht 9,7 bis 10,0 s (zwei Läufe, Rechner und Kernzahl nicht genannt);
   Nachschau 7,0 s Median (6,75 bis 7,22 s, sieben Läufe, acht Kerne, Last 2,5); diese ADR 8,3 s Median (8,17 bis 8,60
   s, fünf Läufe, acht Kerne, Last 1,4 bis 2,9). Jede Regel samt Stein setzt sich obenauf (Detekt allein 3,3 s, der Rest
   ist Gradle-Start und Konsist; der Bericht misst für neun Regeln 8,2 bis 8,4 s gegen 8,0 s). Bedingung 5 aus Nr. 2
   verlangt höchstens 0,3 s je Regel und die 10 s des Gates; auf dem Rechner des Berichts hält der Bestand beides nicht
   sicher, auf den beiden anderen mit 1,7 und 3,0 s Spielraum. Optionen: (a) die Grenze bleibt auf dieser Referenz, der
   Bau misst mit und ohne Regel (Median von fünf) und nennt den Wert im Sensor; liegt der Median darüber, entscheidet
   der Operator danach, Folge: je nach Rechner 0 bis 3 s Spielraum, und das Gate prüft die Zeit nicht, der Bau und der
   Trigger-Audit lesen sie; (b) die Grenze steigt auf eine vom Operator genannte Zahl, Folge: das Gate wächst mit jeder
   Regel, bis der Trigger anschlägt; (c) Spielraum schaffen, etwa den Gradle-Start von etwa 4,8 s sparen und den Prüfer
   als gebautes Jar starten, Folge: ein Umbau von `tools/repo/gradle.sh` und des Prüfers mit eigener Entscheidung zu den
   Pins ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)). Vorschlag: (a), weil zwei von drei gemessenen
   Rechnern Spielraum haben und der Zuschlag der Regeln des Vorschlags weit unter dem des Berichts für neun liegt.
6. *Konsist-Stein.* Vorschlag: bauen (Primärkonstruktor einer Klasse ohne `data`, `enum`, `sealed`, `value`, `abstract`
   in `/src/main/` unter `blf/` und `iam/`, Schwelle mehr als 9 nach Nr. 2); die Regel „konkrete Klasse als
   Abhängigkeit“ nicht. Option: den Stein nicht bauen, Folge: 7 statt 11 Ausnahmen, S hat für Klassen keinen Träger
   außer `LargeClass` und Review.
7. *ktlint.* Vorschlag: verzichten. Das Plugin liegt weder im Gradle-Cache noch in den Prüfsummen des Prüfers; ein Pin
   braucht Netz und eine eigene ADR ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)), und ktlint prüft
   Format und Stil, kein SOLID.

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| A — Nichts hinzufügen, das Gate ehrlich benennen (Größe und Komplexität als Indikatoren, SOLID im Review) | Kein Aufwand, keine Ausnahmen, kein Laufzeitzuwachs | Der Auftrag „SOLID durchsetzen“ bleibt unerfüllt; der Name `solid-check` verspricht mehr, als vier Schwellen halten; S und I bleiben nur an Größe gemessen |
| **B — Weitere Detekt-Regeln nach Aufnahmeregel, Träger-Tabelle, O und L als akzeptiertes Negativ** | Kein neues Werkzeug; Detekt läuft ohnehin; jede Regel hat Buchstaben und Messung; wenige Ausnahmen; der Stempel hält die Fixtures billig | Pflege einer Regel je Schwelle in Konfiguration, Skript, Sensor-Doku und Fixture; Befunde sind Indikatoren, jeder Fehlbefund kostet Review oder Ausnahme |
| C — Kopplungsmetrik als eigenes Skript (Fan-in/Fan-out je Paket, Zusammenhalt von Klassen) | Misst D und S näher am Prinzip als Zeilen und Zweige | Eigener Prüfer ohne Pin und ohne Gate-Geschichte; eigene Fixtures, eigene Schwellen, eigene Fehlbefunde; widerspricht „ein Gate ausreichend statt perfekt“; a-check deckt die Richtung bereits |
| D — Alle Regeln der Sätze `complexity` und `style` einschalten | Kein Auswahlaufwand; maximale Abdeckung | Hunderte Befunde und Ausnahmen für Regeln ohne Buchstaben; die Ausnahmen verlieren ihre Aussage |
| E — Standardkonfiguration ohne Senkung (Nachbildung der Linie der Referenz tdswire: `--build-upon-default-config`, nichts abgeschaltet, dazu `CognitiveComplexMethod`, `ComplexInterface`, `NotImplementedDeclaration`; ohne deren ktlint und `ForbiddenImport`, die Konfiguration der Referenz liegt [bei](belege/0076/README.md)) | Kein Auswahlaufwand; keine Schwelle ist je gelockert; Modus `light` kostet 4,6 s Detekt allein | 1113 Befunde (660 Haupt, 453 Test) und 164 Ausnahmen gegen 7 heute, davon etwa 1000 ohne SOLID-Bezug (`MaxLineLength` 752, `MagicNumber` 212); die Standardkonfiguration trägt auf 16 Regeln eigene Pfadausschlüsse für Tests, die die Prüfung des Gates nicht sieht (sie liest allein `detekt.yml`; die Testzahlen sind eine Untergrenze), und das Gate lehnt `excludes` ab; mit Typauflösung 1168 Befunde, 200 Ausnahmen, 22,9 s Detekt plus 38 s Übersetzen |

B gewinnt gegen A, weil Detekt die Regeln schon liefert und die Aufnahmeregel das Rauschen begrenzt; gegen C, weil die
Richtung der Abhängigkeit bereits a-check prüft und ein Skript ohne Pin ein weiteres Gate begründete; gegen D, weil eine
Regel ohne Buchstaben kein SOLID durchsetzt; gegen E, weil von 1113 Befunden nur 33 SOLID-nah sind
(`CognitiveComplexMethod` 10, `CyclomaticComplexMethod` 9, `LongMethod` 2, `ComplexCondition` 1,
`TooManyFunctions` 11) und 164 Ausnahmen ohne SOLID-Bezug jede Ausnahme entwerten, während B für den einen Stein vier
neue Ausnahmen braucht. Die Zahlen von E gelten für die Nachbildung, nicht für die Konfiguration der Referenz.

**E ist als Stufe nicht verworfen.** B trägt von den 33 SOLID-nahen Funden schon `CyclomaticComplexMethod` 15 und
`LongMethod` 60; Standardwerte statt der Schwellen aus Nr. 3 (`CognitiveComplexMethod` mit zehn Befunden,
`TooManyFunctions` je Klasse und Objekt mit sechs in Hauptquellen, `CyclomaticComplexMethod` 14 mit neun,
`ComplexCondition` mit einem Fehlbefund) kosten weitere Ausnahmen, und für `TooManyFunctions` je Klasse fehlt der
Testpfad-Ausschluss. Einzelne Standard-Regeln
nach den fünf Bedingungen aus Nr. 2 hinzuzunehmen, wo sie SOLID-nah sind, ist eine **Folgestufe** mit eigener ADR, nicht
Teil dieser; ihr Auslöser steht in den Triggern.

## Konsequenzen

- Positiv: `solid-check` nennt je Prinzip, was es hält, und die Lücken (O, L) stehen als Negative mit Trigger da; die
  Schwellen kommen aus einer Messung, nicht aus Gewohnheit.
- Positiv: Kein neuer Pin, kein neues Target; der Detekt-Lauf bleibt ein Durchgang. Der Stempel von
  `fixtures-solid-check` hängt an `detekt.yml`: Die Fixtures laufen nur, wenn die Konfiguration oder der Prüfer sich
  ändert; `make solid-check` selbst kostet je `make gates` die Wandzeit des Gradle-Laufs, heute 7,0 bis 10,0 s je nach
  Rechner; die Grenze von 10 s gilt auf dem Rechner des Bauenden (Nr. 2, Bedingung 5; Nr. 5, Punkt 5).
- Negativ: Jede aufgenommene Regel ist ein Indikator; ein Fehlbefund kostet eine höhere Schwelle oder eine befristete
  Ausnahme. Befunde im Bestand brauchen Ausnahmen des Operators, bis der Code umgebaut ist.
- Negativ: S und I bleiben an Zahlen gemessen; eine Klasse mit einem Grund zur Änderung und vielen Funktionen trifft die
  Regel, eine mit vielen Gründen und wenigen Funktionen nicht.
- Folgepflicht: Die Spezifikation führt für den Konsist-Stein (Schwelle, Erkennung der Klassen, Pfade) eine Kennung im
  Abschnitt Defaults, fortlaufend ab der nächsten freien nach
  [`SPEC-531`](../../../spec/specification.md#3-defaults-und-konstanten) (`SPEC-182` ist vergeben und gehört nicht
  dazu); `NotImplementedDeclaration` trägt keine Schwelle und steht allein in
  [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix). Diese Regelmatrix führt die Träger der
  Tabelle in Nr. 1, und [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) die
  Regeln statt „Kandidaten“.
- Folgepflicht: `tools/repo/solid-check.sh` bildet jede aufgenommene Regel auf ihre Regel-ID ab (heute verlangt es genau
  vier Regeln), prüft sie als `active: true` genau einmal und lässt sie in `ausnahmen.txt` als `ruleId` zu, der Stein
  eingeschlossen; die Prüfung von `TooManyFunctions` („zählt allein Interfaces“) bleibt. Das Skript liest heute allein
  die Gruppe `complexity:` (`block()`); es liest auch `exceptions:`, damit `NotImplementedDeclaration` dort genau einmal
  `active: true` ist, und weist die Regel unter `style:` mit Exit 2 ab (sonst bricht Detekt beim ersten Lauf ab). Der
  Konsist-Stein kommt in den Prüfer neben `Suppression`. Die Sensor-Beschreibung
  [`harness/sensors/solid-check.md`](../../../harness/sensors/solid-check.md) (Vertrag, Regeln, Beispiele, Grenze;
  dazu die Tabelle Buchstabe → Träger → offen aus Nr. 1) und die Zeile in
  [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates) §Sensors ziehen im selben Commit nach.
- Folgepflicht: Für den Stein ein Beispiel über der Schwelle (rot) und eines genau auf ihr (ohne Befund) in
  `tools/repo/solid/fixtures/beispiel/` mit Zeile in `erwartet.txt`, dazu eines mit 10 Parametern unter `blf/` (rot) und
  eines unter `referenzanwendung/` (ohne Befund); für `NotImplementedDeclaration` ein rotes und ein grünes Beispiel. Die
  vier Ausnahmen kommen mit Frist in `ausnahmen.txt`, bevor der Stein im Gate steht, sonst ist `make gates` rot.
- Folgepflicht: Der Bau misst die Wandzeit von `make solid-check` mit und ohne Stein (Median von fünf, Bedingung 5) und
  trägt den Wert in den Sensor ein; liegt der Zuschlag über 0,3 s oder das Gate über 10 s, legt der Lauf es dem Operator
  vor (Nr. 5, Punkt 5), er entscheidet nicht selbst.
- Folgepflicht: Jede der vier Zeilen trägt ein `reviewIssue` (Pflichtfeld nach
  [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)); das der sieben bestehenden zeigt
  auf einen Plan, der allein diese sieben nennt. Ein Plan trägt die vier Umbauten der Konstruktoren: der vorhandene
  Umbau-Plan wird erweitert, oder ein neuer entsteht (die Nummer vergibt der Planner). Ohne ihn bleibt das Feld leer,
  das Gate endet mit Exit 2, und am 2027-03-31 werden die Zeilen FAIL.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Detekt `2.0.0-alpha.6` über `tools/repo/solid/detekt.yml` | Jede aufgenommene Regel aus Nr. 3 mit ihrer Schwelle, `NotImplementedDeclaration` unter `exceptions:`; Überschreitung ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |
| Fixture-Satz `fixtures-solid-check`, Stempel nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Je Regel ein Beispiel rot und eines auf der Schwelle; ungültige Konfiguration Exit 2 | `make solid-fixtures` |
| Konsist-Stein im Prüfer (`tools/repo/solid/pruefer`) | Primärkonstruktor einer Klasse ohne `data`, `enum`, `sealed`, `value`, `abstract` in `/src/main/` unter `blf/` und `iam/` mit mehr als 9 Parametern ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |

Die Schwellen der Detekt-Regeln stehen allein in `detekt.yml`, die des Steins im Prüfer; ihre Kennungen führt die
Spezifikation. Eine Quelltextregel für O und die a-check-Regel für L entfallen (Nr. 4).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Review-Report einen Befund zu OCP oder LSP nennt (Messgröße: ein Finding in der Findings-Tabelle eines
  Review-Reports, das Code als Verstoß gegen OCP oder LSP benennt; Regel-Kennungen wie `SOLID-OCP-01` und Findings über
  eine ADR zählen nicht, der Trigger-Audit der Welle-Closure liest die Tabellen; heute keines): dann bekommt das Negativ
  in Nr. 4 eine Regel oder ein Verfahren; das gilt auch für eine Verweigerung per `UnsupportedOperationException` in
  einem Adapter;
- eine aufgenommene Regel mehr als fünf gültige Ausnahmen gleichzeitig trägt (Messgröße: Zeilen je `ruleId` in
  `tools/repo/solid/ausnahmen.txt`);
- `make solid-check` 10 s überschreitet (Messgröße: Median von fünf warmen Läufen auf dem Rechner des Bauenden mit
  Kernzahl und Last; Werte der Rechner in Nr. 5, Punkt 5): dann entscheidet der Operator nach den Optionen aus Nr. 5,
  Punkt 5;
- ein Target `contract-test` mit Port-Contract-Fixtures in `make gates` steht (Messgröße: die Zeile `contract-test` in
  `make help` mit „in gates“): dann prüft eine Folge-ADR, ob die Fixtures L tragen; ist das so, trifft Bedingung 3 für
  `NotImplementedDeclaration` nicht mehr zu, und sie streicht die Regel samt Konfiguration und Fixture (die Streichung
  ist eine Lockerung und braucht nach `AGENTS.md` §3.6 eine ADR);
- ein Beispiel für `ARCH-NEG-07` in `make architecture-fixtures` steht (Messgröße: der Fall in den Beispielen des
  Sensors): dann führt die Zeile O in Nr. 1 diesen Träger;
- ein Wechsel des Detekt-Pins eine aufgenommene Regel entfernt oder umbenennt (sichtbar als Exit 2 wegen unbekannter
  Regel);
- die neuen Ausnahmen aus Nr. 3 aufgelöst sind (Messgröße: kein Paar des Steins mehr in
  `tools/repo/solid/ausnahmen.txt`): dann ist die Folgestufe aus Alternative E zu prüfen, Standard-
  Regeln mit SOLID-Bezug einzeln nach Nr. 2 aufzunehmen;
- ein Review einen Verstoß gegen DIP meldet, der eine konkrete Klasse als Konstruktor-Abhängigkeit zeigt (Messgröße:
  Review-Befund mit dieser Form): dann ist der Stein „konkrete Klasse“ mit Wertklassen-Erkennung zu bauen;
- ein Review einen Befund zu einem Konstruktor unter `referenzanwendung/` nennt, dessen Parameterzahl die Schwelle des
  Steins überschreitet (Messgröße: Review-Befund mit dieser Form): dann zählt der Stein den Pfad mit, und die
  Kompositionswurzel bekommt eine Ausnahme;
- zwei aufeinanderfolgende Reviews je einen SRP- oder ISP-Befund nennen, den keine aufgenommene Regel gemeldet hat:
  dann sind die Kandidaten der Tabelle um eine Regel mit Buchstaben zu erweitern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed: Rahmen und Aufnahmeregel; die Tabelle in Nr. 3 ist ungefüllt | — |
| 2026-12-02 | Tabelle in Nr. 3 aus der Messung gefüllt, Alternative E und die Entscheidungen des Operators in Nr. 5 ergänzt | [Messbericht](belege/0014/solid-messung/README.md) |
| 2026-12-02 | Befunde des Reviews eingearbeitet: Gruppe von `NotImplementedDeclaration`, Aufnahmeregel (Bedingungen 3 bis 5) einheitlich angewendet, Regelsatz auf `NotImplementedDeclaration` und den Stein verengt, Erkennung des Steins, Optionen in Nr. 5, Trigger, Beleg der Referenz | [Review-Report](../../reviews/2026-12-02-adr-0076.md), [Proben](belege/0076/README.md) |
| 2026-12-02 | Befunde der Nachschau eingearbeitet: Träger von O und L ehrlich (kein Träger in `make gates` heute), Optionen in Nr. 5, Punkte 1 und 3, Bezugsrechner der 10 s, Schwelle des Steins hergeleitet, Wegfall-Trigger für `NotImplementedDeclaration`, Kriterium der Wahl unter den Regeln für L, Zeile von [ADR-0014](0014-solid-und-architecture-fitness-functions.md) zu I | [Nachschau](../../reviews/2026-12-02-adr-0076-nachschau.md), [Läufe](belege/0076/laufzeit.txt) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
