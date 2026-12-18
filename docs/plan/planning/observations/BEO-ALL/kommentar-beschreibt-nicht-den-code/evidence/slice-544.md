**Vorgang:** slice-544
**Fund:** Das KDoc des Falls „Wechsel der Sperrmodi endet an der Grenze der Versuche“ sagte „endet … mit `CONFLICT`
  als Versuch“; der Fall prüfte `RETRY`, Zähler und Schritt, nicht `step_attempts`. Geschlossen in `b198873be`,
  die Mutation „`finishStepFailure` zählt den Versuch nicht“ wird rot.
**Quelle:** [Nachschau](../../../../../../reviews/2026-12-18-slice-544-nachschau.md) N-1.
