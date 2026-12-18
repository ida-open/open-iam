# Slice slice-531: Stand und Code fremder Ausnahmen an den Fangstellen außerhalb des Ladens

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Berührte Spec-Stellen:** `SPEC-041` i) · `SPEC-442` Nr. 1 · `SPEC-382` Nr. 1 b) · `SPEC-386` Nr. 5.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-531`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** An jeder Stelle, die eine `RejectedRulePackageLoad` oder `RejectedModelLoad` fängt und daraus ein
Audit-Ereignis eines Ladevorgangs mit Stand und Code macht, vergibt allein die eigene Prüfung beim Laden Stand und Code.
Eine solche Ausnahme aus einem anderen Vertrag im selben Block erhält den Ausgang, den die Spec-Stelle der Fangstelle
nennt, ohne Stand. Die Stellen sind:

- `RulePackageCatalog.Rejection.unless` (`blf-catalog`): Im Block liegen neben der Prüfung beim Laden
  `RecordStore`, `AuditWriter` und `TenantAllowlist.ordered`.
- `ObjectTransactions.executePrepared` (`blf-engine`, `SPEC-442` Nr. 1).
- `RecalculationRunner.expireFailure` und `processJob` (`blf-engine`).
- `RuleActivationWork.verifiedStand` (`blf-engine`).
- `ObjectComponent.checkActiveModel` (`blf-engine`, `SPEC-386` Nr. 5).
- `ObjectProcessRelationCommands.checkActiveModel` (`blf-engine`), mit dem Merge von `main` in slice-376 hinzugekommen.
  Es gilt dasselbe Fangmuster wie bei `ObjectComponent`.
- `DefaultAuthorizationStep` (`blf-security`, `SPEC-382` Nr. 1 b)): `policyAttempt` reicht eine `RejectedModelLoad`
  auch aus `policyData.view` durch, und der Fang um `policy.decide` macht daraus ein Ereignis mit Stand.

Herkunft: slice-376 §6, „Rest der Klasse aus der Nachschau N-3“, Klasse „Code einer fremden Ausnahme übernommen“
(Code-Review F-1, Nachschau N-3, Nachverifikation NV-3 von slice-376). Im Bestand erzeugt kein Adapter die beiden
Typen. Die Stellen halten also heute, aber kein Fall wird rot, wenn ein Vertrag im Block sie wirft.

**Zustandsraum:** Je Stelle die Quelle der gefangenen Ausnahme mit zwei Ständen, eigene Prüfung beim Laden der Stelle
oder anderer Vertrag im Block. Dazu je Quelle die Typen `RejectedRulePackageLoad`, `RejectedModelLoad`,
`BlfException` mit einem Code der Prüfung beim Laden (`RULE_PACKAGE_INTEGRITY_FAILED`) und `IllegalArgumentException`.
Die eigene Prüfung ist die Kontrolle (Stand, Code, Ereignis wie heute). Die Zellen des anderen Vertrags erwarten kein
Ereignis eines Ladevorgangs, keinen Stand und den Ausgang nach der Spec-Stelle der Fangstelle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Ladestellen `checkedLoad`, `activeModel`, `PackageApprovals.keys`, `TenantModelPolicy.attempt`,
  `ModelRightsChangeGuard.open` und `ProcessKernel.step`: Sie hat slice-376 geschlossen, mit Fall und Mutation.
- `ProcessKernel` wertet einen Code aus `stepSource` weiter nach dem Code aus (`OWN_ADVANTAGE_REJECTED` eines
  Befehls): Das trägt
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) (Nachschau N-2 von
  slice-376).
- Kein neuer Fehlercode und kein neuer Typ in `blf-api`: Die Stellen unterscheiden die Quelle über interne Typen oder
  über die Lage des Fangs, wie slice-376 mit `LoadCheckFailed` und `stepSource`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Matrix: §3 trägt vor dem ersten Fall je Stelle die Zellen des Zustandsraums aus §1 mit Erwartung und
      Spec-Stelle, dazu die Satztabelle der zitierten Spec-Stellen. Jeder Satz hat einen Ausgang: Zelle mit Fall, Probe
      mit Träger oder Ausnahme mit Grund. Nennt die Spec-Stelle einer Fangstelle den Ausgang einer fremden Ausnahme
      nicht, entscheidet der Architect vor dem Code, mit Zeile in der Historie.
- [ ] Stellen: Je Stelle aus §1 ein Fall zu
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit). Ein Vertrag im
      Block wirft die Typen der Matrix, und der Fall zeigt den Ausgang nach Spec ohne Stand und ohne Ereignis eines
      Ladevorgangs. Die eigene Prüfung bleibt mit Stand und Ereignis die Kontrolle. Der Code folgt.
- [ ] Mutation: Je Stelle eine Mutation, die der fremden Ausnahme wieder Stand oder Code gibt, in einer Wegwerfkopie
      (`AGENTS.md` §6). Jede ist rot und steht mit Commit in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt seine Kennungen als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). E2E nach `SPEC-542` Anm. 10 Nr. 6 b),
      wenn der Diff einen Auslöser nach Nr. 7 ändert.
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
| `blf/core/blf-catalog/src/main/` (`RulePackageCatalog`, `Rejection.unless`) | update | Stand allein aus der Prüfung beim Laden der Aktivierung |
| `blf/core/blf-engine/src/main/` (`ObjectTransactions`, `RecalculationRunner`, `RuleActivationWork`, `ObjectComponent`, `ObjectProcessRelationCommands`) | update | Stand und Code allein aus der eigenen Prüfung |
| `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep`) | update | `RejectedModelLoad` aus `policyData.view` ist ein Ausfall ohne Stand (`SPEC-382` Nr. 1 b)) |
| `blf/core/blf-catalog/src/test/`, `blf/core/blf-engine/src/test/`, `blf/core/blf-security/src/test/` | update | Fälle je Zelle der Matrix, nach dem Negative der Anforderung zu Regelpaketen und Punkt n) der Anforderung zum Audit (Bezug im Kopf) |
| `spec/specification.md` | update, nur nach Entscheidung des Architects | Ausgang einer fremden Ausnahme, wo die Stelle ihn nicht nennt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |
| `stempel/` | update | Stempel, die `make gates` und `make integration-test` schreiben (`AGENTS.md` §3.8) |

- Der Implementer liest vor der Matrix je Stelle, welche Verträge im Block liegen, und hält die Menge gegen den
  Bestand (`grep` über `catch (failure: Rejected`), wie die Tabelle zu Review F-1 in slice-376 §3.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-376 liegt in `done/`, und
[slice-454](../done/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md), der `RecalculationRunner` ändert,
liegt nicht in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Architect muss für mehr als zwei Stellen den Ausgang
  einer fremden Ausnahme erst festlegen. Dann teilt der Planner nach Modul (`blf-catalog`, `blf-engine`,
  `blf-security`).
- `in-progress` → `open` (blockiert): Ein anderer Slice in `in-progress/` ändert eine der Dateien aus §3; dieser Slice
  wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall braucht an manchen Stellen einen Vertrag im Block, der eine Ladeabweisung wirft. Gibt das Testdouble des
  Moduls diese Stelle nicht her, wächst der Prüfaufbau. **Ausgang:** offen bis zur Closure.
- `RecalculationRunner.expireFailure` unterscheidet `RULE_SNAPSHOT_UNAVAILABLE` und `POLICY_*` nach dem Code einer
  `BlfException`, gleich aus welchem Vertrag. Ob das zur Klasse gehört, entscheidet die Matrix. **Ausgang:** offen bis
  zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-catalog`,
`blf-engine` und `blf-security`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-17 durchgegangen. Treffer:
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (offen, 2×), dieselbe Klasse an anderen Stellen;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert): Die Matrix aller Stellen steht vor dem ersten Fall.

Alle berührten Sub-Areas GF.
