**Vorgang:** slice-218
**Fund:** Das Orakel von `OCP-SC-17` verlangte bei fehlendem oder untauglichem aktivem `MAC`-Schlüssel die Fehler
  früherer Schritte vor `PSEUDONYMIZATION_UNAVAILABLE`, obwohl `SPEC-440` Nr. 5 c) die `commandId` vor Berechtigung,
  Version und Schema legt und `SPEC-443` Nr. 3 bei nicht nutzbarem Schlüssel `UNAVAILABLE` nennt; eine Umsetzung mit
  früher Prüfung fiel durch. Behoben: die `MAC`-Zeilen lassen beide Reihenfolgen zu (`lenient`, Mutation M3 der
  Verifikation grün), die Lesart steht als `G-218-4` im Träger `slice-169`.
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-218-review.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-04-slice-218-verifikation.md) Abgleich F-1 (M3).
