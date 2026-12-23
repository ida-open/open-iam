# Der Aufwand der Gleichheitsformen je Wert ist ungemessen

**Sub-Area:** `*`

Der Objektspeicher legt je gesetztem Wert und Schlüssel eine zusätzliche Zeile ab, und `removeForms` durchsucht bei
jedem Aufruf zuerst die Formtabelle des geltenden Stands, die keinen Index auf `key_id` führt. Weder die Zusatzlast beim
Schreiben noch die Laufzeit eines Löschlaufs an einem großen Bestand ist gemessen.
