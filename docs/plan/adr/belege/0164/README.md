# Belege zu ADR-0164

`modell.py` spielt die Standwahl an einem kleinen Prozess durch und vergleicht vier Fassungen mit der sofortigen
Verarbeitung, also demselben Prozess ohne fremde Änderung nach dem Auslöser. Es ist ein Rechenmodell, kein Lauf des
Produkts: Es belegt die Regel, nicht den Code. Es braucht weder Netz noch Fremdwerkzeug und lief am 2026-12-23 am
Rechner, ohne Container.

- Ausführen: `python3 -I modell.py`; der Lauf dauert einige Minuten.
- **Prozess:** Eine Regel über `h` führt über eine Regel zu `b`, direkt oder über einen anderen Befehl zum Schritt S.
  S schreibt `c` aus einem Literal, einer Kopie, einem Regelresultat, einer Verknüpfung oder einem Pfadwert. Ein
  späterer Schritt liest `g` und `c` oder das aus `c` und `m` berechnete `k` und vergibt eine Rolle an U, entzieht sie
  oder tut nichts. `m` steht auch für einen Eingang über eine Relation.
- **Änderungen:** P ändert vor und nach S, nach S auch `c` selbst, U nach S die eigene Angabe `g` oder den Eingang
  `m`. Ein neuer Stand kann `k` anders berechnen; dann zählt U als Urheber der Aktivierung. Die Neuberechnung ist
  fertig, steht aus, oder allein der Auftrag aus der eigenen Schreibung ist fertig. Das über den Pfad gelesene Objekt
  besteht oder ist gelöscht.
- **Fassungen:** `main` ist die bisherige Regel, `A` die neue mit Anhalten, `B` die gewählte mit Entzug im Zweifel.
  `immer` ist die Gegenprobe zu `B`: Dort ist das berechnete Attribut auch ohne fremde Änderung offen, und U zählt über
  die Neuberechnung aus der eigenen Schreibung als hinzugekommen, auch wenn U nur vor dem Auslöser etwas gesetzt hat.
  Bei `main` steht die Regel der Spezifikation im Modell, nicht der Code. Urheber zählen, wie die Spezifikation es
  sagt: am gespeicherten `k` erst nach dem Auftrag, der sie einträgt.
- **Nicht im Modell:** Activities, Bestand, Pseudonymisierung, Quarantäne, Wegwechsel, Folgeinstanzen, unbestimmte
  Werte, nicht feststellbare fremde Änderungen, Entzüge hinter einem weiteren Schritt, mehrstufige Ableitungen,
  mehrere Schreibungen derselben Position und hinzugekommene Personen, die der Befehl nicht betrifft. Dafür gelten die
  Regeln und Prüffälle der ADR.

| Fassung | Recht, das sofort nicht entstünde | Recht aus eigener Angabe | Entzug bleibt aus | Wirkung aus veraltetem berechnetem Wert | Halt | Entzug im Zweifel, sofort nicht | davon auch `main` | Zweifel oder Halt ohne fremde Änderung |
|---|---|---|---|---|---|---|---|---|
| `main` | 193804 | 109960 | 235416 | 32444 | 0 | 0 | 0 | 0 |
| `A` | 0 | 0 | 344784 | 0 | 1751756 | 0 | 0 | 0 |
| `immer` | 0 | 0 | 0 | 0 | 1321288 | 227276 | 139673 | 7720 |
| `B` | 0 | 0 | 0 | 0 | 1212492 | 194480 | 123566 | 0 |

Grundgesamtheit sind 9953280 Läufe, in denen der gelaufene Weg zu S führt. Ein `FAILED` zählt zusätzlich als „Entzug
bleibt aus“, wenn die sofortige Verarbeitung entzogen hätte. Die Zahlen zählen Kombinationen des Modells, keine
Häufigkeit im Betrieb.

- `B` hat keinen Lauf mit einem Fehler. Jeder Halt von `B` betrifft einen Lauf, in dem kein Entzug möglich war.
- Ohne fremde Änderung und ohne Aktivierung entzieht `B` nie im Zweifel und hält nie an; `immer` tut es in 7720
  Läufen. Kein fälliger Entzug geht dadurch verloren. Gegenüber `immer` hält `B` 108796-mal seltener an.
