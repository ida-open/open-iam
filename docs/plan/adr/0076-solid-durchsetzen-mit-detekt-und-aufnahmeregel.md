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
(`detekt-rules-complexity`, `detekt-rules-style`). Welche Regel am Bestand trennscharf ist, sagt erst eine Messung mit
dem gepinnten Detekt; sie entsteht außerhalb dieser ADR als Messbericht unter `belege/0014/solid-messung/` und füllt
die Tabelle in Nr. 3. **Diese ADR entscheidet den Rahmen, nicht die Schwellen:** die Träger je Prinzip, die Regel, nach
der eine Detekt-Regel ins Gate kommt, und die Form der Durchsetzung. Sie bleibt `Proposed`, bis die Tabelle gefüllt und
reviewt ist.

Vorgaben des Operators wie in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md): ein Gate ausreichend statt perfekt, die einfachste
Form, ein Framework statt 80 % der Zeit mit Gates; Lücken stehen als akzeptiertes Negativ da, nicht als
Gate-Versprechen. Ein Gate, das „SOLID“ heißt, aber Größe und Verschachtelung prüft, behauptet mehr, als es hält;
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) hält fest, dass Größen- und Komplexitätsgrenzen
Indikatoren sind und die fachliche Entscheidung im Review fällt.

Die Kosten tragen drei Größen: Detekt läuft in einem Durchgang über die Prüfmenge, jede weitere Regel kostet einen
Bruchteil davon; `make solid-check` läuft über die Projektquellen nie gestempelt; der Fixture-Satz
`fixtures-solid-check` liest allein den Prüfer (`detekt.yml`, `pruefer/`, Fixtures, Skripte) und fährt nach
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) nur bei dessen Änderung.

## Entscheidung

Wir wählen **Option B: weitere Detekt-Regeln nach einer festen Aufnahmeregel, mit Schwellen aus der Messung am
Bestand, und die Träger-Tabelle als ehrliche Aussage, was `solid-check` hält und was nicht**. Kein neues Werkzeug und
kein neuer Pin; Detekt, Konsist und a-check laufen bereits.

**1. Träger je Prinzip.** Die Spalte „Offen“ ist für O und L ein akzeptiertes Negativ (Nr. 4), für S, I und D
Review-Gegenstand.

| Prinzip | Träger heute und nach dieser ADR | Offen |
|---|---|---|
| S (SRP) | Detekt in `make solid-check`: Funktion (`CyclomaticComplexMethod`, `LongMethod`), Klasse (`LargeClass`) und die Regeln aus Nr. 3 mit Buchstabe S; Designreview nach [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) | Ob eine Klasse einen Grund zur Änderung hat: fachlich, Review. Größe ist Indikator |
| O (OCP) | `make architecture-check`, soweit eine Regel es trägt (Kundenlogik nicht im Connector, `ARCH-NEG-07`); sonst Review | Erweiterung ohne Änderung: akzeptiertes Negativ, Nr. 4 |
| L (LSP) | Port-Contract-Fixtures (`SOLID-LSP-01`; ein Target `contract-test` führt `make help` heute nicht, die Fixtures prüfen die Adapter mit ihren Tests); a-check `constructs` auf Verweigerung des Vertrags nach Nr. 3 | Verhalten außerhalb der Vertragsfälle: akzeptiertes Negativ, Nr. 4 |
| I (ISP) | Detekt `TooManyFunctions` je Interface (11); Regeln aus Nr. 3 mit Buchstabe I; Review | Ob ein Port use-case-orientiert geschnitten ist: Review |
| D (DIP) | `make architecture-check` mit a-check allein ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md)): Allowlists der Build-Dateien, Importe, Textmuster je Schicht | Abhängigkeiten, die kein Import und kein Name im Quelltext zeigt (Bytecode, Reflexion); Kopplung innerhalb einer Schicht an eine konkrete Klasse: Review |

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
   Messung wie im Bericht beschrieben); die Grenze gilt für die Summe, nicht je Regel.

Befunde, die eine aufgenommene Regel am Bestand trotzdem trägt (höchstens fünf je Regel), deckt eine Ausnahme nach
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) mit Frist, Begründung und
Genehmigung des Operators; **wie viele Ausnahmen insgesamt tragbar sind, entscheidet der Operator** bei der Annahme
dieser ADR, diese ADR setzt keine Zahl. Eine Regel, die die Bedingungen nicht erfüllt, steht in der Tabelle mit ihrem
Grund als „nicht aufgenommen“; eine Stufe „melden, nicht blockieren“ gibt es nicht, weil `solid-check` keine führt und
sie eine eigene Mechanik wäre. Eine spätere Anhebung einer aufgenommenen Schwelle ist eine Lockerung und braucht eine
ADR (`AGENTS.md` §3.6); die Schwellen der Tabelle sind vor der Annahme noch keine.

