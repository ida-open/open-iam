# Eine Mutation gilt am Gegenstand als äquivalent, sein Aufrufer hängt an der Form

**Sub-Area:** `*`

Eine grüne Mutation wird als äquivalent geführt, weil die Spezifikation für den Gegenstand die Form nicht festlegt
(`null` oder Wurf). Ein Aufrufer im Hauptcode bildet aber nur eine der Formen auf seinen Fehlercode ab; unter der
Mutation erreichte ihn eine andere Ausnahme. Die Äquivalenz gilt am Gegenstand, nicht am Aufrufer, und kein Fall hängt
an dem Vertrag zwischen beiden.
