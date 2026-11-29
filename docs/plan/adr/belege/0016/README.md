# Belege zu ADR-0016

| Probe | Verzeichnis | Image |
|---|---|---|
| Service-Account eines Keycloak-Clients: Rollen, Deaktivieren, Löschen, ausgestellte Tokens | `service-account-26.8.2/` | `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` |
| Client-Rollen und Gruppen am Service-Account, Rechte des Connectors | `service-account-rights-26.8.2/` | wie oben |
| Was der Connector über Clients lesen und ändern darf | `client-secrets-26.8.2/` | wie oben |
| Entzug mit den Rechten des Connectors, Wege zum Geheimnis, PUT, Scope | `gaps-26.8.2/` | wie oben |
| Connector ohne `view-clients` | `noview-26.8.2/` | wie oben |
| Verwaltungsrechte erkennen ohne `view-clients` | `detect-26.8.2/` | wie oben |
| Feingranulare Sicht allein auf genannte Clients | `fine-grained-26.8.2/` | wie oben |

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
- Ein `PUT` allein mit `enabled` ändert kein weiteres Feld und lässt die Rollen bestehen; eine Änderung am Client
  aktiviert den deaktivierten Service-Account nicht (P4, P5).
- Administrationsrollen, die über eine Gruppe kommen, nennt allein die Abfrage der effektiven Rollen (P6).
- Ohne den Client-Scope `kc-admin-api` ist jeder Aufruf der Admin-API 401 (P7).
- Mit `manage-users` gelingen exakte Suche, Gruppen finden, Rollen zuweisen, Gruppen beitreten, Aktivieren,
  Deaktivieren und das Lesen der effektiven Administrationsrollen; einen Client zu finden verlangt zusätzlich
  `view-clients`. `query-groups` ist nicht nötig. Eine Realm-Rolle nach Namen zu lesen bleibt 403 (P7); die Kennungen
  liefern die Abfragen der zuweisbaren Rollen (P9).
- Der Connector kann ohne eigene Administrationsrolle weder eine solche zuweisen noch den Account in eine Gruppe
  aufnehmen, die eine trägt; beides ist 403 (P8).

## Client-Geheimnisse: was die Ausgaben zeigen

- `client-secrets-26.8.2/` prüft allein `client-secret` und die Client-Darstellung; beides gibt kein Geheimnis
  (S2 bis S5).
- `gaps-26.8.2/` prüft zusätzlich die Installations-Endpunkte: Mit `manage-users` und `view-clients` liefern
  `keycloak-oidc-keycloak-json`, `keycloak-oidc-jboss-subsystem` und `…-cli` **das Geheimnis eines fremden Clients**
  (G4).
- `query-clients` anstelle von `view-clients` findet den Client nicht (`client-secrets-26.8.2/`, S1 `query`).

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
- Verwaltungsrechte erscheinen direkt, über eine Gruppe, über eine zusammengesetzte Rolle und über eine Elterngruppe
  (F3); Client-Rollen des genannten Clients lassen sich zuweisen und entziehen (F4).
- Ohne `query-clients` findet sie keinen Client (`run.out`, F1); mit ihm findet und listet sie allein die genannten
  (`run-mit-query-clients.out`: dasselbe `probe.py`, die Rolle zusätzlich zugewiesen).

## Was die Proben nicht belegen

- Eine Prüfung der Signatur ohne Introspektion sieht das Deaktivieren nicht; das folgt aus dem Verfahren und ist nicht
  gemessen. Ebenso wenig ist die Gültigkeitsdauer der Tokens gemessen.
- Die Mindestrechte für die übrigen Aufgaben des Connectors, etwa das Anlegen von Benutzern, sind nicht gemessen.
- Feingranulare Administrationsberechtigungen sind nicht erprobt.
- Die Introspektion antwortet einem prüfenden Client, der in der Zielgruppe des Tokens steht (T1 Gegenprobe).
