**Anker:** `slice-255` §7 und SPEC-441 Nr. 3 d).

**Fund:** Der bloße Start eines konkurrierenden Fadens belegt kein Warten in der Datenbank. Die Probe beobachtet den
Lock in `pg_locks` und startet erst dann den nachfolgenden lesenden Zugriff.

**Nachweis:** [Verifikation](../../../../../../reviews/2026-12-08-slice-255-verifikation.md).
