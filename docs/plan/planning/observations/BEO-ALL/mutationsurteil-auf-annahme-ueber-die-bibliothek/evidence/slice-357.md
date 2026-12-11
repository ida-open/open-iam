**Vorgang:** slice-357
**Fund:** Zwei Urteile dieser Klasse. Das Code-Review von slice-329 führte `y >= p` der Ed25519-Prüfung als
  äquivalent und von der Gruppenordnung verdeckt; die JDK nimmt `y = p + 1` aber unreduziert an, und mit gestrichenem
  `y < p` wird allein der Fall der zweiten Kodierung rot (F-4, INFO). Der Plan von slice-357 erklärte die Fälle der
  Dekodierung für nicht mutierbar, weil `KeyFactory` der JDK abweise; die Wahl `"Ed25519"` in
  `ApprovalKeys.publicKey` ist Code des Repos, mit `"EdDSA"` wird `k-oid-ed448` rot (V-1, LOW, Probe G4).
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-11-slice-357-code.md) F-4;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-357-verifikation.md) V-1, G4, A-1.
