# Belege zu ADR-0164

`modell.py` spielt die Standwahl an einem kleinen Prozess durch und vergleicht drei Fassungen mit der sofortigen
Verarbeitung, also demselben Prozess ohne fremde Änderung nach dem Auslöser. Es ist ein Rechenmodell, kein Lauf des
Produkts: Es belegt die Regel, nicht den Code. Es braucht weder Netz noch Fremdwerkzeug und lief am 2026-12-23 am
Rechner, ohne Container.

- Ausführen: `python3 -I modell.py`; der Lauf dauert einige Minuten.
- **Prozess:** Eine Regel über `h` führt über eine Regel zu `b`, direkt oder über einen anderen Befehl zum Schritt S. S
  schreibt `c` aus einem Literal, einer Kopie, einem Regelresultat, einer Berechnung oder einem Pfadwert. Ein späterer
  Schritt liest `g` und `c` oder das aus `c` und `m` berechnete `k` und vergibt eine Rolle an U, entzieht sie oder tut
  nichts.
- **Änderungen:** P ändert vor und nach S, U nach S die eigene Angabe `g`. Die Neuberechnung von `k` ist fertig oder
  steht aus; das über den Pfad gelesene Objekt besteht oder ist gelöscht.
- **Fassungen:** `main` ist die bisherige Regel, `fund` die Fundstelle mit Halt, `neu` die gewählte. Bei `main` steht
  die Regel der Spezifikation im Modell, nicht der Code.
- **Nicht im Modell:** Activities, Bestand, Pseudonymisierung, Quarantäne, Wegwechsel nach dem Leser, mehrstufige
  Ableitungen und mehrere Schreibungen derselben Position. Dafür gelten die Regeln und Prüffälle der ADR.

| Fassung | Recht, das sofort nicht entstünde | Recht aus eigener Angabe | Entzug bleibt aus | Wirkung aus veraltetem berechnetem Wert | Halt |
|---|---|---|---|---|---|
| `main` | 79450 | 12774 | 92070 | 48494 | 0 |
| `fund` | 0 | 496 | 166602 | 223062 | 764424 |
| `neu` | 0 | 0 | 5872 | 0 | 25888 |

Grundgesamtheit sind 5160960 Läufe, in denen der gelaufene Weg zu S führt. Ein `FAILED` zählt zusätzlich als „Entzug
bleibt aus“, wenn die sofortige Verarbeitung entzogen hätte. Die Zahlen zählen Kombinationen des Modells, keine
Häufigkeit im Betrieb.

- Alle Fehler und Halte von `neu` entstehen, wenn das über den Pfad gelesene Objekt gelöscht ist und O einen Wert
  ergab, der in keiner Version steht.
- In 1948 dieser Läufe bleibt ein Entzug aus, obwohl `main` keinen Fehler zeigt; in 1900 davon entzieht `main`, weil der
  überholte Wert zufällig zum selben Ergebnis führt.
- In 9760 Läufen entzieht `neu` bei offener Position nach dem aktuellen Stand, die sofortige Verarbeitung nicht.

## Falltabelle

„Sofort“ ist, was die sofortige Verarbeitung im letzten Schritt täte. Die drei Spalten danach zählen Fehler.

| Weg | Wert O/N | Leser liest | Sofort | Läufe | `main` | `fund` | `neu` | Halt `neu` |
|---|---|---|---|---|---|---|---|---|
| anderer | anderer | berechnet | entzieht | 76032 | 11438 | 33585 | 1644 | 1644 |
| anderer | anderer | berechnet | nichts | 118272 | 5241 | 8709 | 0 | 2328 |
| anderer | anderer | berechnet | vergibt | 143616 | 5360 | 9012 | 0 | 3408 |
| anderer | anderer | direkt | entzieht | 33792 | 11548 | 1640 | 820 | 820 |
| anderer | anderer | direkt | nichts | 59136 | 3452 | 0 | 0 | 1336 |
| anderer | anderer | direkt | vergibt | 76032 | 1950 | 0 | 0 | 1264 |
| anderer | gleich | berechnet | entzieht | 216064 | 24170 | 61610 | 0 | 0 |
| anderer | gleich | berechnet | nichts | 340480 | 12391 | 21966 | 0 | 0 |
| anderer | gleich | berechnet | vergibt | 416256 | 12380 | 30126 | 0 | 0 |
| anderer | gleich | direkt | entzieht | 94464 | 10916 | 0 | 0 | 0 |
| anderer | gleich | direkt | nichts | 170240 | 2272 | 0 | 0 | 0 |
| anderer | gleich | direkt | vergibt | 221696 | 1824 | 0 | 0 | 0 |
| gleich | anderer | berechnet | entzieht | 64512 | 9094 | 27212 | 2260 | 2260 |
| gleich | anderer | berechnet | nichts | 100352 | 3950 | 7028 | 0 | 3284 |
| gleich | anderer | berechnet | vergibt | 121856 | 4346 | 7298 | 0 | 4752 |
| gleich | anderer | direkt | entzieht | 28672 | 9196 | 2296 | 1148 | 1148 |
| gleich | anderer | direkt | nichts | 50176 | 2194 | 0 | 0 | 1884 |
| gleich | anderer | direkt | vergibt | 64512 | 1202 | 0 | 0 | 1760 |
| gleich | gleich | berechnet | entzieht | 300544 | 32422 | 82974 | 0 | 0 |
| gleich | gleich | berechnet | nichts | 473088 | 16780 | 29602 | 0 | 0 |
| gleich | gleich | berechnet | vergibt | 578048 | 16184 | 39718 | 0 | 0 |
| gleich | gleich | direkt | entzieht | 131584 | 5444 | 0 | 0 | 0 |
| gleich | gleich | direkt | nichts | 236544 | 1100 | 0 | 0 | 0 |
| gleich | gleich | direkt | vergibt | 307712 | 550 | 0 | 0 | 0 |
| unerreicht | anderer | berechnet | anderer Befehl | 491520 | 27384 | 27384 | 0 | 0 |
| unerreicht | anderer | direkt | anderer Befehl | 245760 | 0 | 0 | 0 | 0 |
