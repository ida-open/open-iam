# TLS-Verbindungen betreiben: Voreinstellung, Fehler beheben, Abweichung einrichten

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation, der die TLS-Einstellungen festlegt und verantwortet, und für
den Entwickler/Integrator, der sie im Code setzt. Die Beispiele sind Platzhalter und enthalten keine Zugangsdaten.

## 1. Muss ich etwas einstellen?

In der Regel nicht. Jede TLS-Verbindung des Systems folgt dem TLS-Profil des Frameworks: die Verbindungen zu den
Zielsystemen, der Abruf von Discovery-Dokument und JWKS des OIDC-Issuers, eingehende Verbindungen des
REST-Driving-Adapters, wenn er TLS selbst terminiert, die Datenhaltung von `blf-persistence-postgresql` einschließlich
der Verbindung der Schema-App, der Broker, die Workflow-Engine und der Export per OTLP. Die Voreinstellung folgt BSI
TR-02102-2 und TR-02103. Es gibt keinen Rückfall auf eine unverschlüsselte Verbindung.

Eine Einstellung brauchen Sie nur, wenn eine Gegenstelle die Voreinstellung nicht erfüllt. Die häufigen Fälle stehen in
Abschnitt 2, das Einrichten einer Abweichung in Abschnitt 3.

**Nicht einstellbar** sind die Versionen, die Cipher-Suites, die Gruppen und die Zertifikatsprüfung außer der
Rückrufprüfung. Kein Client der Schnittstellen des Systems kann eine Einstellung zur Laufzeit ändern. Den Trust Store
legt der Plattformbetreiber schreibgeschützt ab.

## 2. Eine Verbindung scheitert: Fehlerbild und Abhilfe

| Was Sie sehen | Ursache | Abschnitt |
|---|---|---|
| `TRANSPORT_NOT_SECURED`, Gegenstelle ohne OCSP und Sperrliste | Der Rückrufstatus ist nicht ermittelbar | 2.1 |
| `TRANSPORT_NOT_SECURED` bei `aws-iam`, `aws-identity-center`, `azure` | Endzertifikat mit RSA 2048 Bit | 2.2 |
| `TOKEN_REJECTED` für jedes Token eines Issuers | Endzertifikat des Issuers mit RSA 2048 Bit | 2.3 |
| Anwendung oder Lauf der Schema-App startet nicht, `TRANSPORT_CONFIGURATION_INVALID` | Ungültige TLS-Konfiguration | 2.4 |
| `TRANSPORT_DEVIATION_NOT_AUDITABLE` | Abweichung auf einer Datenbank ohne Audit-Tabelle | 4 |
| `PORT_NOT_CONFIGURED` | Referenz auf ein Secret, aber kein `SecretProvider` angebunden | 5 |

### 2.1 Rückrufprüfung: Die Gegenstelle liefert keinen Rückrufstatus

In der Voreinstellung (`TRANSPORT_TLS_REVOCATION_CHECK = REQUIRE`) prüft das Framework den Rückrufstatus jedes
Zertifikats im Pfad. Es nimmt eine gestapelte OCSP-Antwort, sonst OCSP, sonst die Sperrliste des Zertifikats. Ist der
Status eines Zertifikats nicht ermittelbar, wird die Verbindung nicht aufgebaut (`TRANSPORT_NOT_SECURED`). Das trifft
eine Gegenstelle, deren Aussteller weder OCSP noch eine Sperrliste bereitstellt, etwa eine interne CA ohne
Verteilpunkt.

- Bei einem Zielsystem endet der Auftrag mit `CONNECTOR_PERMANENT_FAILURE` und `TRANSPORT_NOT_SECURED`.
- Bei der Datenhaltung von `blf-persistence-postgresql` startet das Framework nicht, und die Schema-App läuft nicht.
  Der Lauf der Schema-App schlägt dann fehl, und die Anwendung wird nicht ausgetauscht.

