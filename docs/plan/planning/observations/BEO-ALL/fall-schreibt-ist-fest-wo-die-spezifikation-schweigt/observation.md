# Ein Fall schreibt das Ist fest, wo die Spezifikation keine Folge nennt

**Sub-Area:** `*`

Ein neuer Fall verlangt ein Verhalten, das der Code hat, die zitierte Spec-Stelle aber nicht festlegt (Abweisung einer
Form, gleiche gespeicherte Form, Ausnahme statt Fehlercode), und sein KDoc nennt die Stelle als Zusage. Der Fall ist
kein Verstoß gegen die Spezifikation, aber eine Festlegung ohne Träger: Legt ein späterer Slice die Lücke anders fest,
wird der Fall rot, als wäre eine Zusage gebrochen. Gegenstück zu `fall-legt-verstoss-gegen-die-spezifikation-fest`.
