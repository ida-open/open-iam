# Belege zu ADR-0164

`modell.py` spielt die Standwahl an einem kleinen Prozess durch und prüft vier Fassungen gegen denselben Lauf ohne
fremde Änderungen. Es ist ein Rechenmodell, kein Lauf des Produkts: Es belegt die Regel, nicht den Code. Es braucht
weder Netz noch Fremdwerkzeug und lief am 2026-12-23 mit Python 3.15.3 am Rechner, ohne Container.

- Ausführen: `python3 -I modell.py`; die Tabelle unten schreibt `python3 -I tabelle.py <Verzeichnis>`.
- **Prozess:** Eine Regel über `h` führt über eine Regel zu `b`, direkt oder über einen anderen Befehl zum
  Schreibschritt S. S schreibt `c` aus einem Literal, einer Kopie, einem Regelresultat oder einer Berechnung. Ein
  späterer Schritt liest `c` und `g` und vergibt eine Rolle an U, entzieht sie oder tut nichts.
- **Änderungen:** U ändert eine Angabe vor dem Auslöser und `g` nach S; P ändert vor und nach S. Alle Belegungen sind
  durchgezählt.
- **Fehler** ist eine Rolle aus O, die der Lauf ohne fremde Änderungen nicht ergibt oder die an einer Angabe von U
  hängt, ohne dass U zählt, oder ein Entzug, der still ausbleibt. **Halt** ist ein sichtbares `FAILED`.
- **Nicht im Modell:** Relationspfade, berechnete Attribute, Bestand, Pseudonymisierung, Wegwechsel nach dem Leser und
  mehrere Schreibungen derselben Position. Dafür gelten die Regeln und Prüffälle der ADR.

| Fassung | Fehler | Halt |
|---|---|---|
| `weit`: ein Bit, gleicher Wert genügt (`687f0bf5e`) | 10757 | 0 |
| `eng`: ein Bit, gleicher Weg verlangt (`9f4a4c4fc`) | 13279 | 0 |
| `fund`: Fundstelle und Urheber (gewählt) | 0 | 3446 |
| `wert`: Wert und Urheber gespeichert | 0 | 0 |

Grundgesamtheit sind 483840 Läufe, in denen der gelaufene Weg zu S führt. Alle Halte entstehen bei einem
berechneten Wert. Die Zahlen zählen Kombinationen des Modells, keine Häufigkeit im Betrieb.

## Falltabelle

`b` steht für die Angabe, die nur eine Regel auf dem einen Weg liest. „O am Ende“ ist, was der Lauf ohne fremde
Änderungen im letzten Schritt täte. Die Spalten rechts zählen Fehler je Fassung, „Halt“ gehört zur gewählten.

