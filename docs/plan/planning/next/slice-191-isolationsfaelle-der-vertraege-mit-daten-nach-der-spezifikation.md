# Slice slice-191: Isolationsfälle `ISO-*` der Verträge mit Daten nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 · `SPEC-388` Nr. 1

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-191

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die sechs Verträge mit Daten aus `SPEC-388` Nr. 1, die im Code nicht stehen — `RightsChangeGuard`,
`PolicyModelCompiler`, `CalculatedValuePreview`, `EffectiveRoleSource`, `PlannedRelationSource` und
`ResponsibilitySource` —, sind in `blf-api` bzw. den Port-Modulen der Spezifikation deklariert, haben je ein Testdouble,
und die Isolationsfälle `ISO-*` aus `SPEC-304` Nr. 1 laufen im Gerüst von `slice-134` je Vertrag in zwei Mandanten A und
B, grün gegen ein vertragskonformes Double und rot gegen eines, das Mandanten vermischt.

**Herkunft:** [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md),
§3 „Benannt statt gebaut“, Review F-2 (a) und Verifikation V-3. `SPEC-304` Nr. 1 verlangt die Fälle für „die Verträge
nach `SPEC-388` Nr. 1“; `slice-163` führt allein die Ports der Policy (`PolicyPort`, `PolicyDataSource`,
`SystemRoleProvider`, `CursorKeyProvider`). Geprüft vor dem Schnitt: `slice-073` (ausgelieferte Policy) nennt keinen der
sechs und schließt die Vertragsfälle des Policy-Ports ausdrücklich aus; kein anderer Slice in `open/`, `next/` und
`in-progress/` nennt einen von ihnen.

Welche `ISO-*` je Vertrag anwendbar sind, bestimmt der Slice gegen `SPEC-304` Nr. 1 und `SPEC-388` Nr. 1 wie `slice-163`
es für die vier Ports getan hat: Der Fall gilt, wo der Vertrag Datensätze liest oder ändert; wo die Tabelle nichts
ableiten lässt, steht eine Lücke beim Architect, kein erfundener Fall.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Verträge in `blf-policy`, `blf-engine` und `open-iam-access` — `wave-004-kern` und `wave-005-iam`;
  hier stehen Deklaration, Double und Fälle.
- Die vier Ports der Policy —
  [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md).
- `PolicyQueryPort` — steht weder in der Liste von `SPEC-304` Nr. 1 noch in der Tabelle von `SPEC-388` Nr. 1; ob die
  Isolationsfälle ihn aufnehmen, entscheidet der Architect zu Nr. 11 von `slice-182`, dort steht auch der Träger.
- Eine Signatur, die `SPEC-388` Nr. 1 offen lässt — sie steht als Lücke beim Architect; der Slice erfindet keine.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die sechs Verträge sind mit den Operationen deklariert, die `SPEC-388` Nr. 1 nennt (`open`/`check` des
      `RightsChangeGuard`, Prüfung und Prüffälle des `PolicyModelCompiler`, Vorschau, wirksame Rollen, vorgemerkte
      Beziehungen, Verantwortliche); jede Operation trägt `tenantId`.
- [ ] Je Vertrag sind die anwendbaren Fälle `ISO-*` benannt (mit Begründung gegen `SPEC-304` Nr. 1) und laufen grün
  gegen ein vertragskonformes Double und rot gegen eines mit Verletzung; sie stehen in der Soll-Liste von
  `ContractGateTest`.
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
| `blf/ports/blf-api/src/main` (neu je Vertrag) | neu | Deklaration der sechs Verträge nach `SPEC-388` Nr. 1; Modul je Vertrag nach der Spalte „Umsetzung“ |
| `blf/testing/blf-testing/src/main` (neu je Vertrag) | neu | Kontrakt mit den Fällen `ISO-*` je Vertrag, im Gerüst von `slice-134` |
| `blf/testing/blf-testing/src/test` (`memory/`, `*Defect`, `*ViolationTest`, `ContractGateTest`) | update | Doubles, Verletzungen je Fall, Soll-Liste |
| `harness/README.md` | update | Bindung der Zeile `make contract-test` (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen, sobald die Operationen feststehen: Welche Verträge im Testkit der IAM-Ports
(`open-iam-testing`) statt in `blf-testing` liegen, sagt die Spalte „Umsetzung“ (`open-iam-access`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) liegt in
`done/`, `slice-170` (Objekt-Ports) liegt in `done/`, und kein Slice in `in-progress/` ändert `PolicyDefect` oder die
Doubles der Policy. Der Slice geht `slice-147` (Signaturstand) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die sechs Verträge teilen sich nach Modul (`blf-policy`,
  `blf-engine`, `open-iam-access`) in zwei bis drei Slices.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-388` Nr. 1 ändert die Tabelle der Verträge oder `SPEC-304`
  Nr. 1 den Aufbau der Fälle.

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

- `SPEC-388` Nr. 1 nennt Inhalt, aber keine Signatur der sechs Verträge; die Deklaration wird zur Lesart —
  **Ausgang:** bei Closure.
- Ein `ISO-*` ist für einen Vertrag ohne Datensatz (`CalculatedValuePreview` schreibt nicht) nur als Lesart anwendbar —
  **Ausgang:** bei Closure.
- Eine Verletzung des Doubles ist nach Lesung äquivalent zu einer anderen (`BEO-ALL/fitness-mutation-wirkungslos`) —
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ lesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
