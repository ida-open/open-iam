# Belege zu ADR-0016

| Probe | Verzeichnis | Image |
|---|---|---|
| Service-Account eines Keycloak-Clients: Rollen, Deaktivieren, Löschen, ausgestellte Tokens | `service-account-26.8.2/` | `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` |
| Client-Rollen und Gruppen am Service-Account, Rechte des Connectors | `service-account-rights-26.8.2/` | wie oben |
| Was der Connector über Clients lesen darf, Geheimnis und Client-Rollen | `client-secrets-26.8.2/` | wie oben |
| Entzug mit den Rechten des Connectors, Wege zum Geheimnis, PUT, Scope | `gaps-26.8.2/` | wie oben |
| Connector ohne `view-clients` | `noview-26.8.2/` | wie oben |
| Verwaltungsrechte erkennen ohne `view-clients` | `detect-26.8.2/` | wie oben |
| Feingranulare Sicht allein auf genannte Clients | `fine-grained-26.8.2/` | wie oben |
| Alle Aufgaben mit `manage-users` (A) und allein feingranular (B) | `matrix-26.8.2/` | wie oben |
| Welche Rolle die Einrichtung B ergänzen muss | `narrow-detect-26.8.2/` | wie oben |
| Alle Aufgaben mit B1 und Selbsttest | `narrow-tasks-26.8.2/` | wie oben |
| B1: eigenes Konto, Clients, fremde Zuordnungen, Credentials | `narrow-open-26.8.2/` | wie oben |
| Schutz von Verwaltern vor der technischen Identität | `protect-admins-26.8.2/` | wie oben |
| Kennwortrecht für alle Benutzer abtrennen | `password-scope-26.8.2/` | wie oben |
| B1: Zuordnungen zurücklesen, überzählige eigene Rollen, geschützte Mitglieder | `readback-26.8.2/` | wie oben |
| B1: Abrufe für fremde Zuordnungen, zusammengesetzte Client-Rolle | `views-26.8.2/` | wie oben |
| B1: entzogene Berechtigungen, Gruppen und Rollen mit Verwaltungsrechten | `revoke-26.8.2/` | wie oben |
| Verwaltungs-Clients des Realms `master` | `master-26.8.2/` | wie oben |

`run.sh` startet den Container, ruft `probe.py` und räumt auf; `run.out` ist die Ausgabe des Laufs vom 2026-11-29,
je Probe in ihrem Verzeichnis.
Das Skript braucht Docker, `curl` und `python3`. Das Administrator-Kennwort erzeugt es zur Laufzeit.

## Was die Ausgabe zeigt

- Der Service-Account heißt `service-account-<clientId>`. Die Suche mit exaktem Benutzernamen und der Abruf über den
  Client liefern ihn, die ungefilterte Benutzerliste nicht (T2).
- Rollen am Service-Account wirken auf neu ausgestellte Tokens (T3, T4). Ein vor dem Entzug ausgestelltes Token trägt
  die Rolle weiter und gilt in der Introspektion als aktiv (T4).
- Das Deaktivieren des Service-Accounts verhindert neue Tokens, und die Introspektion meldet zuvor ausgestellte als
  inaktiv (T5). Die Rollen bleiben erhalten (T6). Das Deaktivieren des Clients wirkt in beidem gleich (T7).
- Das Löschen des Service-Accounts lässt den Tokenabruf des Clients scheitern. Ein anschließender Abruf über den Client
  nennt einen neuen, aktiven Benutzer (T8).

## Rechte des Connectors: was die zweite Ausgabe zeigt

- Der `clientId` `Robot.App` ergibt den Benutzernamen `service-account-robot.app`; die exakte Suche findet ihn auch mit
  der Schreibweise des `clientId` (P1).
- Client-Rollen und Rollen aus Gruppen wirken im Token des Service-Accounts (P2, P3).
- Ein `PUT` allein mit `enabled` ändert an dem frischen Konto kein weiteres Feld und lässt die zugewiesene Realm-Rolle
  bestehen; eine Änderung der Beschreibung des Clients aktiviert den deaktivierten Service-Account nicht (P4, P5).
- Administrationsrollen, die über eine Gruppe kommen, nennt allein die Abfrage der effektiven Rollen (P6).
- Ohne den Client-Scope `kc-admin-api` und ohne Rolle ist der erprobte Aufruf der Admin-API (`GET /users`) 401 (P7).
- Mit `manage-users` gelingen exakte Suche, Gruppen finden, Rollen zuweisen, Gruppen beitreten, Aktivieren,
  Deaktivieren und das Lesen der effektiven Administrationsrollen; einen Client zu finden verlangt zusätzlich
  `view-clients`. `query-groups` ist nicht nötig. Eine Realm-Rolle nach Namen zu lesen bleibt 403 (P7); die Kennungen
  liefern die Abfragen der zuweisbaren Rollen (P9). Beim Lesen aller Zuordnungen und der Gruppen des Accounts ist allein
  der Status ausgewertet (P9).
