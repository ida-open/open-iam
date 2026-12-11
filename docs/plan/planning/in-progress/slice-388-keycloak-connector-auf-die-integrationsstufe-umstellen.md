# Slice slice-388: Keycloak-Connector auf die Integrationsstufe umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), §Übergang Schritt 6) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` (Liste der umgestellten Adapter) · `SPEC-117` ·
`SPEC-170`.

**Verantwortlich:** Claude (Zweig `slice-388`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `open-iam-connector-keycloak` ist umgestellt: Seine Vertragsfälle und die Systemfälle, die `slice-383` ihm als
Integration zuordnet (Rechtegrenze, Fehlerantworten, abgewiesener Realm `master`), laufen in seinem
Integrations-Quellsatz gegen Keycloak allein, ohne PostgreSQL und ohne Komposition, mit gültigem Stempel; der Connector
steht in der Liste der Spezifikation ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Integrations-E2E nach
  [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) — sie bleiben Szenarien
  der Stufe E2E je Komposition (Nr. 1 c) der ADR) und ziehen mit `slice-389` um; ob ein Pflichtfall künftig allein in
  der Integration läuft, entscheidet der Change Request zum Lastenheft, nicht dieser Slice.
- Keine weiteren Connectoren — sie sind nicht gebaut (`wave-006-adapter`) und bekommen ihre Integration mit dem Slice,
  der sie baut (Nr. 7 der ADR).
- Keine Änderung am Hauptcode des Connectors — ein Befund bekommt einen Träger in `open/`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Vertragsfälle: Hat das Testkit Vertragsfälle für den Port des Connectors, fährt der Integrations-Quellsatz sie
      gegen Keycloak, mit derselben Menge wie der Fake-Lauf im Bericht von `make contract-test`; hat es keine, nennt §7
      das als Lücke mit Träger.
- [ ] Systemfälle: Jeder Fall, den `slice-383` dem Connector als Integration zuordnet, liegt im Integrations-Quellsatz
      und nicht mehr im Quellsatz `durchstich`; §3 nennt je Fall Quelle, Ziel und die Zusicherungen, die er behält.
- [ ] Umgestellt: Die Einheit hat einen gültigen Stempel und eine eigene Compose-Datei mit Keycloak allein, Image per
      Digest; der Connector steht in der Liste der Spezifikation mit Zeile in der Historie.
- [ ] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/` (Integrations-Quellsatz, Compose-Datei der Einheit, Build-Datei) | neu, update | Fälle gegen Keycloak allein |
| `referenzanwendung/src/durchstich/` (Fälle des Connectors) | update, entfernt | Umzug ohne Doppelung |
| Konfiguration von a-check (`shapes`) | update | Allowlist der Projektkanten |
| `spec/specification.md` (Liste, Historie) | update | Eintrag des Connectors |
| `harness/README.md` §Sensors, `harness/sensors/` | update | Target der Einheit |
| `stempel/` | update | Stempel der Läufe |

- Kandidaten nach Namen beim Planen: `KeycloakDurchstichTest` und `BetreibergebundenesKeycloakZielTest`; was davon
  Integration und was E2E ist, sagt die Inventur. Fälle über Rolle, Entzug und Audit im ganzen Weg bleiben E2E.
- Die Realm-Konfiguration der Testinstanz übernimmt die Einheit aus `referenzanwendung/compose-keycloak.yaml`, ohne
  PostgreSQL.
- Mutationsproben je Systemfall wie in `slice-387`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-384` und `slice-383` liegen in `done/`; kein Slice, der
`open-iam-connector-keycloak` ändert, liegt in `in-progress/`. Läuft neben `slice-386` und `slice-387`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle passen nicht in einen Lauf; dann teilt der Planner
  Vertrags- und Systemfälle.
- `in-progress` → `open` (blockiert): Ein Fall braucht für seine Zusicherung die Persistenz oder den Core (etwa den
  Auftrag im Ergebnis-Audit); dann ist er E2E, und die Inventur wird berichtigt, bevor der Slice weitergeht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, das Aggregat endet mit Exit 0 und gültigen Stempeln, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Keycloak startet langsam; die Einheit dauert dann länger als ihr Anteil am Durchstich, und der Gewinn an der
  Slice-Closure entsteht nur über den Stempel.
- Das Testkit führt keine Vertragsfälle für den Connector-Port; dann prüft die Integration allein Systemfälle, und Fake
  und Connector sind nicht an dasselbe Verhalten gebunden.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 8×; Ausgang steht aus) — der Vergleich der Vertragsfälle
zählt eine solche Lücke dort; `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×); verkörpert und zu beachten:
`BEO-ALL/flackernder-fall-unter-last`.

Alle berührten Sub-Areas GF.
