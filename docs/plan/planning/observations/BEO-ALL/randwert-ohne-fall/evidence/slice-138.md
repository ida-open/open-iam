**Vorgang:** slice-138
**Fund:** `MemoryReidentification` hielt eine Freigabe bei `now == expiresAt` für gültig, kein Szenario prüfte die
  Gleichheit; die Spezifikation verlangt für `execute` und `REJECT` „vor `expiresAt`“ (Review F-3). Behoben vor der
  Closure: Szenario mit `advance(ttl)`, Defekt `REID_EXPIRY_INCLUSIVE`; die Mutation der Verifikation färbt den Fall
  rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-138-review.md) F-3;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-138-verifikation.md) Negativbefunde (Mutation).
