# Belege zu ADR-0042

Lauf vom 2026-11-26.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `eclipse-temurin:21-jre@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` | [`p1-pakete-eines-basis-images/`](p1-pakete-eines-basis-images/) | `inhalt.out`: Distribution, Zahl der Pakete, Lizenzdateien mit Nennung von GPL, GPL-Angaben ausgewählter Pakete, Lizenzdateien der JVM |

## Was nicht belegt ist

- Eine Nennung von GPL in einer Lizenzdatei sagt nicht, dass das ganze Paket unter GPL steht; die Probe liest keine
  Lizenzfelder je Datei aus und ersetzt keine Lizenzprüfung.
- Andere Basis-Images (schlanke oder ohne GNU-Werkzeuge) sind nicht untersucht.
- Rechtliche Aussagen zu den Pflichten bei der Weitergabe belegt die Probe nicht.
