**Vorgang:** slice-617
**Fund:** Der Beleg zu E5 „heutiger Pfadwert“ war rot, weil die Mutation bis `Long.MAX_VALUE` fragte und das Double mit
  `fromKey > toKey` abbrach, nicht weil O den heutigen Wert trug. Die Verifikation fuhr die Mutation neu; sie ist mit
  dem heutigen Pfadwert rot.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-23-slice-617-verifikation.md) V-2.
