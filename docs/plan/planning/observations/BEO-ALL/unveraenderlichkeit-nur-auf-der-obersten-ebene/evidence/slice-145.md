**Vorgang:** slice-145
**Fund:** Die Listen von `SchemaSnapshot` waren kopiert, `enumValues` und `attributes` nicht; `(enumValues as
  MutableList).add(...)` gelang bei unveränderter `version` (Review F-1, behoben, M01 bis M04 rot).
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-145.md) F-1.
