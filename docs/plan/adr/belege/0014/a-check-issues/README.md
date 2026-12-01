# Issue-Entwürfe an pt9912/a-check

Stand: 2026-12-01. Entwürfe zu den fehlenden Funktionen aus
[`../a-check-abdeckung/README.md`](../a-check-abdeckung/README.md) §6 (F1 bis F11), je Datei ein Issue. Angelegt werden sie erst nach Durchsicht und Freigabe, von genau einer Maschine.
Jedes Issue ist ohne dieses Repository verständlich: allgemeiner Anwendungsfall, kleiner Beispielbaum, Ist-Ausgabe von
a-check, Wunsch.

| Datei | Titel |
|---|---|
| `F01-bericht-json-junit.md` | Maschinenlesbarer Bericht: JSON und JUnit XML je Befund |
| `F02-ausnahmen-mit-ablauf.md` | Ausnahmen als Vertrag: ID, Owner, Begründung, Ablaufdatum |
| `F03-regel-id-je-kante.md` | Konfigurierbare Regel-ID je Kante und Quell-/Zielschicht in jeder Meldung |
| `F04-fqn-ohne-import.md` | Voll qualifizierte Namen ohne Import als Kante erkennen |
| `F05-kanten-aus-build-dateien.md` | Kanten aus Build-Dateien als Schichtkanten prüfen |
| `F06-zyklus.md` | Zyklen zwischen Schichten als eigene Regel |
| `F07-abdeckung-als-befund.md` | Abdeckung als Befund, auch für Dateien ohne Importe |
| `F08-ziel-bei-glob-mit-mittlerem-doppelstern.md` | Importziel auflösen, wenn der Schicht-Glob `**` in der Mitte hat |
| `F09-allow-und-blacklist-je-schicht.md` | Allowlist und Blacklist für Importe an jeder Schicht |
| `F10-implementiert-und-ruft-auf.md` | Typbezogene Kanten: Schnittstelle, implementiert, ruft auf |
| `F11-treffer-im-construct-leak.md` | `construct-leak` nennt den getroffenen Text |

## Probe (`probe/`)

| Probe | Verzeichnis | Image |
|---|---|---|
| Ist-Ausgaben der Entwürfe | `probe/` | `ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0) |

Aufruf: `bash docs/plan/adr/belege/0014/a-check-issues/probe/lauf.sh`; braucht Docker und das Image lokal, kein Netz.
Je Verzeichnis ein Mini-Baum (`basis` ohne Befund, `f1` bis `f11` mit je einer Änderung, `f4b`, `f7b`, `f8b` als
Gegenproben), daneben `<probe>.out`, `.err` und `.exit` des letzten Laufs; `f1-format` ist der Aufruf mit
`--format json`.
Beim Ablegen geändert: nichts.
