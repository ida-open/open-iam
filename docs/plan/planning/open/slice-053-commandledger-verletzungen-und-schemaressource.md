# Slice slice-053: CommandLedger, RecordViolation und Schemaressource der Identität

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Scope);
[ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md).

**Berührte Spec-Stellen:** `SPEC-443` · `SPEC-446` ·
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation)

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Persistenzweg des Durchstichs hält drei Zusagen, die er auslässt: Anlage, Änderung, das Zurückschreiben
der Neuberechnung und die Prozessbefehle laufen über `CommandLedger` als versionierte Commands (`SPEC-443`,
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation)); der Adapter wirft bei einer Verletzung
`RecordViolation` (`SPEC-446` Nr. 3 g)); die vier Tabellen der IAM-Module im Schema der Referenzanwendung kommen als
Schemaressourcen aus ihren Modulen (`SPEC-446` Nr. 2). Der Slice gehört zum Umfang von `wave-003-persistenz`; die
Roadmap führt ihn dort. Er berührt mehr als zwei Schichten, weil jede Zusage an allen ihren Aufrufern zugleich gilt; je
Zusage bleibt er bei höchstens zwei (Ledger: Kern und Aufrufer; `RecordViolation`: Adapter; Schemaressourcen: Module
und Komposition), und die Rückführung in §4 spaltet eine blockierte Zusage ab.

Löst [CO-004](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) mit seinen Teilen 1 bis 3 auf.
Befunde: `slice-039` §7, Liste Nr. 1, und Review F-13; Review von `slice-040` F-8, Verifikation V-1, Nachschau N-2;
`slice-041` §3 Nr. 10; `slice-042` §3 zu `SPEC-401` Nr. 3; Review der Carveouts F-3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Übrige Punkte aus „benannt statt gebaut“ von `slice-039` (Rechtezähler, Relationen, Eindeutigkeit, Ableitung der
  Schemadatei, Migrationsschritt) — übriger Umfang von `wave-003-persistenz`.
- Neuberechnung über das Zurückschreiben hinaus — `wave-004-kern`.
- Der Adapter der Ports `CounterStore`, `CommandStore` und `AuditChainStore` und die Textform von `Tenant.locks` —
  Träger: Zeile `wave-003-persistenz` der Roadmap, Trigger: Start des Slice des Persistenz-Adapters; dieser
  Slice baut das Ledger, nicht den Adapter von `CommandStore`.
- Bestätigung von [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
  [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) — ein anderer Vorgang (Architect); dieser
  Slice erprobt ihre Fassung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `blf-api` deklariert `CommandLedger`. Anlage, Änderung, Zurückschreiben (`RecalculateObject.v1`) und die
      Prozessbefehle `ASSIGN_ROLE` und `END_ASSIGNMENT` laufen über `CommandLedger`.
      Eine Wiederholung mit gleicher Kennung wirkt nicht zweimal, eine mit
      abweichendem Inhalt wird abgewiesen (`SPEC-443`); je Fall rot unter Mutation.
- [ ] `insert` gegen einen bereits belegten Primärschlüssel liefert `RecordViolation(primary_key)`. Das gilt
      für einen früher festgeschriebenen Datensatz und einen früheren `insert` derselben Transaktion.
      Bei belegtem Schlüssel liefert `insertIfAbsent` regulär `false`. Zwei konkurrierende Neuanlagen folgen
      der Konfliktregel in `SPEC-446` Nr. 3 g). Die übrigen Constraint-Verletzungen liefern `RecordViolation`
      mit der dort vorgesehenen Benennung. `PERS-CT-09` ist grün.
- [ ] `iam_identity_lifecycle`, `iam_target_pair`, `iam_provisioning_order` und `iam_role_assignment` stehen in den
      Schemaressourcen von `open-iam-identity`, `open-iam-provisioning` und `open-iam-access`, nicht mehr in
      `referenzanwendung/src/main/resources/schema/durchstich.sql`; `make durchstich`, `make durchstich-keycloak` und
      `make durchstich-ganzer-weg` grün.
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
| `blf-api` und `blf-security` (`CommandLedger`), `blf-engine` (`ObjectComponent`), `blf-process`, `open-iam-access` (`AssignmentGate`) | neu / update | Commands über das Ledger |
| `blf-persistence-postgresql` (`PostgresRecordStore`, `PostgresUnitOfWork`) | update | Aufruferfehler bei bereits belegtem Primärschlüssel und Namen der übrigen Constraints am Speicher abbilden. Die Konfliktklassifikation der Transaktion hält den konkurrierenden Schlüsselpfad. |
| `open-iam-identity`, `open-iam-provisioning`, `open-iam-access`, Schema der Referenzanwendung | update | Schemaressourcen der Module |
| Tests | neu / update | je Zusage ein Fall |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-003-persistenz` ist eröffnet und führt diesen Slice in ihrer Slice-Liste;
damit liegt `wave-002-ports` mit dem Signaturstand von `blf-api` einschließlich `CommandStore` und
`RecordViolation` in `done/`. Die produktive Schemaableitung aus `slice-251` und der PostgreSQL-`CommandStore`
aus `slice-256` liegen auf `main`. Dieser Slice deklariert `CommandLedger` in `blf-api`, implementiert ihn in
`blf-security` und bindet ihn an die im Ziel genannten Aufrufer an. Die Portänderung liefert den neuen
Signaturstand und die Nachweise der betroffenen Aufrufer.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine der drei Zusagen verlangt eine weitere Port-Deklaration
  neben `CommandLedger` oder die Ableitung der Schemadatei (`SPEC-256`) liegt beim Start noch nicht vor.
  Dann geht die Zusage in einen eigenen Slice. Die übrigen bleiben lieferbar, weil
  [CO-004](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) je Teil auflöst.
- `in-progress` → `open` (blockiert — Carveout?): Eine der drei ADRs wird anders angenommen, als dieser Slice sie
  erprobt.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
