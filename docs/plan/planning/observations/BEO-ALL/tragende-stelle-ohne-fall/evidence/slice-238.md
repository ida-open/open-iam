**Anker:** `slice-238` §7, `SPEC-364` Nr. 5 und `SPEC-366` Nr. 3 b).

**Fund:** Eine Längenprüfung eines Suchwerts hält nur dauerhaft, wenn die Wertform Änderungen am Eingabepuffer nicht
übernimmt. Der Test verändert Eingabe- und Ausgabepuffer getrennt und prüft das Nachladen über eine Kopie.

**Grenze:** Der Werttyp prüft Form, Inhaltstreue und Wertgleichheit. Der Produzent bildet den Suchwert aus der
zulässigen Quelle. Die kanonische Darstellung gehört zum produktiven Schreiber.
