**Vorgang:** slice-714
**Fund:** Das KDoc von `Transport.send` nannte jeden TLS-Fehler vor den Kopfzeilen `TRANSPORT_NOT_SECURED`; nach dem
  Senden ist der Ausgang unbekannt. Dass der Verbindungsaufbau in die Frist zählt, stand nicht da. Behoben im Slice.
**Quelle:** [Review](../../../../../../reviews/2026-12-24-slice-714-review.md) F-1.
