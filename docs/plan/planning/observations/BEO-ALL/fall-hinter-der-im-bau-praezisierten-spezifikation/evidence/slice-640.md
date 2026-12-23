**Vorgang:** slice-640
**Fund:** `e52435d80` verlangt in `PERS-CT-09` Fehlen, leere Liste und 0 je mit `insert` und `update` und in `expected`.
  Der Fall aus dem Bau schrieb nicht jeden Stand mit `update` und prüfte `expected` ohne Wert nicht gegen leere Liste
  und 0. Fünf Mutationen blieben am Vertrag grün. Behoben im Slice (`db76e18a6`).
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-23-slice-640-verifikation.md) V-1 und V-3.
