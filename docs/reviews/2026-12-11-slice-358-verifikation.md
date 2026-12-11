# Verifikation zu slice-358 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Modul 11).

**Gegenstand:** `slice-358`, Zweig `slice-358`, Commits `fba2dfb40` (Satz in `SPEC-336` Nr. 1), `bf593ba2e`,
`b0e63675d`, `8277a5ec4`, `027633c16`, `d57bdfc65` (Code-Review); verifizierter Stand `d57bdfc65`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

**Eingangs-Kontext:** slice-358 §1 bis §3 und §6;
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `SPEC-336` Nr. 1 bis 3
und 5, `SPEC-123` a) und c); der Code-Review vom 2026-12-11 (Freigabe, 1 LOW, 1 INFO). Durchstiche wurden nicht
gefahren, sie laufen an der Closure.

---

## Eigene Läufe

| Nr. | Lauf | Stand | Ergebnis |
|---|---|---|---|
| G1 | `make gates` (`MemoryMax=12G`) | `d57bdfc65` | **Exit 2.** `docs-check-host` meldet einen Befund: `id-unlinked` in Zeile 63 von `docs/reviews/2026-12-11-slice-358-review.md`. |
| G2 | `make -k gates` | `d57bdfc65` | Bis auf `docs-check-host` alle Gates grün: Die Stempel der Test-Einheiten sind übernommen, Stichproben `PASS`. `coverage-check` meldet 22 Module, keines unter der Untergrenze; `blf-catalog` hat 1228/1350 Zeilen gedeckt (91,0 %, Untergrenze 90). `stempel-check` ist gültig, der Stempel-Diff leer. |
| G3 | Nachweis des Implementers `.harness/state/gates-passed.head` | — | `027633c16`, der Stand vor dem Commit des Review-Berichts. Rot wurde der Lauf erst durch `d57bdfc65`. |
| G4 | Mutation in einer Wegwerfkopie aus `git archive d57bdfc65`: `append(tx, scope, SYSTEM, …)` statt `actor` (Ist vor dem Slice), danach `tools/repo/gradle.sh test` | `d57bdfc65` | Exit 1, `:blf-catalog:test` mit 163 Fällen, 16 davon rot. Rot sind der Matrixfall `eine abgewiesene Uebergabe nennt changedBy …` und jeder Fall ungültiger Listen, der über `rejected` mit `officer` läuft. Das bestätigt die erste Zeile der Mutationstabelle in §3. Die Kopie ist entfernt. |

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1: Satz in `SPEC-336` Nr. 1 mit Historienzeile; eine ADR nur bei Architektur-Wirkung | erfüllt | `fba2dfb40` legt `actor`, `objectRef` (Version des weiter geltenden Stands, vor der ersten Übernahme 0), `reasonCode`, das fehlende `allowlistChange` und `PERSISTENCE_UNAVAILABLE` ohne Sperre fest. Die Historienzeile nennt weder ADR noch Slice noch Welle. Dass keine ADR nötig ist, begründet §3. Nr. 3 bleibt unverändert. |
| 2: Erfassung folgt dem Satz; Fälle für beide Felder, mit und ohne `changedBy`, vor und nach der ersten Übernahme, im Mandanten; jedes Feld einzeln mutiert | erfüllt | Der Hauptcode ändert genau die zwei Stellen aus §3. Der Matrixfall in `TenantAllowlistTest` deckt Z1 bis Z4, dazu `tenantId` und einen fremden Mandanten ohne Stand. `rejected` prüft `actor`, das ganze `objectRef` und `tenantId`. Der Fall zur gescheiterten Erfassung deckt Z5. `ALW-SC-06` prüft beide Geltungsräume, jede Prüfung mit eigener Verletzung in `DrivingViolationTest`. Die Mutationstabelle steht in §3, G4 bestätigt sie stichprobenhaft. |
| 3: `make gates` grün; Durchstiche an der Closure | **nicht erfüllt** auf `d57bdfc65` | Grün auf `027633c16` (G3). Rot auf dem verifizierten Stand allein durch den Review-Bericht (G1, V-1). Die Durchstiche sind fällig, weil sich Hauptcode ändert (A-2). |
| Review mit Report | erfüllt | Code-Review vom 2026-12-11. Seinen Befund `id-unlinked` trägt V-1. |
| Doku-Update bei Änderung eines öffentlichen Vertrags | offen | V-2 |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen | Closure-Pflichten, A-3 |

