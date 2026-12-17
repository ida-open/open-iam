**Vorgang:** slice-331
**Fund:** `GuardFixture` legte bestehende Referenzen nicht in der Sicht an. Fast jeder Fall wurde nur grün, weil der
  Wächter eine fehlende bestehende Referenz zulässt, statt nach `SPEC-388` Nr. 1 a) `POLICY_UNAVAILABLE` zu melden
  (V-1, Probe P5). Geschlossen: die Fixture legt Identitäten, Dokument und Einheit an; die Abweichung trägt slice-391.
**Quelle:** [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-1;
  [Nachverifikation](../../../../done/wave-011-testabdeckung/archive.zip) (Ausgang V-1).
