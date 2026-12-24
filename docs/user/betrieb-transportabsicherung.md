# TLS-Verbindungen betreiben

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation, der die TLS-Einstellungen festlegt und verantwortet, und für
den Entwickler/Integrator, der sie im Code setzt. Die Beispiele sind Platzhalter und enthalten keine Zugangsdaten.

## Prüfen, ob Sie etwas einstellen müssen

In der Regel nicht. Jede TLS-Verbindung des Systems folgt dem TLS-Profil: zu den Zielsystemen, der Abruf von
Discovery-Dokument und JWKS des OIDC-Issuers, eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS selbst
terminiert, die Datenhaltung von `blf-persistence-postgresql`, die Datenbank der Ablage, der Broker, die
Workflow-Engine und der Export per OTLP. Die Voreinstellung folgt BSI TR-02102-2 und TR-02103. Es gibt keinen Rückfall
auf eine unverschlüsselte Verbindung.

1. Prüfen Sie Ihre eigenen Verbindungen: Die Verbindung, mit der Ihr Verfahren zur Schemaaktualisierung die Datenbank
   erreicht (etwa ein Migrationsschritt), gehört nicht dazu, denn das Framework führt keinen solchen Schritt. Richten
   Sie sie selbst nach demselben Profil aus.
2. Legen Sie den Trust Store schreibgeschützt ab.
3. Eine Einstellung brauchen Sie nur, wenn eine Gegenstelle die Voreinstellung nicht erfüllt: Dann
   [beheben Sie den Fehler](#eine-gescheiterte-verbindung-beheben) oder
   [richten eine Abweichung ein](#eine-abweichung-einrichten).

## Eine gescheiterte Verbindung beheben

Suchen Sie Ihr [Fehlerbild](#nachschlagen-fehlerbilder) und folgen Sie der genannten Aufgabe.
Betrifft es ein Zielsystem, nehmen Sie danach die [gescheiterten Aufträge wieder
auf](#aufträge-nach-der-behebung-wieder-aufnehmen).

### Aufträge nach der Behebung wieder aufnehmen

Ein Auftrag, der an der Transportabsicherung eines Zielsystems scheitert, steht mit `TRANSPORT_NOT_SECURED` in der
Quarantäne und läuft nicht von selbst weiter. Ist die Ursache behoben, nehmen Sie alle betroffenen Aufträge des Ziels
mit `resumeTarget` gemeinsam wieder auf: Schritt 3 unter
[Provisionierungsaufträge überwachen und
entscheiden](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

**Grenze:** `resumeTarget` gehört zum Port `ProvisioningOrderPort`. Eine Umsetzung dieses Ports liefert das Framework
noch nicht mit.

### Abgelaufenes Zertifikat der Gegenstelle

**Wann:** Der Gültigkeitszeitraum des Zertifikats ist abgelaufen; die Verbindung scheitert mit `TRANSPORT_NOT_SECURED`.
Diese Prüfung lässt sich nicht abschalten, auch nicht als Abweichung.

1. Erneuern Sie das Zertifikat an der Gegenstelle. Es muss zu einem Vertrauensanker führen, den Ihre Plattform oder
   Ihre Konfiguration vorgibt.
2. Bei einem Zielsystem nehmen Sie danach die [Aufträge gemeinsam wieder
   auf](#aufträge-nach-der-behebung-wieder-aufnehmen).
3. **Erfolg:** Die Verbindung wird aufgebaut.

### Rückrufprüfung: die Gegenstelle liefert keinen Rückrufstatus

**Wann:** In der Voreinstellung (`TRANSPORT_TLS_REVOCATION_CHECK = REQUIRE`) prüft das Framework den Rückrufstatus
jedes Zertifikats im Pfad (gestapelte OCSP-Antwort, sonst OCSP, sonst Sperrliste). Ist er nicht ermittelbar, etwa bei
einer internen CA ohne Verteilpunkt, wird die Verbindung nicht aufgebaut (`TRANSPORT_NOT_SECURED`). Bei einem Zielsystem
endet der Auftrag mit `CONNECTOR_PERMANENT_FAILURE` und `TRANSPORT_NOT_SECURED`; bei der Datenhaltung von
`blf-persistence-postgresql` scheitert die Initialisierung mit `TRANSPORT_NOT_SECURED`.

1. Stellt der Aussteller OCSP oder eine Sperrliste bereit, ist der Status ermittelbar, und die Voreinstellung bleibt.
   Das ist der Weg ohne Abweichung.
2. Sonst richten Sie `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit Begründung ein, nur für die betroffene Verbindung:
   - für ein Zielsystem in dessen Connector-Konfiguration; die übrigen Ziele behalten `REQUIRE`,
   - für die Datenhaltung unter `persistence`; Ablage, Broker, Workflow-Engine, OTLP, Issuer und Ziele behalten
     `REQUIRE`,
   - für eine andere Verbindung ohne Zielsystem unter ihrem Namen. Ein globales `OFF` gibt es nicht.
3. **Erfolg:** Die Verbindung wird aufgebaut; der Bericht führt die Abweichung in `tlsDeviations`.

Die übrige Zertifikatsprüfung (Pfad bis zum Vertrauensanker, Gültigkeit, Key Usage, Extended Key Usage, Servername)
gilt unverändert. **Mit `OFF` nimmt das System ein widerrufenes Zertifikat an;** für die Abweichung gilt keine
Konformitätsaussage zur TR-02103.

### TLS-Mindestlänge: ein Ziel liefert RSA 2048

**Wann:** In der Voreinstellung nimmt das System ein Endzertifikat mit RSA unter 3000 Bit nicht an. AWS IAM und IAM
Identity Center (`iam.amazonaws.com`, `identitystore.<region>.amazonaws.com`) und Microsoft Entra ID und Microsoft Graph
(`login.microsoftonline.com`, `graph.microsoft.com`) liefern RSA 2048 ohne ECDSA-Kette; Google
(`admin.googleapis.com`) bietet zusätzlich eine ECDSA-Kette. Die Hersteller sagen diese Ketten nicht zu und können sie
ändern; prüfen Sie die Kette Ihres Ziels.

**Fehlerbild:** Zu `aws-iam`, `aws-identity-center` und `azure` baut das System keine Verbindung auf; ein Auftrag endet
vor dem Zielaufruf dauerhaft mit `TRANSPORT_NOT_SECURED`, ohne dass Zugangsdaten gesendet werden.

1. Setzen Sie in der Connector-Konfiguration **dieses** Ziels `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung. Das
   ist eine Lockerung mit Audit-Ereignis `SECURITY_POLICY_RELAXED`; die übrigen Ziele behalten 3000.
2. Bei `google` kommt die Verbindung ohne Abweichung über die ECDSA-Kette zustande, wenn deren Vertrauensanker im Trust
   Store liegt: Legen Sie ihn dort ab.
3. **Erfolg:** Der Auftrag erreicht das Ziel.

2048 Bit ist die Untergrenze; einen kleineren Wert weist die Initialisierung mit `TRANSPORT_CONFIGURATION_INVALID` ab.
Zwischen- und Wurzelzertifikate misst das System nicht; eine Kette mit
RSA-2048-Zwischenzertifikaten braucht keine Abweichung, solange das Endzertifikat die Mindestlänge erfüllt.

### OIDC-Issuer mit RSA-2048-Endzertifikat

**Fehlerbild:** Liefert der Issuer (etwa Microsoft Entra ID) RSA 2048, scheitert der Abruf von Discovery-Dokument und
JWKS, und jedes Token dieses Issuers wird mit `TOKEN_REJECTED` abgewiesen.

1. Lockern Sie nur die Verbindung `oidc-issuer`:

   ```text
   # Beispiel (Wert der Begründung als Platzhalter)
   transport.tls.connections.oidc-issuer.rsaMinBits    = 2048
   transport.tls.connections.oidc-issuer.justification = change:CHG-0000-0000
   ```

2. Initialisieren Sie neu.
3. **Erfolg:** Tokens werden angenommen; Audit-Ereignis `SECURITY_POLICY_RELAXED` mit `connection:oidc-issuer`.

**Grenze:** Das betrifft nur das TLS-Endzertifikat. Signiert Ihr Issuer seine Tokens mit RSA unter 3000 Bit (Microsoft
Entra ID und Google: 2048 Bit), bleiben sie `TOKEN_REJECTED`, bis Sie zusätzlich die
[Mindestlänge der Signaturschlüssel dieses Ausstellers
absenken](komposition.md#die-mindestlänge-der-signaturschlüssel-ändern).

### Eine ungültige TLS-Konfiguration beheben

**Fehlerbild:** `TRANSPORT_CONFIGURATION_INVALID`. Das Framework nimmt nichts an (fail-closed): keine Verbindung, keine
Zugangsdaten gesendet. Prüfen Sie:

- eine Begründung fehlt oder ist ungültig,
- ein Wert liegt außerhalb 2048 bis 4096 oder ist unbekannt,
- `OFF` der Rückrufprüfung steht global,
- Konfiguration und Richtlinienobjekt setzen denselben Parameter im selben Geltungsbereich verschieden (Wert oder
  Begründung),
- die Konfiguration nennt eine Verbindung mit unbekanntem Namen.

Korrigieren bzw. angleichen oder entfernen Sie und initialisieren Sie neu.

## Eine Abweichung einrichten

**Wann:** nur, wenn eine Gegenstelle die Voreinstellung nicht erfüllt, oder wenn Sie strenger sein wollen.

1. **Parameter und Wert wählen** ([Parameter](#nachschlagen-parameter-und-verbindungsnamen), einstellbar sind genau
   drei). `OFF` gilt nur je Zielsystem oder je Verbindung ohne Zielsystem. Ein globales `OFF`
   (`transport.tls.revocationCheck = OFF` oder global im Richtlinienobjekt) lässt die Initialisierung scheitern.

2. **Geltungsbereich wählen:** global, je Zielsystem (in dessen Connector-Konfiguration; dazu gehören die
   Verbindungen seines Connectors: HTTP-basierte Ziele, LDAPS und StartTLS, JDBC) oder je Verbindung ohne Zielsystem.
   Zielsysteme gehören je einem Mandanten; nutzen zwei dasselbe Produkt, richten Sie die Abweichung je Ziel ein.
   Verbindungen stellen Sie mit `transport.tls.connections.<Name>.rsaMinBits`, `.certPkcs1`, `.revocationCheck` und
   `.justification` ein; die [Namen](#nachschlagen-parameter-und-verbindungsnamen) sind fest.

3. **Begründung eintragen:** global `transport.tls.justification`, je Ziel in dessen Connector-Konfiguration, je
   Verbindung `transport.tls.connections.<Name>.justification`, im Richtlinienobjekt das Feld `justification`. Sie ist
   ein Verweis auf die Entscheidung, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein Freitext. Das gilt für Lockerung
   (RSA unter 3000 Bit, `OFF`) wie für Verschärfung (über 3000 Bit, `DENY`).
4. **Setzen:** der Betreiber in der Konfiguration, der Entwickler/Integrator im Code mit `TransportSecurityPolicy`
   (global, am Connector oder je Verbindung). Setzen beide denselben Parameter im selben Geltungsbereich, nur mit
   gleichem Wert und gleicher Begründung; es gibt keinen Vorrang.

   ```text
   # Beispiel: Abweichung nur für die Datenhaltung (Platzhalter)
   transport.tls.connections.persistence.revocationCheck = OFF
   transport.tls.connections.persistence.justification   = change:CHG-0000-0000
   ```

5. Initialisieren Sie.

**Erfolg:** Siehe [Abweichungen nachweisen](#abweichungen-nachweisen).

**Wirkung:** Je Parameter gilt die Einstellung des Geltungsbereichs der Verbindung, wenn sie gesetzt ist, sonst die
globale, sonst die Voreinstellung; die engere gilt auch, wenn sie strenger oder lockerer ist. Eine Abweichung wirkt nur
in ihrem Bereich. Ein unbekannter Name lässt die Initialisierung scheitern. Eine Einstellung für eine Verbindung, die
der Prozess nicht aufbaut (etwa `broker` ohne Messaging-Adapter), wirkt nicht und erzeugt weder Audit noch Bericht.

**Nicht einstellbar:** Versionen, Cipher-Suites, Gruppen und die Zertifikatsprüfung außer der Rückrufprüfung. Kein
Client der Schnittstellen kann eine Einstellung zur Laufzeit ändern.

## Abweichungen nachweisen

1. Bei der Initialisierung erzeugt das Framework je abweichender Einstellung und Geltungsbereich ein Audit-Ereignis
   `SECURITY_POLICY_RELAXED` (der Name gilt für beide Richtungen; `previousValue` und `newValue` zeigen sie). Es trägt
   `policyChange { parameter, scope, previousValue, newValue, justification }`, die Begründung in
   `policyChange.justification`, den Geltungsbereich in `policyChange.scope`
   (`global`,
   `target:<targetId>` oder `connection:<Name>`) und den Akteur `actor { issuer = "system", principalId =
   "bootstrap" }`, weder Zugangsdaten noch Zertifikatsinhalte.
   Das Ereignis einer Abweichung eines Ziels steht beim Mandanten des Ziels. Eine globale oder verbindungsbezogene
   steht bei jedem nicht gelöschten Mandanten, auch bei gesperrten, und im Audit der Installation; setzen Sie dafür
   `INSTALLATION_ID`, sonst scheitert die Initialisierung mit `INSTALLATION_CONFIGURATION_INVALID`.
2. Der Bericht der Initialisierung führt jede Abweichung mit Begründung und Geltungsbereich in `tlsDeviations`.
3. `TRANSPORT_TLS_CERT_PKCS1 = ALLOW` ist die Voreinstellung, erzeugt kein Ereignis, steht aber in `tlsDeviations`,
   solange es wirksam ist.

## Private Schlüssel und Client-Zertifikate bereitstellen

1. Binden Sie den Port `SecretProvider` an. Über ihn bezieht das Framework private Schlüssel und Client-Zertifikate der
   gegenseitigen Authentisierung.
2. Tragen Sie in der Konfiguration nur die Referenz ein, nie den Wert; bei Zielsystemen in der
   [Betreiberbindung](ziele-und-quellen.md#betreiberbindungen-übergeben), nicht in der Konfiguration eines Mandanten.
3. Rotieren Sie hinter dem Port; die Änderung wirkt ab der nächsten Verbindung. Wie die Secrets verwahrt und rotiert
   werden, legt das Framework nicht fest.

**Wenn es scheitert:** Nennt die Konfiguration eine Referenz und ist der Port nicht angebunden, scheitert die
Initialisierung mit `PORT_NOT_CONFIGURED`; scheitert die Auflösung, wird die Verbindung nicht aufgebaut.

## Nachschlagen: Fehlerbilder

| Was Sie sehen | Ursache | Aufgabe |
|---|---|---|
| `TRANSPORT_NOT_SECURED`, Zertifikat der Gegenstelle abgelaufen | Gültigkeitszeitraum überschritten | [Abgelaufenes Zertifikat](#abgelaufenes-zertifikat-der-gegenstelle) |
| `TRANSPORT_NOT_SECURED`, Gegenstelle ohne OCSP und Sperrliste | Rückrufstatus nicht ermittelbar | [Rückrufprüfung](#rückrufprüfung-die-gegenstelle-liefert-keinen-rückrufstatus) |
| `TRANSPORT_NOT_SECURED` bei `aws-iam`, `aws-identity-center`, `azure` | Endzertifikat mit RSA 2048 Bit | [TLS-Mindestlänge](#tls-mindestlänge-ein-ziel-liefert-rsa-2048) |
| `TOKEN_REJECTED` für jedes Token eines Issuers | Endzertifikat des Issuers mit RSA 2048 Bit | [OIDC-Issuer](#oidc-issuer-mit-rsa-2048-endzertifikat) |
| Initialisierung scheitert, `TRANSPORT_CONFIGURATION_INVALID` | Ungültige TLS-Konfiguration | [Konfiguration](#eine-ungültige-tls-konfiguration-beheben) |
| `PORT_NOT_CONFIGURED` | Referenz auf ein Secret, aber kein `SecretProvider` | [Schlüssel](#private-schlüssel-und-client-zertifikate-bereitstellen) |

## Nachschlagen: Parameter und Verbindungsnamen

| Parameter | Schlüssel | Voreinstellung | Zulässig |
|---|---|---|---|
| `TRANSPORT_TLS_RSA_MIN_BITS` | `transport.tls.rsaMinBits` | 3000 | 2048 bis 4096 |
| `TRANSPORT_TLS_CERT_PKCS1` | `transport.tls.certPkcs1` | `ALLOW` | `ALLOW`, `DENY` |
| `TRANSPORT_TLS_REVOCATION_CHECK` | `transport.tls.revocationCheck` | `REQUIRE` | `REQUIRE`, `OFF` |

| Name | Verbindung |
|---|---|
| `persistence` | Datenhaltung von `blf-persistence-postgresql` |
| `archive` | Datenbank der Ablage außerhalb der Datenhaltung |
| `broker` | Broker |
| `workflow-engine` | Workflow-Engine |
| `otlp` | Export per OTLP |
| `oidc-issuer` | Abruf von Discovery-Dokument und JWKS |
| `rest-inbound` | eingehende Verbindungen des REST-Driving-Adapters, wenn er TLS selbst terminiert |

## Hintergrund

Das Profil gilt für die Installation und alle Mandanten. Eine Verbindung zur Datenhaltung oder zum Broker gibt es einmal
je Installation, nicht je Mandant.
