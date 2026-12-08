## slice-245

**Fund:** Der Startsatz von `slice-053` erwartete den `CommandLedger` aus der Port-Welle.
`SPEC-440` Nr. 6 und die Architektur-Sicht führen ihn als Vertrag zwischen Modulen.
Der Signaturstand von M2 weist `CommandStore` und `RecordViolation` aus.

**Ausgang:** `slice-053` deklariert den `CommandLedger` in `blf-api`, setzt ihn in
`blf-security` um und bindet die benannten Aufrufe an.
