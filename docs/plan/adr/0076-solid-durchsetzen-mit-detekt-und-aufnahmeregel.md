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

Der gepinnte Detekt (`2.0.0-alpha.6`, `gradle/libs.versions.toml`) führt in den Regelsätzen `complexity`, `style` und
`naming` mehr Regeln, als das Gate fährt; die Namen der Kandidaten dieser ADR stehen in den gepinnten Jars
(`detekt-rules-complexity`, `detekt-rules-style`). Welche Regel am Bestand trennscharf ist, sagt eine Messung mit dem
gepinnten Detekt: der [Messbericht](belege/0014/solid-messung/README.md) samt Rohdaten daneben (86 Kotlin-Dateien,
14 091 Zeilen). Er füllt die Tabelle in Nr. 3; die Schwellen stammen aus ihm, die Ausgänge aus der Aufnahmeregel in
Nr. 2. Eine Metrik bleibt ein Indikator: Ein Fund heißt „hier lohnt ein Blick“, nicht „hier ist SOLID verletzt“.
**Die Entscheidungen, die ein Mensch trifft, trifft diese ADR nicht:** Sie stehen in Nr. 5 und gelten mit der Annahme
durch den Operator. Bis dahin bleibt sie `Proposed`.

Vorgaben des Operators wie in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md): ein Gate ausreichend statt perfekt, die einfachste
Form, ein Framework statt 80 % der Zeit mit Gates; Lücken stehen als akzeptiertes Negativ da, nicht als
Gate-Versprechen. Ein Gate, das „SOLID“ heißt, aber Größe und Verschachtelung prüft, behauptet mehr, als es hält;
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) hält fest, dass Größen- und Komplexitätsgrenzen
Indikatoren sind und die fachliche Entscheidung im Review fällt.

Die Kosten tragen drei Größen: Detekt läuft in einem Durchgang über die Prüfmenge (allein 2,85 s Grundlast, jede Regel
darüber unter 0,3 s, nicht von der Streuung zu trennen); `make solid-check` läuft über die Projektquellen nie
gestempelt und liegt warm bei 9,7 bis 10,0 s (Gradle-Lauf des Prüfers 8,0 s); der Fixture-Satz
`fixtures-solid-check` liest allein den Prüfer (`detekt.yml`, `pruefer/`, Fixtures, Skripte) und fährt nach
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) nur bei dessen Änderung.

## Entscheidung

Wir wählen **Option B: weitere Detekt-Regeln nach einer festen Aufnahmeregel, mit Schwellen aus der Messung am
Bestand, und die Träger-Tabelle als ehrliche Aussage, was `solid-check` hält und was nicht**. Kein neues Werkzeug und
kein neuer Pin; Detekt, Konsist und a-check laufen bereits. Der Regelsatz wächst von vier auf acht Detekt-Regeln und
einen Konsist-Stein; die Standardkonfiguration ohne Senkung (Alternative E) ist keine Grundlage dieser Stufe.

**1. Träger je Prinzip.** Die Spalte „Offen“ ist für O und L ein akzeptiertes Negativ (Nr. 4), für S, I und D
Review-Gegenstand.

| Prinzip | Träger heute und nach dieser ADR | Offen |
|---|---|---|
| S (SRP) | Detekt in `make solid-check`: Funktion (`CyclomaticComplexMethod`, `LongMethod`, `NestedBlockDepth`, `ComplexCondition`), Klasse (`LargeClass`); Konsist-Stein für Konstruktor-Parameter von Dienstklassen; Designreview nach [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) | Ob eine Klasse einen Grund zur Änderung hat: fachlich, Review. Größe ist Indikator; Parameterlisten von Funktionen (brauchen Typauflösung): Review |
| O (OCP) | `make architecture-check`, soweit eine Regel es trägt (Kundenlogik nicht im Connector, `ARCH-NEG-07`); sonst Review | Erweiterung ohne Änderung: akzeptiertes Negativ, Nr. 4 |
| L (LSP) | Port-Contract-Fixtures (`SOLID-LSP-01`; ein Target `contract-test` führt `make help` heute nicht, die Fixtures prüfen die Adapter mit ihren Tests); Detekt `NotImplementedDeclaration` für `TODO()` und `NotImplementedError` | Verhalten außerhalb der Vertragsfälle und jede andere Form der Verweigerung (etwa `UnsupportedOperationException`): akzeptiertes Negativ, Nr. 4 |
| I (ISP) | Detekt `TooManyFunctions` je Interface (11) und `ComplexInterface` (6, zählt auch Eigenschaften); Review | Ob ein Port use-case-orientiert geschnitten ist: Review |
| D (DIP) | `make architecture-check` mit a-check allein ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md)): Allowlists der Build-Dateien, Importe, Textmuster je Schicht | Abhängigkeiten, die kein Import und kein Name im Quelltext zeigt (Bytecode, Reflexion); Kopplung innerhalb einer Schicht an eine konkrete Klasse (kein Träger, Nr. 3): Review |

