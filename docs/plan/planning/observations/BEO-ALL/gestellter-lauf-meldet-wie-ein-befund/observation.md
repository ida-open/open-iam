# Die Ausgabe eines gestellten Probe-Laufs liest sich wie ein Befund am echten Bestand

**Sub-Area:** `*`

Eine Probe in `make gates` stellt einen Lauf gegen eine Kopie und gibt dessen Meldungen ungekennzeichnet aus („offener
Belegentzug; Stempel … geloescht“); der echte Bestand bleibt unverändert. Wer die Ausgabe liest, hält die Zeile für
einen Befund am Arbeitsbaum, bis er `git status` und den Stempel prüft.
