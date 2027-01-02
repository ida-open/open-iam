# Messbericht slice-842: Eingang je Testklasse der Integration

Beleg zu den Stempeln je Prüfeinheit ([ADR-0070](../../0070-eingecheckte-stempel-je-pruefeinheit.md)). Gemessen am
2027-01-02. Der Bericht nennt Messwerte auf diesem Rechner unter der genannten Last und keine Schwelle.

## Aufbau

| Größe | Wert |
|---|---|
| Lauf | `make integration-test`, alle fünf Einheiten, Speicherdeckel 8 GB ([`messung.sh`](eingang-je-testklasse/messung.sh)) |
| `ohne` | ohne Schalter, Commit `6eecf6a21`; zugleich der Pflichtlauf für die Stempel |
| `hin` | mit `OPENIAM_AUFZEICHNUNG=1`, Commit `7cb90dd2c` in einer Wegwerfkopie |
| `her` | wie `hin`, Testklassen in umgekehrter Reihenfolge |
| Unterschied der Commits | allein Dateien unter `stempel/` |
| Messzusatz | In der Wegwerfkopie steht je Modul eine Klasse `probe.Umkehr`, die JUnit die Testklassen absteigend nach Namen ordnen lässt. Sie wirkt nur in `her` |
| CPU-Zeit, Speicherspitze | aus der cgroup des Laufs. Die Dienste in Docker laufen außerhalb und sind nicht enthalten |

## Last

Die Messung lief nicht allein. Der Plan verlangt Läufe ohne weiteren schweren Lauf dieses Repositorys; das war nicht
eingehalten. Die Last ist der Mittelwert über eine Minute samt dem gemessenen Lauf, alle zehn Sekunden gelesen.

| Lauf | Last, kleinster und größter Wert | bekannte weitere Arbeit |
|---|---|---|
| `ohne` | 31,37 bis 54,92 | zwei Mutationsläufe der Probe, zeitweise die volle Probe, Läufe anderer Slices |
| `hin` | 25,62 bis 51,95 | wie `ohne`, dazu `make spec-abdeckung`; ab 01:28 `make e2e-embedded` |
| `her` | 19,32 bis 30,25 | zwei Mutationsläufe der Probe, `make e2e-embedded`, ab 01:35 Probeläufe der Verifikation dieses Slice, Läufe anderer Slices |

## Ergebnis der Läufe

| Lauf | Exit | Wand in s | CPU in s | Speicherspitze in MiB |
|---|---|---|---|---|
| `ohne` | 0 | 623 | 249 | 1090 |
| `hin` | 0 | 641 | 323 | 1386 |
| `her` | 0 | 544 | 296 | 1284 |

**Fälle.** Die JUnit-Berichte der drei Läufe führen dieselben 322 Fälle mit demselben Ergebnis.

**Mehrkosten, Messung unter Last.** Gegenüber `ohne` braucht `hin` 30 % und `her` 19 % mehr CPU-Zeit (323 und 296 zu
249 s), die Spanne ist 19 bis 30 %. Die Speicherspitze liegt um 296 und 194 MiB höher. Aus der Wandzeit folgt keine
Aussage über den Schalter. Auch die CPU-Zeit hängt von der Last ab, deshalb gilt die Spanne nur für diesen Aufbau.

Eine frühere Reihe am Commit `0539882cc`, bei der die eigenen Mutationsläufe ruhten und andere Läufe weiterliefen,
brauchte 222, 279 und 283 s CPU-Zeit, also 26 und 27 % mehr. Ihre Sonde erfasste weniger Dateioperationen. Sie steht
hier zum Vergleich und geht in keine weitere Zahl ein.

