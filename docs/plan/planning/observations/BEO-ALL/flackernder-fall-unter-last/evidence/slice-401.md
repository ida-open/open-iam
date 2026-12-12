**Vorgang:** slice-401
**Fund:** `EngineContractsTest` „voller Puffer“ fiel einmal unter Gate-Last, als die Wandzeit-Schranke von
  `ManualContractClock` 5 s betrug; ohne Last nie. Im Code ist kein Wettlauf sichtbar: Die Schranke misst die ganze
  Dauer eines Vorstellens, einschließlich der Arbeit der gestarteten Fäden, und wächst bei pollenden Doubles mit Frist
  geteilt durch Takt (Review F-4, INFO). Die Schranke steht seitdem auf 20 s; das vergrößert den Abstand zur Last,
  hebt die Kopplung nicht auf.
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-401-review.md) F-4.
