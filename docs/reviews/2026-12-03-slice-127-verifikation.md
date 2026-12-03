# Verifikation: slice-127 — 2026-12-03

**Rolle:** Verifier (gleiche Maschine, anderer Kontext, Modul 8 und Modul 11). Frage: Bauen wir es richtig, gemessen an
DoD, Plan und der Entscheidung des Operators — nicht: Ist der Diff gut (Review), nicht: Ist es das Richtige
(Validierung). Nichts ist repariert; der Bericht geht an den Planner.

**Gegenstand:** Zweig `slice-127` nach Rebase auf `origin/main` (`f8d64ed9`), Stand `9bd4a905`; Lastenheft-Commit
`715def2b`, Slice und Roadmap `dab2b682`, `8d394b06`, `9bd4a905`, Review-Commit `9b66fdd9`. Lokales `main` steht acht
Commits hinter `origin/main`; `git diff main...slice-127` zeigt deshalb fremde Commits (Slices 052, 055, 072, 135),
maßgeblich ist `git diff origin/main...slice-127`: vier Dateien (Lastenheft, Slice, Roadmap, Review-Report). Code im
Diff: keiner.

**Eingang:**
[Plan](../plan/planning/in-progress/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md)
(§1 bis §8), [Review-Report](2026-12-03-slice-127.md) und
[Zweitlesen](2026-12-03-slice-127-lastenheft-zweitlesen.md), Entscheidung des Operators in §4 (A1 und A3, B1,
Bump 0.96.0).

**Selbst gefahren (Belege nicht übernommen):**

- `.harness/state/bin/d-check`: 1211 Dateien, 0 Befunde, Exit 0.
- `make gates` im Arbeitsbaum `/Development/open-iam-slice-127` auf `9bd4a905`: Exit 0 (letzte Zeile
  `stempel-check: Selbstprobe und Stempel gueltig`, 28 von 30 Einheiten übernommen); der Lauf lässt den Arbeitsbaum
  sauber.
- Durchstich-Targets: nicht gefahren; der Slice ändert keine Datei außerhalb von `docs/` und `spec/` und keine
  Nicht-Markdown-Datei ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
  greift nicht).
- Suche im hinzugefügten Text von `spec/lastenheft.md`: keine ADR-, Slice-, Wellen-, `SPEC-`-, `ARC-`-, `SEC-`-,
  `THR-`- oder `LF-`-Kennung (0 Treffer); Fließtext-Zeilen höchstens 120 Zeichen.
- Nummer `slice-148`: Höchster Slice auf `origin/main` und in allen lokalen Zweigen ist `slice-147`; `slice-148` ist
  nirgends vergeben. Die Zeilen `LF-126-*` und `LF-128-*` führen dieselbe Untergrenze („ab `slice-148`“), sie ist eine
  Zählgrenze, keine Reservierung (siehe INFO-2).
- Rebase-Treue: `git diff a8d0bbcf 715def2b -- spec/lastenheft.md` und `git diff 54ef0022 dab2b682 -- <Slice>` sind
  leer; der Inhalt, den Review und Zweitlesen lasen, ist der heutige.

## Zusammenfassung

| Stufe | Zahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 5 |

## DoD-Zeilen gegen den Stand

| DoD-Zeile | Befund |
|---|---|
| A: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) trägt A3 | bestätigt; Wortlaut „über einen Datensatz, dessen Korrelationsmerkmal der Vermerk trifft“, Zusage enger; Glossar nicht nachgezogen, siehe MEDIUM-1 |
| B: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j) trägt B1 „im Wortlaut der Freigabe“ | Haken nur mit Vorbehalt: Wortlaut weicht ab, siehe MEDIUM-1 |
| Kopf 0.96.0, Historienzeile, keine Slice-/ADR-/Spec-Nennung | bestätigt (Kopf, Datum 2026-12-03, Zeile mit vier Spalten wie 0.93.0 bis 0.95.0, nur `LH-*`) |
| `make docs-check` und `make gates` grün | bestätigt durch eigenen Lauf (d-check 0 Befunde, `make gates` Exit 0) |
| Review durchgeführt, Report liegt vor | Haken offen; Report und Zweitlesen liegen vor, siehe INFO-1 und MEDIUM-3 |
| Closure-Notiz, Beobachtungs-Register, Risiken §6, Paarungen | offen, Planner (§7 trägt „offen bis zur Closure“; §6 trägt Ausgang „weiter offen“) |

