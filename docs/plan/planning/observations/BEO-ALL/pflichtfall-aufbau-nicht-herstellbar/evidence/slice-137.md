**Vorgang:** slice-137
**Fund:** `POL-CT-08` und `PDS-CT-04` stellten ihren Zustand mit `ObjectStore.insert` her, den `PostgresStores.bind` für
`UndeterminedValue` und `PseudonymizedValue` abweist; gegen den Adapter endete der Aufbau mit einer Ausnahme statt mit
dem Orakel. Behoben mit `ObjectSeed` im Testkit. Die Klasse war verkörpert; das Review fing sie ab.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-137-review.md) F-5;
[Verifikation](../../../../../../reviews/2026-12-03-slice-137-verifikation.md) F-5 gegen den Stand 4938ccd1.
