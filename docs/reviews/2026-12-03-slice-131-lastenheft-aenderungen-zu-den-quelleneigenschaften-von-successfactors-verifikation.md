# Review-Report: slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors — 2026-12-03

**Review-Art:** Plan (Verifikation, Modul 11: Zusage der DoD und des Plans gegen den Stand des Zweigs, nicht Review).

**Gegenstand:** `git diff origin/main...slice-131` (Zweig `slice-131`, HEAD eaf6a233, Basis d31055a7 = `origin/main`;
Lastenheft-Commit 0261acca, Slice und Roadmap 6364ba71 und 10435661, Review-Report f6b8841d und eaf6a233);
[LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b), c), e), Lastenheft 0.96.0
nach 0.97.0. Vier Dateien im Diff: `spec/lastenheft.md`, `docs/plan/planning/in-progress/roadmap.md`, der Slice, der
Review-Report; keine Datei außerhalb von `docs/` und `spec/`.

**Skill:** `.harness/skills/reviewer.md` @ Version 9 (Verifier-Rolle, Modul 11)
**Modell:** Sonnet 5.5 · **Datum:** 2026-12-03

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8). Der Verifier repariert nichts und liest den Diff nur, um
die Zusage der DoD zu bestätigen. Selbst gefahren: `make gates` (Exit 0, Arbeitsbaum danach sauber),
`.harness/state/bin/d-check` (1220 Dateien, 0 Befunde), `git merge-tree` gegen `origin/slice-129` (Konflikt),
Wortlaut-Abgleich Zeichen für Zeichen, Nummern-Prüfung (`uniq -d`). Nicht gefahren: die drei Durchstich-Targets; der
Diff ändert keine Datei außerhalb von `docs/` und `spec/`, die
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) dafür nennt.

**Eingangs-Kontext:**

- Slice `slice-131` (§1 O-1 bis O-3, §2 DoD, §4 Entscheidung, §6 Risiken, §7), Roadmap Drift-Log
- Review-Report und Zweitlesen zu `slice-131` (`docs/reviews/2026-12-03-slice-131-…`)
- [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)
- `SPEC-358` Nr. 1 (nur lesend), `v7.0.0` · `regelwerk/modul-11-verification.md`
- `AGENTS.md` (§3.3, §3.4, §3.5, §4, §6)

---

## Bestätigung der DoD (Behauptung gegen Beleg)

| DoD-Zeile (§2) | Haken | Befund der Verifikation |
|---|---|---|
| O-1 trägt Option 1 im Wortlaut | [x] | bestätigt: b) ist der Vorschlag Zeichen für Zeichen, nur umbrochen |
| O-2 trägt Option 1 im Wortlaut | [x] | bestätigt: e), Voraussetzung, wie der Vorschlag (Auswahl, Scheitern, Schutzschwellen) |
| O-3 trägt Option 1 im Wortlaut | [x] | bestätigt: c) trägt den Satz zur Zone der Installation, vor „Solange die Person“ |
| Kopf, Historie, keine Nennung von Slice, ADR, Spezifikation | [x] | bestätigt: 0.97.0, Zeile mit Datum; kein Treffer |
| `make docs-check` und `make gates` grün | [ ] | offen, zu Recht; Verifier fuhr `make gates`: Exit 0 |
| Review durchgeführt, Report liegt vor | [ ] | Report und Zweitlesen liegen vor; Haken steht Closure zu |
| Closure-Notiz mit Lerneintrag, Spec-Folge | [ ] | offen, §7 trägt „offen bis zur Closure“; ehrlich |
| Beobachtungs-Register fortgeschrieben | [ ] | offen; die Klassen des Reviews sind noch nicht eingetragen |
| Jedes Risiko aus §6 trägt einen Ausgang | [ ] | offen; eine Zeile trägt einen fraglichen Ausgang (F-1) |
| Drei Paarungen getragen von der Welle-Closure | [ ] | offen, Planner; kein Haken, kein Anspruch |

