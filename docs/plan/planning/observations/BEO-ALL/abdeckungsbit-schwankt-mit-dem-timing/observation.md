# Die Messdatei einer Einheit schwankt mit dem Timing des Laufs

**Sub-Area:** `*`

Die Messdatei unter `stempel/` einer Einheit, deren Fälle Threads oder Zeitgrenzen nutzen, trägt ein Abdeckungsbit,
das zwischen Läufen mit gleichem Eingang kippt. Ein Lauf, der die Einheit fährt (etwa die Stichprobe), erzeugt dann
einen Diff in `stempel/`, der mit dem Slice nichts zu tun hat; wer ihn committet, hält eine zufällige Messung fest.
