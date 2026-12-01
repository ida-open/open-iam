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
| Bytecode | HEX-Regeln für Klassenkanten samt Paket der zweiten Rolle und für Technik-Pakete; Schnittstellen eines Adaptermoduls, die ein anderes Modul außer der Komposition nutzt (`HEX-05`, `SPEC-279` Nr. 5) | ArchUnit über die Klassen jedes Moduls |

Der Bytecode läuft nur, wenn die Schritte davor ohne offenen Befund sind; sonst steht im Bericht
`"bytecode": "SKIPPED"`.
Ausnahmen nach [`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag) stehen in
`tools/repo/architecture/ausnahmen.txt`; eine gültige deckt ihren Befund (Ergebnis `PASS` mit `exceptionId`), eine
abgelaufene bleibt ein Befund der Regel `SPEC-080`.

## Regel-IDs

`HEX-01` bis `HEX-05` nach `SPEC-279` Nr. 3; die Zuordnung folgt den Rollen beider Enden einer Kante. a-check und
Bytecode vergeben allein diese. Der Modulgraph vergibt für Kanten ohne HEX-Regel die Adresse der Festlegung:
`SPEC-061` (Matrix), `SPEC-076.d` (Typmodule), `SPEC-076.e` (`open-iam-access` nicht an `open-iam-governance`),
`SPEC-076.f` (niemand außer dem Testkit an `blf-policy`), `SPEC-076.g` (`open-iam-domain` allein an `blf-model` und
`blf-api`); die Ausnahmen vergeben `SPEC-080` (abgelaufene Ausnahme).

## Fixtures

`make architecture-fixtures` kopiert den Arbeitsbaum je Fixture unter `tools/repo/architecture/fixtures/`, führt genau
die eine Kante ein und vergleicht Exit-Code und Ergebniszeilen mit der Datei `erwartet`. Neben den Fällen aus
[`SPEC-082`](../../spec/specification.md#spec-082--negative-architecture-fixtures) stehen dort Gegenproben, die nur ein
einzelner Prüfer sieht (Bytecode, Paket der zweiten Rolle, Schnittstelle eines Adaptermoduls), Technik aus den
Klassen von `technik.txt` (MySQL-Treiber, JNDI, Exporter eines Telemetrie-Anbieters), eine gültige Ausnahme und die
Komposition (je Exit 0) und drei Fehler des Prüfaufbaus (Exit 2).

## Grenze — was das Grün nicht abdeckt

1. **Leere Module:** Ohne Quelltext prüfen Importe und Bytecode nichts; der Bericht nennt die Prüfmenge (Module, Kanten,
   Quelldateien, Klassen).
2. **Driving und Driven Ports:** Die Prüfung unterscheidet sie nicht; `HEX-03` prüft die Kante zu einem Driven Adapter
   und seiner Technik, nicht den Aufruf eines Driven Ports aus einem Driving Adapter.
3. **Technik:** `technik.txt` führt je Klasse aus `SPEC-061`, `SPEC-076` a) und c) und `HEX-02` die verbreiteten
   Bibliotheken; eine Bibliothek, die dort nicht steht, bleibt im Kern unbemerkt.
4. **Ports:** Erkannt wird ein Port allein an seinem Namen aus der Aufzählung in `SPEC-279` Nr. 1. Eine Schnittstelle
   mit anderem Namen in einem Modul von Kern oder Anwendungsschicht bleibt grün, auch wenn sie ein Port ist: etwa
   `TenantAdministrationPort`, in `open-iam-identity` deklariert, oder ein Speicher, den die Spezifikation nur als
   Gruppe nennt. In einem Adaptermodul fällt eine solche Schnittstelle erst auf, wenn ein anderes Modul außer der
   Komposition sie nutzt.
5. **Befunde in Typmodulen und im Testkit:** Ein Import dort, den a-check meldet, hat keine HEX-Regel und endet als
   Befund ohne Zuordnung (Exit 2); der Modulgraph meldet dieselbe Kante mit ihrer Regel-ID.
6. **Nicht geprüft:** `HEX-06` und `SPEC-279` Nr. 2 d).