**3. Kandidaten und Ausgang.** Die Tabelle ist die Vorlage; die Spalten „Schwelle“, „Befunde“ und „Ausgang“ füllt der
Messbericht, die Zeilen der Gruppe „Buchstabe trägt“ sind mit Buchstabe und Begründung entschieden. Stand dieser
Fassung: **ungefüllt**.

| Regel (Detekt `2.0.0-alpha.6`, Satz) | Buchstabe und Grund | Schwelle | Befunde | Ausgang |
|---|---|---|---|---|
| `TooManyFunctions` je Klasse, Objekt und Datei (`complexity`) | S: viele Funktionen einer Klasse sind viele Gründe zur Änderung | offen | offen | offen |
| `LongParameterList` mit `constructorThreshold`, `functionThreshold` (`complexity`) | S: ein Konstruktor mit vielen Kollaborateuren trägt mehrere Verantwortungen | offen | offen | offen |
| `CognitiveComplexMethod` (`complexity`) | S: Funktion trägt mehr, als ein Leser auf einmal hält; Doppelung zu `CyclomaticComplexMethod` ist zu belegen | offen | offen | offen |
| `NestedBlockDepth` (`complexity`) | S: Verschachtelung zeigt Verantwortungen in einer Funktion | offen | offen | offen |
| `ComplexCondition` (`complexity`) | S: Bedingung mit vielen Teilen zeigt eine Entscheidung, die eine eigene Stelle verdient | offen | offen | offen |
| `ComplexInterface` (`complexity`) | I: breite Schnittstelle; Doppelung zu `TooManyFunctions` je Interface ist zu belegen | offen | offen | offen |
| a-check `constructs`: `UnsupportedOperationException`, `NotImplementedError`, `TODO(` in Hauptquellen der Adapter | L: ein Adapter, der eine Operation des Ports verweigert, ist nicht gegen seinen Port tauschbar | offen | offen | offen |

