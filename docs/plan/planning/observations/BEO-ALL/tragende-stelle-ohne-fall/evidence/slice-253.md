**Anker:** `slice-253` §7 und SPEC-441 Nr. 7.

**Fund:** Die gemeinsame Leseseite führt dieselben Ereignisse, wenn die Archivgrenze nicht fortgeschrieben wird.
Die getrennte SQL-Probe liest die gespeicherte Grenzsequenz. Die Gegenprobe ohne Fortschreibung liefert dort `null`.

**Nachweis:** [Verifikation](../../../../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md).
