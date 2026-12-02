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
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md),
[`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung)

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
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) legt die Träger fest. `make solid-check` fährt heute
Detekt mit vier Regeln (`CyclomaticComplexMethod` 15, `LongMethod` 60, `LargeClass` 600, `TooManyFunctions` je Interface
11; [`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) und Konsist mit `SOLID-SUP-01`, über alle
Kotlin-Dateien außer unter `docs/`, `tools/` und `.harness/`, Test- und Hauptquellen gleichermaßen
([Sensor](../../../harness/sensors/solid-check.md)). Der Auftrag des Operators lautet: das **Framework** SOLID fest
machen; Detekt kann mehr.

**Der Operator hat am 2026-12-02 entschieden:** Der Test-Code muss nicht SOLID-fest sein, er wird nicht ausgeliefert;
die Belege unter `docs/plan` sind nur Belege. Und: Zu lange Zeilen kann man nicht gut lesen, `MaxLineLength` ist nicht
nur Stil. Daraus folgen der Geltungsbereich in Nr. 1 und die Zeile „Lesbarkeit“ in Nr. 3. Eine Metrik bleibt ein
Indikator ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)): Ein Fund heißt „hier lohnt ein
Blick“; die fachliche Entscheidung fällt im Review. Die Messungen stehen im
[Messbericht](belege/0014/solid-messung/README.md) und in den [Proben](belege/0076/README.md); die Auszählung für die
Hauptquellen rechnet [`haupt-auszaehlung.sh`](belege/0076/haupt-auszaehlung.sh) aus den Rohdaten
([Ergebnis](belege/0076/haupt-auszaehlung.txt)). **Die Entscheidungen, die ein Mensch trifft, trifft diese ADR nicht:**
Sie stehen in Nr. 5 mit je einer Empfehlung und gelten mit der Annahme; bis dahin bleibt sie `Proposed`.

