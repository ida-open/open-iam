# Ein Hintergrundlauf der Komposition ändert den Aufbau eines Tests, bevor der Test ihn prüft

**Sub-Area:** `*`

Ein E2E-Fall legt Zeilen an und zählt sie danach. Ein Hintergrundlauf derselben Komposition verarbeitet sie planmäßig
dazwischen; der Fall ist je nach Zeitablauf grün oder rot, ohne dass das Produkt einen Fehler hat.
