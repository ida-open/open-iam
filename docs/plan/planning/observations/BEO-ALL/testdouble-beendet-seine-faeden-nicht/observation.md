# Ein Testdouble beendet seine Fäden nicht

**Sub-Area:** `*`

Ein Testdouble startet je Fall einen Faden (Verbraucher, Engine-Takt, wartender Aufrufer), der erst mit der JVM endet;
unter einer Verletzungsprüfung mit hunderten Aufbauten läuft der Fall neben den Fäden früherer Fälle, und ein Lauf auf
einem belasteten Rechner kann rot werden.
