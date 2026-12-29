**Vorgang:** slice-745
**Fund:** Die zunächst auf `Int` beschränkte Zahl verwarf 2 147 483 648 trotz passender Speicherform.
  R27 prüft die Zahl bis zum erneuten Lesen nach Änderung der Einstellung und bis zum ersten Überhang.
  R28 prüft den letzten darstellbaren Wert und die unveränderte Zeile bei Überlauf.
**Quelle:** [§7](../../../../in-progress/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md)
