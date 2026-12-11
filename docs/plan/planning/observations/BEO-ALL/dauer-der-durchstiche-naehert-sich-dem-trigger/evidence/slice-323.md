**Vorgang:** slice-323
**Fund:** Auf `95faf2692` dauerten `make durchstich` 733 s (434 Fälle), `make durchstich-keycloak` 68 s und
  `make durchstich-ganzer-weg` 59 s, zusammen 860 s gegen 1200 s aus T3. Die neue Klasse
  `MutationRightsBackgroundPostgresTest` kostet 7,99 s, den größeren Teil im Aufbau mit eigener abgeleiteter Datenbank
  und eigener Archiv-PostgreSQL. Der Plan rechnete zuerst allein die Fälle (F-3) und nannte danach Werte ohne Stand
  (N-2, V-1).
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-323-code.md) F-3;
  [Nachschau](../../../../../../reviews/2026-12-11-slice-323-nachschau.md) N-2;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-323-verifikation.md) Eigene Läufe, V-1.
