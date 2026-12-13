**Vorgang:** slice-411
**Fund:** Die Klasse „Gegenseite einer Lese-Regel ohne die Eingabe, die sie freistellen soll“ kehrte über drei Läufe
  wieder: Review F-1 bis F-3 (Ziel-Bedingung, `path` einer Regel, Teile unter einem Knoten), Nachschau F-5 (`identityId`
  ohne Wert von `issuer`, `call` ohne Wert von `caseId`) und Verifikation V-1 (`assignedTo` nur mit Wert von
  `permissions`). Die Matrix führte je Lese-Regel den Stand „ohne Wert, liest nicht“, nicht die Nachbarbeziehung
  „mit Wert, liest, neben einem Verstoß am Nachbarfeld“. Geschlossen für F-1 bis F-3; die vollständige Abdeckung für
  den Prüffall und die Regeln übernimmt slice-433.
**Quelle:** [Review](../../../../../../reviews/2026-12-13-slice-411-review.md) F-1 bis F-3, F-5;
  [Verifikation](../../../../../../reviews/2026-12-13-slice-411-verifikation.md) V-1.
