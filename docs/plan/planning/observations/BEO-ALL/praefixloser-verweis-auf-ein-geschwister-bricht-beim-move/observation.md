# Ein präfixloser Verweis auf ein Geschwister, das kein Slice ist, bricht beim Move

**Sub-Area:** `*`

Ein Slice-Plan verweist präfixlos auf eine Datei im selben Lifecycle-Verzeichnis, die kein Slice ist (etwa
`roadmap.md` unter `in-progress/`). `make slice-mv` hängt ausgehend nur präfixlose `slice-`-Ziele um
(`tools/harness/slice-mv.sh`, Kopfkommentar); nach dem Move zeigt der Verweis ins Leere, und erst `make docs-check`
meldet es.
