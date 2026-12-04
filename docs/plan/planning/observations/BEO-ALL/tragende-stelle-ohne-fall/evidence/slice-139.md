**Vorgang:** slice-139
**Fund:** Drei Verletzungen des Testkits blieben ohne roten Fall: `end` überträgt stets `ok`, `unregister` ohne
  Wirkung, `cancel` einer unbekannten Ausführung (F-15); dazu belegte `MSG-CT-05` die Quittung je Rolle und den
  Typfilter nicht (F-6) und prüfte kein Fall `RelationChanged.v2` und die Wiederzustellung (F-7). Behoben vor der
  Closure; die Verifikation fuhr 25 Mutationen, alle rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-139.md) F-6, F-7, F-15;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-139-verifikation.md) (Mutationstabelle).
