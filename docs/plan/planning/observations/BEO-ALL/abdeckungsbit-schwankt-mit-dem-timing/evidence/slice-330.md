**Vorgang:** slice-330
**Fund:** In `stempel/test-blf-testing-jdk21.abdeckung` kippte das Bit der Klasse
  `io/github/pt9912/openiam/blf/testing/Background` zwischen zwei Läufen (R2-3, INFO). Kein Befund am Slice:
  [ADR-0099](../../../../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) nimmt Schwankung
  der Ausführungsdaten an, der `PASS`-Stempel hängt am Eingang, und `blf-testing` ist `testkit` ohne Untergrenze. Der
  Slice committete die Messdatei nicht.
**Quelle:** [Nachschau](../../../../../../reviews/2026-12-11-slice-330-code-r2.md) R2-3.
