# Ein geänderter Bestandsfall bleibt ohne Tag

**Sub-Area:** `*`

Ein Slice ändert den Rumpf eines Bestandsfalls so, dass er eine Festlegung prüft, und setzt kein `@spec`. Die DoD
verlangt den Tag für jeden neuen oder geänderten Fall; `make spec-abdeckung` meldet das Fehlen nicht, weil ein
fehlender Tag kein Befund der Form ist. Die Datei trug vorher keinen Tag, und der Lauf las nur die neuen Fälle als
tagpflichtig. Nahe bei `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`: dort bleibt ein unveränderter Fall
ohne Tag, hier ein geänderter.