**Reihenfolge (A5).** Verglichen sind je Testklasse die Methoden, Dateien, Ressourcen, äußeren Eingänge und
Konstanten aus `klasse`, `init` und `einmalig`. Alle 48 Testklassen stimmen in beiden Reihenfolgen überein. Einzige
Abweichung ist die Klassendatei des Messzusatzes `probe.Umkehr`. Welche Testklasse eine Klasse zuerst lädt, wechselt
mit der Reihenfolge; diese Zeilen sind nicht verglichen.

## Auswertung der 24 Slices

Die Vorschau rechnet jeden Abschnitt aus [`abschnitte.tsv`](eingang-je-testklasse/abschnitte.tsv) (Slice, Stand davor,
Stand danach, Zahl der Commits) gegen die Aufzeichnung `hin`. Eine Testklasse zählt für einen Slice, wenn einer seiner
Abschnitte sie trifft. Der Rest ist die Laufzeit dieser Klassen geteilt durch die Laufzeit aller Klassen in `hin`:
428,3 s für 48 Klassen, davon 301,1 s in der Persistenz. Der Aufbau der Testumgebung und das Übersetzen sind nicht
enthalten.

„geändert / fehlend“ zählt geänderte Methoden und Klassen und davon jene, die es am Stand der Aufzeichnung nicht mehr
gibt. Übersteigen die fehlenden ein Zehntel, trägt der Slice einen Stern und steht nicht in der Summe: Sein Rest kann
zu klein sein. Je Grund steht die Laufzeit der Klassen, die er trifft, in Klammern die Laufzeit der Klassen, die allein
er trifft.

| Slice | Abschnitte | Klassen | Laufzeit in s | Rest gesamt | Rest Persistenz | geändert / fehlend | je Grund in s (davon allein) |
|---|---|---|---|---|---|---|---|
| 820 * | 3 | 45 | 299,2 | 69,8 % | 99,4 % | 180 / 45 | AUFBAU 299,2 (0,0), METHODE 299,2 (0,0), RESSOURCE 110,1 (0,0) |
| 821 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 798 * | 2 | 1 | 110,1 | 25,7 % | 36,6 % | 15 / 9 | RESSOURCE 110,1 (110,1) |
| 776 | 2 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 642 | 3 | 0 | 0,0 | 0,0 % | 0,0 % | 3 / 0 | - |
| 567 * | 4 | 0 | 0,0 | 0,0 % | 0,0 % | 75 / 24 | - |
| 771 * | 3 | 46 | 301,1 | 70,3 % | 100,0 % | 156 / 93 | AUFBAU 301,1 (0,0), METHODE 301,1 (0,0), RESSOURCE 301,1 (0,0), SCHEMA 301,1 (0,0) |
| 784 | 3 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 785 | 2 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 777 | 1 | 1 | 110,1 | 25,7 % | 36,6 % | 9 / 0 | RESSOURCE 110,1 (110,1) |
| 789 * | 2 | 1 | 110,1 | 25,7 % | 36,6 % | 183 / 54 | RESSOURCE 110,1 (110,1) |
| 816 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 768 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 788 | 1 | 46 | 301,1 | 70,3 % | 100,0 % | 3 / 0 | METHODE 301,1 (0,0), RESSOURCE 215,5 (0,0), SCHEMA 301,1 (0,0) |
| 787 * | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 30 / 15 | - |
| 795 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 796 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 797 * | 1 | 1 | 110,1 | 25,7 % | 36,6 % | 69 / 21 | RESSOURCE 110,1 (110,1) |
| 799 | 2 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 805 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |
| 807 * | 1 | 1 | 110,1 | 25,7 % | 36,6 % | 34 / 15 | AUFBAU 110,1 (0,0), METHODE 110,1 (0,0), RESSOURCE 110,1 (0,0) |
| 808 * | 1 | 5 | 131,0 | 30,6 % | 43,5 % | 20 / 7 | AUFBAU 131,0 (11,0), METHODE 120,0 (0,0) |
| 809 * | 1 | 5 | 131,0 | 30,6 % | 43,5 % | 125 / 48 | AUFBAU 131,0 (20,8), METHODE 110,1 (0,0), RESSOURCE 110,1 (0,0) |
| 827 | 1 | 0 | 0,0 | 0,0 % | 0,0 % | 0 / 0 | - |


