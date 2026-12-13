**Vorgang:** slice-363
**Fund:** Unter einem `target` ohne Wert von `resource` ließ `ModelPackageReader` alle Prüfungen entfallen, auch eine
  unbekannte Funktion in `target.condition`, einen unbekannten Schritt in `target.path` und einen unbekannten
  `target.typeId` (Nachschau N-1). Behoben in slice-411.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-363-review.md) Nachschau N-1;
  [Verifikation](../../../../../../reviews/2026-12-13-slice-363-verifikation.md) V-P1.
