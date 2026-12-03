**Vorgang:** slice-007
**Fund:** Der erste Lauf von `p6` (Kafka-Client) brach nach dem Anlegen der Topics ohne Meldung ab; abgelegt ist die
  Ausgabe des zweiten. README, Skript und Plan nannten den Abbruch nicht, `SPEC-430` Nr. 5 und Nr. 8 stützen sich auf
  den
  zweiten Lauf (Verifikation V-1, MEDIUM); `p3` legt dagegen `ausgabe-lauf1.txt` ab. Benannt sind der Abbruch und die
  Überlappung mit `0030/p2` seither im README von P6, die Ursache bleibt offen.
**Quelle:** [Verifikation slice-007](../../../../../../reviews/2026-12-03-slice-007-verifikation.md) V-1, V-6.
