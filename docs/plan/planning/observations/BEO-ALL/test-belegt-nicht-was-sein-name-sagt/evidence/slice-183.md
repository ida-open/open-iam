**Vorgang:** slice-183
**Fund:** `HelpersVisibilityTest` führt einen Fall „ContractCase ist eine oeffentliche Klasse“, der nicht rot werden
  kann (Kotlin übersetzt `internal class` zu einer öffentlichen JVM-Klasse), und die KDoc sagte, ein Modifikator
  `internal` färbe den Test rot (Review F-7). Behoben: die KDoc nennt, was nur für Funktionen gilt.
**Quelle:** [Review](../../../../../../reviews/2026-12-04-slice-183.md) F-7.
