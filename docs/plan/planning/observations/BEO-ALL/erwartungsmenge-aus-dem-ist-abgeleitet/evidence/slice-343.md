**Vorgang:** slice-343
**Fund:** Zwei Erwartungen hielten das Ist auf einer Lücke fest, die §6 selbst nannte: Der Helfer `rejected` prüfte
  mit dem Standardwert `ruleId = null`, dass ein Verstoß außerhalb einer Regel keine `ruleId` trägt (F-2, MEDIUM),
  und ein Fall verlangte die Abweisung einer Ressource `OBJECT` ohne `typeId`, die keine Stelle trägt (V-2, LOW).
  Geschlossen: `rejected` prüft die Regel nur, wenn sie übergeben ist; die Erwartung zu `typeId` ist entfernt, die
  Lücke bleibt mit Träger.
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-2;
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-2;
  [Nachverifikation](../../../../done/wave-011-testabdeckung/archive.zip) (Ausgang V-2).
