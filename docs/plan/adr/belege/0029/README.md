# Belege zu ADR-0029

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-signaturschluessel-aussteller/`](p1-signaturschluessel-aussteller/) | Öffentliche Signaturschlüssel (JWKS) von Microsoft Entra ID und Google: Länge je Schlüssel; Aufruf `run.sh`, Ergebnis `abfrage.out` |

`run.sh` braucht Netz und schreibt nur `abfrage.out`.

## Was die Probe zeigt

- Alle am Abrufdatum veröffentlichten Signaturschlüssel beider Anbieter sind RSA mit 2048 Bit; beide nennen `RS256`.

## Was nicht belegt ist

- Andere Aussteller, mandanteneigene Signaturschlüssel und spätere Stände; die Anbieter sagen die Länge hier nicht zu.
