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
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[LH-QA-36](../../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e);
[ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0041](../../adr/0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md).

**Berührte Spec-Stellen:** `SPEC-144`, `SPEC-146`, `SPEC-148`, `SPEC-212`, `SPEC-220`, `SPEC-319`, `SPEC-321`;
`ARC-005`, `ARC-049` bis `ARC-054`, `ARC-074`.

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

**Ziel:** Für jedes Ziel steht fest, ob die Pflichtkonfiguration die technische Identität auf die Positivliste
begrenzt, und was gilt, wo sie es nicht tut.
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) nimmt allein die nicht oder unvollständig
umgesetzte Pflichtkonfiguration hin; dass auch die vollständig umgesetzte nicht begrenzt, ist offen.

Bedrohung an der Grenze zum Zielsystem (`THR-020`, `THR-037`): Die technische Identität trägt trotz der in der
Pflichtkonfiguration genannten Mittel mehr Rechte als die Positivliste, und ein kompromittierter oder fehlerhafter
Connector nutzt sie. Die Proben unter [`belege/0018/`](../../adr/belege/0018/README.md) und
[`belege/0016/`](../../adr/belege/0016/README.md) zeigen bzw. lassen offen:

- Kubernetes: Die Identität gibt sich eine Rolle der Positivliste selbst und liest danach Secrets clusterweit; sie
  löscht Bindungen anderer Herkunft, auch auf `cluster-admin`; Bindungen an `system:`-Gruppen werden angenommen.
- Vault: Über `identity/entity` mit `id` oder `name` im Rumpf gibt sich die Identität die Policy `admin` und ändert
  danach Policy-Definitionen.
- PostgreSQL: Die Rolle mit `CREATEROLE` gibt gelistete Rollen beliebigen Konten, legt weitere Rollen mit `CREATEROLE`
  an und kann über das Kennwort eines verwalteten Kontos eine Superuser-Mitgliedschaft annehmen; der Entzug einer von
  anderen vergebenen Mitgliedschaft bleibt mit Warnung wirkungslos; Namen über 63 Byte werden gekürzt.
- OpenLDAP: Die Identität legt Einträge mit eigenem `userPassword` an und übernimmt einen DN, den eine Gruppe
  außerhalb der Such-Basis nennt.
- Samba AD DC: Ein Administrator in der Such-Basis lässt sich deaktivieren, ändern, umbenennen und löschen; als
  Besitzer selbst angelegter Konten ergänzt die Identität das Rücksetzrecht. Die erprobte Instanz aktiviert ein Konto
  ohne Kennwort, entgegen den Eigenschaften der Testinstanz (`SPEC-321` Nr. 2).
- Keycloak: mit der Pflichteinrichtung nicht erprobte Aufgaben, die nie berechtigte Rolle eines genannten Clients,
  Berechtigungen ohne Ressource für `Roles` und `Groups`, Untergruppen und mehrere technische Identitäten, Credentials
  über die Änderung des Benutzers, Realm `master`.
- Nicht erprobt: die Rechtebegrenzung an Microsoft Active Directory, AWS, Google Workspace, Azure, OpenBao und Vault
  Enterprise; Emulationen belegen das Verhalten der Anbieter nicht. Dass die Active-Directory-Testinstanz kein
  Microsoft Active Directory belegt, nimmt
  [ADR-0041](../../adr/0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md) hin.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Connectoren.
- Neue Zielsysteme — das Lastenheft legt den Umfang fest.
- Die Entscheidung über die Keycloak-Eigenschaften, die
  [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md) schon hinnimmt — sie bleibt
  dort.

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
