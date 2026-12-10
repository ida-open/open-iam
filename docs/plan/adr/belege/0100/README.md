# Belege zu ADR-0100

Die Probe, auf die sich [ADR-0100](../../0100-jacoco-artefakte-allein-agent-und-core.md) in ihrer Fitness Function
stützt: Gradle löst ohne Netz und mit strenger Prüfung gegen `gradle/verification-metadata.xml` des Repos je eine
JaCoCo-Koordinate auf.

| Probe | Skript | Protokoll | Stand und Umgebung | Ergebnis |
|---|---|---|---|---|
| Auflösung je Artefakt | [`run.sh`](run.sh) | [`run.log`](run.log) | 2026-12-10, Linux x86_64, Stand im Protokoll; Gradle aus dem Wrapper des Repos, JDK 21 und Gradle-User-Home aus der Verknüpfung, die `.viper.sh` anlegt; ohne Docker, ohne Netz | `agent` und `core` Exit 0; `report` und `ant` Exit 1 mit „Dependency verification failed“ |

Das Skript baut ein leeres Projekt außerhalb des Repos und fasst keine Datei des Repos an. Im Cache lagen alle fünf
JaCoCo-Module, `ant` und `report` aus dem Erkundungslauf der [ADR-0099](../0099/README.md); die Abweisung kommt damit
aus der Prüfung gegen die Metadaten, nicht aus einem fehlenden Download.

Änderung beim Ablegen: Das Skript filtert die Zeile „Open this report …“ aus dem Protokoll, weil sie den Pfad des
Arbeitsverzeichnisses nennt, dazu Leerzeilen und die Hinweise von Gradle ohne Befund. Der Bericht, den Gradle dabei
schreibt, liegt nicht bei.

Nicht gemessen: ein Lauf über `make test` mit einem Task, der `org.jacoco.report` oder `org.jacoco.ant` bezieht.