**Abhilfe:**

1. Stellt der Aussteller OCSP oder eine Sperrliste bereit, ist der Status ermittelbar, und die Voreinstellung bleibt.
   Das ist der Weg ohne Abweichung.
2. Sonst richten Sie die Abweichung `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit Begründung ein (Abschnitt 3). Mit ihr
   prüft das Framework den Rückrufstatus nicht; die übrige Zertifikatsprüfung (Pfad bis zum Vertrauensanker, Gültigkeit,
   Key Usage, Extended Key Usage, Servername) gilt unverändert.
   - Für ein Zielsystem setzen Sie `OFF` in dessen Connector-Konfiguration; die übrigen Ziele behalten `REQUIRE`.
   - Für die Datenhaltung setzen Sie `OFF` für die Verbindung `persistence` (Beispiel in Abschnitt 3); Broker,
     Workflow-Engine, OTLP, der Abruf beim Issuer und die Ziele behalten `REQUIRE`. Die Schema-App ist ein eigener
     Prozess mit eigener Konfiguration: Die Einstellung gehört in die Konfiguration der Anwendung und in die der
     Schema-App; fehlt sie in einer, behält dieser Prozess das Fehlerbild.
   - Ein globales `OFF` gibt es nicht.
   - Für eine andere Verbindung ohne Zielsystem gilt dasselbe unter ihrem Namen.

**Restrisiko:** Mit `OFF` nimmt das System ein widerrufenes Zertifikat der Gegenstelle an. Die Abweichung ist begründet,
auditiert und ausgewiesen; für sie gilt keine Konformitätsaussage zur TR-02103.

### 2.2 TLS-Mindestlänge: Ein Ziel liefert ein Endzertifikat mit RSA 2048 Bit

In der Voreinstellung nimmt das System ein Endzertifikat der Gegenstelle mit einem RSA-Schlüssel unter 3000 Bit nicht
an. Die Endpunkte von AWS IAM und IAM Identity Center (`iam.amazonaws.com`, `identitystore.<region>.amazonaws.com`) und
von Microsoft Entra ID und Microsoft Graph (`login.microsoftonline.com`, `graph.microsoft.com`) liefern Endzertifikate
mit RSA 2048 Bit und keine ECDSA-Kette; die Endpunkte von Google (`admin.googleapis.com`) bieten zusätzlich eine
ECDSA-Kette (Handshake am 2026-11-22, Momentaufnahme, keine Zusage der Hersteller).

**Fehlerbild ohne Abweichung:** Zu den Zielen `aws-iam`, `aws-identity-center` und `azure` baut das System keine
Verbindung auf. Ein Auftrag endet vor dem Zielaufruf dauerhaft mit `TRANSPORT_NOT_SECURED`, ohne dass Zugangsdaten
gesendet werden.

**Abhilfe:**

- Für das betroffene Ziel setzen Sie in dessen Connector-Konfiguration `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit
  Begründung (Abschnitt 3). Das ist eine Lockerung mit Audit-Ereignis `SECURITY_POLICY_RELAXED`; die übrigen Ziele
  behalten 3000.
- Bei `google` kommt die Verbindung ohne Abweichung über die ECDSA-Kette zustande, wenn deren Vertrauensanker im Trust
  Store liegt.
- 2048 Bit ist die Untergrenze; einen kleineren Wert weist der Start mit `TRANSPORT_CONFIGURATION_INVALID` ab.

Die Schlüssellängen der Zwischen- und Wurzelzertifikate misst das System nicht; eine Kette mit
RSA-2048-Zwischenzertifikaten braucht deshalb keine Abweichung, solange das Endzertifikat die Mindestlänge erfüllt.

### 2.3 OIDC-Issuer mit RSA-2048-Endzertifikat

