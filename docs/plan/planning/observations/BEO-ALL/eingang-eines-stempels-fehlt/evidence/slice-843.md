**Vorgang:** slice-843
**Fund:** Der Aufbau einer Klasse ging als sortierte Menge in den Eingang ein. Eine andere Reihenfolge von Feldern,
  Schnittstellen, Record-Komponenten oder Annotationen und eine entfernte Annotation an einer Record-Komponente blieben
  ungesehen, die Testklasse wurde mit altem `PASS` übernommen. Behoben mit `458532dcd` und sechs nachgestellten Fällen.
  Nie auf `main` wirksam, weil dort keine Einheit freigegeben ist.
**Quelle:** [Verifikation](../../../../../../reviews/2027-01-02-slice-843-verifikation.md) V-1;
  [Verifikation, Teil 2](../../../../../../reviews/2027-01-02-slice-843-verifikation-r2.md).
