**Vorgang:** slice-371
**Fund:** Detekt `2.0.0-alpha.6` liest die Pfade aus einer Argumentdatei, die JCommander an Leerraum teilt; die Teile
  hinter einer Teilung gehen still an den versteckten Hauptparameter `freeCompilerArgs` (Review F-2, INFO). Ohne die
  Abweisung von Leerraum in `tools/repo/solid-check.sh` endet ein Lauf mit Exit 1 und verliert den Befund der
  geteilten Datei (Verifikation G5). Für Konsist prüft das Gate, dass es genau die genannten Dateien liest, für Detekt
  nicht (V-2, INFO). Gehalten allein durch die Abweisung und ihre Fälle in `make solid-fixtures`.
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-2;
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-2, G5.
