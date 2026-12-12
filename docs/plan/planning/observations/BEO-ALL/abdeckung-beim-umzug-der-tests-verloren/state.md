**Stand:** verkörpert — `.claude/commands/implement-slice.md` Schritt 12 · seit slice-405; Durchsetzung
`make umzugsbilanz` in `make gates`: Jeder Fall, der gegenüber der Basis wegfällt oder den Quellsatz wechselt, steht
in einer Tabelle „Fall → Ziel“ mit auflösendem Ziel und auflösender Spalte „Rest gehalten von“.

**Grenze:** Das Gate prüft, dass ein Fall in „Rest gehalten von“ existiert, nicht, was er hält. Nach der Verkörperung
nannte slice-402 in zwei Rest-Zellen existierende Fälle ohne die Verdrahtung der Komposition (Review F-1) und
`make umzugsbilanz` blieb grün; diesen Teil hält das Review.

**Grenze des Lesens:** In slice-403 trug ein Halter über die Verdrahtung in `Basiskomposition` beim Lesen und blieb
unter einer Mutation der Komposition gegen PostgreSQL grün (Verifikation V-3). Eine Rest-Zelle über die Verdrahtung
der Komposition belegt erst eine Mutation; Kandidat für eine Regel, offen.

**Ohne Befund in slice-395:** Der Plan verlangte die Mutation der Komposition für jede Rest-Zelle über die Verdrahtung
(DoD Nr. 2); K1 bis K5 und V3 der Verifikation waren je in ihrem Halter rot, eine Zelle, deren Halter unter der
Mutation grün blieb, strich der Implementer vor dem Review.
