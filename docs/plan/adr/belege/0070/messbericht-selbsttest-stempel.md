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
| Stand „nachher“ | `0ba492ff3f99f148b6ac13dda1deeb74f1f8aad5`, derselbe Klon; er unterscheidet sich allein um diesen Slice |
| Stichprobe | `STICHPROBE=test-blf-catalog-jdk21,test-blf-rules-jdk21` in jedem Lauf der beiden Reihen, damit die Rotation keinen Unterschied trägt; `nachher-saetze` wählt die drei Sätze |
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
| `nachher-1` | durchgehend einer in einem Arbeitsbaum von `odata-recorder` | 10,1 bis 13,9 |
| `nachher-2` | überwiegend einer in einem Arbeitsbaum von `odata-recorder`, kurz dazu einer in `open-iam-315` | 11,1 bis 13,2 |
| `nachher-3` | keiner | 11,2 bis 14,9 |
| `nachher-saetze` | überwiegend einer in einem Arbeitsbaum von `odata-recorder`, kurz einer in `open-iam-lh-loeschumfang` | 10,6 bis 17,8 |

Die Spalte erfasst allein `make`; andere Programme des Rechners stehen nur in der Last.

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

## Nachher

Jeder Lauf endete mit Exit 0 und übernahm 50 von 52 stempelbaren Einheiten, darunter die drei Sätze.

| Target | 1 | 2 | 3 | Median |
|---|---:|---:|---:|---:|
| `build-tools-verify` | 1,2 | 1,3 | 1,5 | 1,3 |
| `docs-check-host` | 3,7 | 4,0 | 4,1 | 4,0 |
| `test` | 28,5 | 25,8 | 29,8 | 28,5 |
| `architecture-check` | 5,0 | 4,3 | 4,8 | 4,8 |
| `solid-check` | 21,2 | 19,4 | 23,4 | 21,2 |
| `stempel-probe`, Kernprobe | 2,8 | 2,8 | 2,7 | 2,8 |
| `stempel-probe`, Satz `fixtures-stempel-probe` | 0,2 | 0,3 | 0,3 | 0,3 |
| `stempel-probe`, Satz `fixtures-integration-probe` | 0,3 | 0,2 | 0,3 | 0,3 |
| `process-proof-check` | 76,0 | 77,4 | 93,3 | 77,4 |
| `coverage-check` | 2,2 | 2,2 | 2,2 | 2,2 |
| `umzugsbilanz` | 1,7 | 1,9 | 1,8 | 1,8 |
| `e2e-report-selbsttest`, Listenabgleich und Satz | 0,3 | 0,2 | 0,2 | 0,2 |
| `stempel-check` | 2,8 | 3,1 | 2,9 | 2,9 |
| **`make gates`** | 148,2 | 145,4 | 169,9 | 148,2 |

## Vergleich

- **Ersparnis im Vollgate:** Median 446,4 s vorher, 148,2 s nachher, 298,2 s weniger. Der langsamste Lauf nachher
  (169,9 s) liegt unter dem schnellsten vorher (425,0 s).
- **Je Selbsttest**, gefahren im Lauf `nachher-saetze` (`STICHPROBE` nennt die drei Sätze, ein Lauf, Exit 0), übernommen
  im Median der Reihe „nachher“:

| Teil | Gefahren | Übernommen |
|---|---:|---:|
| Satz `fixtures-e2e-report-selbsttest` | 239,2 | 0,2 |
| Satz `fixtures-stempel-probe` | 38,1 | 0,3 |
| Satz `fixtures-integration-probe` | 45,4 | 0,3 |
| Kernprobe, ungestempelt in jedem Lauf | 2,7 | — |
| Listenabgleich, ungestempelt in jedem Lauf | 0,01 | — |

- `stempel-probe.sh` dauert gefahren länger als vorher (Median 26,3 s): Der Slice ergänzt die Fälle der Matrix.
  Nach der Messung kamen Fälle zum Start von Gradle dazu, zwei Sätze mehr je Zeile 1 bis 7; die Spalte „Gefahren“ gilt
  für den Stand davor, ein Lauf danach ist nicht nach diesem Verfahren gemessen.
- Die übrigen Targets zusammen brauchten nachher nicht weniger Zeit (vorher 131,4 s, 143,5 s und 136,8 s; nachher
  144,6 s, 141,9 s und 166,4 s). Die Ersparnis stammt aus den drei Selbsttests; den Unterschied der übrigen erklärt
  diese Messung nicht.

## Rotation (Rechnung, keine Messung)

Ohne `STICHPROBE` zieht `make test` zwei der 52 Einheiten. Zieht es einen der drei Sätze, kostet dieser Lauf dessen
Zeit aus der Spalte „Gefahren“, bei `fixtures-e2e-report-selbsttest` also rund 4 Minuten. Bei gleichmäßiger Wahl trifft
es eine bestimmte Einheit in 2 von 52 Läufen (vorher 2 von 49); im Mittel sind das für die drei Sätze zusammen rund
12 s je Lauf. Ändert ein Commit einen Eingang aller Einheiten, etwa `tools/repo/stempel.sh`, spart er nichts.

## Grenze

Drei Läufe je Seite unter wechselnder Fremdlast tragen den Abstand der beiden Reihen, keine Aussage über Unterschiede
von wenigen Sekunden. `Gefahren` stützt sich auf einen Lauf.
