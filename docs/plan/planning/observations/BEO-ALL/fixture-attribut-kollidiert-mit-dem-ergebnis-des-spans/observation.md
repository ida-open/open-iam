# Ein Attribut des Fixtures kollidiert mit dem Ergebnis des Spans

**Sub-Area:** `*`

Der Aufbau eines Falls setzt am Start eines Spans ein Attribut, dessen Schlüssel das Ergebnis des Spans beim Beenden
führt; ein Empfänger, der beides nicht trennt, sieht einen Schlüssel mit zwei Werten, und das Testdouble hält beides
getrennt und verdeckt es.
