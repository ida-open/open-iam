# Eine Präzisierung lässt eine Lesart offen, von der die Erwartung der Fälle abhängt

**Sub-Area:** `*`

Ein Slice präzisiert eine Regel der Spezifikation, damit „je Fall genau eine Menge“ gilt, und der Satz lässt an einer
Stelle zwei Lesarten zu: ob ein Feld nach entfallener Prüfung einen Wert hat, ob „bekannt“ und „passt“ eine Prüfung
sind oder zwei. Der Code folgt einer der Lesarten; ein Fall darauf hält sie fest, ohne dass die Spezifikation sie trägt.
Nahe bei `fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`, dort schweigt die Spezifikation, hier spricht sie
zweideutig, und der Satz stammt aus demselben Slice.
