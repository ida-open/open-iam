**Vorgang:** slice-398
**Fund:** `RecordstoreUndMandantensatzTest` erwartete noch die `UnsupportedOperationException` von `eraseTenant`, und
  der Speicher des Durchstichs deklarierte `parent` und `child` nicht; `make durchstich` lief an der Closure zweimal
  rot, der Slice ging zweimal an den Implementer zurück.
**Quelle:** [Closure-Notiz](../../../../done/wave-012-teststufen/slice-398-erase-tenant-des-satzspeichers-umsetzen.md) §7.
