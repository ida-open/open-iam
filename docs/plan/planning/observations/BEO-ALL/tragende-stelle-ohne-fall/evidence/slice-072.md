**Vorgang:** slice-072
**Fund:** Das Review fuhr elf Mutationen am committeten Stand; drei überlebten, obwohl die DoD „rot unter
Mutation“ zusagte: M5 (Weiterwerfen eines anderen Fehlers als `PERSISTENCE_UNAVAILABLE` in `allTenants`), M8
(Umhüllung von `tenants.list` mit `persistence {}`) und M11 (`DELETION_PENDING` ruht, F-4, F-6). Die Nacharbeit
`ca96ae29` gab jeder Stelle einen Fall; die Verifikation wiederholte sie als V4, V5 und V3, alle rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-03-slice-072.md) F-4, F-6;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-072-verifikation.md), Mutationen V3 bis V5.
