**Vorgang:** slice-117
**Fund:** Acht Weitergaben der Zufallsquelle (`Random.Default` statt `random`) in `plan`, `alreadyPresent`, `verify`,
`readBeforeEnd`, `settleSuperseded` und `OrderStateMachine.mismatch` hatten keinen Fall (Review F-1). Alle haben ihren
Fall; er zählt die Ziehungen der Quelle (`FixedRandom.draws`), P1 bis P8 sind deterministisch rot.
