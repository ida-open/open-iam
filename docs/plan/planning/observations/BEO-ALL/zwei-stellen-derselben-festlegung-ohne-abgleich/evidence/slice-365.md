**Vorgang:** slice-365
**Fund:** `SPEC-460` Nr. 3 d) nannte `name` bei `resource` ohne Kontext eine `attributeId` oder ein Feld, Nr. 3 a)
  lässt in Regel und Prozessdefinition `$id` zu (N-1). `IDN-E2E-053` erwartete für einen Principal ohne
  `organisation.read` `ACCESS_DENIED`, wo `SPEC-341` Nr. 10 b) für `units` eine leere Liste ergibt (V-3). Beide
  behoben (`4ff8019af`, `c1d7ef2e0`).
**Quelle:** [Review](../../../../../../reviews/2026-12-19-slice-365-review.md) Nachschau N-1;
  [Verifikation](../../../../../../reviews/2026-12-19-slice-365-verifikation.md) V-3.