Vorgaben des Operators wie in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md): ein Gate ausreichend statt perfekt, die einfachste
Form, ein Framework statt Wissenschaft aus Gates; Lücken stehen als akzeptiertes Negativ da. Die Träger in Nr. 3 hängen
an [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md);
die Beispiel-Pflicht stammt aus [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
ADR-0069 ist `Accepted`, ADR-0073 und ADR-0074 sind `Proposed`; ihre Annahme vor dieser ADR ändert keine
Aussage der Tabellen.

## Entscheidung

Wir wählen **Option B: SOLID wird für den ausgelieferten Code des Frameworks fest durchgesetzt, mit weiteren
Detekt-Regeln und einem Konsist-Stein nach einer festen Aufnahmeregel, Schwellen aus der Messung an den Hauptquellen
und `MaxLineLength` als Lesbarkeit.** Kein neues Werkzeug und kein neuer Pin.

**1. Geltungsbereich.** Die SOLID-Menge ist jede Kotlin-Datei unter `blf/` und `iam/`, deren Pfad `/src/main/` enthält
(47 Dateien). Nicht Gegenstand der Schwellen sind:

| Pfad | Grund |
|---|---|
| `src/test/`, `src/durchstich/`, Dateien auf `Test.kt` und `TestBase.kt`, das Testkit `blf/testing/` | Testcode wird nicht ausgeliefert (Entscheidung des Operators) |
| `referenzanwendung/src/main/` | [`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung): kein veröffentlichtes Artefakt, kein Eintrag im BOM; die Komposition gehört zur Anwendung, nicht zum Framework |
| `referenzanwendung/src/messung/` | Messwerkzeug: weder Testcode noch ausgeliefert. Vorbehaltlich Nr. 5, Punkt 8: Die Ausnahmen `AUS-006` und `AUS-007` für `Steuerung.kt` entfallen mit dem Pfad; bei der Option „mitprüfen“ ändern sich diese Zeile, Nr. 3, die Konsequenzen und die Folgepflicht Ausnahmen |
| `docs/`, `tools/`, `.harness/` | wie heute |

Das ist eine **Festlegung des Umfangs, keine Senkung einer Schwelle**; sie ist Gegenstand dieser ADR, weil eine Änderung
des Prüfumfangs nach `AGENTS.md` §3.6 nicht im Review fällt. Sie steht als Mengenbildung in
`tools/repo/solid-check.sh`, nicht als `excludes` in `detekt.yml` (das Gate lehnt `excludes` ab) und nicht als
Ausnahmeliste nach [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag). **Das
Suppression-Verbot `SOLID-SUP-01` gilt unverändert für die bisherige Prüfmenge, also für alle.** Der Konsist-Stein
liest die SOLID-Menge; sein Pfad „ohne `referenzanwendung/`“ entfällt, weil die Menge ihn trägt.

**2. Aufnahmeregel.** Eine Regel kommt in `detekt.yml`, wenn die Messung an den Hauptquellen mit dem gepinnten Detekt
(`2.0.0-alpha.6`) fünf Bedingungen erfüllt:

1. *Buchstabe.* Sie trägt ein Prinzip oder die Lesbarkeit (Nr. 3).
2. *Keine Doppelung.* Sie trifft mindestens eine Stelle, die keine aufgenommene Regel trifft; Regeln mit eigener
   Kennung bekommen für dieselbe Funktion ein eigenes Paar (Regel, Datei).
3. *Trennschärfe.* Höchstens fünf Befunde bei der gewählten Schwelle, der kleinsten, die das hält und keinen Fehlbefund
   trägt. Null Befunde belegen keine Trennschärfe; die Regel kommt dann nur auf, wenn ihr Buchstabe sonst keinen Träger
   in `make gates` hat. Für `MaxLineLength` gilt Nr. 5, Punkt 3.
4. *Echte Fundstellen in Hauptquellen.* Die Fundstellen sind gelesen; ein Fehlbefund (Prädikat, Parser, Abbildung,
   Rahmen aus Ressourcenblöcken, private Hilfsfunktionen) hebt die Schwelle an.
5. *Laufzeit.* Höchstens 0,3 s je Regel und 10 s für das Gate (Nr. 5, Punkt 5); Typauflösung liegt außerhalb.

Testklassen als Fundstellen gibt es nicht mehr; damit entfällt der Ausschlussgrund aus früheren Fassungen für
`TooManyFunctions` je Klasse und `LargeClass`. Eine spätere Anhebung einer Schwelle ist eine Lockerung und braucht eine
ADR (`AGENTS.md` §3.6).

**3. Regelsatz und Träger.** Befunde sind Werte **über** der Schwelle in der SOLID-Menge. Ausnahmen zählt das Gate je
Paar (Regel, Datei) nach [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag). Die fünf
bestehenden `AUS-001` bis `AUS-005` bleiben, zwei weitere entfallen mit dem Pfad.

| Regel (Satz) | Prinzip | Schwelle | Befunde Haupt | Neue Ausnahmen | Ausgang |
|---|---|---|---|---|---|
| `CyclomaticComplexMethod` (`complexity`) | S | 15 | 5 | 0 (4 vorhanden) | im Gate, unverändert ([`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten)) |
| `LongMethod` | S | 44 (heute 60) | 5 | 4 | **verschärft** ([`SPEC-179`](../../../spec/specification.md#3-defaults-und-konstanten)); 60: 1 Befund, 50: 3, 44: 5; gelesen: `ObjectComponent.write` und `DesiredStateRecorder.record` (je 58 Zeilen) führen mehrere Aufgaben, echt |
| `CognitiveComplexMethod` | S, Lesbarkeit | 17 | 4 | 4 | **aufgenommen**: `RuleChecker.typeOf`, `JsonReader.number`, `OrderProcessor.run` wiederholen Stellen der zyklomatischen Regel (eigenes Paar), `RecalculationRunner.claim` ist neu; bei 16 sind es 7 |
| `TooManyFunctions` je Klasse und je Interface | S, I | 11, private Funktionen gezählt (`ignorePrivate: false`) | 3 / 0 | 3 | **aufgenommen**: `RulePackageCatalog` (19: Einreichen, Aktivieren, Zustand, Transaktion, Wiederholung), `ProcessKernel` (18), `PackageApprovals` (12: Parsen und Prüfen von Signaturen), echt; bei 10: 5, `JsonReader` ist ein Parser |
| Konsist-Stein „Konstruktor-Parameter“ | S | mehr als 9 | 4 | 4 | **aufgenommen**: `ObjectComponent` 12, `RecalculationRunner` 12, `ProcessKernel` 11, `RulePackageCatalog` 10; Primärkonstruktor einer Klasse ohne `data`, `enum`, `sealed`, `value`, `abstract` |
| Konsist-Stein „Funktions-Parameter“ | S | mehr als 6 | 2 | 2 | **aufgenommen** statt `LongParameterList` (braucht Typauflösung, im Modus `light` ohne Befund): Parameterdeklarationen sind Syntax; `RecalculationStore.findByCause` und `AssignmentGate.changed` (je 7, ein Parameterobjekt fehlt) |
| `NotImplementedDeclaration` (`exceptions`) | L | keine | 0 | 0 | **aufgenommen**, Bedingung 3 ausgenommen: L hat in `make gates` sonst keinen Träger |
| `MaxLineLength` (`style`) | Lesbarkeit | 120 | 325 in 37 Dateien | Nr. 5, Punkt 3 | **aufgenommen** über den Weg in Punkt 3 |
| `LargeClass` | S | 600 | 0 | 0 | unverändert ([`SPEC-180`](../../../spec/specification.md#3-defaults-und-konstanten)); bei 300 und 350: 0, keine Trennschärfe |
| `NestedBlockDepth` 3 | S | – | 1 | – | nicht aufgenommen, Bedingung 2: `RuleChecker.typeOf`, schon in beiden Komplexitätsregeln |
| `ComplexCondition` 3 | S | – | 1 | – | nicht aufgenommen, Bedingung 4: `PackageJson.parse` prüft eine Byte-Order-Mark, ein Prädikat; bei 4: 0 |
| `ComplexInterface` 4 | I | – | 2 | – | nicht aufgenommen, Bedingung 4: `RecordStore`, `RecalculationStore` sind kohärente Ports; bei 5: 0 |
| `TooManyFunctions` je Objekt 11 | S | – | 3 (private gezählt), 0 (nicht gezählt) | – | nicht aufgenommen, Bedingung 4: `RulePackageReader` (Parser), `ProvisioningRecords` (Abbildung), `OrderStateMachine` (Übergänge) |
| `TooManyFunctions` je Datei | S | – | – | – | nicht aufgenommen, Bedingung 2: die Funktionen einer Datei zählt die Regel je Klasse und Objekt schon |
| `ForbiddenImport`, Konsist „konkrete Klasse“ | D | – | – | – | nicht aufgenommen: a-check trägt D ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)); die Wertklassen-Erkennung fehlt, Review |
| `ReturnCount`, `ThrowsCount`, `SwallowedException`, `TooGenericExceptionCaught` | – | – | 9 / 23 / 24 / 11 (Standardwerte) | – | nicht aufgenommen, Bedingung 1: Fehlerbehandlung, kein Buchstabe; Option in Nr. 5, Punkt 4 |
| `MagicNumber`, `StringLiteralDuplication`, übrige `style`, `naming` | – | – | 90 / – | – | nicht aufgenommen, Bedingung 1: Stil |

**Träger je Prinzip.**

| Prinzip | Träger nach dieser ADR | Offen |
|---|---|---|
| S (SRP) | Detekt: `CyclomaticComplexMethod`, `CognitiveComplexMethod`, `LongMethod`, `LargeClass`, `TooManyFunctions` je Klasse; Konsist-Steine für Parameter; Designreview ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)) | Ob eine Klasse einen Grund zur Änderung hat: Review; Verschachtelung und Bedingungen: Review |
| O (OCP) | Designreview; kein Träger in `make gates` (`ARCH-NEG-07` hat weder Beispiel noch Regel) | akzeptiertes Negativ, Nr. 4 |
| L (LSP) | `NotImplementedDeclaration`; die Port-Contract-Fixtures kommen mit `make contract-test` (heute nicht in `make help`) | Verhalten außerhalb der Vertragsfälle, `UnsupportedOperationException`: akzeptiertes Negativ, Nr. 4 |
| I (ISP) | `TooManyFunctions` je Interface (11); Review | Zuschnitt eines Ports nach Use Case: Review |
| D (DIP) | `make architecture-check` mit a-check allein ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md)) | Abhängigkeiten ohne Import oder Namen im Quelltext; Kopplung an eine konkrete Klasse innerhalb einer Schicht: Review |
| Lesbarkeit | `MaxLineLength` 120, `CognitiveComplexMethod`, Funktions-Parameter | kein SOLID-Buchstabe im engeren Sinn; als Eigenschaft des Frameworks gewollt (Entscheidung des Operators) |

