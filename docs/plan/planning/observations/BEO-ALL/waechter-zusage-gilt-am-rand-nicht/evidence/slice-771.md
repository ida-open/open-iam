**Vorgang:** slice-771
**Fund:** Die Prüfung, ob ein Skript die Transaktion beendet, hing an einem festen Namen des Sicherungspunkts; ein
  Skript, das nach dem `COMMIT` denselben Namen setzte, blieb unerkannt. Behoben mit einem zufälligen Namen je Aufruf
  (`fd858c743`).
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-25-slice-771-verifikation.md) V-1.
