# Das Werkzeug `make slice-mv` schreibt Commit-Nachrichten ohne Anforderungs- oder ADR-Kennung und ohne Co-Author-Zeile

**Sub-Area:** `*`

`make slice-mv` schreibt den Commit eines Lifecycle-Wechsels mit der Betreffzeile `slice-mv: <Datei> <von> -> <nach>`
und ohne Rumpf: Die Nachricht trägt allein die Kennung des Slice aus dem Dateinamen, keine `LH-*`- oder
`ADR-*`-Kennung nach `AGENTS.md` §5 Regel 1 und keine Co-Author-Zeile. Wer das Werkzeug fährt, schreibt die Nachricht
vor dem Push neu.
**Stand:** offen
