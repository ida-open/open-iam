**Vorgang:** slice-414
**Fund:** Der Faden von `OBS-CT-03` (`Background`, gestartet über die Uhr) läuft nach `close` seine Schleife
  (`2 * CAPACITY + 1` Durchläufe je fünf Signale) zu Ende; `MemoryObservability` beendet ihn mit `close` nicht, und der
  Fall musste neben diesem Faden zählen (Plan §3 „Ursache“). Geändert ist die Zählung (nach `close` zählt kein Aufrufer
  mehr), nicht das Beenden des Fadens; der Fall liest den Faden nicht mehr als gehaltenen Aufrufer.
**Quelle:** [Plan](../../../../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
§3 „Ist-Zustand“ und „Ursache“; [Review](../../../../../../reviews/2026-12-14-slice-414-review.md) R4.
