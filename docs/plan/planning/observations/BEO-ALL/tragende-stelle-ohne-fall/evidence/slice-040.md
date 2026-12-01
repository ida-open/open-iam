**Vorgang:** slice-040
**Fund:** Zwei Prüfungen der `leaseVersion` verdeckten sich gegenseitig, Fencing und `RecordStore` hatten keinen Fall
gegen PostgreSQL (beides fand der Implementer mit Mutationen); die Anlage des Auftrags im Commit der Mutation (V-2) und
das Fencing des Fehlerpfads (V-3) fand die Verifikation.
