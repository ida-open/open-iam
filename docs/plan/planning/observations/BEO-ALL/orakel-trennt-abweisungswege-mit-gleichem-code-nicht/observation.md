# Das Orakel eines Falls trennt zwei Abweisungswege mit gleichem Code nicht

**Sub-Area:** `*`

Ein Fall erwartet einen Fehlercode, den zwei Prüfungen liefern können. Der Plan nennt die Prüfung, die der Fall belegen
soll, aber nicht, warum die andere am Aufbau nicht greift; fehlt die gemeinte Prüfung, bleibt der Fall grün, solange
die andere abweist. Erst Review oder Verifikation liest am Code nach, welcher Weg den Code liefert, und eine Mutation
an der gemeinten Stelle ist im Lauf des Falls nicht gesehen.
