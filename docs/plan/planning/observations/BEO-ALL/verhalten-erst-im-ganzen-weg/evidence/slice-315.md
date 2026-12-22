**Vorgang:** slice-315
**Fund:** Zwei Folgen der Wiederanwendung am Start zeigte erst `make e2e-embedded` an der Closure. Der Aufbau ohne
  Typregister startete mit einem Mandanten nicht mehr, weil sein Bestandsspeicher den Archivrückstand nicht lesen
  konnte, ein Fehler im Hauptcode (`0761eb242`, seither Zelle S-9 in `make test`). Und ein Fall zählte einen Rollback
  aus dem Start mit, sobald frühere Testklassen einen Vermerk in der gemeinsamen Ablage hinterlassen hatten; allein
  gefahren blieb er in 40 Wiederholungen grün (`40efad430`).
**Quelle:** [Nachschau D](../../../../../../reviews/2026-12-22-slice-315-code-nachschau-d.md), Antworten 1 und 3;
  Closure-Notiz von slice-315, §7.
