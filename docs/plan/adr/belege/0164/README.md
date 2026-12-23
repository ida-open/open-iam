# Belege zu ADR-0164

`modell.py` spielt die Standwahl an einem kleinen Prozess durch und vergleicht drei Fassungen mit der sofortigen
Verarbeitung, also demselben Prozess ohne fremde Änderung nach dem Auslöser. Es ist ein Rechenmodell, kein Lauf des
Produkts: Es belegt die Regel, nicht den Code. Es braucht weder Netz noch Fremdwerkzeug und lief am 2026-12-23 am
Rechner, ohne Container.

- Ausführen: `python3 -I modell.py`; der Lauf dauert einige Minuten.
- **Prozess:** Eine Regel über `h` führt über eine Regel zu `b`, direkt oder über einen anderen Befehl zum Schritt S.
  S schreibt `c` aus einem Literal, einer Kopie, einem Regelresultat, einer Verknüpfung oder einem Pfadwert. Ein
  späterer Schritt liest `g` und `c` oder das aus `c` und `m` berechnete `k` und vergibt eine Rolle an U, entzieht sie
  oder tut nichts. `m` steht auch für einen Eingang über eine Relation.
- **Änderungen:** P ändert vor und nach S, U nach S die eigene Angabe `g` oder den Eingang `m`. Ein neuer Stand kann
  `k` anders berechnen; dann zählt U als Urheber der Aktivierung. Die Neuberechnung ist fertig, steht aus, oder allein
  der Auftrag aus der eigenen Schreibung ist fertig. Das über den Pfad gelesene Objekt besteht oder ist gelöscht.
- **Fassungen:** `main` ist die bisherige Regel, `A` die neue mit Anhalten, `B` die gewählte mit Entzug im Zweifel.
  Bei `main` steht die Regel der Spezifikation im Modell, nicht der Code. Urheber zählen, wie die Spezifikation es
  sagt: am gespeicherten `k` erst nach dem Auftrag, der sie einträgt.
- **Nicht im Modell:** Activities, Bestand, Pseudonymisierung, Quarantäne, Wegwechsel, Folgeinstanzen, unbestimmte
  Werte, Entzüge hinter einem weiteren Schritt, mehrstufige Ableitungen, mehrere Schreibungen derselben Position und
  hinzugekommene Personen, die der Befehl nicht betrifft. Dafür gelten die Regeln und Prüffälle der ADR.

| Fassung | Recht, das sofort nicht entstünde | Recht aus eigener Angabe | Entzug bleibt aus | Wirkung aus veraltetem berechnetem Wert | Halt | Entzug im Zweifel, sofort nicht | davon auch `main` |
|---|---|---|---|---|---|---|---|
| `main` | 137474 | 80930 | 168557 | 23704 | 0 | 0 | 0 |
| `A` | 0 | 0 | 265644 | 0 | 1380392 | 0 | 0 |
| `B` | 0 | 0 | 0 | 0 | 945424 | 169324 | 109274 |

Grundgesamtheit sind 7464960 Läufe, in denen der gelaufene Weg zu S führt. Ein `FAILED` zählt zusätzlich als „Entzug
bleibt aus“, wenn die sofortige Verarbeitung entzogen hätte. Die Zahlen zählen Kombinationen des Modells, keine
Häufigkeit im Betrieb.

- `B` hat keinen Lauf mit einem Fehler. Jeder Halt von `B` betrifft einen Lauf, in dem kein Entzug möglich war.
- In 66608 Läufen entzieht `main` und `B` nicht. In 57504 davon ergäbe auch die sofortige Verarbeitung keinen Entzug.
  In den übrigen 9104 steht die Neuberechnung aus: `main` wählt O, weil N mit dem veralteten Wert noch eine Angabe von
  U liest. `B` wartet; danach liest N sie nicht mehr, niemand Hinzugekommenes ist betroffen, und der aktuelle Stand
  gilt. So entscheidet auch `main`, sobald die Neuberechnung fertig ist.

## Falltabelle

„Sofort“ ist, was die sofortige Verarbeitung im letzten Schritt täte. Die drei Spalten danach zählen Fehler.

| Weg | Wert O/N | Leser liest | Sofort | Läufe | `main` | `A` | `B` | Halt `B` |
|---|---|---|---|---|---|---|---|---|
| anderer | anderer | berechnet | entzieht | 168480 | 27271 | 43396 | 0 | 0 |
| anderer | anderer | berechnet | nichts | 262080 | 12066 | 0 | 0 | 53196 |
| anderer | anderer | berechnet | vergibt | 318240 | 12022 | 0 | 0 | 80484 |
| anderer | anderer | direkt | entzieht | 29952 | 10800 | 804 | 0 | 0 |
| anderer | anderer | direkt | nichts | 52416 | 4088 | 0 | 0 | 1248 |
| anderer | anderer | direkt | vergibt | 67392 | 2316 | 0 | 0 | 1020 |
| anderer | gleich | berechnet | entzieht | 300960 | 43728 | 61096 | 0 | 0 |
| anderer | gleich | berechnet | nichts | 463680 | 18729 | 0 | 0 | 87762 |
| anderer | gleich | berechnet | vergibt | 560160 | 18874 | 0 | 0 | 142302 |
| anderer | gleich | direkt | entzieht | 54144 | 4480 | 0 | 0 | 0 |
| anderer | gleich | direkt | nichts | 92736 | 1012 | 0 | 0 | 0 |
| anderer | gleich | direkt | vergibt | 118080 | 1178 | 0 | 0 | 0 |
| gleich | anderer | berechnet | entzieht | 142560 | 21253 | 34320 | 0 | 0 |
| gleich | anderer | berechnet | nichts | 221760 | 8823 | 0 | 0 | 42166 |
| gleich | anderer | berechnet | vergibt | 269280 | 9369 | 0 | 0 | 63826 |
| gleich | anderer | direkt | entzieht | 25344 | 8496 | 1100 | 0 | 0 |
| gleich | anderer | direkt | nichts | 44352 | 2656 | 0 | 0 | 1728 |
| gleich | anderer | direkt | vergibt | 57024 | 1494 | 0 | 0 | 1396 |
| gleich | gleich | berechnet | entzieht | 639360 | 89418 | 124928 | 0 | 0 |
| gleich | gleich | berechnet | nichts | 987840 | 39580 | 0 | 0 | 179920 |
| gleich | gleich | berechnet | vergibt | 1195200 | 39770 | 0 | 0 | 290376 |
| gleich | gleich | direkt | entzieht | 114624 | 3232 | 0 | 0 | 0 |
| gleich | gleich | direkt | nichts | 197568 | 716 | 0 | 0 | 0 |
| gleich | gleich | direkt | vergibt | 252288 | 358 | 0 | 0 | 0 |
| unerreicht | anderer | berechnet | anderer Befehl | 691200 | 28936 | 0 | 0 | 0 |
| unerreicht | anderer | direkt | anderer Befehl | 138240 | 0 | 0 | 0 | 0 |
