**Vorgang:** slice-423
**Fund:** Der Klassen-Tag auf `ProvisioningTest` galt für 42 Fälle, zwei davon (die Zeitgrenzen und die
  Gruppengröße) prüfen den Gegenstand nicht (Review F-3, MEDIUM); der Tag sitzt jetzt an 40 Fällen. Die Verifikation
  setzte in einer Wegwerfkopie drei falsche Tags (Kriterium `Boundary` an einen Fall ohne Grenze, `SPEC-166` an einen
  Fall ohne Backoff, `PROV-E2E-019` an den Fall eines anderen Gegenstands); `make spec-abdeckung` endete jedes Mal mit
  Exit 0 und 0 Befunden, die Matrix zählte sie als Nachweis (V-6).
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-423-review.md) F-3;
  [Verifikation](../../../../../../reviews/2026-12-13-slice-423-verifikation.md) V-6.