**Fehlerbild ohne Abweichung:** Liefert der Endpunkt des OIDC-Issuers ein Endzertifikat mit RSA 2048 Bit (etwa Microsoft
Entra ID), scheitert der Abruf von Discovery-Dokument und JWKS, und jedes Token dieses Issuers wird mit `TOKEN_REJECTED`
abgewiesen.

**Abhilfe:** Setzen Sie `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung für die Verbindung `oidc-issuer`:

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

### 2.4 Der Start bricht mit `TRANSPORT_CONFIGURATION_INVALID` ab

Das Framework verweigert den Start (fail-closed): keine Verbindung, keine Zugangsdaten gesendet, Bootstrap-Fehler. Die
Ursache ist eine dieser:

- die Begründung einer Abweichung fehlt oder ist ungültig,
- ein Wert liegt außerhalb von 2048 bis 4096 oder ist unbekannt,
- `OFF` der Rückrufprüfung steht global,
- Konfiguration und Richtlinienobjekt setzen denselben Parameter im selben Geltungsbereich mit verschiedenem Wert oder
  verschiedener Begründung,
- die Konfiguration nennt eine Verbindung mit unbekanntem Namen.

**Abhilfe:** die Begründung im zulässigen Format ergänzen, den Wert oder den Namen korrigieren, im Widerspruch beider
Wege eine Seite angleichen oder entfernen, und neu starten.

Ein Lauf der Schema-App prüft ihre eigene Konfiguration auf dieselben Fälle außer dem Widerspruch zum Richtlinienobjekt,
das sie nicht führt. Jeder Fall beendet den Lauf mit Exit 2 vor jedem Datenbankzugriff, mit
`TRANSPORT_CONFIGURATION_INVALID` als `cause` im Bericht.

## 3. Eine Abweichung einrichten

Gehen Sie in vier Schritten vor.

**1. Parameter und Wert wählen.** Einstellbar sind genau drei Parameter:

| Parameter | Schlüssel der Konfiguration | Voreinstellung | Zulässige Werte |
|---|---|---|---|
| `TRANSPORT_TLS_RSA_MIN_BITS` | `transport.tls.rsaMinBits` | 3000 | 2048 bis 4096 |
| `TRANSPORT_TLS_CERT_PKCS1` | `transport.tls.certPkcs1` | `ALLOW` | `ALLOW`, `DENY` |
| `TRANSPORT_TLS_REVOCATION_CHECK` | `transport.tls.revocationCheck` | `REQUIRE` | `REQUIRE`, `OFF` |

`TRANSPORT_TLS_REVOCATION_CHECK = OFF` gilt nur je Zielsystem oder je Verbindung ohne Zielsystem. Ein globales `OFF`
(`transport.tls.revocationCheck = OFF` oder global im Richtlinienobjekt) verhindert den Start; global ist für diesen
Parameter nur `REQUIRE` zulässig.

**2. Geltungsbereich wählen.** Eine Einstellung gilt global, je Zielsystem oder je Verbindung ohne Zielsystem.

- Je Zielsystem setzen Sie sie in dessen Connector-Konfiguration; dazu gehören die Verbindungen seines Connectors
  (HTTP-basierte Ziele, LDAPS und StartTLS, JDBC-Connector).
- Jede Verbindung ohne Zielsystem hat einen festen Namen, unter dem Sie sie mit den Schlüsseln
  `transport.tls.connections.<Name>.rsaMinBits`, `.certPkcs1`, `.revocationCheck` und `.justification` einstellen:

| Name | Verbindung |
|---|---|
| `persistence` | Datenhaltung von `blf-persistence-postgresql` einschließlich der Verbindung der Schema-App |
| `broker` | Broker |
| `workflow-engine` | Workflow-Engine |
| `otlp` | Export per OTLP |
| `oidc-issuer` | Abruf von Discovery-Dokument und JWKS des OIDC-Issuers |
| `rest-inbound` | eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS selbst terminiert |

Für eine Verbindung gilt je Parameter die Einstellung ihres Namens bzw. ihres Zielsystems, wenn sie gesetzt ist, sonst
die globale, sonst die Voreinstellung; die engere gilt auch, wenn sie strenger oder lockerer ist als die globale. Eine
Abweichung wirkt nur in ihrem Geltungsbereich; die übrigen Verbindungen behalten ihre Einstellung. Ein unbekannter Name
verhindert den Start. Eine Einstellung für eine Verbindung, die der Prozess nicht aufbaut (etwa `broker` in der
Embedded Runtime oder jeder Name außer `persistence` in der Schema-App), wirkt nicht und erzeugt weder Audit-Ereignis
noch Eintrag im Bericht.

**3. Begründung eintragen.** Jede Einstellung, die von der Voreinstellung abweicht, trägt in ihrem Geltungsbereich eine
Begründung: global `transport.tls.justification`, je Zielsystem die Begründung in der Connector-Konfiguration, je
Verbindung `transport.tls.connections.<Name>.justification`, im Richtlinienobjekt das Feld `justification`. Die
Begründung ist ein Verweis auf die Entscheidung des Plattformbetreibers, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein
Freitext. Das gilt für die Lockerung (RSA unter 3000 Bit, `OFF`) ebenso wie für die Verschärfung (RSA über 3000 Bit,
`DENY`), und in jedem Geltungsbereich gleich.

**4. Setzen.** Der Plattformbetreiber setzt die Einstellung in der Konfiguration, der Entwickler/Integrator im Code über
das Richtlinienobjekt `TransportSecurityPolicy` (global, am Connector oder für eine Verbindung ohne Zielsystem). Beide
Wege führen zur selben Prüfung beim Start. Setzen beide denselben Parameter im selben Geltungsbereich, ist das nur mit
gleichem Wert und gleicher Begründung zulässig; es gibt keinen Vorrang einer Seite.

```text
# Beispiel: Abweichung nur für die Datenhaltung, mit Begründung (Platzhalter)
transport.tls.connections.persistence.revocationCheck = OFF
transport.tls.connections.persistence.justification   = change:CHG-0000-0000
```

**Was danach geschieht (Nachweis):** Beim Start erzeugt das Framework je abweichender Einstellung und Geltungsbereich
ein Audit-Ereignis `SECURITY_POLICY_RELAXED`; der Name gilt für beide Richtungen, welche vorliegt, zeigen
`previousValue` und `newValue`. Das Ereignis trägt `policyChange { parameter, scope, previousValue, newValue,
justification }` mit der Begründung in `policyChange.justification` und dem Geltungsbereich in `policyChange.scope`
(`global`, `target:<targetId>` oder `connection:<Name>`), den Akteur `actor { issuer = "system", principalId =
"bootstrap" }` und weder Zugangsdaten noch Zertifikatsinhalte. Zusätzlich führt der Bericht jede Abweichung mit
Begründung und Geltungsbereich in `tlsDeviations`. `TRANSPORT_TLS_CERT_PKCS1 = ALLOW` ist die Voreinstellung und
erzeugt kein Ereignis, steht aber in `tlsDeviations`, solange es wirksam ist.

## 4. Datenbank und Schema-App

Die Schema-App ist ein eigenes Programm mit eigener Konfiguration. Sie baut nur die Verbindung `persistence` auf und
liest ihre Einstellung nur aus ihrer eigenen Konfiguration, den globalen Schlüsseln und
`transport.tls.connections.<Name>`, von denen nur `persistence` wirkt; ein Richtlinienobjekt im Code führt sie nicht.
Sie prüft die Einstellung wie der Start des Frameworks, bevor sie die Verbindung aufbaut. Steht eine Abweichung nur in
ihrer Konfiguration, ist sie damit ebenso auditiert wie eine des Frameworks; steht sie in beiden Konfigurationen,
erzeugt jeder Prozess sein eigenes Ereignis.

**Was jeder Lauf auditiert:** Jeder Lauf, der die Verbindung aufbaut (`plan`, `migrate`, `rollback` und `approve`),
auditiert eine wirksame Abweichung selbst:

- je Einstellung ein Ereignis `SECURITY_POLICY_RELAXED` mit dem Geltungsbereich `global` oder `connection:persistence`
  und dem Akteur `actor { issuer = "system", principalId = "schema-app" }`;
- besteht die Audit-Tabelle schon, in einer eigenen Transaktion unmittelbar nach dem Aufbau der Verbindung, vor jedem
  anderen Schreibzugriff, auch wenn der Lauf danach abgewiesen wird; ein abgewiesener Lauf hinterlässt deshalb neben dem
  Audit-Ereignis der Ablehnung auch dieses Ereignis;
- im Bericht des Laufs in `tlsDeviations`: bei `plan` in `SchemaMigrationPlan`, sonst in `SchemaMigrationReport`.

Kein Lauf mit wirksamer Abweichung endet, ohne dass ihre Ereignisse geschrieben sind, außer mit Exit 2.

**Erstinstallation mit Abweichung:** Auf einer leeren Datenbank fehlt die Audit-Tabelle; sie entsteht erst mit dem
ersten Skript des Anfangsstands. Ist dort eine Abweichung wirksam, etwa `persistence.revocationCheck = OFF`, weil die
Datenbank keinen Rückrufstatus bereitstellt, gilt:

- Der erste `migrate` mit gültiger Berechtigung `schema.publish` schreibt die Ereignisse in der Transaktion des ersten
  Skripts, nach dessen Anweisungen: Skript und Ereignisse werden gemeinsam festgeschrieben oder keines von beiden.
  Danach gilt der Regelfall oben.
- `plan`, `rollback` und `approve` enden auf der leeren Datenbank mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE` vor
  jedem Schreibzugriff, die Abweichung steht in `tlsDeviations` und der Code in `cause` des Berichts. Ein `plan` vor der
  Erstinstallation ist mit einer Abweichung deshalb nicht möglich.
