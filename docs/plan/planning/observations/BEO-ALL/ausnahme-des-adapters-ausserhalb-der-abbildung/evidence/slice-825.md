**Vorgang:** slice-825
**Fund:** Die Einstufung an der Lesung machte aus der `SQLException` eine `RuntimeException`. Beim Wiederanwenden
archivierter Löschungen fing `ModuleRegistry.requireReplayBinding` sie nun und meldete einen Konflikt als
`PORT_NOT_CONFIGURED`, statt den Eintrag zu wiederholen. Die Zuordnung in §3 nannte die Stelle nicht; RF-10 hält sie.
**Quelle:** [Review](../../../../../../reviews/2027-01-01-slice-825-review.md) F-1 und
[Nachschau](../../../../../../reviews/2027-01-01-slice-825-review-r2.md).