- In 103702 Läufen entzieht `main` und `B` nicht. In 91136 davon ergäbe auch die sofortige Verarbeitung keinen Entzug.
  In den übrigen 12566 steht die Neuberechnung aus: `main` wählt O, `B` wartet und wählt dann N, weil niemand
  Hinzugekommenes betroffen ist. In jedem dieser Läufe tut auch `main` dasselbe wie `B`, sobald die Neuberechnung
  fertig ist.

## Falltabelle

„Sofort“ ist, was die sofortige Verarbeitung im letzten Schritt täte. Die vier Spalten nach „Läufe“ zählen Fehler.

| Weg | Wert O/N | Leser liest | Sofort | Läufe | `main` | `A` | `immer` | `B` | Halt `B` |
|---|---|---|---|---|---|---|---|---|---|
| anderer | anderer | berechnet | entzieht | 224640 | 35776 | 53764 | 0 | 0 | 0 |
| anderer | anderer | berechnet | nichts | 349440 | 15708 | 0 | 0 | 0 | 69300 |
| anderer | anderer | berechnet | vergibt | 424320 | 16105 | 0 | 0 | 0 | 104812 |
| anderer | anderer | direkt | entzieht | 39936 | 11632 | 932 | 0 | 0 | 0 |
| anderer | anderer | direkt | nichts | 69888 | 4268 | 0 | 0 | 0 | 1312 |
| anderer | anderer | direkt | vergibt | 89856 | 2566 | 0 | 0 | 0 | 1712 |
| anderer | gleich | berechnet | entzieht | 401280 | 60897 | 79908 | 0 | 0 | 0 |
| anderer | gleich | berechnet | nichts | 618240 | 26100 | 0 | 0 | 0 | 116500 |
| anderer | gleich | berechnet | vergibt | 746880 | 25727 | 0 | 0 | 0 | 173020 |
| anderer | gleich | direkt | entzieht | 72192 | 11296 | 0 | 0 | 0 | 0 |
| anderer | gleich | direkt | nichts | 123648 | 3548 | 0 | 0 | 0 | 0 |
| anderer | gleich | direkt | vergibt | 157440 | 2612 | 0 | 0 | 0 | 0 |
| gleich | anderer | berechnet | entzieht | 190080 | 28387 | 43344 | 0 | 0 | 0 |
| gleich | anderer | berechnet | nichts | 295680 | 11715 | 0 | 0 | 0 | 55918 |
| gleich | anderer | berechnet | vergibt | 359040 | 12763 | 0 | 0 | 0 | 85066 |
| gleich | anderer | direkt | entzieht | 33792 | 9200 | 1292 | 0 | 0 | 0 |
| gleich | anderer | direkt | nichts | 59136 | 2776 | 0 | 0 | 0 | 1824 |
| gleich | anderer | direkt | vergibt | 76032 | 1554 | 0 | 0 | 0 | 2484 |
| gleich | gleich | berechnet | entzieht | 852480 | 125710 | 165544 | 0 | 0 | 0 |
| gleich | gleich | berechnet | nichts | 1317120 | 55492 | 0 | 0 | 0 | 241328 |
| gleich | gleich | berechnet | vergibt | 1593600 | 54710 | 0 | 0 | 0 | 359216 |
| gleich | gleich | direkt | entzieht | 152832 | 8512 | 0 | 0 | 0 | 0 |
| gleich | gleich | direkt | nichts | 263424 | 2684 | 0 | 0 | 0 | 0 |
| gleich | gleich | direkt | vergibt | 336384 | 1450 | 0 | 0 | 0 | 0 |
| unerreicht | anderer | berechnet | anderer Befehl | 921600 | 40436 | 0 | 0 | 0 | 0 |
| unerreicht | anderer | direkt | anderer Befehl | 184320 | 0 | 0 | 0 | 0 | 0 |
