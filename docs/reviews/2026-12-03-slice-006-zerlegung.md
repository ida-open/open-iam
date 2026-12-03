# Schnittvorschlag: slice-006 nach Zielfamilie — 2026-12-03

**Schnittvorschlag, kein Review.** Entwurf des Planners (Claude Code, Modell claude-sonnet-5-5). Kein
Self-Review-Anspruch und kein Review-Report: Der Text ersetzt keinen Report nach `.harness/skills/reviewer.md`, und kein
anderer Kontext hat ihn gelesen. Er ist ein Zeitdokument; er legt keinen Slice an und ändert keinen Plan.

**Gegenstand:** [`slice-006`](../plan/planning/open/slice-006-rechtebegrenzung-in-den-zielen.md) führt die Punktliste
der offenen Rechtebegrenzung in den Provisionierungszielen. Der Vorschlag zeigt, wie die Liste bei der Planung der Welle
`wave-006-adapter` nach Zielfamilie zu schneiden wäre. Die Nummern 127 bis 139 sind Namen der Vorschläge, keine
vergebenen Kennungen.

**Herkunft des Belegten:** gelesen aus den Slices `slice-048`, `slice-058`, `slice-060`, `slice-083`, `slice-106`,
`slice-113`, `slice-116`, `slice-117`, ihren Reviews unter `docs/reviews/` und `docs/plan/adr/belege/`; nichts davon
habe ich neu gefahren. Die Verifikation von `slice-060` habe ich nicht gelesen.

## Belegter Stand je Punkt

**Keycloak.**

- Belegt durch `slice-058` (§6, §7; Verifikation vom 2026-12-02): Anlegen eines Kontos, Zuordnen und Entziehen von
  Realm-Rolle, Client-Rolle und Gruppe, Wiederholung und Ausfall unter der Pflichteinrichtung. Beleg: `make
  durchstich-keycloak` (7 Fälle) und `make durchstich-ganzer-weg`, Exit 0 auf `4bafe99`. Ebenfalls dort: Die Suche des
  Clients nach `clientId` gelingt ohne `view-clients` (Befund F-2, V-2).
- Belegt durch `slice-060`: Das Kennzeichen des Eigentumsnachweises schreiben und lesen (Fall in
  `KeycloakDurchstichTest`, auf dem Realm-Import, den `slice-058` auf die Pflichteinrichtung umgestellt hat).
- Kein Beitrag zu einem Punkt: `slice-048` (Mandantenbindung, `service-account-`, Weiterleitung), `slice-083`
  (Rückrufprüfung des Transports, also nicht Rechte), `slice-106`, `slice-113`, `slice-116`, `slice-117` (Wartezeit,
  Lesen vor dem Ende des Auftrags, abgewiesene Entzüge, Jitter). Die Zuordnung von `slice-083` zum belegten Stand trifft
  nicht zu.
- Offen, nirgends belegt: nie berechtigte Rolle eines genannten Clients; Berechtigungen ohne Ressource für `Roles` und
  `Groups`; Untergruppen und mehrere technische Identitäten; Credentials und Anmeldung mit gesetztem Kennwort;
  Selbstvergabe und Konfiguration des Realms; Ausweg bei der Streichung einer Client-Rolle; die Aufgaben aus
  `belege/0016` »Was die Proben nicht belegen«, die oben fehlen (Clients listen, Vorname und E-Mail, Aufgaben am
  Service-Account, Realm-Rolle nach Namen).

**PostgreSQL.** Nichts belegt. `open-iam-connector-jdbc` enthält noch keine Kotlin-Datei; die Proben unter
`docs/plan/adr/belege/0018/postgresql-rechte` laufen ohne Connector, und kein Review führt eine Probe der acht Punkte.

**Übrige Familien.** Kein Punkt belegt; die Proben der ADR-Belege (`0018`, `0024`) laufen ohne Connector oder sind
Nachbildungen, die die Begrenzung im Ziel nicht belegen (`SPEC-205`).

## Punkt → Zielfamilie → Vorschlag

