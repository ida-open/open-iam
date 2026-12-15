**Vorgang:** slice-337
**Fund:** Die erste Aufrufprobe sah allein den ersten Worker-Aufruf. Die Cancel-Probe sah die Quittung ohne die
  erneut aufgerufene Adapterreferenz. Die Auswertungsprobe sah Versionsnummern und verfehlte gleichversionige
  Änderungen sowie neue Objektkennungen. Volle Aufruflisten, Referenzen und Schreibmengen machten die
  einzelnen Gegenproben auf JDK 21 und 25 rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-15-slice-337-review.md#findings) F-1 bis F-3 und
  [Nachschau](../../../../../../reviews/2026-12-15-slice-337-nachreview.md).
