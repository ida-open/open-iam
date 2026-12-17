**Vorgang:** slice-342
**Fund:** Kopfkommentar und Sensor-Beschreibung von `make spec-abdeckung` sagten Exit 2 für ein scheiterndes
  Werkzeug zu; mehrere Schritte hatten kein `|| die` und endeten unter `set -e` mit 1, also als Befund (Review F-7,
  LOW). Geschlossen mit `|| die` an jedem Schritt, dem Beispiel `werkzeug_scheitert` und einer Mutation.
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-7.
