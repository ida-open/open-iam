**Vorgang:** slice-570
**Fund:** Bei einem zweiten Ereignis aus einer fremden Kette warf der Testschreiber der PostgreSQL-Integration
`IllegalArgumentException`. Der gemeinsame Fall ließ für beide Schreiber die Oberklasse zu. Dadurch blieb der
abweichende Ausgang trotz `SPEC-440` Nr. 6 d) grün. Die getrennten Kopplungsfälle verlangen auf derselben
Portsignatur für die fremde Kette genau `ScopeViolation` und für die zu große I-JSON-Zahl genau
`IllegalArgumentException`.
**Quelle:** [Erstbericht F-1](../../../../../../reviews/2026-12-20-slice-570-abweichungen-von-blf-security-angleichen.md#findings)
und [Nachschau](../../../../../../reviews/2026-12-20-slice-570-nachschau.md#findings).
