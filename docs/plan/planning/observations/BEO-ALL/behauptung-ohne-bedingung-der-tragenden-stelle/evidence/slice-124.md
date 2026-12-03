**Vorgang:** slice-124
**Fund:** Die Anleitung `bauen-und-testen.md` sagte „Exit 0 heißt abgelegt, nicht Version geprüft“; das Skript
  bricht bei einem abgelegten d-check, das nicht das Image aus `d-check.mk` führt, mit Exit 1 ab (Review F-3, LOW).
  Der Satz ist für die Werkzeuge aus `tool-pins.txt` wahr, für d-check falsch. Die Anleitung nennt den Exit 1 jetzt.
