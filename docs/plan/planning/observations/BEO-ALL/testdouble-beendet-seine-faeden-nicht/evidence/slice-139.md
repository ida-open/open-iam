**Vorgang:** slice-139
**Fund:** Der Verbraucherfaden von `MemoryBroker` und der Engine-Faden endeten nie (57 Fäden nach drei Läufen, F-10);
  `MemoryObservability` mit `BLOCKS_WHEN_FULL` ließ den Faden von `OBS-CT-03` bis zum Ende der JVM stehen (V-6).
  Behoben vor der Closure (`close` je Double, `onClose` am Aufbau, Fadentest, Test zum vollen Puffer).
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-10;
  [Verifikation](../../../../done/wave-002-ports/archive.zip) V-6.
