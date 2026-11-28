# Belege zu ADR-0057

Abfrage vom 2026-11-28 (Netz erforderlich, schreibt nur `abfrage.out`).

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-java-version-von-micronaut/`](p1-java-version-von-micronaut/) | `abfrage.out`: verlangte Java-Version (`org.gradle.jvm.version`) in den Gradle-Modulbeschreibungen von `micronaut-context`, `micronaut-inject` und `micronaut-http-server-netty` in der Version 5.2.26 bei Maven Central, mit Adresse und SHA-256; Aufruf `run.sh` |

## Was nicht belegt ist

- Die verlangte Kotlin-Version: Der Hinweis des Herstellers zum Umstieg auf Micronaut 5 nennt Kotlin 2.3; eine Probe
  liegt nicht bei.
- Welche Java-Version Spring Boot verlangt; die Probe fragt allein Micronaut ab.
- Ob eine ältere Hauptversion von Micronaut mit Java 21 noch gepflegt wird.
