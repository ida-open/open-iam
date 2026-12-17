**Vorgang:** slice-453
**Fund:** F3 verlangte nach `samePerson(record(bad), record(plain))`, dass auch für den gewöhnlichen Principal kein
  `mac` gefragt wird; `SPEC-346` Nr. 3 g) sagt „ohne für ihn `mac` zu fragen“ nur für den Principal ohne UTF-8-Form
  und legt keine Lesefolge fest. Ein Tausch der Lesefolge in `RecordPrincipalIdentity.samePerson` färbte F3 rot
  (Verifikation F-1, Review F-2). Behoben in `6d969d432`: F3 prüft allein die Eingaben für den Principal ohne
  UTF-8-Form, die Gegenprobe G1 (Lesefolge getauscht) bleibt grün.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-17-slice-453-verifikation.md) F-1;
  [Review](../../../../../../reviews/2026-12-17-slice-453-review.md) F-2.
