**Vorgang:** slice-799
**Fund:** Die erste Vorprüfung öffnete für das gesperrte A den Lesezugang, wenn die Registry auf
die richtige Anfrage nach A den aktiven Satz von B lieferte. A4 prüft den Abbruch im ersten Auftrag
für jeden Zustand von B.
**Quelle:** [Review A](../../../../../../reviews/2026-12-31-slice-799-code-a.md) F-1 und
[Nachschau](../../../../../../reviews/2026-12-31-slice-799-code-a-r2.md).

Beim zweiten Zugriff übernahm `DefaultAuthorizationStep.resolve` den fremden Zustand auf
beiden Wegen. [Gesamtreview](../../../../../../reviews/2026-12-31-slice-799-code.md) F-1.
V12 prüft die Antwort auch bei `SHARED` nach dem Wechsel von A in den gesperrten Zustand.
Die [Nachschau](../../../../../../reviews/2026-12-31-slice-799-code-r2.md) bestätigt den Abbruch
vor der Auswertung des Zustands.
