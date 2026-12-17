**Vorgang:** slice-490
**Fund:** Die Zuordnung führte Positionen als Test mit dem Grund „sind gebaut“, ohne den Produktpfad in `src/main` zu
  lesen: [LH-FA-37](../../../../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) und
  [LH-FA-06](../../../../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Boundary (F-1,
  MEDIUM), nach der Nachschau noch
  [LH-FA-25](../../../../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Happy und Boundary.
  Die
  vollständige Lesung je Kriteriums-Variante stufte weitere sieben Positionen um, darunter
  [LH-FA-51](../../../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) (`PolicyQueryPort`
  nur im Testkit). Behoben im Slice: Test 33 → 19.
**Quelle:** [Review](../../../../../../reviews/2026-12-17-slice-490-review.md) F-1 und Nachschau.
