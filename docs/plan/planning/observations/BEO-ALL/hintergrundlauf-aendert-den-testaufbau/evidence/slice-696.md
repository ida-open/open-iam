**Vorgang:** slice-696
**Fund:** `ProzessKorrelationDurchstichTest` zählte die Verbindungsleihen des Archivtransports mit, der im Hintergrund
  läuft; `make e2e-embedded` war rot (erwartet 16, gezählt 17). Der Fehler bestand schon auf `main`. Der Zähler lässt
  den Faden `archive-delivery` jetzt aus.
**Quelle:** [Review](../../../../../../reviews/2026-12-24-slice-696-review.md), zweite Nachschau.
