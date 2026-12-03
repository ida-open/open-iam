**Vorgang:** slice-056
**Fund:** Der Ausfall des Providers (`SPEC-095` f) (2) Satz 2) hatte keinen Fall auf Auftragsebene: Verengen beider
  Fänge in `OrderProcessor` blieb grün (P1, P2; Review F-1). Dazu trug die Fitness-Zeile von
  [ADR-0037](../../../../../adr/0037-aufbau-der-referenzanwendung.md) „je Art“ nicht jede Art (Verifikation V-2).
  Fälle `ProviderAusfallTest` und Negativfälle je Art nachgezogen; die Dateirechte des Skripts (0600) hält kein Fall
  (F-10), hingenommen.
