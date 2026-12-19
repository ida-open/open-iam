**Vorgang:** slice-556
**Fund:** Der neue Abruf von `keys` in der Lesesicht hatte weder Frist noch Ausfallausgang, `POLICY_MAX_DURATION`
  begrenzte allein die Transaktion der Sicht (Spec-Review F-3); danach fehlte der Beginn der Frist im Vergleich vorher
  und nachher (Spec-Nachschau N-4) und die Restfrist über einer Quelle ohne Budget (Code-Review F-9). Festgelegt in
  `SPEC-388` Nr. 7 b) und e), Fälle P3v und P3r.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-556-spec.md) F-3;
  [Spec-Nachschau](../../../../../../reviews/2026-12-18-slice-556-spec-nachschau.md) N-4;
  [Code-Review](../../../../../../reviews/2026-12-18-slice-556-code.md) F-9.