Jeder Vorschlag hat höchstens drei Liefer-Punkte. Der Wortlaut der Punkte folgt `slice-006` §1; Klammern ergänzen.

- **Keycloak: restliche Aufgaben mit der Pflichteinrichtung** → Keycloak → Vorschlag 127 Keycloak: Aufgaben und
  Berechtigungen der Pflichteinrichtung; Liefer-Punkte: (1) restliche Aufgaben; (2) nie berechtigte Rolle eines
  genannten Clients; (3) Berechtigungen ohne Ressource für `Roles` und `Groups`.
- **Keycloak: Untergruppen und mehrere Identitäten; Credentials; Selbstvergabe und Realm-Konfiguration** → Keycloak →
  Vorschlag 128 Keycloak: Grenzen der technischen Identität; Liefer-Punkte: (1) Untergruppen und mehrere Identitäten;
  (2) Credentials und Anmeldung; (3) Selbstvergabe, Konfiguration des Realms.
- **Keycloak: Freigabe, die eine Client-Rolle streicht, bleibt abgewiesen — Ausweg?** → Keycloak → Vorschlag 129
  Keycloak: Ausweg und Vererbung; Liefer-Punkte: (1) Ausweg bei der Streichung (`SPEC-408` Nr. 5 e)); (2) »Alle Ziele«.
- **Alle Ziele: das System prüft nicht, dass ein Objekt der Positivliste nichts Weiteres vermittelt** → Keycloak
  (Entscheidung 1) → Vorschlag 129; Liefer-Punkte: Punkt (2) von 129.
- **PostgreSQL: Geltungsbereich Datenbank gegen Rollen im ganzen Cluster, zwei Mandanten; Superuser-Mitgliedschaft;
  Mehrnutzerklasse** → PostgreSQL (JDBC) → Vorschlag 130 PostgreSQL: Geltungsbereich und Konten; Liefer-Punkte: (1)
  Cluster-Geltung; (2) Superuser-Mitgliedschaft; (3) Login-Konto als Mehrnutzerklasse.
- **PostgreSQL: Neuanlage zwischen Lesen und Commit; Neuaufbau mit neuen OIDs; Wechsel der technischen Rolle** →
  PostgreSQL (JDBC) → Vorschlag 131 PostgreSQL: Rennen und Kennungen; Liefer-Punkte: (1) Neuanlage zwischen zweitem
  Lesen der OID und Commit bzw. Löschen; (2) Neuaufbau; (3) Wechsel der technischen Rolle.
- **PostgreSQL: Sitzungen nach `SET ROLE`; keine Selbstprüfung** → PostgreSQL (JDBC) → Vorschlag 132 PostgreSQL:
  Sitzungen und Selbstprüfung; Liefer-Punkte: (1) Sitzungen nach Entzug und Löschen; (2) Selbstprüfung.
- **Vault: Gruppe über benannten Namenspfad anlegen; Auflösung Name → Kennung; Überschreiben beim Anlegen** → Vault /
  OpenBao → Vorschlag 133 Vault: Gruppen über den Namenspfad; Liefer-Punkte: (1) Anlegen über den Namenspfad; (2)
  Auflösung des Namens; (3) Überschreiben.
- **Vault: Policy außerhalb der Positivliste (auch Austritt, Sperre); verlorener Eintrag; kein Pflichtfall** → Vault /
  OpenBao → Vorschlag 134 Vault: Fremde Policies und Zurückschreiben; Liefer-Punkte: (1) fremde Policy; (2)
  Zurückschreiben; (3) Pflichtfall am Ziel.
- **OpenBao: Namen ohne Groß-/Kleinschreibung; Rechtebegrenzung an OpenBao und Vault Enterprise nicht belegt** → Vault /
  OpenBao → Vorschlag 135 OpenBao und Vault Enterprise; Liefer-Punkte: (1) Groß-/Kleinschreibung; (2) Rechtebegrenzung;
  (3) Form N mit `deny` und Pflichtfall zur Eskalation am Ziel (N-I-2 aus `slice-098`, braucht eine Vault-Testinstanz).
