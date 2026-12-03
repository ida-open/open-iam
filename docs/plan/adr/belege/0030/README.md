# Belege zu ADR-0030

P1: Momentaufnahme vom 2026-11-24 (Netz erforderlich). P2: Lauf vom 2026-12-03 (Docker, Netz nur zum Holen der
Bibliotheken).

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `alpine/openssl@sha256:9698e7956c08e713265da24c4587205beba3eaa6af2b319d73575d30a6ff033e` (OpenSSL 3.5.9) | [`p1-ketten-der-gegenstellen/`](p1-ketten-der-gegenstellen/) | Je Endpunkt (`iam.amazonaws.com`, `identitystore.eu-central-1.amazonaws.com`, `graph.microsoft.com`, `login.microsoftonline.com`, `admin.googleapis.com`) ein Handshake ohne Einschränkung und einer mit Einschränkung der Signaturverfahren auf ECDSA: Schlüssel und Signaturverfahren jedes gesendeten Zertifikats, Ergebnis des Handshakes; Aufruf `run.sh`, Ergebnis `run.out` |
| P2 | `eclipse-temurin@sha256:c861c938f5ca89b5f2c22ac53d1dc270a1b029bace4fbccb6aa7966d569656d0` (JDK 21.0.13.1), Clients `jnats` 2.27.0, `kafka-clients` 4.3.1 und `temporal-serviceclient` 1.41.1 mit den Prüfsummen in `jars.sha256` (Maven Central, Signatur nicht geprüft; geholt mit `fetch.sh` über `maven@sha256:99e61abcff91a9b1333463bd8451fb18495d6eba9250ac66a338b518f8278320`) | [`p2-clients-tls-parameter/`](p2-clients-tls-parameter/) | `ausgabe.txt`: das `ClientHello`, das jeder der drei Clients an einen Server sendet, der nur liest und nicht antwortet (für NATS nach einer `INFO`-Zeile mit `tls_required`), je in der Voreinstellung der Bibliothek und mit den Parametern des Profils (Protokolle, Suiten, Gruppen, Signaturverfahren über `SSLContext` bzw. `SslEngineFactory`); je Liste die Werte außerhalb des Profils; Aufruf `run.sh`, ohne Netz außer beim Holen der Bibliotheken |

## Was P1 nicht belegt

- Sie zeigt, was die Endpunkte am Tag der Probe senden, keine Zusage der Betreiber. Eine abweichende Beobachtung vom
  2026-11-22 liegt nicht bei und trägt nichts; am 2026-11-24 signiert Microsoft die Kette mit `sha384WithRSAEncryption`,
  nicht mit `sha256WithRSAEncryption`, und `admin.googleapis.com` sendet ohne Einschränkung eine ECDSA-Kette.
- Der Endpunkt, den die Gegenstelle für Google Workspace nutzt, kann ein anderer sein als `admin.googleapis.com`; die
  Probe belegt nur die genannten Namen.

## Was P2 nicht belegt

- Dass eine Verbindung mit den gesetzten Parametern zu einem echten Broker oder einer echten Engine zustande kommt: Der
  Server der Probe liest allein das `ClientHello` und antwortet nicht. Belegt ist, was der Client anbietet.
- Die Gruppen `brainpoolP256r1` bis `brainpoolP512r1` (auch als `…tls13`), die Verfahren
  `ecdsa_brainpoolP256r1tls13_sha256` bis `…P512r1tls13_sha512` und die CCM-Suiten des Profils: Das JDK 21.0.13.1
  bietet sie nicht an, die Probe setzt sie nicht. Die Probe setzt die Suiten des Profils als Schnittmenge mit den
  Suiten der Plattform (Zeile „Suiten des Profils, die die Plattform nicht kennt“); mit einer Suite, die die Plattform
  nicht kennt, scheitert der Clientaufbau mit einer Ausnahme (`IllegalArgumentException: Unsupported CipherSuite`).
- Das JDK 25.0.5.1 und andere Versionen der Clients.
- Die Prüfung der Zertifikate (Kette, Rückruf, Servername): Sie liegt in den Trust-Managern des Frameworks, nicht im
  `ClientHello`.
- Die Clients der Datenhaltung, von LDAP, OTLP und der HTTP-Ziele; die Probe fragt allein Broker und Workflow-Engine.
- Dass `SEC-17` die angebotenen Parameter prüft: Der Sicherheitsfall liegt noch nicht vor; die Probe zeigt den Weg, auf
  dem er sie lesen kann.
