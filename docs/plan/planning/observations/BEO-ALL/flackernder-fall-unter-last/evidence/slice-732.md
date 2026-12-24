**Vorgang:** slice-732
**Fund:** Gegenstück zur Beobachtung: Zwei Fälle des Keycloak-Connectors waren rot, der eine unter Last, der andere
  selten, und die Ursache lag im geprüften Code. `UnneededText` meldete sein Ergebnis vor dem Abschluss der Antwort,
  und `Transport.classified` erkannte den verpackten Fehler einer Gegenstelle ohne TLS nicht (2 bis 6 von rund 18000
  Aufrufen). Nachgestellt unter Last, behoben und mit Fällen ohne Last belegt (V-2, V-8).
**Quelle:** §3 und §7 des Plans; [Nachschau](../../../../../../reviews/2026-12-24-slice-732-nachschau-tls.md).
