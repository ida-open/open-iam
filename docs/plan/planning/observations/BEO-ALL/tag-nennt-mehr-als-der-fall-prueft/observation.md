# Ein Tag nennt eine Festlegung, die der Fall nicht prüft

**Sub-Area:** `*`

Ein `@spec` am Fall oder an der Klasse nennt eine Kennung, deren Gegenstand der Fall nicht prüft: ein Klassen-Tag über
Fälle mit verschiedenen Gegenständen, oder ein Tag, der nach dem Umformen eines Kommentars an eine nahe, aber falsche
Stelle gerät. `make spec-abdeckung` liest Form und Existenz der Kennung, nicht den Gegenstand des Falls
([ADR-0111](../../../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6); die Matrix zählt den
Nachweis, und allein das Review oder die Verifikation liest den Tag gegen den Wortlaut. Nahe bei
`BEO-ALL/kriteriums-tag-an-einem-baustein-fall` (dort die Form mit Kriterium) und
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (dort die Behauptung im Namen).
