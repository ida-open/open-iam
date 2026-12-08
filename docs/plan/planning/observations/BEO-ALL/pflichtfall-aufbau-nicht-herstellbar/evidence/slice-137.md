**Vorgang:** slice-137
**Fund:** `POL-CT-08` und `PDS-CT-04` stellten ihren Zustand mit `ObjectStore.insert` her, den `PostgresStores.bind` für
`UndeterminedValue` und `PseudonymizedValue` abweist; gegen den Adapter endete der Aufbau mit einer Ausnahme statt mit
dem Orakel. Behoben mit `ObjectSeed` im Testkit. Die Klasse war verkörpert; das Review fing sie ab.
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-5;
[Verifikation](../../../../done/wave-002-ports/archive.zip) F-5 gegen den Stand 4938ccd1.
