# Slice slice-058: Keycloak-Testinstanz mit Pflichteinrichtung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** `SPEC-095` · `SPEC-212`

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-058.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Keycloak-Testinstanz der Referenzanwendung gibt dem Service-Account die Pflichteinrichtung nach `SPEC-095`
b) und c) und `SPEC-212` statt `manage-users`, und der Weg läuft damit.

Löst [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) für `manage-users` auf.
Befunde: Verifikation von `slice-041` V-8, Review F-7; Review der Carveouts F-4 und F-6.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Selbsttest des Connectors (`SPEC-220` Nr. 9) und Bericht `serviceAccountRoles` aus `KC-E2E-007` — `wave-006-adapter`,
  die den Connector vollständig baut.
- Gegenprobe mit Überschussrechten über eine zweite technische Identität (Messmethode von
  [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)) — Release-Nachweis;
  hier allein die Einrichtung, unter der er läuft.
- Offene Fragen der Rechtebegrenzung im Ziel — `slice-006`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `referenzanwendung/keycloak/realm-openiam-ziel.json`: Der Service-Account trägt aus `realm-management` allein
      `query-users`, `query-clients`, `query-groups` und `view-users`, den Client-Scope `kc-admin-api` als Default und
      feingranulare Berechtigungen für die Positivliste; kein `manage-users`, keine andere `manage-`-Rolle, weder
      `view-clients` noch `view-realm`.
- [ ] Der Durchstich liest die Rollen des Service-Accounts aus `realm-management` und findet genau diese vier; mit
      zusätzlichem `manage-users` wird er rot.
- [ ] `make durchstich-keycloak` und `make durchstich-ganzer-weg` laufen auf dieser Einrichtung grün, als Pflichtlauf
      nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/keycloak/realm-openiam-ziel.json` | update | Pflichteinrichtung statt `manage-users` |
| `referenzanwendung/compose-keycloak.yaml` | update | Kommentar zur Kopplung: feste Kennungen der Realm-Datei |
| `KeycloakDurchstichTest` | update | Fall: Rollen des Service-Accounts aus `realm-management` |
| `GanzerWegTest` | unverändert | Der Weg läuft auf derselben Einrichtung und trägt sie ohne eigenen Fall |
| `harness/README.md` | update | Zeile `make durchstich-keycloak` nennt Einrichtung und Rollen-Fall |

**Plan (Schritt 4), je Liefer-Punkt.**

1. **Einrichtung im Realm-Import** (`SPEC-095` b) und c), `SPEC-212` Pflichteinrichtung a) bis d)). Der Import trägt
   `adminPermissionsEnabled`; Keycloak legt damit den Client `admin-permissions` an, die Datei führt ihn mit
   `authorizationSettings`: eine Richtlinie `user` auf den Service-Account und je Ressourcentyp eine Berechtigung nach
   der Tabelle unter d) (`Clients` `view` auf `reports-app` und `realm-management`; `Users` `view`, `manage`,
   `map-roles`, `manage-group-membership` auf die Ressource `Users`, also alle; `Roles` `map-role` auf `viewer` und
   `reader`; `Groups` `view`, `manage-membership` auf `/berichte`). Ressourcen nennen die Berechtigungen nach Kennung;
   die Datei setzt dafür feste Kennungen an `reports-app`, `viewer`, `reader`, `/berichte` und führt `realm-management`
   mit fester Kennung (Keycloak legt dessen Rollen beim Import an). Rollen des Service-Accounts: `query-users`,
   `query-clients`, `query-groups`, `view-users`; der Client-Scope `kc-admin-api` bleibt Default. `manage-users` und
   `view-clients` entfallen; keine Verwalterkonten im Realm, die geschützte Gruppe (`SPEC-212` i)) entfällt damit.
   Erprobt vor dem Schreiben in einem Wegwerf-Container (Keycloak 26.8.2, Digest der Compose-Datei): Der Import mit
   Berechtigungen, auch mit den Kennungen der Datei, gelingt; die Berechtigungen der Probe und des Imports stimmen im
   Teilexport überein.
2. **Fall zu den Rollen** (Kriterium: `SPEC-095` b) „genau diese vier“). `managementRoles()` liest mit dem Token des
   Service-Accounts sein Konto, den Client `realm-management` und
   `role-mappings/clients/{id}/composite` und vergleicht die Menge mit den vier Rollen; sie ist so die wirksame Menge,
   nicht die des Imports. Die Zusagen, die allein der Weg trägt: Scope `kc-admin-api` (ohne ihn weist die Admin API
   ab), `adminPermissionsEnabled` und die vier Berechtigungen (ohne sie scheitert die Zuordnung).
3. **Pflichtläufe** nach
   [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): `make durchstich-keycloak`,
   `make durchstich-ganzer-weg`, `make gates`.

**Mutationen (Wegwerfkopie des Arbeitsbaums, nie im Arbeitsbaum; je Lauf `make durchstich-keycloak`, rot gesehen):**

| Bruch an der Realm-Datei | Ergebnis |
|---|---|
| `manage-users` zusätzlich | Rollen-Fall rot |
| `view-clients` zusätzlich | Rollen-Fall rot |
| `view-realm` zusätzlich | Rollen-Fall rot |
| `kc-admin-api` nicht mehr Default-Scope | alle sieben Fälle rot (Aufruf der Admin API scheitert) |
| Berechtigung `Roles` entfernt | fünf Fälle rot (Zuordnung `viewer` scheitert) |
| Berechtigung `Groups` entfernt | Fall Client-Rolle und Gruppe rot |
| Berechtigung `Users` entfernt | fünf Fälle rot (Anlegen und Zuordnung) |
| Berechtigung `Clients` entfernt | sechs Fälle rot, auch der Rollen-Fall (`realm-management` nicht auffindbar) |
| `adminPermissionsEnabled` entfernt (Client bleibt in der Datei) | Keycloak startet nicht, Exit 1 |

**Benannt statt gebaut:**

- Die Gegenprobe mit Überschussrechten und die Fälle `KC-E2E-007` (d), (f), (h) sind Release-Nachweis, nicht Gegenstand
  (§1).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md`
in `done/`), und `slice-054` liegt in `done/`; beide ändern `KeycloakDurchstichTest` und `GanzerWegTest`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Weg braucht unter der Einrichtung eine Änderung am
  Connector; die gehört dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): Die gepinnte Keycloak-Version trägt die feingranularen Berechtigungen
  der Pflichteinrichtung nicht in der Form, die `SPEC-212` nennt; dann entscheidet der Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Aufgabe des Wegs gelingt unter der Pflichteinrichtung nicht, die mit `manage-users` gelang — **Ausgang:** bei
  Closure; der Befund geht an `slice-006`.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer für die Testinstanz.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
