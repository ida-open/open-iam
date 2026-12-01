# Belege zu ADR-0068

Probe vom 2026-12-01, ohne Netz; das Image muss lokal unter dem Digest liegen.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (`v0.24.0`) | [`p1-rolle-domain/`](p1-rolle-domain/) | `ausgabe.out`: Befunde von a-check für eine Schicht `kern` mit der Rolle `domain`, die einen Port über eine erlaubte Kante importiert (`core-impurity`), dazu ein IAM-Modul (`core-impurity`), und mit der Rolle `app` (`wrong-direction` allein für das IAM-Modul); Aufruf `run.sh` |

Den Baum der Probe legt `run.sh` in einem temporären Verzeichnis an und räumt ihn wieder ab; er liegt nicht bei. Die
Reihenfolge von Befundzeilen und Zusammenfassung in `ausgabe.out` folgt der Mischung von stdout und stderr und kann
zwischen Läufen wechseln.

## Was nicht belegt ist

- Die übrigen Annahmen aus [ADR-0014](../../0014-solid-und-architecture-fitness-functions.md) (Ausgabeform, Exit-Codes,
  Regelnamen, Lauf ohne Netz) am selben Stand; sie prüft der Lauf von `make architecture-check` und
  `make architecture-fixtures`, eine eigene Probe liegt hier nicht bei.
- Das Verhalten der Rollen `port` und `adapter` beim Import aus einer Schicht mit der Rolle `domain`.
