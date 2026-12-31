**Vorgang:** slice-567
**Fund:** Ein `VirtualMachineError` in `advance` sperrte den Platz des Prozesskerns auf Dauer. Dort beendet weder ein
Worker noch ein Rückruf die JVM, jede Instanz mit abgelaufenem letztem Versuch blieb `RUNNING`. Behoben im Slice: Allein
`runDue` sperrt auf Dauer.
**Quelle:** [Review](../../../../../../reviews/2026-12-31-slice-567-review.md) F-2,
[Nachschau](../../../../../../reviews/2026-12-31-slice-567-review-r2.md).
