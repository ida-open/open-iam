# MR-002 — Dokumentation nach Zielgruppe

- **Datum:** 2026-11-24
- **Geltungsbereich:** die Verzeichnisse unter `docs/` mit Dokumentation für Leser, `docs/user/`,
  `docs/developer/`, `docs/maintainer/` und `docs/referenzanwendung/`
- **Ersetzt-Baseline-Regel:** [`grundlagen-harness-dateien.md`
  §Verzeichniskonvention](../../.harness/baseline/v6.18.1/regelwerk/grundlagen-harness-dateien.md#verzeichniskonvention)
- **Adaption:** Die Dokumentation neben Spezifikation, ADRs und Planung liegt nach Zielgruppe: `docs/user/` für die
  Anwender des Frameworks, `docs/developer/` für die Entwickler des Frameworks, `docs/maintainer/` für die Betreuer
  des Frameworks und `docs/referenzanwendung/` für die Beispielimplementierung (Chart, Werkzeuge, Pins und Lieferkette
  der Referenzanwendung). `docs/developer/` und `docs/maintainer/` tragen bis zum ersten Dokument nur eine
  `.gitkeep`. In den ersten drei steht nur, was das Framework betrifft; kein Werkzeug und keine Plattform der
  Beispielimplementierung. Alle Verzeichnisse gehören zum Rang 6 der Quellenordnung (Operativ-Doku) und tragen keine
  Anforderungen. Die Dokumentation der Beispielimplementierung zieht zu deren Code um, sobald die Spezifikation ein
  Modul dafür benennt.
- **Begründung:** Eine Anleitung, die Framework und Beispielimplementierung mischt, lässt den Benutzer des Frameworks
  Werkzeuge der Beispielimplementierung für Vorgaben halten. Die Baseline führt `docs/user/*` als einziges Verzeichnis
  dieser Art und kennt die Trennung nach Zielgruppe nicht.
- **Auflösungs-Trigger:** Die Spezifikation benennt ein Modul der Referenzanwendung; ihre Dokumentation zieht dann zu
  dessen Code. Die Aufteilung nach Zielgruppe bleibt.
