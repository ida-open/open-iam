# slice-274

Die Offline-Auswertung schließt jedes Replikatfenster auf die Nanosekunde. Für die beobachtete
Zeit außerhalb der Sperr- und Commit-Aufrufe bleiben einzelne SQL-Operationen offen.
Die Gegenprobe hält die Rückgabe nach dem letzten lokalen Schreib-Commit im Nachlauf.

[Verifikation](../../../../../../reviews/2026-12-08-slice-274-verifikation.md).
