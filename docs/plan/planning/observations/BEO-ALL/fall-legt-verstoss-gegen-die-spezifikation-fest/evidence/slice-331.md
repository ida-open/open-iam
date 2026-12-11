**Vorgang:** slice-331
**Fund:** `GuardFixture` legte bestehende Referenzen nicht in der Sicht an. Fast jeder Fall wurde nur grün, weil der
  Wächter eine fehlende bestehende Referenz zulässt, statt nach `SPEC-388` Nr. 1 a) `POLICY_UNAVAILABLE` zu melden
  (V-1, Probe P5). Geschlossen: die Fixture legt Identitäten, Dokument und Einheit an; die Abweichung trägt slice-391.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-11-slice-331-verifikation.md) V-1;
  [Nachverifikation](../../../../../../reviews/2026-12-11-slice-331-nachverifikation.md) (Ausgang V-1).
