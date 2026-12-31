# Prüfen und Lesen einer geteilten Datei laufen ohne gemeinsame Sperre

**Sub-Area:** `*`

Ein Programm prüft, ob eine gemeinsam genutzte Datei vorliegt, und liest sie in einem zweiten Schritt. Ein anderes
löscht sie ohne dieselbe Sperre. Liegt das Löschen zwischen beiden Schritten, endet das lesende Programm mit einem
Fehler, der wie ein eigener Defekt aussieht.
