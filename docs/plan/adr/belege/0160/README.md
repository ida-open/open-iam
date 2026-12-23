# Belege der ADR-0160

Proben der [ADR-0160](../../0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md), gelaufen am 2026-12-22 in
einem eigenen Klon mit den gepinnten Werkzeugen des Repos (Gradle 9.9.3, JDK 21.0.13.1 und 25.0.5.1, Kotlin nach
`gradle/libs.versions.toml`). Kein Image. Auf dem Rechner lief daneben fremde Arbeit, darunter bis zu zwei Läufe von
`make`; die Sekunden sind deshalb Anhaltswerte, keine Schwelle.

| Datei | Inhalt |
|---|---|
| `probe.sh` | Fünf Läufe von `tools/repo/gradle.sh test` mit `tools/repo/coverage-check.sh` danach: alter Stand frisch, neuer Stand auf dem `build/` des alten, neuer Stand frisch, zweimal derselbe Stand mit derselben Stichprobe |
| `probe.txt` | Ausgabe von `probe.sh` |
| `messdatei.txt` | geänderte Zeilen der Messdatei `test-referenzanwendung-jdk21` nach den Läufen 3, 4 und 5 |
| `gegen.sh` | Übersetzung allein (`gradlew classes`), je mit `kotlin.incremental` an und aus: alter Stand frisch, neuer Stand darauf, noch einmal ohne Änderung, neuer Stand frisch; vergleicht die Prüfsummen aller Klassendateien aus `build/classes/*/main/` |
| `gegen.txt` | Ausgabe von `gegen.sh`; die Meldungen „Ungültige Zahl“ von `printf` (Dezimalpunkt in deutscher Umgebung) sind entfernt, die ganzen Sekunden stimmen |
| `altbestand.sh` | Inkrementell erzeugtes `build/`, darüber stufenweise: `kotlin.incremental=false`, dann Java nicht inkrementell, dann die Einstellung als `inputs.property` beider Tasks, zuletzt frisch; ohne `-Pkotlin.incremental` |
| `altbestand.txt` | Ausgabe von `altbestand.sh` |
| `bytecode.txt` | Ausschnitt aus `javap -c` von `RecalculationPreparation`, Lauf 2 gegen Lauf 3 |

Alter Stand ist `7850d3dad`, neuer Stand `b049d1788`. Die Pfade in den Skripten nennen das Arbeitsverzeichnis der Probe
unter `/tmp`; nicht abgelegt sind die Klassendateien und die vollen Protokolle.

## Befund zu B: Übersetzung

- Lauf 2 (neuer Stand auf dem `build/` des alten) endet bei `make test` mit Exit 0 und bei der Auswertung mit Exit 2:
  drei Befunde `fremde-kennung`, alle für `RecalculationPreparation` in `blf-engine` (Messdatei `816e4bd86c4714ad`,
  übersetzt `fe12b327f6b303db`). Die Quelle dieser Klasse ist in beiden Ständen gleich.
- Lauf 3 (frisch) übersetzt sie mit der Kennung der Messdatei, Exit 0. Von 3855 Klassendateien weicht allein diese ab.
- Der Unterschied liegt im Bytecode: Die frische Übersetzung hält zwei lokale Variablen in `Ref$ObjectRef` und
  `Ref$IntRef`, die inkrementelle in einfachen lokalen Variablen.

- Gegenprobe, Übersetzung allein: Mit inkrementellem Kotlin weicht zwischen benutztem und frischem `build/` eine von
  3893 Klassendateien (Kotlin und Java) ab, ohne ihn keine. Frisch übersetzt ergeben beide Einstellungen dieselben
  Dateien; die eingecheckten Kennungen gelten also weiter. Java-Hauptquellen sind zwischen beiden Ständen unverändert,
  über ihre inkrementelle Übersetzung sagt die Probe nichts.

| Schritt (Sekunden, je ein Lauf) | inkrementell | nicht inkrementell |
|---|---|---|
| alter Stand frisch | 159 | 111 |
| neuer Stand auf altem `build/` | 80 | 101 |
| ohne Änderung | 17 | 21 |
| neuer Stand frisch | 103 | 131 |

## Befund zum Altbestand

- `kotlin.incremental=false` in `gradle.properties` löst allein schon die Kotlin-Übersetzung der Projekte neu aus;
  `RecalculationPreparation` ist danach wie frisch. Welcher Eingang des Tasks das bewirkt, ist nicht untersucht.
- Der Java-Task bleibt mit `options.isIncremental = false` aktuell und läuft erst mit `inputs.property`.
- Die übrigen Abweichungen in `altbestand.txt` sind zwei Klassen aus `build-logic`, dessen Quelle die Probe selbst
  ändert (`Openiam_library_gradle`); Klassen der Projekte weichen ab der ersten Stufe nicht mehr ab.

## Befund zu A: Messung

Die Läufe 3, 4 und 5 fahren auf demselben Stand mit passendem Stempel dieselbe Stichprobe
`test-referenzanwendung-jdk21`, je `PASS` und mit gleichem Stempel. Jeder schreibt die Messdatei mit einer geänderten
Zeile neu, `Ed25519PublicPoint`; Lauf 3 weicht dabei von Lauf 4 und 5 ab. Die Klasse rechnet mit dem öffentlichen
Schlüssel; welche Zweige sie nimmt, hängt an seinem Wert.
