# Belege zu ADR-0164

`modell.py` spielt die Standwahl an einem kleinen Prozess durch und vergleicht fünf Fassungen mit der sofortigen
Verarbeitung, also demselben Prozess ohne fremde Änderung nach dem Auslöser. Es ist ein Rechenmodell, kein Lauf des
Produkts: Es belegt die Regel, nicht den Code. Es braucht weder Netz noch Fremdwerkzeug und lief am 2026-12-23 am
Rechner, ohne Container.

- Ausführen: `python3 -I modell.py`; der Lauf dauert einige Minuten.
- **Prozess:** Eine Regel über `h` führt über eine Regel zu `b`, direkt oder über einen anderen Befehl zum Schritt S.
  S schreibt `c` aus einem Literal, einer Kopie, einem Regelresultat, einer Verknüpfung oder einem Pfadwert. Ein
  späterer Schritt liest `g` und `c` oder das aus `c` und `m` berechnete `k` und vergibt eine Rolle an U, entzieht sie
  oder tut nichts. `m` steht auch für einen Eingang über eine Relation.
- **Änderungen:** Vor S ändert P oder U eine Angabe, nach S ändert P auch `c` selbst und U die eigene Angabe `g` oder
  den Eingang `m`. Ein neuer Stand kann `k` anders berechnen; dann zählt U als Urheber der Aktivierung. Die
  Neuberechnung ist fertig, steht aus, oder allein der Auftrag aus der eigenen Schreibung ist fertig. Das über den
  Pfad gelesene Objekt besteht oder ist gelöscht.
- **Fassungen:** `main` ist die bisherige Regel, `A` die neue mit Anhalten, `B` die gewählte mit Entzug im Zweifel.
  `immer` ist die Gegenprobe zu `B`: Dort ist das berechnete Attribut auch ohne fremde Änderung offen, und U zählt über
  die Neuberechnung aus der eigenen Schreibung als hinzugekommen, auch wenn U nur vor dem Auslöser etwas gesetzt hat.
  `eng` ist die zweite Gegenprobe: Dort zählt für `k` nicht, wer eine Angabe geändert hat, die der Prozess nach `c`
  übernahm.
  Bei `main` steht die Regel der Spezifikation im Modell, nicht der Code. Urheber zählen, wie die Spezifikation es
  sagt: am gespeicherten `k` erst nach dem Auftrag, der sie einträgt.
- **Nicht im Modell:** Activities, Bestand, Pseudonymisierung, Quarantäne, Wegwechsel, Folgeinstanzen, unbestimmte
  Werte, nicht feststellbare fremde Änderungen, Entzüge hinter einem weiteren Schritt, mehrstufige Ableitungen,
  mehrere Schreibungen derselben Position und hinzugekommene Personen, die der Befehl nicht betrifft. Dafür gelten die
  Regeln und Prüffälle der ADR.

| Fassung | Recht, das sofort nicht entstünde | Recht aus eigener Angabe | Entzug bleibt aus | Wirkung aus veraltetem berechnetem Wert | Entzug von U abgewendet | Halt | Entzug im Zweifel, sofort nicht | davon auch `main` | Zweifel oder Halt ohne fremde Änderung |
|---|---|---|---|---|---|---|---|---|---|
| `main` | 275324 | 129580 | 500414 | 32444 | 35772 | 0 | 0 | 0 | 0 |
| `A` | 0 | 0 | 644800 | 0 | 0 | 3288268 | 0 | 0 | 0 |
| `immer` | 0 | 0 | 0 | 0 | 0 | 2498672 | 427572 | 269725 | 7720 |
| `eng` | 0 | 0 | 0 | 0 | 4288 | 2265428 | 358648 | 233354 | 0 |
| `B` | 0 | 0 | 0 | 0 | 0 | 2282708 | 360760 | 233930 | 0 |

Grundgesamtheit sind 18247680 Läufe, in denen der gelaufene Weg zu S führt. Ein `FAILED` zählt zusätzlich als „Entzug
bleibt aus“, wenn die sofortige Verarbeitung entzogen hätte. Die Zahlen zählen Kombinationen des Modells, keine
Häufigkeit im Betrieb.

- „Entzug von U abgewendet“ zählt Läufe, in denen die sofortige Verarbeitung entzöge, N ohne Entzug wirkt und der
  Entzug ohne die Handlungen von U nach dem Auslöser einträte.
