**Vorgang:** slice-405
**Fund:** `git grep` endet bei einem Objekt, das es nicht lesen kann, mit Exit 1 wie ohne Treffer und meldet den
  Fehler allein auf stderr. `tools/repo/umzugsbilanz.sh` hätte daraus eine leere oder verkürzte Fallmenge gelesen; ein
  Werkzeugfehler wäre als Befund oder als Erfolg geendet statt mit Exit 2. Der Implementer fand es beim Bau; jede Zeile
  von `git grep` auf stderr bricht jetzt mit Exit 2 ab, das Beispiel `b_git_scheitert` stellt ein fehlendes Objekt
  der Basis nach.
**Quelle:** [slice-405](../../../../done/wave-012-teststufen/slice-405-umzugsbilanz-als-gate.md) §7;
  [Review](../../../../../../reviews/2026-12-12-slice-405-review.md) §Schwerpunkte des Auftrags Nr. 1.
