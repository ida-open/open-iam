# Ein Fehler zeigt sich allein im Hauptbaum, nicht im Worktree des Laufs

**Sub-Area:** `*`

Ein Werkzeug liest nicht versionierte oder ignorierte Dateien des Arbeitsbaums; der Worktree eines Laufs führt einen
Pfad in anderer Form als der Hauptbaum (etwa `.harness/state` als nicht ignorierte Verknüpfung statt als ignoriertes
Verzeichnis). Jeder Lauf im Worktree bleibt grün, der Fehler zeigt sich erst im Hauptbaum.
