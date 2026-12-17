**Vorgang:** slice-057
**Fund:** `docs/referenzanwendung/registry-text-upgrade.md` führte für einen Bestand vor den Wartezeiten einen einzigen
  Lauf von d-migrate bis zur aktuellen Prozessressource und nannte `make integration-test-blf-persistence-postgresql`
  als Beleg; die Integrationsfälle fahren die Paare `process-waiting-upgrade` und `process-start-key-upgrade`
  nacheinander. Berichtigt in `f1475241c`.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-17-slice-057-code-review.md) F-4.
