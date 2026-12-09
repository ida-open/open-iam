**Vorgang:** slice-277

**Fund:** Ende der Aufnahme, Commit der Bearbeitung und Quittung haben getrennte Zeitpunkte.
Der Haltepunkt vor dem PostgreSQL-Commit lässt den Lifecycle bis `CLOSED` laufen. Danach
beobachtet die Probe den späten Commit, die Wiederholung und ihre einmalige persistierte Wirkung.

**Quelle:** [Verifikation](../../../../../../reviews/2026-12-09-slice-277-verifikation.md).
