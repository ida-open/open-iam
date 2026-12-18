**Vorgang:** slice-555
**Fund:** `StandwahlFixture` und `ProcessKernelFixture` sind eigene Fakes von `RecordStore` und `UnitOfWork` ohne
  Vertragslauf; der Slice erweiterte sie um den Index `blf_process_instance_start`, ohne die Abweichung zu nennen
  (Spec-Nachschau N-2, im Plan §3 Teil A Frage 3 nachgetragen). Beim Merge von `main` an der Closure filterte der
  nachgebildete Index in `ProcessKernelFixture` nicht nach dem Mandanten, obwohl der Index über `(tenant_id,
  start_key)` läuft; die Auflösung des Konflikts nimmt den Mandanten mit, `make gates` grün.
**Quelle:** [Spec-Nachschau](../../../../../../reviews/2026-12-18-slice-555-spec-nachschau.md) N-2;
  Merge-Commit `8f7785919` der Closure (§7 des Slice).
