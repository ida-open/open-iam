**Anker:** `slice-241` §7, `RJP-SC-03`, `RJP-SC-07` und `SPEC-489` Nr. 1–3.

**Fund:** Eine ungefilterte Liste kann ihre Mandanten- und Rechteprüfung belegen, während der Statusfilter
`DISCARDED` eine dieser Prüfungen umgeht. Die Statusabfrage prüft einen tatsächlich vorhandenen fremden Auftrag
und beide jeweils einzeln fehlenden Rechte.

**Nachweis:** Drei Gegenproben verändern nur den expliziten Statusfilter. `RJP-SC-07` liest nach `discard` den
wirksamen Status über den Port. Die Gegenprobe verändert dabei nur die Portprojektion.