`LongParameterList` bleibt aus (Typauflösung: 38 s Übersetzen, 17,5 s Analyse); den Konstruktor-Teil und den
Funktions-Teil tragen die Steine. Die Zeile „Lesbarkeit“ behauptet kein SOLID: Zu lange Zeilen und schwer lesbare
Funktionen verhindern, dass ein Leser Verantwortungen erkennt; die Regeln stehen deshalb neben den Prinzipien, nicht
unter ihnen. Die Grenze 120 gilt wie im Doku-Gate für Markdown.

**4. Akzeptierte Negative (O und L).** *O:* Ob eine Änderung eine Erweiterung ist, hängt vom Erweiterungspunkt ab, den
der Entwurf vorsieht; das sieht keine Quelltextregel, ohne bei jedem `when` über einen versiegelten Typ falsch zu
melden. Tragbar: Kundenlogik deklarativ statt im Connector und Ports als Erweiterungspunkt hält das Designreview. *L:*
Substituierbarkeit zeigen die Vertragsfälle eines Ports, keine Quelltextregel; `NotImplementedDeclaration` fängt nur
`TODO()` und `NotImplementedError`. Tragbar: Der Bestand trägt keinen Fund; bis die Port-Contract-Fixtures stehen, hält
das Review jeden Adapter gegen den Vertrag seines Ports. Ein Review-Befund zu O oder L ist bisher nicht gemeldet.

