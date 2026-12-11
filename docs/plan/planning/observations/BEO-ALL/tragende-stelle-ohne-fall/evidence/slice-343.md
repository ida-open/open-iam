**Vorgang:** slice-343
**Fund:** §3 nannte „ein Pflichtfeld als optional gelesen“ als Mutationsklasse, die Tabelle probte sie an drei Feldern;
  15 weitere Pflichtfelder optional mit Ersatzwert ließen jeden Fall grün (F-1, MEDIUM). Nach zwei Review-Runden fand
  die Verifikation zwei Abweisungen, die `SPEC-384` Nr. 3 nennt und §3 zusagte, ohne Fall: Ausdruck tiefer als
  `MAX_EXPRESSION_DEPTH` und Ausdruck mit unzulässiger Funktion; die abgeschaltete Tiefenprüfung blieb grün (V-1,
  MEDIUM). Die Prüfung liegt in `blf-model` und wird über den Leser des Modells erreicht. Geschlossen: Fehlt-Fälle je
  Pflichtfeld, zwei Fälle zu Nr. 3, Proben rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-343-code.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-343-verifikation.md) V-1;
  [Nachverifikation](../../../../../../reviews/2026-12-11-slice-343-verifikation-r2.md) W1 bis W4 (Ausgang).
