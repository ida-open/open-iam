**Stand:** verkörpert — `.harness/skills/reviewer.md` §Klassifikation, MEDIUM „Tragende Stelle ohne Fall“
· seit wave-010-durchstich; dazu `.claude/commands/implement-slice.md` Schritt 19, Regel „jeder Teil der Bedingung
wird mutiert“ · seit wave-012-teststufen. Zu den Teilen gehören der Schlüssel, unter dem ein Zustand gilt (Mandant,
Geltungsraum; Verifikation von `slice-329`, V-1) und die Wahl eines Verfahrens, dessen Prüfung eine Bibliothek leistet
(Name der `KeyFactory`; Verifikation von `slice-357`, V-1). Der zweite Zielort war der Closure von `wave-004-kern`
zugewiesen und ist mit der Closure von `wave-012-teststufen` vorgezogen.

**Prosa-Form ausgeschöpft:** Die Klasse kehrt nach der Verkörperung in fast jedem Slice wieder. Der mechanische Sensor,
der sie fangen würde, ist eine Mutationsprobe als Werkzeug über die Klassen des Diffs (für die JVM etwa PIT), deren
überlebende Mutanten einen Befund ergeben. Kein Werkzeug dafür ist gepinnt, und ein solches Gate verlangt eine ADR;
die Entscheidung liegt beim Menschen (Closure-Notiz von `wave-012-teststufen`, Steering-Loop-Einträge).

**Wirkung seit slice-334:** Die Liste tragender Stellen entsteht aus dem Code des Gegenstands, nicht aus den Fällen
und nicht aus den Zeilen ohne Fall (`wave-011-testabdeckung` §5, Regel 1); Träger der Mandantenkennung der Engine:
slice-438.

**Wirkung seit slice-433:** Kein neuer Träger: Die Klasse „überlebende Mutation als gleichwertig geführt“
stand mit Probe Cb im Review und schloss mit den Listeneinträgen als Nachbarn; die Wellen-Closure liest den Eintrag.
