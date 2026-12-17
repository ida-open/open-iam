**Vorgang:** slice-380
**Fund:** Zwei neue Fälle in `MutationRightsBackgroundPostgresTest` (Prozess mit `CREATE_RELATION` zugunsten einer
  anderen bzw. der auslösenden Person); die Klasse braucht auf `535fcbe57` 12,0 s statt 7,99 s auf `95faf2692`.
  `make e2e-embedded` dauerte dort 278 s (`durchstichTest` 176 Fälle, 228 s). §6 des Plans sagte zu, die Dauer des
  Falls mit Stand zu nennen; §3 nannte sie nicht, und keine Rolle fragte nach. Erst die Closure maß sie.
**Quelle:** Plan slice-380 §6 und §7 (E2E);
  [Verifikation](../../../../../../reviews/2026-12-17-slice-380-verifikation.md) Liefer-Punkt 3
  („offen bis Closure“).
