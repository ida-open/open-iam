**Vorgang:** slice-118
**Fund:** Das Review fuhr 15 Mutationen, elf an Stellen ohne Zeile der Mutationstabelle; vier überlebten. Zwei sind
äquivalent (F-3), zwei waren ohne Fall: der Zweig „nicht vergleichen“ in `permitted()` (F-4, M06) und der
`apply`-Zweig von `FakeTarget.violatingGrant` (F-5, M14). Die Pfade hinter `Attempt.read` und `Attempt.execute`
(Löschen, Wiederaufnahme, `verify`) haben keinen eigenen Fall, die Mutation färbt dort allein bestehende Fälle (F-7,
M08). Die Nacharbeit gab F-4 den fünften Fall und entfernte den Zweig von F-5; F-7 bleibt als Grenze mit Trigger.
