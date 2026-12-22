**Vorgang:** slice-075
**Fund:** Der Prüfer der Typmodule erkannte erlaubte Formen am Namen: ein beliebiger Ausdruck vor `::class.java` (F-1),
  `listOf`, `java` und die Oberklasse aus fremder Herkunft (F-4) blieben ohne Befund. In Java hielt kein Fall die
  Herkunft von `List` und `TypeModuleProvider` (V-1). Alle drei sind im Slice geschlossen.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-22-slice-075-code-review.md) F-1 und F-4,
[Verifikation](../../../../../../reviews/2026-12-22-slice-075-verifikation.md) V-1.
