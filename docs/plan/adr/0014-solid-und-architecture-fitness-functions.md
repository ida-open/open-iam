# ADR-0014: SOLID und Architecture Fitness Functions

**Status:** Accepted

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[ADR-0001](0001-hexagonale-kotlin-module.md), [ADR-0012](0012-maven-modularisierung-bom-versionierung.md),
[ADR-0008](0008-generischer-framework-kern.md)

**Schärft:** [`ARC-033`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-034`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-036`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-20.a`](../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions),
[`LH-FA-21.a`](../../../spec/specification.md#lh-fa-21a--gemeinsame-port-contracts-und-abi-gate),
[`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record),
[`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture),
[`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-179`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-180`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-063`](../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag),
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus)

## Kontext

[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
verlangt eine hexagonale Schichtung mit prüfbarer Abhängigkeitsrichtung,
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) eine
Prüfung von Modulgrenzen und Zyklen, die Pull Requests blockiert, mit befristeten, begründeten Ausnahmen.
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) fordert durchsetzbare
Architektur- und SOLID-Regeln (die Schwellwerte führt die Spezifikation als Anfangswerte,
[`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten)),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) gemeinsame
Port-Contracts und einen API-Vergleich für jedes veröffentlichte Adapter-Modul.

Die Spezifikation legt fest, was die Gates prüfen und wie sie an ihren Randformen entscheiden: Regel-ID und Befundform
([`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record)), Modulgraph und verbotene
Kernabhängigkeiten ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)),
Heuristiken und DesignReview ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)),
Contract-Fixtures ([`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)), ABI-Vertrag
([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)), Ausnahmevertrag
([`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)), Berichtsform und Verhalten bei
fehlendem Werkzeug ([`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)), Negativfälle
([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) und die Regelmatrix mit Nachweis
und Gate je Prinzip, darunter `SOLID-SUP-01` ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)).
Detekt, Konsist und ArchUnit führen
[`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) und
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) als Kandidaten; Schwellwerte stehen versioniert
in der Toolkonfiguration ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)).

Dass jeder Port öffentlich, versioniert und über Vertragsfälle prüfbar ist, gibt
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) vor; eine eigene Entscheidung
zum Erweiterungsmodell
([`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten))
gibt es deshalb nicht.

Kein einzelnes Werkzeug deckt diese Anforderungen ab. Keines der im Folgenden genannten Werkzeuge ist im Repository
gepinnt oder mit einem Beleg erprobt; was diese ADR über ihr Verhalten sagt, ist eine Annahme, die vor der Einführung
am gepinnten Stand zu prüfen ist. Der Importprüfer a-check wertet die Importe der Kotlin- und
Java-Quellen gegen hexagonale Schichtregeln aus einer Konfigurationsdatei `.a-check.yml` aus, läuft als Docker-Image
ohne Netzzugriff und meldet Befunde als Text der Form `pfad:zeile: regel: meldung` mit Exit 0 (keine Befunde), 1
(Befunde) oder 2 (Konfigurations- oder Nutzungsfehler); es liest Importe text-heuristisch, kennt keine Gradle-Semantik
und prüft weder Zyklen im Modulgraph noch Bytecode (Annahme, auch zu Ausgabe, Exit-Codes, Regelnamen, Image und
Netzbedarf; die Lücke bei Zyklen zeigt `ARCH-NEG-02`,
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)). Zyklen und Projektkanten liefert
der Gradle-Projektgraph, Abhängigkeiten im Bytecode liefert ArchUnit, Komplexität und Größe liefert Detekt,
Strukturregeln für Kotlin-Schnittstellen liefert Konsist; Verhalten von Adaptern (Fehler, Retry, Idempotenz) ist keine
Strukturfrage und nur über gemeinsame Fixtures prüfbar, und die fachliche Beurteilung bleibt beim Review.

## Entscheidung

Wir wählen **kombinierte Fitness Functions, gemeinsame Contract-Tests und verbindliche Designreviews**.

SOLID wird als überprüfbares Architekturprinzip behandelt; jede Prüfklasse hat einen Träger, der sie prüfen kann:

- Gradle-Projektgraph: gerichteter Modulgraph, Projektkanten, Zyklen und verbotene Abhängigkeiten des Kerns.
- a-check: hexagonale Schichtregeln über die Importe der Kotlin- und Java-Quellen, darunter der Import von Adapter-,
  Framework- und IAM-Modulen im generischen Kern, wenn die Konfiguration den Kern als Schicht mit der Rolle `domain` und
  die IAM-Module als Schichten mit der Rolle `app`, `port` oder `adapter` ohne erlaubte Kante vom Kern zu ihnen führt
  (Regeln `core-impurity` und `wrong-direction`).
