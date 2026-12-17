# Slice slice-248: Produktive Neuableitung und Auftragsentscheidungen am Port belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam`

**Bezug:**
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-408` Nr. 3, 7 d) und 9 · `SPEC-442` · `SPEC-443` · `SPEC-483` · `SPEC-465`

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die tatsächliche Neuableitung und manuelle Auftragsentscheidung belegen Wirkung und Audit an den
öffentlichen Ports mit einem lesbaren Aufbau für Zustand, Audit und Ereignisse.

**Übernimmt:** die vom Vertrag entschiedenen Nachweise in Frage 10 aus `slice-205` §1. Grundlage sind
`slice-195` §3 und `SPEC-408` Nr. 7 d) (5–7), Nr. 9, `SPEC-442`, `SPEC-443` Nr. 5 sowie `SPEC-483` Nr. 1 und 5.

- Der Worker führt nach einem fehlgeschlagenen Paar den Fehleintrag, beendet ihn nach der Grenze in
  `QUARANTINED` und arbeitet andere Paare weiter ab. `readDerivation` zeigt den erlaubten Stand.
  `resumeDerivation` nimmt erlaubte Fehleinträge wieder auf und schreibt das passende Audit.
- Eine manuelle Auftragsentscheidung prüft die Berechtigung am Quellobjekt. Der Fall liest den unveränderten
  abgewiesenen Auftrag, wiederholt nach Beseitigung der Ursache mit derselben `commandId` und sieht die Wirkung
  der erlaubten Entscheidung. Das Audit folgt `SPEC-442`.
- Die Zielkonfigurations-Ports weisen Systemkontexte nach `SPEC-408` Nr. 3 und `SPEC-382` Nr. 4 ab. Ereignisse
  folgen der geschlossenen Liste nach `SPEC-465` Nr. 3 und Nr. 4.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Regeln oder Fehlercodes — die beschriebenen Grenzen stehen bereits in der Spezifikation. Die
  Umsetzung des Auftrags und der Neuableitung stellt die nach §4 benötigten Pfade bereit.
- Die Entscheidungen und Testdoubles von `slice-205` — sie tragen die in dessen §1 entschiedenen Portfragen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein produktiver Durchlauf beobachtet Fehleintrag, Quarantäne und Wiederaufnahme der Neuableitung mit den
      zugehörigen Audit- und Lesesichten. Gezielt gestörte oder vertauschte Wirkungen färben das Orakel.
- [ ] Ein Durchlauf beobachtet die Berechtigung am Quellobjekt, Abweisung und erlaubte Wiederholung derselben
      Befehlskennung sowie die Grenze des Systemkontexts. Die erfassten Felder und Ereignisse folgen §1.
      Derselbe Durchlauf trägt aus `SEC-93` den Teil `recalculation.resume`: An einem Objekt ohne Leserecht fehlt der
      Auftrag in `list` (`restrictedToReadable`), `resume` ist `ACCESS_DENIED` mit `RECALCULATION_DECISION` und
      `REJECTED`; mit beiden Rechten gelingen `list` und `resume`.

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. Wenn keine Beobachtung angefallen ist, steht das in §7.

- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure getragen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning` und dazugehörige Szenarien | update | Produktiver Aufgaben-/Auftragspfad nach SPEC-408/483 |
| `open-iam-testing` oder Referenzanwendung | update | Öffentliche Fall-Einstiege mit Zustand, Audit und Fehlerinjektion |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Sensor-Bindung bei geänderter Abdeckung |
| `stempel/` | update | schreibt der Lauf der betroffenen Einheit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-205` liegt in `done/`. Die produktive Entscheidung eines Auftrags und
der Worker der Neuableitung samt Audit und Lesesicht können in `wave-005-iam` von den Fällen aufgerufen werden.

**Rückführungen — vorab benennen:**

- `in-progress` → `next`: Die beiden Pfade erfordern getrennte produktive Umgebungen.
- `in-progress` → `open`: Eine der beteiligten Portsignaturen oder Fehlerformen ändert sich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, unabhängige Prüfung und grüne Laufbelege liegen vor, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Versuchszähler des Arbeiters ist über den Aufbau noch nicht steuerbar — **Ausgang:** bei Closure.
- Ein Erfolg im Testdouble hat keine beobachtbare Entsprechung beim produktiven Schreiber — **Ausgang:** bei Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/benannt-statt-gebaut-ohne-traeger` trägt die
übergebenen Nachweise. `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` trägt die Produktiv-Voraussetzung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
