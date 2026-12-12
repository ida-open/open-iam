# Slice slice-407: Zustandsfälle der Rollen- und Vormerkungsquelle im Katalog

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 (Tabelle der Modulverträge) · `SPEC-388` Nr. 1 e) (1) und (2) als
Orakel, unverändert.

**Verantwortlich:** —

**Autor:** Claude (Architect, aus dem Lerneintrag der Closure von `slice-394`). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Katalog des Testkits hält die Zustandsfilter der Modulverträge `EffectiveRoleSource` und
`PlannedRelationSource`. Heute legen ihre Fälle nach `SPEC-304` Nr. 1 allein `ISO-01` an, nur mit geplanten Sätzen ohne
Ende; eine eigene Umsetzung ohne Zustandsfilter besteht den Katalog. Danach führt die Tabelle der Modulverträge je
Vertrag einen eigenen Fall nach dem Muster von `CVP-CT-01`, und eine Umsetzung, die beendete Zuweisungen, das Ende
des Intervalls oder nicht vorgemerkte Zugriffe übergeht, färbt ihn rot.

Entscheidung des Architects: Der Katalog wächst. Er ist nach `SPEC-299` der Nachweis, mit dem eine eigene Umsetzung
ihre Konformität zeigt; eine Zusage aus `SPEC-388` Nr. 1 e), die er nicht prüft, ist dort keine. Die beiden Fälle in
`AccessSourcesContractTest` von `open-iam-access` halten allein die ausgelieferte Umsetzung. Ort ist `SPEC-304` Nr. 1,
weil die Tabelle der Modulverträge mit `CVP-CT-01` schon einen Fall außerhalb der Isolation führt. Die Präzisierung
landet mit dem Code, weil sie die Fixture-Schnittstellen des Testkits ändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Zustandsfälle für `ResponsibilitySource` — ihre Zusage (Ruhen nach `SPEC-388` Nr. 1 e) (3)) prüft `ISO-01`
  schon mit Ruhemarken; der Lerneintrag nennt allein die beiden anderen Quellen.
- Keine Änderung an `SPEC-388` — die Zusage steht dort vollständig; es fehlt allein ihr Fall.
- Kein Umbau der ausgelieferten Quellen in `open-iam-access` — sie halten die Filter schon; der Slice bindet sie
  zusätzlich an die neuen Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `SPEC-304` Nr. 1 führt in der Tabelle der Modulverträge je einen Zustandsfall für `EffectiveRoleSource` und
      `PlannedRelationSource` mit Aufbau, Orakel nach `SPEC-388` Nr. 1 e) (1) bzw. (2) und Gegenprobe.
- [ ] Die Fälle laufen im Katalog von `blf-testing` gegen das gebundene Double und gegen die Quellen von
      `open-iam-access` in `make test` und `make contract-test`; je Gegenprobe ein eingespielter Defekt mit Sollmenge,
      der den Fall rot färbt.
- [ ] `make gates` grün.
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
| `spec/specification.md` | update | `SPEC-304` Nr. 1: zwei Zeilen der Tabelle der Modulverträge, Satz zu den eigenen Fällen neben `CVP-CT-01` |
| `EffectiveRoleSourceContract.kt`, `PlannedRelationSourceContract.kt` (Hauptquellen von `blf-testing`) | update | Fixture-Schnittstellen `RoleAssignments` und `PlannedAccess` stellen beendete Zuweisungen und Vormerkungen mit Zustand und Ende her; je ein Fall neben `ISO-01` |
| `MemoryAccessSources.kt`, `PolicyDefect` (Test-Fixtures), Verletzungsfälle | update | Das Double hält die Zustände; je Gegenprobe ein Defekt mit Sollmenge |
| `AccessSourcesContractTest` in `open-iam-access` | update | Fixture hält die neuen Schnittstellen; die beiden Filterfälle gehen in den Katalog über oder bleiben mit Begründung |
| `stempel/` | update | Stempel der Test-Tasks |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-testing` oder `open-iam-access` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Erweiterung der Fixture-Schnittstellen bricht den ABI-Vergleich des
  Testkits so, dass eine Entscheidung über die Kompatibilität nötig ist; dann trägt sie der Architect.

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

- `RoleAssignments` und `PlannedAccess` sind öffentliche Schnittstellen des Testkits; eine neue Funktion ohne
  Voreinstellung bricht jede eigene Umsetzung der Fixture. Der Plan in §3 nennt vor dem Code, ob sie eine
  Voreinstellung bekommt oder als neue Schnittstelle neben die alte tritt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** gesichtet im Register `BEO-ALL` am 2026-12-12.

- `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (offen): Die neuen Fälle laufen gegen das gebundene Double und die
  ausgelieferten Quellen; ein eigener Fake entsteht nicht.

Alle berührten Sub-Areas GF.
