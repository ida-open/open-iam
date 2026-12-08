**Vorgang:** slice-102
**Fund:** Die Spezifikation sagte zu, der Connector bilde den Tag des Versuchs aus `Clock`, ohne dass der Port
  `ProvisioningTarget` ihn führte (Review F-1, Nachschau B-2); nach der Korrektur (`TargetRef.runDate`) blieb die
  Zone je Mandant ohne Weg zum Connector, solange er sie selbst bilden sollte (Verifikation V-1). Das Framework bildet
  `runDate` jetzt je Aufruf und gibt es im `TargetRef` mit; ob jede Konstruktion von `TargetRef` in den Verträgen der
  anderen Ziele es nachzieht, hat kein Bericht gelesen.
**Quelle:**
  [Review](../../../../done/wave-002-ports/archive.zip) F-1;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) V-1.
