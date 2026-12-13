# Eine erzeugte Datei auf `main` ist nach dem Zusammenführen veraltet

**Sub-Area:** `*`

Ein Slice erzeugt eine eingecheckte Datei aus dem Bestand neu (hier die Matrix der Festlegungen aus
`make spec-abdeckung`) und geht nach `main`, nachdem ein anderer Slice dort Eingänge dieser Datei geändert hat (Tags im
Testquelltext). Der Merge ist ohne Konflikt, die Datei auf `main` gibt den Stand vor dem anderen Slice wieder; kein
Gate erzeugt sie neu und vergleicht. Sichtbar wird es erst, wenn ein Lauf sie neu schreibt und einen sauberen
Arbeitsbaum verlangt.
