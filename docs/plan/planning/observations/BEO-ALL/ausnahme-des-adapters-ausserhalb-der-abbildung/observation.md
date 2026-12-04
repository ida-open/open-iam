# Eine Ausnahme eines Driven Ports erreicht den Aufrufer unabgebildet oder gilt im Prüfaufbau für jede Art

**Sub-Area:** `*`

Die Spezifikation bildet eine Ausnahme des Adapters auf einen Fehlercode ab (hier `FAILED` mit `POLICY_UNAVAILABLE`);
ein Aufruf des Ports liegt außerhalb des Abschnitts, der abbildet, oder das Double zählt jede Ausnahme als diese
Abbildung. Kein Fall wirft an der Stelle.
