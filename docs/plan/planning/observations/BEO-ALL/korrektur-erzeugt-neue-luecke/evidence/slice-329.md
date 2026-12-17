**Vorgang:** slice-329
**Fund:** Die Korrektur zu F-5 (KDoc schrieb `SPEC-308` Nr. 1 b) „null statt Wurf“ zu) ließ den Fall bei
  `assertNull` und bestritt die Zusage nur im KDoc (R2-2); die zweite Korrektur räumte die Erwartung aus dem Ist offen
  ein (V-3), erst die dritte ließ `null` und Wurf zu. Zeilen, die die Korrektur nach dem ersten Review unter „Grün
  geblieben“ ergänzte, nannten ihre Stelle ungenau: leere optionale Liste ohne die drei Aufrufstellen (R2-1),
  „nicht mutierbar“ für eine mutierbare, nicht erreichte Stelle (R2-4).
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-5;
  [Nachschau](../../../../done/wave-011-testabdeckung/archive.zip) R2-1, R2-2, R2-4;
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) V-3;
  [zweite Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) (Ausgang V-3).
