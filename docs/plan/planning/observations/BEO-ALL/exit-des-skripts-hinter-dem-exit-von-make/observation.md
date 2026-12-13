# Ein Skript unterscheidet Exit 1 und Exit 2, das `make`-Target dahinter nicht

**Sub-Area:** `*`

Ein Werkzeug unter `tools/repo/` trennt Exit 1 (Befund, Ausgabe geschrieben) von Exit 2 (Abbruch); das Target ruft es
als Rezept, und `make` endet bei beiden mit seinem eigenen Exit 2. Wer den Exit des Targets liest, kann Stand und
Abbruch nicht trennen; den Unterschied trägt allein die Zeile `Fehler 1` bzw. `Fehler 2` der Ausgabe.
