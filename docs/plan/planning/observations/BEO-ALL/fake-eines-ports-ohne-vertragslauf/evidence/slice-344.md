**Vorgang:** slice-344
**Fund:** `PruefSchluessel` in `AuditPruefBestand` war ein selbst geschriebener `AuditKeyProvider` ohne Lauf von
  `AuditKeyContract` und hätte `AKP-CT-01` nicht bestanden; alle Fälle der Prüfoperation und die Bindung von
  `AVR-SC-01` bis `-03` liefen über ihn (Review F-2, MEDIUM). Geschlossen: Die Schlüssel liegen im gebundenen Double
  `MemoryAuditKeys`, die Sicht `PruefSchluesselSicht` reicht an es weiter und spielt allein Fehler ein; die Mutation
  der eingespielten Nichtausführung ist rot (Verifikation V-M2).
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-2;
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-M2.
