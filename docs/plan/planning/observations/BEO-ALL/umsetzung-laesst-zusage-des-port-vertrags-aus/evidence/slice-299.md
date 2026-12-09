**Vorgang:** slice-299
**Fund:**
Die Erstprüfung fand eine abgelaufene Zugriffsvormerkung, die bis zum Worker in der Lesesicht sichtbar blieb.
Die Korrektur verwendet einen Zeitpunkt je Aufruf. Der PostgreSQL-Fall prüft die exklusive Fristgrenze
sowie die unbefristete Vormerkung. Die ISO-01-Kataloge beobachten zusätzlich den echten Zugriff.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-09-slice-299-verifikation.md).
