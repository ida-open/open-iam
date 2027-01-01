**Vorgang:** slice-567
**Fund:** Warf das Anhalten der Fäden nach einem `VirtualMachineError` selbst, blieben Logzeile und Rückruf aus, auch
beim nächsten Fehler, weil der Zustand schon gesetzt war. Behoben im Slice: Beide folgen je einmal.
**Quelle:** [Review](../../../../../../reviews/2026-12-31-slice-567-review.md) F-4 mit Probe P-4,
[Nachschau](../../../../../../reviews/2026-12-31-slice-567-review-r2.md).
