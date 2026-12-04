**Vorgang:** slice-072
**Fund:** `more = due.size == groupSize` ist bei genau einer Gruppe Fälligem wahr, `SPEC-486` Nr. 1 sagt „wahr, wenn
weitere fällig sind“; der Fall hieß „bei genau so vielen wie die Gruppe falsch“ und prüfte zwei Aufträge bei Gruppe 1,
nicht den Rand (F-3). Der Rand hat jetzt einen Fall (V2 rot); die Abweichung steht in §6 des Slice mit Trigger und
Träger `wave-005-iam`.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-072.md) F-3;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-072-verifikation.md) V2.
