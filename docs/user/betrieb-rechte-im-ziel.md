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
2. Geben Sie ihr nur, was [Rechte im Ziel begrenzen](#rechte-im-ziel-begrenzen-nachschlagen-je-ziel) für das Ziel nennt,
   und lesen Sie dort, was das Ziel damit **begrenzt** und was **nicht**.
3. Übergeben Sie den Verweis auf ihre Zugangsdaten in der
   [Betreiberbindung](ziele-und-quellen.md#betreiberbindungen-übergeben).
4. [Prüfen Sie die Begrenzung](#die-begrenzung-prüfen).

> **Verlassen Sie sich bei keinem Ziel darauf, dass es die Identität auf die Zuordnungen der Positivliste begrenzt.
> Behandeln und schützen Sie ihre Zugangsdaten wie die eines Administrators des Bereichs, den die Einrichtung
> umfasst.** Die Positivliste begrenzt nur, was das Framework selbst zuordnet; ein kompromittierter oder fehlerhafter
> Connector hält sich nicht daran. Was das je Ziel bedeutet:
> [Überschussrechte und Schadensradius](#überschussrechte-und-schadensradius).

> **Sorgen Sie dafür, dass nichts aus der Positivliste Weiteres vermittelt:** keine Gruppe, die Mitglied einer Gruppe
> mit mehr Rechten ist, keine zusammengesetzte Rolle und keine Datenbankrolle, die Mitglied vordefinierter,
> Superuser- oder anderer weitreichender Rollen ist. Prüfen Sie das auch nach Änderungen im Ziel; das Framework prüft
> es nicht. Was unten als begrenzt steht, gilt für unmittelbare Zuordnungen.

## Die Begrenzung prüfen

1. Versuchen Sie mit den Zugangsdaten der Identität **unmittelbar am Ziel** jede Art von Operation, die das
   [Nachschlagen für das Ziel](#rechte-im-ziel-begrenzen-nachschlagen-je-ziel) als **begrenzt** nennt.
2. **Erfolg:** Das Ziel verweigert jede. Gelingt eine, hat die Identität Überschussrechte: Rechte entziehen und erneut
   prüfen.
3. Gleichen Sie außerdem die vergebenen Rechte mit dem Nachschlagen ab.

**Grenzen:** Eine Verweigerung zeigt allein, dass das Ziel die versuchte Operation verweigert, nicht dass die Identität
keine weiteren Rechte hat. Für AWS IAM, AWS IAM Identity Center, Azure RBAC und Google Workspace / Cloud Identity sowie
SAP SuccessFactors sagt das Framework keine Begrenzung durch das Ziel zu. Emulationen belegen die Begrenzung im Ziel
nicht.

## Überschussrechte und Schadensradius

**Für wen:** für den Plattformbetreiber und den Security Officer, die das Restrisiko eines Ziels bewerten.

Überschussrechte sind Rechte der technischen Identität, die die Einrichtung im Ziel geben muss oder nicht wegnehmen
kann, obwohl das Framework sie für die Positivliste nicht braucht. Welche das je Ziel sind, steht im
[Nachschlagen je Ziel](#rechte-im-ziel-begrenzen-nachschlagen-je-ziel) unter **Nicht begrenzt**. Was dort weder als
begrenzt noch als nicht begrenzt steht, sagt das Framework nicht zu.

**Wer die Zugangsdaten einer technischen Identität hat, wirkt im ganzen Bereich ihrer Einrichtung, nicht nur in der
Positivliste, und mit allem, was dort als nicht begrenzt steht, auch darüber hinaus:**

| Identität | Schadensradius | Was sie dort kann, ohne dass das Ziel es abweist |
|---|---|---|
| Keycloak | der Realm des Ziels | Kennwort und E-Mail-Adresse jedes ungeschützten Benutzers setzen, auch eines Administrators, und ihn so übernehmen, ihn ändern, deaktivieren und löschen; sich selbst Rollen der Positivliste geben; die Geheimnisse der Clients der Positivliste lesen und sich als sie anmelden. Vermittelt eine Rolle oder Gruppe der Positivliste Verwaltungsrechte, gibt sie sich diese; Mitgliedern der geschützten Gruppe gibt und entzieht sie Rollen der Positivliste. Ob sie sich andere Rollen oder Gruppen geben oder den Realm ändern kann, ist nicht zugesagt |
| SCIM | der ganze Dienst; keine Begrenzung zugesagt | mit der Einrichtung jeden Benutzer und jede Gruppe ändern, auch Mitgliedschaften außerhalb der Positivliste, und beliebige Attribute von Benutzern schreiben, auch nicht abgebildete; ohne Zugriffssteuerung des Dienstes alles, was das Token erlaubt |
| LDAP (OpenLDAP) | die Teilbäume der Abbildung, dazu Gruppen außerhalb, die einen DN aus ihnen nennen, und Verweise nach Namen, auch außerhalb des Verzeichnisses (etwa `sudoers`) | Einträge mit eigenem Kennwort anlegen und sich als sie anmelden; einen vorhandenen löschen und unter demselben DN mit eigenem Kennwort neu anlegen; sich und andere in Gruppen des Teilbaums außerhalb der Positivliste aufnehmen und Gruppen anlegen; Einträge von Administratoren im Teilbaum ändern und löschen; einen DN, den eine Gruppe außerhalb nennt, übernehmen |
| LDAP, Konto für Verweise | die festgelegten Suchbasen; keine Begrenzung zugesagt | Verweise dort lesen und entfernen, bei einer gemeinsamen Basis auch die eines anderen Mandanten |
| Active Directory (AD-kompatibel) | die Such-Basis, die Gruppen der Positivliste und was die Domäne jedem Konto gibt | Konten mit eigenem Passwort anlegen, aktivieren und sich als sie anmelden, sich an ihnen als Besitzer das Recht zum Zurücksetzen geben; jeden Benutzer der Such-Basis ändern, deaktivieren und löschen, bei Delegation aller Benutzereigenschaften auch anmelderelevante; sich und Konten außerhalb der Such-Basis in Gruppen der Positivliste aufnehmen; was die Domäne jedem Konto gibt, etwa DNS-Einträge anlegen und Attribute des eigenen Kontos schreiben. Für Microsoft Active Directory ist keine Begrenzung zugesagt |
| Kubernetes RBAC | der Cluster bzw. die Namespaces des Geltungsbereichs, dazu die Rechte jeder benannten Rolle | sich jede benannte Rolle geben und ihre Rechte nutzen, bei clusterweiten Bindungen im ganzen Cluster; fremde Bindungen löschen, auch auf `cluster-admin` und die der Cluster-Komponenten; Bindungen benannter Rollen umschreiben; nicht benannte Rollen ohne Regeln oder mit einem Teil ihrer eigenen Rechte binden, auch wenn sie später Regeln erhalten; ein gleichnamig neu angelegtes Dienstkonto erhält die Rechte einer alten Bindung; Namen mit `system:` schließt allein das Framework aus |
| HashiCorp Vault | alle Entities und die Gruppen mit dem Präfix, dazu die Rechte jeder benannten Policy | benannte Policies an jede andere Entity und an Gruppen mit dem Präfix setzen, auch an sich über eine solche Gruppe; fremde Policies von anderen Entities entfernen; `metadata` jeder anderen Entity schreiben. Gruppen mit dem Präfix anlegen und sich und andere in sie aufnehmen; eine Zuordnung zu einer benannten Policy wirkt auch, wenn die Policy erst später angelegt oder neu angelegt wird. Für OpenBao und Vault Enterprise ist keine Begrenzung zugesagt |
| JDBC, Zeilen in Tabellen | die abgebildeten Tabellen samt dem, was Fremdschlüssel mitlöschen | jeden Wert in die Rollenspalte schreiben; Zeilen anderer Herkunft ändern und löschen; temporäre Tabellen anlegen |
| JDBC, Konten und Rollen | der ganze Datenbank-Cluster, dazu die Rechte übernommener und angelegter Konten bis zu einer Superuser-Mitgliedschaft | Rollen der Positivliste jedem Konto und sich selbst geben und annehmen, ihnen Anmeldung und Kennwort geben, sie ändern, umbenennen, verschachteln und, ohne Abhängigkeiten, löschen; Rollen unter beliebigem Namen anlegen; das Kennwort übernommener und angelegter Konten setzen und sich als sie anmelden, mit allen Rechten, die der Betrieb ihnen gibt |
| AWS IAM | das AWS-Konto; keine Begrenzung zugesagt | alles, was die Einrichtung erlaubt: wie ein Administrator des Kontos |
| AWS IAM Identity Center | die Instanz und die genannten Konten; keine Begrenzung zugesagt | wie ein Administrator der Instanz und der genannten Konten |
| Azure RBAC | der Geltungsbereich; keine Begrenzung zugesagt | wie ein Administrator des Geltungsbereichs |
| Google Workspace / Cloud Identity | die Domäne; keine Begrenzung zugesagt | wie ein Administrator der Domäne |
| SAP SuccessFactors, Ziel | das Personalsystem; keine Begrenzung zugesagt | wie ein Administrator des Personalsystems; ohne [Bindung des OAuth-Clients](#oauth-client-an-die-technische-identität-binden) Token für jeden Business-Benutzer |
| SAP SuccessFactors, Quelle | die abgebildeten Objekte und Felder aller betroffenen Personen; keine Begrenzung zugesagt | alle diese Personaldaten lesen; ohne Bindung des OAuth-Clients Token für jeden Business-Benutzer |

**Was den Schaden begrenzt:**

- **Das Ziel,** soweit das Nachschlagen etwas als **begrenzt** nennt und Sie es [geprüft](#die-begrenzung-prüfen) haben.
- **Sie, indem Sie die Zugangsdaten im Ziel widerrufen** oder die Identität dort deaktivieren. Das Framework kann die
  technische Identität nicht sperren. Den Wert aus Ihrer Secret-Verwaltung zu entfernen hilft gegen entwendete
  Zugangsdaten nicht: Wer sie hat, meldet sich weiter am Ziel an.
- **Die [Prüfung auf Abweichungen](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln)** meldet Änderungen an
  verwalteten Konten und Zuordnungen in dem Bereich, den sie liest, im Abstand von `DRIFT_CHECK_INTERVAL`. Sie
  erkennt, sie verhindert nicht.
- **Das Audit des Ziels.** Handlungen mit den Zugangsdaten außerhalb des Frameworks stehen nicht in dessen Audit,
  allein in dem des Ziels. Schalten Sie es ein und werten Sie es aus.

**Was ihn nicht begrenzt:** die Positivliste, die
[Sicherheitssperre](identitaeten-verwalten.md#eine-identität-sofort-sperren) und der Notfallentzug. Sie wirken auf die
Aufträge des Frameworks und auf Identitäten und Nachweise, die es verwaltet, nicht auf die technische Identität eines
Connectors.

## Bei Verdacht auf entwendete Zugangsdaten

**Anlass:** Die Zugangsdaten einer technischen Identität sind möglicherweise in fremder Hand, oder das Audit des Ziels
zeigt Änderungen, zu denen kein Auftrag gehört.

1. Widerrufen Sie die Zugangsdaten im Ziel (neues Client-Geheimnis, neues Kennwort, Token widerrufen) oder
   deaktivieren Sie die Identität dort.
2. Ab dann scheitern die Aufträge an dieses Ziel, je nach Antwort des Ziels mit `CREDENTIALS_INVALID` oder
   `INSUFFICIENT_RIGHTS`. Haben Sie auch den Wert hinter dem Verweis entfernt, wiederholt das Framework die Aufträge,
   bis er wieder auflösbar ist. **Sicherheitssperren und Austritte wirken in diesem Ziel in dieser Zeit nicht;** sperren
   Sie dringende Konten mit den Mitteln des Ziels.
3. Werten Sie das Audit des Ziels für den Zeitraum aus. Suchen Sie im Schadensradius der Tabelle oben nach den
   schwersten Folgen: neue Konten, gesetzte Kennwörter, neue Zuordnungen, gelöschte Bindungen.
4. Legen Sie die neuen Zugangsdaten unter dem bisherigen Verweis der
   [Betreiberbindung](ziele-und-quellen.md#betreiberbindungen-übergeben) ab und
   [nehmen Sie die Aufträge wieder auf](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden). Bei
   JDBC wechseln Sie das Kennwort, nicht die Rolle.

**Grenzen:** Was zwischen Entwendung und Widerruf im Ziel geschah, nimmt das Framework nicht zurück. Die Prüfung auf
Abweichungen stellt bei `RECONCILE_MANAGED` allein verwaltete Objekte wieder her; fremde Konten, Bindungen und
Zuordnungen außerhalb der Positivliste meldet sie höchstens.

## OAuth-Client an die technische Identität binden

**Wann:** vor dem Anbinden von SAP SuccessFactors, als Quelle und als Ziel. **Pflichtkonfiguration des Betreibers.**

**Warum:** Wer den privaten Schlüssel hat, fordert Token für jeden Benutzer an, den der Client zulässt. Ohne Bindung
sind das alle Business-Benutzer, auch Personaladministratoren; die begrenzten Rechte der technischen Identität
schützen dann nicht.

**Begriffe:** Unsere technische Identität ist in SAP SuccessFactors ein **„business user“** mit API-Rechten. Ein
**„technical user“** ist dort etwas anderes: ein vom System für die Integration mit anderen SAP-Produkten erzeugter
Benutzer. Tragen Sie keinen ein.

1. Registrieren Sie je einen eigenen Client für die Quelle und für das Zurückschreiben, je mit eigenem Schlüssel.
2. Schalten Sie in der Registrierung **„Bind to Users“** ein.
3. Tragen Sie unter „User IDs“ **allein** die Benutzerkennung dieser einen technischen Identität ein. Binden Sie nicht
   allein „technical users“: Dann dürfte zusätzlich jeder Business-Benutzer Token anfordern.
4. Kommt das Token von einem Identity Provider oder über OpenID Connect, sorgen Sie dort für dasselbe.

**Erfolg:** Mit dem Schlüssel erhält allein die technische Identität ein Token; eine Anforderung für einen anderen
Benutzer, etwa im Test-Mandanten für einen Administrator, wird abgewiesen. Das Framework prüft das nicht.

**Wenn es scheitert:** Erhält ein anderer Benutzer ein Token, setzen Sie weder Quelle noch Ziel ein, korrigieren Sie die
Bindung und tauschen Sie den Schlüssel, wenn er schon in Gebrauch war.

## Rechte im Quellsystem begrenzen

**Wann:** vor dem Anbinden von SAP SuccessFactors als führender Quelle. **Pflichtkonfiguration des Betreibers.**

1. Richten Sie eine eigene technische Identität nur für die Quelle ein, nicht die des Zurückschreibens.
2. Geben Sie ihr Ansichtsrechte an den abgebildeten Objekten und Feldern aller betroffenen Personen und an
   `EmpEmployment.isECRecord`, `.assignmentClass` und `.endDate` sowie `User.isPrimaryAssignment`, die die Quelle immer
   liest; für inaktive Benutzer das Recht zum Export von Benutzern.
3. Geben Sie das Ansichtsrecht „Hiring Not Completed“ („Employee Data“, „Employment Details“). Ohne es erkennt die
   Quelle Bewerber nicht, und jeder Lauf scheitert.
4. Geben Sie ihr kein Recht zum Schreiben.

**Erfolg:** Ein Probelauf zeigt die erwarteten Werte, und ein Schreibversuch mit ihren Zugangsdaten wird abgewiesen.
Das Framework prüft die Rechte nicht.

**Wenn es scheitert:** Fehlt ein Ansichtsrecht, kann ein Feld leer erscheinen, als hätte die Person keinen Wert; geben
Sie dann keinen angehaltenen Lauf frei. Ein verborgenes `endDate`, das leer erscheint, lässt jedes Verhältnis laufend
wirken: Es entsteht kein Austrittsdatum, und nichts meldet es. Fehlt eine dieser festen Eigenschaften ganz, scheitert
der Lauf.

## Rechte im Ziel begrenzen (Nachschlagen je Ziel)

### Keycloak (`keycloak`)

**Wann:** vor der Freigabe der Abbildung, und erneut vor jeder Änderung, die der Positivliste eine Rolle, eine Gruppe
oder Rollen eines weiteren Clients hinzufügt. Diese Einrichtung ist **Pflicht**, kein Beispiel.

**Voraussetzungen:**

- eine unterstützte Keycloak-Version, an der sich die Einrichtung unten herstellen lässt; die geprüfte Version nennt
  der Release-Nachweis. Eine Version, an der die Einrichtung nicht gelingt, ist nicht unterstützt; weitere Rollen
  ersetzen die Berechtigungen nicht. Die Schritte nutzen die Admin-API,
- ein anderer Realm als `master`, dessen Name das Framework annimmt: kein Name, der sich als `master` lesen lässt (nach
  Zerlegung mit NFKD, ohne jedes Zeichen außer `A`–`Z`, `a`–`z`, `0`–`9` und lateinischen Buchstaben, `A`–`Z`
  kleingeschrieben, genau sechs Zeichen, jedes der Buchstabe von `master` an seiner Stelle oder ein lateinischer
  Buchstabe außerhalb von ASCII; auch nicht `maſter`, `mästér`, `maßter`, `mæster` oder `mas-ter`), nicht leer, ohne
  Leerraum am Anfang oder Ende, ohne einzelnes Surrogat, ohne die Zeichen
  `:` `/` `?` `#` `@` `!` `$` `&` `(` `)` `*` `+` `,` `;` `=` `[` `]` `\`, weder `.` noch `..` und höchstens 255
  Zeichen (Unicode-Codepunkte); Zeichen außerhalb von ASCII sind zulässig. Eine Abbildung mit einem anderen Namen
  weist das Framework beim Vorlegen und Freigeben ab (`CONNECTOR_CONFIGURATION_INVALID`); ein Auftrag mit ihr endet
  dauerhaft mit `MAPPING_VIOLATION`, ohne Verbindung zu Keycloak
  ([Schema der Abbildung](ziele-und-quellen.md#nachschlagen-schema-der-abbildung)),
- eine Kollation der Datenbank von Keycloak, die `master` aus keinem Namen liest, den die Regel oben nicht als
  `master` erkennt (etwa über einen Buchstaben einer anderen Schrift oder einen Buchstaben, den sie als zwei liest);
  das Framework erkennt eine solche Gleichsetzung nicht, und Zugangsdaten des Connectors im Realm `master` gibt es
  nicht: Mit ihnen erhielte ein solcher Auftrag ein Token; der Selbsttest (unten) findet dort den Client
  `realm-management` nicht und hält ihn mit `INSUFFICIENT_RIGHTS` ohne weiteren Aufruf auf,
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
   Gruppe oder zusammengesetzte Rolle: Jede weitere Rolle aus `realm-management` gibt dem Client Verwaltungsrechte, die
   er nicht braucht. Der Keycloak-Connector verweigert dann jede Arbeit in diesem Realm (Selbsttest, unten).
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

Den ersten Punkt prüft der Keycloak-Connector selbst (Selbsttest): in jedem Auftrag und in jedem Lesen des
Istzustands, nachdem er das Token erhalten hat und **bevor er im Ziel etwas anderes liest oder schreibt**. Er sucht den
Client `realm-management` und seinen eigenen Service-Account `service-account-<Client-ID>` und liest dessen effektive
Rollen an `realm-management`. Findet er Client oder Benutzer nicht genau einmal oder nennt die Antwort nicht genau die
vier Rollen — sie ist leer, eine fehlt oder eine weitere ist dabei, gleich ob unmittelbar, aus einer Gruppe oder aus
einer zusammengesetzten Rolle —, endet der Auftrag dauerhaft mit `INSUFFICIENT_RIGHTS`, ohne weiteren Aufruf: kein
Deaktivieren, kein Entzug, keine Anlage. Ebenso endet er, wenn Keycloak auf einen dieser Aufrufe mit 403 oder 404
antwortet oder eine Antwort liefert, die der Connector nicht lesen kann. Das Ergebnis gilt allein für diesen Auftrag.
`query-users` und `query-groups` nennt Keycloak auch allein aufgrund von `view-users`; ob Sie sie unmittelbar
zugewiesen haben, prüft der Selbsttest deshalb nicht. Den Service-Account findet er über seinen Namen; dass Keycloak ihn
nach der Client-ID benennt, setzt er voraus.

> **Eine versehentlich vergebene Rolle aus `realm-management` legt den Connector still,** auch Sicherheitssperren und
> Austritte in diesem Realm. Vergeben Sie dem Client nichts nebenbei, auch nicht über Gruppen, zusammengesetzte Rollen
> oder Voreinstellungen des Realms, und prüfen Sie nach jeder Änderung am Client den ersten Punkt.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| Aufträge mit `CREDENTIALS_INVALID` | Der Client-Scope `kc-admin-api` fehlt oder ist nur optional (Schritt 2); die Admin API weist den Aufruf dann mit 401 ab |
| **Alle** Aufträge mit `INSUFFICIENT_RIGHTS` | Der Selbsttest scheitert: Eine der vier Rollen fehlt oder eine weitere aus `realm-management` ist vergeben, auch über eine Gruppe (Schritt 3; mit `view-realm` ist die Antwort leer), oder die Berechtigung auf `Clients` nennt `realm-management` nicht (Schritt 5). Die Bestandsaufnahme führt der Keycloak-Connector noch nicht |
| Ein Auftrag mit `INSUFFICIENT_RIGHTS` | Keycloak verweigert den Aufruf: eine Berechtigung fehlt (Schritt 5), oder das Konto steht in der [geschützten Gruppe](#keycloak-verwalterkonten-schützen) |
| Ein Auftrag mit `TARGET_DEFINITION_MISSING` | Die Rolle oder Gruppe fehlt, oder sie bzw. der Client der Rolle steht in keiner Berechtigung (Schritt 5), oder die Client-Rolle enthält Verwaltungsrechte: Keycloak führt sie dann nicht als zuweisbar |
| **Alle** Aufträge mit Zuordnungen mit `TARGET_DEFINITION_MISSING` | Ein Client, den die Positivliste nennt, wird nicht gefunden: Er fehlt oder steht nicht in der Berechtigung auf `Clients` (Schritt 5). Deaktivieren und die Entzüge ohne diesen Client sind trotzdem ausgeführt |

Beheben Sie die Ursache und [nehmen Sie die Aufträge wieder
auf](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

**Pflege:** Jede Rolle, Gruppe und jeder Client der Positivliste steht in der Berechtigung seines Typs. Ergänzen Sie
sie **vor** der Freigabe der geänderten Abbildung. Nehmen Sie etwas erst heraus, wenn die
[Entzüge erfolgreich waren](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen). Prüfen Sie nach
jeder Änderung einer Berechtigung mit den Zugangsdaten des Clients, dass das Ergänzte nutzbar ist und das Zuweisen
außerhalb der Berechtigungen weiter mit 403 verweigert wird.

> **Eine Client-Rolle nehmen Sie erst aus der Positivliste, wenn ihre Zuordnungen entzogen sind,** auch beim
> Streichen eines ganzen Clients. Das Framework weist die Freigabe sonst ab (`CONNECTOR_CONFIGURATION_INVALID`),
> [auch wenn der Client in Keycloak nicht mehr
besteht](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen).
> Zuordnungen, die jemand anders in Keycloak gesetzt hat, kennt es nicht unbedingt: Prüfen Sie vor dem Streichen eines
> Clients mit Ihrem Administratorzugang, dass kein Benutzer mehr eine seiner Rollen trägt
> (`GET /{realm}/clients/{client}/roles/{rolle}/users`). Danach sieht das Framework sie nicht mehr: Es entzieht und
> meldet sie nicht.

**Wenn eine Berechtigung fehlt:** Niemand prüft das vorab, auch der Selbsttest nicht. Ein Auftrag, der sie braucht,
endet im dauerhaften Fehlerstatus. Das Deaktivieren und die Entzüge, die sie nicht brauchen, führt er trotzdem aus. Ohne
die Berechtigung
auf `Roles` sieht der Connector bestehende Rollen weiter, Keycloak verweigert aber den Entzug. Fehlt die Sicht auf
einen Client der Positivliste, findet der Connector ihn nicht und scheitert, statt dessen Rollen für entzogen zu
halten.

**Vor dem produktiven Betrieb:** Prüfen Sie an Ihrer Keycloak-Version **mit den Zugangsdaten dieses Clients**, nicht
als Administrator:

- an einem Testbenutzer: anlegen, suchen, lesen, ändern, **deaktivieren**, aktivieren, löschen, eine Rolle und eine
  Gruppe der Positivliste zuweisen, zurücklesen und **entziehen**,
- das Kennzeichen des Eigentumsnachweises: schreiben und lesen; die übrigen Attribute der Abbildung schreibt der
  Keycloak-Connector noch nicht (unten),
- das Auflisten der Benutzer über mehrere Seiten, möglichst mit einem Bestand in der Größe Ihres Realms,
- erhalten Programme Rechte, an einem Test-Service-Account: finden, Rolle zuweisen, Gruppe beitreten, Zuordnungen
  lesen, Client-Rolle entziehen, Gruppe verlassen, deaktivieren und aktivieren.

Scheitert etwas, setzen Sie den Connector nicht produktiv ein: Ohne Deaktivieren und Entziehen wirken Sperre und
Austritt nicht.

**Was der Keycloak-Connector noch nicht führt:**

- **Attribute der Abbildung:** Bei der Anlage sendet er allein Benutzernamen, `enabled` und das Kennzeichen des
  Eigentumsnachweises. Weitere Attribute, auch freigeschaltete Felder, setzt und vergleicht er nicht.
- **Löschen:** Einen Benutzer löscht er nicht, auch wenn die Abbildung das Löschen zulässt. Wird eine Person gelöscht,
  stellt das Framework keinen Löschauftrag, sondern einen zum Deaktivieren ohne Zuordnungen: Das Konto wird
  deaktiviert, die Zuordnungen der Positivliste werden entzogen, und das Konto bleibt bestehen. Ein ausdrücklicher
  Auftrag zum Löschen an den Connector löscht ebenfalls nicht: Er entzieht allein die Zuordnungen und deaktiviert
  nicht. Löschen Sie das Konto mit den Mitteln von Keycloak.
- **Konten von Programmen:** Von den Regeln für Service-Accounts hält er allein zwei: Er legt keinen an
  (`MAPPING_VIOLATION`), und einen Auftrag auf seinen eigenen weist er ab (`PRIVILEGE_EXCEEDED`). Die Bestandsaufnahme
  liest er nicht, Verwaltungsrechte eines Service-Accounts erkennt er nicht, und eine Rolle aus `realm-management` in
  der Positivliste weist er nicht ab: Nehmen Sie keine auf.

**Was der Connector sieht und was nicht:**

- Er sieht Realm-Rollen, Gruppen und die Rollen der Clients, die die Positivliste nennt, auch außerhalb der
  Positivliste. Solche fremden Zuordnungen meldet die
  [Prüfung auf Abweichungen](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln); das Framework ändert sie nie.
- Die Standard-Rolle des Realms lässt er außer Betracht: nie gemeldet, nie zugeordnet, nie entzogen. Als ihr Name gilt
  `default-roles-` mit dem Realm-Namen in Kleinschreibung, und zwar unter jeder dieser Kleinschreibungen: ohne
  Sprache, nach Türkisch bzw. Aserbaidschanisch (`I` wird `ı`; Realm `KUNDEI`: auch `default-roles-kundeı`) und nach
  Litauisch. So bildet Keycloak den Namen je nach Sprachumgebung seines Servers. Verglichen wird genau, mit Groß- und
  Kleinschreibung: Eine Realm-Rolle, die sich von jedem dieser Namen allein in der Schreibweise unterscheidet, ist
  keine Standard-Rolle. Nennen Sie keinen dieser Namen in der Positivliste (`CONNECTOR_CONFIGURATION_INVALID`).
  Verlangt ein Auftrag einen, ordnet das Framework ihn nie zu: Nennt die Positivliste ihn, endet der Auftrag nach den
  Entzügen dauerhaft mit `MAPPING_VIOLATION`, sonst mit `PRIVILEGE_EXCEEDED`. Führt der Realm eine andere Rolle unter
  einem dieser Namen, behandelt der Connector sie ebenso; führt er seine Standard-Rolle unter einem anderen Namen, gilt
  sie als gewöhnliche Realm-Rolle. Welche Rechte die Standard-Rolle vermittelt, prüfen Sie selbst.
- **Rollen anderer Clients sieht er nicht,** auch wenn sie zugewiesen sind: Keycloak antwortet dann mit einer leeren
  Liste. Suchen Sie sie mit den Mitteln von Keycloak.

**Was Keycloak mit der Einrichtung begrenzt:** Anderen Benutzern kann der Client keine Rollen und Gruppen außerhalb der
Berechtigungen zuweisen, auch nicht die selbst getragene Rolle `view-users` oder eine Client-Rolle, die `manage-users`
enthält; sich selbst kann er `manage-users` nicht geben. Er kann weder Clients noch Rollen anlegen, andere Clients nicht
ändern, sich nicht als andere ausgeben und die Geheimnisse nicht genannter Clients nicht lesen.

**Was es nicht begrenzt:**

- **Übernahme von Benutzern:** Der Client kann Kennwort und E-Mail-Adresse jedes ungeschützten Benutzers setzen, auch
  eines Administrators, und ihn ändern, deaktivieren und **löschen**. Verwahren Sie seine Zugangsdaten wie die eines
  Administrators der Benutzer. Das Framework ruft Operationen an Zugangsdaten nie auf. Wollen Sie das Setzen von
  Kennwörtern durch eine weitere Berechtigung unterbinden, prüfen Sie danach Ändern, Deaktivieren und Löschen erneut:
  Sie können mit verweigert werden, und dann wirken Sperre und Austritt nicht.
- **Sich selbst:** Er kann sich selbst Rollen der Positivliste geben; nur das Framework hält sich zurück. Ob er sich
  andere Rollen oder Gruppen geben oder die Konfiguration des Realms ändern kann, sagt das Framework nicht zu.
- **Client-Geheimnisse:** Die Geheimnisse der Clients, deren Rollen die Positivliste nennt, bleiben für diesen Client
  lesbar, und er kann sich als sie anmelden. Nehmen Sie keine Rollen eines Clients in die Positivliste, dessen
  Geheimnis er nicht kennen darf.
- **Selbsttest:** Er prüft allein die Rollen des Service-Accounts am Client `realm-management`. Fehlende oder zu
  weite Berechtigungen, Rollen außerhalb von `realm-management` und die geschützte Gruppe erkennt er nicht.
  **Solange er scheitert, wirken auch Sicherheitssperre und Austritt in diesem Ziel nicht;** sperren Sie dann mit den
  Mitteln von Keycloak.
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
von `User` begrenzen. Keine Bulk-Operation, kein Schreibrecht auf Schema oder Konfiguration des Dienstes.

- **Begrenzt:** Das sagt das Framework nicht für jeden Dienst zu. Prüfen Sie an Ihrem Dienst, ob er das Löschen von
  Gruppen, andere Ressourcentypen, Änderungen an Schema und Konfiguration und Bulk-Operationen verweigert.
- **Nicht begrenzt:** Mit Änderungsrecht auf Benutzer kann die Identität auch Attribute schreiben, die die Abbildung
  nicht nennt. Prüfen Sie, ob Ihr Dienst aus solchen Attributen Rechte ableitet. Kennt der Dienst keine Rechte,
  begrenzt er nichts; schützen Sie das Token entsprechend.
- **Bleibt stehen:** Löschen Sie einen Benutzer im Dienst, kann seine `id` Mitglied der Gruppen bleiben; das Framework
  entfernt keine `id`, die es nicht als Zuordnung führt. Prüfen Sie, ob Ihr Dienst die `id` eines gelöschten Benutzers
  erneut vergibt; dann erbt ein neuer Benutzer die Mitgliedschaft.

### LDAP (`ldap`)

Legen Sie Benutzer und Gruppen in getrennte Teilbäume und geben Sie dem Servicekonto **höchstens** diese
Zugriffsregeln:

- an der Basis der Abbildung und am Container der Gruppen: `entry` und `objectClass` lesen,
- im Teilbaum der Benutzer: Einträge anlegen und löschen; `entry`, `objectClass`, die Attribute der Abbildung und das
  Attribut des Kennzeichens lesen und schreiben,
- bei den Gruppen: an `entry` der Einträge und `children` des Containers nur hinzufügen, nie löschen oder
  schreiben; die Attribute der Abbildung einschließlich `member` pflegen,
- `entryUUID` lesen; kein Recht an `userPassword` und an anderem.

Setzen Sie dazu eine Größengrenze, mit der das Konto den ganzen Bestand seitenweise lesen kann, bei OpenLDAP
`size.prtotal`.

**Ihr Verzeichnis muss Verweise nach DN nachziehen.** Gruppen nennen ihre Mitglieder nach dem DN. Beim Umbenennen,
Verschieben und Löschen eines Eintrags muss das Verzeichnis jeden Verweis auf ihn nachziehen oder entfernen, auch in
Gruppen außerhalb des Teilbaums und in anderen Datenbanken. Ist der Eintrag das einzige Mitglied, setzt es einen
Platzhalter an seine Stelle. Sonst erhält, wer den früheren DN bekommt, die Rechte dieser Gruppen. Das Framework prüft
nichts davon. Kann Ihr Verzeichnis das nicht, brauchen Sie einen eigenen Connector.

Bei OpenLDAP:

1. Wählen Sie einen **Platzhalter-DN**, an dem das Servicekonto weder anlegen noch durch Umbenennen einen Eintrag
   ablegen kann, also außerhalb der Teilbäume, in denen es schreibt, etwa `cn=placeholder,ou=system,…`. Unter ihm darf
   sich niemand anmelden: kein Eintrag oder einer ohne Kennwort.
2. Richten Sie auf jeder Datenbank mit solchen Gruppen das Overlay `refint` ein, mit `olcRefintAttribute` für `member`,
   `uniqueMember` und jedes weitere Attribut, über das Einträge per DN Rechte erhalten, **und**
   `olcRefintNothing: <Platzhalter-DN>`. Ohne `olcRefintNothing` bleibt beim Löschen des einzigen Mitglieds dessen DN
   stehen. **Gemessen** ist das Verhalten von `refint` an einem Verzeichnis mit **einer** Datenbank, in der Einträge und
   Gruppen liegen. Liegen Gruppen in einer **anderen** Datenbank als der Eintrag, ist das **nicht gemessen**: Verlassen
   Sie sich dort nicht auf das Overlay, sondern prüfen Sie es selbst wie unten beschrieben.
3. Nennen Sie in der Abbildung denselben DN als `placeholderMemberDn`. Auch für ihn gilt Schritt 1.

**Prüfen Sie:** Nehmen Sie einen Testeintrag in zwei Gruppen auf, in einer davon als einziges Mitglied; benennen,
verschieben und löschen Sie ihn. Nach jedem Schritt darf keine Gruppe einen früheren DN nennen, und die Gruppe ohne
weiteres Mitglied nennt den Platzhalter. Versuchen Sie mit dem Servicekonto, einen Eintrag am Platzhalter-DN anzulegen
und einen eigenen dorthin umzubenennen: Beides muss scheitern. Liegen Gruppen in einer anderen Datenbank als der
Eintrag, nehmen Sie den Testeintrag auch in eine Gruppe dort auf und wiederholen Sie das Benennen, Verschieben und
Löschen; das ist Ihre Prüfung, das Framework und seine Messung decken sie nicht ab.

**Verweise nach Namen räumen Sie selbst auf.** Attribute wie `memberUid` nennen ein Konto nach seinem Namen; `refint`
erfasst sie nicht. Entfernen bzw. ändern Sie solche Verweise bei jedem Löschen und Umbenennen eines Kontos, auch
außerhalb des Verzeichnisses (etwa in `sudoers`-Dateien). Wer den Namen später bekommt, erhält sonst die Rechte. Zum
Finden und Entfernen im Verzeichnis hilft das Framework:
[Verweise auf gelöschte Konten finden und entfernen](ziele-und-quellen.md#verweise-auf-gelöschte-ldap-konten-entfernen).
Dafür richten Sie ein **zweites, eigenes Konto** ein, nicht das Servicekonto: lesen in den Suchbasen, in denen Sie
suchen, und Werte der Verweisattribute dort entfernen, sonst nichts; unter den Konto-Basen allein lesen. Schützen Sie
seine Zugangsdaten wie die eines Gruppenverwalters. Legen Sie die Basen in der Zielbindung fest
([`referenceScope`](ziele-und-quellen.md#betreiberbindungen-übergeben)). Teilen sich mehrere Mandanten ein Verzeichnis,
geben Sie je Mandant ein eigenes Konto mit Rechten allein in seinen Basen.

**Prüfen Sie die Rechte des Kontos am Verzeichnis selbst**, nicht über das Framework: Dessen `ACCESS_DENIED` folgt aus
`referenceScope` und sagt nichts darüber, was das Konto darf. Melden Sie sich mit dem Verweiskonto jedes Mandanten
unmittelbar am Verzeichnis an, etwa mit `ldapsearch` und `ldapmodify`, und versuchen Sie in einem Teilbaum eines
anderen Mandanten und außerhalb aller genannten Basen:

1. Einträge suchen und Verweisattribute lesen: Es darf nichts geliefert werden.
2. An einer Testgruppe einen Wert eines Verweisattributs hinzufügen und entfernen: Das Verzeichnis muss beides
   ablehnen.
3. Zur Gegenprobe dasselbe in einer eigenen Basis des Mandanten: Suchen und Entfernen müssen gelingen. Einen Wert
   eines Verweisattributs hinzuzufügen, ein anderes Attribut zu ändern und einen Eintrag anzulegen oder zu löschen muss
   auch dort scheitern.

Geprüft an OpenLDAP:

- **Begrenzt:** das Passwort eines vorhandenen Eintrags durch Ändern setzen; außerhalb des Teilbaums ändern, anlegen
  und löschen; Attribute außerhalb der Abbildung ändern; Gruppen löschen und umbenennen.
- **Nicht begrenzt:** Einträge mit selbst gewähltem Passwort anlegen und sich damit anmelden; **einen vorhandenen
  Eintrag löschen und unter demselben Namen mit eigenem Passwort neu anlegen**; Mitglieder in Gruppen des Teilbaums
  außerhalb der Positivliste aufnehmen und Gruppen anlegen; Einträge von Administratoren im Teilbaum ändern
  und löschen; den Namen (DN) übernehmen, den eine Gruppe außerhalb des Teilbaums nennt.

Handeln Sie danach: Legen Sie keine Administratoren und keine Gruppen mit Rechten in den Teilbaum, und nennen Sie in
Gruppen außerhalb des Teilbaums keine Einträge aus ihm.

### Active Directory (`active-directory`)

Delegieren Sie dem Servicekonto **höchstens** diese Rechte:

- an der Suchbasis und darunter: Benutzerobjekte anlegen und löschen,
- an diesen Benutzerobjekten: lesen, auflisten, löschen und Eigenschaften schreiben, **ohne erweiterte Rechte** (kein
  Zurücksetzen oder Ändern von Passwörtern) und ohne Recht an der Zugriffssteuerung,
- an den Gruppen der Positivliste: `member` lesen und schreiben.

Schreiben auf weniger Eigenschaften genügt, solange die Attribute der Abbildung, `userAccountControl`, `name` und `cn`
schreibbar und `pwdLastSet` lesbar bleiben. Keine Mitgliedschaft in Administratoren- oder Operatorengruppen.

**In der Suchbasis liegt kein Konto mit Verwaltungsrechten der Domäne.** Verschieben Sie solche Konten vor dem Einsatz
und prüfen Sie das regelmäßig; das Framework prüft es nicht.

Geprüft an einem AD-kompatiblen Verzeichnis, nicht an Microsoft Active Directory:

- **Begrenzt:** Passwörter fremder Konten zurücksetzen; in Administratoren-, Operatoren- und andere Gruppen außerhalb
  der Positivliste aufnehmen; außerhalb der Suchbasis schreiben (bis auf das unten Genannte); Gruppen anlegen, ändern
  und löschen.
- **Nicht begrenzt:** Konten mit selbst gewähltem Passwort anlegen und sich damit anmelden; sich an selbst angelegten
  Konten das Recht zum Zurücksetzen geben; jeden Benutzer der Suchbasis ändern, deaktivieren und löschen, auch
  anmelderelevante Eigenschaften; sich selbst und Konten außerhalb der Suchbasis in Gruppen der Positivliste aufnehmen;
  was die Domäne jedem Konto erlaubt, etwa DNS-Einträge anlegen.

Prüfen Sie an Ihrem Verzeichnis dieselben Punkte, und schützen Sie das Servicekonto wie einen Administrator der
Suchbasis.

### AWS IAM (`aws-iam`)

Permissions Boundary an der Identität. Anhängen und Lösen nur für die benannten verwalteten Policies (Bedingung auf die
Policy-ARN) und die benannten Benutzer, Gruppen und Rollen. Kein Löschen von Benutzern oder Gruppen (`iam:DeleteUser`,
`iam:DeleteGroup`), kein Anlegen oder Ändern von Policies oder Rollen, keine Zuordnung an die Identität des Connectors
selbst.

Was AWS davon durchsetzt, sagt das Framework nicht zu. Prüfen Sie es in Ihrem Konto und behandeln Sie die Identität wie
einen Administrator des Kontos. Ersetzen Sie eine Rolle oder Policy der Positivliste durch eine gleichnamige, gilt die
Zuordnung für die neue, auch mit anderem Inhalt; das Framework liest den Inhalt einer Definition nicht.

### AWS IAM Identity Center (`aws-identity-center`)

Rechte nur für die benannten Berechtigungssätze, Konten und Identity-Store-Objekte. Kein Löschen von Benutzern oder
Gruppen im Identity Store (`identitystore:DeleteUser`, `identitystore:DeleteGroup`), kein Anlegen oder Ändern von
Berechtigungssätzen.

Was AWS davon durchsetzt, sagt das Framework nicht zu. Prüfen Sie es in Ihrer Instanz und behandeln Sie die Identität
wie einen Administrator der Instanz und der genannten Konten. Ersetzen Sie einen Berechtigungssatz der Positivliste
durch einen gleichnamigen, gilt die Zuordnung für den neuen, auch mit anderem Inhalt; das Framework liest den Inhalt
einer Definition nicht.

### Kubernetes RBAC (`kubernetes`)

Rechte an Bindungen nur im Geltungsbereich; `bind` nur mit `resourceNames` der benannten Rollen und `get` auf diese,
kein `escalate`, kein Anlegen, Ändern oder Löschen von Rollen, keine eigenen Rechte an anderen Ressourcen.

- **Begrenzt, soweit keine benannte Rolle diese Rechte gibt** (jede benannte Rolle kann die Identität sich selbst
  geben): Rollen außerhalb der Liste binden, deren Rechte die Identität nicht hat, auch `cluster-admin`; Rollen anlegen
  und ändern; `cluster-admin`-Bindungen um Subjekte ergänzen; Secrets lesen ohne eine Bindung, die das gibt; Tokens für
  Dienstkonten erzeugen; sich als andere ausgeben.
- **Nicht begrenzt:** Die Identität kann **sich selbst** jede benannte Rolle geben und ihre Rechte nutzen, bei
  clusterweiten Bindungen im ganzen Cluster. Sie kann **fremde Bindungen löschen**, auch die auf `cluster-admin` und
  die der Cluster-Komponenten, und Bindungen benannter Rollen umschreiben. Sie kann Rollen ohne Regeln oder mit einem
  Teil ihrer eigenen Rechte binden, die später Regeln erhalten können.

Handeln Sie danach: Nehmen Sie keine Rolle in die Positivliste, deren Rechte der Connector nicht haben darf, etwa mit
Lesezugriff auf Secrets; legen Sie keine leeren Rollen an, die später Rechte erhalten; überwachen Sie das Löschen von
Bindungen. Löschen Sie ein Dienstkonto, entfernen Sie vorher seine Bindungen: Ein neues Dienstkonto gleichen Namens
erhält sie sonst. Namen mit `system:` ordnet das Framework weder als Benutzer noch als Gruppe zu; Kubernetes selbst
verhindert solche Bindungen nicht.

### HashiCorp Vault (`vault`)

Legen Sie zuerst das **Namenspräfix** der Gruppen fest, die das Framework verwalten darf: Voreinstellung `iam-`, in der
Abbildung `scope.groupNamePrefix`, aus Kleinbuchstaben, Ziffern, `_` und `-`. In der Policy steht es klein.

Richten Sie die Policy der Identität genau so ein (hier mit `iam-`):

- Entities: `identity/entity/id/*` (`read`, `update`), `identity/entity/name/*` (`create`, `read`, `update`),
  `identity/entity/id` (`list`),
- Gruppen: `identity/group/id/*` und `identity/group/name/*` nur `read`, dazu `identity/group/id` (`list`); anlegen und
  ändern allein über `identity/group/name/iam-*` (`create`, `read`, `update`),
- auf allen Schreibpfaden `allowed_parameters`: `policies` allein mit den Policies der Positivliste; bei Entities
  außerdem `metadata`, bei Gruppen `metadata` und `member_entity_ids`,
- **die eigene Entity verbieten:** `deny` auf `identity/entity/id/<Kennung>` und `identity/entity/name/<Name>`,
- `read` auf `sys/policies/acl/<Name>` je Policy der Positivliste,
- **nicht** die Pfade `identity/entity` und `identity/group`, kein `delete`, kein `sudo`, nichts weiter.

Das Token der Identität führt die Policy `default`. Die Kennung der eigenen Entity (`entity_id`) steht in der Antwort
ihrer Anmeldung; ihren Namen lesen Sie damit mit Ihrem Administratorzugang.

**Das müssen Sie dauerhaft einhalten;** das Framework prüft nichts davon:

- Keine Gruppe, deren Name mit dem Präfix beginnt, trägt eine Policy außerhalb der Positivliste oder ist, unmittelbar
  oder über andere Gruppen, Mitglied einer Gruppe mit einer solchen. Sonst kann sich der Connector in sie aufnehmen und
  erhält diese Rechte.
- Keine Policy leitet Rechte aus den `metadata` einer Entity oder Gruppe ab, etwa über `identity.entity.metadata` oder
  `identity.groups` in einem Pfad. Der Connector kann die `metadata` jeder anderen Entity und der Gruppen mit dem Präfix
  schreiben, auch aus einem abgebildeten Attribut.
- Wird die eigene Entity umbenannt, passen Sie das `deny` auf ihren Namen an.

**Prüfen Sie** mit dem Token der Identität: Die eigene Entity über Kennung und Namen zu ändern und eine Gruppe ohne das
Präfix anzulegen wird verweigert; eine Gruppe mit dem Präfix anzulegen und ein Mitglied und eine Policy zuzuordnen und
wieder zu entziehen gelingt.

- **Begrenzt:** Policies außerhalb der Liste zuordnen; Gruppen ohne das Präfix anlegen oder ändern, auch sich in sie
  aufnehmen; die eigene Entity ändern; Entities und Gruppen löschen; Secrets, Tokens und Policy-Definitionen, soweit
  keine genannte Policy das gibt.
- **Nicht begrenzt:** genannte Policies an jede andere Entity und an Gruppen mit dem Präfix setzen; andere Policies von
  anderen Entities entfernen; die `metadata` jeder anderen Entity schreiben; Gruppen mit dem Präfix anlegen und sich und
  andere in sie aufnehmen. Eine Zuordnung zu einer genannten Policy wirkt auch, wenn die Policy erst später angelegt
  wird.

Folgen für den Betrieb:

- Das Framework verwaltet **nur Gruppen mit dem Präfix**. Nennt die Positivliste eine andere, wird die Abbildung
  abgewiesen. Steht eine Identität für eine Gruppe, muss der Gruppenname mit dem Präfix beginnen, sonst endet der
  Auftrag mit `MAPPING_VIOLATION`. Ändern Sie das Präfix, werden die Zuordnungen zu den bisherigen Gruppen
  [nicht entzogen](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen): Entziehen Sie vorher.
- Trägt eine Entity oder Gruppe eine **Policy außerhalb der Positivliste**, weist Vault jede Änderung ihrer Policies
  durch das Framework ab, **auch den Entzug bei Sperre und Austritt**; der Auftrag endet mit `INSUFFICIENT_RIGHTS`.
  Mitgliedschaften in Gruppen mit dem Präfix entzieht das Framework trotzdem. Entfernen Sie solche Policies oder
  entziehen Sie die Rechte selbst.
- Ändern Sie die Policies und Mitglieder verwalteter Entities und Gruppen nicht von Hand, während Aufträge laufen: Eine
  Ergänzung kann verloren gehen, und **ein von Ihnen entferntes Mitglied oder eine entfernte Policy kann zurückkehren**.
  Prüfen Sie nach einem Eingriff bei einem Vorfall erneut, ob der Eintrag entfernt ist.
- Legt jemand während eines Auftrags eine Entity oder Gruppe gleichen Namens an, überschreibt Vault sie ohne
  Fehlermeldung, und das Framework führt sie als selbst angelegt. Benennt jemand eine verwaltete Gruppe während eines
  Auftrags um, entsteht unter dem bisherigen Namen eine neue. Vermeiden Sie beides.

Das Projekt prüft diese Begrenzung nicht je Release. Prüfen Sie sie an Ihrer Installation; für Vault Enterprise und
für Vault-verträgliche andere Produkte sagt das Framework sie nicht zu.

### Azure RBAC (`azure`)

Die Rolle darf Rollenzuweisungen nur im Geltungsbereich und nur für die benannten Rollen erzeugen (Bedingungen an der
Rollenzuweisung). Kein Recht an Rollendefinitionen. Was Azure davon durchsetzt, sagt das Framework nicht zu; behandeln
Sie die Identität wie einen Administrator des Geltungsbereichs.

### Google Workspace / Cloud Identity (`google`)

Delegierte Rolle nur für Benutzer, Gruppen und Gruppenmitgliedschaften des Geltungsbereichs, ohne das Recht, Gruppen zu
löschen, soweit sich das getrennt vergeben lässt; kein Administratorrecht. Was Google davon durchsetzt, sagt das
Framework nicht zu; behandeln Sie die Identität wie einen Administrator der Domäne.

### SAP SuccessFactors (`successfactors`)

Eine eigene technische Identität für das Zurückschreiben:

1. Registrieren Sie einen eigenen OAuth2-Client und
   [binden Sie ihn allein an diese Identität](#oauth-client-an-die-technische-identität-binden).
2. Geben Sie Ansichtsrechte nur an dem, was das Abgleichsmerkmal und die Prüfung brauchen, und Bearbeitungsrechte nur
   an den abgebildeten Feldern, etwa dienstliche E-Mail-Adresse („Business Email Address“) oder Benutzername.
3. Beschränken Sie die Zielgruppe auf die betroffenen Personen.
   Geben Sie zusätzlich das Ansichtsrecht „Hiring Not Completed“.
4. Vergeben Sie **nicht** das Administrationsrecht, alle HRIS-Objekte zu schreiben, und nicht den Import von
   Beschäftigtendaten.

Was SAP SuccessFactors davon durchsetzt, sagt das Framework nicht zu; behandeln Sie die Identität wie einen
Administrator des Personalsystems.

### Datenbank über JDBC (`jdbc:postgresql`)

Eine Datenbankrolle ohne `SUPERUSER`, `CREATEDB`, `REPLICATION` und `BYPASSRLS`, ohne Recht zur Schemaänderung.

**Zeilen in Tabellen (`APPLICATION_TABLES`):** Rechte nur auf die abgebildeten Tabellen und Spalten, dazu `USAGE` auf
die Sequenzen ihrer Schlüssel.

- **Begrenzt:** Schema ändern; andere Tabellen und Spalten lesen oder schreiben; Rollen anlegen; Rechte weitergeben.
- **Nicht begrenzt:** jeden Wert in die Rollenspalte schreiben und Zeilen anderer Herkunft ändern und löschen, samt
  dem, was Fremdschlüssel mitlöschen. Beschränken Sie die Werte etwa mit einem Zeilenrecht (`WITH CHECK`).

**Konten und Rollen (`ACCOUNTS_AND_ROLES`):** `CREATEROLE` und `ADMIN` ohne `INHERIT` und `SET` allein auf die Rollen
der Positivliste und auf übernommene Konten.

- **Begrenzt:** Passwörter von Superusern und von Konten setzen, an denen die Rolle kein `ADMIN` hält; `SUPERUSER`,
  `CREATEDB`, `REPLICATION`, `BYPASSRLS` vergeben; vordefinierte Rollen, Superuser-Rollen und andere Rollen ohne `ADMIN`
  vergeben, ändern oder löschen.
- **Nicht begrenzt:** Rollen der Positivliste jedem Konto und sich selbst geben und annehmen, sie ändern und mit
  Anmeldung versehen; weitere Rollen mit `CREATEROLE` unter beliebigem Namen anlegen; das Passwort selbst angelegter
  und übernommener Konten, an denen die Rolle `ADMIN` hält, setzen und sich damit anmelden.
- Rollen gelten im **ganzen Cluster**, nicht nur in einer Datenbank. Trennen Sie Mandanten, die einander nicht
  erreichen dürfen, durch getrennte Cluster.

Handeln Sie danach:

- Geben Sie verwalteten Konten **nie eine Superuser-Mitgliedschaft** oder andere weitreichende Rechte: Die Identität
  des Connectors kann sich als diese Konten anmelden.
- Vergeben Sie Rollen der Positivliste an verwaltete Konten nicht selbst. Das Framework kann Ihre Vergabe nicht
  entziehen; der Auftrag, auch beim Austritt, endet dann mit `INSUFFICIENT_RIGHTS`, bis Sie sie selbst zurücknehmen
  ([Aufträge wieder aufnehmen](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden)).
- Entzogen ist eine Rolle, wenn die unmittelbare Mitgliedschaft nicht mehr besteht. Erhält das Konto sie über eine
  andere Rolle weiter, behält es ihre Rechte, ohne dass das Framework das meldet.
- Ein gesperrtes Konto (`NOLOGIN`) kann, wer Mitglied seiner Rolle ist, weiterhin mit `SET ROLE` annehmen. Geben Sie
  niemandem eine solche Mitgliedschaft, und entfernen Sie vorhandene.
- Wechseln Sie möglichst nur das Passwort der Datenbankrolle des Connectors, nicht die Rolle: Mitgliedschaften, die die
  frühere Rolle vergeben hat, sind für eine neue fremd. Ihr Entzug endet dann mit `INSUFFICIENT_RIGHTS`, bis Sie die
  alten Vergaben selbst zurücknehmen.
- Namen von Konten und Rollen sind höchstens 63 Byte lang; längere weist das Framework ab (`MAPPING_VIOLATION`).
- Ein Entzug beendet keine laufende Sitzung, die die Rolle mit `SET ROLE` angenommen hat. Beenden Sie solche
  Sitzungen selbst.

> **Nach einem Neuaufbau der Datenbank,** etwa einer Wiederherstellung aus einem Dump, erhalten alle Rollen neue
> Kennungen. Das Framework hält die verwalteten Konten dann für verschwunden: **Sperre und Austritt gelten als
> ausgeführt, obwohl das Konto aktiv sein kann.** Sperren Sie die Anmeldung gesperrter und ausgetretener Personen
> zuerst selbst (`ALTER ROLE <Name> NOLOGIN`), und
> [ordnen Sie die Konten neu zu](ziele-und-quellen.md#ein-im-ziel-gelöschtes-konto-ersetzen).

## Weiterlesen

- [Ziele und Quellen einrichten](ziele-und-quellen.md): Betreiberbindungen, Abbildung und Positivliste.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen zu den Zielen, auch die Mindestlänge für
  AWS, Azure und Google.


