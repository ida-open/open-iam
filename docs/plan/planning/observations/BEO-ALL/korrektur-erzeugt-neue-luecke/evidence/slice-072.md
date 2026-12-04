**Vorgang:** slice-072
**Fund:** Die Einarbeitung von Review F-1 (Worker ruft `ALL_TENANTS`, Parameter `tenants` entfällt) schrieb den Weg
von `ProvisioningWorker.runOnce` bei `PERSISTENCE_UNAVAILABLE`: Er fängt, liefert 0 und beendet die Gruppen, obwohl der
Port die übrigen Mandanten bearbeitet hat; `processed` geht verloren (Verifikation F-2). Der Review sah den Text nicht,
den die Einarbeitung schrieb; §6 führt die Folge jetzt.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-03-slice-072-verifikation.md) F-2.
