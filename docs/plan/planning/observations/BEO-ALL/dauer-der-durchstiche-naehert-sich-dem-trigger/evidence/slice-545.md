**Vorgang:** slice-545
**Fund:** Auf `2e1f4b794` dauerte `make e2e-embedded` 379,73 s für 189 ausgeführte Fälle.
`make keycloak-e2e-embedded` benötigte 165,07 s für zwölf Keycloak-Fälle und einen Fall über den ganzen Weg.
Die seriellen Targets dauerten zusammen 544,80 s bei einer Schwelle von 1200 s (T3). Beide meldeten Exit 0.
Die PostgreSQL-Vergleichsfälle mit „belegt“ benötigten 6,914 s auf dem in O erreichbaren Weg und 2,822 s auf
dem nur in N erreichbaren Weg. Der Kontrollfall mit zulässiger Rollenzuweisung benötigte 3,447 s.

Auf `d2e778ef2` dauerte der reguläre erneute PostgreSQL-Lauf 320,014 s für 189 ausgeführte Fälle, der
Keycloak-Lauf 143,045 s für zwölf Keycloak-Fälle und einen Fall über den ganzen Weg. Beide Targets meldeten
Exit 0. Die seriellen Laufzeiten summieren sich auf 463,059 s (Schwelle T3 1200 s). Der konkrete reguläre
Rollenfall mit vollständigem Orakel bestand in 3,04 s.

Der letzte Durchstich des zusammengeführten und normativ geprägten Stands `ed13b6aff` dauert 377,656 s für 189
ausgeführte Fälle. Keycloak und ganzer Weg dauern 163,251 s für 13 ausgeführte Fälle. Beide Targets melden Exit 0
mit insgesamt 540,907 s serieller Laufzeit (Schwelle T3 1200 s). Der konkrete reguläre Rollenfall besteht in
3,391 s. Alle 202 tatsächlichen Fälle sind ausgeführt und bestanden.
**Quelle:** [Slice-Plan](../../../../in-progress/slice-545-eigenaenderungen-mit-positionsbelegen.md) §7.