| Weg | Wert O/N | N ändert | O ändert | Lesung von `b` | O am Ende | Läufe | weit | eng | Fundstelle | Halt | Wert |
|---|---|---|---|---|---|---|---|---|---|---|---|
| O erreicht S nicht | anderer | ja | nein | nur N | anderer Befehl | 34560 | 0 | 0 | 0 | 0 | 0 |
| O erreicht S nicht | anderer | nein | nein | nur N | anderer Befehl | 34560 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | ja | nur N | entzieht | 264 | 173 | 173 | 0 | 0 | 0 |
| anderer | anderer | ja | ja | nur N | nichts | 504 | 40 | 40 | 0 | 0 | 0 |
| anderer | anderer | ja | ja | nur N | vergibt | 672 | 24 | 24 | 0 | 0 | 0 |
| anderer | anderer | ja | ja | nur O | entzieht | 312 | 220 | 220 | 0 | 0 | 0 |
| anderer | anderer | ja | ja | nur O | nichts | 504 | 108 | 108 | 0 | 0 | 0 |
| anderer | anderer | ja | ja | nur O | vergibt | 624 | 56 | 56 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | beide | entzieht | 1152 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | beide | nichts | 2016 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | beide | vergibt | 2592 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | nur N | entzieht | 1488 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | nur N | nichts | 2688 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | nur N | vergibt | 3504 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | nur O | entzieht | 1584 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | nur O | nichts | 2688 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | ja | nein | nur O | vergibt | 3408 | 12 | 12 | 0 | 0 | 0 |
| anderer | anderer | nein | ja | beide | entzieht | 1152 | 644 | 644 | 0 | 0 | 0 |
| anderer | anderer | nein | ja | beide | nichts | 2016 | 175 | 175 | 0 | 0 | 0 |
| anderer | anderer | nein | ja | beide | vergibt | 2592 | 95 | 95 | 0 | 0 | 0 |
| anderer | anderer | nein | ja | nur N | entzieht | 1488 | 1006 | 1006 | 0 | 164 | 0 |
| anderer | anderer | nein | ja | nur N | nichts | 2688 | 190 | 190 | 0 | 322 | 0 |
| anderer | anderer | nein | ja | nur N | vergibt | 3504 | 108 | 108 | 0 | 296 | 0 |
| anderer | anderer | nein | ja | nur O | entzieht | 1584 | 1095 | 1095 | 0 | 142 | 0 |
| anderer | anderer | nein | ja | nur O | nichts | 2688 | 436 | 436 | 0 | 272 | 0 |
| anderer | anderer | nein | ja | nur O | vergibt | 3408 | 232 | 232 | 0 | 270 | 0 |
| anderer | anderer | nein | nein | nur N | entzieht | 264 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | nein | nein | nur N | nichts | 504 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | nein | nein | nur N | vergibt | 672 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | nein | nein | nur O | entzieht | 312 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | nein | nein | nur O | nichts | 504 | 0 | 0 | 0 | 0 | 0 |
| anderer | anderer | nein | nein | nur O | vergibt | 624 | 12 | 12 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | beide | entzieht | 3360 | 0 | 696 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | beide | nichts | 6048 | 0 | 120 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | beide | vergibt | 7872 | 0 | 60 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | nur N | entzieht | 2928 | 0 | 668 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | nur N | nichts | 5376 | 0 | 126 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | nur N | vergibt | 7056 | 0 | 63 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | nur O | entzieht | 2928 | 0 | 655 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | nur O | nichts | 5376 | 0 | 204 | 0 | 0 | 0 |
| anderer | gleich | ja | ja | nur O | vergibt | 7056 | 172 | 102 | 0 | 0 | 0 |
| anderer | gleich | ja | nein | nur N | entzieht | 1944 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | ja | nein | nur N | nichts | 3528 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | ja | nein | nur N | vergibt | 4608 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | ja | nein | nur O | entzieht | 1944 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | ja | nein | nur O | nichts | 3528 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | ja | nein | nur O | vergibt | 4608 | 76 | 76 | 0 | 0 | 0 |
| anderer | gleich | nein | ja | nur N | entzieht | 1944 | 464 | 464 | 0 | 0 | 0 |
| anderer | gleich | nein | ja | nur N | nichts | 3528 | 78 | 78 | 0 | 0 | 0 |
| anderer | gleich | nein | ja | nur N | vergibt | 4608 | 39 | 39 | 0 | 0 | 0 |
| anderer | gleich | nein | ja | nur O | entzieht | 1944 | 455 | 455 | 0 | 0 | 0 |
| anderer | gleich | nein | ja | nur O | nichts | 3528 | 132 | 132 | 0 | 0 | 0 |
| anderer | gleich | nein | ja | nur O | vergibt | 4608 | 66 | 66 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | beide | entzieht | 3360 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | beide | nichts | 6048 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | beide | vergibt | 7872 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | nur N | entzieht | 2928 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | nur N | nichts | 5376 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | nur N | vergibt | 7056 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | nur O | entzieht | 2928 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | nur O | nichts | 5376 | 0 | 0 | 0 | 0 | 0 |
| anderer | gleich | nein | nein | nur O | vergibt | 7056 | 172 | 172 | 0 | 0 | 0 |
| gleich | anderer | ja | nein | beide | entzieht | 1920 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | ja | nein | beide | nichts | 3360 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | ja | nein | beide | vergibt | 4320 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | ja | nein | keine | entzieht | 1152 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | ja | nein | keine | nichts | 2016 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | ja | nein | keine | vergibt | 2592 | 0 | 0 | 0 | 0 | 0 |
| gleich | anderer | nein | ja | beide | entzieht | 1920 | 1080 | 1080 | 0 | 272 | 0 |
| gleich | anderer | nein | ja | beide | nichts | 3360 | 175 | 175 | 0 | 534 | 0 |
| gleich | anderer | nein | ja | beide | vergibt | 4320 | 95 | 95 | 0 | 490 | 0 |
| gleich | anderer | nein | ja | keine | entzieht | 1152 | 786 | 786 | 0 | 142 | 0 |
| gleich | anderer | nein | ja | keine | nichts | 2016 | 264 | 264 | 0 | 272 | 0 |
| gleich | anderer | nein | ja | keine | vergibt | 2592 | 144 | 144 | 0 | 270 | 0 |
| gleich | gleich | ja | ja | beide | entzieht | 7104 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | ja | beide | nichts | 12768 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | ja | beide | vergibt | 16608 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | ja | keine | entzieht | 5472 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | ja | keine | nichts | 10080 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | ja | keine | vergibt | 13248 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | nein | beide | entzieht | 4512 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | nein | beide | nichts | 8064 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | nein | beide | vergibt | 10464 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | nein | keine | entzieht | 2208 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | nein | keine | nichts | 4032 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | ja | nein | keine | vergibt | 5280 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | nein | ja | beide | entzieht | 4512 | 956 | 956 | 0 | 0 | 0 |
| gleich | gleich | nein | ja | beide | nichts | 8064 | 170 | 170 | 0 | 0 | 0 |
| gleich | gleich | nein | ja | beide | vergibt | 10464 | 85 | 85 | 0 | 0 | 0 |
| gleich | gleich | nein | ja | keine | entzieht | 2208 | 506 | 506 | 0 | 0 | 0 |
| gleich | gleich | nein | ja | keine | nichts | 4032 | 144 | 144 | 0 | 0 | 0 |
| gleich | gleich | nein | ja | keine | vergibt | 5280 | 72 | 72 | 0 | 0 | 0 |
| gleich | gleich | nein | nein | beide | entzieht | 7104 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | nein | nein | beide | nichts | 12768 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | nein | nein | beide | vergibt | 16608 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | nein | nein | keine | entzieht | 5472 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | nein | nein | keine | nichts | 10080 | 0 | 0 | 0 | 0 | 0 |
| gleich | gleich | nein | nein | keine | vergibt | 13248 | 0 | 0 | 0 | 0 | 0 |
