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

1. Versuchen Sie mit den Zugangsdaten der Identität **unmittelbar am Ziel** jede Art von Operation, die das
   [Nachschlagen für das Ziel](#rechte-im-ziel-begrenzen-nachschlagen-je-ziel) ausschließt.
2. **Erfolg:** Das Ziel verweigert jede. Gelingt eine, hat die Identität Überschussrechte: Rechte entziehen und erneut
   prüfen.
3. Gleichen Sie außerdem die vergebenen Rechte mit dem Nachschlagen ab.

**Grenzen:** Eine Verweigerung zeigt allein, dass das Ziel die versuchte Operation verweigert, nicht dass die Identität
keine weiteren Rechte hat. Für AWS IAM, AWS IAM Identity Center, Azure RBAC, Google Workspace / Cloud Identity und
HashiCorp Vault gibt es keinen Nachweis am Ziel; Emulationen belegen die Begrenzung im Ziel nicht.

## Rechte im Ziel begrenzen (Nachschlagen je Ziel)

### Keycloak (`keycloak`)

**Wann:** vor der Freigabe der Abbildung, und erneut vor jeder Änderung, die der Positivliste eine Rolle, eine Gruppe
oder Rollen eines weiteren Clients hinzufügt. Diese Einrichtung ist **Pflicht**, kein Beispiel.

**Voraussetzungen:**

- eine unterstützte Keycloak-Version, an der sich die Einrichtung unten herstellen lässt; die geprüfte Version nennt
  der Release-Nachweis. Eine Version, an der die Einrichtung nicht gelingt, ist nicht unterstützt; weitere Rollen
  ersetzen die Berechtigungen nicht. Die Schritte nutzen die Admin-API,
- Administratorzugang zum Realm des Ziels,
- die Rollen, Gruppen und Clients der Positivliste,
- **keine Verwalterkonten im Realm:** kein Benutzer und kein Service-Account mit Rechten aus `realm-management`, außer
  dem des Connectors. Geht das nicht, [schützen Sie sie](#keycloak-verwalterkonten-schützen), **bevor** der Connector
  arbeitet.

> **Wer die Zugangsdaten dieses Clients hat, ist wie ein Administrator der Benutzer zu behandeln.** Er kann Kennwort
> und E-Mail-Adresse jedes Benutzers des Realms setzen, der nicht in der geschützten Gruppe steht, und ihn damit
> übernehmen.

**Schritte** (Pfade der Admin-API unter `/admin/realms`, Kennungen sind die internen von Keycloak):

1. Schalten Sie im Realm die feingranularen Administrationsberechtigungen ein: `PUT /{realm}` mit der Darstellung des
   Realms und `adminPermissionsEnabled` = `true`. Der Realm führt dann den Client `admin-permissions`.
2. Legen Sie je Ziel einen eigenen Client mit Service-Account an und ordnen Sie ihm den Client-Scope `kc-admin-api` als
   **Default**-Scope zu: `PUT /{realm}/clients/{client}/default-client-scopes/{scope}`.
3. Geben Sie seinem Service-Account aus dem Client `realm-management` genau diese vier Rollen:
   `query-users`, `query-clients`, `query-groups`, `view-users`
   (`POST /{realm}/users/{benutzer}/role-mappings/clients/{realm-management}`). **Keine weitere**, auch nicht über eine
   Gruppe oder zusammengesetzte Rolle: Mit jeder weiteren Rolle aus `realm-management` verweigert der Connector.
4. Legen Sie am Client `admin-permissions` eine Richtlinie an, die genau diesen Benutzer
   (`service-account-<Client-ID>`) nennt: `POST /{realm}/clients/{admin-permissions}/authz/resource-server/policy/user`
   mit `name`, `users` und `logic` = `POSITIVE`.
5. Legen Sie dort mit dieser Richtlinie vier Berechtigungen an:
   `POST /{realm}/clients/{admin-permissions}/authz/resource-server/permission/scope` mit `name`, `resourceType`,
   `scopes`, `resources` und `policies`:

   | `resourceType` | `scopes` | `resources` |
   |---|---|---|
   | `Clients` | `view` | die Clients, deren Rollen die Positivliste nennt, und `realm-management` |
   | `Users` | `view`, `manage`, `map-roles`, `manage-group-membership` | leer: alle Benutzer |
   | `Roles` | `map-role` | die Realm- und Client-Rollen der Positivliste |
   | `Groups` | `view`, `manage-membership` | die Gruppen der Positivliste |

> **Eine Berechtigung mit leeren `resources` gilt bei `Users` für alle Ressourcen des Typs und kann auch bei den
> übrigen Typen für alle gelten.** Führt die Positivliste keine Rolle oder keine Gruppe, legen Sie die Berechtigung
> dieses Typs **nicht** an.

**Erfolg:** Mit den Zugangsdaten dieses Clients

- nennt `GET /{realm}/users/{benutzer}/role-mappings/clients/{realm-management}/composite` für den eigenen Benutzer
  genau die vier Rollen,
- wird das Zuweisen einer Rolle oder Gruppe außerhalb der Berechtigungen mit 403 verweigert
  ([Begrenzung prüfen](#die-begrenzung-prüfen)).

Das Framework prüft den ersten Punkt selbst, **vor jeder Arbeit im Ziel** (Selbsttest): Nennt die Antwort nicht genau
die vier Rollen, also ist sie leer, fehlt eine oder ist eine weitere dabei, verweigert der Connector.
`query-users` und `query-groups` nennt Keycloak auch allein aufgrund von `view-users`; ob Sie sie unmittelbar
zugewiesen haben, prüft der Selbsttest deshalb nicht.

> **Eine versehentlich vergebene Rolle legt den Connector still,** auch Sicherheitssperren und Austritte. Vergeben Sie
> dem Client nichts nebenbei, und prüfen Sie auch Rollen, die er über Gruppen, zusammengesetzte Rollen oder
> Voreinstellungen des Realms erhält.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| Aufträge mit `CREDENTIALS_INVALID` | Der Client-Scope `kc-admin-api` fehlt oder ist nur optional (Schritt 2); die Admin API weist den Aufruf dann mit 401 ab |
| **Alle** Aufträge mit `INSUFFICIENT_RIGHTS`, Bestandsaufnahmen mit `INVENTORY_FAILED` | Selbsttest: Eine der vier Rollen fehlt oder eine weitere aus `realm-management` ist vergeben (Schritt 3; mit `view-realm` ist die Antwort leer), oder die Berechtigung auf `Clients` nennt `realm-management` nicht (Schritt 5) |
| Ein Auftrag mit `INSUFFICIENT_RIGHTS` | Keycloak verweigert den Aufruf: eine Berechtigung fehlt (Schritt 5), oder das Konto steht in der [geschützten Gruppe](#keycloak-verwalterkonten-schützen) |
| Ein Auftrag mit `TARGET_DEFINITION_MISSING` | Die Rolle oder Gruppe fehlt, oder sie bzw. der Client der Rolle steht in keiner Berechtigung (Schritt 5), oder die Client-Rolle enthält Verwaltungsrechte: Keycloak führt sie dann nicht als zuweisbar |
| **Alle** Aufträge mit Zuordnungen mit `TARGET_DEFINITION_MISSING`, Bestandsaufnahmen scheitern | Ein Client, den die Positivliste nennt, wird nicht gefunden: Er fehlt oder steht nicht in der Berechtigung auf `Clients` (Schritt 5) |

Beheben Sie die Ursache und [nehmen Sie die Aufträge wieder
auf](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

**Pflege:** Jede Rolle, Gruppe und jeder Client der Positivliste steht in der Berechtigung seines Typs. Ergänzen Sie
sie **vor** der Freigabe der geänderten Abbildung. Nehmen Sie etwas erst heraus, wenn die
[Entzüge erfolgreich waren](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen). Prüfen Sie nach
jeder Änderung einer Berechtigung mit den Zugangsdaten des Clients, dass das Ergänzte nutzbar ist und das Zuweisen
außerhalb der Berechtigungen weiter mit 403 verweigert wird.

> **Bevor Sie einen Client aus der Positivliste nehmen,** prüfen Sie mit Ihrem Administratorzugang, dass kein Benutzer
> mehr eine seiner bisher gelisteten Rollen trägt (`GET /{realm}/clients/{client}/roles/{rolle}/users`). Danach sieht
> das Framework diese Zuordnungen nicht mehr: Es entzieht und meldet sie nicht, und kein Auftrag weist sie als offen
> aus. Das Framework prüft das nicht.

**Wenn eine Berechtigung fehlt:** Niemand prüft das vorab, auch der Selbsttest nicht. Ein Auftrag, der sie braucht,
endet im dauerhaften Fehlerstatus. Soll er das Konto deaktivieren, ist es trotzdem deaktiviert. Ohne die Berechtigung
auf `Roles` sieht der Connector bestehende Rollen weiter, Keycloak verweigert aber den Entzug. Fehlt die Sicht auf
einen Client der Positivliste, findet der Connector ihn nicht und scheitert, statt dessen Rollen für entzogen zu
halten.

**Vor dem produktiven Betrieb:** Prüfen Sie an Ihrer Keycloak-Version **mit den Zugangsdaten dieses Clients**, nicht
als Administrator:

- an einem Testbenutzer: anlegen, suchen, lesen, ändern, **deaktivieren**, aktivieren, löschen, eine Rolle und eine
  Gruppe der Positivliste zuweisen, zurücklesen und **entziehen**,
- die Attribute Ihrer Abbildung und das Kennzeichen des Eigentumsnachweises: schreiben und lesen,
- das Auflisten der Benutzer über mehrere Seiten, möglichst mit einem Bestand in der Größe Ihres Realms,
- erhalten Programme Rechte, an einem Test-Service-Account: finden, Rolle zuweisen, Gruppe beitreten, Zuordnungen
  lesen, Client-Rolle entziehen, Gruppe verlassen, deaktivieren und aktivieren.

Scheitert etwas, setzen Sie den Connector nicht produktiv ein: Ohne Deaktivieren und Entziehen wirken Sperre und
Austritt nicht. Verwalten Sie den Realm `master`, prüfen Sie Einrichtung und Selbsttest dort eigens; einen
Service-Account ordnet das Framework in diesem Realm nicht zu.

**Was der Connector sieht und was nicht:**

- Er sieht Realm-Rollen, Gruppen und die Rollen der Clients, die die Positivliste nennt, auch außerhalb der
  Positivliste. Solche fremden Zuordnungen meldet die
  [Prüfung auf Abweichungen](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln); das Framework ändert sie nie.
- Die Standard-Rolle des Realms (`default-roles-<Realm>`) lässt er außer Betracht: nie gemeldet, nie geändert. Nennen
  Sie sie nicht in der Positivliste (`CONNECTOR_CONFIGURATION_INVALID`). Welche Rechte sie vermittelt, prüfen Sie
  selbst. Im Namen steht der Realm-Name klein.
- **Rollen anderer Clients sieht er nicht,** auch wenn sie zugewiesen sind: Keycloak antwortet dann mit einer leeren
  Liste. Suchen Sie sie mit den Mitteln von Keycloak.

**Grenzen der Einrichtung:**

- **Übernahme von Benutzern:** Der Client kann Kennwort und E-Mail-Adresse jedes ungeschützten Benutzers setzen, auch
  eines Administrators, und ihn ändern, deaktivieren und **löschen**. Verwahren Sie seine Zugangsdaten wie die eines
  Administrators der Benutzer. Das Framework ruft Operationen an Zugangsdaten nie auf. Wollen Sie das Setzen von
  Kennwörtern durch eine weitere Berechtigung unterbinden, prüfen Sie danach Ändern, Deaktivieren und Löschen erneut:
  Sie können mit verweigert werden, und dann wirken Sperre und Austritt nicht.
- **Sich selbst:** Er kann sich selbst Rollen der Positivliste geben; nur das Framework hält sich zurück.
- **Client-Geheimnisse:** Die Geheimnisse der Clients, deren Rollen die Positivliste nennt, bleiben für diesen Client
  lesbar, und er kann sich als sie anmelden. Nehmen Sie keine Rollen eines Clients in die Positivliste, dessen
  Geheimnis er nicht kennen darf.
- **Selbsttest:** Er erkennt weder fehlende oder zu weite Berechtigungen noch Rollen außerhalb von `realm-management`
  noch die geschützte Gruppe. **Solange er scheitert, wirken auch Sicherheitssperre und Austritt in diesem Ziel
  nicht;** sperren Sie dann mit den Mitteln von Keycloak.
- **Verwaltungsrechte über die Positivliste:** Prüfen Sie, bevor Sie eine Rolle oder Gruppe in die Positivliste
  aufnehmen, ob sie Verwaltungsrechte vermittelt, und nehmen Sie sie dann nicht auf. Wer so Verwaltungsrechte erhält,
  ist ein Verwalterkonto: [Schützen Sie es](#keycloak-verwalterkonten-schützen). Erhält der Client selbst solche Rechte,
  entziehen Sie sie. Verlassen Sie sich nicht darauf, dass die Einrichtung die Zuordnung ausschließt, auch nicht an den
  Client selbst.

### Keycloak: Verwalterkonten schützen

**Wann:** nur wenn sich Verwalterkonten im verwalteten Realm nicht vermeiden lassen. Verwalterkonto ist jeder Benutzer
und Service-Account mit Rechten aus `realm-management`, unmittelbar, über eine Gruppe oder eine zusammengesetzte Rolle,
auch der eines weiteren Connectors, nicht aber der eigene. Der Schritt ist dann **Pflicht**.

**Voraussetzungen:** die Einrichtung oben bis Schritt 4, Administratorzugang zum Realm, eine Liste aller
Verwalterkonten.

**Schritte:**

1. Legen Sie eine eigene Gruppe an. Nehmen Sie sie **weder** in die Positivliste **noch** in die Berechtigung auf
   `Groups` auf.
2. Nehmen Sie **jedes** Verwalterkonto unmittelbar als Mitglied auf, nicht über eine Untergruppe:
   `PUT /{realm}/users/{benutzer}/groups/{gruppe}`.
3. Legen Sie am Client `admin-permissions` eine zweite Richtlinie an, die den Service-Account des Connectors nennt,
   diesmal **verneinend**: wie in Schritt 4 oben, mit `logic` = `NEGATIVE`.
4. Legen Sie mit dieser Richtlinie eine Berechtigung mit `resourceType` = `Groups`, `resources` = die geschützte Gruppe
   und **beiden** `scopes` `manage-members` und `manage-membership-of-members` an. Mit `manage-members` allein kann
   der Connector ein Mitglied noch in Gruppen aufnehmen.
5. Teilen mehrere Connectoren den Realm, wiederholen Sie Schritt 3 und 4 je Connector und prüfen Sie jeden.

**Erfolg:** Mit den Zugangsdaten des Connectors wird an einem Mitglied jeder dieser Versuche mit 403 verweigert:
Kennwort setzen (`PUT /{realm}/users/{benutzer}/reset-password`), E-Mail-Adresse ändern, deaktivieren, aktivieren,
löschen, in eine Gruppe der Positivliste aufnehmen, aus ihr und aus der geschützten Gruppe nehmen. Lesen und suchen
kann er das Mitglied weiterhin. Versuchen Sie auch, durch eine Änderung des Benutzers mit `credentials` ein Kennwort
zu setzen; erwartet ist ebenfalls 403. Antwortet Keycloak anders, prüfen Sie mit Ihrem Administratorzugang, ob ein
Kennwort gesetzt wurde; wurde es gesetzt, lassen Sie den Connector nicht arbeiten. Prüfen Sie alles für jeden
Connector.

**Wenn es scheitert:** Gelingt ein Versuch, fehlt die Mitgliedschaft, ein `scope` (Schritt 4) oder die Richtlinie ist
nicht verneinend (Schritt 3). Lassen Sie den Connector nicht arbeiten, bis alle verweigert werden.

**Pflege:** Nehmen Sie ein neues Verwalterkonto in die Gruppe auf, **bevor** es seine Rechte erhält. Wiederholen Sie die
Versuche unter **Erfolg** nach jedem Wechsel der Keycloak-Version.

> **Wer in der Gruppe fehlt, ist übernehmbar, und das Framework merkt das nicht.** Gleichen Sie die Mitglieder selbst
> regelmäßig mit allen Konten ab, die Rechte aus `realm-management` tragen.

**Grenzen:**

- Rollen der Positivliste kann ein Mitglied weiterhin erhalten **und verlieren**, auch über den Connector. Gruppen
  kann der Connector ihm weder geben noch entziehen.
- Ist ein Mitglied ein **verwaltetes Konto**: **Eine Sicherheitssperre wirkt in diesem Ziel nicht. Ein Austritt
  entzieht allein die Rollen;** das Konto bleibt aktiv und behält seine Gruppen mit deren Rechten. Der Auftrag endet im
  dauerhaften Fehlerstatus. Deaktivieren Sie es und entfernen Sie die Gruppen mit den Mitteln von Keycloak.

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


