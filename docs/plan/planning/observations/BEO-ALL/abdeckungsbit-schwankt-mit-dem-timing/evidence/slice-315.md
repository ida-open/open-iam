**Vorgang:** slice-315
**Fund:** Beim Push von `main` nach der Closure (Stand `b63020241`) endeten zwei Läufe von `make gates` mit Exit 0, und
  der Push wurde trotzdem abgewiesen. Beide Läufe zogen dieselbe Stichprobe, `test-blf-security-jdk25` und
  `test-referenzanwendung-jdk21`: Die Wahl folgt dem Hash des Arbeitsbaums und bleibt auf demselben Stand gleich
  (`SPEC-513` Anm. 8 Nr. 6). Die Messdatei der Referenzanwendung wich bei gleichem Eingang ab (Meldung des
  Koordinators: zwei bis fünf Klassen mit Nebenläufigkeit, etwa `PostgresConnectionPool` und `ArchiveTransport`). Der
  Gate-Nachweis deckt den Baum mit der neuen Messdatei; stellt man die committete wieder her, wie es Schritt 18
  verlangt, passt der Nachweis nicht mehr. Die Regel und der Pre-Push-Hook schließen sich hier aus.
**Quelle:** Meldung des Koordinators vom 2026-12-22; die Stichprobe nennen die Protokolle beider Läufe (18:16 und
  18:20). Träger der Entscheidung ist slice-486.
