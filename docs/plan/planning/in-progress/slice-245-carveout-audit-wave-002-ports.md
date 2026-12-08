# Slice slice-245: Carveout-Audit vor Abschluss der Port-Welle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md)

**Audit-Kennung:** `slice-CO-AUDIT-wave-002-ports`.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).

**Berührte Spec-Stellen:** —

**Verantwortlich:** Codex (Implementer, Zweig `slice-245`)

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder vor der Wellen-Ablage aktive Carveout hat einen belegten Ausgang, und der Audit-Block
in den Wellen-Ergebnissen hält Datum, Prüfstand und die verbliebenen Trigger fest.

**Abgrenzung:** Die Realisierung der weiterhin offenen Trigger bleibt bei den im Register genannten Trägern.
Exemplarisch übernehmen [slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md)
die produktive Rollenliste und [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md)
das Sichtbarkeitsfenster aus CO-008. Signaturstand und Gate-Beleg für M2 trägt `slice-147`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md` §Carveout-Audit-Slice.
Der Audit hat vier Pflichtpunkte, darunter die drei Status-Aktionen und den Beleg.

- [x] Jeder bei diesem Audit weiterhin aktive Carveout trägt sein tatsächliches aktuelles `Letzte Prüfung:`-Datum.
- [x] Jeder Carveout mit vollständig eingetretenem Trigger liegt nach dem reinen Lifecycle-Move in `done/`.
- [x] Jeder seit mehr als zwei Wellen aktive Carveout ist ausdrücklich als weiter gültig belegt oder in eine
      vom Architect entschiedene ADR überführt.
- [x] `done/wave-002-ports-results.md` enthält den geprüften Audit-Block mit Prüfstand, Datum, Belegen und
      Ausgang je Carveout bereits vor dem Wechsel dieses Slice nach `done/`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben. Wenn keine Beobachtung angefallen ist, steht das in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure getragen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/carveouts/` | prüfen, aktualisieren, ggf. ablegen | Vollständigen aktiven Bestand aus dem Register ermitteln und jede Teilbedingung auf dem Hauptzweig verifizieren. |
