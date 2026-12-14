# Ein Commit nennt den Lauf der Stempel und löscht Stempel seiner Einheiten

**Sub-Area:** `*`

Ein Commit mit der Nachricht „Ergebnis von make test, make gates und make integration-test“ löscht Dateien unter
`stempel/`, die sein Lauf neu hätte schreiben sollen; die Einheit hat danach keinen eingecheckten Stempel. `make
stempel-check` endet trotzdem mit Exit 0, weil es die Einheit fährt und den Stempel selbst schreibt; erst der Vergleich
des Stempelbaums mit der Basis zeigt die Löschung. Nahe bei `BEO-ALL/nachweis-deckt-den-baum-nicht-den-commit` (dort
trägt der Stempel einen anderen Inhalt als der Commit).
