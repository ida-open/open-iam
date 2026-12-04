# Die Mittel des Aufrufers der Fälle eines Ports stehen nicht in der Spezifikation

**Sub-Area:** `*`

Die Fälle eines Ports brauchen Mittel, die der Aufrufer dem Adapter stellt (Zustand setzen, Knoten anhalten, Puffer
fassen); sie stehen im Testkit, nicht in den Listen der Spezifikation, und ein Adapter-Autor liest sie aus dem Code.