**DoD gegen „Ausdrücklich NICHT“:** Keine DoD-Zeile sagt etwas zu, das §1 ausschließt. Für die Abweisung gibt es
kein `allowlistChange`, und `blf-catalog` baut keine Installations-Allowlist; diese prüft allein der Testkit gegen
`MemoryAllowlist`, wie §3 Nr. 5 es vorsieht. Eine Prüfung, wer übergeben darf, gibt es nicht. Ohne Befund.

**Plan gegen Code:** Die Dateien und Änderungen stimmen mit der Datei-Tabelle in §3 überein. Zusätzlich gibt es
einen reinen Zeilenumbruch in slice-329 (`312a6d9e8`); er ändert keinen Inhalt.

## Findings

| ID | Kategorie | Befund | Pfad | Verifizierbar |
|---|---|---|---|---|
| V-1 | HIGH (blockiert) | `make gates` ist auf `d57bdfc65` rot. Der Review-Bericht nennt in Zeile 63 eine Lastenheft-Kennung ohne Link, und das Doku-Gate weist das als `id-unlinked` ab. Der Code ist davon nicht betroffen. | `docs/reviews/2026-12-11-slice-358-review.md:63` | ja, mit `make docs-check` |
| V-2 | LOW | Die Nutzer-Doku sagt: „Scheitert das Speichern, aktiviert diese Instanz dort nichts, bis eine Übergabe gelingt.“ `SPEC-336` Nr. 1 nimmt die nicht erfassbare Abweisung einer ungültigen Liste jetzt ausdrücklich aus. Wer den Satz auf jedes `PERSISTENCE_UNAVAILABLE` bezieht, liest eine Sperre heraus, die es nicht gibt. Der Plan sagt nicht, ob die Doku nachgezogen wird. | `docs/user/autorisierung-einrichten.md` · »Scheitert das Speichern, aktiviert diese Instanz dort nichts« | nein |

Der LOW-Befund des Code-Reviews (die 0 steht nicht in `SPEC-123` c)) bleibt LOW. Einen Widerspruch zu Spec, ADR
oder Lastenheft und falsches Verhalten habe ich nicht gefunden.

## Auflagen an die Closure

- **A-1:** V-1 beheben, also die Kennung in Zeile 63 des Review-Berichts verlinken. Danach `make gates` grün auf dem
  Stand, der nach `main` geht.
- **A-2:** Die drei Durchstiche (Nr. 3 a) der oben verlinkten Entscheidung) auf dem Endstand fahren. Die beiden
  neuen Fälle in
  `TenantAllowlistPostgresTest` müssen grün sein, und die Kette des Mandanten muss `OK` ohne Befund melden. Erst
  damit ist das Risiko aus §6 *entfallen*. Ebenfalls dort zu klären sind die **zwei roten Fälle von
  `NeuberechnungTest`** aus dem Mutationslauf (`PERSISTENCE_UNAVAILABLE` im Worker): Sind sie auf dem Endstand grün,
  nennt die Closure-Notiz die Ursache als Umgebung des Laufs. Sind sie rot, hält ein Befund die Closure an.
- **A-3:** §7 sagt zu V-2, ob die Nutzer-Doku nachgezogen wird, und gibt den Grund an. Die übrigen Closure-Pflichten
  sind die Closure-Notiz mit Lerneintrag, das Register (§8 nennt `BEO-ALL/tragende-stelle-ohne-fall` und
  `BEO-ALL/spec-luecke-ohne-traeger`) und der Ausgang des Risikos aus §6.

## Verdikt

**Inhaltlich erfüllt. Blockierend ist nur das rote `make gates` (V-1).** Die Liefer-Punkte 1 und 2 sind belegt: Der
Satz in `SPEC-336` Nr. 1 steht, der Code folgt ihm, die Fälle decken Z1 bis Z5 auf beiden Ebenen ab, und die
Mutation ist in G4 rot. Der Code ist auf `027633c16` gegen alle Gates grün. Nach A-1 und A-2 kann der Slice in die
Closure.

**Übergabe:** an den Planner zur Closure.