- Ein `migrate`, der endet, bevor die Transaktion des ersten Skripts festgeschrieben ist (etwa ohne gültige
  Berechtigung oder weil das erste Skript scheitert), endet ebenso mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE`
  als `cause`; der Befund, der ihn beendet hat, steht daneben als `finding` im Bericht. Die Datenbank trägt danach keine
  Tabelle des Grundschemas und kein Ereignis.
- Ein `migrate` bei nicht leerem Verlauf des Runners, dem die Audit-Tabelle fehlt (Skripte sind angewendet, die Tabelle
  besteht nicht), endet ebenso mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE`, vor jedem Schreibzugriff.

**Abhilfe:** Beheben Sie einen Befund, der den Lauf beendet hat, und legen Sie den Anfangsstand mit einem `migrate` mit
gültiger Berechtigung an; bei nicht leerem Verlauf stellen Sie den Stand nach Ihrem Verfahren her.
Danach laufen `plan`, `rollback` und `approve` wie gewohnt. Wie Sie die Schema-App sonst einsetzen, steht in der
[Anleitung zum Einsetzen des Framework-Teils](typen-ohne-neustart-veroeffentlichen.md).

## 5. Private Schlüssel und Client-Zertifikate

Private Schlüssel und Client-Zertifikate der gegenseitigen Authentisierung bezieht das Framework über den Port
`SecretProvider`. Die Konfiguration einer Verbindung trägt nur die Referenz, nie den Wert. Wie die Secrets verwahrt und
rotiert werden, legt das Framework nicht fest; eine Rotation hinter dem Port wirkt ab der nächsten Verbindung. Nennt die
Konfiguration eine Referenz und ist der Port nicht angebunden, endet der Bootstrap mit `PORT_NOT_CONFIGURED`; scheitert
die Auflösung, wird die Verbindung nicht aufgebaut.
