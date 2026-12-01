# Der Exit-Code eines Werkzeugs trennt Befund, Abbruch und Erfolg nicht so, wie sein Kopf es zusagt

**Sub-Area:** `*`

Ein Skript oder Target sagt im Kopf Exit 0, 1 und 2 zu; ein Fehlerpfad endet aber mit einem anderen Code als
zugesagt, etwa ein Werkzeugfehler mit 0 oder 1, oder ein Befund und ein Abbruch enden gleich.
