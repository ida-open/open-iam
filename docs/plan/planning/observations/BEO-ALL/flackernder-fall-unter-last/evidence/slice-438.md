**Vorgang:** slice-438
**Fund:** Im Lauf von slice-438 scheiterte einmal `make test` an `EngineContractsTest > nach dem Fall haelt ein voller
  Puffer …` (`blf-testing`); die Wiederholung war grün. Der Lauf lag vor dem Merge von slice-414 und fuhr den Fall in
  der Fassung vor dessen Änderung; der Verifier von slice-438 fuhr ihn nicht und führte ihn nicht auf den Diff dieses
  Slice zurück. Vierter Fund an diesem Fall nach slice-401, slice-361 und slice-449; Träger bleibt
  [slice-414](../../../../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md).
**Quelle:** Lauf des Implementers von slice-438, Meldung im Abschnitt „Gemeldeter Einmalausfall“ der Verifikation von
slice-438.
