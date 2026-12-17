**Vorgang:** slice-376
**Fund:** Die erste Festlegung zu F-4 (`55e7374f5`) machte jede Abweisung des Inhaltslesers bei nachgewiesenem
  `digest` „nicht ladbar ohne Audit“, auch eine nicht zugelassene Operation. Das Negative von
  [LH-FA-14](../../../../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
  verlangt für einen nicht zugelassenen Operator beim Laden Ablehnung und Audit, ohne Bedingung an den `digest`. Die
  Verifikation stellte die Frage gegen den Wortlaut, die Nachschau des Reviews nannte die Fassung eine Verengung; der
  Architect fasste sie in `ce63dbbb7` neu (Teilung: Operation mit Audit, übrige Prüfung ohne). Behoben vor der
  Closure, ohne Change Request.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-17-slice-376-verifikation.md)
  „Frage an den Menschen“ Nr. 2;
  [Review](../../../../../../reviews/2026-12-17-slice-376-review.md) Nachschau zu `55e7374f5`.