**5. Entscheidungen des Operators bei der Annahme.** Diese ADR schlägt vor und trifft sie nicht; eine abweichende
Antwort ist vor der Annahme in diese Datei einzuarbeiten, danach eine Folge-ADR.

1. *Regelsatz.* Vorschlag: die Tabelle in Nr. 3. Option: `CognitiveComplexMethod` weglassen, Folge: vier Ausnahmen
   weniger, aber `RecalculationRunner.claim` ohne Träger.
2. *Zahl der Ausnahmen.* Vorschlag: **22** (5 bestehende, 17 neue: `LongMethod` 4, `CognitiveComplexMethod` 4,
   `TooManyFunctions` je Klasse 3, Konstruktor-Stein 4, Funktions-Stein 2), alle bis 2027-03-31 wie die bestehenden;
   der Umbau der betroffenen Funktionen ist die eigentliche Antwort. Jede Zeile trägt ein `reviewIssue`
   (Folgepflicht). Option: Schwellen anheben, bis weniger Ausnahmen bleiben, Folge: Strenge sinkt (Cyclomatic 16: 4
   Funde, `LongMethod` 50: 3, Cognitive 19: 3).
3. *`MaxLineLength` 120, Weg der Einführung.* 325 Befunde in 37 Dateien, größte `RulePackageCatalog` 35,
   `PostgresStores` 30, `KeycloakTarget` 28, `PackageApprovals` 25, `OrderProcessor` 23. Das sind als Ausnahmen je
   Datei 37 Paare, zu viele, als dass die Zahl noch etwas aussagte; `solid-check` kennt keine Stufe „melden, nicht
   blockieren“ und bekommt keine. Optionen: (1) ein einmaliger Umbruch-Slice vor dem Einschalten: Umbruch von Hand
   durch einen Implementer oder mit einem kleinen Skript (ktlint ist nicht gepinnt, Detekt formatiert nicht), ohne
   Verhalten zu ändern, Beleg: Tests grün und der Bytecode der Hauptquellen unverändert außer Zeilennummern; die Regel
   kommt mit dem Slice in `detekt.yml`, null Ausnahmen; (2) die Regel sofort, 37 Ausnahmen mit Frist 2027-03-31
   (59 Ausnahmen insgesamt, der Trigger „mehr als fünf je Regel“ schlägt am ersten Tag an); (3) wie (1), aber die Regel
   erst nach dem Umbau-Slice als eigener Schritt, bis dahin hält das Review die Grenze und nichts im Gate. **Empfehlung:
   (1)**: Die Zahl ist ein einmaliger mechanischer Umbau, und eine Regel ohne Ausnahmen bleibt aussagekräftig; (3)
   unterscheidet sich nur darin, dass die Regel einen Schritt später kommt.