Kein Haken ohne Beleg: Die vier gesetzten Haken tragen Belege (Diff, Lauf); die fünf offenen sind ehrlich offen. Die
Closure-Notiz muss nach dem Plan die Folge für `SPEC-356`, `SPEC-348` und `SEC-43` nennen; sie steht in §6 als
`LF-127-4`, siehe MEDIUM-2.

## Wortlaut gegen §1 und die Entscheidung

- **A3:** Vorschlag „deren Korrelationsmerkmal der Vermerk trifft“. Text von i) trägt ihn („verknüpft sie über einen
  Datensatz, dessen Korrelationsmerkmal der Vermerk trifft, und ein solcher Datensatz wird als gesperrt abgewiesen“).
  Erweitert nichts; die Zusage wird enger. A1 steht nicht im Lastenheft, wie freigegeben.
- **B1:** Vorschlag ist allein ein Negativ-Kriterium. Der Diff trägt drei Dinge: den Satz im Fließtext von j) („Das
  Entknüpfen einer Identität der eigenen Person wird abgewiesen
  ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  k))“), das Kriterium „Negative (Entknüpfen der eigenen Identität)“ mit „eindeutige
  Fehlerkennung“ und „auditiert“
  und die Voraussetzung „Erlaubnis der Policy“. Bewertung in MEDIUM-1.
- **Decken-Regel:** erfüllt (siehe oben). Die Verweise sind
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
  und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- **Nachzug in `spec/` nötig?** Ja, aber nicht in diesem Slice: `spec/specification.md` Zeile 16976 (`SPEC-361`
  Nr. 6) sagt „Wer die eigene Identität mit `source.unlink` entknüpft, hält Austritt und Austrittsdatum der Quelle
  von ihr fern“ und widerspricht j) seit 0.96.0; weitere Stellen nennt `LF-127-4`. Der Plan schließt die Folgen in
  der Liste „Ausdrücklich NICHT“ aus (Lastenheft sticht Spezifikation). Der Widerspruch ist benannt, er hat aber keinen
  Träger, der ihn trägt (MEDIUM-2).

## Findings

### MEDIUM-1 — DoD-Zeile B sagt „im Wortlaut der Freigabe“, der Text geht darüber hinaus

- `quelle`: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j);
  Plan §2 (DoD B) und §1 („Ausdrücklich NICHT“: jede weitere Zusage braucht ihre eigene Freigabe)
- `befund`: B1 ist ein Negativ-Kriterium. Das Lastenheft trägt zusätzlich eine Zusage im Fließtext mit Verweis auf
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  k) und im Kriterium „eindeutige Fehlerkennung“ und „auditiert“. Der Fließtext-Satz ist nötig, damit das
  Kriterium einen Gegenstand hat, und sein Maßstab „eigene Person“ ist der bestehende (
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  k) steht in Dutzenden Zusagen). „Eindeutige Fehlerkennung“ und „auditiert“ entsprechen dem Nachbarkriterium
  „Aufheben und
  Entfernen ohne Berechtigung“ und sind kein neuer Maßstab, aber zwei prüfbare Zutaten, die die Freigabe nicht nennt.
  Die Abweichung ist offen gelegt (`LF-127-2` in §6 und Roadmap) und erweitert die Zusage in der Sache nicht über
  „eigene Person“ hinaus; das genügt als Ausgang der Lesart-Frage, nicht als Haken „im Wortlaut“.
