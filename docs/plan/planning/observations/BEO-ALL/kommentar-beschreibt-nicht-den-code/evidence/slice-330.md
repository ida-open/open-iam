**Vorgang:** slice-330
**Fund:** Das Klassen-KDoc von `ModelDecisionTest` sagte „Die Quellen `principal.*` sind hier nicht geprüft“, die
  Klasse prüfte sie seit `4111811e0` (V-3, LOW). §3 und das KDoc des Falls zum Kurzschluss nannten, wo ein
  Kurzschluss die Entscheidung ändert, und übersahen die Umkehr unter `not` (W-1, LOW). Beide behoben.
**Quelle:** [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-3;
  [Nachverifikation r2](../../../../done/wave-011-testabdeckung/archive.zip) W-1.
