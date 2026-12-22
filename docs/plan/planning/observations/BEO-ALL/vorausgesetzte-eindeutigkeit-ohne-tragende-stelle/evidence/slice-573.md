**Vorgang:** slice-573
**Fund:** `SPEC-676` Nr. 1 f) setzt voraus, dass eine Ressource der Fachdomäne `iam` genau einen Bedarf hat. Für
  Kubernetes und Azure RBAC, wo das Subjekt nur ein Name ist, fand das Review keine Stelle, die zwei Paare mit
  demselben Subjekt ausschließt; sie könnten einander Zuordnungen entziehen. Aus dem Text abgeleitet, nicht getestet;
  Bestand der IAM-Provisionierung. Ohne Träger, der Operator hat neue Slices untersagt.
**Quelle:** [Nachschau R3](../../../../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachschau.md) P-3.
