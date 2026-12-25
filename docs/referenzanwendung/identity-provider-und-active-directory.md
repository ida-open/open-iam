# Referenzanwendung: Keycloak als Identity Provider und die Active-Directory-Testinstanz

**Art dieses Dokuments:** Beispiel der Referenzanwendung. Es enthält keine Anforderungen und keine Festlegungen; die
verbindlichen Aussagen stehen in der Spezifikation des Frameworks. Was hier steht, ist keine Vorgabe für andere
Anwendungen. Warum die Referenzanwendung Keycloak wählt, mit den verglichenen Alternativen, steht in
[ADR-0039](../plan/adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md).

Alle Namen von Realms, Clients, Claims und Principals in diesem Dokument sind Platzhalter. Das Repository enthält noch
keinen Code und keinen Realm-Import; das Dokument beschreibt den vorgesehenen Aufbau und belegt keinen Lauf.

## 1. Wer was übernimmt

| Aufgabe | Wer |
|---|---|
| Anmeldung, Mehr-Faktor-Anmeldung, Single Sign-on, Kennwörter | Keycloak |
| Prüfung des Access Tokens und Bildung des Sicherheitskontexts | der generische OIDC-Adapter des Frameworks |
| Berechtigungen | die Policy der Referenzanwendung |
| Welche Identität ein Principal ist, Governance mit Vier-Augen-Regel und Provisionierung | das Framework ([Zugriffe verwalten](../user/zugriffe-verwalten.md)) |

Keycloak ist in beiden Kompositionen der Identity Provider. Die Referenzanwendung nutzt dafür keine Keycloak-Bibliothek;
nur ihre Konfiguration kennt das Produkt. Das Framework bleibt providerneutral und hat keine eigene Anmeldung. Ein
anderer Identity Provider ist eine Änderung der Konfiguration.

## 2. Zwei Realms, zwei Aufgaben

Keycloak kommt in der Referenzanwendung zweimal vor:

| Realm (Platzhalter) | Aufgabe | Clients und Zugangsdaten |
|---|---|---|
| `ref-login` | Anmeldung an der Referenzanwendung | eigene |
| `ref-target` | Provisionierungsziel des Keycloak-Connectors | eigene, getrennt vom Realm der Anmeldung |

Der Realm der Anmeldung wird nicht provisioniert. Ein Realm ist kein Mandant: Die Mandanten der Referenzanwendung
(etwa `tenant-a` und `tenant-b`) gehören zu ihrer Datenhaltung; welchen ein Aufruf meint, nennt ein Claim des Tokens.

**Programme.** Rechte in `ref-target` erhält ein Programm über den Service-Account seines Clients, allein aus
genehmigten Anfragen. Diese Clients stehen im Realm-Import; die Referenzanwendung legt über das Framework weder Clients
noch Geheimnisse an.