- ArchUnit: Import- und Schichtregeln im Bytecode.
- Detekt und Konsist: Heuristiken und Strukturregeln für `make solid-check`. Überschreitet Code einen Schwellwert aus
  [`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
  [`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten) in der Toolkonfiguration, ist das ein Befund,
  und das Gate schlägt fehl, außer eine Ausnahme nach
  [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) deckt die Stelle
  ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)). Ein Befund ist ein
  Indikator, kein Beweis eines SOLID-Verstoßes, und ein bestandenes Gate ersetzt das Designreview nicht.
- Gemeinsame Adapter-Contract-Tests: identische fachliche Fixtures gegen jeden Adapter eines Ports.
- Kotlin/JVM-ABI-Diff: Vergleich der öffentlichen Maven-APIs mit dem letzten freigegebenen Release.
- Verbindliche Designreviews bei neuen öffentlichen Ports, Modulen und komplexen Komponenten
  ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)).

`make architecture-check` führt a-check, die Gradle-Projektgraph-Prüfung und ArchUnit aus und überführt die Befunde in
die Berichtsform von [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports): JUnit XML und
maschinenlesbarer JSON-Report mit Regel-ID, betroffener Komponente (Modul), Datei, Ergebnis und Ausnahme-ID. Bei einem
a-check-Befund folgt die Datei aus der Befundzeile und das Modul aus der Schicht- und Pfadzuordnung der
a-check-Konfiguration. Regel-ID ist nicht der Regelname von a-check: Der Überführungsschritt bildet jeden Befund aus
Regelname und Rollen der beteiligten Schichten auf die Kennung `HEX-01` bis `HEX-06` der verletzten Regel ab
([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3, Prüfungen und Fixtures:
Nr. 4). Ein Befund ohne Zuordnung ist ein ungültiger Prüfaufbau und damit ein Werkzeugfehler
([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4). Befunde, die
a-check nicht liefert (Zyklen, Bytecode), kommen aus Gradle und ArchUnit in denselben Bericht.

Das Exit-Verhalten von a-check wird auf die Gate-Semantik nach
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4 abgebildet:
a-check-Exit 1 ist ein Befund, a-check-Exit 2 (Konfigurations- oder Nutzungsfehler) ein Werkzeugfehler; ein fehlendes
Werkzeug und ein nicht erzeugbarer Bericht sind ebenfalls Werkzeugfehler und nie Erfolg
([`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)).

`make architecture-check` ist das eine Gate für Zyklen, Importverbote und Modulgrenzen
([`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)). Wie sich
`make module-boundary-check` aus [ADR-0012](./0012-maven-modularisierung-bom-versionierung.md) dazu verhält, legt
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates) fest; die Regelquelle ist
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check), und eine genehmigte
Ausnahme nach [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) wirkt in beiden Gates.

Das Suppression-Verbot trägt `make solid-check` als `SOLID-SUP-01`
([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)): eine Quelltext-Prüfung auf `@Suppress` und
`@SuppressWarnings` in Kotlin- und Java-Quellen (Kandidat für Kotlin-Quellen: Konsist; für Java-Quellen eine
Textmuster-Prüfung). Eine Bytecode-Prüfung scheidet aus, weil beide Annotationen nur im Quelltext stehen.

Ausnahmen laufen über den Ausnahmevertrag
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag); eine Unterdrückung allein in der
a-check-Konfiguration ist keine Ausnahme. Diese ADR wählt Detekt, Konsist und ArchUnit aus den Kandidaten der
Spezifikation. Die Versionen pinnt die Toolkonfiguration; die Anfangswerte der Komplexitäts- und Größenschwellen
führen [`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten). Für den ABI-Diff entscheidet die ADR die
Werkzeugklasse (Vergleich der öffentlichen JVM-Signaturen und der Kotlin-Metadaten mit dem letzten freigegebenen
Release, [`SPEC-063`](../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag),
[`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)) und benennt kein Produkt. Der
fachliche Business Logic Catalog
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik))
bleibt die einzige autoritative Quelle kundenspezifischer Entscheidungen. Statische Regeln sind notwendige Indikatoren,
kein formaler Beweis von SOLID.

