**Vorgang:** slice-344
**Fund:** `SPEC-236` Nr. 7 b) sagt die einmalige Wiederholung der zweiten von zwei gleichzeitigen Erstbindungen zu; S9
  erwartete irgendeine Ausnahme, und die Mutation `throw conflict()` → `unavailable()` in
  `PseudonymSealBinding.initialize` blieb grün (Review F-1, MEDIUM). Geschlossen: S9 prüft `CONFLICT` und die
  Wiederholung derselben Bindung (Lesart L8, Grenze E18 in slice-409); R1 bis R3 und V-M1 sind rot. R4 färbt den Fall
  allein über die Vorbedingung `hiddenSealReads == 0`, das Verhalten ohne die Vorprüfung ist gleich.
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-1;
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-M1 und V-2.