- Der Connector (mit `manage-users`, `view-clients`, `query-groups`) kann eine Administrationsrolle, die er nicht selbst
  trägt, weder zuweisen noch durch Aufnahme in eine Gruppe vermitteln, die sie trägt; beides ist 403 (P8). Ob er selbst
  getragene weitergeben kann, ist nicht gemessen.

## Client-Geheimnisse: was die Ausgaben zeigen

- `client-secrets-26.8.2/` prüft allein `client-secret` und die Client-Darstellung; beides gibt kein Geheimnis
  (S2 bis S5).
- `gaps-26.8.2/` prüft zusätzlich die Installations-Endpunkte: Mit `manage-users` und `view-clients` liefern
  `keycloak-oidc-keycloak-json`, `keycloak-oidc-jboss-subsystem` und `…-cli` **das Geheimnis eines fremden Clients**
  (G4).
- `query-clients` anstelle von `view-clients` findet den Client nicht (`client-secrets-26.8.2/`, S1 `query`).
- Im Lauf `query` derselben Probe sind S6 und S7 durch den vorangegangenen Lauf `view` vorbelastet (die Rolle war
  schon zugewiesen) und tragen keine Aussage.

## Entzug, Verwaltungsrechte, PUT und Scope (`gaps-26.8.2/`)

- Rollen und Gruppen lassen sich mit den Rechten des Connectors entziehen (G1).
- Mit `view-clients` nennt die Abfrage der effektiven Rollen Verwaltungsrechte direkt, über eine Gruppe und über eine
  zusammengesetzte Realm-Rolle (G2); eine solche Rolle zuzuweisen ist 403 (G3).
- Ein `PUT` allein mit `enabled` ändert auch an einem Konto mit Namen, E-Mail, Attributen und offenen Aktionen kein
  weiteres Feld (G5).
- Ist `kc-admin-api` nur optionaler Scope, wirkt er nur, wenn die Token-Anforderung ihn nennt (G6).

## Ohne `view-clients` (`noview-26.8.2/`, `detect-26.8.2/`)

- Mit `manage-users` allein und vorgegebenen Client-Kennungen lassen sich Client-Rollen zuweisen, lesen und entziehen;
  kein Geheimnis ist lesbar (N1 bis N6, N8).
- Verwaltungsrechte über eine Gruppe oder eine zusammengesetzte Rolle erscheinen dann **nicht**: Die Abfragen antworten
  ohne Fehler mit leerer Liste (N7, D3, D4, D6).
- Zusätzlich zu `manage-users` hilft `view-realm` allein beim Weg über eine unmittelbare Gruppe, `view-users` und
  `query-clients` helfen nicht (`run-mit-*.out`: dasselbe `probe.py`, die genannte Rolle zusätzlich zugewiesen).

## Feingranulare Sicht (`fine-grained-26.8.2/`)

Der Realm führt `adminPermissionsEnabled`; die technische Identität trägt `manage-users` ohne `view-clients` und eine
Berechtigung zur Sicht (`view`) allein auf die Clients `app` und `realm-management`.

- Das Geheimnis eines nicht genannten Clients ist 403, das eines genannten lesbar (F2).
- Verwaltungsrechte erscheinen über eine Gruppe, über eine zusammengesetzte Rolle und über eine Elterngruppe (F3);
  Client-Rollen des genannten Clients lassen sich zuweisen und entziehen (F4).
- Ohne `query-clients` findet sie keinen Client (`run.out`, F1); mit ihm findet und listet sie allein die genannten
  (`run-mit-query-clients.out`: dasselbe `probe.py`, die Rolle zusätzlich zugewiesen).

## Zwei Einrichtungen im Vergleich (`matrix-26.8.2/`)

A trägt `manage-users` und `query-clients`, B allein `query-users`, `query-clients` und `query-groups`; beide mit
feingranularen Berechtigungen.

- In beiden gelingen Anlegen, Suchen, Lesen, Ändern, Deaktivieren, Aktivieren, Auflisten und Löschen von Benutzern
  (U1 bis U10).
- A vergibt auch Realm-Rollen, Client-Rollen und Gruppen **außerhalb** der berechtigten (R3, R5, G3); B antwortet 403.
- Verwaltungsrollen zuweisen, Clients anlegen und ändern ist in beiden 403, und das Geheimnis eines nicht genannten
  Clients liefert in beiden keiner der geprüften Wege (R7, S1 bis S3).
