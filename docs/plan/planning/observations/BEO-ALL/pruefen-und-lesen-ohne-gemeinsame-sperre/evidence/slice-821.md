**Vorgang:** slice-821
**Fund:** `deviations` prüft im Runner, ob die Freigabe vorliegt, und liest sie danach. Löscht ein anderer Lauf sie
dazwischen, endet ein wartender Aufruf mit `FileNotFoundError`. Er bucht nichts und ändert die Freigabe nicht.
Beobachtet wurde das nicht. Behoben wird es mit der nächsten nötigen Änderung an `embedded.py`, weil jede Änderung
dort einen neuen Freigabelauf verlangt.
**Quelle:** [Review](../../../../../../reviews/2026-12-31-slice-821-review.md) F-3.
