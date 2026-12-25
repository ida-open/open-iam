**Vorgang:** slice-735
**Fund:** Die Anlage einer Instanz sperrt ihre Korrelation. Ohne die Sperre geht ein Ereignis verloren, wenn die
  Verarbeitung daneben läuft; alle Fälle blieben grün (V-1). Der Code der Sperre war alt, tragend wurde sie durch die
  Trennung von Anlage und Verarbeitung. Ebenso blieb die Zeitgrenze gegen den Auslöser ohne Fall (V-2). Beides behoben
  mit I16 und I17.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-25-slice-735-verifikation.md) V-1 und V-2.
