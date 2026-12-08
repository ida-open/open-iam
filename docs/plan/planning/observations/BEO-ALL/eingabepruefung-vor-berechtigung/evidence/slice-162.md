**Vorgang:** slice-162
**Fund:** `checkModel` und `simulate` hatten keinen Fall für eine verletzte Berechtigung mit unbekannter `packageRef`;
  eine Umsetzung, die die Referenz vor der Berechtigung auflöst, blieb grün (M-7, M-8). Behoben mit `PQP-SC-05`,
  `-12`, `-13` und der Lesart in `SPEC-387` Nr. 10 a); beide Mutationen sind rot.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-1;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) (M-7, M-8 rot).
