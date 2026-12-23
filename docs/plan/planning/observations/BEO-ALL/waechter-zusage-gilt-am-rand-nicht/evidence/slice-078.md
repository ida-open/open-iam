**Vorgang:** slice-078
**Fund:** Die Textmuster zu `ARCH-NEG-11` und `ARCH-NEG-20` sahen den Namen nach einem `/*` oder `//` in einer
  mehrzeiligen Zeichenkette nicht (F-1, F-6), ebenso einen Typalias aus der Zone (F-2). Zu `ARCH-NEG-20` hielt kein
  Beispiel den Namen in einer Zeichenkette und die beiden Integrationen (V-1). F-2 und F-6 sind benannt, V-1 ist mit
  Beispielen geschlossen.
**Offen:** Die Lücke bei Kommentarzeichen liegt in a-check v0.26.0 und ist dem Operator gemeldet (Risiko aus §6 des
  Slice).
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-22-slice-078-code-review.md) F-1, F-2 und F-6,
[Verifikation](../../../../../../reviews/2026-12-23-slice-078-verifikation.md) V-1.
