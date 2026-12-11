# Ein Stand des Slice-Zweigs übersetzt nicht

**Sub-Area:** `*`

Ein Commit des Zweigs, der mit dem Zweig nach `main` geht, übersetzt für sich nicht: Ein Commit des Plans trägt eine
Löschung im Code, die erst der folgende Commit nachzieht, oder ein Merge von `main` ist textuell ohne Konflikt, aber
Code aus `main` nennt einen Typ, den der Zweig entfernt. Ohne `make gates` auf genau diesem Stand fällt es erst einer
späteren Rolle auf.
