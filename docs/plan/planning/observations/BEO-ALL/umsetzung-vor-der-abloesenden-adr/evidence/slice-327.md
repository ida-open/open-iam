**Vorgang:** slice-327
**Fund:** Sensor-Datei und Spezifikation führten `make durchstich-abdeckung` als Messwerkzeug nach
  [ADR-0071](../../../../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 4, ohne Pflichtlauf an der Closure; Nr. 4 nimmt allein `make skalierungsmessung` beim Namen aus, Nr. 3
  verlangt den Lauf für jedes spätere Target. Der Plan legte Wahlen nur zu
  [ADR-0099](../../../../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
  dem Architect vor (F-1, MEDIUM; V-2). Der Operator hat entschieden (Diagnosewerkzeug ohne Pflichtlauf); die
  schärfende Folge-ADR entsteht in `slice-328`, nach der Closure.
**Quelle:** [Review](../../../../../../reviews/2026-12-10-slice-327-code.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-10-slice-327-verifikation.md) V-2.
