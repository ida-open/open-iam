**Vorgang:** slice-350
**Fund:** Der Rundweg-Fall in `PostgresTenantRegistryTest` nannte `SPEC-441` Nr. 3 d) mit `insert` und `update`,
  prüfte aber nur die Speicherform der Sperrliste; ein Fehler in `bindFields` bliebe grün (F-1, MEDIUM). Zugleich
  fehlten Tags an neuen Fällen, die eine Festlegung prüfen (Verifikation F-2). Behoben im Slice: Tag eingeengt, KDoc
  nennt die Vertragsfälle, neun Fälle getaggt.
**Quelle:** [Review](../../../../done/wave-015-restabdeckung/archive.zip) F-1, F-5 ·
[Verifikation](../../../../done/wave-015-restabdeckung/archive.zip) F-2, F-3.
