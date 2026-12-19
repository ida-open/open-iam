**Vorgang:** slice-556
**Fund:** Der Dekorator `ReadableEqualityForms` hielt drei Teile seiner Bedingung ohne roten Fall: die Verdrahtung in
  der Basiskomposition (Code-Review F-1, Verifikation V-3), `keys` ohne Liste (F-2, V-2) und die Lesbarkeit früherer
  Schlüssel mit `retiredAt`, `revokedAt` oder `compromisedFrom` (V-1); nach der Nachbesserung blieben das Zurücksetzen
  und das Minimum der Restfrist und der weitergereichte `Error` ohne Fall (Nachschau N-3). Dazu prüfte `PDS-CT-06`
  zwei festgelegte Randformen nicht (Spec-Review F-7). Geschlossen im Slice, N-3 an der Closure mit zwei Fällen und
  drei roten Mutationen; die Argumente der Basiskomposition an `PolicyQuellen` sind Grenze in §6.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-556-spec.md) F-7;
  [Code-Review](../../../../../../reviews/2026-12-18-slice-556-code.md) F-1, F-2;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-556-verifikation.md) V-1, V-2, V-3;
  [Nachschau](../../../../../../reviews/2026-12-18-slice-556-nachschau.md) N-3.
