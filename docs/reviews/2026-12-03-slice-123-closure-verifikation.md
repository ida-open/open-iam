# Verifikationsbericht: Closure von slice-123 — 2026-12-03

**Vorbehalt:** Gleiche Maschine, anderer Kontext: Die Closure hat ein anderer Lauf geschrieben; dieser Lauf liest sie
frisch im Worktree `/Development/open-iam-clo-123` (Zweig `clo-123`, vier Commits `7d9887fb`, `229e4969`, `bef1ea49`,
`d93920cf` auf `main`). Keine Zusage des Implementers ist ungeprüft übernommen.

**Frage:** Bauen wir es richtig? Gegen Plan, DoD und die Entscheidungen des Operators vom 2026-12-03. Nicht Gegenstand:
ob es das Richtige ist (Validator) und der Diff gegen Plan und Hard Rules (Reviewer).

**Gegenstand:** `git diff main...clo-123`: vier Dateien (Slice, Nachtrag zu `wave-009-spec-review`, Roadmap-Zeile,
eine Zeile der Rückverfolgbarkeit und eine Historie-Zeile in `spec/specification.md`); das Lastenheft ist unverändert.

## 1. DoD-Zeilen gegen den Stand

| DoD-Zeile | Befund |
|---|---|
| Review-Report mit Befund je `SPEC-298`, `SPEC-405` | bestätigt: `docs/reviews/2026-12-03-slice-123*.md` liegen |
| Je Befund Ausgang mit Träger | bestätigt: §6 trägt je Risiko einen Ausgang; die Closure-Notiz spiegelt sie |
| Nachtrag in `wave-009-spec-review-results.md` | bestätigt: Zeilen am Dateiende nennen den Stand beider Abschnitte |
| `make gates` grün | **offen und so ausgewiesen**; siehe M-1 |
| Closure-Notiz mit Steering-Loop | bestätigt: Stand, Funktioniert, Anders, Steering-Loop, Register, Folge-Slices |
| Beobachtungs-Register | bestätigt: „keine Beobachtung angefallen“, kein Zähler |
| Jedes Risiko aus §6 mit Ausgang | bestätigt: die Notiz zählt alle elf auf; Stichprobe gegen §6 deckt sich |
| Drei Paarungen | bestätigt als getragen von der nächsten Welle-Closure |

## 2. Entscheidungen des Operators

- [ADR-0086](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md): Status `Accepted`
  in der Datei und im Index; der Diff berührt die ADR nicht (Status stand schon auf `main`), die Hard Rule ist gewahrt.
- `LF-123-1`: Die Zeile der Rückverfolgbarkeit von
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen)
  führt `SPEC-405` nicht mehr; `grep` über `spec/` findet `SPEC-405` allein in
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), in der Tabelle der externen Verträge
  und in der Historie. In `spec/` bleibt kein Rest der Zuordnung.
- `LF-123-2`: Slice §6 führt `no-store` als Präzisierung von
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), Technik, kein Lastenheft-Slice; kein Rest einer
  Erweiterungs-Lesart im Slice. Die Spezifikation trägt die Regel in `SPEC-129`, geprüft von `SEC-102`, `SEC-110`,
  `E2E-054`.
- Reste außerhalb von `spec/`: Die Reviews von `slice-123` und `slice-016`, die Inventur und
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) nennen die
  Zuordnung als damaligen Stand; sie sind Protokolle und bleiben. Der Nachtrag zu `wave-009-spec-review` und die
  Closure-Notiz geben beide Entscheidungen richtig wieder.

## 3. Straten, Historie, Move

- Der Diff in `spec/` nennt keine ADR, keinen Slice, keine Welle, keine `LF-`-Kennung und keinen Commit-Hash.
- Die Historie-Zeile hat zwei Zellen (Datum, Änderung) und ändert keine frühere Zeile.
- Die Closure-Notiz liegt im Commit `229e4969`, der Move `bef1ea49` ist ein reiner Rename (100 %, null Zeilen), die
  Verweise ziehen in `d93920cf` nach: die Reihenfolge von AGENTS.md §3.3 stimmt.

## 4. Sensoren

- `.harness/state/bin/d-check` über den Worktree: 1176 Dateien, **0 Befunde**.
- `make docs-check-host` lief im Worktree nicht durch (`build-tools-verify`: `.harness/state/tools` fehlt im Worktree);
  das ist ein Befund des Worktrees, nicht des Stands. Keine Durchstich-Targets nötig: Geändert sind allein
  Markdown-Dateien unter `docs/` und `spec/`
  ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).

## Findings

**HIGH:** keine.

### MEDIUM

- **M-1: Slice liegt in `done/` bei offener DoD-Zeile.** §5 nennt als Closure-Trigger „DoD vollständig und `make gates`
  ist grün“; die Zeile ist offen, die Notiz weist das aus. Der Zustand `done/` geht dem Beleg voraus. Vor dem Push
  `make gates` fahren und die Zeile haken (eigener Inhalts-Commit nach dem Move) oder den Slice zurückführen.
- **M-2: Die Parität steht nur in der Prosa der Historie.** Die Historie sagt, die Parität trage
  [LH-FA-11](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) über `POL-E2E-044`.
  Die Zeile der Rückverfolgbarkeit zu dieser Anforderung nennt weder `POL-E2E-044` noch `SPEC-405`;
  dass `POL-E2E-044` in beiden Läufen fährt, folgt aus der Zeile `blf-policy` der Testmatrix. Die neue Zuordnung ist
  damit nicht auffindbar.
- **M-3: Die Präzisierung steht nicht in der Rückverfolgbarkeit.** Nach `LF-123-2` ist `no-store` Präzisierung von
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); die Zeile der Rückverfolgbarkeit führt weder
  `SPEC-129` noch `SEC-102`, `SEC-110`, `E2E-054`. Die Entscheidung steht im Slice, nicht in der Zuordnung.

### LOW

- **L-1: Roadmap-Drift-Log, Zeilen zu `LF-123-1` und `LF-123-2`.** Beide stehen als offene Fragen „an den Operator“ mit
  Trigger „die Antwort“ (einschließlich „Lastenheft-Änderung ab `slice-134`“); die Antwort liegt vor, die Zeilen nennen
  sie nicht. Nur die Verlinkung des Slice wurde nachgezogen. Ein Leser sieht zwei offene Fragen.
- **L-2: Plan-Text zu
  [ADR-0086](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md)
  veraltet.** Slice §3 und §6 sagen weiter `Proposed` und
  „die Closure wartet darauf“; die Notiz sagt `Accepted`.
  Die Notiz führt, der Widerspruch bleibt im selben Dokument.

### INFO

- **I-1:** `d-check` 0 Befunde; Zeilen über 120 Zeichen im Slice sind Tabellenzeilen aus §3.
- **I-2:** Alle Risiken aus §6 tragen einen Ausgang; „weiter offen“ hat je einen Träger (Roadmap-Zeilen,
  Start-Bedingungen).
- **I-3:** `LF-123-1` und `LF-123-2` sind korrekt eingearbeitet; offen ist allein die Auffindbarkeit (M-2, M-3).

## Zusammenfassung

HIGH 0 · MEDIUM 3 · LOW 2 · INFO 3. Die Entscheidungen sind in `spec/`, Slice und Nachtrag richtig umgesetzt, ohne
Rest der gestrichenen Zuordnung; die Lücken liegen in der Rückverfolgbarkeit (M-2, M-3) und im Beleg der letzten
DoD-Zeile (M-1). Repariert ist nichts.
