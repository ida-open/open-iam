**Vorgang:** slice-308
**Fund:** Auf `89efaf251` bestanden die seriellen Closure-E2E-Targets alle 218 Fälle, Exit 0.
Die JUnit-Suitezeiten betragen 459,343 s (PostgreSQL), 23,847 s (Keycloak) und 7,816 s (ganzer Weg),
zusammen 491,006 s. Die tatsächliche Wandzeit stammt aus den Start-/Abschlussmessungen der beiden
begrenzten systemd-Scopes einschließlich Cleanup. Der erste PG-Lauf dauerte 509,609310820 s, der erste
Keycloak-Lauf mit ganzem Weg 161,704110104 s, zusammen 671,313420924 s.
Die unabhängige Verifikation veranlasste die getrennte formrichtige Erfassung der tatsächlich beobachteten
Testkennungen. Die reinen KDoc-Korrekturen erforderten die neue serielle E2E-Abnahme. Auf dem endgültigen
`cf7f5db90` bestehen alle 218 Fälle erneut (204 PostgreSQL, 13 Keycloak, 1 ganzer Weg), beide Targets Exit 0.
Die JUnit-Suitezeiten betragen 484,045 s, 25,157 s und 8,264 s, zusammen 517,466 s. Die tatsächliche Wandzeit
beträgt 535,200702285 s (PG) und 200,558403486 s (Keycloak einschließlich ganzem Weg), zusammen
735,759105771 s gegenüber der Schwelle T3 von 1200 s. Beide Serien summieren sich auf 1407,072526695 s.
Die abschließende Abnahme und der Aufwand der ersten Serie sind getrennt erfasst. Alle Laufbelege der
endgültigen Serie nennen denselben Commit und Artefaktdigest.
**Quelle:** [E2E-Verifikation](../../../../../../reviews/2026-12-21-slice-308-e2e-verifikation.md),
[Abschlussverifikation](../../../../../../reviews/2026-12-21-slice-308-abschlussverifikation.md),
[Slice-Plan](../../../../in-progress/slice-308-sammlungs-regelausdruecke-anbinden.md) §7.
