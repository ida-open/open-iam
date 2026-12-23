**Vorgang:** slice-638
**Fund:** Wartet `get` auf den gebundenen Tresoreintrag, endete `VLT-CT-07` gegen PostgreSQL mit `ERROR` im Aufbau der
  zweiten Transaktion statt mit `FAIL` an der Prüfung der Lesungen. Behoben im Slice: Die Prüfung läuft zuerst, und ein
  Fall hält die Meldung für `get` und `find` fest.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-23-slice-638-review.md) F-1.
