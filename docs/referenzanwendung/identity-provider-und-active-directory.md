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
| Governance mit Vier-Augen-Regel und Provisionierung | das Framework ([Zugriffe verwalten](../user/zugriffe-verwalten.md)) |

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

## 4. Claims

| Claim (Platzhalter) | Inhalt | Fehlt er |
|---|---|---|
| `tenant` | Mandant des Aufrufs; die Konfiguration nennt nur den Namen des Claims | Der Aufruf wird abgewiesen |
| `identity` | Identität des Mandanten, die der Principal ist | Entscheidungen mit Vier-Augen-Regel werden abgewiesen |

Beide Claims setzt der Realm-Import. Issuer und `sub` benennen den Principal; die Identität im Claim sagt, welche
Identität des Mandanten er ist. Der Benutzer darf keinen der beiden Werte selbst ändern können, sonst ließe sich die
Vier-Augen-Regel oder die Trennung der Mandanten umgehen.

## 5. Zuordnung der Rollen

**Realm-Rollen sind keine Berechtigungen.** Wer was darf, entscheidet die Policy der Referenzanwendung je Mandant, auch
darüber, welcher Principal die Systemrolle `security-officer` hat. Die Rollen des Rollenkatalogs und ihre
verantwortlichen Principals sind Daten des Mandanten, nicht des Realms.

Für ein Beispiel der Governance braucht ein Mandant mehrere verschiedene Personen, jede mit eigener Identität:

| Principal (Platzhalter) | Aufgabe im Beispiel |
|---|---|
| `rolle-aendern`, `rolle-freigeben` | eine Rolle ändern und die Änderung freigeben (zwei verschiedene; `rolle-freigeben` trägt die Rolle nicht und hat sie nicht angefragt) |
| `antragsteller` | eine Zugriffsanfrage stellen |
| `genehmiger-1`, `genehmiger-2` | als Verantwortliche der Rolle entscheiden, mit der Erlaubnis der Policy; beide bei zwei Genehmigenden |
| `security-officer-a` | Ausnahmen der Funktionstrennung genehmigen und überfällige Rezertifizierungen entscheiden, mit der Erlaubnis der Policy; je Mandant die Freigabeschlüssel der Regelpakete und die Policy der Keycloak-Anbindung verantworten |
| `pruefer` | in einer Rezertifizierungskampagne entscheiden, als benannter Prüfender mit der Erlaubnis der Policy |

Wer eine Ausnahme genehmigt, genehmigt nicht die zugehörige Anfrage; `security-officer-a` ist deshalb in diesem Beispiel
kein Verantwortlicher der betroffenen Rolle.

Das Framework richtet die ersten Principals eines Mandanten nicht ein; in der Referenzanwendung geschieht das mit ihren
Testdaten: je Mandant die Identitäten, der Claim `identity` im Realm und die Zuteilung durch ihre Policy, mindestens für
`rolle-aendern` und `rolle-freigeben`.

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
  ([Zugriffe verwalten, Abschnitt Active Directory](../user/zugriffe-verwalten.md#8-active-directory-als-ziel)).
