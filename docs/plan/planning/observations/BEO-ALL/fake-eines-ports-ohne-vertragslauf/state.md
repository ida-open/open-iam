**Stand:** verkörpert — `.claude/commands/implement-slice.md` Schritt 18, Regel zum gebundenen Double
· seit wave-012-teststufen. Durchsetzung: Review; Auflösungs-Trigger: Ein Gate weist einen eigenen Fake eines Ports mit
Vertragsfällen im Testquellsatz ab. Die drei Belege sind behoben: slice-392 durch den Umzug in den Test-Task von
`blf-testing`, slice-394 durch slice-406 (gebundene Doubles in `RecordIdentityDirectoryTest`), slice-344 durch
`MemoryAuditKeys`. Kein Wächter weist einen eigenen Fake ab, a-check nimmt Testquellen aus.
