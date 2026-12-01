**Vorgang:** slice-046
**Fund:** Der Stempel des Fixture-Satzes sagt zu, dass sich die Eingänge nicht geändert haben; der Hash nimmt ignorierte
Dateien unter `build/`, `.gradle/` und `.kotlin/` aus, der Lauf kopierte und zählte sie im Beispielbaum mit. Eine solche
Datei ließ den Satz `uebernommen PASS` melden, der echte Lauf endete rot (Review F-1, behoben in `03cdec8`).
