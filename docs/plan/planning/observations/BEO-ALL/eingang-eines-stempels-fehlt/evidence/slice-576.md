**Vorgang:** slice-576
**Fund:** Der Gradle-Wrapper übernimmt `systemProp.*` aus der `gradle.properties` neben `gradlew`; die Datei fehlte in
  den Eingängen von `fixtures-integration-probe` und des schon gestempelten `fixtures-solid-check`. Mit einem falschen
  Wert endete das Skript mit Exit 2, der Satz meldete weiter `uebernommen PASS`. Gefunden mit `strace`, nicht beim
  Lesen der Skripte. Geschlossen in `b8f9dd34d` und `d8c5c1214` mit Fällen in `make stempel-probe`; für andere
  Einheiten bleibt das Risiko offen.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-22-slice-576-code-review.md) F-1;
  [Nachschau](../../../../../../reviews/2026-12-22-slice-576-code-nachschau.md).
