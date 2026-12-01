# `make architecture-check` — weist verbotene Abhängigkeiten mit Regel, Modul und Datei ab

## Vertrag

Rot heißt: Eine Kante im Modulgraph, ein Import oder eine Klassenkante im Bytecode verletzt eine Regel aus
[`SPEC-076`](../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) oder
[`SPEC-279`](../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) (Exit 1), oder der Prüfaufbau ist
ungültig (Exit 2). Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; ein fehlendes
Werkzeug oder ein nicht erzeugter Bericht ist Exit 2, nie Grün. Das Gate läuft in `make gates`, nach
`make a-check-verify`. Den Bericht nach
[`SPEC-081`](../../spec/specification.md#spec-081--ci-gates-und-reports) schreibt es nach
`build/reports/architecture-check/` (`architecture-check.json`, `architecture-check.xml`); der Lauf nennt jedes Ergebnis
auch auf der Konsole.

## Prüfer und Reihenfolge

| Schritt | Prüft | Quelle |
|---|---|---|
| Prüfaufbau | Jedes Gradle-Projekt hat eine Rolle, liegt im Verzeichnis seiner Rolle, kein Verzeichnis mit Build-Datei außerhalb der Modulliste; Rollen und zweite Rollen gleich den Tabellen in `SPEC-279` Nr. 2; `.a-check.yml` nennt jedes Modul und jede Technik | `tools/repo/architecture/rollen.txt`, `verzeichnisse.txt` |
| Modulgraph | Zyklen, Projektkanten gegen die Matrizen, Fremdkoordinaten gegen die Technik je Rolle | `kanten.txt`, `technik.txt`, `build.gradle.kts` je Modul |
| Quelltext | Paket `adapter.driving`/`adapter.driven` nur in Modulen mit zweiter Rolle; Driving und Driven Ports aus `SPEC-279` Nr. 1 nur in `blf-api` und `open-iam-api` | `src/main/` je Modul |
| a-check | Importe gegen die Schichten in `.a-check.yml`, deren Kanten den HEX-Regeln folgen; die Überführung bildet jeden Befund auf `HEX-01` bis `HEX-05` ab, ein Befund ohne Zuordnung ist Exit 2 | Image aus `a-check.mk` |
| Bytecode | HEX-Regeln für Klassenkanten samt Paket der zweiten Rolle und für Technik-Pakete; `HEX-05` nach `SPEC-279` Nr. 5 für Schnittstellen eines Adaptermoduls, die ein anderes Modul außer der Komposition nutzt, und für Schnittstellen von Kern und Anwendungsschicht, die eine Klasse außerhalb des Hexagons implementiert oder aufruft; in Typmodulen jede Kante außer zu Annotationen aus `blf-api`, Kotlin und einer geschlossenen Liste von JDK-Typen (die Datentypen nach `SPEC-254` und was Kotlin-Bytecode zwingend referenziert; `SPEC-076.d`) | ArchUnit über die Klassen jedes Moduls |

Der Bytecode läuft nur, wenn die Schritte davor ohne offenen Befund sind; sonst steht im Bericht
`"bytecode": "SKIPPED"`.
Ausnahmen nach [`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag) stehen in
`tools/repo/architecture/ausnahmen.txt`; eine gültige deckt ihren Befund (Ergebnis `PASS` mit `exceptionId`), eine
abgelaufene bleibt ein Befund der Regel `SPEC-080`.

## Regel-IDs

`HEX-01` bis `HEX-05` nach `SPEC-279` Nr. 3; die Zuordnung folgt den Rollen beider Enden einer Kante. a-check vergibt
allein diese, der Bytecode ebenso, außer in Typmodulen (`SPEC-076.d`). Der Modulgraph vergibt für Kanten ohne
HEX-Regel die Adresse der Festlegung:
`SPEC-061` (Matrix), `SPEC-076.d` (Typmodule), `SPEC-076.e` (`open-iam-access` nicht an `open-iam-governance`),
`SPEC-076.f` (niemand außer dem Testkit an `blf-policy`), `SPEC-076.g` (`open-iam-domain` allein an `blf-model` und
`blf-api`); die Ausnahmen vergeben `SPEC-080` (abgelaufene Ausnahme).

## Fixtures

`make architecture-fixtures` fährt 48 Fixtures. Es kopiert den Arbeitsbaum je Fixture unter
`tools/repo/architecture/fixtures/`, führt genau die eine Kante ein und vergleicht Exit-Code und Ergebniszeilen mit der
Datei `erwartet`. Neben den Fällen aus
[`SPEC-082`](../../spec/specification.md#spec-082--negative-architecture-fixtures) stehen dort Gegenproben, die nur ein
einzelner Prüfer sieht (Bytecode, Paket der zweiten Rolle, Schnittstelle eines Adaptermoduls im Kern und im Testkit,
Port an der Nutzung an der Grenze, JDK-Typ und `java.lang`-Typ in einem Typmodul), Technik aus den Klassen von
`technik.txt` (MySQL-Treiber, JNDI, Exporter eines Telemetrie-Anbieters, Registry eines Anbieters in der Integration),
Gegenproben mit Exit 0 (gültige Ausnahme, auch für `HEX-02` außerhalb des Kerns, Komposition, Vertrag zwischen
Fachmodulen, Verweis auf einen Typ, Aufruf einer Schnittstelle des Domain-Modells, zulässiges Typmodul, Micrometer in
der Integration, OTLP-Exporter und OTLP-Registry im Observability-Adapter, snappy-java) und vier Fehler des
Prüfaufbaus (Exit 2), darunter eine Ausnahme für `HEX-02` im Kern.

## Grenze — was das Grün nicht abdeckt

1. **Leere Module:** Ohne Quelltext prüfen Importe und Bytecode nichts; der Bericht nennt die Prüfmenge (Module, Kanten,
   Quelldateien, Klassen).
2. **Driving und Driven Ports:** Die Prüfung unterscheidet sie nicht; `HEX-03` prüft die Kante zu einem Driven Adapter
   und seiner Technik, nicht den Aufruf eines Driven Ports aus einem Driving Adapter.
3. **Technik:** `technik.txt` führt je Klasse aus `SPEC-061`, `SPEC-076` a) und c) und `HEX-02` die verbreiteten
   Bibliotheken; eine Bibliothek, die dort nicht steht, bleibt im Kern unbemerkt. Unter `io.micrometer` gelten allein
   die genannten produktneutralen Teile und die OTLP-Registry nicht als Exporter eines Anbieters; ein neutrales Modul,
   das die Liste nicht nennt, ist ein Fehlbefund.
4. **Ports:** In Kern und Anwendungsschicht außer den Port-Modulen ist eine Schnittstelle ein Port, wenn sie einen
   Namen aus der Aufzählung in `SPEC-279` Nr. 1 trägt (Quelltext) oder wenn eine Klasse außerhalb des Hexagons sie
   implementiert oder eine ihrer Methoden aufruft (Bytecode; im Domain-Modell allein die Implementierung). Grün bleibt
   ein Port ohne Namen aus der Aufzählung, den im Repository kein Baustein außerhalb des Hexagons nutzt: etwa ein
   Driving Port, den nur die Komposition einer Anwendung außerhalb des Repositorys aufruft, oder ein Driving Port im
   Domain-Modell. Ein Verweis auf den Typ (Feld, Parameter, Weiterreichen) macht keine Schnittstelle zum Port. Die
   Nutzung sieht nur der Bytecode, der erst nach einer Vorprüfung ohne offenen Befund läuft. In einem Adaptermodul
   fällt eine Schnittstelle auf, sobald ein anderes Modul außer der Komposition sie nutzt.
5. **Typmodule und Testkit:**
   - Quellende: Ein Import aus einem Typmodul oder dem Testkit, den a-check meldet, hat keine HEX-Regel und endet als
     Befund ohne Zuordnung (Exit 2); für einen Werkzeugfehler gibt es keinen Ausnahmeweg nach `SPEC-080`. Technik ohne
     Besitzer im Testkit (etwa H2) meldet a-check als `tech-leak` und endet damit ebenso. Eine Projektkante oder
     Fremdkoordinate meldet der Modulgraph mit ihrer Regel-ID, eine Klassenkante in einem Typmodul (auch zu einem
     JDK-Paket ohne Import) der Bytecode als `SPEC-076.d`.
   - Zielende: Eine Kante aus dem Kern in ein Typmodul ist `HEX-05`, im Modulgraph wie im Import
     (`ARCH-NEG-09-typmodul`). Aus jeder anderen Schicht ist die Kante in ein Typmodul für a-check erlaubt; ist sie
     verboten, meldet sie der Modulgraph mit der Regel-ID ihres Quellendes (`TYPMODUL-ALS-ZIEL`, `HEX-04`). Ein Import
     ohne Projektkante übersetzt nicht und endet als Werkzeugfehler (Exit 2).
6. **Nicht geprüft:** `HEX-06` und `SPEC-279` Nr. 2 d).
