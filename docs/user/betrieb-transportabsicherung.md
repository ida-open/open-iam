# Betrieb der Transportabsicherung: TLS-Einstellungen, Abweichungen und Fehlerbilder

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Betreiber einer Installation, der die TLS-Einstellungen festlegt und verantwortet, und für den
Entwickler der Anwendung, der sie im Code setzt. Die Beispiele sind Platzhalter und enthalten keine Zugangsdaten.

## 1. Voreinstellung und was sich einstellen lässt

Jede TLS-Verbindung des Systems folgt dem TLS-Profil des Frameworks: die Verbindungen zu den Zielsystemen, der Abruf
von Discovery-Dokument und JWKS des OIDC-Issuers, eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS
selbst terminiert, die Datenhaltung von `blf-persistence-jdbc` einschließlich der Verbindung der Schema-App, der
Broker, die Workflow-Engine und der Export per OTLP. Die Voreinstellung folgt BSI TR-02102-2 und TR-02103.

Einstellbar sind genau drei Parameter:

| Parameter | Schlüssel der Konfiguration | Voreinstellung | Zulässige Werte |
|---|---|---|---|
| `TRANSPORT_TLS_RSA_MIN_BITS` | `transport.tls.rsaMinBits` | 3000 | 2048 bis 4096 |
| `TRANSPORT_TLS_CERT_PKCS1` | `transport.tls.certPkcs1` | `ALLOW` | `ALLOW`, `DENY` |
| `TRANSPORT_TLS_REVOCATION_CHECK` | `transport.tls.revocationCheck` | `REQUIRE` | `REQUIRE`, `OFF` |

Der Betreiber setzt sie in der Konfiguration, der Entwickler der Anwendung im Code über das Richtlinienobjekt
`TransportSecurityPolicy` (global, am Connector oder für eine Verbindung ohne Zielsystem); beide Wege führen zur
selben Prüfung beim Start. Setzen beide denselben Parameter im selben Geltungsbereich, ist das nur mit gleichem Wert
und gleicher Begründung zulässig; verschiedene Werte oder Begründungen verhindern den Start mit
`TRANSPORT_CONFIGURATION_INVALID` (Abschnitt 2). Es gibt keinen Vorrang einer Seite. Nicht einstellbar sind Versionen,
Cipher-Suites, Gruppen und die Zertifikatsprüfung außer der Rückrufprüfung. Kein Client der Schnittstellen des Systems
kann eine Einstellung zur Laufzeit ändern. Den Trust Store legt der Betreiber schreibgeschützt ab.

**Geltungsbereich:** Eine Einstellung gilt global, je Zielsystem oder je Verbindung ohne Zielsystem.

- Je Zielsystem setzt der Betreiber sie in dessen Connector-Konfiguration; dazu gehören die Verbindungen seines
  Connectors (HTTP-basierte Ziele, LDAPS und StartTLS, JDBC-Connector).
- Jede Verbindung ohne Zielsystem hat einen festen Namen, unter dem der Betreiber sie mit den Schlüsseln
  `transport.tls.connections.<Name>.rsaMinBits`, `.certPkcs1`, `.revocationCheck` und `.justification` einstellt:

| Name | Verbindung |
|---|---|
| `persistence` | Datenhaltung von `blf-persistence-jdbc` einschließlich der Verbindung der Schema-App |
| `broker` | Broker |
| `workflow-engine` | Workflow-Engine |
| `otlp` | Export per OTLP |
| `oidc-issuer` | Abruf von Discovery-Dokument und JWKS des OIDC-Issuers |
| `rest-inbound` | eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS selbst terminiert |

- Für eine Verbindung gilt je Parameter die Einstellung ihres Namens bzw. ihres Zielsystems, wenn sie gesetzt ist,
  sonst die globale, sonst die Voreinstellung; die engere gilt auch, wenn sie strenger oder lockerer ist als die
  globale. Eine Abweichung wirkt nur in ihrem Geltungsbereich; die übrigen Verbindungen behalten ihre Einstellung.
- `TRANSPORT_TLS_REVOCATION_CHECK = OFF` gilt nur je Zielsystem oder je Verbindung ohne Zielsystem. Ein globales `OFF`
  (`transport.tls.revocationCheck = OFF` oder global im Richtlinienobjekt) verhindert den Start mit
  `TRANSPORT_CONFIGURATION_INVALID` (Abschnitt 2); global ist für diesen Parameter nur `REQUIRE` zulässig.
- Ein unbekannter Name verhindert den Start mit `TRANSPORT_CONFIGURATION_INVALID` (Abschnitt 2). Eine Einstellung für
  eine Verbindung, die der Prozess nicht aufbaut (etwa `broker` in der Embedded Runtime oder jeder Name außer
  `persistence` in der Schema-App), wirkt nicht und erzeugt weder Audit-Ereignis noch Eintrag im Bericht.

