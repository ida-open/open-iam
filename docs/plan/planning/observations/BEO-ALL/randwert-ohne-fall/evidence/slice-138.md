**Vorgang:** slice-138
**Fund:** `MemoryReidentification` hielt eine Freigabe bei `now == expiresAt` für gültig, kein Szenario prüfte die
  Gleichheit; die Spezifikation verlangt für `execute` und `REJECT` „vor `expiresAt`“ (Review F-3). Behoben vor der
  Closure: Szenario mit `advance(ttl)`, Defekt `REID_EXPIRY_INCLUSIVE`; die Mutation der Verifikation färbt den Fall
  rot.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-3;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) Negativbefunde (Mutation).