Die vier Liefer-Haken des Implementers tragen. Kein Haken steht ohne Beleg; die sechs offenen Zeilen sind nicht
abgehakt und nicht behauptet.

**Wortlaut gegen §1.** O-1 (b), O-3 (c) und O-2 (e) stimmen mit den Vorschlägen der Option 1 überein; nichts fehlt,
nichts Zusätzliches steht im Diff. **Kopf und Historie:** Kopf 0.97.0 (Vorgänger 0.96.0), Historienzeile mit Datum,
Änderung und Verweis „—“, wie die Nachbarn. **Decken-Regel:** kein Treffer für ADR, `SPEC-`, `ARC-`, `THR-`, Slice,
Welle oder Spezifikation in den hinzugefügten Lastenheft-Zeilen; die einzige Zeile über 120 Zeichen ist die
Historienzeile, wie alle früheren. **§3.3:** kein Move im Diff. **Commit-Betreffs:** keine Struktur-ID.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | §6 setzt die Versionskollision mit `origin/slice-129` (Kopf 0.97.0) auf „entfallen mit Reihenfolge“; sie besteht: `git merge-tree` meldet einen Konflikt in `spec/lastenheft.md`, und §4 („die Nummer legt der Koordinator fest“) und §6 („dieser Slice kommt zuerst“) sagen Verschiedenes. | Slice §2 („Jedes Risiko trägt einen Ausgang“), `AGENTS.md` §6; `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken | Slice §6 · „**Ausgang:** entfallen mit Reihenfolge: Dieser Slice kommt zuerst“ | ja — `git merge-tree HEAD origin/slice-129` | Ausgang eines Risikos gesetzt, bevor die Bedingung eintritt |
| V-2 | LOW | Review-Report und Zweitlesen nennen 717df6e9 und eec028ae; beide liegen auf keinem Zweig (vor dem Rebase). Der Review-Report ordnet sie 0261acca und 6364ba71 zu, das Zweitlesen (liegt auf `main`) nicht. Keiner nennt, nach `AGENTS.md` §6, den Vorgänger auf dem Hauptzweig und die Dateien. Auch die Ersatzhashes liegen nicht auf `main`. | `AGENTS.md` §6 („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“) | Review-Report · „Commits 717df6e9 und eec028ae, nach dem Rebase auf `main` 0261acca und 6364ba71“ | ja — `git branch -a --contains 717df6e9` ohne Treffer | Beleg nennt Commit ohne Hauptzweig-Anker |
| V-3 | LOW | Die Spezifikation widerspricht dem Lastenheft 0.97.0 bis zum Nachzug: `SPEC-358` Nr. 1 sagt „das Lastenheft nennt für den ‚Tag des Laufs‘ keine Zone“; der Träger `LF-131-4` hängt an der Antwort des Operators zu `LF-131-1` bis `LF-131-3`, obwohl diese Aussage von keiner Antwort abhängt. Der Nachzug gehört nach §1 nicht in diesen Slice. | [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c); Konfliktregel Lastenheft › Spezifikation | `spec/specification.md` · „Das Lastenheft nennt für den „Tag des Laufs“ keine Zone, allein die der Installation“ | ja — `grep 'keine Zone' spec/specification.md` | Aussage der Spezifikation überlebt die Entscheidung, die sie widerlegt |
| V-4 | INFO | Der Review-Report sagt im Verdikt, die Begründung sei „bei der Umsetzung auf die Vorlage ergänzt und vom Reviewer zu bestätigen“; die Bestätigung liegt nicht vor. Das Verdikt „nein“ trägt der Wortlaut der Freigabe; die Bestätigung bleibt dem Reviewer. | `v7.0.0` · `regelwerk/modul-08-agentenrollen.md` (Kein Self-Review) | Review-Report · „Diese Begründung ist bei der Umsetzung auf die Vorlage ergänzt“ | nein | Verdikt vom Implementer ergänzt, Bestätigung offen |
| V-5 | INFO | Aus dem Zweitlesen sind `L-2` (kurze Zeile „Zeitzone der Installation. Solange …“ nach dem Einschub) und der Rest von `L-3` (§1 „der Plan legt sie nicht fest“ neben §4 „0.97.0“) nicht behandelt; kein Gate-Verstoß, Stand 0.96.0 ist nachgezogen. | Zweitlesen L-2, L-3 | `spec/lastenheft.md` c); Slice §1 | nein | Befund ohne Ausgang |
| V-6 | INFO | Die Findings-Klassen aus Review und Zweitlesen (vier und weitere) stehen noch nicht im Beobachtungs-Register; `BEO-ALL/korrektur-erzeugt-neue-luecke` liegt im Umfeld (Slice §8). Das ist Closure-Arbeit und nicht abgehakt. | Slice §2 (Register), §7 | Slice §7 · „offen bis zur Closure“ | nein | Übergabe an die Closure offen |

## Behandlung der Findings aus Review und Zweitlesen

| Finding | Ausgang im Stand | Bestätigt |
|---|---|---|
| Review F-1, Zweitlesen M-1 | `LF-131-1` in Roadmap-Drift-Log und Slice §6, weiter offen | ja |
| Review F-2, Zweitlesen M-2, L-1 | `LF-131-2`, Drift-Log und §6 | ja |
| Review F-3, I-2, I-4, Zweitlesen M-3 | `LF-131-3`, Drift-Log und §6 | ja |
| Review F-4 | `LF-131-4`, Drift-Log und §6 (V-3) | ja |
| Review I-1, Zweitlesen M-4 | §6 trägt das Risiko; der Ausgang ist fraglich | V-1 |
| Zweitlesen L-2, L-3 | ohne Ausgang | V-5 |

Nummern: Jede der vier `LF-131-*` ist im Drift-Log einmal definiert (`uniq -d` über die Definitionsform: leer). Die
Nummern der Slice-Dateien sind nicht doppelt vergeben, soweit sie nicht archiviert sind; die höchste ist `slice-147`,
und die Zeile „ab `slice-148`“ in den vier Zeilen stimmt mit der Roadmap-Zeile zu `wave-002-ports` überein (kein
`slice-148` angelegt). Die Nachzug-Frage zu `spec/` ist mit V-3 beantwortet: nötig, nicht in diesem Slice, getragen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wortlaut O-1, O-2, O-3 gegen §1 | geprüft, ohne Befund |
| Kopf 0.97.0 und Historie | geprüft, ohne Befund (Kollision: V-1) |
| Decken-Regel im Lastenheft | geprüft, ohne Befund |
| `make gates` (Exit 0), `d-check` (0 Befunde) | geprüft, ohne Befund |
| DoD-Haken 1 bis 4 | geprüft, ohne Befund; Belege liegen vor |
| Durchstich-Targets | nicht verlangt (keine Datei außerhalb von `docs/` und `spec/`) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Ausgang eines Risikos gesetzt, bevor die Bedingung eintritt · Beleg nennt Commit ohne
Hauptzweig-Anker · Aussage der Spezifikation überlebt die Entscheidung, die sie widerlegt

## Verdikt

**Merge-blockierend:** nein für den Wortlaut und die vier Liefer-Haken: bestätigt. Der Slice ist noch nicht
abschlussreif: Die Zeilen der DoD ab `make gates` stehen offen und bleiben Closure; V-1 (Ausgang des Risikos) ist vor
der Closure zu berichtigen, und die Reihenfolge der Merges legt der Koordinator vor dem ersten fest.

**Übergabe:** Bericht und Findings gehen an den Planner. Der Verifier reparierte nichts. Dieser Report ist ein
**Lauf-Beleg** und ersetzt weder Review noch Closure.
