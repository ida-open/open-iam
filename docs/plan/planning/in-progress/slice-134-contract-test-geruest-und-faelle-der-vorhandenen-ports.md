# Slice slice-134: `make contract-test`: Gerüst im Testkit und Fälle der vorhandenen Driven Ports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** `SPEC-078` · `SPEC-299` · `SPEC-081` · `SPEC-441` · `SPEC-500` · `SPEC-121`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-134`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Testkit `blf-testing` bietet je Port einen Einstieg, der die Fälle des Ports gegen einen Adapter ausführt
(`SPEC-299` Nr. 2 d)), und `make contract-test` fährt diese Fälle gegen Testdoubles der Driven Ports, die heute in
`blf-api` stehen: `UnitOfWork`, `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `RecordStore`,
`TenantRegistry`, `AuditLog`, `SecretProvider` und `Clock`. Das Target schreibt den Bericht nach `SPEC-081` (JUnit XML
und JSON, die Fixture-Kennung als `ruleId`), steht in `make gates` und mit seiner Zeile in `harness/README.md` §Sensors.
Alle weiteren Ports bringen ihre Fälle mit ihrem Slice in dieses Gerüst.

Bestand bei der Planung: `blf-testing` hat nur eine Build-Datei, ein Target `contract-test` gibt es nicht, und von den
neunundzwanzig Driven Ports der geschlossenen Liste (`SPEC-279` Nr. 1) stehen heute zwölf als Deklaration in `blf-api`
bzw. `open-iam-api`. Das Gate läuft deshalb allein über die registrierten Ports und ist am Bestand grün; die
Vollständigkeit gegen die geschlossene Liste prüft `slice-147`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Ports, die noch nicht deklariert sind — jede Familie bringt Deklaration und Fälle in einem Slice (`slice-135` bis
  `slice-143`).
- `TGT-CT` für `ProvisioningTarget` und `POL-CT` für `PolicyPort` — ihre Verträge werden mit der Angleichung der Ports
  gelesen, `slice-141` bzw. `slice-137`.
- Prüfung gegen die geschlossene Liste (Exit `2` für einen Port ohne Fall, `SPEC-299` Nr. 1 b)) und Beispiel-Adapter
  `OWN-ADAPTER-01` bis `-05` — `slice-147`; vorher wäre das Target rot, solange ein Port der Liste fehlt.
- Adapter und Testumgebung (PostgreSQL) — `wave-003-persistenz`; hier allein Testdoubles
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): Tests mit Testumgebung laufen
  außerhalb von `make gates`).
- `make api-compatibility-check` und ABI-Vergleich — `wave-008-release`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein Einstieg je Port in `blf-testing` führt die Fälle gegen den übergebenen Adapter samt Mitteln für
      `initialState` und Lesen des Zustands und Fehlerinjektion (`SPEC-299` Nr. 2 d)); `make contract-test` schreibt
      Bericht nach `SPEC-081`, endet mit Exit 0, 1 oder 2 nach `SPEC-121` Nr. 4 und steht in `make gates` samt Zeile in
      `harness/README.md` §Sensors.
- [ ] Die Fälle `PERS-CT` (`SPEC-441` Nr. 9) der vorhandenen Persistenz-Ports samt `ISO-01` bis `ISO-07`, `SPV-CT-01`
      bis `-03` und `CLK-CT-01` laufen grün gegen ein vertragskonformes Testdouble und rot gegen eines mit eingespielter
      Verletzung, je Fall unter Mutation.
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
| `blf/testing/blf-testing` (Hauptquelle) | neu | Einstieg je Port, Berichtsform, Fehlerinjektion; öffentliche API des Testkits |
| `blf/testing/blf-testing` (Tests) | neu | Testdoubles der vorhandenen Ports, vertragskonform und verletzend; Fälle nach `SPEC-441` Nr. 9, `SPEC-500` |
| `repo.mk`, `harness/README.md` | update | Target `contract-test` in `make gates`; Zeile §Sensors im selben Commit (`AGENTS.md` §4) |
| `stempel/` | update | Stempel der Prüfeinheit schreibt allein der Lauf (`AGENTS.md` §3.8, [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) |

- Messung vor dem Code (Gate über vorhandenen Code): welche Ports der geschlossenen Liste heute deklariert sind und
  welche Fälle `SPEC-441` Nr. 9 je Port nennt; das Ergebnis steht im Plan, bevor ein Fall entsteht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-052` und `slice-055` liegen in `done/` (die Fälle bauen auf den Signaturen
von `RecordStore`, `TenantRegistry` und `AuditEventDraft`), und kein Slice, der `blf-testing` oder `repo.mk` ändert,
liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Fehlerinjektion (`SPEC-087`) verlangt Mittel jenseits der
  beiden Liefer-Punkte; sie wandert in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-078`, `SPEC-299` Nr. 2 oder `SPEC-441` Nr. 9 wird geändert, oder
  `slice-052`/`slice-055` ändern die Signaturen erneut.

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

- Ein Double, das den Vertrag nachbaut, liest ihn falsch, und die Fälle belegen dann nur das Double (Eine Sicherung hält
  im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`)) — **Ausgang:** bei Closure.
- Der Ort der Testdoubles (Test-Quelle von `blf-testing` nach `SPEC-299` Nr. 5 oder öffentliche API) ist nicht
  festgelegt; der Architect entscheidet vor dem Code — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtgate-ohne-stufe` (1×, offen): Stufe nach `SPEC-054` ist
jeder Gate-Lauf ohne Testumgebung, steht in §3 beim Target; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (1×,
offen): Bestand ist grün, weil das Gate allein registrierte Ports führt, Entscheidung in §1;
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (6×, verkörpert): Jeder Fall nennt seine Mittel für `initialState`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
