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

Löst den Trigger 2 von [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) auf, für
`manage-users` **und** `view-clients` der Testinstanz; der Carveout bleibt `Aktiv`, solange `slice-048` (Trigger 1)
aussteht.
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

- [x] `referenzanwendung/keycloak/realm-openiam-ziel.json`: Der Service-Account trägt aus `realm-management` allein
      `query-users`, `query-clients`, `query-groups` und `view-users`, den Client-Scope `kc-admin-api` als Default und
      feingranulare Berechtigungen für die Positivliste; kein `manage-users`, keine andere `manage-`-Rolle, weder
      `view-clients` noch `view-realm`.
- [x] Der Durchstich liest die Rollen des Service-Accounts aus `realm-management` und findet genau diese vier; mit
      zusätzlichem `manage-users` wird er rot.
- [x] `make durchstich-keycloak` und `make durchstich-ganzer-weg` laufen auf dieser Einrichtung grün, als Pflichtlauf
      nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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
| `harness/README.md` | update | Zeile `make durchstich-keycloak` nennt PostgreSQL, Keycloak und die Pflichtrollen (Rollen-Fall) |
| [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | update | Geschichtszeile; die zwei Zeilen der Geltungs-Konfiguration für `manage-users` und `view-clients` der Realm-Datei entfallen |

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

- Eine Aufgabe des Wegs gelingt unter der Pflichteinrichtung nicht, die mit `manage-users` gelang — **Ausgang:**
  entfallen. Anlegen, Rolle, Client-Rolle, Gruppe, Entzug, Wiederholung und Ausfall laufen unter der Einrichtung grün:
  `make durchstich-keycloak` (7 Fälle) und `make durchstich-ganzer-weg` (1 Fall) Exit 0 auf `4bafe99` (Verifikation);
  der Befund an `slice-006` entfällt.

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

**Vorbehalt:** Diese Notiz schreibt der Planner; er ist kein Reviewer seiner eigenen Notiz, und ein anderer Kontext hat
sie nicht gelesen. Gebaut hat w3 (Implementer), reviewt w1
([Review](../../../reviews/2026-12-02-slice-058.md)), verifiziert w2
([Verifikation](../../../reviews/2026-12-02-slice-058-verifikation.md), Stand `4bafe99`; seitdem F-1 in `ae895fe`).

- **Ergebnis:** Der Service-Account der Testinstanz trägt aus `realm-management` allein `query-users`, `query-clients`,
  `query-groups`, `view-users`, den Default-Scope `kc-admin-api` und die vier Berechtigungen der Positivliste; weder
  `manage-users` noch `view-clients`. `make durchstich-keycloak`, `make durchstich-ganzer-weg` und `make gates` sind auf
  `4bafe99` grün; fünf Mutationen der Verifikation sind rot. Kein HIGH, kein MEDIUM; F-1 (Sensor-Zeile) ist mit
  `ae895fe` behoben und nennt jetzt PostgreSQL, Keycloak und die Pflichtrollen.
- **Was hat funktioniert:** Der Rollen-Fall liest die wirksame Menge (`…/role-mappings/clients/{id}/composite`) mit dem
  Token des Service-Accounts; er wird unter einer über eine Gruppe zugefügten Rolle rot (Review P-1) und unter
  `manage-users` und fehlendem `view-users` (Verifikation M-A, M-B). Die Einrichtung wurde vor dem Schreiben in einem
  Wegwerf-Container erprobt; das Review und die Verifikation auf anderen Maschinen als dem Bau fanden F-2 und V-1, die
  der Bau nicht sah.
- **Was ging anders als geplant:**
  - Der Import mit Berechtigungen geht in Keycloak 26.8.2, braucht aber feste Kennungen (UUIDs) an `reports-app`,
    `viewer`, `reader` und `/berichte` und einen Stub `realm-management` (`bearerOnly`); eine Kennung, die Keycloak
    nicht auflöst, lässt den Server nicht starten (Review P-2).
  - `view-clients` entfällt ebenfalls (§1 nannte zunächst allein `manage-users`); die Suche nach `clientId` findet den
    Client dennoch, über die Berechtigung `Clients` `view` (F-2, V-2). §1 und §3 sind nachgezogen.
  - Die Sensor-Zeile von `make durchstich-keycloak` verlor „PostgreSQL“ und nannte die Einrichtung nicht (F-1, V-1);
    behoben in `ae895fe`.
  - `Users` wählt die Ressource `Users` aus, `SPEC-212` d) sagt „keine Auswahl“; Wirkung gleich (F-5, INFO).
