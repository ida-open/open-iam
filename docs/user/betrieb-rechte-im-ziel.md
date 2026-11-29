# Rechte im Ziel begrenzen

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber, der die technischen Identitäten der Connectoren in den Zielsystemen einrichtet.
Das ist je Ziel Ihre **Pflicht**; das System ändert diese Rechte nicht und prüft sie nicht.

## Die technische Identität eines Connectors einrichten

**Wann:** vor der [Freigabe der Abbildung](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern), denn mit ihr
entstehen Aufträge, und vor jeder Änderung, die die Positivliste erweitert.

**Voraussetzungen:** Abbildung, Geltungsbereich und Positivliste sind entworfen; freigegeben sein müssen sie noch
nicht. Nehmen Sie Rechte erst zurück, wenn die
[Entzüge erfolgreich waren](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen).

1. Legen Sie je Ziel eine **eigene** technische Identität an.
2. Geben Sie ihr nur, was [Rechte im Ziel begrenzen](#rechte-im-ziel-begrenzen-nachschlagen-je-ziel) für das Ziel nennt.
   Die Mittel sind Beispiele; maßgeblich ist das Ergebnis: **Die Identität kann im Ziel nur die Zuordnungen der
   Positivliste schreiben.**
3. Übergeben Sie den Verweis auf ihre Zugangsdaten in der
   [Betreiberbindung](ziele-und-quellen.md#betreiberbindungen-übergeben).
4. [Prüfen Sie die Begrenzung](#die-begrenzung-prüfen).

**Warum das nicht optional ist:** Die Positivliste begrenzt nur, was das Framework zuordnet. Hat die Identität mehr
Rechte, nutzt sie ein kompromittierter oder fehlerhafter Connector.

## Die Begrenzung prüfen

1. Versuchen Sie mit den Zugangsdaten der Identität **unmittelbar am Ziel** eine Operation außerhalb ihres
   Gegenstands.
2. **Erfolg:** Das Ziel verweigert sie. Gelingt sie, hat die Identität Überschussrechte: Rechte entziehen und erneut
   prüfen.

**Grenzen:** Die Läufe des Projekts belegen die Begrenzung nur für Testinstanzen von Keycloak, Kubernetes, OpenLDAP,
Active Directory (Samba 4), PostgreSQL und SCIM. Für Ihr Ziel und für Emulationen von Cloud-Zielen belegen sie nichts.

## Rechte im Ziel begrenzen (Nachschlagen je Ziel)

### Keycloak (`keycloak`)

1. Ein eigener Client mit Service-Account trägt genau die Soll-Rollenliste (`realm-management`-Rollen) Ihrer
   Keycloak-Version, die der Release-Nachweis als `serviceAccountRoles` ausweist, und keine weitere Rolle.
2. Geben Sie diesem Client den Client-Scope `kc-admin-api` als Default-Scope. Ohne ihn beantwortet Keycloak 26.8.2
   jeden Aufruf der Admin API mit 401, und Aufträge scheitern mit `CREDENTIALS_INVALID`.
3. Für [Service-Accounts anderer Clients](ziele-und-quellen.md#einem-programm-rechte-in-keycloak-geben) gehören
   `manage-users` und `view-clients` dazu.
4. Er trägt nicht `manage-realm`, `manage-clients` oder `manage-authorization`.
5. Bietet die Version feingranulare Administrationsberechtigungen, begrenzen Sie damit zusätzlich auf Gruppen, Rollen
   und Geltungsbereich der Positivliste.

**Restrisiko:** Die Rolle zur Benutzerverwaltung kann auch das Zurücksetzen von Credentials umfassen; das Framework
ruft das nie auf, die Begrenzung im Ziel schließt es aber nicht aus. Sie kann auch Änderungen an den Service-Accounts
aller Clients des Realms umfassen, auch solcher mit Verwaltungsrechten. Das Framework ändert allein zugeordnete
Service-Accounts und ändert dafür keinen Client. Verwaltungsrollen, die die technische Identität nicht selbst trägt,
kann sie nicht vergeben; die, die sie trägt, schließt das nicht aus.

**Warnung zu Client-Geheimnissen:** Mit `view-clients` kann dieser Client die Geheimnisse anderer Clients des Realms
lesen (erprobt mit Keycloak 26.8.2) und sich als sie anmelden. Schützen Sie seine Zugangsdaten wie die eines
Administrators, und führen Sie in dem Realm keine Clients mit weitergehenden Rechten, auf die das nicht zutreffen darf.

### SCIM (`scim`)

Token bzw. Client auf die Ressourcentypen `User` und `Group`, auf Lesen, Anlegen und Ändern und auf das Löschen allein
von `User` begrenzen. Keine Bulk-Operation, kein Schreibrecht auf Schema oder Konfiguration des Dienstes. Kennt der
Dienst keine Rechte, bleibt diese Begrenzung offen; bewerten Sie das selbst.

### LDAP (`ldap`)

Zugriffsregeln des Servicekontos nur auf den Teilbaum und die Attribute der Abbildung. Soweit Ihr Verzeichnis es
unterscheidet, kein Recht zum Löschen von Gruppeneinträgen.

### Active Directory (`active-directory`)

Delegierte Rechte nur auf die Suchbasis (Benutzer anlegen, ändern, löschen, `userAccountControl`) und auf das Attribut
`member` der Gruppen der Positivliste. Keine Mitgliedschaft in Administratoren- oder Operatorengruppen, kein Recht zum
Zurücksetzen von Passwörtern, kein Recht auf Gruppen- oder Richtliniendefinitionen.

### AWS IAM (`aws-iam`)

Permissions Boundary an der Identität. Anhängen und Lösen nur für die benannten verwalteten Policies (Bedingung auf die
Policy-ARN) und die benannten Benutzer, Gruppen und Rollen. Kein Löschen von Benutzern oder Gruppen (`iam:DeleteUser`,
`iam:DeleteGroup`), kein Anlegen oder Ändern von Policies oder Rollen, keine Zuordnung an die Identität des Connectors
selbst.

### AWS IAM Identity Center (`aws-identity-center`)

Rechte nur für die benannten Berechtigungssätze, Konten und Identity-Store-Objekte. Kein Löschen von Benutzern oder
Gruppen im Identity Store (`identitystore:DeleteUser`, `identitystore:DeleteGroup`), kein Anlegen oder Ändern von
Berechtigungssätzen.

### Kubernetes RBAC (`kubernetes`)

Rechte an Bindungen nur im Geltungsbereich; `bind` nur mit `resourceNames` der benannten Rollen, kein `escalate`, kein
Recht an Rollen-Definitionen.

### HashiCorp Vault (`vault`)

Policy nur auf die Pfade der Abbildung (Entities, Gruppen, Zuordnung zu den benannten Policies), auf den Pfaden der
Gruppen ohne `delete`. Kein Schreibrecht auf Policy-Definitionen und andere Mounts.

### Azure RBAC (`azure`)

Die Rolle darf Rollenzuweisungen nur im Geltungsbereich und nur für die benannten Rollen erzeugen (Bedingungen an der
Rollenzuweisung). Kein Recht an Rollendefinitionen.

### Google Workspace / Cloud Identity (`google`)

Delegierte Rolle nur für Benutzer, Gruppen und Gruppenmitgliedschaften des Geltungsbereichs, ohne das Recht, Gruppen zu
löschen, soweit sich das getrennt vergeben lässt; kein Administratorrecht.

### Datenbank über JDBC (`jdbc:postgresql`)

Datenbankrolle nur mit Rechten auf die abgebildeten Tabellen und Spalten (`APPLICATION_TABLES`) bzw. zur Verwaltung nur
der Konten und Rollen der Positivliste (`ACCOUNTS_AND_ROLES`). Kein Superuser-Recht, kein Recht zur Schemaänderung.

## Weiterlesen

- [Ziele und Quellen einrichten](ziele-und-quellen.md): Betreiberbindungen, Abbildung und Positivliste.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen zu den Zielen, auch die Mindestlänge für
  AWS, Azure und Google.


