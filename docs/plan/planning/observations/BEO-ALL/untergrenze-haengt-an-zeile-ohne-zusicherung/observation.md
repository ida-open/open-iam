# Eine Untergrenze hängt an einer Zeile, die nur zufällig gedeckt ist

**Sub-Area:** `*`

Die Untergrenze eines Moduls nach der Sperrklinke hat einen Spielraum von wenigen Zeilen, und mindestens eine davon
läuft allein, weil ein Testhelfer einen Parameter weglässt oder setzt, nicht weil ein Fall sie zusichert. Ändert ein
späterer Slice den Helfer, wird `make coverage-check` rot, ohne dass sich Hauptcode ändert. Die Zeile zählt im Gate,
belegt aber nichts.
