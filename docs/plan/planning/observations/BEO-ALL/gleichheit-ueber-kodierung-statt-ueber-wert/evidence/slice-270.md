**Vorgang:** slice-270
**Fund:** Der skalare Befehlsdigest konnte ein isoliertes UTF-16-Surrogat wie ein Fragezeichen kodieren. Der
[Code-Review](../../../../../../reviews/2026-12-09-slice-270-code.md) führte den getrennten Neu- und Replay-Fall.
Auf `5cc8d3b1b` prüfen beide Pfade die Wohlgeformtheit vor der Kodierung. Der PostgreSQL-Durchstich prüft
Nullzeichen, gültiges Surrogatpaar, isoliertes Surrogat und den Replay-Konflikt gegen ein Fragezeichen.