- B ohne weitere Rolle erkennt Verwaltungsrechte nicht: Die Abfrage antwortet ohne Fehler leer (R8).

## Einrichtung B1 (`narrow-detect-26.8.2/`, `narrow-tasks-26.8.2/`)

B1 ist B mit `view-users`. Berechtigungen: Sicht auf die genannten Clients und `realm-management`; auf alle Benutzer
`view`, `manage`, `map-roles`, `manage-group-membership`; `map-role` auf die genannten Rollen; `view` und
`manage-membership` auf die genannten Gruppen.

- Mit B1 gelingen alle Aufgaben U1 bis U10, R1, R2, R4, R6, G1, G2 und G4; R3, R5, R7 und G3 sind 403.
- Verwaltungsrechte erscheinen unmittelbar, über Gruppe, Elterngruppe und zusammengesetzte Rolle
  (`narrow-detect-26.8.2/`, B1).
- Kommt `view-realm` hinzu (B2), antwortet die Abfrage ohne Fehler leer. Mit `view-realm` ohne `view-users` (B3) ist
  sie 403.
- **Selbsttest:** In B1 nennt die Abfrage der eigenen Verwaltungsrollen des Connectors diese; in B2 ist sie leer
  (`narrow-tasks-26.8.2/`).
- Die Probe richtet die Berechtigungen über die Admin API ein.

## B1: weitere Aufgaben und Grenzen (`narrow-open-26.8.2/`)

- Die technische Identität findet ihr eigenes Konto und die genannten Clients selbst; einen nicht genannten findet sie
  nicht (E1, E2). Aufgaben am Service-Account eines nicht genannten Clients und der Bestand über mehrere Seiten
  gelingen (E4, E5).
- In der Gesamtansicht (`/users/{id}/role-mappings`) erscheinen Realm- und Client-Rollen außerhalb der berechtigten
  nicht, Gruppenzugehörigkeiten erscheinen (E6). Die Probe hat für Rollen allein diese Ansicht gelesen; die übrigen
  Abrufe zeigt `views-26.8.2/`.
- **Sie kann Kennwort und E-Mail jedes Benutzers setzen, auch eines Verwalters mit `realm-admin`, und ihn
  deaktivieren und löschen** (E8). Die Impersonation ist 403.

## Schutz von Verwaltern (`protect-admins-26.8.2/`, `password-scope-26.8.2/`)

- Eine verneinende Berechtigung auf den einzelnen Benutzer führt bei Kennwort, E-Mail, Deaktivieren, Rolle und Gruppe zu
  403 (H2).
- Eine verneinende Berechtigung auf eine Gruppe mit `manage-members` und `manage-membership-of-members` führt für ihre
  Mitglieder bei Kennwort, E-Mail, Deaktivieren und Gruppenwechsel zu 403; Rollen der Liste lassen sich ihnen weiter
  zuweisen, und aus der Gruppe nehmen kann die technische Identität sie nicht (H3, H4).
- Das Kennwortrecht (`reset-password`) lässt sich auf den erprobten Wegen nicht für alle Benutzer entziehen, ohne dass
  auch Ändern, Deaktivieren und Löschen 403 werden (`password-scope-26.8.2/`; erprobt mit einer verneinenden
  Berechtigung
  und mit einer Berechtigung allein für einen anderen; abgelegt ist der zweite Lauf).

## B1: Lesen der Zuordnungen (`readback-26.8.2/`, `views-26.8.2/`)

- Zugewiesene berechtigte Realm-Rolle, Client-Rolle und Gruppe liest die technische Identität zurück, nach dem Entzug
  fehlen sie (readback R2, R3). Die Mitglieder einer Realm-Rolle abzurufen ist 403, die einer Client-Rolle und einer
  Gruppe gelingt (R2).
- Eine fremde Realm-Rolle zeigen `/role-mappings/realm` und `/role-mappings/realm/composite`, die Gesamtansicht zeigt
  sie nicht (views V1 bis V3). **Rollen eines nicht genannten Clients zeigen die erprobten Abrufe mit HTTP 200 als leere
  Liste, obwohl sie zugewiesen sind** (V4, V5). Fremde Rollen entziehen ist 403 (V7).
- Nach dem Entfernen der Berechtigung `Roles` bleibt die Zuordnung in den direkten Abrufen sichtbar, die Gesamtansicht
  zeigt die Realm-Rolle nicht mehr, und der Entzug ist 403 (readback R4).
- Überzählige eigene Verwaltungsrollen, unmittelbar oder über eine Gruppe, erscheinen in der Abfrage der eigenen
  wirksamen Rollen (readback S1 bis S3).
