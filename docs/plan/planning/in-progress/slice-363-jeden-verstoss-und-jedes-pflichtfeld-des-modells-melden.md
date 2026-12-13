# Slice slice-363: Jeden Verstoß und jedes Pflichtfeld des Modells melden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) · `SPEC-384` Nr. 1 und Nr. 4 (Struktur).

**Verantwortlich:** Claude (Zweig `slice-363`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Bericht von `PolicyModelCompiler.checkCandidate` nennt je Verstoß Code, Regel und Feldpfad, wie
`SPEC-387` Nr. 9 b) es sagt, nicht nur den ersten; und die Leser in `blf-policy` lesen jedes Feld, das `SPEC-384` Nr. 1
und Nr. 4 ohne `?` führen, als Pflicht: `testCases`; `identities`, `principals`, `objects`, `relations`, `roles` und
`records` der Ausgangslage; `undetermined` eines Objekts; `systemRoles` eines Principals; `owners` einer Rolle.

Abweichungen aus [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) §6 (Code-Review
F-4, Verifikation A-2): Der Code weicht von der Spezifikation ab, der Slice gleicht den Code an. Kein
Architect-Durchgang; die Spezifikation bleibt.

**Bündelung:** Beide Punkte ändern die Fehlerbehandlung derselben Leser (`ModelPackageReader`, `ModelCaseReader`) und
den Bericht in `TenantModelPolicy`, und beide ändern dieselbe Erwartung der Fälle: Der Helfer `rejected` in
`ModelFixture` verlangt genau einen Verstoß (`contentErrors.singleOrNull()`). Getrennte Slices zögen dieselbe Anpassung
des Helfers zweimal nach.

**Hinweis aus der Verifikation von slice-343 (H-2):** Meldet der Bericht jeden Verstoß, können Fälle mit
Folgeverstößen rot werden, etwa ein Pfad mit unbekannter Relation, der dann auch nicht bei `identity` endet. Der Plan
legt vor dem Code fest, wie `rejected` die Menge der Verstöße prüft, und nennt jeden Fall, dessen Erwartung sich
dadurch ändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Form des Feldpfads und keine `ruleId` außerhalb einer Regel — die Lücke trägt
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md); dieser Slice meldet jeden Verstoß in
  der Form, die
  dort steht.
- Keine weiteren Felder — die Liste in §1 ist der Stand der Nachschau von slice-343 (Frage 2: kein Feld ohne `?` ohne
  Fehlt-Fall und ohne Eintrag in §6).
- Keine Annahme von Datensätzen — ein Pflichtfeld `records` heißt hier: es fehlt nicht; was darin stehen darf, trägt
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Verstoß: `checkCandidate` meldet jeden Verstoß nach `SPEC-387` Nr. 9 b); ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit zwei Verstößen in einem Paket nennt
      beide, und die Mutation „nur der erste“ wird rot; `rejected` prüft die Menge, wie §3 sie vor dem Code festlegt.
- [ ] Pflichtfelder: Jedes Feld aus §1 fehlt einzeln in den Pflichtfeld-Fällen aus slice-343 und wird abgewiesen; die
      Mutation „optional mit gültigem Ersatzwert“ wird je Feld rot, in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelCaseReader`, `TenantModelPolicy`) | update | Bericht je Verstoß, Pflichtfelder |
| `blf/core/blf-policy/src/test/` (`ModelFixture`, `ModelPackageReadTest`, `ModelCaseReadTest`) | update | Fälle; Helfer `rejected` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: im Repo nach Modellen suchen, die eines der Felder aus §1 weglassen (Durchstiche, Referenzanwendung,
  Beispiele); jedes bekommt das Feld, sonst wird es nicht mehr aktivierbar.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) liegt in `done/`,
weil beide den Helfer `rejected` ändern; kein Slice, der `blf-policy` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Je Verstoß zu melden verlangt, das Lesen über einen
  ersten Verstoß hinaus fortzusetzen, und das trägt der Leser nicht ohne Umbau; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Ein ausgeliefertes Modell ohne eines der Felder lässt sich nicht nachziehen.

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

- Ein gespeicherter oder ausgelieferter Stand ohne eines der Felder wird nach der Angleichung abgewiesen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (verkörpert) — Fälle prüfen die Zusage.

Alle berührten Sub-Areas GF.
