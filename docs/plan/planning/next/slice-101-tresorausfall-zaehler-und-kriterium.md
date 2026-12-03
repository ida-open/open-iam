# Slice slice-101: Zähler und Kriterium des Entzugs bei Tresorausfall

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-382` Nr. 7 · `SPEC-239` Nr. 2 c), d) · `PSEUDO-E2E-018`,
`PSEUDO-E2E-019`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-101`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ob ein ausgeführter Entzug bei nicht auswertbarer Policy als Versuch zählt, steht in `SPEC-119` Nr. 3 ohne
Widerspruch zu `SPEC-382` Nr. 7, die Übergänge nach `VERIFIED` führen den Vorbehalt des Tresorausfalls, und das
Kriterium des Lastenhefts bestimmt das Ergebnis jedes Auftrags.

Befunde: Verifikation `slice-035` MEDIUM-1, LOW-3, LOW-4. Ausgang je Befund: Nachtrag in der Closure-Notiz von
`wave-010-durchstich`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Ausnahme in [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Entzug, der den Klartext
  eines pseudonymisierten Werts braucht) — ob sie bleibt, entscheidet der Operator; der Slice schreibt sie weder fort
  noch zurück.
- Das Zusammentreffen von Tresorausfall und nicht auswertbarer Policy über den Zähler hinaus — die Verifikation führt
  es als nicht geprüft; es wird hier allein, soweit der Zähler es berührt, gelesen.

## 2. Definition of Done

- [ ] `SPEC-119` Nr. 3: Ein ausgeführter Entzug bei nicht auswertbarer Policy ist als schreibender Aufruf behandelt
      oder die Ausnahme nennt ihn ausdrücklich; Pflichtfall dazu (unter `PSEUDO-E2E-018`/`-019` oder eigener).
- [ ] `IN_PROGRESS → VERIFIED` und `RECONCILING → VERIFIED` verweisen wieder auf `SPEC-239` Nr. 2 d).
- [ ] Das Akzeptanzkriterium „Negative (Entzug ohne Zusatzwissen)“ in
      [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) sagt je Auftrag, ob er als erfolgreich
      gilt; Lastenheft-Änderung als eigene, reviewte Änderung.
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-119`, `SPEC-239`, Pflichtfälle) | update | Punkte 1 und 2 |
| `spec/lastenheft.md` ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung)) | update | Punkt 3, Draft, eigene Änderung |

## 4. Trigger

**Start** (`next` → `in-progress`): kein Hindernis; Punkt 3 setzt voraus, dass der Operator die Lastenheft-Änderung
freigibt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Lesart zu Punkt 1 verlangt eine neue Zusage — der Punkt geht an den Operator.
- `in-progress` → `open` (blockiert): Punkt 3 wartet auf die Freigabe zur Änderung am Lastenheft.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Neufassung widerspricht `SPEC-382` Nr. 7 an anderer Stelle — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
