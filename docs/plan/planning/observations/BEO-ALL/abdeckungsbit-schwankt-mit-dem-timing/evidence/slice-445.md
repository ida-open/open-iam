**Vorgang:** slice-445
**Fund:** Bei den Läufen des Zweigs (`make gates`, `make test`) änderte sich in
  `stempel/test-blf-testing-jdk21.abdeckung` je Lauf eine Zeile der Klassen `MemoryProcessEngine` und `MemoryLocks`
  bei gleichem Eingang; der Koordinator beobachtete es zweimal. Der Slice ändert `blf-testing` nicht; behalten wurde die
  committete Messung.
**Quelle:** Auftrag der Closure von slice-445 (Beobachtung des Koordinators); Regel in
  `.claude/commands/implement-slice.md` Schritt 18 (Messdatei bei gleichem Stempel).
