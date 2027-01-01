# Ein Mutationslauf trifft die Stelle nicht und steht trotzdem in der Liste der Belege

**Sub-Area:** `*`

Ein Skript ersetzt für eine Mutation ein Textmuster. Hat sich der Code seither geändert, trifft das Muster nichts, und
der Lauf prüft den unveränderten Stand oder gar nichts. Ohne Abbruch an dieser Stelle fehlt der Beleg, obwohl die
Mutation in der Liste steht.