- `B` hat keinen Lauf mit einem Fehler. Jeder Halt von `B` betrifft einen Lauf, in dem kein Entzug möglich war.
- Ohne fremde Änderung und ohne Aktivierung entzieht `B` nie im Zweifel und hält nie an; `immer` tut es in 7720
  Läufen. Gegenüber `immer` hält `B` 215964-mal seltener an.
- Mit `eng` wendet U in 4288 Läufen den eigenen Entzug ab, mit `B` in keinem. `B` rechnet nach dem Wortlaut der
  Spezifikation: Es zählt mit, was die eigene Schreibung von `c` las, samt ihrem Weg, auch wenn sie nichts änderte.
- In 192814 Läufen entzieht `main` und `B` nicht. In 178696 davon ergäbe auch die sofortige Verarbeitung keinen
  Entzug. In den übrigen 14118 steht die Neuberechnung aus: `main` wählt O, `B` wartet und wählt dann N, weil niemand
  Hinzugekommenes betroffen ist. In jedem dieser Läufe tut auch `main` dasselbe wie `B`, sobald die Neuberechnung
  fertig ist.

## Falltabelle

„Sofort“ ist, was die sofortige Verarbeitung im letzten Schritt täte. Die fünf Spalten nach „Läufe“ zählen Fehler.

| Weg | Wert O/N | Leser liest | Sofort | Läufe | `main` | `A` | `immer` | `eng` | `B` | Halt `B` |
|---|---|---|---|---|---|---|---|---|---|---|
| anderer | anderer | berechnet | entzieht | 449280 | 75184 | 110956 | 0 | 864 | 0 | 0 |
| anderer | anderer | berechnet | nichts | 698880 | 17724 | 0 | 0 | 0 | 0 | 146280 |
| anderer | anderer | berechnet | vergibt | 848640 | 18751 | 0 | 0 | 0 | 0 | 219728 |
| anderer | anderer | direkt | entzieht | 79872 | 26176 | 2788 | 0 | 0 | 0 | 0 |
| anderer | anderer | direkt | nichts | 139776 | 4268 | 0 | 0 | 0 | 0 | 3744 |
| anderer | anderer | direkt | vergibt | 179712 | 2566 | 0 | 0 | 0 | 0 | 5680 |
| anderer | gleich | berechnet | entzieht | 802560 | 131001 | 163860 | 0 | 0 | 0 | 0 |
| anderer | gleich | berechnet | nichts | 1236480 | 32316 | 0 | 0 | 0 | 0 | 241724 |
| anderer | gleich | berechnet | vergibt | 1493760 | 32139 | 0 | 0 | 0 | 0 | 357860 |
| anderer | gleich | direkt | entzieht | 144384 | 37216 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | direkt | nichts | 247296 | 3548 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | direkt | vergibt | 314880 | 2612 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | berechnet | entzieht | 380160 | 60019 | 89240 | 0 | 3424 | 0 | 0 |
| gleich | anderer | berechnet | nichts | 591360 | 19491 | 0 | 0 | 0 | 0 | 117970 |
| gleich | anderer | berechnet | vergibt | 718080 | 22489 | 0 | 0 | 0 | 0 | 177726 |
| gleich | anderer | direkt | entzieht | 67584 | 20864 | 3788 | 0 | 0 | 0 | 0 |
| gleich | anderer | direkt | nichts | 118272 | 2776 | 0 | 0 | 0 | 0 | 5168 |
| gleich | anderer | direkt | vergibt | 152064 | 1554 | 0 | 0 | 0 | 0 | 7940 |
| gleich | gleich | berechnet | entzieht | 1392000 | 222898 | 274168 | 0 | 0 | 0 | 0 |
| gleich | gleich | berechnet | nichts | 2150400 | 84540 | 0 | 0 | 0 | 0 | 401700 |
| gleich | gleich | berechnet | vergibt | 2601600 | 82976 | 0 | 0 | 0 | 0 | 597188 |
| gleich | gleich | direkt | entzieht | 249600 | 27856 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | direkt | nichts | 430080 | 2684 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | direkt | vergibt | 549120 | 1450 | 0 | 0 | 0 | 0 | 0 |
| unerreicht | anderer | berechnet | anderer Befehl | 1843200 | 40436 | 0 | 0 | 0 | 0 | 0 |
| unerreicht | anderer | direkt | anderer Befehl | 368640 | 0 | 0 | 0 | 0 | 0 | 0 |
