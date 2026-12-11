# Ob ein Werkzeug jede Datei seiner Eingabe liest, prüft das Gate nicht

**Sub-Area:** `*`

Ein Gate übergibt einem Werkzeug eine Liste von Dateien und wertet dessen Befunde aus; ob das Werkzeug jede Datei der
Liste gelesen hat, prüft es nicht. Geht eine Datei beim Übergeben verloren (geteilt, verworfen, an einen anderen
Parameter gereicht), meldet das Gate für sie keinen Befund und bleibt grün. Nahe bei
`eingabe-eines-gates-ohne-integritaetspruefung`, dort ist der Gegenstand der Bestand, den das Gate liest, hier die
Menge, die sein Werkzeug tatsächlich prüft.
