# Ein Tag nennt ein Kriterium des Lastenhefts an einem Fall, der allein einen Baustein prüft

**Sub-Area:** `*`

Ein Tag `@spec` nennt eine `LH-FA-<NN>` mit Kriterium (`Boundary`, `Negative`) an einem Fall oder einer Klasse, deren
Fälle allein einen Baustein der Zusage prüfen, nicht das Kriterium selbst. Die Matrix der Abdeckung zählt das
Kriterium damit als belegt, und es verlässt den Block *Ohne Nachweis*; `make spec-abdeckung` liest den Tag, nicht, was
der Fall prüft. Das Review findet es.
