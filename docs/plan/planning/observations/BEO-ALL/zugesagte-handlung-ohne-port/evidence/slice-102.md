**Vorgang:** slice-102
**Fund:** Die Spezifikation sagte zu, der Connector bilde den Tag des Versuchs aus `Clock`, ohne dass der Port
  `ProvisioningTarget` ihn führte (Review F-1, Nachschau B-2); nach der Korrektur (`TargetRef.runDate`) blieb die
  Zone je Mandant ohne Weg zum Connector, solange er sie selbst bilden sollte (Verifikation V-1). Das Framework bildet
  `runDate` jetzt je Aufruf und gibt es im `TargetRef` mit; ob jede Konstruktion von `TargetRef` in den Verträgen der
  anderen Ziele es nachzieht, hat kein Bericht gelesen.
**Quelle:**
  [Review](../../../../../../reviews/2026-12-03-slice-102.md) F-1;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-102-verifikation.md) V-1.
