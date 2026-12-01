# Laufzeit von `make gates` ohne Stempel

Messung zu [ADR-0070](../../0070-eingecheckte-stempel-je-pruefeinheit.md) (Proposed): Wie teilt sich ein Lauf von
`make gates` heute auf die Prüfungen auf, und was davon kann ein Stempel sparen? Grundlage der Hochrechnung in der ADR.
Gemessen am 2026-12-01 auf dem Rechner w1, übermittelt vom Implementer; ein Aufruf liegt nicht bei („nicht abgelegt“).

## Umgebung

| Größe | Wert |
|---|---|
| Rechner | w1, Linux x86_64, 8 Kerne (derselbe Rechner wie die Probe in [`README.md`](README.md)) |
| Stand | `ef773df85611c59bca224feeeb5d27dcba453a06` auf `main`, nicht der Zweig der Probe |
| Fixtures | 41 Verzeichnisse unter `tools/repo/architecture/fixtures/` (am Stand der Probe 30) |
| Parallelität der Fixtures | `FIXTURE_JOBS`, Default 3 (`tools/repo/architecture-fixtures.sh` am gemessenen Stand) |
| Stempel | keine; jeder Lauf fährt jede Prüfung |

## Methode

Jedes Target aus `GATE_CHECKS` einzeln aufgerufen, Beginn und Ende mit `date +%s.%N`; danach `make gates` am Stück,
ebenso gemessen. Zahl der Wiederholungen und Streuung sind nicht angegeben. Der Hash über die 43 Einheiten der Probe
ist mit [`stempel.sh`](stempel.sh) `hashes` am Stand der Probe gemessen.

## Ergebnis

| Messung | Sekunden | Anteil am Lauf am Stück |
|---|---:|---:|
| `make gates` am Stück | 633 | 100 % |
| `make architecture-fixtures` (41 Fixtures) | 614 | 97 % |
| `make architecture-check` | 10,7 | 1,7 % |
| `make test` | 13,8 | 2,2 % |
| alle übrigen Prüfungen zusammen | ≈ 5,5 | ≈ 0,9 % |
| `stempel.sh hashes` (43 Einheiten, Stand der Probe) | 2,5 | — |

Die Summe der einzelnen Targets (≈ 644 s) liegt über dem Lauf am Stück; die Werte sind nicht additiv gemessen.

Abgeleitet, nicht gemessen: 614 s für 41 Fixtures bei drei parallelen Läufen sind ≈ 15 s Wandzeit je Fixture, also
≈ 45 s je einzelnem Fixture-Lauf. Ein Fixture-Lauf kopiert heute den Arbeitsbaum, übersetzt in der Kopie jedes Projekt
mit Gradle und fährt a-check und den Task `architectureCheck`.

## Hochrechnung nach der Fassung vom Stand der Probe

Die Fassung der ADR, gegen die Probe und Angriffsrunde liefen, nahm Quellen und Build-Dateien aller Projekte in den
Hash jeder Architektur-Einheit:

| Änderung | gefahren | Dauer, gerundet |
|---|---|---|
| allein Dokumentation unter `docs/` | keine Einheit | ≈ 10 s (übrige Prüfungen und Hash) |
| Code in einem Projekt | dessen Tests und die der Projekte, die es erreichen; `architecture-check`; alle 41 Fixtures | ≈ 10,5 min |

Die Fixtures tragen fast die ganze Dauer, und jede Änderung an einem Projekt macht ihre Stempel ungültig.
