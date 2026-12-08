**Vorgang:** slice-228
**Fund:** Die erste Build-Allowlist wies Produktionskanten aus erfassten Modulen ab. Die Referenzanwendung
lag außerhalb dieser Prüfung und konnte die Produktionsvariante des internen Testprojekts auflösen.
Die Nacharbeit prüft eingehende Projektabhängigkeiten bei der Gradle-Konfiguration des Hauptbuilds.
Eine zusätzlich eingetragene Referenzkante bricht den Testaufruf vor der Stempelplanung ab.
**Quelle:** [Code-Review F-1](../../../../done/wave-002-ports/archive.zip)
und [Nachreview](../../../../done/wave-002-ports/archive.zip).
