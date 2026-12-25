**Vorgang:** slice-785
**Fund:** Ein Probelauf von `AuftragsdurchsatzMessung` brach mit `OPERATOR_BINDING_INVALID` ab, weil zwei Mandanten
  dieselbe `SecretRef` trugen; das Programm endete danach nicht von selbst. Behoben in `f9c26e8d8`: Exit 1 nach einer
  Ausnahme und spätestens nach 30 Minuten.
**Quelle:** Commit `f9c26e8d8`.
