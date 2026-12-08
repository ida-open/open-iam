**Vorgang:** slice-139
**Fund:** Der Fall `OBS-CT-01` setzte `result` als Attribut des `SpanStart` und beendete den Span mit einem anderen
  Ergebnis; ein Empfänger, der Attribute und Ergebnis nicht trennt, sähe einen Schlüssel mit zwei Werten, das Double
  verdeckte es. Behoben vor der Closure (`spanAttributes` ohne `result`); keine Mutation eines Adapters belegt den
  Fall unter dieser Form (§6).
**Quelle:** [Verifikation](../../../../done/wave-002-ports/archive.zip) V-4.
