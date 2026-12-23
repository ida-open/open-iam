**Vorgang:** slice-654
**Fund:** Die neue Berechtigung `READ` machte jedes abgewiesene Lesen zum Audit-Ereignis. Die Liste der erfassten
  Vorgänge in `SPEC-679` Nr. 2 nannte es nicht, und die Pflichtfelder `domainId` und `bindingId` ließen es für
  `bindings` und eine unbekannte `resourceId` nicht zu; auch die Liste der auditierten Abweisungen im Audit-Abschnitt
  nannte die Bibliothek nicht. Gefunden erst nach der Übernahme in die Spezifikation.
**Quelle:** [Review](../../../../../../reviews/2026-12-23-adr-0168-adr-0169-slice-654-review.md) F-21.
