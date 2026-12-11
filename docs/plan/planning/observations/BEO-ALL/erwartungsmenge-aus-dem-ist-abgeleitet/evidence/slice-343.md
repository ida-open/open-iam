**Vorgang:** slice-343
**Fund:** Zwei Erwartungen hielten das Ist auf einer Lücke fest, die §6 selbst nannte: Der Helfer `rejected` prüfte
  mit dem Standardwert `ruleId = null`, dass ein Verstoß außerhalb einer Regel keine `ruleId` trägt (F-2, MEDIUM),
  und ein Fall verlangte die Abweisung einer Ressource `OBJECT` ohne `typeId`, die keine Stelle trägt (V-2, LOW).
  Geschlossen: `rejected` prüft die Regel nur, wenn sie übergeben ist; die Erwartung zu `typeId` ist entfernt, die
  Lücke bleibt mit Träger.
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-343-code.md) F-2;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-343-verifikation.md) V-2;
  [Nachverifikation](../../../../../../reviews/2026-12-11-slice-343-verifikation-r2.md) (Ausgang V-2).
