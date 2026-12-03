**Vorgang:** slice-118
**Fund:** §3 führte `ProvisioningFixture.kt` nicht in der Dateitabelle, obwohl der Diff sie ändert, und die Tabelle
„Fälle je Zusage“ nannte vier Fälle bei fünf Tests (Verifikation V-1). Dazu zählte §3 „beide Aufrufe“ von
`Revocations.goal`, die Mutationstabelle belegte nur den in `plan` (Review F-3). Die Closure berichtigte beide Tabellen.
