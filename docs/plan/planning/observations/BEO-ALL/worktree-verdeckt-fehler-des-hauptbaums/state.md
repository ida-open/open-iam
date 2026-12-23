**Stand:** verkörpert — `gradle.properties` und `build-logic/src/main/kotlin/openiam.library.gradle.kts`
· seit slice-486. Nach
[ADR-0160](../../../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 4
übersetzt der Build die Hauptquellen ohne Zustand einer früheren Übersetzung. Durchsetzung: `make coverage-check` weist
eine fremde Klassen-Kennung mit Exit 2 ab. Andere nicht versionierte Dateien des Arbeitsbaums deckt das nicht.
