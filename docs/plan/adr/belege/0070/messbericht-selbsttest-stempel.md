# Messbericht slice-576: `make gates` vor und nach den Stempeln der Selbsttests

Beleg zu [ADR-0070](../../0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) für die Fixture-Sätze
`fixtures-e2e-report-selbsttest`, `fixtures-stempel-probe` und `fixtures-integration-probe`. Gemessen am 2026-12-22.
Der Bericht nennt Messwerte auf diesem Rechner unter der genannten Fremdlast und keine Schwelle.

## Aufbau

| Größe | Wert |
|---|---|
| Rechner | Linux 6.8.0-155-generic x86_64, Ablage der Klone unter `/tmp` |
| Lauf | `make -j1 --trace gates`, Speicherdeckel 5 GB, je Ausgabezeile ein Zeitstempel ([`messlauf.sh`](selbsttest-stempel/messlauf.sh)) |
| Stand „vorher“ | `318edcf8077f9d145b63a8cd5fe43c0e8021f7a1`, in einem eigenen Klon mit gebundenen Werkzeugen |
| Stichprobe | `STICHPROBE=test-blf-catalog-jdk21,test-blf-rules-jdk21` in jedem Lauf, damit die Rotation keinen Unterschied trägt |
| Stempel | gültig für jede übrige Einheit; je Seite ein Aufwärmlauf davor, der übersetzt und nicht zählt |
| Dauer eines Targets | Abstand zwischen seiner Rezeptzeile und der nächsten ([`auswertung.sh`](selbsttest-stempel/auswertung.sh)) |

Protokolle liegen je Lauf als `<name>.log` (Sekunden seit Beginn und Zeile, ohne die Zeilen `> Task` von Gradle),
`<name>.kopf` (Commit, Beginn, Ende, Exit; Zeit in UTC) und `<name>.last` (alle 15 s Last, verfügbarer Speicher und
Verzeichnis fremder `make`-Läufe) in [`selbsttest-stempel/`](selbsttest-stempel/).

## Fremdlast

Der Rechner war in keinem Lauf frei. Last ist der Mittelwert über eine Minute samt dem gemessenen Lauf.

| Lauf | fremde `make`-Läufe | Last, kleinster und größter Wert |
|---|---|---|
| `vorher-1` | durchgehend einer in `open-iam-315`, zeitweise dazu einer in `odata-recorder` | 6,9 bis 13,5 |
| `vorher-2` | durchgehend einer in `odata-recorder`, zeitweise dazu einer in `open-iam-315` | 5,9 bis 17,4 |
| `vorher-3` | durchgehend einer in `odata-recorder` | 6,9 bis 15,1 |

## Vorher

Sekunden je Lauf und Median; Targets unter 1 s in jedem Lauf stehen nicht in der Tabelle. Jeder Lauf endete mit
Exit 0 und übernahm 47 von 49 stempelbaren Einheiten.

| Target | 1 | 2 | 3 | Median |
|---|---:|---:|---:|---:|
| `build-tools-verify` | 1,2 | 1,2 | 1,1 | 1,2 |
| `docs-check-host` | 3,5 | 3,6 | 3,5 | 3,5 |
| `test` | 25,5 | 25,7 | 22,9 | 25,5 |
| `architecture-check` | 4,4 | 4,3 | 4,1 | 4,3 |
| `solid-check` | 19,6 | 20,4 | 18,6 | 19,6 |
| `stempel-probe`, Skript `stempel-probe.sh` | 26,3 | 26,0 | 27,3 | 26,3 |
| `stempel-probe`, Skript `integration-probe.sh` | 38,9 | 46,8 | 43,6 | 43,6 |
| `process-proof-check` | 68,4 | 79,9 | 77,6 | 77,6 |
| `coverage-check` | 1,9 | 1,7 | 1,9 | 1,9 |
| `umzugsbilanz` | 2,0 | 1,8 | 2,2 | 2,0 |
| `e2e-report-selbsttest` | 228,4 | 234,4 | 238,7 | 234,4 |
| `stempel-check` | 2,5 | 2,6 | 2,7 | 2,6 |
| **`make gates`** | 425,0 | 450,7 | 446,4 | 446,4 |

Die drei Selbsttests zusammen: 293,6 s, 307,2 s und 309,6 s, je Lauf addiert aus den Zeilen der Tabelle. Die
Rückführung nach §4 des Plans (unter 30 s) greift nicht.
