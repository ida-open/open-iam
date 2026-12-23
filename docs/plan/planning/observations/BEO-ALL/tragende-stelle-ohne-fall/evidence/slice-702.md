**Vorgang:** slice-702
**Fund:** Zeigte der Eintrag eines Satzes in `SATZ_LAUF` auf ein anderes Laufskript, blieb `stempel-probe.sh` grün; der
  Satz stempelte dann das Grün des falschen Skripts. Behoben im Slice (`e5b372784`). Die im Plan genannte Mutation zu
  F-1 blieb ebenfalls grün, weil eine zweite Absicherung sie verdeckt; der Plan nennt jetzt beide Teile.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-23-slice-702-verifikation.md) V-1 und V-2.
