# Belege zu ADR-0057

P1: Abfrage vom 2026-11-28 (Netz erforderlich, schreibt nur `abfrage.out`). P2: Lauf vom 2026-12-03 (Docker und Netz,
schreibt nur `ausgabe.txt`).

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-java-version-von-micronaut/`](p1-java-version-von-micronaut/) | `abfrage.out`: verlangte Java-Version (`org.gradle.jvm.version`) in den Gradle-Modulbeschreibungen von `micronaut-context`, `micronaut-inject` und `micronaut-http-server-netty` in der Version 5.2.26 bei Maven Central, mit Adresse und SHA-256; Aufruf `run.sh` |
| P2 | `gradle@sha256:eac075c62b05b8129307dace8bdfd5da4e7c9c87ef0fc896324ef1608bab8742` (Gradle 9.9.3, JDK 25.0.5.1) und `gradle@sha256:6ff88c00498d0330eb2b2c23087cbcff90b12a2c5ac07c80ad55c1fe4de0d36a` (JDK 21.0.13.1), `alpine@sha256:f59abe656b692d901e184be3445e084786602108599d2a51d229c0f5a48c71bf` (räumt das Arbeitsverzeichnis); Micronaut 5.2.26, Spring Boot 4.2.0, KSP 2.3.15, Kotlin 2.3.21 und 2.4.21 (Maven Central, Gradle-Plugin-Portal) | [`p2-micronaut-und-laufzeiten/`](p2-micronaut-und-laufzeiten/) | `ausgabe.txt`: Micronaut mit Kotlin und KSP: Reihenfolge von `StartupEvent`, HTTP-Server und `ServerStartupEvent`, Verhalten bei einem Fehler in beiden Ereignissen (A); Übersetzen und Starten je Achse von JDK 21 und 25 und Kotlin 2.3.21 und 2.4.21 für Micronaut und Spring Boot (B); Aufruf `run.sh` |

## Was P1 nicht belegt

- Die verlangte Kotlin-Version: Der Hinweis des Herstellers zum Umstieg auf Micronaut 5 nennt Kotlin 2.3; eine Probe
  liegt nicht bei.
- Welche Java-Version Spring Boot verlangt; die Probe fragt allein Micronaut ab.
- Ob eine ältere Hauptversion von Micronaut mit Java 21 noch gepflegt wird.


## Was P2 zeigt

- `initialize` hängt bei Micronaut am `StartupEvent`: Es kommt, bevor der HTTP-Server Verbindungen annimmt; das
  `ServerStartupEvent` kommt danach.
- Ein Fehler in einem der beiden Ereignisse bricht den Start ab: `Micronaut.run` meldet „Error starting Micronaut
  server“ und beendet den Prozess mit Exit 1; der Aufrufer von `Micronaut.run` erhält weder eine Ausnahme noch eine
  Rückkehr.
- Die Verarbeitung der Annotationen für Kotlin ist KSP (`micronaut-inject-kotlin`); sie läuft mit Kotlin 2.3.21 und
  2.4.21 auf JDK 25. Der HTTP-Server braucht zusätzlich einen JSON-Anbieter (`micronaut-jackson-databind`), sonst
  scheitert der Start mit `DependencyInjectionException`.
- Micronaut 5.2.26 trägt allein JDK 25: Mit Gradle 9.9.3 auf JDK 21 scheitert schon das Auflösen („only compatible
  with JVM runtime version 25 or newer“). Spring Boot 4.2.0 übersetzt und startet auf allen vier Achsen (JDK 21 und
  25, Kotlin 2.3.21 und 2.4.21).

## Was P2 nicht belegt

- Maven und kapt: Die Probe baut mit Gradle und KSP.
- Das `START-E2E` einer Integration; die Probe startet allein eine Minimalanwendung ohne die Integration des
  Frameworks.
- Eine andere Version von Micronaut, Spring Boot oder KSP.
- Spring Boot mit Webserver oder den Start eines Spring-Kontexts mit Fehler im Ereignis.
