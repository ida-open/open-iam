# Belege zu ADR-0013

Abfrage vom 2026-11-24. Sie belegt, was die Spezifikation und
[`ADR-0013`](../../0013-sbom-und-software-supply-chain-security.md) über die Veröffentlichung bei Cloudsmith
voraussetzen; der Lauf braucht Netz und schreibt nur `abfrage.out`.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-cloudsmith-dokumentation/`](p1-cloudsmith-dokumentation/) | Sätze der Dokumentation „Maven Repository“ (Endpunkt zum Hochladen und für Verbraucher, Paketdatei und POM beim Hochladen, „Replace packages by default“, Umbenennung von Snapshots mit Zeitstempel und Build-Nummer) und der Seite „Package signing“ (Zeile Maven: GPG, Index, Paket); Aufruf `run.sh`, Ergebnis `abfrage.out` |

## Was nicht belegt ist

- Die Dokumentation nennt die Einstellung „Replace packages by default“ in einem Satz zum Ersetzen einer Version; dass
  Cloudsmith bei ausgeschalteter Einstellung eine vorhandene Release-Version nicht ersetzt, ist die Folgerung aus diesem
  Satz, kein Lauf gegen ein Repository.
- Die Feststellungen zu cosign 3.1.4 und dem Trust Root von Sigstore (Abschnitt „Belege“ in
  [`ADR-0013`](../../0013-sbom-und-software-supply-chain-security.md)) sind Angaben der früheren Fassung der
  Spezifikation vom 2026-11-22; kein Lauf hat sie erneut geprüft.
