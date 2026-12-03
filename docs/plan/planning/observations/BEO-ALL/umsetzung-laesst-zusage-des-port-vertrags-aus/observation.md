# Eine Umsetzung eines Ports hält eine Zusage des Port-Vertrags nicht, und ihre Grenze nennt es nicht

**Sub-Area:** `*`

Die ausgelieferte Umsetzung eines Ports lässt eine Zusage aus, die die Spezifikation von jeder Umsetzung verlangt (hier:
Erlaubnis für eine nicht aktive Identität); die KDoc nennt Modell, Bedingungen und Lesesicht als Grenze, nicht diese
Zusage. Folgenlos, solange der Aufrufer die Eingabe nie füllt; mit dem ersten Aufrufer ist es eine Lücke im kritischen
Pfad.
