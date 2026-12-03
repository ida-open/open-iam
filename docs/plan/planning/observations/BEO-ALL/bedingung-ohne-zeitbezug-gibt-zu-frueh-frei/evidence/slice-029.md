**Vorgang:** slice-029
**Fund:** SPEC-241 Nr. 3 und die Anleitung verlangten "Läufe mit einem sealKeyId ungleich V"; bei Zeile V1 und
  abgeschlossenen Läufen aus der V0-Zeit galt V1 als zu vernichten, obwohl die Zeile nie von V1 gewechselt hat (HIGH).
  Behoben mit Zeitbezug (validFrom), drei Teilbedingungen und dem Fall V0, V1, V2.
**Quelle:** [Review slice-029](../../../../../../reviews/2026-12-03-slice-029.md) F-1; [Verifikation
  slice-029](../../../../../../reviews/2026-12-03-slice-029-verifikation.md) Abschnitt 2.
