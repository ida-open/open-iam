**Vorgang:** slice-630
**Fund:** Bei Formen ohne Form im Objektzustand wies PostgreSQL vor jedem Zugriff ab, das Double erst nach dem
  Schreiben; bei veralteter Version antwortete es `false`. Geschlossen im Slice, `PERS-CT-21` prüft beide Umsetzungen.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-23-slice-630-review.md) F-1.