Die hexagonale Schichtung legt [ADR-0001](./0001-hexagonale-kotlin-module.md) fest, dass der Kern von keinem IAM-Modul
abhängt und keine Klasse daraus importiert (neutrale Begriffe in Kern-Verträgen sind zulässig),
[ADR-0008](./0008-generischer-framework-kern.md), die Maven-Publikationsstruktur und Versionspolitik
[ADR-0012](./0012-maven-modularisierung-bom-versionierung.md); diese ADR legt fest, wie ihre Einhaltung geprüft wird.

## Verglichene Alternativen

| Option | Vorteile | Nachteile |
|---|---|---|
| A — Nur Coding Guideline und Review | Kein Werkzeugaufwand; das Review kann fachliche Verantwortlichkeiten beurteilen, die [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) dem Review zuweist | [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) verlangt einen Check, der bei einer bewusst eingeführten verbotenen Abhängigkeit fehlschlägt, und [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) lässt Verstöße Pull Requests blockieren; `ARCH-NEG-01` und `ARCH-NEG-02` ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) lassen sich mit einer Guideline nicht nachweisen |
| B — Nur statische Werkzeuge (Gradle, Importprüfung, ArchUnit, Detekt, Konsist) | Vollautomatisch und deterministisch im Pull Request; deckt Modulgraph, Schichten und Heuristiken ab | Das Verhalten eines Adapters bei Fehlern, Retry und Idempotenz (`SOLID-LSP-01`, `ARCH-NEG-03` und `ARCH-NEG-04`) ist keine Strukturfrage und nur über Contract-Fixtures prüfbar; ein ABI-Bruch zeigt sich erst im Vergleich mit dem freigegebenen Release ([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)); SRP, OCP und ISP sind laut [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) und [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) nur als Indikatoren prüfbar |
| C — Ein einziger Importprüfer (a-check) als Architektur-Gate | Ein Werkzeug mit einer Konfigurationsdatei, läuft im Container ohne Netzzugriff und erfasst Kotlin- und Java-Quellen (Annahme); Befundzeilen nennen Regel und Datei | Es liest Importe text-heuristisch ohne Gradle-Semantik und prüft weder Zyklen im Modulgraph noch Bytecode (Annahme, am gepinnten Stand zu prüfen; die Lücke zeigt `ARCH-NEG-02`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)), beides verlangt [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) (`ARCH-NEG-02`); Contracts, ABI und SOLID-Heuristiken bleiben ungedeckt; die Textausgabe ist kein Bericht nach [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) |
| D — Spezifikation lockern: Textausgabe von a-check als Bericht zulassen (durch [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) ausgeschlossen, hier zum Vergleich) | Kein Überführungsschritt; die Werkzeugausgabe ist unmittelbar der Bericht | [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) verlangt JUnit XML und einen JSON-Report mit Regel-/Fixture-ID, Komponente, Ergebnis und Ausnahme-ID als maschinenlesbaren Nachweis, und [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) fordert dieselbe Berichtsform für alle Gates; Text ließe die Ausnahme-ID und die Zuordnung zum Modul nicht maschinell prüfen, und die Berichte der vier Gates wären uneinheitlich. Die Spezifikation gilt vor der ADR; eine Lockerung wäre eine Änderung der Spezifikation, keine Entscheidung dieser ADR |
| **E — Kombinierte Fitness Functions, Contract-Tests und Designreview, Überführung der Befunde in die Berichtsform** | Jede Prüfklasse hat einen Träger, der sie prüfen kann (Detekt und Konsist arbeiten auf Kotlin-Quellen, ArchUnit auf dem kompilierten Bytecode); alle Gates liefern dieselbe Berichtsform nach [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports); die Negativfixtures belegen, dass jede Regel den vorgesehenen Gate-Fehler auslöst | Mehrere Werkzeuge und ein Überführungsschritt sind zu pflegen; Schichtregeln liegen in a-check (Quellimporte) und ArchUnit (Bytecode) doppelt vor; Heuristiken erzeugen Fehlbefunde, und das Review verlangt Disziplin |

## Konsequenzen

