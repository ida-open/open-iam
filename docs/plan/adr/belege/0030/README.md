# Belege zu ADR-0030

Momentaufnahme vom 2026-11-24 (Netz erforderlich).

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `alpine/openssl@sha256:9698e7956c08e713265da24c4587205beba3eaa6af2b319d73575d30a6ff033e` (OpenSSL 3.5.9) | [`p1-ketten-der-gegenstellen/`](p1-ketten-der-gegenstellen/) | Je Endpunkt (`iam.amazonaws.com`, `identitystore.eu-central-1.amazonaws.com`, `graph.microsoft.com`, `login.microsoftonline.com`, `admin.googleapis.com`) ein Handshake ohne Einschränkung und einer mit Einschränkung der Signaturverfahren auf ECDSA: Schlüssel und Signaturverfahren jedes gesendeten Zertifikats, Ergebnis des Handshakes; Aufruf `run.sh`, Ergebnis `run.out` |

## Was die Probe nicht belegt

- Sie zeigt, was die Endpunkte am Tag der Probe senden, keine Zusage der Betreiber. Die Beobachtung vom 2026-11-22, auf
  die sich die frühere Fassung von [`ADR-0030`](../../0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) stützte, liegt
  nicht bei; am 2026-11-24 signiert Microsoft die Kette mit `sha384WithRSAEncryption`, nicht mit
  `sha256WithRSAEncryption`, und `admin.googleapis.com` sendet ohne Einschränkung eine ECDSA-Kette.
- Der Endpunkt, den die Gegenstelle für Google Workspace nutzt, kann ein anderer sein als `admin.googleapis.com`; die
  Probe belegt nur die genannten Namen.
