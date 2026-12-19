# Der Aufschlag einer Beobachtung je Aufruf im Adapter ist nicht gemessen

**Sub-Area:** `*`

Ein Adapter legt eine Beobachtung um jeden Aufruf an Verbindung, Anweisung und Ergebnis (etwa einen Proxy über
Reflexion). Keine Regel verlangt eine Messung je Slice, und die Messung der Skalierung läuft nicht an der Closure; ob
der Aufschlag das gemessene Verhältnis verschiebt, zeigt erst ein Lauf von `make skalierungsmessung`.
