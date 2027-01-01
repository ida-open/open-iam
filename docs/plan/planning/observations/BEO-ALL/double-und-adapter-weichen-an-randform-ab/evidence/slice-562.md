**Vorgang:** slice-562
**Fund:** Nach einem abgefangenen Konflikt prüfte das Double die Transaktion erst in der Schleife.
`confirmers` mit leerer Liste erreichte sie nie. Der gemeinsame Fall prüft jetzt beide Listen und den Abschluss.
**Quelle:** [Review](../../../../../../reviews/2026-12-30-slice-562.md) F-2 und
[Erste Nachschau](../../../../../../reviews/2026-12-30-slice-562-nachschau.md).
