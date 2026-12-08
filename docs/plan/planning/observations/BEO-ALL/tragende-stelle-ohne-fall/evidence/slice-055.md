**Vorgang:** slice-055
**Fund:** `transition` und `validFrom` im `AssignmentGate` hielt unter `make test` kein Fall; `open-iam-access` hatte
kein `src/test`, die Fälle liefen allein unter `make durchstich*` (Review F-7,
[ADR-0071](../../../../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)). Behoben vor der Closure mit
`AssignmentGateTest` (drei Fälle). Die Klasse ist verkörpert; der Review las die Stelle gegen sie.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-7;
[Verifikation](../../../../done/wave-002-ports/archive.zip) V-4.
