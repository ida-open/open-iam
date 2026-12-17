**Vorgang:** slice-346
**Fund:** Die Test-Fixture speicherte gleiche Objektkennungen in mehreren Mandanten und erzeugte Aktivierungsaufträge
  für unveränderte Regelsätze. Die Ereignis-Fixture verwendete eine Ereigniskennung für verschiedene Änderungen.
  Die Nachschau fand eine leere Snapshot-Version in gespeicherten Person- und Team-Zeilen. Die Fälle verwenden
  eigene Objekt- und Ereigniskennungen, fachlich verschiedene Stände und kanonisch abgeleitete Snapshot-Versionen.
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-1, F-2 und F-5,
  [Nachschau](../../../../done/wave-011-testabdeckung/archive.zip) N-1,
  [Verifikation](../../../../done/wave-011-testabdeckung/archive.zip) „Nachschau“.
