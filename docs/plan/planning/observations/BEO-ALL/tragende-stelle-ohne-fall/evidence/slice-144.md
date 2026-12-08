**Vorgang:** slice-144
**Fund:** Der Leser der Deklaration gab den Typ einer Liste als `List` aus; `permissions` und `owners` von
  `List<String>` auf `List<Long>` zu ändern, ließ `make test` grün, obwohl der Elementtyp nach `SPEC-255` Nr. 1 in
  Form und Digest eingeht. Behoben (`DeclarationReader.typeName` führt den Elementtyp), die Verifikation sah die
  Mutation rot.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-3;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) Mutationen.
