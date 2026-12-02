# Issue-Entwürfe an pt9912/a-check

Stand: 2026-12-01. Entwürfe zu den fehlenden Funktionen aus
[`../a-check-abdeckung/README.md`](../a-check-abdeckung/README.md) §6 (F1 bis F11) und F12 aus der Probe (b), je Datei
ein Issue. Angelegt werden sie erst nach Durchsicht und Freigabe, von genau einer Maschine. Jedes Issue ist ohne dieses
Repository verständlich: allgemeiner Anwendungsfall, kleiner Beispielbaum, Ist-Ausgabe von a-check, Wunsch.

Angelegt am 2026-12-01 als #13 bis #24. Die Spalte „Für open-iam“ misst den Bedarf am Lastenheft, nicht an der
Spezifikation: Build-Kanten, „implementiert“ und Namen ohne Import trägt
[LH-QA-04](../../../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
Zyklen
[LH-QA-19](../../../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
JSON/JUnit, Regel-IDs je Befund und Ausnahmen beim Architektur-Gate verlangt das Lastenheft nicht. Der Text der Issues
bleibt unverändert; sie beschreiben allgemein sinnvolle Funktionen von a-check.

| Für open-iam | Datei | Titel | Grund | Issue |
|---|---|---|---|---|
| wichtig | `F05-kanten-aus-build-dateien.md` | Kanten aus Build-Dateien als Schichtkanten prüfen | Abhängigkeitsprüfung des Build-Systems | [#15](https://github.com/pt9912/a-check/issues/15) |
| wichtig | `F06-zyklus.md` | Zyklen zwischen Schichten als eigene Regel | Zyklen blockieren | [#21](https://github.com/pt9912/a-check/issues/21) |
| wichtig | `F09-allow-und-blacklist-je-schicht.md` | Allowlist und Blacklist für Importe an jeder Schicht | Typmodule ganz geschlossen (THR-031) | [#16](https://github.com/pt9912/a-check/issues/16) |
| wichtig | `F04-fqn-ohne-import.md` | Voll qualifizierte Namen ohne Import als Kante erkennen | Domain unabhängig von Clients | [#20](https://github.com/pt9912/a-check/issues/20) |
| wichtig | `F10-implementiert-und-ruft-auf.md` | Typbezogene Kanten im Textmodell: Schnittstelle, implementiert | Driven Adapter implementieren Ports | [#19](https://github.com/pt9912/a-check/issues/19) |
| wichtig | `F07-abdeckung-als-befund.md` | Abdeckung als Befund, auch für Dateien ohne Importe | schichtlose Datei ohne Importe sichtbar | [#14](https://github.com/pt9912/a-check/issues/14) |
| wichtig | `F12-constructs-in-strings.md` | `constructs` trifft auch String-Literale (Opt-in zum Ausnehmen) | Notlösung über constructs ohne Fehlbefund | [#23](https://github.com/pt9912/a-check/issues/23) |
| nice to have | `F11-treffer-im-construct-leak.md` | `construct-leak` nennt den getroffenen Text | Auswertung der Befunde | [#22](https://github.com/pt9912/a-check/issues/22) |
| nice to have | `F08-ziel-bei-glob-mit-mittlerem-doppelstern.md` | Importziel auflösen, wenn der Schicht-Glob `**` in der Mitte hat | Pakete der zweiten Rolle | [#24](https://github.com/pt9912/a-check/issues/24) |
| nicht nötig | `F02-ausnahmen-mit-ablauf.md` | Ausnahmen als Vertrag: ID, Owner, Begründung, Ablaufdatum | Architektur-Gate ohne Ausnahmen | [#13](https://github.com/pt9912/a-check/issues/13) |
| nicht nötig | `F01-bericht-json-junit.md` | Maschinenlesbarer Bericht: JSON und JUnit XML je Befund | vom Lastenheft nicht verlangt | [#17](https://github.com/pt9912/a-check/issues/17) |
| nicht nötig | `F03-regel-id-je-kante.md` | Konfigurierbare Regel-ID je Kante und Quell-/Zielschicht in jeder Meldung | vom Lastenheft nicht verlangt | [#18](https://github.com/pt9912/a-check/issues/18) |

## Probe (`probe/`)

| Probe | Verzeichnis | Image |
|---|---|---|
| Ist-Ausgaben der Entwürfe | `probe/` | `ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (v0.24.0) |
| Stand v0.25.0: dieselben Mini-Bäume mit den neuen Schaltern, dazu der Baum dieses Repositories ([Ergebnis](probe-0.25/ergebnis.md)) | `probe-0.25/` | `ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776` (v0.25.0) |

Aufruf: `bash docs/plan/adr/belege/0014/a-check-issues/probe/lauf.sh`; braucht Docker und das Image lokal, kein Netz.
Je Verzeichnis ein Mini-Baum (`basis` ohne Befund, `f1` bis `f12` mit je einer Änderung, `f4b`, `f7b`, `f8b` als
Gegenproben), daneben `<probe>.out`, `.err` und `.exit` des letzten Laufs; `f1-format` ist der Aufruf mit
`--format json`.
Beim Ablegen geändert: nichts.
