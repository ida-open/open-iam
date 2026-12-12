# Das gebundene Double weist eine Form ab, die ein Modul deklariert

**Sub-Area:** `*`

Das Double des `RecordStore` lädt die Schemaressource eines Moduls nicht, weil eine deklarierte Tabelle eine Form hat,
die es nicht bedient (hier: Primärschlüssel allein aus `tenant_id`); kein Test-Task mit diesem Modul auf dem
Klassenpfad kann das Double laden, und die Fälle des Moduls bleiben im Durchstich, bis ein eigener Slice die Form
nachbaut oder abweist.
