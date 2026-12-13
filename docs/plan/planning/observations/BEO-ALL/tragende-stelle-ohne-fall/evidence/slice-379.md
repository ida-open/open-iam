**Vorgang:** slice-379
**Fund:** Der Zugang ohne portablen Speicher (`portableOf`, `scalarOf` in `RecalculationBlockAccess`) hatte einen Fall,
  der allein `baseline` prüfte; Mutationen von `inputs` und `version` der Rückwandlung blieben grün (Review F-2,
  MEDIUM). Behoben durch zwei Fälle in `RecalculationRightCheckTest`; die Mutationen je Feld sind rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-379-review.md) F-2.