Ohne Buchstaben bleiben aus: `ReturnCount`, `ThrowsCount`, `MagicNumber`, `StringLiteralDuplication`,
`DataClassContainsFunctions`, `UtilityClassWithPublicConstructor`, `UseDataClass`, `UnnecessaryInheritance`,
`AbstractClassCanBeInterface`, `MethodOverloading`, `NamedArguments` und die Regeln der Sätze `naming`,
`potential-bugs`, `performance`, `exceptions`, `comments` und `empty-blocks`: Sie messen Stil, Lesbarkeit, Fehlerarten
oder Laufzeit, keinen Grund zur Änderung und keine Abhängigkeitsrichtung. `ForbiddenSuppress` wiederholt
`SOLID-SUP-01` (Konsist) und bleibt aus. Die vier bestehenden Schwellen
([`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)) und ihre Ausnahmen bleiben, wie sie sind;
die Ausnahmen laufen nach `tools/repo/solid/ausnahmen.txt` ab.

**4. Akzeptierte Negative (O und L).**

- *O, Erweiterung ohne Änderung.* Ob eine Änderung eine Erweiterung ist, hängt davon ab, was der Entwurf als
  Erweiterungspunkt vorsieht; das sieht kein Detekt-, Konsist- oder a-check-Muster, ohne bei jeder `when`-Verzweigung
  über einen versiegelten Typ falsch zu melden. Warum tragbar: Die zwei Stellen, an denen OCP im Produkt hängt —
  Kundenlogik deklarativ statt im Connector
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), `ARCH-NEG-07`) und
  Ports als Erweiterungspunkt — hält `architecture-check` bzw. das Designreview.
- *L, Verhalten außerhalb der Vertragsfälle.* Substituierbarkeit ist eine Eigenschaft des Verhaltens; gezeigt wird sie
  durch die Vertragsfälle des Ports, nicht durch eine Quelltextregel. Die Regel nach Nr. 3 fängt nur die offene
  Verweigerung. Warum tragbar: Jeder Adapter besteht dieselben Fälle
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), Happy Path), und was
  sie nicht abdecken, ist das Review des neuen Adapters.

Beide Negative gelten bis zu den Triggern unten; ein Review-Befund zu O oder L ist bisher nicht gemeldet (die Suche
nach `OCP` und `LSP` unter `docs/plan/` außerhalb der ADRs findet keinen Treffer).

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| A — Nichts hinzufügen, das Gate ehrlich benennen (Größe und Komplexität als Indikatoren, SOLID im Review) | Kein Aufwand, keine Ausnahmen, kein Laufzeitzuwachs | Der Auftrag „SOLID durchsetzen“ bleibt unerfüllt; der Name `solid-check` verspricht mehr, als vier Schwellen halten; S und I bleiben nur an Größe gemessen |
| **B — Weitere Detekt-Regeln nach Aufnahmeregel, Träger-Tabelle, O und L als akzeptiertes Negativ** | Kein neues Werkzeug; Detekt läuft ohnehin; jede Regel hat Buchstaben und Messung; wenige Ausnahmen; der Stempel hält die Fixtures billig | Pflege einer Regel je Schwelle in Konfiguration, Skript, Sensor-Doku und Fixture; Befunde sind Indikatoren, jeder Fehlbefund kostet Review oder Ausnahme |
| C — Kopplungsmetrik als eigenes Skript (Fan-in/Fan-out je Paket, Zusammenhalt von Klassen) | Misst D und S näher am Prinzip als Zeilen und Zweige | Eigener Prüfer ohne Pin und ohne Gate-Geschichte; eigene Fixtures, eigene Schwellen, eigene Fehlbefunde; widerspricht „ein Gate ausreichend statt perfekt“; a-check deckt die Richtung bereits |
| D — Alle Regeln der Sätze `complexity` und `style` einschalten | Kein Auswahlaufwand; maximale Abdeckung | Hunderte Befunde und Ausnahmen für Regeln ohne Buchstaben; die Ausnahmen verlieren ihre Aussage; Laufzeit unbekannt |

B gewinnt gegen A, weil Detekt die Regeln schon liefert und die Aufnahmeregel das Rauschen begrenzt; gegen C, weil die
Richtung der Abhängigkeit bereits a-check prüft und ein Skript ohne Pin ein weiteres Gate begründete; gegen D, weil eine
Regel ohne Buchstaben kein SOLID durchsetzt.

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
- Folgepflicht: Die Spezifikation führt je aufgenommene Regel eine Kennung mit Schwelle im Abschnitt Defaults, nach
  [`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten) fortlaufend aus der Vergabe der Spezifikation;
  `SPEC-182` ist bereits vergeben. [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) führt die
  Träger der Tabelle in Nr. 1 und
  [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)
  die Regeln statt „Kandidaten“.
- Folgepflicht: `tools/repo/solid-check.sh` bildet jede aufgenommene Regel auf ihre Regel-ID ab, prüft sie als
  `active: true` genau einmal und lässt sie in `ausnahmen.txt` als `ruleId` zu; die Prüfung von `TooManyFunctions`
  („zählt allein Interfaces“) wird an die aufgenommene Schwelle je Klasse angepasst. Die Sensor-Beschreibung
  [`harness/sensors/solid-check.md`](../../../harness/sensors/solid-check.md) (Vertrag, Regeln, Beispiele, Grenze)
  und die Zeile in [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates) §Sensors ziehen im selben
  Commit nach.
- Folgepflicht: Je aufgenommene Regel ein Beispiel über der Schwelle (rot) und eines genau auf ihr (ohne Befund) in
  `tools/repo/solid/fixtures/beispiel/` mit Zeile in `erwartet.txt`; für die a-check-Regel ein Beispiel nach
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Detekt `2.0.0-alpha.6` über `tools/repo/solid/detekt.yml` | Jede aufgenommene Regel aus Nr. 3 mit ihrer Schwelle; Überschreitung ohne gültige Ausnahme ist ein Befund (Exit 1) | `make solid-check` |
| Fixture-Satz `fixtures-solid-check`, Stempel nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Je Regel ein Beispiel rot und eines auf der Schwelle; ungültige Konfiguration Exit 2 | `make solid-fixtures` |
| a-check (`.a-check.yml`), nur wenn die Regel aufgenommen ist | Verweigerung des Port-Vertrags in Adaptern (L) | `make architecture-check`, `make architecture-fixtures` |

Die Schwellen stehen allein in `detekt.yml`; ihre Kennungen führt die Spezifikation.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Review-Report einen Befund zu OCP oder LSP nennt (Messgröße: Treffer der Suche nach `OCP` und `LSP` in den
  Review-Reports; heute keiner): dann bekommt das Negativ in Nr. 4 eine Regel oder ein Verfahren;
- eine aufgenommene Regel mehr als fünf gültige Ausnahmen gleichzeitig trägt (Messgröße: Zeilen je `ruleId` in
  `tools/repo/solid/ausnahmen.txt`);
- der Detekt-Lauf des Gates 10 s überschreitet (Messgröße: Wandzeit, warm);
- ein Wechsel des Detekt-Pins eine aufgenommene Regel entfernt oder umbenennt (sichtbar als Exit 2 wegen unbekannter
  Regel);
- zwei aufeinanderfolgende Reviews je einen SRP- oder ISP-Befund nennen, den keine aufgenommene Regel gemeldet hat:
  dann sind die Kandidaten der Tabelle um eine Regel mit Buchstaben zu erweitern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed: Rahmen und Aufnahmeregel; die Tabelle in Nr. 3 ist ungefüllt | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
