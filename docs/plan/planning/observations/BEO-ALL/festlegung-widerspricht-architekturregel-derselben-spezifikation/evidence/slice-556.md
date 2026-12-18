**Vorgang:** slice-556
**Fund:** `SPEC-388` Nr. 7 b) ließ einen Dekorator in der Lesesicht der Policy `keys` lesen; `ARCH-NEG-11` verbot den
  Zugriff aus einem Lesepfad außerhalb von `ARC-061`, und `ARC-061` nannte keinen Lesepfad (Spec-Review F-2). Nach der
  Zuordnung des Dekorators zu `ARC-061` rief das Paket `frist` `keys`, das `ARCH-NEG-11` nicht nannte (Spec-Nachschau
  N-3). Beide vor dem Code in Spezifikation und Sicht geschlossen; `architecture-check` hält `ARCH-NEG-11` nicht, das
  Review hält es.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-556-spec.md) F-2;
  [Spec-Nachschau](../../../../../../reviews/2026-12-18-slice-556-spec-nachschau.md) N-3.
