# Slice slice-387: PostgreSQL-Persistenz auf die Integrationsstufe umstellen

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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), Nr. 6, §Übergang Schritt 5) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` (Liste der umgestellten Adapter) · `SPEC-256` ·
`SPEC-540`.

**Verantwortlich:** Claude (Zweig `slice-387`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `blf-persistence-postgresql` ist umgestellt: Die Vertragsfälle des Testkits für seine Ports und die
Systemfälle, die `slice-383` ihm als Integration zuordnet (Sperren, Konkurrenz, Abbruch, Schema, Fehlerantworten),
laufen in seinem Integrations-Quellsatz gegen PostgreSQL ohne Komposition, mit gültigem Stempel und der Menge der
Vertragsfälle des Fake-Laufs; der Adapter steht in der Liste der Spezifikation, und seine JDBC-Klassen trägt ab hier die
Integrationseinheit ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Unit-Fälle der Persistenz gegen Fakes und keine Untergrenze — `slice-338` bis `slice-340` und `slice-347` bis
  `slice-350` (`wave-011-testabdeckung`).
- Kein E2E-Fall — was über die Komposition läuft, bleibt im Durchstich bis `slice-389`.
- Keine Änderung am Hauptcode des Adapters — ein Befund gegen den Vertrag bekommt einen Träger in `open/`, der Fall
  prüft die Zusage.
- Keine zweite Datenbank und kein zweiter Dialekt — gebaut ist PostgreSQL
  ([ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Vertragsfälle: Jeder Port der Persistenz mit Vertragsfällen im Testkit fährt sie im Integrations-Quellsatz gegen
      PostgreSQL; die Menge je Port ist gleich der des Fake-Laufs im Bericht von `make contract-test`, und das Aggregat
      endet mit Exit 0.
- [ ] Systemfälle: Jede Klasse, die `slice-383` der Persistenz als Integration zuordnet, liegt im Integrations-Quellsatz
      und nicht mehr im Quellsatz `durchstich`; §3 nennt je Fall Quelle, Ziel und die Zusicherungen, die er behält.
- [ ] Umgestellt: Die Einheit hat einen gültigen Stempel, liest das DDL aus `slice-386`, der Adapter steht in der Liste
      der Spezifikation mit Zeile in der Historie, und §7 nennt die JDBC-Klassen, die
      [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und Nr. 8 ausnimmt, mit der
      Integrationseinheit als Träger.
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
| `blf/adapters/driven/blf-persistence-postgresql/` (Integrations-Quellsatz, Compose-Datei der Einheit, Build-Datei) | neu, update | Vertrags- und Systemfälle gegen PostgreSQL |
| `referenzanwendung/src/durchstich/` (Fälle der Persistenz) | update, entfernt | Umzug ohne Doppelung |
| Konfiguration von a-check (`shapes`) | update | Allowlist der Projektkanten der Persistenz |
| `spec/specification.md` (Liste, Historie) | update | Eintrag der Persistenz |
| `harness/README.md` §Sensors, `harness/sensors/` | update | Target der Einheit |
| `stempel/` | update | Stempel der Läufe |

- Ports mit Vertragsfällen im Testkit nach Namen beim Planen (`blf-testing`): `ObjectStoreContract`,
  `RecordStoreContract`, `RelationStoreContract`, `CommandStoreContract`, `OutboxStoreContract`, `CounterStoreContract`,
  `RecalculationStoreContract`, `PolicyDataSourceContract`, `PseudonymVaultContract`, `PseudonymKeyContract`,
  `AuditChainStoreContract`, `TenantRegistryContract`, `UnitOfWorkContract`. Welche davon der Adapter umsetzt, sagt der
  Lauf am Start aus dem Code; die Liste ist der Ausgang, nicht die Grenze.
- Die Systemfälle übernimmt der Lauf aus der Zuordnungstabelle von `slice-383`.
- Mutationsproben je Systemfall: eine Mutation, die den Durchstich-Fall rot machte, wird im Integrationsfall rot.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-386` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` an
`blf-persistence-postgresql` und keiner aus `wave-004-kern` an demselben Modul liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vertrags- und Systemfälle passen nicht in einen Lauf; dann
  teilt der Planner in einen Slice der Vertragsfälle und einen der Systemfälle, und erst der zweite trägt den Eintrag in
  die Liste.
- `in-progress` → `open` (blockiert): Die Menge der Vertragsfälle weicht vom Fake-Lauf ab, weil ein Port im Adapter
  anders umgesetzt ist als im Fake; dann bekommt die Abweichung einen Träger, bevor der Adapter als umgestellt gilt.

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

- Ein Systemfall braucht Worker oder Prozess des Core (Neuberechnung unter Sperre); Nr. 1 b) schließt den Core aus, der
  Fall gehört dann in die E2E, und seine Zusicherung über den Adapter fehlt in der Integration.
- Die Einheit wird lang, weil sie je Testklasse ein Schema anlegt; dann trifft der Trigger der ADR „Aggregat länger als
  alle E2E-Targets“.
- Ein Fall flackert unter der Last mehrerer paralleler Einheiten.
- Rückführung „zu groß“ eingetreten (2026-12-11, vor dem Code): Die Klassen brauchen Grundschema, `Referenzschema`
  und mindestens fünf Migrations-DDL als Fixtures. Beim Neustart umfasst dieser Slice die Vertragsfälle auf
  Grundschema und `Referenzschema` aus
  [slice-386](../in-progress/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md); die Systemfälle mit den
  Migrations-DDL schneidet der Planner dann als eigenen Slice, der den Eintrag in die Liste trägt.
- Aus [slice-386](../in-progress/slice-386-ddl-der-postgresql-persistenz-als-fixture-pruefen.md): Kein Lauf hält den
  Snapshot (`DdlFixtureQuellen`, Modulkopien) gegen den Core; weicht er ab, prüft die Integration gegen einen alten
  Stand. Der Neustart entscheidet, ob ein Fall den Snapshot gegen die Ableitung des Core hält.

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
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 8×; Ausgang steht aus, nicht Gegenstand dieses Slice) —
der Vergleich der Vertragsfälle zählt eine solche Lücke dort; `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen,
1×) — zweiter Liefer-Punkt; verkörpert und zu beachten: `BEO-ALL/flackernder-fall-unter-last`.

Alle berührten Sub-Areas GF.
