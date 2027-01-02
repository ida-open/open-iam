**Vorgang:** slice-843
**Fund:** Die Freigabemessung verglich allein die roten Testklassen. Ohne Änderung fuhren alle 46 Testklassen statt
  keiner, weil temporärer Ordner und Speicherangabe je Aufruf als geändert galten. Mit 0 von 46 übernommenen hätte sie
  trotzdem bestanden. Behoben im Slice: Sie endet jetzt mit Exit 2, wenn ohne Änderung etwas fährt oder nichts
  übernommen ist.
**Quelle:** `slice-843` §7, dritter Versuch des Freigabelaufs; `tools/repo/aufzeichnung-freigabe.sh`.