- `folge`: DoD-Zeile B trägt das Häkchen ohne Hinweis auf `LF-127-2`; die Zeile ist mit der Abweichung zu lesen. Die
  Closure-Notiz nennt die Antwort des Operators zu `LF-127-2`, bevor die Zeile als bestätigt gilt. Ein Teil der
  Zutaten bleibt ungefragt, solange der Operator nicht antwortet (Lastenheft ist Draft, kein Change Request nötig).
- `klasse`: DoD-Zeile behauptet mehr, als der Stand trägt

### MEDIUM-2 — A1 ist freigegeben, hat aber keinen Träger; die Folge hängt an offenen Fragen

- `quelle`: Plan §1 (A1 „folgt in einem Spezifikations-Commit nach ihm“), §2 (Closure nennt „Folge-Slice oder
  ‚keine‘“), `LF-127-4` in §6 und Roadmap; Modul 4 §Bedrohung, Grenze, Ausgang (Ausgang „offen“ = Slice in `open/`)
- `befund`: Der Operator hat A1 entschieden. `LF-127-4` macht den Nachzug von `SPEC-356` Nr. 3 f) (A1) und
  `SPEC-361` Nr. 6 (B1) abhängig von der Antwort zu `LF-127-1` bis `LF-127-3`, mit „keine Slice-Datei“. A1 und B1 sind
  aber entschieden und von den drei Fragen unabhängig. Der Plan lässt dafür „Folge-Slice oder ‚keine‘“ zu; „weiter
  offen ohne Slice“ ist keines von beiden. Folge: Die Spezifikation widerspricht dem Lastenheft (`SPEC-361` Nr. 6 gegen
  j)), und `THR-043` und die Bedrohung „Entknüpfen der eigenen Identität“ stehen ohne Slice in `open/`. Das Muster
  (Zeile in der Roadmap, keine Slice-Datei) trägt auch `LF-126-*` und `LF-128-*`; es entspricht aber nicht dem Maßstab
  von Modul 4.
- `folge`: Vor der Closure entweder ein Slice in `open/` für den entschiedenen Teil (A1, B1: `SPEC-356`, `SPEC-361`,
  `SPEC-362`, `SPEC-348`, `SEC-43`), oder die Closure begründet „keine“ mit dem Träger. Dann trennt `LF-127-4` den
  entschiedenen vom abhängigen Teil.
- `klasse`: freigegebene Teilentscheidung und Spec-Widerspruch ohne verbindlichen Träger

### MEDIUM-3 — Review und Zweitlesen nennen Commits, die nicht auf dem Hauptzweig liegen

- `quelle`: `AGENTS.md` §6 („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt …“, Durchsetzung:
  Review und Verifikation)
- `befund`: [Review-Report](2026-12-03-slice-127.md) nennt als Gegenstand `a8d0bbcf` und `54ef0022`; das
  [Zweitlesen](2026-12-03-slice-127-lastenheft-zweitlesen.md) nennt `a8d0bbcf`, `54ef0022` und `origin/slice-127`.
  Beide Commits liegen nach dem Rebase nicht auf `origin/main` (`git merge-base --is-ancestor` verneint); der Zweig
  trägt heute `715def2b` und `dab2b682`. Weder Vorgänger noch Dateiliste des Rebase stehen im Report. Der Inhalt ist
  gleich (siehe oben, Differenz für `spec/lastenheft.md` und die Slice-Datei leer), der Beleg ist es nur durch diesen
  Bericht. Das Zweitlesen liegt schon auf `origin/main` (`36bb5028`) und lässt sich nicht still ändern.
- `folge`: Der Review-Report trägt einen Vermerk `a8d0bbcf` → `715def2b`, `54ef0022` → `dab2b682`, oder der Planner
  nennt die Zuordnung in der Closure-Notiz. Für das Zweitlesen gilt der Vermerk dieses Berichts.
- `klasse`: Beleg mit Commit vor dem Rebase, Zuordnung fehlt

### LOW-1 — Findings des Zweitlesens ohne Ausgang, ein Verweis passt nicht

