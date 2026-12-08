**Vorgang:** slice-219
**Fund:** Eine unzulässige Wirkung und Aufzeichnung nach versperrtem `resume` konnte bei einer identischen
Wiederholung grün bleiben. Der erste Fristaufbau enthielt keinen überlappenden jüngeren Eintrag, und am
Konfigurationsminimum konnte eine Wiederholung den Zeitanker verschieben, ohne das Orakel zu verletzen.
Die Nacharbeit prüft den unveränderten Lauf vor erneuter Verwendung der Kennung und staffelt die Uhrzeit
beider Einträge auch bei der Mindestfrist. Die produktive Fixture bleibt Aufgabe von `slice-168`.
**Quelle:** [Code-Review](../../../../done/wave-002-ports/archive.zip),
[Nachreview R2](../../../../done/wave-002-ports/archive.zip)
und [Nachreview R3](../../../../done/wave-002-ports/archive.zip).