## 2. Jede Abweichung braucht eine Begründung

Jede Einstellung, die von der Voreinstellung abweicht, trägt in ihrem Geltungsbereich eine Begründung: global
`transport.tls.justification`, je Zielsystem die Begründung in der Connector-Konfiguration, je Verbindung
`transport.tls.connections.<Name>.justification`, im Richtlinienobjekt das Feld `justification`. Die Begründung ist
ein Verweis auf die Entscheidung des Betreibers, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein Freitext. Das gilt für
die Lockerung (RSA unter 3000 Bit, `OFF`) ebenso wie für die Verschärfung (RSA über 3000 Bit, `DENY`), und in jedem
Geltungsbereich gleich.

```text
# Beispiel: Abweichung nur für die Datenhaltung, mit Begründung (Platzhalter)
transport.tls.connections.persistence.revocationCheck = OFF
transport.tls.connections.persistence.justification   = change:CHG-0000-0000
```

**Startabbruch ohne Begründung:** Fehlt die Begründung oder ist sie ungültig, liegt ein Wert außerhalb von 2048 bis
4096, ist ein Wert unbekannt, steht `OFF` der Rückrufprüfung global, setzen Konfiguration und Richtlinienobjekt
denselben Parameter im selben Geltungsbereich mit verschiedenem Wert oder verschiedener Begründung oder nennt die
Konfiguration eine Verbindung mit unbekanntem Namen, verweigert das Framework den Start mit
`TRANSPORT_CONFIGURATION_INVALID`: keine Verbindung, keine Zugangsdaten gesendet, Bootstrap-Fehler (fail-closed).
Abhilfe: die Begründung im zulässigen Format ergänzen bzw. den Wert oder Namen korrigieren, im Widerspruch beider Wege
eine Seite angleichen oder entfernen, und neu starten. Ein Lauf der Schema-App prüft ihre eigene Konfiguration auf
dieselben Fälle außer dem Widerspruch zum Richtlinienobjekt, das sie nicht führt: fehlende oder ungültige Begründung,
Wert außerhalb des Bereichs oder unbekannt, globales `OFF` und eine Verbindung mit unbekanntem Namen. Jeder dieser
Fälle beendet den Lauf mit Exit 2 vor jedem Datenbankzugriff, mit `TRANSPORT_CONFIGURATION_INVALID` als `cause` im
Bericht.

**Nachweis:** Beim Start erzeugt das Framework je abweichender Einstellung und Geltungsbereich ein Audit-Ereignis
`SECURITY_POLICY_RELAXED`; der Name gilt für beide Richtungen, welche vorliegt, zeigen `previousValue` und `newValue`.
Das Ereignis trägt `policyChange { parameter, scope, previousValue, newValue, justification }` mit der Begründung in
`policyChange.justification` und dem Geltungsbereich in `policyChange.scope` (`global`, `target:<targetId>` oder
`connection:<Name>`), den Akteur `actor { issuer = "system", principalId = "bootstrap" }` und weder Zugangsdaten noch
Zertifikatsinhalte. Zusätzlich führt der Bericht jede Abweichung mit Begründung und Geltungsbereich in
`tlsDeviations`. `TRANSPORT_TLS_CERT_PKCS1 = ALLOW` ist die Voreinstellung und erzeugt kein Ereignis, steht aber in
`tlsDeviations`, solange es wirksam ist.

**Lauf der Schema-App:** Die Schema-App baut nur die Verbindung `persistence` auf und liest ihre Einstellung nur aus
ihrer eigenen Konfiguration, den globalen Schlüsseln und `transport.tls.connections.<Name>`, von denen nur
`persistence` wirkt; ein Richtlinienobjekt im Code führt sie nicht. Sie prüft die Einstellung wie der Start des
Frameworks, bevor sie die Verbindung aufbaut. Jeder Lauf, der die Verbindung aufbaut (`plan`, `migrate`, `rollback`
und `approve`), auditiert eine wirksame Abweichung selbst:

- - je Einstellung ein Ereignis `SECURITY_POLICY_RELAXED` mit dem Geltungsbereich `global` oder
  `connection:persistence` und dem Akteur `actor { issuer = "system", principalId = "schema-app" }`;
- besteht die Audit-Tabelle schon, in einer eigenen Transaktion unmittelbar nach dem Aufbau der Verbindung, vor jedem
  anderen Schreibzugriff, auch wenn der Lauf danach abgewiesen wird; ein abgewiesener Lauf hinterlässt deshalb neben
  dem Audit-Ereignis der Ablehnung auch dieses Ereignis;
- im Bericht des Laufs in `tlsDeviations`: bei `plan` in `SchemaMigrationPlan`, sonst in `SchemaMigrationReport`.

