**Vorgang:** slice-347
**Fund:** Der Unit-Fake übergab schon einen Kotlin-Nullwert. Die reale BOOLEAN-Rundlaufprobe verwendete
  einen vorhandenen Wert. Der ergänzte PostgreSQL-Fall unterscheidet SQL-NULL von `false`. Die isolierte
  Variante mit ausgelassener `wasNull()`-Abfrage liefert `Bool(false)` anstelle von `null` und macht den Fall rot.
**Quelle:** [Review](../../../../../../reviews/2026-12-15-slice-347-review.md) F-5 und die Gegenprobe im Slice §3.
