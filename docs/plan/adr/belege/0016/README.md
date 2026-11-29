# Belege zu ADR-0016

| Probe | Verzeichnis | Image |
|---|---|---|
| Service-Account eines Keycloak-Clients: Rollen, Deaktivieren, Löschen, ausgestellte Tokens | `service-account-26.8.2/` | `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` |
| Client-Rollen und Gruppen am Service-Account, Rechte des Connectors | `service-account-rights-26.8.2/` | wie oben |
| Was der Connector über Clients lesen und ändern darf | `client-secrets-26.8.2/` | wie oben |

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

## Client-Geheimnisse: was die dritte Ausgabe zeigt

- Mit `manage-users` und `view-clients` findet der Connector Clients und weist Client-Rollen zu. Die Client-Darstellung
  enthält kein Geheimnis; es zu lesen und neu zu erzeugen ist 403 (S1 bis S7, `view`).
- `query-clients` anstelle von `view-clients` reicht nicht: Der Client wird nicht gefunden (S1, `query`).

## Was die Proben nicht belegen

- Eine Prüfung der Signatur ohne Introspektion sieht das Deaktivieren nicht; das folgt aus dem Verfahren und ist nicht
  gemessen. Ebenso wenig ist die Gültigkeitsdauer der Tokens gemessen.
- Die Mindestrechte für die übrigen Aufgaben des Connectors, etwa das Anlegen von Benutzern, sind nicht gemessen.
- Feingranulare Administrationsberechtigungen sind nicht erprobt.
- Die Introspektion antwortet einem prüfenden Client, der in der Zielgruppe des Tokens steht (T1 Gegenprobe).
