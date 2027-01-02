**Vorgang:** slice-842
**Fund:** Die Aufzeichnung je Testklasse ließ viermal still einen Eingang aus: im Review, in der Nachschau, im Nachtrag
  und in der Verifikation, zuletzt das Löschen einer Datei durch eine andere Testklasse. Jede Runde schloss den
  gefundenen Fall und fand den nächsten. Behoben im Slice mit einer Tabelle aller Dateioperationen des JDK, die die
  Probe gegen das gepinnte JDK hält (`a811b0a13`). Offen bleibt ein gestartetes Programm, das eine Datei aus einmaliger
  Arbeit an Ort und Stelle überschreibt. Noch wird kein Testlauf übersprungen; `slice-843` entscheidet davor.
**Quelle:** [Review](../../../../../../reviews/2027-01-01-slice-842-review.md) mit Nachschau und Nachtrag;
  [Verifikation](../../../../../../reviews/2027-01-02-slice-842-verifikation.md) V-1;
  [Verifikation, Teil 2](../../../../../../reviews/2027-01-02-slice-842-verifikation-teil-2.md) V-5.
