**Vorgang:** slice-134
**Fund:** Die Prüfung des Geltungsraums der Testdoubles hat außer am `ObjectStore` keinen Beobachter: Entfällt sie in
`RelationStore.insert`, `OutboxStore`, `RecalculationStore` oder `RecordStore`, bleibt jeder Test grün (V-4). Folgenlos
für die heutigen Fälle; als Grenze mit Trigger in §6 geführt (weiter offen). Die Klasse war verkörpert; die
Verifikation fing sie ab.
**Quelle:** [Verifikation](../../../../done/wave-002-ports/archive.zip) V-4.
