# Slice slice-412: Offene Fragen der Betreiberbindung entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** keine; die Aufnahme entscheidet der Planner, sobald feststeht, ob nach der Entscheidung Code folgt.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Berührte Spec-Stellen:** `SPEC-357` Nr. 1, Nr. 2 (Kennungen ausgelieferter Adapter, Quellprofil), Nr. 5 · `SPEC-358`
Nr. 1 · `SPEC-453` Nr. 2 · `SPEC-301` Nr. 6 a).

**Verantwortlich:** —

**Autor:** Claude (Planner, aus der Closure von
[slice-408](../done/wave-011-testabdeckung/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md) §6).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet zwei Fragen, die slice-408 mit Sätzen nach dem Ist festgelegt und offen übergeben
hat. Je Frage steht die Entscheidung in `SPEC-357` mit Zeile in der Historie, oder die Spezifikation hält die geltende
Fassung ausdrücklich als gewollt fest.

- **Q1 — Quellprofil unter der Kennung eines ausgelieferten Connectors** (Review von slice-408 F-2, Verifikation V-4).
  `SPEC-357` Nr. 2 behält die Kennungen ausgelieferter Adapter diesen vor. Der Satz zu E9 lässt ein Quellprofil der
  Komposition unter jeder Kennung außer `csv`, `successfactors` und einer, die nichts nennt, zu, auch unter `keycloak`
  oder `vault`; `OperatorBindingValidation` tut das, und ein Fall belegt es. Zu entscheiden: Weist die Prüfung ein
  Quellprofil unter einer Kennung nach `SPEC-453` Nr. 2 ab, oder bleibt der Vorbehalt eine Pflicht des Betreibers ohne
  Prüfung?
  **Festgelegt** (slice-558 §3, F46, 2026-12-18) in `SPEC-357` Nr. 2: Keine Abweisung. Der Vorbehalt für Quellen
  umfasst allein `csv` und `successfactors` und wird geprüft (Programmfehler der Komposition); die Kennungen der
  Connectoren sind eine andere Menge, und unter ihnen entsteht die Übernahme, weil eine Quellbindung nie einen
  Connector wählt. Eine Quellbindung ohne Quellprofil unter einer anderen Kennung als `csv` und `successfactors`
  ist ungültig.
- **Q2 — Übergabe bei Reaktivierung des Mandanten** (Review von slice-408 F-1). Endet während der Sperre eine
  Übergabe mit `TENANT_*` oder `PERSISTENCE_UNAVAILABLE`, oder startet die Instanz in der Sperre neu, gibt
  `blf-security` nach der Rückkehr zu `ACTIVE` keine Zielbindung heraus, bis dem Betreiber eine Übergabe gelingt; bis
  dahin bleiben die Aufträge des Mandanten `RETRYABLE`. `SPEC-357` Nr. 1 nennt als Anlass einer Übergabe Initialisierung
  und Änderung, nicht die Reaktivierung. Zu entscheiden: Löst der Übergang nach `ACTIVE` (`SPEC-301` Nr. 6 a)) eine
  Übergabe aus, oder bleibt sie Sache des Betreibers, und wo steht das für ihn?

Wird eine Abweisung (Q1) oder ein Auslöser (Q2) gewollt, schneidet der Planner dafür einen Bau-Slice; dieser Slice
selbst ändert keinen Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code in `blf-security` oder in der Komposition — erst nach der Entscheidung; sonst hält er eine der beiden Lesarten
  fest (`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`).
- `TargetRemovalParticipant` (E7 a) aus slice-408) — Träger ist CO-008 R-45 mit der Zeile `wave-005-iam` der
  Roadmap.
- Der Weg von „keine Bindung“ zum vorübergehenden Fehler in `BetreibergebundenesZiel` — Träger ist
  [slice-352](../done/wave-011-testabdeckung/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md).
- Eine Änderung des Lastenhefts — beide Fragen betreffen die Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Q1: Entscheidung in `SPEC-357` Nr. 2 mit Zeile in der Historie; wird die Abweisung gewollt, ein Bau-Slice in
      `open/` mit Kennung.
- [ ] Q2: Entscheidung in `SPEC-357` Nr. 1 oder Nr. 5 mit Zeile in der Historie, samt der Stelle, an der der Betreiber
      sie liest; wird ein Auslöser gewollt, ein Bau-Slice in `open/` mit Kennung.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-357`, Historie) | update | Q1, Q2 |
| `docs/plan/planning/open/` | add (bedingt) | Bau-Slice je gewollter Änderung |

Ausgangspunkte im Code: `OperatorBindingValidation` · `BUILT_IN_SOURCES` (Q1); `AdoptOperatorBindings` · `ready` in
`applyLocked`, `reject`, `unavailable`, `applyRestore` (Q2).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next`): slice-408 liegt in `done/`, und kein Slice, der `SPEC-357` ändert, liegt in
`in-progress/`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert das Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Abweisung nach Q1 ändert die Erwartung des Falls zu E9 aus slice-408 (`keycloak`, `vault` werden aufgebaut);
  der Bau-Slice führt ihn in seiner Liste der geänderten Erwartungen.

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

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` — jeder neue Satz wird mit seinen Quantoren gegen die
Stelle gelesen, die ihn trägt; `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` — Entscheidung vor Fall.

Alle berührten Sub-Areas GF.
