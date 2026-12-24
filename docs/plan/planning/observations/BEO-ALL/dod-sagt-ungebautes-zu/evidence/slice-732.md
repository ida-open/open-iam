**Vorgang:** slice-732
**Fund:** Der Liefer-Punkt zur Gegenstelle ohne TLS galt für jeden Klartext; gebaut ist er für eine Antwort in HTTP.
  Klartext, dessen erstes Byte einem TLS-Satz gleicht, bleibt verpackt ein Verbindungsabbruch. Behoben im Slice
  (`c76346247`).
**Quelle:** [Nachschau](../../../../../../reviews/2026-12-24-slice-732-nachschau-tls.md) N-1.
