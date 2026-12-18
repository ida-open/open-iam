**Vorgang:** slice-549
**Fund:** Code-Review F-1: Das KDoc von `KeycloakTarget` sagte „Einen anderen Namen … weisen `readState` und `apply` …
  ab“ ohne Bezugswort und ließ sich als „jeden Namen außer `master`“ lesen. Code-Review F-2: Das KDoc von
  `pathSegment` sagte „in UTF-8“; ein einzelnes Surrogat ging als `%3F` an das Ziel, die Grenze stand allein im Plan.
  Beide geschlossen (Bezug auf `realmName`, Abweisung des einzelnen Surrogats).
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-18-slice-549-code.md) F-1, F-2;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-549-verifikation.md) V-1.
