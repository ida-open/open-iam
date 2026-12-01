**Vorgang:** slice-046
**Fund:** Die Korrektur zu Review F-1 liest den Beispielbaum aus `git ls-files -co`, ohne zu prüfen, ob die Datei im
Arbeitsbaum liegt; eine gelöschte, noch versionierte Beispieldatei fehlt im Hash, der Lauf endet mit `tar`-Fehler als
`ERROR`, Exit 2 (Verifikation V-1).