ArchUnit und der Bytecode-Pfad aus [ADR-0014](0014-solid-und-architecture-fitness-functions.md) sind durch
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) abgelöst; die Zeile D nennt den Träger, der läuft.

**2. Aufnahmeregel.** Eine Detekt-Regel kommt in `detekt.yml`, wenn die Messung am Bestand mit dem gepinnten Detekt
alle fünf Bedingungen erfüllt:

1. *Buchstabe.* Die Regel trägt einen Buchstaben, den die Tabelle in Nr. 3 mit einem Satz begründet; eine Regel ohne
   Buchstaben bleibt aus, auch wenn sie billig ist.
2. *Keine Doppelung.* Sie trifft Stellen, die keine aufgenommene Regel schon trifft; eine Regel, die nur Fundstellen
   einer bestehenden wiederholt, bleibt aus.
3. *Trennschärfe.* Bei der gewählten Schwelle meldet sie am Bestand höchstens fünf Befunde. Die Schwelle ist die
   kleinste Zahl, die diese Grenze hält; eine Regel ohne Schwelle, die mehr als fünf trifft, bleibt aus.
4. *Echte Fundstellen.* Der Messbericht liest jeden Befund und nennt ihn eine echte Auffälligkeit (der Buchstabe ist an
   der Stelle sichtbar) oder einen Fehlbefund; eine Regel mit einem Fehlbefund bekommt eine höhere Schwelle oder bleibt
   aus, sie bekommt keine Ausnahme dafür.
5. *Laufzeit.* Detekt mit allen aufgenommenen Regeln zusammen läuft über die Prüfmenge in unter 10 s (Wandzeit, warm,
   Messung wie im Bericht beschrieben; Typauflösung liegt außerhalb); die Grenze gilt für die Summe, nicht je Regel.

Befunde, die eine aufgenommene Regel am Bestand trotzdem trägt (höchstens fünf je Regel), deckt eine Ausnahme nach
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) mit Frist, Begründung und
Genehmigung des Operators; **wie viele Ausnahmen insgesamt tragbar sind, entscheidet der Operator** bei der Annahme
dieser ADR (Nr. 5), diese ADR setzt keine Zahl. Eine Regel, die die Bedingungen nicht erfüllt, steht in der Tabelle
mit ihrem Grund als „nicht aufgenommen“; eine Stufe „melden, nicht blockieren“ gibt es nicht, weil `solid-check`
keine führt und sie eine eigene Mechanik wäre. Eine spätere Anhebung einer aufgenommenen Schwelle ist eine
Lockerung und braucht eine ADR (`AGENTS.md` §3.6); die Schwellen der Tabelle sind vor der Annahme noch keine.

**3. Kandidaten und Ausgang.** Die Tabelle trägt die Messung des
[Berichts](belege/0014/solid-messung/README.md) (Detekt `2.0.0-alpha.6`, Modus `light`, Bestand: 8 Befunde der vier
Gate-Regeln, 7 Ausnahmen). Schwelle ist die kleinste, die höchstens fünf Befunde hält und keinen Fehlbefund trägt; als
Befund zählt ein Wert **über** der Schwelle. „Bedingung n“ nennt die Nummer aus Nr. 2, an der eine Regel scheitert.

