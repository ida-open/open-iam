**Vorgang:** slice-572
**Fund:** Die erste Mutation ohne Prüfung der installierten Leerheit blieb grün. Die aktive Prüfung
brach vorher ab. Mit belegtem aktivem Layout beobachtet K10 den erreichten Aufruf und die Rücknahme.
Bei K9 reichte wiederholtes Lesen für den Nachweis der Zeilensperre nicht aus. Die gesonderten
Gegenproben betreffen die Zeilensperre, das Zeitbudget der Policy und die Löschfunktion des Tresors.
Bei K11 fehlte im PostgreSQL-Fall das gemeinsame Artefakt für Ressource und früheren Typ.
**Quelle:** [Planreview](../../../../../../reviews/2026-12-25-slice-572-plan-review.md) F-5 zur Fallmatrix,
[Code-Review](../../../../../../reviews/2026-12-31-slice-572-code.md) F-4,
[Verifikation](../../../../../../reviews/2026-12-31-slice-572-verifikation.md) V-2 und
[Fehlerproben](../../../../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) §7.
