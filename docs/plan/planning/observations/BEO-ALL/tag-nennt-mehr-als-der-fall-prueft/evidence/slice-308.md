**Vorgang:** slice-308
**Fund:** Acht neue Unit-/E2E-KDocs nannten mehrere Kennungen auf derselben `@spec`-Zeile. Der Sensor las je die
erste Kennung, die weiteren standen im Freitext. Die unabhängige E2E-Verifikation fand den konkreten restlichen
DATE-Tag. Der daraufhin vollständige Abgleich der acht Stellen präzisierte drei fachlich nicht passende ergänzende
Freitextverweise und trennte die tatsächlich durch die unveränderten Orakel beobachteten Kennungen. `b27330886`
ändert sieben Testdateien ausschließlich in den KDocs. Die unmittelbar gelaufene Matrix bleibt bei 3011 Fällen
mit Kennung, und die Zahl der Festlegungen ohne Nachweis sinkt von 589 auf 587, jeweils 0 Formbefunde. Der
endgültige angenommene Stand bestätigt die getrennten tatsächlichen DATE-Fallstellen; die regulären E2E-Targets
bestanden nach der Testquellenkorrektur auf `cf7f5db90` erneut vollständig.
**Quelle:** [E2E-Verifikation](../../../../../../reviews/2026-12-21-slice-308-e2e-verifikation.md),
[Abschlussverifikation](../../../../../../reviews/2026-12-21-slice-308-abschlussverifikation.md),
[Slice-Plan](../../../../in-progress/slice-308-sammlungs-regelausdruecke-anbinden.md) §3 und §7.