Eine Abweichung, die nur in der Konfiguration der Schema-App steht, ist damit ebenso auditiert wie eine des Frameworks.
Steht sie in beiden Konfigurationen, erzeugt jeder Prozess sein eigenes Ereignis. Kein Lauf mit wirksamer Abweichung
endet, ohne dass ihre Ereignisse geschrieben sind, außer mit Exit 2.

**Erstinstallation mit Abweichung:** Auf einer leeren Datenbank fehlt die Audit-Tabelle; sie entsteht erst mit dem
ersten Skript des Anfangsstands. Ist dort eine Abweichung wirksam, etwa `persistence.revocationCheck = OFF`, weil die
Datenbank keinen Rückrufstatus bereitstellt, gilt:

- Der erste `migrate` mit gültiger Berechtigung `schema.publish` schreibt die Ereignisse in der Transaktion des ersten
  Skripts, nach dessen Anweisungen: Skript und Ereignisse werden gemeinsam festgeschrieben oder keines von beiden.
  Danach gilt der Regelfall oben.
- - `plan`, `rollback` und `approve` enden auf der leeren Datenbank mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE`
  vor jedem Schreibzugriff, die Abweichung steht in `tlsDeviations` und der Code in `cause` des Berichts. Ein `plan`
  vor der Erstinstallation ist mit einer Abweichung deshalb nicht möglich.
- Ein `migrate`, der endet, bevor die Transaktion des ersten Skripts festgeschrieben ist (etwa ohne gültige
  Berechtigung oder weil das erste Skript scheitert), endet ebenso mit Exit 2 und
  `TRANSPORT_DEVIATION_NOT_AUDITABLE` als `cause`; der Befund, der ihn beendet hat, steht daneben als `finding` im
  Bericht. Die Datenbank trägt danach keine Tabelle des Grundschemas und kein Ereignis.
- Ein `migrate` bei nicht leerem Verlauf des Runners, dem die Audit-Tabelle fehlt (Skripte sind angewendet, die Tabelle
  besteht nicht), endet ebenso mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE`, vor jedem Schreibzugriff.

Abhilfe: einen Befund, der den Lauf beendet hat, beheben und den Anfangsstand mit einem `migrate` mit gültiger
Berechtigung anlegen; bei nicht leerem Verlauf den Stand nach dem Verfahren der Spezifikation herstellen. Danach
laufen `plan`, `rollback` und `approve` wie gewohnt.

## 3. Rückrufprüfung (`TRANSPORT_TLS_REVOCATION_CHECK`)

**Voreinstellung `REQUIRE`:** Der Trust-Manager des Frameworks prüft den Rückrufstatus jedes Zertifikats im Pfad. Er
nimmt eine gestapelte OCSP-Antwort, sonst OCSP, sonst die Sperrliste des Zertifikats. Ist der Status eines Zertifikats
nicht ermittelbar, wird die Verbindung nicht aufgebaut (`TRANSPORT_NOT_SECURED`).

**Fehlerbild:** Eine Gegenstelle, deren Aussteller weder OCSP noch eine Sperrliste bereitstellt (etwa eine interne CA
ohne Verteilpunkt), ist nicht erreichbar.

- - Bei einem Zielsystem endet der Auftrag mit `CONNECTOR_PERMANENT_FAILURE` und `TRANSPORT_NOT_SECURED`; es gibt
  keinen Rückfall auf eine unverschlüsselte Verbindung.
- - Bei der Datenhaltung von `blf-persistence-jdbc` startet das Framework nicht, und die Schema-App läuft nicht. Der
  Lauf der Schema-App schlägt dann fehl, und die Anwendung wird nicht ausgetauscht.

**Lösung:**

1. 1. Stellt der Aussteller OCSP oder eine Sperrliste bereit, ist der Status ermittelbar, und die Voreinstellung
   bleibt. Das ist der Weg ohne Abweichung.
