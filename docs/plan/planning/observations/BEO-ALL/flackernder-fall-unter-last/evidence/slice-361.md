**Vorgang:** slice-361
**Fund:** `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer des Testdoubles mehr“ war in
  einem `make gates` des Implementers rot: `[0, 0, 1, 0]` gehaltene Aufrufer statt `[0, 0, 0, 0]`, ein Aufrufer war
  nach dem Warten von `RELEASE` (5 s Wandzeit) noch blockiert. Der nächste Lauf auf demselben Stand war grün. Der Diff
  des Slice berührt weder `blf-testing/src/main` noch den Fall. Zweiter Fund an diesem Fall nach slice-401; Träger ist
  [slice-414](../../../../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md).
**Quelle:** Lauf des Implementers auf dem Zweig `slice-361`, berichtet an der Closure.