4. *Fehlerbehandlung.* `ReturnCount`, `ThrowsCount`, `SwallowedException`, `TooGenericExceptionCaught` zählen Wächter-
   Returns und Fehlerarten, keine Verantwortung. Empfehlung: nicht aufnehmen. Option: als eigene Folgestufe mit eigener
   ADR, Folge: 9, 23, 24 und 11 Befunde in den Hauptquellen bei Standardwerten, also viele Ausnahmen.
5. *Laufzeit.* Die Grenze von 10 s gilt für `make solid-check` (Median von fünf warmen Läufen auf dem Rechner des
   Bauenden, mit Kernzahl und Last). Werte: Messbericht 9,7 bis 10,0 s, Nachschau 7,0 s, diese ADR 8,3 s
   ([Läufe](belege/0076/laufzeit.txt)); Detekt liest künftig 47 statt 86 Dateien, gemessen ist das nicht.
   Empfehlung: die Grenze bleibt, der Bau misst mit und ohne die neuen Regeln und legt dem Operator einen Wert
   darüber vor.
6. *Typauflösung und ktlint.* Empfehlung: nein, beides. Typauflösung kostet 38 s Übersetzen und 17,5 s Analyse; ktlint
   liegt weder im Cache noch in den Prüfsummen und prüft Format, kein SOLID.
7. *Konsist-Steine.* Empfehlung: bauen (Konstruktor und Funktion). Die Regel „konkrete Klasse als Abhängigkeit“ nicht.
8. *Prüfmenge.* Der Operator hat Testquellen am 2026-12-02 herausgenommen (Alternativen F und G, verworfen); offen
   ist allein `referenzanwendung/src/messung/`. Empfehlung: **heraus**, mit Streichung von `AUS-006` und `AUS-007`;
   das Werkzeug wird nicht ausgeliefert und ist kein Framework, und eine Ausnahme für eine Datei außerhalb der Menge
   endet nach [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) mit Exit 2. Option:
   mitprüfen, solange `AUS-006` und `AUS-007` dort liegen. Befunde (Standardwerte): Haupt 504, Messwerkzeug 138, Test
   453, dazu 18 in `referenzanwendung/src/main/`; SOLID-nah 23 / 5 / 5; die 16 Befunde der Empfehlung des
   Messberichts: Haupt 11, Messwerkzeug 5, Test 0; die 8 Befunde des Gates heute: Haupt 6, Messwerkzeug 2. Mitprüfen
   brächte die Regeln aus Nr. 3 auf das Messwerkzeug: die fünf SOLID-nahen Befunde (`Steuerung`, `Pruefung`) und 53
   `MaxLineLength`.

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| A — Nichts hinzufügen, das Gate ehrlich benennen | Kein Aufwand, keine Ausnahmen | Der Auftrag „Framework SOLID fest“ bleibt unerfüllt; der Name `solid-check` verspricht mehr, als vier Schwellen halten |
| **B — Weitere Regeln und Steine für die Hauptquellen nach Aufnahmeregel, Lesbarkeit als eigene Zeile** | Kein neues Werkzeug; jede Regel hat Buchstaben und Messung; Strenge dort, wo ausgeliefert wird; 22 statt 164 Ausnahmen | Pflege je Regel in Konfiguration, Skript, Sensor-Doku, Fixture; Befunde sind Indikatoren; ein Umbau der Zeilenlängen |
| C — Kopplungsmetrik als eigenes Skript | Misst D und S näher am Prinzip | Eigener Prüfer ohne Pin, eigene Fixtures und Schwellen; a-check deckt die Richtung ab |
| D — Alle Regeln von `complexity` und `style` | Kein Auswahlaufwand | Hunderte Ausnahmen für Regeln ohne Buchstaben |
| E — Standardkonfiguration ohne Senkung | Kein Auswahlaufwand, nie eine Schwelle gelockert | 1113 Befunde über 86 Dateien mit rund 14 000 Zeilen der Prüfmenge des Gates (Arbeitsbäume zählen nicht), davon 752 `MaxLineLength`, 212 `MagicNumber`, 33 SOLID-nah; 164 Ausnahmen |
| F — Testquellen wie Hauptquellen | Ein Maß für alles | Test-Code wird nicht ausgeliefert: 453 Befunde in Tests, 39 `FunctionNaming`, 358 `MaxLineLength`; Tests tragen viele `@Test`-Funktionen; verworfen vom Operator |
| G — Testquellen ohne Komplexitäts- und Größenregeln | Suppression und Zeilenlänge gelten auch dort | Eine zweite Konfiguration und Prüfmenge für wenig Nutzen (Test: 5 SOLID-nahe Befunde); verworfen vom Operator |

