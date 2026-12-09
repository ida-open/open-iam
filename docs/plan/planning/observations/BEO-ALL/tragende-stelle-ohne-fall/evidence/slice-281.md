**Vorgang:** slice-281

**Fund:** Die erste Vorwärtsprobe zeigte den Wert über eine bestehende Relation bei unverändertem Zielobjekt. Eine
fehlende Wiederholung der Vorbereitung unter Sperren wäre grün geblieben. Die PostgreSQL-Gegenprobe ändert das
Zielobjekt nach dem ersten Prepare-Commit und prüft den neu ermittelten Wert.

**Quelle:** [Review zu Slice 281, F-2](../../../../../../reviews/2026-12-09-slice-281-review.md) und
[Nachschau](../../../../../../reviews/2026-12-09-slice-281-review-r2.md).
