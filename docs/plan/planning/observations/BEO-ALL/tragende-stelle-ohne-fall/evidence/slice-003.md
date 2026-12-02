**Vorgang:** slice-003
**Fund:** Ein Schlüssel in `gradle/jvm-targets.properties`, der kein Artefakt nennt, wurde still ignoriert: Mit
`blf-micronault=25` blieb `make test` grün, obwohl das Übersetzungsziel nicht galt (Review F-2, MEDIUM). Die
Nachschau hielt fest, dass auch eine gelöschte Zeile `blf-micronaut=25` grün bleibt. Der Abgleich der Schlüssel gegen
die Artefakte ist behoben; den Wert 25 selbst hält kein Fall (Verifikation L-1).
