# Ein Fall mit Frist erreicht auf einem langsamen Rechner seinen Ausgang über einen anderen Weg

**Sub-Area:** `*`

Ein Fall lässt eine Frist ablaufen, um einen bestimmten Fehler der Datenhaltung herbeizuführen (etwa `57014` an einer
gesperrten Tabelle). Auf einem langsamen Rechner läuft die Frist schon vor der ersten Anweisung ab; der Fall endet mit
demselben Ergebnis über einen anderen Zweig und bleibt grün, prüft aber den Zustand nicht, den sein Name nennt. Kein
Lauf unterscheidet die beiden Wege.
