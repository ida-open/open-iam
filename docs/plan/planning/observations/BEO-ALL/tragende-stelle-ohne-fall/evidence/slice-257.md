# slice-257

PostgreSQL JSONB kann ein U+0000 in einem unverändert kodierten Textelement nicht halten.
Die produktive Textlistenprobe prüft Live-Wert, Historie, COLUMN-Treffer und wörtlichen
Marker. Eine gezielte Gegenprobe hängt den Adaptercodec aus und scheitert beim Speichern.

[Review](../../../../../../reviews/2026-12-08-slice-257.md).
