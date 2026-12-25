**Vorgang:** slice-782
**Fund:** Ein Fall in `TenantAllowlistPostgresTest` erwartete für ein Surrogat in `changedBy` noch den Ausfall und die
  Sperre. Den gleich gebauten Fall in `blf-testing` hatte der Bau angepasst, diesen nannten Plan, Bau und Review nicht.
  `make gates` blieb grün; die Verifikation fand ihn beim Lesen.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-25-slice-782-verifikation.md) V-1.