- Eine Client-Rolle, die `manage-users` enthält, wird auch mit Berechtigung nicht als zuweisbar geführt, die Zuweisung
  ist 403; ihre Bestandteile sind lesbar (views Z0 bis Z5).
- Ein Mitglied der geschützten Gruppe bleibt lesbar und auffindbar (readback P2). Berechtigte Rollen lassen sich ihm
  zuweisen **und entziehen**; einer berechtigten Gruppe beitreten oder sie verlassen ist 403 (views P2). Deaktivieren,
  Aktivieren, Löschen, Sitzungen beenden, Aktions-E-Mail und das Löschen eines Credentials (mit erfundener Kennung) sind
  403 (readback P3, P4). Der 403 beim Rollenentzug in readback P3 stammt von der zuvor entfernten Berechtigung.

## B1: entzogene Berechtigungen und Verwaltungsrechte (`revoke-26.8.2/`)

- Eine Realm-Rolle, die `manage-users` enthält, zuzuweisen und einer Gruppe mit `manage-users` beizutreten ist 403,
  obwohl beide berechtigt sind (A1 bis A3). Verwaltungsrechte aus einer zusammengesetzten Client-Rolle zeigt die Abfrage
  der wirksamen Rollen aus `realm-management` (A5).
- Ohne die Berechtigung `Groups` bleibt die Zugehörigkeit lesbar, und das Verlassen ist 403 (G1 bis G3).
- Nach dem Entfernen der Sicht auf einen Client findet die Suche nach `clientId` ihn nicht mehr (C2). Mit bekannter
  Kennung und der Berechtigung auf die Rolle bleiben seine Zuordnungen lesbar und **entziehbar** (C3 bis C5).
- Die Standard-Rolle eines Realms mit Großbuchstaben im Namen trägt den Namen in Kleinschreibung (D1).

## Realm `master` (`master-26.8.2/`)

- Der Realm `master` führt keinen Client `realm-management`; für sich selbst führt er `master-realm` und je weiterem
  Realm einen Client `<realm>-realm` (M1 bis M5).

## Was die Proben nicht belegen

- Eine Prüfung der Signatur ohne Introspektion sieht das Deaktivieren nicht; das folgt aus dem Verfahren und ist nicht
  gemessen. Ebenso wenig ist die Gültigkeitsdauer der Tokens gemessen.
- Die Berechtigungen richten die Proben allein über die Admin API ein, nicht über die Konsole; das Ändern einer
  bestehenden Berechtigung und der Import mit dem Realm sind nicht erprobt.
- Alle Messungen gelten für Keycloak 26.8.2 und kleine Bestände.
- Dass leere Ressourcen einer Berechtigung für alle gelten, ist für Benutzer gemessen, nicht für Rollen und Gruppen.
- Die Introspektion antwortet einem prüfenden Client, der in der Zielgruppe des Tokens steht (T1 Gegenprobe).
- Ob der Abruf des Service-Accounts über den Client nach dem Löschen nichts anlegt (T8).
- Mit der Pflichteinrichtung B1: die sichtbaren Clients listen; weitere Stammdaten als Vorname und E-Mail-Adresse und
  das Kennzeichen des Eigentumsnachweises schreiben und lesen; an einem Service-Account das Lesen nach Kennung und
  seiner Zuordnungen, das Entziehen einer Client-Rolle und das Verlassen einer Gruppe.
- Mit B1 das Abrufen einer Realm-Rolle nach ihrem Namen; die Proben dazu liefen mit `manage-users`, `view-clients` und
  `query-groups`.
- Eine nie berechtigte Rolle eines genannten Clients in den unmittelbaren Abrufen.
- Eine Anmeldung mit dem von der technischen Identität gesetzten Kennwort und das Setzen von Credentials über die
  Änderung des Benutzers.
- Untergruppen der geschützten Gruppe und mehrere technische Identitäten mit je eigener Richtlinie in einem Realm.
- Die Pflichteinrichtung und der Selbsttest im Realm `master`.

## B1: weitere Befunde

- `query-groups` und `query-users` nennt die Abfrage der eigenen wirksamen Rollen auch allein aufgrund von `view-users`
  (`narrow-detect-26.8.2/`, B1, unmittelbar `view-users`).
- Außerhalb der Berechtigungen Realm-Rolle, Client-Rolle, Verwaltungsrolle und Gruppe zuzuweisen, einen Client und eine
  Rolle anzulegen ist je 403 (`narrow-detect-26.8.2/`).
- Mit `manage-members` allein bleibt der Beitritt eines Mitglieds der geschützten Gruppe zu einer Gruppe möglich
  (`protect-admins-26.8.2/`, H3).
