# Der Beleg einer `notApplicable`-Ausnahme ist Prosa, die kein Gate liest

**Sub-Area:** `*`

Die Spezifikation lässt einen Fall als `notApplicable` entfallen, wenn der Bericht des Vertragstests die Zeile der
Tabelle als Begründung nennt; ob ein Connector das tut und ob die Zeile stimmt, prüft kein Test und kein Gate. Ein
Connector kann den Fall ohne Begründung auslassen.