| Regel (Satz) | Buchstabe und Grund | Schwelle | Befunde | Ausgang |
|---|---|---|---|---|
| `CyclomaticComplexMethod`, `LongMethod`, `LargeClass`, `TooManyFunctions` je Interface (`complexity`) | S, I: die vier Regeln des Gates | 15 / 60 / 600 / 11 | 6 / 2 / 0 / 0 | im Gate, unverändert ([`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis [`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) |
| `NestedBlockDepth` (`complexity`) | S: Verschachtelung zeigt mehrere Verantwortungen in einer Funktion | 3 (bei 2: 33) | 3: `RuleChecker.typeOf`, `Pruefung`, `Steuerung` | **aufgenommen**; `RuleChecker.typeOf` trifft auch die zyklomatische Regel, die zwei anderen Funktionen sind neu |
| `ComplexCondition` (`complexity`) | S: Bedingung mit vielen Teilen zeigt eine Entscheidung, die eine eigene Stelle verdient | 3 (bei 2: 11) | 1: `PackageJson` | **aufgenommen** |
| `ComplexInterface` (`complexity`) | I: breite Schnittstelle, zählt Funktionen und Eigenschaften; strenger als die 11 der Funktionsregel | 6 (bei 4: 2, bei 1: 13) | 0 | **aufgenommen**; die zwei Funde bei 4 sind kohärente Datensatz-Ports (Fehlbefund, Bedingung 4), darum 6 |
| Konsist-Stein „Konstruktor-Parameter“ (Prüfer, neben `SOLID-SUP-01`) | S: ein Konstruktor mit vielen Kollaborateuren und Einstellwerten trägt mehrere Verantwortungen | mehr als 9 | 4: `ObjectComponent` 12, `RecalculationRunner` 12, `ProcessKernel` 11, `RulePackageCatalog` 10 | **aufgenommen**; echte Hinweise (Bericht §3); Datenklassen und die Kompositionswurzel (`Basiskomposition` 11) zählt er nicht |
| `NotImplementedDeclaration` (`style`) | L: ein Adapter, der eine Operation des Ports mit `TODO()` oder `NotImplementedError` verweigert, ist nicht tauschbar | keine | 0 | **aufgenommen**, an Stelle der a-check-Regel (Nr. 4) |
| `CognitiveComplexMethod` (`complexity`) | S: Funktion trägt mehr, als ein Leser auf einmal hält | 19 (bei 15: 10) | 4: `RuleChecker.typeOf`, `JsonReader`, `OrderProcessor.Attempt.run`, `Steuerung` | nicht aufgenommen, Bedingung 2: dieselben vier Funktionen trifft `CyclomaticComplexMethod`; dazu ein Fehlbefund (`JsonReader.number`, Bedingung 4) |
| `LongParameterList` (`complexity`) | S, D: viele Parameter | Konstruktor 9, Funktion 6 | 5 und 3 | nicht aufgenommen, Bedingung 5: nur mit Typauflösung (+17,5 s Analyse, 38 s Übersetzen), im Modus `light` ohne Befund; den Konstruktor-Teil trägt der Konsist-Stein, den Funktions-Teil trägt das Review |
| `TooManyFunctions` je Klasse und Datei (`complexity`) | S: viele Funktionen einer Klasse | 25 (bei 11: 13) | 4 | nicht aufgenommen, Bedingung 4: die Treffer sind Testklassen mit vielen `@Test`; das Gate lehnt `excludes` ab |
| `TooManyFunctions` je Objekt (`complexity`) | S: viele Funktionen eines Objekts | 11 | 4 (`RulePackageReader` 18) | nicht aufgenommen, Bedingung 4: der Bericht liest die Befunde nicht; Kandidat der Folgestufe (Alternative E) |
| `TooManyFunctions` je Interface unter 11, `ComplexInterface` unter 6 | I: schmalere Schnittstelle | 3 / 4 | 2 / 2 | nicht aufgenommen, Bedingung 4: `RecordStore` und `RecalculationStore` sind kohärente Ports; die größte Schnittstelle hat 5 Funktionen |
| `LargeClass` unter 600 | S: große Klasse | 300 | 3 | nicht aufgenommen, Bedingung 4: zwei Testklassen und ein Messwerkzeug, kein Produktcode |
| `ForbiddenImport` mit `includes` (`style`) | D: Technik-Import im Kern | je Schicht | 21, davon 5 echt | nicht aufgenommen, Bedingung 2: a-check prüft Importe und ausgeschriebene Namen je Zone schon; das Gate lehnt `includes` ab |
| Konsist: konkrete Klasse als Konstruktor-Parameter | D: Abhängigkeit von Konkretem statt vom Port | keine | 8, davon 3 Fehltreffer (Wertklassen) | nicht aufgenommen, Bedingung 4: braucht eine Wertklassen-Erkennung; Review, Trigger unten |
| `ElseCaseInsteadOfExhaustiveWhen`, `InstanceOfCheckForException` (typ) | O: Erweiterung ohne Änderung | – | 3 / 2 | nicht aufgenommen, Bedingungen 4 und 5: harmlose Muster, nur mit Typauflösung |
| `UnsafeCast` (typ), `EqualsWithHashCodeExist`, `LateinitUsage` | L, D: Indizien | – | 0 | nicht aufgenommen: null Befunde belegen keine Trennschärfe, und jede Regel kostet Konfiguration, Prüfung und Fixture; `NotImplementedDeclaration` ist die Ausnahme, weil L sonst keinen Träger hat |

Ohne Buchstaben bleiben aus: `ReturnCount`, `ThrowsCount`, `MagicNumber`, `StringLiteralDuplication`,
`DataClassContainsFunctions`, `UtilityClassWithPublicConstructor`, `UseDataClass`, `UnnecessaryInheritance`,
`AbstractClassCanBeInterface`, `MethodOverloading`, `NamedArguments` und die Regeln der Sätze `naming`,
`potential-bugs`, `performance`, `exceptions`, `comments` und `empty-blocks`: Sie messen Stil, Lesbarkeit, Fehlerarten
oder Laufzeit, keinen Grund zur Änderung und keine Abhängigkeitsrichtung. `ReturnCount` und `ThrowsCount` sind
zusätzlich rauschig (`ReturnCount` 17 Befunde bei 2, `ThrowsCount` 23 bei 2). `ForbiddenSuppress` wiederholt
`SOLID-SUP-01` (Konsist) und bleibt aus. Die vier bestehenden Schwellen
([`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) und ihre Ausnahmen bleiben, wie sie sind;
die Ausnahmen laufen nach `tools/repo/solid/ausnahmen.txt` ab.

**Neue Befunde am Bestand:** acht, je ein Paar (Regel, Datei) nach
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag): `NestedBlockDepth` in drei Dateien,
`ComplexCondition` in einer, der Stein in vier. Zwei der Detekt-Paare liegen in Dateien mit schon vorhandener Ausnahme
(`RuleChecker`, `Steuerung`). Gemessen sind die Detekt-Regeln des Berichts (Gradle-Lauf 8,2 bis 8,4 s für neun Regeln
gegen 8,0 s heute); der Satz dieser ADR ist eine Teilmenge davon, der Stein kommt hinzu und wird beim Bau gemessen
(Nr. 5, Punkt 5).

**4. Akzeptierte Negative (O und L).**

- *O, Erweiterung ohne Änderung.* Ob eine Änderung eine Erweiterung ist, hängt davon ab, was der Entwurf als
  Erweiterungspunkt vorsieht; das sieht kein Detekt-, Konsist- oder a-check-Muster, ohne bei jeder `when`-Verzweigung
  über einen versiegelten Typ falsch zu melden (die zwei Detekt-Kandidaten mit Typauflösung meldeten am Bestand nur
  Harmloses). Warum tragbar: Die zwei Stellen, an denen OCP im Produkt hängt —
  Kundenlogik deklarativ statt im Connector
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), `ARCH-NEG-07`) und
  Ports als Erweiterungspunkt — hält `architecture-check` bzw. das Designreview.
- *L, Verhalten außerhalb der Vertragsfälle.* Substituierbarkeit ist eine Eigenschaft des Verhaltens; gezeigt wird sie
  durch die Vertragsfälle des Ports, nicht durch eine Quelltextregel. `NotImplementedDeclaration` fängt nur `TODO()`
  und `NotImplementedError`; eine Verweigerung per `UnsupportedOperationException` oder `error(…)` fängt keine Regel.
  Warum tragbar: Der Bestand trägt keinen Fund (null Befunde der Regel; `override fun … = error(…)` steht nur in
  Testdoubles), und jeder Adapter besteht dieselben Fälle
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), Happy Path); was sie
  nicht abdecken, ist das Review des neuen Adapters. Die a-check-Regel für `UnsupportedOperationException` bleibt aus:
  Sie bräuchte ein Beispiel nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) und Pflege
  für einen Fall, den der Bestand nicht zeigt.

Beide Negative gelten bis zu den Triggern unten; ein Review-Befund zu O oder L ist bisher nicht gemeldet (die Suche
nach `OCP` und `LSP` unter `docs/plan/` außerhalb der ADRs findet keinen Treffer).

**5. Entscheidungen des Operators bei der Annahme.** Diese ADR schlägt vor; sie trifft die folgenden Entscheidungen
nicht. Jede Antwort ändert die Tabelle in Nr. 3 nicht, solange sie den Vorschlag bestätigt; eine abweichende Antwort ist
vor der Annahme in diese Datei einzuarbeiten (sie ist `Proposed`), danach eine Folge-ADR.

1. *Regelsatz.* Vorschlag: die vier Gate-Regeln, `NestedBlockDepth`, `ComplexCondition`, `ComplexInterface`,
   `NotImplementedDeclaration` und der Konsist-Stein. Abweichung vom Bericht, der neun Regeln mit
   `CognitiveComplexMethod` 19 empfiehlt: Sie wiederholt vier Funktionen der zyklomatischen Regel (Bedingung 2) und
   brächte vier weitere Ausnahmen. Der Operator kann sie trotzdem aufnehmen; dann ändert er Bedingung 2 für diese Regel.
2. *Schwellen.* Vorschlag: je Regel die kleinste Schwelle mit höchstens fünf Befunden (Nr. 3). Strenger heißt mehr
   Ausnahmen (zyklomatisch 10: 31 Funde, `LongMethod` 40: 11 Funde); die Zielwerte je Buchstabe des Berichts (§6)
   bleiben Beobachtung und sind keine Schwelle dieser ADR.
3. *Acht neue Ausnahmen.* Vorschlag: befristet bis 2027-03-31 wie die sieben bestehenden, oder die Funktion bzw. Klasse
   wird umgebaut und die Ausnahme entfällt (bei den vier Konstruktoren ist Umbau die eigentliche Antwort). Wie viele
   Ausnahmen insgesamt tragbar sind (heute 7, danach 15), entscheidet der Operator.
4. *Typauflösung.* Vorschlag: nein. Sie kostet 38 s Übersetzen und 17,5 s Analyse, der Modus `light` des Gates liefert
   mit ihr nichts. Ein eigenes Target außerhalb von `make gates` wäre eine eigene Entscheidung.
5. *Spielraum der Laufzeit.* `make solid-check` liegt bei 9,7 bis 10,0 s warm, die neuen Regeln und der Stein setzen
   sich obenauf; die Grenze aus Nr. 2, Bedingung 5, gilt für Detekt allein (3,3 s). Vorschlag: Das Gate bekommt keine
   eigene Grenze; die Wandzeit des Gradle-Laufs wird beim Bau gemessen und im Sensor genannt. Anheben oder Spielraum
   schaffen (etwa Gradle-Start einsparen) bleibt dem Operator.
6. *Konsist-Stein.* Vorschlag: bauen (Parameter eines Dienst-Konstruktors, Schwelle mehr als 9, Datenklassen und
   Kompositionswurzel ausgenommen); die Regel „konkrete Klasse als Abhängigkeit“ nicht.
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
| E — Standardkonfiguration ohne Senkung (tdswire-Linie: `--build-upon-default-config`, nichts abgeschaltet, dazu `CognitiveComplexMethod`, `ComplexInterface`, `NotImplementedDeclaration`) | Kein Auswahlaufwand; keine Schwelle ist je gelockert; erprobte Linie der Referenz; Modus `light` kostet 4,6 s Detekt allein | 1113 Befunde (660 Haupt, 453 Test) und 164 Ausnahmen gegen 7 heute, davon etwa 1000 ohne SOLID-Bezug (`MaxLineLength` 752, `MagicNumber` 212); die Standardkonfiguration trägt auf 16 Regeln eigene Pfadausschlüsse für Tests, die die Prüfung des Gates nicht sieht (sie liest allein `detekt.yml`; die Testzahlen sind eine Untergrenze), und das Gate lehnt `excludes` ab; mit Typauflösung 1168 Befunde, 200 Ausnahmen, 22,9 s Detekt plus 38 s Übersetzen |

B gewinnt gegen A, weil Detekt die Regeln schon liefert und die Aufnahmeregel das Rauschen begrenzt; gegen C, weil die
Richtung der Abhängigkeit bereits a-check prüft und ein Skript ohne Pin ein weiteres Gate begründete; gegen D, weil eine
Regel ohne Buchstaben kein SOLID durchsetzt; gegen E, weil von 1113 Befunden nur 33 SOLID-nah sind
(`CognitiveComplexMethod` 10, `CyclomaticComplexMethod` 9, `LongMethod` 2, `ComplexCondition` 1,
`TooManyFunctions` 11) und 164 Ausnahmen ohne SOLID-Bezug jede Ausnahme entwerten, während B dieselbe Linie an den
SOLID-nahen Stellen mit acht neuen Ausnahmen hält.

**E ist als Stufe nicht verworfen.** B trägt von den 33 SOLID-nahen Funden schon `CyclomaticComplexMethod` 15,
`LongMethod` 60 und `ComplexCondition`; Standardwerte statt der Schwellen aus Nr. 3 (`CognitiveComplexMethod` mit zehn
Befunden, `TooManyFunctions` je Klasse und Objekt mit sechs in Hauptquellen, `CyclomaticComplexMethod` 14 mit neun)
kosten weitere Ausnahmen, und für `TooManyFunctions` je Klasse fehlt der Testpfad-Ausschluss. Einzelne Standard-Regeln
nach den fünf Bedingungen aus Nr. 2 hinzuzunehmen, wo sie SOLID-nah sind, ist eine **Folgestufe** mit eigener ADR, nicht
Teil dieser; ihr Auslöser steht in den Triggern.

## Konsequenzen

- Positiv: `solid-check` nennt je Prinzip, was es hält, und die Lücken (O, L) stehen als Negative mit Trigger da; die
  Schwellen kommen aus einer Messung, nicht aus Gewohnheit.
- Positiv: Kein neuer Pin, kein neues Target; der Detekt-Lauf bleibt ein Durchgang. Der Stempel von
  `fixtures-solid-check` hängt an `detekt.yml`: Die Fixtures laufen nur, wenn die Konfiguration oder der Prüfer sich
  ändert; `make solid-check` selbst kostet je `make gates` die Wandzeit des Detekt-Laufs, unter 10 s
  (Nr. 2, Bedingung 5).
- Negativ: Jede aufgenommene Regel ist ein Indikator; ein Fehlbefund kostet eine höhere Schwelle oder eine befristete
  Ausnahme. Befunde im Bestand brauchen Ausnahmen des Operators, bis der Code umgebaut ist.
- Negativ: S und I bleiben an Zahlen gemessen; eine Klasse mit einem Grund zur Änderung und vielen Funktionen trifft die
  Regel, eine mit vielen Gründen und wenigen Funktionen nicht.
- Folgepflicht: Die Spezifikation führt je aufgenommene Regel mit Schwelle (`NestedBlockDepth`, `ComplexCondition`,
  `ComplexInterface`, Konsist-Stein) eine Kennung im Abschnitt Defaults, fortlaufend ab der nächsten freien nach
  [`SPEC-531`](../../../spec/specification.md#3-defaults-und-konstanten) (`SPEC-182` ist vergeben und gehört nicht
  dazu); `NotImplementedDeclaration` trägt keine Schwelle und steht allein in
  [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix). Diese Regelmatrix führt die Träger der
  Tabelle in Nr. 1, und [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) die
  Regeln statt „Kandidaten“.
- Folgepflicht: `tools/repo/solid-check.sh` bildet jede aufgenommene Regel auf ihre Regel-ID ab (heute verlangt es genau
  vier Regeln), prüft sie als `active: true` genau einmal und lässt sie in `ausnahmen.txt` als `ruleId` zu, der Stein
  eingeschlossen; die Prüfung von `TooManyFunctions` („zählt allein Interfaces“) bleibt. Der Konsist-Stein kommt in den
  Prüfer neben `Suppression`. Die Sensor-Beschreibung
  [`harness/sensors/solid-check.md`](../../../harness/sensors/solid-check.md) (Vertrag, Regeln, Beispiele, Grenze;
  dazu die Tabelle Buchstabe → Träger → offen aus Nr. 1) und die Zeile in
  [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates) §Sensors ziehen im selben Commit nach.
- Folgepflicht: Je aufgenommene Regel mit Schwelle ein Beispiel über der Schwelle (rot) und eines genau auf ihr (ohne
  Befund) in `tools/repo/solid/fixtures/beispiel/` mit Zeile in `erwartet.txt`; für `NotImplementedDeclaration` ein
  rotes und ein grünes Beispiel. Die acht Ausnahmen kommen mit Frist in `ausnahmen.txt`, bevor die Regeln im Gate
  stehen, sonst ist `make gates` rot.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Detekt `2.0.0-alpha.6` über `tools/repo/solid/detekt.yml` | Jede aufgenommene Regel aus Nr. 3 mit ihrer Schwelle; Überschreitung ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |
| Fixture-Satz `fixtures-solid-check`, Stempel nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Je Regel ein Beispiel rot und eines auf der Schwelle; ungültige Konfiguration Exit 2 | `make solid-fixtures` |
| Konsist-Stein im Prüfer (`tools/repo/solid/pruefer`) | Konstruktor einer Dienstklasse mit mehr als 9 Parametern ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |

Die Schwellen der Detekt-Regeln stehen allein in `detekt.yml`, die des Steins im Prüfer; ihre Kennungen führt die
Spezifikation. Eine Quelltextregel für O und die a-check-Regel für L entfallen (Nr. 4).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Review-Report einen Befund zu OCP oder LSP nennt (Messgröße: Treffer der Suche nach `OCP` und `LSP` in den
  Review-Reports; heute keiner): dann bekommt das Negativ in Nr. 4 eine Regel oder ein Verfahren; das gilt auch für
  eine Verweigerung per `UnsupportedOperationException` in einem Adapter;
- eine aufgenommene Regel mehr als fünf gültige Ausnahmen gleichzeitig trägt (Messgröße: Zeilen je `ruleId` in
  `tools/repo/solid/ausnahmen.txt`);
- der Detekt-Lauf des Gates 10 s überschreitet (Messgröße: Wandzeit, warm);
- ein Wechsel des Detekt-Pins eine aufgenommene Regel entfernt oder umbenennt (sichtbar als Exit 2 wegen unbekannter
  Regel);
- die neuen Ausnahmen aus Nr. 3 aufgelöst sind (Messgröße: kein Paar von `NestedBlockDepth`, `ComplexCondition` oder
  des Steins mehr in `tools/repo/solid/ausnahmen.txt`): dann ist die Folgestufe aus Alternative E zu prüfen, Standard-
  Regeln mit SOLID-Bezug einzeln nach Nr. 2 aufzunehmen;
- ein Review einen Verstoß gegen DIP meldet, der eine konkrete Klasse als Konstruktor-Abhängigkeit zeigt (Messgröße:
  Review-Befund mit dieser Form): dann ist der Stein „konkrete Klasse“ mit Wertklassen-Erkennung zu bauen;
- zwei aufeinanderfolgende Reviews je einen SRP- oder ISP-Befund nennen, den keine aufgenommene Regel gemeldet hat:
  dann sind die Kandidaten der Tabelle um eine Regel mit Buchstaben zu erweitern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed: Rahmen und Aufnahmeregel; die Tabelle in Nr. 3 ist ungefüllt | — |
| 2026-12-02 | Tabelle in Nr. 3 aus der Messung gefüllt, Alternative E und die Entscheidungen des Operators in Nr. 5 ergänzt | [Messbericht](belege/0014/solid-messung/README.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
