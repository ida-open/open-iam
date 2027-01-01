# Der zusätzliche E2E-Lauf vor dem Review findet erst danach statt

**Sub-Area:** `*`

Ändert ein Slice Start oder Verdrahtung der Komposition, verlangt die DoD einen Lauf von `make e2e-embedded` vor dem
Review. Der Auftrag an den Bau schließt E2E-Läufe aus, und niemand fährt ihn vorher. Review und Nachschau lesen dann
einen Stand, dessen Verdrahtung kein Lauf gegen PostgreSQL belegt.
