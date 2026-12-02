# Die Form der Eingabe wird vor der Berechtigung geprüft

**Sub-Area:** `*`

Ein Driving Port prüft die Eingabe, bevor er die Berechtigung prüft, obwohl die Spezifikation die Berechtigung vor den
Inhalten verlangt; wer nicht berechtigt ist, bekommt den Eingabefehler statt `ACCESS_DENIED`.
