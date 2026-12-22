# Eine Datei wirkt auf eine gestempelte Einheit und fehlt in ihrer Eingangsliste

**Sub-Area:** `*`

Der Lauf einer gestempelten Einheit liest eine Datei des Repos, oft über einen Unterprozess, die ihre Eingangsliste
nicht nennt. Ändert sich diese Datei, bleibt der Hash gleich, und die Einheit gilt weiter als `PASS`, bis die
Stichprobe sie trifft. Nahe bei `eingangsmenge-eines-werkzeugs-ungeprueft`, dort liest ein Werkzeug weniger, als das
Gate ihm übergibt, hier mehr, als der Hash erfasst.
