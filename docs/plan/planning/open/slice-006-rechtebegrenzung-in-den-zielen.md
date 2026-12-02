# Slice slice-006: Rechtebegrenzung in den Provisionierungszielen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
[LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e);
[ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md),
[ADR-0041](../../adr/0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md).

**Berührte Spec-Stellen:** `SPEC-146`, `SPEC-148`, `SPEC-212`, `SPEC-220`, `SPEC-319`, `SPEC-408`; `ARC-005`,
`ARC-049` bis `ARC-054`, `ARC-074`.

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für das, was an der Rechtebegrenzung und den Pflichtkonfigurationen der Ziele noch offen ist, steht ein
Ausgang fest.

Bedrohung an der Grenze zum Zielsystem (`THR-020`, `THR-037`): Die technische Identität kann mehr, als die Positivliste
nennt, oder eine Pflichtkonfiguration verhindert eine Aufgabe. Was je Ziel nicht begrenzt ist, nimmt
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) hin. Offen ist:

- Keycloak: mit der Pflichteinrichtung nicht erprobte Aufgaben; die nie berechtigte Rolle eines genannten Clients;
  Berechtigungen ohne Ressource für `Roles` und `Groups`; Untergruppen und mehrere technische Identitäten; Credentials
  über die Änderung des Benutzers; ob die technische Identität sich selbst eine Rolle außerhalb der Positivliste geben
  oder die Konfiguration des Realms ändern kann; die Freigabe, die eine Client-Rolle streicht, bleibt abgewiesen,
  solange für ein Konto kein Auftrag mehr erfolgreich wird, und ob es dafür einen Ausweg braucht. Die Testinstanz der
  Referenzanwendung (`referenzanwendung/keycloak/realm-openiam-ziel.json`) gibt dem Service-Account `manage-users` statt
  der Pflichteinrichtung (`SPEC-095` b)); ihr Umstellen ist die erste Erprobung, mit `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` grün
  ([CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md)).
- Vault mit der engen Policy: ob eine Gruppe über einen einzeln benannten Namenspfad angelegt werden kann, ohne die
  Begrenzung zu öffnen (sonst legt das System keine Gruppen an,
  [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) führt
  sie als Gegenstand); wie der Connector den Namen einer benannten Gruppe in ihre Kennung auflöst; eine Entity oder
  Gruppe mit einer Policy außerhalb der Positivliste lässt sich weder ändern noch entziehen, auch bei Austritt und
  Sperre; ein beim Zurückschreiben verlorener Eintrag; das Überschreiben beim Anlegen über den Namenspfad; ob OpenBao
  Namen ohne Groß-/Kleinschreibung findet; es gibt keinen Pflichtfall am Ziel.
- Nicht belegt: die Rechtebegrenzung an Microsoft Active Directory, AWS, Google Workspace, Azure, OpenBao und Vault
  Enterprise.
- LDAP: keine Selbstprüfung der eigenen Rechte; die Regelmenge ist an einem Aufbau mit getrennten Teilbäumen erprobt.
- SCIM: Das Abweisen des Löschens einer Gruppe ist an einem Produkt erprobt; die Referenz-Testinstanz hat kein
  Rechtemodell, und kein Release belegt es.
- PostgreSQL: [LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) c)
  nennt als Geltungsbereich eine Datenbank, Rollen gelten aber im ganzen Cluster, auch für zwei Mandanten; ein
  verwaltetes Konto mit Superuser-Mitgliedschaft bleibt zuordenbar und übernehmbar (Verwaltungsrechte erkennt das
  System allein an Konten von Programmen); eine Neuanlage zwischen dem zweiten Lesen der OID und dem Commit bzw.
  zwischen Lesen und Löschen; vergibt ein Neuaufbau der Zieldatenbank neue OIDs, gelten Sperre und Austritt als
  ausgeführt, während das Konto aktiv sein kann, und das System erkennt den Neuaufbau nicht; nach einem Wechsel der
  technischen Rolle sind frühere Vergaben fremd, und jeder Entzug bleibt offen; laufende Sitzungen nach `SET ROLE`
  schreiben nach Entzug und Löschen weiter; keine Selbstprüfung; ein Login-Konto, dessen Rechte andere als Mitglied
  nutzen, gilt nicht als Mehrnutzerklasse.
- Kubernetes: Ein gleichnamig neu angelegtes Dienstkonto erbt die Bindungen; ob zusätzliche Mittel (Admission-Regeln)
  die benannten Grenzen enger ziehen; die Rolle der Identität mit `get` auf die benannten Rollen ist in dieser Form
  nicht erprobt.
- Alle Ziele: Das System prüft nicht, dass ein Objekt der Positivliste nichts Weiteres vermittelt.
- Active Directory: ob nach dem Setzen eines Passworts und bei Pflicht zur Änderung `pwdLastSet` den angenommenen Wert
  trägt und ob sich ein Zeitpunkt ohne Passwort setzen lässt; die Testinstanz hat keine Server-Seitengrenze, sodass ein
  Connector ohne Seiten und Bereiche nicht auffällt (`AD-E2E-005`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — die Wellen der Roadmap bringen Ports und Connectoren; die Konfiguration der Keycloak-Testinstanz
  oben gehört nicht dazu.
- Neue Zielsysteme — das Lastenheft legt den Umfang fest.
- Was [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md) und
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) schon hinnehmen — es bleibt dort.
- Fehlerklassen und Abgleich der Connectoren ohne Bezug zur Rechtebegrenzung — das führt
  `slice-010-fehlerklassen-und-abgleich`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: gemindert (Anforderung oder Kriterium mit Prüfung, bei
      Architektur-Wirkung mit ADR), hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung
      weiter offen in einem Folge-Slice.
- [ ] Pflichtkonfiguration je Ziel (`SPEC-212`) und Nachweisfälle entsprechen dem Ausgang; wo eine Zusage nicht
      haltbar ist, liegt ihre Änderung als eigene, reviewte Änderung vor.
- [ ] Für jede neue Erprobung liegt der Beleg unter `docs/plan/adr/belege/`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Pflichtkonfiguration und Nachweise |
| `docs/plan/adr/` | neu / update | Entscheidung je Ziel |
| `docs/plan/adr/belege/` | neu | Proben |
| `docs/user/betrieb-rechte-im-ziel.md` | update | Betreiberpflichten |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Verantwortlicher ist benannt; die Testumgebungen der betroffenen Ziele stehen
mit Docker Compose.

**Rückführungen:**

- `in-progress` → `next`: Die Ziele passen nicht in einen Lauf; je Zielfamilie ein Slice.
- `in-progress` → `open`: Eine Zusage des Lastenhefts ist an einem Ziel nicht haltbar und braucht die Entscheidung des
  Auftraggebers.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Ausgänge in ADR, Anforderung oder Folge-Slice, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Für die Ziele der Anbieter steht keine Testumgebung bereit, und ihre Punkte bleiben offen. — **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
