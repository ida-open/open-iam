**Vorgang:** slice-016
**Fund:** Geprüft wurde der Kandidat im Test-Repository; der Lauf nach der Veröffentlichung löste nur auf, ohne
  SHA-256 oder Signatur gegen das Release-Manifest zu halten (H-9). Behoben durch `slice-031`: `SPEC-064`
  vergleicht nach der Veröffentlichung Dateien gegen das Manifest, Pflichtfall `P-09` in `SPEC-066`.
**Quelle:** Review `slice-016` (Archiv von `wave-009-spec-review`) H-9;
  [Verifikation slice-016](../../../../../../reviews/2026-12-02-slice-016-verifikation.md), Abschnitt „Auflösung der
  HIGH“.
