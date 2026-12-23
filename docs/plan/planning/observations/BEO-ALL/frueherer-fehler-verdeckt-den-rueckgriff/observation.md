# Ein früherer Fehler verdeckt den, an dem ein Rückgriff hängt

**Sub-Area:** `*`

Ein Rückgriff oder eine Wiederholung hängt an genau einem Fehlercode. Liegen zwei Fehler zugleich vor und meldet eine
frühere Prüfung den anderen, bleibt der Rückgriff aus. Die Spezifikation nennt den Vorrang nicht, und jeder Fall prüft
nur einen Fehler auf einmal.
