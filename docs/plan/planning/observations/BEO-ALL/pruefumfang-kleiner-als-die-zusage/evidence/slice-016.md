**Vorgang:** slice-016
**Fund:** `make threat-model-check` prüfte Kennungen, Referenzen und Felder, nicht, dass jede Boundary und jeder
  Fluss eine Bedrohung trägt (H-1); `make dependency-check` prüfte allein vier IAM-Artefakte, nicht den Baum des
  BLF-Kerns (H-14). Beide sind durch `slice-031` in `SPEC-049` bzw. `SPEC-106` behoben.
**Quelle:** Review `slice-016` (Archiv von `wave-009-spec-review`) H-1, H-14;
  [Verifikation slice-016](../../../../../../reviews/2026-12-02-slice-016-verifikation.md), Abschnitt „Auflösung der
  HIGH“.
