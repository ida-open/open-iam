# Messprogramm endet nach einer Ausnahme nicht

**Sub-Area:** `*`

Ein Messprogramm startet Fäden oder eine Komposition. Scheitert sein Hauptfaden, halten die übrigen Fäden die JVM am
Leben; der Lauf meldet weder Ergebnis noch Exit, und wer auf ihn wartet, wartet ohne Ende.
