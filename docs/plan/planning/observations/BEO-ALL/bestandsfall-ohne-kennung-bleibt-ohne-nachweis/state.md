**Stand:** gestrichen — Der Bestand ohne Kennung ist mit slice-445, slice-447, slice-449 und slice-459
abgearbeitet; die Fälle, die das Ist festschreiben, tragen slice-446 und slice-448. Ein neuer Fall trägt seinen Tag im
Slice, der ihn schreibt (Welle 011 §5), und ein weiteres Nachtaggen ist nicht geplant.

**Träger:** slice-445 taggt die Bestandsfälle ohne Kennung von `blf-rules`, `blf-catalog`, `blf-process` und
`blf-security`.

**Träger (blf-testing):** slice-447 taggt 66 Bestandsfälle von `blf-testing` (Evidence slice-420); slice-446 trägt die
vier Fälle, die das Ist festschreiben.

**Träger (api, Persistenz, Archiv):** slice-449 taggt 68 Bestandsfälle von `blf-api` und
`blf-persistence-postgresql` (Evidence slice-419); slice-448 trägt die sechs Fälle, die das Ist festschreiben.

**Ausgang (blf-testing):** slice-447 hat die 67 Bestandsfälle im Umfang abgearbeitet: 46 mit Tag, 21 ohne Tag mit
Grund in seiner Closure; dazu vier Fälle bei slice-446. Die Zahl 66 der Evidence slice-420 war um den Fall mit voll
qualifizierter Annotation zu klein.

**Ausgang (blf-rules, blf-catalog, blf-process, blf-security):** slice-445 hat 85 der 87 Bestandsfälle im Umfang mit
Tag versehen; fünf Fälle bleiben zu Recht ohne Tag oder bei slice-442 und slice-444, ohne Rest in diesen Modulen.

**Ausgang (api, Persistenz, Archiv):** slice-449 hat die 68 Bestandsfälle abgearbeitet: 47 mit Tag, 21 ohne Tag
mit Grund in seiner Closure; die Lücken der Spezifikation hinter den 21 und die Ist-Anteile getaggter Fälle tragen
`slice-448` Nr. 13 bis 17, die sechs Fälle, die das Ist festschreiben, `slice-448` Nr. 1 bis 8.
