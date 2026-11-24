# MR-002 — Dokumentation nach Zielgruppe

- **Datum:** 2026-11-24
- **Geltungsbereich:** `docs/user/`, `docs/developer/` und `docs/maintainer/`
- **Ersetzt-Baseline-Regel:** [`grundlagen-harness-dateien.md`
  §Verzeichniskonvention](../../.harness/baseline/v6.18.1/regelwerk/grundlagen-harness-dateien.md#verzeichniskonvention)
- **Adaption:** Die Dokumentation neben Spezifikation, ADRs und Planung liegt nach Zielgruppe in drei Verzeichnissen:
  `docs/user/` für die Benutzer des Frameworks, `docs/developer/` für die Entwickler (dort auch die Beispiele der
  Beispielimplementierung, etwa das Chart für Kubernetes mit Helm) und `docs/maintainer/` für die Betreuer des Projekts
  (dort auch die Werkzeuge, Pins und Lieferkette der Beispielimplementierung). In `docs/user/` steht nur, was ein
  Benutzer des Frameworks braucht; kein Werkzeug und keine Plattform der Beispielimplementierung. Alle drei
  Verzeichnisse gehören zum Rang 6 der Quellenordnung (Operativ-Doku) und tragen keine Anforderungen.
- **Begründung:** Eine Anleitung, die Framework und Beispielimplementierung mischt, lässt den Benutzer des Frameworks
  Werkzeuge der Beispielimplementierung für Vorgaben halten. Die Baseline führt `docs/user/*` als einziges Verzeichnis
  dieser Art und kennt die Trennung nach Zielgruppe nicht.
- **Auflösungs-Trigger:** permanent.
