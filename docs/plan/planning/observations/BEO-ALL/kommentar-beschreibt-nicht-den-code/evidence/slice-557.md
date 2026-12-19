**Vorgang:** slice-557
**Fund:** Das KDoc von `MemoryTransaction.abort` nannte das selbst gemeldete `CONFLICT` nicht als Auslöser; das
  KDoc von `JdbcTransaction` nahm allein das Schließen aus, durch liefen auch `isClosed`, `free` und die Methoden von
  `Object` (Verifikation V-3). Geschlossen im Slice.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-19-slice-557-verifikation.md) V-3.
