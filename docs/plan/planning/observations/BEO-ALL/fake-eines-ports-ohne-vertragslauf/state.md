**Stand:** offen — drei Belege, alle behoben; die Schwelle ist erreicht, den Ausgang setzt die Closure der Welle.
slice-392 durch den Umzug in den Test-Task von `blf-testing`, slice-394 durch slice-406, das die Fakes `SingleTable` und
`Relations` in `RecordIdentityDirectoryTest` durch die gebundenen Doubles ersetzt, slice-344 durch `MemoryAuditKeys`
statt `PruefSchluessel`. Die gebundenen Doubles liegen seit slice-404 als Test-Fixtures von `blf-testing`
([ADR-0108](../../../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md));
kein Wächter weist einen eigenen Fake eines Ports im Testquellsatz eines Moduls ab, a-check nimmt Testquellen aus.