| Menge | Slices | Rest gesamt im Mittel | Rest Persistenz im Mittel |
|---|---|---|---|
| Summe, ohne Stern | 14 | 6,9 % | 9,8 % |
| mit Stern | 10 | 30,4 % | 43,3 % |
| alle | 24 | 16,7 % | 23,7 % |

Die Hochrechnung im Plan nannte für die Persistenz 24 bis 28 %. Die belastbare Summe liegt darunter. Sie enthält aber
zwölf Slices, die keine Testklasse der Integration treffen, und nur zwei, die eine treffen. Alle Slices mit mehr als
neun Änderungen stehen unter dem Stern. Die 9,8 % sind deshalb keine Vorhersage für einen Slice, der die
Persistenz ändert.

## Gründe

| Grund | Slices | Anteil an der Laufzeit, alle 24 | davon allein |
|---|---|---|---|
| RESSOURCE | 9 | 12,5 % | 4,3 % |
| METHODE | 6 | 12,1 % | 0,0 % |
| AUFBAU | 5 | 9,5 % | 0,3 % |
| SCHEMA | 2 | 5,9 % | 0,0 % |

Die übrigen Gründe der Liste kamen nicht vor. Über ein Zehntel der Laufzeit eines Slice entfällt allein ohne
`RESSOURCE`, bei den Slices 777, 789, 797 und 798 mit je 25,7 %.

- **Ursache:** Immer ist es `PersistenzVertragsfaelleTest` (110,1 s) mit dem ganzen Archiv `blf-testing.jar`. Jede
  Änderung im Modul `blf-testing` trifft damit diese Klasse, auch wenn sie keine geänderte Methode ausführt.
  `RecordStoreContract` liest `record-probe.yaml` über die Adresse der Ressource. Das öffnet wahrscheinlich das Archiv
  als Ganzes; einzeln geprüft ist dieser Zusammenhang nicht.
- **Vorschlag:** Die Ressource über den Klassenlader als Datenstrom lesen. Dann zählte allein ihr Inhalt. Ob das Archiv
  danach aus der Aufzeichnung verschwindet, prüft der Slice, der es ändert.

`SCHEMA` trifft alle 46 Klassen der Persistenz, weil die Aufzeichnung nicht weiß, welche Tabelle eine Testklasse
berührt. Allein trug der Grund in keinem der 24 Slices etwas bei. Zugriffszähler der Datenbank hätten hier keine Klasse
gespart.

## Grenzen

- Ein Lauf je Variante, unter wechselnder Last. Streuung ist nicht gemessen. Auch die Laufzeiten je Testklasse, mit
  denen der Rest gewichtet ist, stammen aus `hin` und damit aus einer Messung unter Last.
- Die aus den neutralen Daten erzeugten Schemas fehlen in den übersetzten Ständen der Abschnitte, weil ihr Erzeugen
  Docker braucht. Eine Änderung, die allein dort sichtbar wird, fehlt in der Tabelle.
- Die Vorschau vergleicht hier übersetzte Stände. Einrichtung und Umgebung vergleicht sie allein zwischen zwei
  Aufzeichnungen; sie kommen in der Tabelle nicht vor.

## Ablage

`ohne.last`, `hin.last` und `her.last` in [`eingang-je-testklasse/`](eingang-je-testklasse/) nennen Uhrzeit, Last,
verfügbaren Speicher in MiB und Zahl der Container. In `messung.sh` ist beim Ablegen der örtliche Pfad der Ausgabe
durch die Variable `ABLAGE` ersetzt. `mutationen.tsv` gehört zu §7 des
Slice-Plans. Aufzeichnungen, Protokolle der Läufe und Skripte der Auswertung liegen nicht bei.
