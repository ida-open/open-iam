# Ein neuer Konstruktorparameter ändert die Binärsignatur generierter Methoden

**Sub-Area:** `*`

Ein Diff ergänzt den Hauptkonstruktor einer öffentlichen `data class` um einen Parameter und hält den alten
Konstruktor per Überladung. Die vom Compiler erzeugten Methoden (`copy`, `componentN`) ändern dabei ihre
JVM-Signatur; bereits kompilierte Aufrufer brechen, obwohl der Quelltext kompatibel aussieht. Kein Gate vergleicht die
Binärsignaturen generierter Methoden; das Review findet es.
