**Anker:** `slice-239` §7, `PSEUDO-E2E-006.20` und `SPEC-300` Nr. 3.

**Fund:** Eine verfrühte Abfrage der Identitätszuordnung liefert denselben Fehlercode wie die Abweisung vor der
Abfrage. `PSEUDO-E2E-006.20` liest im offiziellen Speicheraufbau den Zugriffszähler. Eine Gegenprobe führt die
Abfrage aus und liefert weiter `TENANT_CONTEXT_MISSING`. Eine Positivkontrolle belegt, dass die Zählung anspricht.

**Grenze:** Ohne optionale Lesesicht prüft das Orakel Ergebnis und Zustand und benennt den unbeobachteten Zugriff
im Teil-Vermerk. Die produktive Prüfung des Verwaltungspfads trägt `wave-005-iam`.
