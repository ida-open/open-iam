# Eine Prüfung nach der Sperre hängt an der Isolationsstufe, die niemand festlegt

**Sub-Area:** `*`

Der Code nimmt eine Sperre und prüft danach den Bestand, setzt aber die Isolationsstufe nicht. Unter
`repeatable read` als Vorgabe entsteht das Lesebild vor der Sperre, und die Prüfung sieht den Commit nicht, auf den sie
gewartet hat. Mit der üblichen Vorgabe ist jeder Fall grün.
