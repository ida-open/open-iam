**Vorgang:** slice-394
**Fund:** `RecordIdentityDirectoryTest` von `open-iam-identity` läuft gegen die eigenen Fakes `SingleTable`
  (`RecordStore`) und `Relations` (`RelationStore`); beide fahren die Vertragsfälle des Testkits nicht. Der Slice
  nahm die Fälle von `open-iam-identity` nicht mit, weil das gebundene Double die Schemaressource des Moduls abweist.
  Träger: slice-406.
**Quelle:** Plan slice-394 §1 und §3 („Stufe je Fall“); Plan slice-406 §8.
