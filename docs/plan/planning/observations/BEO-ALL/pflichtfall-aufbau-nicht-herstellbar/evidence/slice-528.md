**Vorgang:** slice-528
**Fund:** Beide neuen Durchstich-Fälle in `MutationRightsBackgroundPostgresTest` erwarteten den Bestand des Mandanten
  statt des Zuwachses: `seed()` legt über den Objektport fünf Objekte an, darunter eines vom Prüftyp mit `name`
  `vorher`, und schreibt fünfmal `OBJECT_CREATE` `EXECUTED`; die Rechnung in §3 begann beim ersten Schritt des
  Falls. Gerechnet wären beide Fälle rot gewesen (Verifikation V-1, HIGH). Behoben in `b06bd197f`: Erwartungen als
  Zuwachs gegen den Stand nach dem Aufbau, §3 mit Tabelle des Aufbaus; die Nachprüfung rechnete jede Erwartung nach.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-19-slice-528-verifikation.md) V-1 und Nachprüfung.