- Positiv: Ein Verstoß gegen eine Regel nennt Regel-ID, Modul, Datei und verletzte Abhängigkeit
  ([`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record)); `architecture-check`, `solid-check`
  und die betroffenen `contract-test`-Fixtures blockieren im Pull Request
  ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)).
- Positiv: Port-Implementierungen werden anhand derselben fachlichen Fixtures geprüft; fachliche Ergebnisabweichungen
  zwischen Adaptern werden sichtbar, technische Unterschiede bei Retry, Netzwerk und Queue bleiben zulässig
  ([`LH-FA-21.a`](../../../spec/specification.md#lh-fa-21a--gemeinsame-port-contracts-und-abi-gate)).
- Positiv: a-check läuft per Digest gepinnt in einem Container (ohne Netzzugriff: Annahme); die Lücken des
  Werkzeugs (Zyklen, Bytecode, Gradle-Semantik) schließen Gradle und ArchUnit im selben Gate und im selben Bericht.
- Positiv: Die Werkzeugwahl trennt die Prüfklassen: Detekt liefert Komplexität und Größe
  ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)), Konsist Strukturregeln für
  öffentliche Ports (`SOLID-ISP-01`), ArchUnit Abhängigkeiten im kompilierten Ergebnis, die Quellimporte (a-check) und
  der Projektgraph (Gradle) nicht zeigen
  ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)). Die Auswahl
  bindet an Kotlin/JVM und an die Pflege dreier Konfigurationen mit jeweils eigenen, gepinnten Versionen.
- Negativ: Der Überführungsschritt, der die a-check-Befunde in JUnit XML und JSON-Report übersetzt und das Modul aus der
  Schicht- und Pfadzuordnung der Konfiguration ableitet, wird mitgepflegt. Er ist selbst durch die Negativfixtures
  ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) abgedeckt: Jede Fixture muss
  im Bericht mit der vorgesehenen Regel-ID als Fehler erscheinen.
- Negativ: Unter der unbelegten Werkzeugannahme formuliert a-check Verbote externer Pakete, etwa
  Telemetrie-Vendor-Clients oder Framework-Importe im Kern, über `tech`-Muster mit zugeordnetem Adapter und meldet sie
  nur an Importzeilen in Kotlin und Java; ausgeschriebene Namen ohne Import erfasst es nicht, dafür bleibt ArchUnit
  zuständig. Ob Platzhalter in Verzeichnisnamen von `layers` und `roots` zulässig sind, ist nicht belegt; die
  Konfiguration nennt die Modulverzeichnisse einzeln.
- Negativ: Schichtregeln liegen in a-check und in ArchUnit; beide Konfigurationen sind gegeneinander konsistent zu
  halten, und jede Regel behält eine stabile ID nach
  [`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record).
- Negativ: Befunde von Detekt und Konsist sind Indikatoren, keine Beweise, und lassen das Gate dennoch fehlschlagen;
  ein Fehlbefund kostet Reviewzeit und eine befristete Ausnahme, und jede neue öffentliche
  Port-, Modul- oder komplexe Komponente verlangt einen `DesignReview`-Record
  ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)).
- Negativ: Der ABI-Diff vergleicht mit der letzten freigegebenen Version; eine noch nicht freigegebene Erstversion hat
  keine fiktive Referenzversion ([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)).
  Ein bewusster ABI-Bruch erfordert eine dokumentierte Versions- und Freigabeentscheidung
  ([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)).
- Negativ: Ein fehlender Runner, eine fehlerhafte Toolkonfiguration, eine ungültige Ausnahme oder ein nicht ausführbarer
  Pflicht-Test blockiert; es gibt keine grünen Platzhalter
  ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)).
- Folgepflicht: Jede Quellsprache des Frameworks, die Inline-Suppression kennt, braucht unter `SOLID-SUP-01`
  ([`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)) eine Quelltext-Prüfung; eine neue Sprache
  erweitert den Prüfumfang des Gates.
- Folgepflicht: Neue Module und Ports tragen dokumentierte Verantwortlichkeiten und Contracts (`SOLID-SRP-01`,
  [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)).
- Folgepflicht: Eine Ausnahme ist befristet und nennt Scope, Owner, Genehmiger und Ablaufdatum; eine abgelaufene,
  unvollständige oder scope-fremde Ausnahme blockiert das Gate
  ([`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Gradle (Projektgraph, Abhängigkeitsauflösung) | Gerichteter Modulgraph, keine zyklischen Modulabhängigkeiten, keine verbotenen Abhängigkeiten des Kerns, auch nicht auf IAM-Module und auf Client-Bibliotheken der Provisionierungsziele (`ARCH-NEG-10`); `make module-boundary-check` ist die Teilmenge der Modulgrenzen-Regeln ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates), [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| a-check (Docker-Image, `.a-check.yml` im Repo-Root) | Hexagonale Schichtregeln über die Importe der Kotlin- und Java-Quellen: Kern ohne Adapter- und Technologie-Importe, Adapter nur zu Ports, keine Kante entgegen der Richtung (Regeln `core-impurity`, `tech-leak`, `wrong-direction` u. a.); Import eines IAM-Moduls im generischen Kern ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), `ARCH-NEG-09`), wenn der Kern die Rolle `domain` trägt und die IAM-Module als Schichten mit der Rolle `app`, `port` oder `adapter` ohne erlaubte Kante vom Kern zu ihnen konfiguriert sind ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| ArchUnit | Import- und Schichtregeln im Bytecode: Kern kennt keine Adapter, Frameworks und IAM-Module (`SOLID-DIP-01`, [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)) | `make architecture-check` |
