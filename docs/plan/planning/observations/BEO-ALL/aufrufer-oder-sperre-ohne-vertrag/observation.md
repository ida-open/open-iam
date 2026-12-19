# Eine Festlegung stützt sich auf einen Aufruf oder eine Sperre, die kein Vertrag trägt

**Sub-Area:** `*`

Eine Festlegung nennt einen Aufrufer, der den Vertrag nicht ruft oder ihm die verlangte Angabe nicht liefert, oder
sie begründet „genau einmal“ und „serialisiert“ allein am sequenziellen Ablauf. Unter gleichzeitigen Schreibern oder
Instanzen fehlt die Sperre im Port, und ein Bau muss Angabe oder Sperre erfinden; bleibt sie aus, wirkt eine Prüfung
fail-open.
