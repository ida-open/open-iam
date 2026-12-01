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
| a-check | Importe gegen die Schichten in `.a-check.yml`; die Überführung bildet jeden Befund auf eine Regel-ID ab, ein Befund ohne Zuordnung ist Exit 2 | Image aus `a-check.mk` |
| Bytecode | Klassenkanten samt Paket der zweiten Rolle, Technik-Pakete, Schnittstellen eines Adaptermoduls, die ein anderes Modul nutzt | ArchUnit über die Klassen jedes Moduls |

Der Bytecode läuft nur, wenn die Schritte davor ohne offenen Befund sind; sonst steht im Bericht
`"bytecode": "SKIPPED"`.
Ausnahmen nach [`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag) stehen in
`tools/repo/architecture/ausnahmen.txt`; eine gültige deckt ihren Befund (Ergebnis `PASS` mit `exceptionId`), eine
abgelaufene bleibt ein Befund der Regel `SPEC-080`.

## Regel-IDs

`HEX-01` bis `HEX-05` nach `SPEC-279` Nr. 3; die Zuordnung folgt den Rollen beider Enden einer Kante. Für Kanten ohne
HEX-Regel ist die Regel-ID die Adresse der Festlegung: `SPEC-061` (Matrix), `SPEC-076.d` (Typmodule), `SPEC-076.e`
(`open-iam-access` nicht an `open-iam-governance`), `SPEC-076.f` (niemand außer dem Testkit an `blf-policy`),
`SPEC-076.g` (`open-iam-domain` allein an `blf-model` und `blf-api`), `SPEC-080` (abgelaufene Ausnahme).

## Fixtures

`make architecture-fixtures` kopiert den Arbeitsbaum je Fixture unter `tools/repo/architecture/fixtures/`, führt genau
die eine Kante ein und vergleicht Exit-Code und Ergebniszeilen mit der Datei `erwartet`. Neben den Fällen aus
[`SPEC-082`](../../spec/specification.md#spec-082--negative-architecture-fixtures) stehen dort Gegenproben, die nur ein
einzelner Prüfer sieht (Bytecode, Paket der zweiten Rolle), eine gültige Ausnahme (Exit 0) und drei Fehler des
Prüfaufbaus (Exit 2).

## Grenze — was das Grün nicht abdeckt

1. **Leere Module:** Ohne Quelltext prüfen Importe und Bytecode nichts; der Bericht nennt die Prüfmenge (Module, Kanten,
   Quelldateien, Klassen).
2. **Driving und Driven Ports:** Die Prüfung unterscheidet sie nicht; `HEX-03` prüft die Kante zu einem Driven Adapter
   und seiner Technik, nicht den Aufruf eines Driven Ports aus einem Driving Adapter.
3. **Technik:** Nur was `technik.txt` nennt, ist verboten; eine andere Bibliothek im Kern bleibt unbemerkt.
4. **Ports:** Erkannt wird ein Port an seinem Namen aus `SPEC-279` Nr. 1; ein Port, den die Spezifikation nur als
   Gruppe nennt (etwa die Speicher), fällt nur über die Regel für Schnittstellen eines Adaptermoduls auf.
5. **Nicht geprüft:** `HEX-06` und `SPEC-279` Nr. 2 d).