| Überführung der Befunde in die Berichtsform | JUnit XML und JSON-Report mit Regel-ID, Komponente, Datei, Ergebnis und Ausnahme-ID; die Regel-ID eines a-check-Befunds ist `HEX-01` bis `HEX-06` ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3 und 4), ein Befund ohne Zuordnung ein Werkzeugfehler; a-check-Exit 1 ist ein Befund; a-check-Exit 2, ein fehlendes Werkzeug und ein nicht erzeugbarer Bericht sind Werkzeugfehler ([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4, [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)) | `make architecture-check` |
| Konsist (Kotlin-Quellen), Textmuster-Prüfung (Java-Quellen) | Keine Inline-Suppression (`@Suppress`, `@SuppressWarnings`) im Quelltext (`SOLID-SUP-01`, [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)) | `make solid-check` |
| Detekt | Komplexität und Größe als Indikatoren für SRP; eine Überschreitung ohne gültige Ausnahme ist ein Befund (Exit 1), kein Beweis eines Verstoßes ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)) | `make solid-check` |
| Konsist | Kotlin-Strukturregeln: öffentliche Ports sind use-case-orientiert, breite Universal-Interfaces brauchen Review (`SOLID-ISP-01`, [`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)) | `make solid-check` |
| JUnit-Contract-Tests mit gemeinsamen Fixtures | Adapter erfüllen denselben Port-Contract samt Fehlern, Retry und Idempotenz (`SOLID-LSP-01`, [`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) | `make contract-test` |
| ABI-Diff-Werkzeug für Kotlin- und Java-Artefakte | Kein nicht genehmigter ABI-Bruch; Kotlin-Metadaten und Java-Nutzbarkeit zählen ([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)) | `make api-compatibility-check` |
| Negativfixtures | Jede Negativfixture muss den vorgesehenen Gate-Fehler auslösen ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | `make architecture-check`, `make contract-test`, `make api-compatibility-check` |

Die Versionen der Werkzeuge stehen gepinnt in der Toolkonfiguration; die wirksamen Schwellwerte stehen versioniert in
der Toolkonfiguration ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)); ihre
Anfangswerte sind die Defaults [`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
[`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Negativfixture ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) den
  vorgesehenen Gate-Fehler nicht auslöst oder nicht mit ihrer Regel-ID im Bericht erscheint;
- dieselbe Regel-ID in zwei aufeinanderfolgenden Releases eine genehmigte Ausnahme nach
  [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) wegen Fehlbefunds trägt (Messgröße:
  Anzahl genehmigter Ausnahmen je Regel-ID und Release, aus `ruleId` und `exceptionId` im Bericht nach
  [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports));
- Detekt einen Schwellwert aus [`SPEC-178`](../../../spec/specification.md#3-defaults-und-konstanten) bis
  [`SPEC-181`](../../../spec/specification.md#3-defaults-und-konstanten) nicht als versionierte Toolkonfiguration
  abbilden kann, oder eines der gewählten Werkzeuge Kotlin-Metadaten oder die Modulstruktur nicht trägt;
- a-check selbst JUnit XML und JSON ausgibt: Der Überführungsschritt entfällt, und die Entscheidung gilt nur noch für
  den verbleibenden Zuschnitt;
- eines der Werkzeuge am gepinnten Stand von einer hier angenommenen Eigenschaft abweicht oder mit den unterstützten
  Kotlin- und JDK-Versionen nicht läuft (Messgröße: ein Fall bei der Einführung oder bei einem Wechsel des Pins);
- ein Port- und Adaptermodell hinzukommt, das die genannten Prüfklassen nicht abdecken.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-01 | Accepted | — |
