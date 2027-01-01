# Tresoreinträge eines Befehls werden in zwei Durchgängen gesperrt

**Sub-Area:** `*`

Ein Befehl bindet zuerst die Tresoreinträge der gesetzten Werte und beim Schreiben die der fortgeführten, jeweils
aufsteigend. Die Sperrfolge nach `SPEC-386` Nr. 6 nennt unter den Tresoreinträgen keine Reihenfolge. Teilen zwei Objekte
zwei Einträge, können zwei Befehle gegenläufig warten. Die Datenbank bricht einen ab, er wird als `CONFLICT` ohne
Teilzustand wiederholt.

## Benannt, nicht gezählt

Der Prozessbefehl sperrt in derselben Folge.
