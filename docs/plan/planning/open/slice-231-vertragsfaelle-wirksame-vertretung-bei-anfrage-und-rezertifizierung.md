# Slice slice-231: Vertragsfälle zur wirksamen Vertretung in Anfrage und Rezertifizierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-310` Nr. 4 · `SPEC-312` Nr. 3 und 6 · `SPEC-412` Nr. 6

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien beider Portverträge prüfen wirksame Vertretung und ihre Grenzen bei
`AccessRequestPort.decide` und `RecertificationPort.decide`.

**Herkunft:** `slice-199` §3 („Benannt statt gebaut“ und Architect-Fragen).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Produktive Varianten und Fehlercodes gehören zu `wave-005-iam`; dieser Slice nutzt deren
  bindenden Stand und liefert die Fälle.
- Nachweise für die erste vollständige Portliste gehören zu `slice-147`; diese Szenarien erweitern
  die Abdeckung desselben bereits geführten Ports.
- Teilfälle der eigenständigen Vertretungsverwaltung trägt `slice-201`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Port wird eine wirksame Vertretung als reale Zustandsvoraussetzung hergestellt. Fall und
      Gegenprobe unterscheiden erlaubte Vertretung von fehlender, unwirksamer oder unzulässiger Vertretung.
- [ ] Mehrfachzählung und Eigenbeteiligung werden an den fachlich relevanten Wegen abgewehrt. Der
      beobachtbare Entscheidungsdatensatz ordnet die Beteiligten der jeweils richtigen Person zu.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei geändertem öffentlichem Vertrag oder geänderter Sensorbindung.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-testing` | update | Szenarien und Fixture-Orakel des betroffenen Vertrags |
| Doubles und Verstoßkatalog im Testkit | update | gezielte Gegenproben und ausgeführte Fallmenge |
| [Harness](../../../../harness/README.md#sensors-feedback-gates) und Entwicklerdokumentation | update | tatsächliche Sensorbindung und Fixture-Mittel |

Die Fixture nutzt den vorhandenen fachlichen Weg für Vertretungen und die testbaren Policy-Mittel.
An `GOV-E2E-026` und `GOV-E2E-027` anschließen. `GOV-E2E-056` trägt die Form der Ausgabe, soweit
ein Fall die Daten der Entscheidung über das bereits zugesagte Lesen beobachtet.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-199` liegt in `done/`, `wave-005-iam` ist eröffnet und der Lieferträger der
Vertretungsfunktion kann eine wirksame Vertretung und die beteiligten Personen bereitstellen.
Die Form des Aufbaus und die einschlägigen Berechtigungen sind festgelegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die abnehmbaren Ergebnisse brauchen getrennte fachliche
  Träger.
- `in-progress` → `open` (blockiert): Ein vorausgesetzter fachlicher Entscheid oder ein benanntes Mittel fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, unabhängiger Review und Verifikation liegen vor, `make gates` ist grün,
und die Closure-Notiz enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Double-Aufbau setzt die Wirkung einer Vertretung direkt und umgeht die fachliche Zuordnung — **Ausgang:**
  bei Closure.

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
- **Beobachtungs-Register:** offen bis zur Closure.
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/benannt-statt-gebaut-ohne-traeger` begründet den
verlinkten Träger.
`BEO-ALL/tragende-stelle-ohne-fall` betrifft die Gegenproben je neu zugänglichem Verhalten.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
