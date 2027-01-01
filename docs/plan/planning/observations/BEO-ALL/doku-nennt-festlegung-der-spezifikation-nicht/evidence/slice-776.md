**Vorgang:** slice-776
**Fund:** Die Anwenderdokumentation sagte, lesende Aufrufe aus einer Activity blieben möglich, und nannte
`ReidentificationPort.read` nicht als Ausnahme. Unter den Grenzen der Sperre fehlte der Thread, der den Kontext seines
Erzeugers nicht übernimmt. Beides ist ergänzt.
**Quelle:** [Review](../../../../../../reviews/2027-01-01-slice-776-review.md) F-2 und
[Verifikation](../../../../../../reviews/2027-01-01-slice-776-verifikation.md) V-1
