# Eine rote Meldung nennt einen Wert ohne seinen Inhalt

**Sub-Area:** `*`

Ein Werttyp hat kein `toString`; schlägt ein Fall an ihm fehl, nennt die Meldung Klasse und Hash statt der Werte, und
die Ursache ist erst im Debugger sichtbar.