B gewinnt gegen A, weil Detekt die Regeln schon liefert; gegen C, weil a-check die Richtung prüft; gegen D, weil eine
Regel ohne Buchstaben kein SOLID durchsetzt; gegen F und G, weil der Operator Testcode herausnimmt (Nr. 1).

**E in drei Sätzen.** Die 1113 Befunde stammen von 86 Dateien mit rund 14 000 Zeilen und sind zu 87 Prozent
Zeilenlänge und Magic Numbers; Hauptquellen allein (`blf/`, `iam/`) tragen 504 davon, SOLID-nah 23. E ist als
Hauptentscheidung verworfen, weil `MagicNumber` und die Fehlerbehandlung keinen Buchstaben tragen; was von E einen
Buchstaben hat, steht in Nr. 3 (`CognitiveComplexMethod`, `TooManyFunctions`, `MaxLineLength`). Der Rest ist die Option
in Nr. 5, Punkt 4.

## Konsequenzen

- Positiv: Das Framework trägt SOLID-Schwellen an dem, was ausgeliefert wird; jede Lücke (O, L) steht als Negativ da.
  Der Detekt-Lauf bleibt ein Durchgang; der Stempel von `fixtures-solid-check` hängt an `detekt.yml` und dem Prüfer.
- Negativ: 17 neue Ausnahmen bis 2027-03-31 und je nach Punkt 3 ein Umbruch-Slice; Fehlbefunde kosten eine höhere
  Schwelle oder eine Ausnahme. Tests tragen keine Schwelle mehr; `LargeClass`, `TooManyFunctions` und Zeilenlänge sehen
  sie nicht.
