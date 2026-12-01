# Issue-Entwürfe an pt9912/a-check

Stand: 2026-12-01. Entwürfe zu den fehlenden Funktionen aus
[`../a-check-abdeckung/README.md`](../a-check-abdeckung/README.md) §6 (F1 bis F11) und F12 aus der Probe (b), je Datei
ein Issue. Angelegt werden sie erst nach Durchsicht und Freigabe, von genau einer Maschine. Jedes Issue ist ohne dieses
Repository verständlich: allgemeiner Anwendungsfall, kleiner Beispielbaum, Ist-Ausgabe von a-check, Wunsch.

Reihenfolge nach der Priorität aus der Architect-Bewertung der Abdeckungstabelle (Folge-ADR zu
[ADR-0014](../../../0014-solid-und-architecture-fitness-functions.md), Proposed): P1 trägt ein Gate allein mit a-check,
P2 verbessert es, P3 ist Komfort oder schließt eine Randlücke. Angelegt wird in dieser Reihenfolge.

| Priorität | Datei | Titel |
|---|---|---|
| P1 | `F02-ausnahmen-mit-ablauf.md` | Ausnahmen als Vertrag: ID, Owner, Begründung, Ablaufdatum |
| P1 | `F07-abdeckung-als-befund.md` | Abdeckung als Befund, auch für Dateien ohne Importe |
| P1 | `F05-kanten-aus-build-dateien.md` | Kanten aus Build-Dateien als Schichtkanten prüfen |
| P2 | `F01-bericht-json-junit.md` | Maschinenlesbarer Bericht: JSON und JUnit XML je Befund |
| P2 | `F03-regel-id-je-kante.md` | Konfigurierbare Regel-ID je Kante und Quell-/Zielschicht in jeder Meldung |
| P2 | `F10-implementiert-und-ruft-auf.md` | Typbezogene Kanten im Textmodell: Schnittstelle, implementiert |
| P2 | `F04-fqn-ohne-import.md` | Voll qualifizierte Namen ohne Import als Kante erkennen |
| P3 | `F06-zyklus.md` | Zyklen zwischen Schichten als eigene Regel |
| P3 | `F09-allow-und-blacklist-je-schicht.md` | Allowlist und Blacklist für Importe an jeder Schicht |
| P3 | `F11-treffer-im-construct-leak.md` | `construct-leak` nennt den getroffenen Text |
| P3 | `F12-constructs-in-strings.md` | `constructs` trifft auch String-Literale (Opt-in zum Ausnehmen) |
| P3 | `F08-ziel-bei-glob-mit-mittlerem-doppelstern.md` | Importziel auflösen, wenn der Schicht-Glob `**` in der Mitte hat |

## Probe (`probe/`)

| Probe | Verzeichnis | Image |
|---|---|---|
| Ist-Ausgaben der Entwürfe | `probe/` | `ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0) |

Aufruf: `bash docs/plan/adr/belege/0014/a-check-issues/probe/lauf.sh`; braucht Docker und das Image lokal, kein Netz.
Je Verzeichnis ein Mini-Baum (`basis` ohne Befund, `f1` bis `f12` mit je einer Änderung, `f4b`, `f7b`, `f8b` als
Gegenproben), daneben `<probe>.out`, `.err` und `.exit` des letzten Laufs; `f1-format` ist der Aufruf mit
`--format json`.
Beim Ablegen geändert: nichts.
