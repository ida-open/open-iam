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

## 3. Realm der Anmeldung

Ein versionierter Realm-Import richtet den Realm ein, ohne Produktivcredentials.

- **Zweiter Faktor:** Interaktive Anmeldungen verlangen ihn.
- **Signaturschlüssel:** Verfahren und Schlüssellänge halten die Zulassungsregel der Tokenprüfung ein, bei RSA
  mindestens 3000 Bit, auch für `RS256`. Der Import legt deshalb einen eigenen Schlüssel-Provider mit ausreichender
  Länge an; ein von Keycloak selbst erzeugter Ersatzschlüssel mit 2048 Bit führt zur Abweisung der Tokens.
- **Issuer, Audience, Token-Typ:** Der OIDC-Adapter bekommt den Issuer des Realms fest konfiguriert, dazu die
  erwartete Audience. Weist das Token seinen Typ nicht im `typ`-Header aus, legt die Konfiguration des Adapters die
  Typregel auf einem Claim fest. ID-Tokens gelten nicht als Zugang.

## 4. Claim und Zuordnung der Principals

| Claim (Platzhalter) | Inhalt | Fehlt er |
|---|---|---|
| `tenant` | Mandant des Aufrufs; die Konfiguration nennt nur den Namen des Claims | Der Aufruf wird abgewiesen |

Der Realm-Import setzt den Claim; der Benutzer darf seinen Wert nicht ändern können, sonst ließe sich die Trennung der
Mandanten umgehen.

**Ein Claim für die Identität ist nicht konfiguriert.** Issuer und `sub` benennen den Principal; welche Identität des
Mandanten er ist, bestimmt allein die Zuordnung des Frameworks, die die Referenzanwendung über `PrincipalLinkPort`
führt ([Principals zuordnen](../user/autorisierung-einrichten.md#principals-identitäten-zuordnen)). Ein
Konto im Realm genügt für keine entscheidende Handlung. Außerdem gilt für die Referenzanwendung:

- Sie bindet `LookupKeyProvider` an.
- Die Öffnung des Startzustands löst sie nur über einen Betriebsweg aus, den kein Principal ihrer Schnittstellen
  erreicht.
- `INSTALLATION_ID` setzt sie je Umgebung verschieden.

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
(ohne Meldung einer Abweichung) und die Reaktivierung mit und ohne Passwort. Die Testinstanz muss dafür das Aktivieren
ohne Passwort ablehnen.

- Der Nachweis gilt für diese Testinstanz. Er **belegt nicht das Verhalten eines Microsoft Active Directory**, und der
  Release-Nachweis weist das aus. Wer den Connector gegen ein Microsoft Active Directory einsetzt, erprobt ihn dort.
- Die Testinstanz ist **Samba 4 als Active-Directory-Domänencontroller** (Samba 4 AD DC) im Container
  ([ADR-0041](../plan/adr/0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md)). Image, Digest und Einrichtung
  sind noch nicht festgelegt. Ob Samba das Aktivieren ohne Passwort wie verlangt ablehnt, ist noch nicht erprobt.
- Active Directory ist nicht der Identity Provider der Referenzanwendung; es ist allein Provisionierungsziel
  ([Ziele und Quellen, Active Directory anbinden](../user/ziele-und-quellen.md#active-directory-anbinden)).