- **Active Directory: `pwdLastSet`; Seitengrenze der Testinstanz (`AD-E2E-005`); Microsoft AD nicht belegt** → Active
  Directory → Vorschlag 136 Active Directory; Liefer-Punkte: (1) `pwdLastSet`; (2) Seitengrenze; (3) Microsoft Active
  Directory.
- **AWS, Google Workspace, Azure: Rechtebegrenzung nicht belegt** → Cloud → Vorschlag 137 Cloud-Ziele; Liefer-Punkte:
  (1) AWS; (2) Google Workspace; (3) Azure.
- **LDAP: keine Selbstprüfung; Regelmenge an einem Aufbau erprobt. SCIM: Gruppenlöschung nur an einem Produkt** → LDAP /
  SCIM → Vorschlag 138 LDAP und SCIM; Liefer-Punkte: (1) Selbstprüfung; (2) andere Aufbauten; (3) SCIM-Gruppenlöschung
  je Produkt.
- **Kubernetes: gleichnamiges Dienstkonto erbt Bindungen; Admission-Regeln; `get` auf benannte Rollen** → Kubernetes →
  Vorschlag 139 Kubernetes; Liefer-Punkte: (1) Dienstkonto; (2) Admission-Regeln; (3) `get` auf benannte Rollen.

## Die drei Entscheidungen

- **»Alle Ziele«** (das System prüft nicht, dass ein Objekt der Positivliste nichts Weiteres vermittelt) hängt an die
  Keycloak-Familie, als zweiter Punkt von Vorschlag 129. Grund: Keycloak erkennt Verwaltungsrechte über Gruppen und
  zusammengesetzte Rollen, die Frage hat dort am ehesten eine Probe. Der Punkt gilt für alle Ziele; ein Ausgang dort
  ersetzt keine Probe in den anderen Familien.
- **`THR-037` nur bei Active Directory** (Vorschlag 136); die übrigen Familien nennen `THR-020`. Das folgt dem
  Bedrohungsregister der Spezifikation.
- **[LH-FA-28](../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) (SCIM)** kommt in den Bezug der
  Familie LDAP/SCIM (Vorschlag 138), neben [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel).

## Bezug und Spec-Stellen je Familie

- Keycloak: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel); `SPEC-212`, `SPEC-220`, bei 129 auch
  `SPEC-408`; `ARC-049`, `ARC-050`.
- PostgreSQL: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-31](../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel); `SPEC-148`,
  `SPEC-212`; `ARC-049`, `ARC-054`.
- Vault/OpenBao, Cloud, Kubernetes: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele); `SPEC-146`,
  `SPEC-212`; `ARC-049`, `ARC-053`.
- Active Directory: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-44](../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel); `SPEC-212`, `SPEC-319`;
  `ARC-049`, `ARC-074`.
- LDAP/SCIM: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
  [LH-FA-28](../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel); `SPEC-212`; `ARC-049`, `ARC-051`,
  `ARC-052`.

## Was der Schnitt voraussetzt

- Start je Vorschlag wie in `slice-006` §4: ein Verantwortlicher, die Testumgebung der Familie mit Docker Compose,
  `wave-009-spec-review` in `done/`. Die meisten Punkte brauchen den Connector aus `wave-006-adapter` oder eine
  Testumgebung, die es nicht gibt; deshalb wird der Schnitt erst bei der Planung dieser Welle gezogen.
- Ohne Testumgebung der Anbieter bleiben die Punkte für Vorschläge 135 (Vault Enterprise, OpenBao), 136 (Microsoft AD)
  und 137 offen; das Risiko aus `slice-006` §6 betrifft genau sie.
- Ein Block, der gemeinsam Code in einem eigenen Bereich liefert und eine gemeinsame Closure-Bedingung hat, fand sich
  nicht. Am nächsten kommen die acht PostgreSQL-Punkte (130 bis 132), deren Code in `open-iam-connector-jdbc` aus
  `wave-006-adapter` kommt; sie haben keine gemeinsame Closure-Bedingung.
