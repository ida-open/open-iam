**Anker:** `slice-256` §7 und SPEC-441 Nr. 8 und SPEC-443.

**Fund:** PostgreSQL speichert `timestamptz` in Mikrosekunden. Der Test unterscheidet den exakten Grenzfall in einer
Mikrosekunde und belegt zusätzlich die Rücklesbarkeit nach Commit.

**Nachweis:** [Verifikation](../../../../../../reviews/2026-12-08-slice-256-verifikation2.md).