- Folgepflicht Spezifikation: [`SPEC-179`](../../../spec/specification.md#3-defaults-und-konstanten) auf 44,
  [`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten) um die Klasse (11, private gezählt);
  Kennungen im Abschnitt Defaults für `CognitiveComplexMethod` 17, die zwei Steine und `MaxLineLength` 120 (fortlaufend
  ab der nächsten freien nach [`SPEC-531`](../../../spec/specification.md#3-defaults-und-konstanten)); die Prüfmenge
  in [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) und
  [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) mit der Zeile „Lesbarkeit“. Das ist keine
  Änderung des Lastenhefts.
- Folgepflicht Prüfer: `tools/repo/solid-check.sh` bildet die SOLID-Menge (Detekt, Steine, Ausnahmen-Scope) getrennt von
  der Menge für `SOLID-SUP-01`, kennt jede aufgenommene Regel als `ruleId`, liest `style:` und `exceptions:`
  (`NotImplementedDeclaration` unter `style:` bricht Detekt ab) und verlangt `TooManyFunctions` je Klasse und Interface
  mit `ignorePrivate: false`; `detekt.yml` trägt die Schwellen. Die Sensor-Beschreibung
  [`harness/sensors/solid-check.md`](../../../harness/sensors/solid-check.md) („Test- und Hauptquellen gleichermaßen“)
  und die Zeile in [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates) §Sensors ziehen im selben
  Commit nach.
- Folgepflicht Beispiele: je Regel und je Stein ein rotes Beispiel und eines auf der Schwelle in
  `tools/repo/solid/fixtures/beispiel/` mit Zeile in `erwartet.txt`; ein Beispiel, dass `src/test/` nicht zählt und
  `SOLID-SUP-01` dort schon.
- Folgepflicht Ausnahmen: `AUS-006` und `AUS-007` entfallen; die 17 neuen Zeilen kommen mit Frist in `ausnahmen.txt`,
  bevor die Regeln im Gate stehen; jede trägt ein `reviewIssue`, das auf einen Plan der Umbauten zeigt (die Nummer
  vergibt der Planner), sonst Exit 2.
- Folgepflicht Umbruch: Je nach Punkt 3 ein Slice, der 325 Zeilen in 37 Dateien umbricht; der Planner schneidet ihn.
- Folgepflicht Laufzeit: Der Bau misst die Wandzeit mit und ohne die neuen Regeln (Median von fünf) und trägt sie in
  den Sensor ein.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Detekt `2.0.0-alpha.6` über `tools/repo/solid/detekt.yml`, SOLID-Menge | Jede Regel aus Nr. 3 mit ihrer Schwelle; Überschreitung ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |
| Konsist-Steine im Prüfer (`tools/repo/solid/pruefer`), SOLID-Menge | Konstruktor mit mehr als 9, Funktion mit mehr als 6 Parametern ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |
| Konsist `SOLID-SUP-01`, bisherige Prüfmenge | Inline-Suppression ist ein Befund | `make solid-check` |
| Fixture-Satz `fixtures-solid-check`, Stempel nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Je Regel ein Beispiel rot und eines auf der Schwelle; Pfade außerhalb der SOLID-Menge ohne Befund; ungültige Konfiguration Exit 2 | `make solid-fixtures` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Review-Report einen Befund zu OCP oder LSP nennt (Messgröße: ein Finding in der Findings-Tabelle, das Code als
  Verstoß gegen OCP oder LSP benennt; heute keines): dann bekommt das Negativ in Nr. 4 eine Regel;
- eine aufgenommene Regel mehr als fünf gültige Ausnahmen gleichzeitig trägt (Messgröße: Zeilen je `ruleId` in
  `tools/repo/solid/ausnahmen.txt`);
- `make solid-check` 10 s überschreitet (Messgröße: Median von fünf warmen Läufen mit Kernzahl und Last): dann
  entscheidet der Operator;
- ein Target `contract-test` mit Port-Contract-Fixtures in `make gates` steht (Messgröße: die Zeile in `make help` mit
  „in gates“): dann prüft eine Folge-ADR, ob `NotImplementedDeclaration` entfällt;
- ein Beispiel für `ARCH-NEG-07` in `make architecture-fixtures` steht: dann führt die Zeile O diesen Träger;
- ein Wechsel des Detekt-Pins eine aufgenommene Regel entfernt oder umbenennt (sichtbar als Exit 2);
- die 17 neuen Ausnahmen aufgelöst sind (Messgröße: kein Paar der neuen Regeln mehr in `ausnahmen.txt`): dann ist die
  Fehlerbehandlung (Nr. 5, Punkt 4) zu prüfen;
- ein Review einen Verstoß gegen DIP meldet, der eine konkrete Klasse als Konstruktor-Abhängigkeit zeigt: dann ist der
  Stein „konkrete Klasse“ zu bauen;
- ein Review einen SOLID-Befund in Testcode oder im Messwerkzeug nennt, den die Schwellen gemeldet hätten (Messgröße:
  Review-Befund mit dieser Form): dann ist der Geltungsbereich in Nr. 1 neu zu prüfen;
- zwei aufeinanderfolgende Reviews je einen SRP- oder ISP-Befund nennen, den keine aufgenommene Regel gemeldet hat:
  dann ist der Regelsatz um eine Regel mit Buchstaben zu erweitern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed: Rahmen, Aufnahmeregel, Tabelle aus der Messung, Alternative E, Entscheidungen des Operators | [Messbericht](belege/0014/solid-messung/README.md) |
| 2026-12-02 | Befunde von Review und Nachschau eingearbeitet (Gruppe von `NotImplementedDeclaration`, Träger von O und L, Bezugsrechner der 10 s, Schwelle des Steins) | [Review-Report](../../reviews/2026-12-02-adr-0076.md), [Nachschau](../../reviews/2026-12-02-adr-0076-nachschau.md), [Läufe](belege/0076/laufzeit.txt) |
| 2026-12-02 | Entscheidung des Operators: Geltungsbereich Hauptquellen des Frameworks, Testcode nicht Gegenstand, `MaxLineLength` als Lesbarkeit; Regelsatz und Ausnahmen neu aus den Hauptquellen, ADR gekürzt | [Auszählung](belege/0076/haupt-auszaehlung.txt) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
