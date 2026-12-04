# Slice slice-163: Isolationsfälle `ISO-*` der Policy-Ports und Verletzung nur bei Ausfall der Sicht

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
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 · `SPEC-388` Nr. 1 · `SPEC-382` Nr. 8 · `SPEC-500`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-163

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Isolationsfälle `ISO-*` aus `SPEC-304` Nr. 1 laufen im Gerüst von `slice-134` je Port der Policy —
`PolicyPort`, `PolicyDataSource`, `SystemRoleProvider` und `CursorKeyProvider` — in zwei Mandanten A und B, grün gegen
ein vertragskonformes Testdouble und rot gegen eines, das Mandanten vermischt. Dazu gehört die Schärfung der Verletzung
`endsUnavailable` im Double von [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md): Sie lässt
bisher jede `RuntimeException` des Adapters als „nicht auswertbar“ gelten.

**Herkunft:** [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md), §3 „Benannt statt gebaut“
(`ISO-*`) und Verifikation V-4. Weder `slice-142` noch `slice-143` noch `slice-147` führen einen dieser Fälle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Isolationsfälle der Persistenz-Ports (`ISO-01` bis `ISO-07` dort) — `slice-134` bis `slice-143`; die der Driving
  Adapter (`ISO-08`, `ISO-09`) — `slice-152`; hier stehen allein die Ports der Policy.
- Der Persistenzadapter von `PolicyDataSource` und die ausgelieferte Policy — `wave-003-persistenz` bzw. `slice-073`;
  die Fälle laufen gegen Doubles.
- Ein Fall, dessen Orakel `SPEC-304` für einen dieser Ports nicht ableiten lässt — er steht als Lücke beim Architect,
  nicht als erfundener Fall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Port der Policy sind die anwendbaren Fälle `ISO-*` benannt (welche, mit Begründung gegen `SPEC-304` Nr. 1 und
      `SPEC-388` Nr. 1) und laufen grün gegen ein vertragskonformes Double und rot gegen eines mit Verletzung; die Fälle
      stehen in der Soll-Liste von `ContractGateTest`.
- [ ] `endsUnavailable` im Double fasst allein die Ausnahme, die `SPEC-382` Nr. 1 b) als „nicht auswertbar“ nennt; eine
      andere Ausnahme des Adapters endet nicht als bestandener Fall.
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
| `blf-testing` (`main`) | update | Fälle `ISO-*` je Port; Aufbau mit zwei Mandanten und gleichen Kennungen |
| `blf-testing` (`PolicyDefect`, Doubles) | update | Verletzung je Fall, die Mandanten vermischt; `endsUnavailable` enger |
| `blf-testing` (`ContractGateTest`) | update | Soll-Liste führt die Kennungen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [`slice-137`](../done/slice-137-policy-ports-und-systemrollen.md) liegt in
`done/`, und kein Slice in `in-progress/` ändert `PolicyDefect` oder die Doubles der Policy.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Orakel eines `ISO-*` für `SystemRoleProvider` oder
  `CursorKeyProvider` ist offen; der Slice schneidet diese Ports ab und führt sie in einem Folge-Slice mit der
  Festlegung.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-304` Nr. 1 ändert Aufbau oder Orakel der Fälle.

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

- `SPEC-304` Nr. 1 nennt die Policy-Ports in der Liste, die Fälle sind aber für Datensätze geschrieben; für einen Port
  ohne Datensatz (`CursorKeyProvider`) ist die Anwendung offen — **Ausgang:** bei Closure.
- Eine Verletzung des Doubles ist nach Lesung äquivalent zu einer anderen (`BEO-ALL/fitness-mutation-wirkungslos`) —
  **Ausgang:** bei Closure.
- Der Katalog der Verletzungen wächst über die Liste hinaus, die `slice-137` führt, und `PolicyDefect` wird zur
  gemeinsamen Stelle zweier Läufe — **Ausgang:** bei Closure.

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
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/abschliessende-liste-unvollstaendig` (offen): die Menge der Ports ist die Liste aus
`SPEC-304` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
