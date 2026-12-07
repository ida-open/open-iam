**Vorgang:** slice-219
**Fund:** Eine unzulässige Wirkung und Aufzeichnung nach versperrtem `resume` konnte bei einer identischen
Wiederholung grün bleiben. Der erste Fristaufbau enthielt keinen überlappenden jüngeren Eintrag, und am
Konfigurationsminimum konnte eine Wiederholung den Zeitanker verschieben, ohne das Orakel zu verletzen.
Die Nacharbeit prüft den unveränderten Lauf vor erneuter Verwendung der Kennung und staffelt die Uhrzeit
beider Einträge auch bei der Mindestfrist. Die produktive Fixture bleibt Aufgabe von `slice-168`.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-07-slice-219-code-review.md#findings),
[Nachreview R2](../../../../../../reviews/2026-12-07-slice-219-code-review-r2.md#findings)
und [Nachreview R3](../../../../../../reviews/2026-12-07-slice-219-code-review-r3.md#findings).
