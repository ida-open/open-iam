**Vorgang:** slice-044
**Fund:** Die Kette am Ende zählte die Werte von `identityId` in `governance`, statt sie zu vergleichen; ohne
`identityId` blieb der ganze Weg grün, bis die Korrektur `governance` als ganze Map verglich (Review F-1, M-C). Ohne
Fall bleiben `governance` im Hash, weil der Test mit der Hash-Funktion des Codes nachrechnet (F-2, M-D), und die
Unterscheidung von Zuweisung und Entzug im Audit allein über `objectRef.version` (Verifikation V-1, VM-3).