2. 2. Sonst ist die Abhilfe die Abweichung `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit Begründung (Abschnitt 2). Mit
   ihr prüft der Trust-Manager den Rückrufstatus nicht; die übrige Zertifikatsprüfung (Pfad bis zum Vertrauensanker,
   Gültigkeit, Key Usage, Extended Key Usage, Servername) gilt unverändert.
   - Für ein Zielsystem setzt der Betreiber `OFF` in dessen Connector-Konfiguration; die übrigen Ziele behalten
     `REQUIRE`.
   - Für die Datenhaltung setzt der Betreiber `OFF` für die Verbindung `persistence` (Beispiel in Abschnitt 2);
     Broker, Workflow-Engine, OTLP, der Abruf beim Issuer und die Ziele behalten `REQUIRE`. Die Schema-App ist ein
     eigener Prozess mit eigener Konfiguration: Die Einstellung gehört in die Konfiguration der Anwendung und in die
     der Schema-App; fehlt sie in einer, behält dieser Prozess das Fehlerbild.
   - Ein globales `OFF` gibt es nicht (Abschnitt 1, Geltungsbereich).
   - Für eine andere Verbindung ohne Zielsystem gilt dasselbe unter ihrem Namen (Abschnitt 1, Geltungsbereich).

**Restrisiko:** Mit `OFF` nimmt das System ein widerrufenes Zertifikat der Gegenstelle an an. Die Abweichung ist
begründet, auditiert und ausgewiesen; für sie gilt keine Konformitätsaussage zur TR-02103.

## 4. TLS-Mindestlänge: Zielsysteme mit RSA-2048-Endzertifikaten

In der Voreinstellung nimmt das System ein Endzertifikat der Gegenstelle mit einem RSA-Schlüssel unter 3000 Bit nicht
an. Die Endpunkte von AWS IAM und IAM Identity Center (`iam.amazonaws.com`, `identitystore.<region>.amazonaws.com`)
und von Microsoft Entra ID und Microsoft Graph (`login.microsoftonline.com`, `graph.microsoft.com`) liefern
Endzertifikate mit RSA 2048 Bit und keine ECDSA-Kette; die Endpunkte von Google (`admin.googleapis.com`) bieten
zusätzlich eine ECDSA-Kette (Handshake am 2026-11-22, Momentaufnahme, keine Zusage der Hersteller).

**Fehlerbild ohne Abweichung:** Zu den Zielen `aws-iam`, `aws-identity-center` und `azure` baut das System keine
Verbindung auf. Ein Auftrag endet vor dem Zielaufruf dauerhaft mit `TRANSPORT_NOT_SECURED`, ohne dass Zugangsdaten
gesendet werden.

**Abhilfe:**

- - Für das betroffene Ziel setzt der Betreiber in dessen Connector-Konfiguration `TRANSPORT_TLS_RSA_MIN_BITS = 2048`
  mit Begründung (Abschnitt 2). Das ist eine Lockerung mit Audit-Ereignis `SECURITY_POLICY_RELAXED`; die übrigen Ziele
  behalten 3000.
- Bei `google` kommt die Verbindung ohne Abweichung über die ECDSA-Kette zustande, wenn deren Vertrauensanker im
  Trust Store liegt.
- - 2048 Bit ist die Untergrenze; einen kleineren Wert weist der Start mit `TRANSPORT_CONFIGURATION_INVALID` ab.

Die Schlüssellängen der Zwischen- und Wurzelzertifikate misst das System nicht; eine Kette mit
RSA-2048-Zwischenzertifikaten braucht deshalb keine Abweichung, solange das Endzertifikat die Mindestlänge erfüllt.

## 5. OIDC-Issuer mit RSA-2048-Endzertifikat

**Fehlerbild ohne Abweichung:** Liefert der Endpunkt des OIDC-Issuers ein Endzertifikat mit RSA 2048 Bit (etwa
Microsoft Entra ID), scheitert der Abruf von Discovery-Dokument und JWKS, und jedes Token dieses Issuers wird mit
`TOKEN_REJECTED` abgewiesen.

**Abhilfe:** Der Betreiber setzt `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung für die Verbindung `oidc-issuer`:

```text
# Beispiel: Lockerung nur für den Abruf beim Issuer (Wert der Begründung als Platzhalter)
transport.tls.connections.oidc-issuer.rsaMinBits    = 2048
transport.tls.connections.oidc-issuer.justification = change:CHG-0000-0000
```

Die übrigen Verbindungen und die Ziele behalten 3000. Das ist eine Lockerung mit Audit-Ereignis
`SECURITY_POLICY_RELAXED` im Geltungsbereich `connection:oidc-issuer`.

**Abgrenzung:** Die Einstellung betrifft nur das TLS-Endzertifikat. Für die Signatur der Zugriffstokens bleibt die
Mindestlänge von 3000 Bit für RSA-Schlüssel bestehen; ein Token, das mit einem kürzeren RSA-Schlüssel signiert ist,
führt weiter zu `TOKEN_REJECTED`.

## 6. Private Schlüssel und Client-Zertifikate

Private Schlüssel und Client-Zertifikate der gegenseitigen Authentisierung bezieht das Framework über den Port
`SecretProvider`. Die Konfiguration einer Verbindung trägt nur die Referenz, nie den Wert. Wie die Secrets verwahrt
und rotiert werden, legt das Framework nicht fest; eine Rotation hinter dem Port wirkt ab der nächsten Verbindung.
Nennt die Konfiguration eine Referenz und ist der Port nicht angebunden, endet der Bootstrap mit
`PORT_NOT_CONFIGURED`; scheitert die Auflösung, wird die Verbindung nicht aufgebaut.
