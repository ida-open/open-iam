**Vorgang:** slice-408
**Fund:** Zweimal im selben Slice, je MEDIUM und merge-blockierend: Der Satz zu E5 in `SPEC-357` Nr. 5 sagte ohne
  Bedingung zu, der übernommene Stand gelte nach der Rückkehr zu `ACTIVE` ohne erneute Übergabe; `AdoptOperatorBindings`
  hält das nur, wenn in der Sperre keine Übergabe scheiterte und die Instanz nicht neu startete (F-1). Der Satz zu E9
  nannte ein Quellprofil unter jeder vorbehaltenen Kennung einen Programmfehler; `OperatorBindingValidation` weist
  allein `csv`, `successfactors` und eine Kennung ab, die nichts nennt (F-2). Behoben in der Spezifikation; danach
  las die Verifikation alle elf neuen Sätze mit ihren Quantoren gegen ihre Codestelle, ohne weiteren Treffer.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-408-review.md) F-1 und F-2 samt Nachschau,
  [Verifikation](../../../../../../reviews/2026-12-13-slice-408-verifikation.md) „Stichprobe der Klasse“.
