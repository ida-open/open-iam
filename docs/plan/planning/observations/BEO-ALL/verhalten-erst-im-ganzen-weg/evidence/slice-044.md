**Vorgang:** slice-044
**Fund:** Das Rückschreiben der Neuberechnung startet eine dritte Instanz `rolle_bei_aenderung`, drei Instanzen für
zwei Mutationen (Review F-4). `ProzessTest` aus `slice-042` fährt keinen Worker der Neuberechnung; sichtbar wurde sie
erst im ganzen Weg, nachdem `slice-040` bis `slice-042` geschlossen waren.
