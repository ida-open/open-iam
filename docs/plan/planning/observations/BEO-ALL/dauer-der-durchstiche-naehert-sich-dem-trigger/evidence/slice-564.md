**Vorgang:** slice-564
**Fund:** Auf `e401bfce2` bestand `make e2e-embedded` 192 Fälle in 519,343 s.
`make keycloak-e2e-embedded` bestand 13 Keycloak-Fälle und einen Fall über den ganzen Weg in 173,841 s.
Beide Targets meldeten Exit 0. Die serielle erfolgreiche Closure-Prüffolge umfasst 206 ausgeführte Fälle
und 693,184 s (Schwelle T3 1200 s). Der vorherige PostgreSQL-Durchstich auf `b9aaefe37` endete wegen der
Vorrang-Fixture mit einem Fehler und verbrauchte 520,546 s. Mit diesem Vorläuferlauf summiert sich die
beobachtete Laufzeit auf 1213,730 s. Die Nachschau bestätigt die Fixture-Korrektur.
**Quelle:**
[Slice-Plan](../../../../in-progress/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) §7.
