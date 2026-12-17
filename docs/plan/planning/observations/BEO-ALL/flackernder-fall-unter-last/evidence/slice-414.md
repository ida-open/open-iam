**Vorgang:** slice-414
**Fund:** Die Ursache der Funde an `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer des
  Testdoubles mehr“ (slice-401, slice-361, slice-449) lag in der Zählung von `MemoryObservability`, nicht in der
  Wandzeit: Das Double zählte jeden Durchlauf von `offer` für die Dauer seines Durchlaufs, auch den Faden von
  `OBS-CT-03` nach `close`, und das zweite Lesen von `blocked()` traf einen solchen Durchlauf (Sonde mit 800 Aufbauten
  unter Last: 2 und 4 Treffer, keiner davon ein vor `close` gehaltener Aufrufer). Der Fund `[0, 0, 1, 0]` selbst ist
  nicht reproduziert: 1600 Aufbauten ohne falsche Bedingung. Der Fall zählt jetzt nur gehaltene Aufrufer und wartet auf
  `blocked() == 0`; zehn Läufe unter Last waren grün, belegen aber nichts (Mechanismus und Mutationen M1 bis M6 tragen).
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) R4;
[Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) „DoD je Zeile“ Nr. 1 und 2c.
