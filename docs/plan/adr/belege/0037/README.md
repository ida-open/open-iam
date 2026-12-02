# Belege zu ADR-0037

Probe zu [ADR-0037](../../0037-aufbau-der-referenzanwendung.md) Nr. 9: Sieht ein laufender Container den Tausch einer
Datei per Umbenennen auf dem Host?

| Probe | Skript | Ausgabe | Image |
|---|---|---|---|
| Datei einzeln eingebunden gegen Verzeichnis eingebunden | [`tausch.sh`](tausch.sh) | [`tausch.txt`](tausch.txt) | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f` |

Ergebnis am 2026-12-02 auf w3 mit Docker 29.10.1: Die einzeln eingebundene Datei zeigt nach dem Umbenennen weiter den
alten Inhalt, das eingebundene Verzeichnis den neuen. Die Werte sind Platzhalter.

Nicht geprüft: dass Compose ein Secret mit `file:` als einzelne Datei einbindet, Kubernetes (Secret als Volume mit und
ohne `subPath`) und Secrets im Swarm-Modus; die ADR nennt sie als Annahme ohne Fundstelle.
