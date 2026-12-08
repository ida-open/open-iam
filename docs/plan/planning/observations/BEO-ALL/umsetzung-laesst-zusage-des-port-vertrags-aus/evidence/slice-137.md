**Vorgang:** slice-137
**Fund:** `GrantPolicy` wertete `identity.active` nicht aus: eine Anfrage mit `active` falsch und passender Berechtigung
ergab `ALLOW`, obwohl `SPEC-382` Nr. 8 von jeder Umsetzung `DENY` verlangt (`POL-CT-05`). Behoben vor der Closure (Zeile
in `GrantPolicy`, Mutant rot an `GrantPolicyTest`, KDoc nennt die Zusage).
**Quelle:** [Review](../../../../done/wave-002-ports/archive.zip) F-3;
[Verifikation](../../../../done/wave-002-ports/archive.zip) F-3 gegen den Stand 4938ccd1.
