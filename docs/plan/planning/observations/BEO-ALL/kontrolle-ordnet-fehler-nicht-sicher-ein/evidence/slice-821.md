**Vorgang:** slice-821
**Fund:** Nach einem roten Lauf mit zwei Gruppen entscheidet eine serielle Kontrolle am selben Stand, ob der Fehler
nur im Parallelbetrieb auftritt. Ein auch seriell unsteter Test kann in der Kontrolle bestehen und kostet dann eine
gültige Freigabe. Ändert jemand vorher den Stand, entfällt die Kontrolle, und der Fehler bleibt ungeklärt. Beobachtet
wurde beides nicht.
**Quelle:** [Plan](../../../../in-progress/slice-821-freigabe-fuer-zwei-embedded-gruppen-an-startumgebung-binden.md)
§6.
