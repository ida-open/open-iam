**Vorgang:** slice-454
**Fund:** Drei tragende Stellen ohne Fall. (1) Die Restprobe meldete `more` für einen fälligen, aber nicht
  bearbeitbaren Auftrag (unverändert zurückgestellte letzte Lease); `SPEC-486` Nr. 1 verlangt „fällig und
  bearbeitbar“, kein Fall hielt die zweite Bedingung (Verifikation 1, V-1). (2) Die Grenzformel der Runden ruhte darauf,
  dass `due` einen unverändert gelassenen Auftrag derselben Transaktion wieder liefert (`SPEC-441` Nr. 6);
  `dueSkipsOwnChanges` prüfte das nicht, die Mutation VX blieb grün (Review 2 F-2, Verifikation 2 F-2). (3)
  `recoverExhausted` meldete `true` auch nach `DISCARDED`; kein Fall (Review 2 F-3, Verifikation 2 F-4). Alle drei
  im Slice geschlossen, VX und R rot (Nachverifikation).
**Quelle:** [Verifikation 1](../../../../../../reviews/2026-12-15-slice-454-verifikation.md) V-1 ·
  [Review 2](../../../../../../reviews/2026-12-17-slice-454-review-2.md) F-2, F-3 ·
  [Verifikation 2](../../../../../../reviews/2026-12-17-slice-454-verifikation-2.md) F-2, F-4.
