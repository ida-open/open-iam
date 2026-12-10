**Vorgang:** slice-300
**Fund:** Die Enge der Ausnahme „reines Beenden“ im Kontext `PROCESSING` hatte keinen Fall; ohne
  `planned.relations.isEmpty()` blieb `make test` grün (F-4, MEDIUM). Der Wiederholungsfall wiederholte keinen Schritt
  und blieb ohne Ablage grün (F-5, MEDIUM). Die Korrektur zu F-4 ließ drei weitere Teile derselben Bedingung ohne Fall
  (F-12, MEDIUM). Erst die zweite Nachschau mutierte alle elf Teile und die Aufrufstelle; zwei Teile blieben grün und
  sind heute unerreichbar (F-20, INFO).
**Quelle:** [Review](../../../../../../reviews/2026-12-10-slice-300-code.md) F-4, F-5;
  [Nachschau](../../../../../../reviews/2026-12-10-slice-300-code-r2.md) F-12;
  [zweite Nachschau](../../../../../../reviews/2026-12-10-slice-300-code-r3.md) F-20.