| Auditbeleg unter `docs/reviews/` | Audit-Block anlegen | Teiltrigger, Status und Belege für die Wellen-Closure festhalten. |
| Roadmap, `slice-053` und Folgepläne `slice-249` und `slice-250` | nachziehen | Erreichte Deklarationen und beobachtbare Restbedingungen konkreten Trägern zuordnen. |
| Beobachtungs-Register | Fund belegen | Den überholten Träger im Starttrigger von `slice-053` dokumentieren. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-147` liegt in `done/`, der Nachweis zu M2 liegt auf dem Hauptzweig und die
übrigen Slices der Welle liegen in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Ein neu entdeckter Teiltrigger braucht einen eigenen Träger vor der Entscheidung.
- `in-progress` → `open`: Eine nötige Entscheidung über eine permanente Ausnahme fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der vorläufige Auditbeleg ermöglicht Review und Verifikation, während die Welle offen ist. Der Planner übernimmt
den geprüften Block in die endgültige Ergebnisdatei und registriert sie in der Roadmap. Danach folgt der reine
Lifecycle-Move dieses Slice und anschließend der reine Wellen-Move. Die Veröffentlichung setzt eine grüne
Gesamtprüfung, beide Berichte und den Lerneintrag in §7 voraus.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **CO-002:** `slice-048` und `slice-058` tragen die ersten beiden Trigger. Gegen den dann vorliegenden Stand
  `SecretProvider.resolve`, den Referenz-Kompositionspfad und die Eindeutigkeit der Mandantenbindung nach
  `SPEC-357` Nr. 2 a) in `wave-003-persistenz` sowie die Umsetzung der Ausführung
  in `wave-005-iam` prüfen.
  **Ausgang:** weiter offen. `slice-249` und `slice-250` tragen die Belegung und die Gegenstellenbindung.
- **CO-004:** Träger `slice-053` für Teil 1–3 und Teil 4b mit Ereignis der Installation, übrigen Audit-Feldern und
  kanonischem Inhalt prüfen. Teil 4 hat den historischen Nachweis in `slice-055`. Signaturen oder Doubles zu Audit
  ersetzen den Beleg für Schreiben, Lesen und Prüfung in der Laufzeit nicht.
  **Ausgang:** weiter offen. Die drei Persistenzteile und der produktive Audit-Rest behalten getrennte Träger.
- **CO-008:** Die offenen Registerzeilen einschließlich R-31b, der produktiven Rollenliste (R-36) und des
  Sichtbarkeitsfensters (R-38) gegen ihre Träger und Belege prüfen.
  **Ausgang:** weiter offen. Die Restarbeiten haben beobachtbare Auslöser in den vorgesehenen Trägerwellen.

Die Vorprüfung umfasst CO-002, CO-004 und CO-008. Bei der tatsächlichen Closure ermittelt der Planner alle
dann aktiven Einträge neu und zählt die seit Anlage abgeschlossenen Wellen. Erst dann bestätigt der Architect
weiter gültige Alt-Ausnahmen oder entscheidet über eine ADR. Der Implementer trägt Datum und belegte Ausgänge
ein und legt vollständig aufgelöste Carveouts nach dem Inhalts-Commit per reinem Move ab. Reviewer und Verifier
prüfen den Audit-Block und die Registerstände im getrennten Kontext.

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

- **Was hat funktioniert:** Das aktive Register und alle drei Einzelnachweise stimmen im Bestand überein.
  Die produktiven Pfade und die Verifikationsberichte der Vorgänger trennen erfüllte Teiltrigger vom Rest.
- **Was ging anders als geplant:** Die Roadmap trug die beiden CO-002-Reste bereits als Wellenarbeit.
  Der Audit verankert sie in zwei einzeln prüfbaren Folge-Slices und präzisiert den Ledger-Start von `slice-053`.
- **Steering-Loop-Eintrag:** Ein Carveout-Trigger benennt seine Laufzeitwirkung und deren Beleg.
  Eine vorhandene Deklaration zählt als eigener Teilbeleg und lässt den wirksamen Pfad prüfbar offen.
- **Beobachtungs-Register:** Der alte Startsatz zum Ledger ist unter
  `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` belegt. Bei der Sichtung
  vom 2026-12-08 trug diese Klasse 3 vorhandene Belege,
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger` trug 4.
- **Folge-Slices:** `slice-249` und `slice-250` tragen CO-002. `slice-053` trägt Ledger, Persistenzverletzung und
  Schemaressourcen. `slice-057`, `slice-244`, `slice-246` und `slice-247` tragen benannte CO-008-Reste.
- **Risiken aus §6:** CO-002 (Belegung und Gegenstelle), CO-004 (produktive Pfade) und CO-008
  (benannte Abweichungen) bleiben mit den auditierten Trägern offen.
- **Audit-Beleg:** [Carveout-Audit](../../../reviews/2026-12-08-slice-245-carveout-audit.md#carveout-audit).
- **Belege:** Der Vollgate auf `54c80466` endete mit Exit 0. Die ergänzenden Planzeilen in `504f8be8`
  bestanden den Dokumentationssensor. Der Audit-Block steht seit `37f2c43e` in der registrierten Wellen-Ergebnisnotiz.
  [Review](../../../reviews/2026-12-08-slice-245-review.md),
  [Nachschau](../../../reviews/2026-12-08-slice-245-nachschau.md) und
  [Verifikation](../../../reviews/2026-12-08-slice-245-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl:** Planungs- und Audit-Artefakte der repo-weiten Harness-Sub-Area `ALL` betreffen
die eigenen kanonischen Zustandsdateien und den Planner-/Architect-/Implementer-Prozess.

**Vorgelagert — offene Beobachtungen sichten:** Für die Trägerprüfung sind im Register
`BEO-ALL/benannt-statt-gebaut-ohne-traeger` und `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` einschlägig.
Datum und Belegzähler der Sichtung auf dem Audit-Prüfstand hält §7.

**Modus:** GF laut `harness/conventions.md` §Modus-Deklaration pro Sub-Area.
