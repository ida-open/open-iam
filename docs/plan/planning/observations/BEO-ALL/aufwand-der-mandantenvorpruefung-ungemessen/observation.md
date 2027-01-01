# Der Zeitaufwand der Mandantenvorprüfung je Versuch ist offen

**Sub-Area:** `*`

Wenn der Objektport die Sperrart vorab ermittelt, liest er den Mandantensatz in einer eigenen
Transaktion je Versuch. Zur Laufzeit dieser zusätzlichen Transaktion gibt die spätere Messung
des Durchsatzes der Neuberechnung keinen eigenen Wert aus.
