# Ein Fall wartet bis zur Zeitgrenze, weil der Test die Antwort nicht liest oder nicht abholt

**Sub-Area:** `*`

Ein Test mit eigenem Server oder Handler flackert unter Last; die Ursache liegt im Aufbau des Tests, nicht im geprüften
Code, und erst ein Lauf unter Last (nicht der Lauf ohne) zeigt sie.