- `befund`: Die Roadmap-Zeilen ordnen Review und Zweitlesen so: `LF-127-1` (MEDIUM-1, LOW-1; M-1, M-2), `LF-127-2`
  (INFO-1, LOW-2; M-3), `LF-127-3` (MEDIUM-2, MEDIUM-3; M-4), `LF-127-4` (INFO-2). Ohne Ausgang bleiben Zweitlesen
  L-1 („trifft“ meint Wert oder Merkmal und Wert) und L-2 (Boundary „Entknüpfen und Entfernen“ nennt den Handelnden
  nicht); Review LOW-2 ist dasselbe wie L-2 und steht unter `LF-127-2`, dessen Text die Boundary nicht fragt. L-3
  (A1 ohne DoD-Zeile) ist MEDIUM-2, L-4 steht unter LOW-2 dieses Berichts, I-1 (Fehlerkennung bei zwei Verstößen)
  deckt `LF-127-2` nur halb.
- `folge`: `LF-127-2` und `LF-127-1` ergänzen die genannten Punkte, oder die Closure-Notiz benennt sie als „kein
  Befund“ mit Grund.
- `klasse`: Finding ohne Ausgang

### LOW-2 — Plan §3 sagt „Korrelationswert“, Lastenheft und §1 sagen „Korrelationsmerkmal“

- `befund`: Zeile 1 der Tabelle in §3 („A3: Begrenzung auf den Korrelationswert, den der Vermerk trifft“) ist nach
  dem Zweitlesen (L-4) unverändert. Die Wahl „Wert“ gegen „Merkmal“ ist genau die Frage von Zweitlesen L-1; der Plan
  entscheidet sie im Wortlaut ungefragt.
- `klasse`: Plan-Wortlaut weicht vom Lastenheft ab

## INFO

- **INFO-1 — DoD-Zeile „Review durchgeführt“ offen:** Reports liegen vor (Review, Zweitlesen); die Zeile ist
  konservativ nicht gesetzt. Setzen kann sie der Planner mit Verweis auf diese Reports und MEDIUM-3.
- **INFO-2 — `slice-148`:** frei (siehe oben). Mehrere Lesart-Fragen (`LF-126-*`, `LF-127-*`, `LF-128-*`) nennen
  „ab `slice-148`“; wer die erste Antwort bekommt, nimmt `slice-148`, die übrigen zählen weiter. Kein Befund.
- **INFO-3 — Nachweis der Entscheidung:** Die Freigabe („126–129, 131“, NATS, 2026-12-03) steht nur als Zusammenfassung
  in §4. Der Verifier hat keinen Zugriff auf die Nachricht; der Inhalt (A1 und A3, B1, Bump 0.96.0) stimmt mit dem
  Diff und der Kopf-Zeile überein.
- **INFO-4 — Anwenderdokumentation:** `docs/user/ziele-und-quellen.md` ist unbegrenzt wie das Glossar (Review INFO-2);
  Folge von `LF-127-1`.
- **INFO-5 — Grenzen dieses Laufs:** Durchstich-Targets nicht gefahren (kein Code im Diff); Rot-Beleg nach Modul 11
  entfällt, kein DoD-Punkt beruft sich auf einen Test.

## Geprüft, ohne Befund

- Kopf `0.96.0` (Entwurf, Datum 2026-12-03), Historienzeile mit
  Verweisliste
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
  und Spalte `—`; keine weitere Stelle pinnt `0.95.0`.
- Slice-Datei: §4 trägt die Entscheidung; §6 führt `LF-127-1` bis `LF-127-4` mit Ausgang „weiter offen“, Träger und
  Trigger; §7 steht auf „offen bis zur Closure“, keine Abschluss-Behauptung.
- Roadmap: vier Drift-Zeilen mit Datum, Verweis auf `LF-127-*` und Anlass; Link-Ziele lösen auf (d-check).
- Review-Report: Befunde aus Review MEDIUM-1 bis MEDIUM-3, LOW-1, INFO-1 und INFO-2 stehen als `LF-127-1` bis
  `LF-127-4`; keine ADR geändert,
  [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md)
  bleibt `Proposed`.