**Technische Identität des Connectors.** Ihr Client in `ref-target` führt den Client-Scope `kc-admin-api` als
**Default**-Scope; ohne ihn weist die Admin API den Aufruf mit 401 ab. Der Realm führt die
feingranularen Administrationsberechtigungen (`adminPermissionsEnabled`). Der Service-Account trägt aus
`realm-management` allein `query-users`, `query-clients`, `query-groups` und `view-users`. Berechtigungen am Client
`admin-permissions` geben ihm die Sicht auf die Clients, deren Rollen die Positivliste nennt, und auf
`realm-management`, die Rechte an allen Benutzern und das Zuordnen der Rollen und Gruppen der Positivliste
([Rechte im Ziel begrenzen](../user/betrieb-rechte-im-ziel.md#keycloak-keycloak)).

Trägt der Realm-Import Richtlinie und Berechtigungen nicht, richtet sie ein Einrichtungsschritt nach dem Import über
die Admin API ein. Die Geheimnisse der
genannten Clients kann diese Identität lesen, und Kennwort und E-Mail-Adresse jedes ungeschützten Benutzers kann sie
setzen; `ref-target` führt deshalb allein Testdaten und keine Clients, deren Geheimnis anderswo gilt.

**Verwalterkonten.** `ref-target` führt außer dieser Identität keinen Benutzer und keinen Service-Account mit Rechten
aus `realm-management`. Die Testfälle, die solche Konten brauchen, legen sie an; für den Fall der geschützten Gruppe
richtet die Testfixture Gruppe, verneinende Richtlinie und Berechtigung ein
([Verwalterkonten schützen](../user/betrieb-rechte-im-ziel.md#keycloak-verwalterkonten-schützen)).

## 3. Realm der Anmeldung

Ein versionierter Realm-Import richtet den Realm ein, ohne Produktivcredentials.

- **Zweiter Faktor:** Interaktive Anmeldungen verlangen ihn.
- **Signaturschlüssel:** Verfahren und Schlüssellänge halten die Zulassungsregel der Tokenprüfung ein, bei RSA
  mindestens 3000 Bit, auch für `RS256`. Der Import legt deshalb einen eigenen Schlüssel-Provider mit ausreichender
  Länge an; ein von Keycloak selbst erzeugter Ersatzschlüssel mit 2048 Bit führt zur Abweisung der Tokens.
- **Issuer, Audience, Token-Typ:** Der OIDC-Adapter bekommt den Issuer des Realms fest konfiguriert, dazu die
  erwartete Audience. Weist das Token seinen Typ nicht im `typ`-Header aus, legt die Konfiguration des Adapters die
  Typregel auf einem Claim fest. ID-Tokens gelten nicht als Zugang.

### 3.1 Konfiguration des OIDC-Adapters

Die Liste `oidc.issuers` führt einen Eintrag für den Realm der Anmeldung
([Schlüssel](../user/komposition.md#nachschlagen-konfiguration-des-oidc-adapters)). Die Werte sind Platzhalter:

| Schlüssel | Wert in der Referenzanwendung |
|---|---|
| `issuer` | `https`-URL des Realms `ref-login` |
| `audience` | erwartete Audience |
| `accessTokenClaim`, `accessTokenValue` | nur, wenn das Token seinen Typ nicht im `typ`-Header ausweist |
| `tenants` | die Mandanten der Referenzanwendung, im Beispiel `tenant-a` und `tenant-b` |
| `allTenants`, `allTenantsJustification` | nicht gesetzt (Alternative unten) |
| `tenantClaim` | `tenant` |
| `identityClaim` | nicht gesetzt |
| `permissionsClaim` | eigener Claim für die Berechtigungen, etwa `permissions` |

**Mandanten des Realms.** Jeder Eintrag nennt genau eines von `tenants` oder `allTenants`; ohne die Angabe startet
nichts (`OIDC_CONFIGURATION_INVALID`). Die Referenzanwendung nennt ihre Mandanten, sodass ein Token für keinen anderen
gilt, auch nicht bei der Mandantenverwaltung: Ein neuer Mandant steht in `tenants` dieses Eintrags der
Adapter-Konfiguration, bevor jemand ihn mit einem Token des Realms anlegt. Die begründete Alternative ist
`allTenants = true` mit `allTenantsJustification` (Verweis auf die Entscheidung), wo Mandanten im Betrieb ohne Änderung
der Konfiguration hinzukommen sollen und wer beim Realm Claims setzt, jeden Mandanten der Installation erreichen darf.

`permissionsClaim` hat keine Voreinstellung: Ohne ihn ist die Menge der Berechtigungen des Sicherheitskontexts leer,
auch wenn das Token `scope` oder Rollen trägt. Die Referenzanwendung braucht ihn, weil die ersten Rechte eines
Mandanten an Berechtigungen des Sicherheitskontexts hängen. Dort nennt sie keinen Claim mit Realm-Rollen, denn
Realm-Rollen sind keine Berechtigungen (Abschnitt 5). Name und Werte des Claims sind noch nicht festgelegt, ebenso, ob
`algorithms` und `principalTypeClaim` gesetzt werden.

## 4. Claim und Zuordnung der Principals

| Claim (Platzhalter) | Inhalt | Fehlt er |
|---|---|---|
| `tenant` | Mandant des Aufrufs; die Konfiguration nennt nur den Namen des Claims | Der Aufruf wird abgewiesen |
| `permissions` | Berechtigungen, nur Eingabe der Policy; als Text oder Array aus Texten | Die Menge ist leer |

Den Mandantenclaim setzt der Realm-Import; der Benutzer darf seinen Wert nicht ändern können, sonst ließe sich die
Trennung der Mandanten umgehen. Wer beim Identity Provider den Claim `permissions` setzt, bestimmt Eingaben der Policy;
auch ihn darf der Benutzer nicht ändern können. Wie Keycloak ihn füllt, ist noch nicht festgelegt.

**Ein Claim für die Identität ist nicht konfiguriert.** Issuer und `sub` benennen den Principal; welche Identität des
Mandanten er ist, bestimmt allein die Zuordnung des Frameworks, die die Referenzanwendung über `PrincipalLinkPort`
führt ([Principals zuordnen](../user/autorisierung-einrichten.md#principals-identitäten-zuordnen)). Ein
Konto im Realm genügt für keine entscheidende Handlung. Außerdem gilt für die Referenzanwendung:

- Sie bindet `LookupKeyProvider` an.
- Die Öffnung des Startzustands löst sie nur über einen Betriebsweg aus, den kein Principal ihrer Schnittstellen
  erreicht.
- `INSTALLATION_ID` setzt sie je Umgebung verschieden.

### 4.1 Mandant und Aufrufe an der REST-Schnittstelle

Die Referenzanwendung bringt ihren eigenen REST-Driving-Adapter mit. Für einen Aufruf eines Principals nimmt sie den
Mandanten **aus dem verifizierten Claim**, nicht aus Pfad, Header oder Parameter. Nähme ein Adapter ihn von dort, dürfte
er ihn nur setzen, wenn verifizierte Angaben der Authentisierung den Principal für diesen Mandanten ausweisen
([Mandant eines Aufrufs](../user/komposition.md#den-mandanten-eines-aufrufs-bestimmen)).

Für Objekte und Relationen gilt an ihrer Schnittstelle:

| Aufruf | Angaben |
|---|---|
| `POST /v1/objects` | `commandId`, `typeId`, `properties`, wahlweise `relations` und `schemaVersion` |
| `POST /v1/objects/search` | Suche nach Gleichheit: `typeId`, `attributeId`, `value`, wahlweise `cursor` und `limit` im Anfragerumpf; nach einem pseudonymisierten Attribut nur so |
| `PATCH /v1/objects/{id}` | `commandId`, `properties`, wahlweise `addRelations`, `removeRelations`, `schemaVersion`; `typeId` als Query-Parameter, erwartete Version in `If-Match` |
| `GET /v1/objects/{id}`, `GET /v1/relations/{id}` | `typeId` bzw. `relationTypeId` als Query-Parameter |
| `DELETE /v1/objects/{id}`, `DELETE /v1/relations/{id}` | `typeId` bzw. `relationTypeId` und `commandId` als Query-Parameter, erwartete Version in `If-Match` |
| `POST /v1/relations` | `commandId`, `relationTypeId`, `sourceId`, `targetId` |

Zum Löschen einer Identität ohne bestätigtes Konto nennt `GET /v1/identities/{id}/account-releases` die zu
bestätigenden Ziele mit ihrem Grund, und `POST /v1/identities/{id}/account-releases` mit `targetIds` und `commandId`
gibt sie frei ([Ablauf](../user/identitaeten-verwalten.md#das-löschen-ohne-bestätigtes-konto-freigeben)).

Ein Client sendet bei einer Wiederholung dieselbe `commandId`
([Wiederholungen sicher machen](../user/komposition.md#wiederholungen-sicher-machen)). Maßgeblich sind die
[externen Verträge der Spezifikation](../../spec/specification.md#6-externe-verträge).

## 5. Policy und Rollen im Beispiel

**Realm-Rollen sind keine Berechtigungen.** Die Referenzanwendung nutzt die ausgelieferte Policy `blf-policy` mit
Berechtigungsmodellen aus ihren Testdaten; eine eigene Policy bindet sie nicht ein. Wer die Systemrolle
`security-officer` hält, nennt ihr `SystemRoleProvider` aus der Betriebskonfiguration; dort liegen auch die Schlüssel
der Cursor. Die Rollen des Rollenkatalogs und ihre verantwortlichen Principals sind Daten des Mandanten, nicht des
Realms.

Für ein Beispiel der Governance braucht ein Mandant mehrere verschiedene Personen, jede mit zugeordneter Identität:

| Principal (Platzhalter) | Aufgabe im Beispiel |
|---|---|
| `rolle-aendern`, `rolle-freigeben` | eine Rolle ändern und die Änderung freigeben (`rolle-freigeben` trägt die Rolle nicht und hat sie nicht angefragt) |
| `antragsteller` | eine Zugriffsanfrage stellen |
| `genehmiger-1`, `genehmiger-2` | als Verantwortliche der Rolle entscheiden, mit der Erlaubnis der Policy; beide, wenn die Stufe zwei Zustimmungen verlangt. Beim Anlegen ist die verantwortliche Person weder `rolle-aendern` noch `rolle-freigeben` |
| `security-officer-a` | Ausnahmen der Funktionstrennung genehmigen und überfällige Rezertifizierungen entscheiden, mit der Erlaubnis der Policy; je Mandant die Freigabeschlüssel der Regelpakete und die Policy der Keycloak-Anbindung verantworten |
| `pruefer` | in einer Rezertifizierungskampagne entscheiden, als benannter Prüfender mit der Erlaubnis der Policy |
| `kampagne-anlegen`, `kampagne-zustimmen` | eine Kampagne mit automatischem Entzug anlegen und ihren Start vorlegen bzw. ihm zustimmen (`kampagne-zustimmen` ist eine andere Person, nicht als Prüfende benannt, und darf alles im Umfang lesen) |

Wer eine Ausnahme genehmigt, genehmigt nicht die zugehörige Anfrage; `security-officer-a` ist deshalb in diesem Beispiel
kein Verantwortlicher der betroffenen Rolle.

Beim Einrichten entstehen mit den Testdaten je Mandant:

1. die Freigabeschlüssel und das erste Berechtigungsmodell, dessen erste Rechte an Berechtigungen des
   Sicherheitskontexts hängen,
2. die Identitäten und im Startzustand die ersten Zuordnungen; sobald zwei Personen eine Zuordnung haben, braucht jede
   weitere Anforderung und Zustimmung zweier Personen,
3. Abbildung und Erstübernahme der Ziele, ausschließlich durch Vorlegen und Freigeben zweier Personen.

Jedes Regelpaket tragen zwei Schlüssel verschiedener Principals. Als führende Quelle bindet die Referenzanwendung
`open-iam-source-csv` mit CSV-Dateien je Mandant ein, die sie nur liest; die Betreiberbindungen von Quellen und Zielen
übergibt sie aus ihrer Betriebskonfiguration, die kein Principal ihrer Schnittstellen ändert.

## 6. Testinstanz von Keycloak

Die Läufe starten Keycloak als Container aus einem per Digest gepinnten Image mit dem Realm-Import. Die Version folgt
derselben Regel wie beim Provisionierungsziel Keycloak; Digest und Version stehen in der Harness-Konfiguration, und ein
abweichender Digest bricht den Lauf ab.

Geprüft werden die Annahme der Tokens und die Konfiguration des Realms. Ob Keycloak Mehr-Faktor-Anmeldung und Single
Sign-on richtig ausführt, prüft das Projekt nicht.

## 7. Testinstanz für Active Directory

Der Connector für Active Directory wird in jedem Release in jeder Komposition gegen eine reproduzierbare Testinstanz
eines **AD-kompatiblen Domänencontrollers** geprüft, einschließlich des Negativfalls ohne Transportabsicherung. Ein
fehlender oder nicht ausgeführter Lauf gilt nicht als bestanden.

Geprüft wird dabei auch das Anlegen deaktivierter Konten ohne Passwort, das erste Aktivieren durch die Testvorbereitung
(ohne Meldung einer Abweichung) und die Reaktivierung mit und ohne Passwort; ohne Passwort aktiviert der Connector
nicht. Die Testinstanz muss dafür am Konto erkennen lassen, ob ein Passwort gesetzt wurde.

- Der Nachweis gilt für diese Testinstanz, **nicht für das Verhalten eines Microsoft Active Directory**. Wer den
  Connector gegen ein Microsoft Active Directory einsetzt, prüft ihn dort.
- Die Testinstanz ist **Samba 4 als Active-Directory-Domänencontroller** (Samba 4 AD DC) im Container
  ([ADR-0041](../plan/adr/0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md)). Image, Digest und Einrichtung
  sind noch nicht festgelegt.
- Active Directory ist nicht der Identity Provider der Referenzanwendung; es ist allein Provisionierungsziel
  ([Ziele und Quellen, Active Directory anbinden](../user/ziele-und-quellen.md#active-directory-anbinden)).

## Freigabeschlüssel der Referenzkomposition

`Basiskomposition.allowlistPort` übernimmt Listen je Mandant und für die Installation. Aufbau, Übergabe und Meldungen
stehen unter
[Freigabeschlüssel übergeben](../user/autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben).

Beim Wechsel von einer Referenzkomposition mit unversionierten Belegen geben Sie die von ihr verwendeten öffentlichen
Altschlüssel per `allowlist` mit. Die Komposition nutzt diese explizite historische Quelle beim Laden solcher Belege.
Die aktuelle Liste übergeben Sie über den Port.

## Principal- und Ruhenssicht der Referenzkomposition

Die Basiskomposition bindet die Schlüsselverwahrung und das PostgreSQL-Archiv beim Start
des registrierten Identity-Profils (Bestandsprofil). Übergeben Sie als `identityLookupKeys` den
`LookupKeyProvider` Ihrer Schlüsselverwahrung mit getrennten Schlüsseln je Mandant. Binden Sie `DeletionLogArchive` und
`DurableMarkArchive` über `identityDeletionArchive` und `identityMarkArchive`; denselben konfigurierten
`PostgresArchive`
können Sie für beide übergeben. Er verwendet das geprüfte TLS-Profil und Zugang aus dem
`SecretProvider`. Die Komposition prüft die Bindungen vor der Freigabe. Eine fehlende Bindung führt zu
`PORT_NOT_CONFIGURED`.
Die Komposition setzt das abgeleitete Modulschema von `open-iam-identity` und erfasste
Mandantenzeitzonen voraus. `identityReads()` gibt den gebundenen Objektleseport sowie
die internen Principal- und Ruhensleser zurück.
Beim Start prüft dieselbe Archivbindung für die vorhandenen Mandanten die unabhängige Ablage.
Danach trägt sie die Module ein und wendet Löschungen und Vermerke der Ablage an; der Aufrufzugang öffnet erst
nach diesen Schritten.

Nach einem Restore übergeben Sie `Basiskomposition` die Angabe als `restore` (`RestoreNotice`) und einen
`AuditKeyProvider` als `auditKeys`. Ohne ihn endet der Start mit `PORT_NOT_CONFIGURED`. Der Provider muss signieren
können und die Schlüssel je Mandant und die der Installation führen; `AuditOperatorKeyFile` genügt nicht, es liest
allein die Schlüssel zum Prüfen. Die Komposition erfasst den Restore vor dem Anwenden der Ablage und gibt das Ergebnis
der Prüfung je Audit-Kette in `auditVerification` zurück. Vorgehen und Meldungen stehen unter
[Datenhaltung wiederherstellen](../user/betrieb-restore.md#datenhaltung-wiederherstellen).

Registriert das Identity-Profil pseudonymisierte Attribute, übergeben Sie `pseudonymKeys` als
`PseudonymKeyProvider`. `pseudonymizationWorker()` liefert den Worker, der den Schlüsselbestand je Mandant abgleicht;
starten Sie ihn mit den übrigen und schließen Sie ihn vor der Komposition. Den Abstand setzt
`pseudonymKeyCheckInterval` (60 s, 1 bis 300 s); einen anderen Wert weist der Bau mit
`PSEUDONYMIZATION_CONFIGURATION_INVALID` ab. Die Basiskomposition bindet den erfassten MAC-Schlüsselbestand aus dem
Modulschema `blf-security` und den PostgreSQL-Tresor. Bei einem quellgeführten Attribut erhält eine
bestätigte Gleichheit die gespeicherte Form und Objektversion. Fehlt im Provider ein als gebraucht und
noch nicht als vernichtet erfasster MAC-Schlüssel, meldet der Vergleich `PSEUDONYMIZATION_UNAVAILABLE`.

Der Objektlesepfad löst die aktuelle Zuordnung im Mandanten vor der Policy-Abfrage auf. Eine
abweichende Angabe der Identität ergibt `IDENTITY_CONTEXT_MISMATCH`. Ein gelöschtes Ziel, eine
inaktive Identität oder ein fälliger Austritt ergeben `ACCESS_DENIED`. Der Lesepfad verwendet
für aktive Identitäten die gespeicherte Mandantenzeitzone. Fehlt der Satz oder enthält er eine
unbekannte Zone, meldet er `PERSISTENCE_UNAVAILABLE`. Bei einem fehlenden Suchschlüssel einer
anonymisierten Zuordnung oder ruhenden Stellung gilt `PRINCIPAL_KEY_UNAVAILABLE`.
