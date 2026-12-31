**Vorgang:** slice-821
**Fund:** Die Freigabe für zwei Gruppen hing am ganzen Quellsatz `durchstich` und an `repo.mk`. Damit hob jeder
geänderte Test sie auf, obwohl ein gewöhnlicher Test weder Rechner noch Dienste noch Grenzen ändert. In sieben Tagen
berührten 139 Commits die gebundenen Pfade, mit der neuen Abgrenzung 15. Jetzt bindet sie allein die Dateien, die den
Lauf starten, seine Dienste beschreiben oder ihn überwachen.
**Quelle:** [Plan](../../../../in-progress/slice-821-freigabe-fuer-zwei-embedded-gruppen-an-startumgebung-binden.md)
§1 und §3 A.
