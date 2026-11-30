# Belege zu ADR-0018

| Probe | Verzeichnis | Images |
|---|---|---|
| Was ist ein `User` in Kubernetes | `kubernetes-user-1.37.3/` | `registry.k8s.io/kube-apiserver:v1.37.3@sha256:1a00343a748fe98faed757d719c4836465dfc63c96a6d3d07f2fc20397971773`, `registry.k8s.io/etcd:3.7.0-0@sha256:6ecefbe2510c4a30573a62a4d6dd175acf881ca67003fcd91849a16df7a724d5` |
| Wer handelt unter einer Vault-`entity` | `vault-entity-2.2.2/` | `hashicorp/vault:2.2.2@sha256:dfa48c2fa2b0099ccb47681ec5c4804bf5aec9d6879ecfee07ad4b92a5427ad6` |
| Rechte und Kennungen: Kubernetes RBAC | `kubernetes-rechte-1.37.3/` | wie `kubernetes-user-1.37.3/` |
| Rechte und Kennungen: Vault | `vault-rechte-2.2.2/` | wie `vault-entity-2.2.2/` |
| Varianten der Vault-Policy, eigene Entity, Rückschreiben | `vault-varianten-2.2.2/` | wie `vault-entity-2.2.2/` |
| Rechte und Kennungen: PostgreSQL | `postgresql-rechte/` | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f`, `postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71` |
| Rechte und Kennungen: OpenLDAP 2.6.16 | `ldap-rechte-2.6.16/` | `fedora@sha256:a7d72ba2745b100a3351087472e5ee7b2450af7cf331e7673007e3817612839c`; Pakete mit Version im Lauf installiert |
| `refint` beim Löschen des einzigen Mitglieds (Lauf vom 2026-11-30) | `ldap-refint-2.6.16/` | wie `ldap-rechte-2.6.16/` |
| Rechte und Kennungen: Samba AD DC 4.25.1 | `ad-rechte-samba-4.25.1/` | `diegogslomp/samba-ad-dc@sha256:9683e0d12957fbe90b2bf31fe2fb06c44caf58d355f6d74944531ee89e4a9bad` (Drittanbieter-Image) |
| Kennungen und Sicht: SCIM | `scim-kennungen/` | scim2-server 0.8.7, i2scim 0.10.7 (Digests in `run.sh`) |

`run.sh` startet die Container, ruft `probe.py` und räumt auf; `run.out` ist die Ausgabe des Laufs vom 2026-11-29,
soweit die Zeile kein anderes Datum nennt.
Schlüssel, Zertifikate, Tokens und Kennwörter entstehen im Lauf.

## Kubernetes: was die Ausgabe zeigt

- Die Gruppe `/api/v1` führt keine Ressource `users`; `GET /api/v1/users` ist 404 (K1).
- Eine Bindung an einen Benutzernamen gelingt, ohne dass es den Benutzer gibt, auch an einen nie benutzten Namen (K3).
- Zwei Zertifikate mit gleichem `CN` und verschiedenen Schlüsseln und zwei Tokens mit verschiedener `uid` handeln unter
  demselben Benutzernamen und erhalten dieselben Rechte (K2, K4).

## Vault: was die Ausgabe zeigt

- Anmeldungen mit demselben Benutzerkonto und mit verschiedenen `secret_id` derselben AppRole ergeben dieselbe Entity
  (V1, V2).
- Anmeldedaten eines anderen Namens aus einem zweiten Mount lassen sich an dieselbe Entity binden; die Anmeldungen
  beider Namen führen eine Policy der Entity unter `identity_policies` (V3, V4). Ein Zugriff mit ihr ist nicht
  gemessen.
- Je Mount trägt eine Entity höchstens einen Alias (V5).

## Rechte der technischen Identität

Die Proben `*-rechte-*` und `scim-kennungen/` messen mit eingeschränkter Identität, nicht als
Administrator; die Einrichtung steht in `run.sh` und im Skript. `run.out` ist der Lauf vom 2026-11-29. Keine Ausgabe
sagt etwas über einen Connector, weil es keinen Code gibt.

### Kubernetes (`kubernetes-rechte-1.37.3/`)

- Eine Rolle der Positivliste kann die Identität sich selbst geben und danach Secrets lesen, clusterweit auch in
  `kube-system` (K-b13 bis K-b16).
- Bindungen anderer Herkunft kann sie löschen, auch solche auf `cluster-admin` und `system:kube-scheduler` (K-b22,
  K-b23).
- Bindungen an die Gruppen `system:authenticated`, `system:unauthenticated` und `system:serviceaccounts:app` werden
  angenommen und wirken (K-g1 bis K-g4).
- Rollen ohne Regeln oder mit einer Teilmenge ihrer Rechte kann sie auch außerhalb der Liste binden.
- Ein gleichnamig neu angelegter ServiceAccount erhält die Rechte der alten Bindung.

### Vault (`vault-rechte-2.2.2/`)

- Über `identity/entity` mit `id` oder `name` im Rumpf gibt sich die Identität die Policy `admin` und schreibt danach
  Policy-Definitionen; über den `id`-Pfad ist das mit der `default`-Policy 403 (V-x3 bis V-x5). `root` wird abgewiesen
  (V-x7).
- Anlegen unter vorhandenem Namen überschreibt, ohne Konflikt.
- Eine neu angelegte Entity oder Gruppe hat eine neue Kennung; Policies wirken über ihren Namen.

### OpenLDAP: `refint` (`ldap-refint-2.6.16/`)

- Ohne `olcRefintNothing` bleibt beim Löschen der einzige Wert in `member` und `uniqueMember` stehen; ein gleichnamig
  neu angelegter Eintrag erhält die Rechte der Gruppe (R1).
- Mit `olcRefintNothing` steht dort der Platzhalter, auch bei Neuanlage ohne Pause (fünf Läufe) und ohne Eintrag am
  Platzhalter-DN; Umbenennen und Verschieben ziehen den Verweis nach (R2 bis R4, R6).
- `memberUid` nennt Mitglieder nach Namen und bleibt in jedem Fall stehen.
- Gemessen ist eine Datenbank; Verweise in einer zweiten Datenbank sind nicht gemessen.

### PostgreSQL (`postgresql-rechte/`)

- Der Entzug einer Mitgliedschaft, die eine andere Rolle vergeben hat, endet mit Warnung `01000` und lässt sie
  bestehen.
- Namen über 63 Byte werden gekürzt; `GRANT` und `DROP ROLE` unter einem längeren Namen treffen die Rolle mit dem
  gekürzten.
- Die technische Rolle (`CREATEROLE`, `ADMIN` auf die gelisteten) kann die gelisteten Rollen beliebigen Konten geben und
  weitere Rollen mit `CREATEROLE` anlegen. `SUPERUSER` zu vergeben und `pg_authid` zu lesen gelang auf den erprobten
  Wegen nicht.
- Erhält ein verwaltetes Konto vom Betrieb Mitgliedschaft in einer Superuser-Rolle, kann die technische Rolle sein
  Kennwort setzen, sich anmelden und diese Rolle annehmen.
- Rollen und Mitgliedschaften gelten im ganzen Cluster, nicht in einer Datenbank.

### OpenLDAP (`ldap-rechte-2.6.16/`)

- Die Identität kann Einträge mit selbst gewähltem `userPassword` anlegen und sich damit anmelden.
- Nennt eine Gruppe außerhalb der Such-Basis einen DN im Teilbaum, kann sie diesen DN durch Umbenennen oder durch
  Löschen und Neuanlegen mit eigenem Kennwort übernehmen (B4; `run.out`, Zeile 203 bis 209).
- Ein nicht lesbarer Eintrag ergibt eine erfolgreiche Suche ohne Treffer, wie ein gelöschter.

### Samba AD DC (`ad-rechte-samba-4.25.1/`)

- Diese Instanz aktiviert ein Konto ohne Kennwort (`run.out`, Zeile 16, 23 und 24).
- Ein Domänen-Administrator in der Such-Basis lässt sich mit der Delegation deaktivieren, ändern, umbenennen und löschen
  (Zeile 62 bis 65).
- Ohne Recht zum Zurücksetzen kann die Identität an selbst angelegten Konten als Besitzer das Recht ergänzen, ein
  Kennwort setzen und sich anmelden (F2).

### SCIM (`scim-kennungen/`)

- Beide SCIM-Testinstanzen vergeben nach Löschen und Neuanlegen eine neue `id`.

Die Proben zu AWS (Nachbildung und Dokumentation) liegen bei [`belege/0024/`](../0024/README.md).

## Vault: Varianten der Policy (`vault-varianten-2.2.2/`)

Dev-Modus, ein Knoten. Die Buchstaben der Varianten (P Pflichtform, E, D, X, N, T, H, Z) erklärt `probe.py`.

- Enthält der Name der eigenen Entity Großbuchstaben, ändert die Identität ihre eigene Entity über den Namenspfad und
  gibt sich gelistete Policies, in mehreren Schreibweisen (V-f1). Mit Standardname und kleingeschriebenem Namen gelang
  das nicht. Ein `deny` auf `identity/entity/id/<eigene>` und `identity/entity/name/<eigener>` verhinderte es
  (gemessen an P und T).
- Trägt eine schreibbare Gruppe zusätzlich `admin`, nimmt sich die Identität auf und ist Administrator (V-d9).
- Trägt eine Entity eine nicht gelistete Policy, weist P und N den Entzug der gelisteten mit 403 ab, und das alte Token
  liest weiter; E, D, T, H und Z entziehen (V-t09b).
- Gruppen unterscheidet Vault nicht nach Groß- und Kleinschreibung: Schreiben unter anderer Schreibweise ändert dieselbe
  Gruppe (V-g-1, V-g-2).
- Auf den erprobten Wegen verhinderte nichts, dass ein Zurückschreiben einen zwischenzeitlich entfernten Eintrag
  wiederherstellt (V-r-1 bis V-r-6).
- Keine erprobte Variante sperrte alle Angriffswege und erfüllte zugleich alle Aufgaben.

## Was die Proben nicht belegen

- Wie ein bestimmter Cluster oder eine bestimmte Vault-Installation Anmeldungen einrichtet. Ob mehrere Menschen
  tatsächlich unter einem Namen oder einer Entity handeln, bestimmt diese Einrichtung.
- Andere Anmeldeverfahren als die genannten, etwa OIDC.
- Microsoft Active Directory, AWS, Google Workspace, Azure, OpenBao und Vault Enterprise.
- Andere ACL-, Delegations-, RBAC- und Policy-Varianten als die in den Skripten, auch zusätzliche Schutzmittel wie
  Admission-Regeln.
