**Vorgang:** slice-543
**Fund:** Der Laufzeitwächter in `ProcessCommandStep` (Schritt unter `ObjectChanged.v2` ohne Bindung des
  Kandidaten-Handlers) hatte zunächst keinen erreichbaren Fall: Der Kern liest jede Definition mit seinen eigenen
  Deklarationen, ein solcher Schritt war über den Kern nicht herstellbar. Entscheidung des Architects nach dem Review
  Nr. 6: der Wächter bleibt, mit Fall am Befehlsschritt, der ohne ihn rot wird.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-543-code.md) F-4;
  slice-543 §3, Entscheidungen nach dem Review Nr. 6.
