**Vorgang:** slice-293

**Fund:** Die erste Probe beobachtete die Löschung vor dem Workerabschluss. Der ergänzte PostgreSQL-Fall
hält beide Wartekanten während paralleler Transaktionen fest und belegt mit `NOWAIT` die erste Zeilensperre.
Umkehr der Sortierung färbt genau die Zeilensperrenprüfung rot.

**Quelle:** [Verifikation](../../../../../../reviews/2026-12-09-slice-293-verifikation.md).
