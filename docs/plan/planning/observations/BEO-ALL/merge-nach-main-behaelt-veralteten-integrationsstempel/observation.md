# Der Merge nach main behält einen Integrationsstempel, der nicht zum Eingang passt

**Sub-Area:** `*`

Zwei Slices schreiben den Stempel derselben Integrationseinheit. Beim Merge des zweiten nach `main` behält der
Merge-Treiber für `stempel/` die Seite von `main`, also den Stempel des ersten Slices, obwohl der zweite den Eingang der
Einheit geändert hat. Auf `main` ist der Stempel danach ungültig; `make stempel-check` meldet es erst an der nächsten
Closure, und deren Lauf fährt die Einheit.