- **Keine Spec-Zeile nötig:** `SPEC-212` d) legt den Inhalt der Einrichtung fest, `SPEC-117` (Harness) dass die
  Testinstanz sie trägt, `SPEC-170` die Version. Wie der Import die Ressourcen nennt, ist Werkzeug-Detail der
  Testinstanz
  und gehört in keine Spezifikation (Review, Frage 3 und offene Spec-Frage).
- **Benannte Grenzen:**
  - Die festen Kennungen und der Stub `realm-management` sind allein für Keycloak 26.8.2 belegt (F-3, V-3). Wechselt
    der Pin (Digest oder Linie, `SPEC-170`), kann der Import andere Ressourcennamen führen; der Bruch ist laut (Server
    startet nicht, Grund nur im Log des Containers), nicht still. Weder Compose-Kommentar noch Image-Zeile nennen die
    Bindung; sie steht hier.
  - Fehlt `view-users`, bleiben die anderen sechs Fälle grün (Verifikation M-B, V-7): die Rolle gehört zu `SPEC-095` b),
    trägt aber nichts für den Weg; der Rollen-Fall ist ihr einziger Wächter. Das ist eine Grenze, kein Mangel.
  - Die Obergrenze (Berechtigung wird weiter, Überschussrechte) hält kein Fall der Testinstanz (F-4, V-4);
    `KC-E2E-007` (d), (f), (h) sind Release-Nachweis je Version und von keinem Slice getragen.
- **Steering-Loop-Eintrag:** **Neuer Sensor:** der Fall `der Service-Account trägt aus realm-management allein die
  Rollen
  der Pflichteinrichtung` fährt mit `make durchstich-keycloak` und hält die wirksame Rollenmenge gegen `SPEC-095` b)
  (Pflichtlauf
  nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), kein Gate in `make gates`).
  liegt in `KeycloakDurchstichTest.kt` (`referenzanwendung/src/durchstich/`, Fall zu den Rollen).
  **Geschärfte Regel für den nächsten Lauf (gezählt, nicht
  verkörpert):** Ein Slice, der den Trigger eines Carveouts auflöst, nennt in §1 und §3 jeden Wert, den Trigger und
  Geltungs-Konfiguration nennen (hier `view-clients` neben `manage-users`), und führt den Carveout als Zeile der
  Datei-Tabelle (F-2). Eine benannte Spec-Lücke entstand nicht.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-058.md`, kein Zähler gesetzt:
  - `BEO-ALL/target-zeile-hinter-dem-inhalt` (F-1, V-1; behoben in `ae895fe`)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (F-2, V-2: Carveout und `view-clients` nicht in §1 und §3)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-4, V-4: `KC-E2E-007` (d), (f), (h) ohne Träger; Träger jetzt
    `wave-006-adapter`)
  - Keine Klasse trifft: F-3 (Kopplung der Kennungen an den Pin; benannte Grenze oben) und F-5.
- **Folge-Slices:** Keine neuen. Die Fälle `KC-E2E-007` (d), (f), (h) (Gegenprobe mit Überschussrechten,
  Release-Nachweis) trägt die Zeile `wave-006-adapter` der [Roadmap](../in-progress/roadmap.md);
  w1 trägt dort „Nachweise
  `KC-E2E-007` je Release-Version (Keycloak-Ziel)“ als eigenen Commit nach dieser Closure ein. Der Selbsttest des
  Connectors (`SPEC-220` Nr. 9) und der Bericht `serviceAccountRoles` liegen ebenfalls bei `wave-006-adapter`;
  Offene Fragen der Rechtebegrenzung bei [`slice-006`](../open/slice-006-rechtebegrenzung-in-den-zielen.md).
- **Carveouts:** [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) bleibt `Aktiv`:
  Trigger 2 ist erfüllt (grüne Läufe für `manage-users` und `view-clients`), Trigger 1 (`slice-048`) steht aus. Die zwei
  Zeilen der Geltungs-Konfiguration für die Realm-Datei entfallen; die Geschichtszeile nennt die Auflösung.
- **Risiken aus §6:** das eine Risiko mit Ausgang (siehe §6): entfallen.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig (der Rollen-Fall ist ein Sensor, keine Hard Rule).
  Folge-Slice: kein neuer; Träger der offenen Fälle ist `wave-006-adapter`. Register: die Dateien oben.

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
