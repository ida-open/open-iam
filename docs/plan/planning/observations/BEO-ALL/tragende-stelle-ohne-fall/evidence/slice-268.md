# slice-268

Die PostgreSQL-Gegenprobe beobachtet im Modellworker den Job-CAS und die Sperre auf den
offenen Kausalzeilen vor dem Audit-Kettenkopf. Eine gezielte Vertauschung lässt den
gleichen Fall mit dem Befund zur Sperrfolge scheitern.

[Verifikation](../../../../../../reviews/2026-12-08-slice-268-verifikation.md).
