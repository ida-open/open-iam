# Review-Report: slice-203 — Verifikation (Modul 11) — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 1, LOW 1, INFO 3.

Der Bericht folgt der Form von `review-report.template.md`. Die Datei `docs/reviews/` habe ich nicht angelegt, wie
angewiesen.

**Review-Art:** Verifikation (Modul 11): Bau gegen Plan, DoD und
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md). Das ist weder Review noch
Validierung.

**Rolle und Kontext:** Verifier, gleiche Maschine, anderer Kontext. Ich übernehme weder die Einschätzung des
Implementers noch die des Reviewers.

**Gegenstand:** `slice-203`, geprüfter Stand `origin/main` = `b65efdb2`. Bau-Commits: `a1cc45f8`, `82037842`, Stempel
`0af46391`/`4d67a285`, Plan-Belege `ad6b008c`, Nacharbeit `6af369f7`, `59031535`, Stempel `8dd095a8`/`b65efdb2`. Basis
ist der Review-Report `docs/reviews/2026-12-04-slice-203.md` (0 HIGH, 3 MEDIUM, 1 LOW, 3 INFO).

**Skill:** `.harness/skills/reviewer.md` (Urteilsgrundlage) · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

**Zitier-Form:** Kennung statt Adresse, Baseline-Stellen als Tag und Pfad (`v7.0.0` ·
`regelwerk/modul-11-verification.md`).

**Eingangs-Kontext:**

- Plan `slice-203` §1 bis §8, DoD §2, Belege des Implementers in §3
- [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) (Proposed, Variante C bzw.
  „Option D“ im ADR-Text), [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- `SPEC-513` Anm. 6, `SPEC-081`, `SPEC-299` Nr. 2, `SPEC-024`
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
- `AGENTS.md` §3.2, §3.3, §3.6, §3.7, §3.8, §4, §6
- Review-Report `slice-203`

Zu „Variante C“ aus dem Auftrag: Im ADR-Text heißt die gewählte Option D (Bericht im Test-Task schreiben, mit dem
Stempel ablegen, `contract-test` liest nur). Die ADR-Option C ist verworfen („Bericht aus dem Stempel rekonstruieren“).
Ich habe gegen den ADR-Inhalt geprüft, also gegen D.

**Eigene Läufe:** Alles lief im Wegwerf-Worktree `../open-iam-ver203` auf `b65efdb2`, ohne Docker und ohne `make gates`.
Der Worktree ist entfernt (`git worktree prune` ist durch). Im Hauptbaum habe ich kein Skript und keine Mutation
gefahren. Ein `git pull --ff-only` lief im Hauptbaum, weil der Worktree sonst `origin/main` nicht gehabt hätte. Es war
ein reiner Fast-Forward, und der Arbeitsbaum blieb sauber.

- **`make contract-test-probe`:** 29 Fälle, 0 anders
- **`make stempel-probe`:** 45 Fälle, 0 anders
- **`shellcheck` über `stempel.sh`, `contract-test.sh`, `gradle.sh`, `contract-test-probe.sh`, `stempel-probe.sh`:**
  Exit 0
- **`make docs-check`:** 1644 Dateien, 0 Befunde
- **`make stempel-check`:** Selbstprobe und Stempel gültig
- **M0: `make test` auf dem eingecheckten Stand:** 42 von 44 Einheiten übernommen, 2 Stichproben grün, 81 s Wanduhr.
  `git status` danach leer, die Stempel sind also konsistent. `contract-test.sh`: Exit 0, 458 Fälle, `herkunft` je Modul
  `uebernommen`, 0,085 s
- **M1: Hash in `stempel/test-blf-testing-jdk21` von Hand geändert und `.bericht.xml` von `open-iam-testing` gelöscht:**
  Beide Einheiten `gelaufen PASS`. Stempel und Berichte danach byte-gleich dem Eingecheckten. Die Stempel sind hier ohne
  Zutun wiederhergestellt
- **M2: `STICHPROBE=<beide Testkit-Einheiten>`, `.bericht.json` von `blf-testing` um ein Zeichen verändert und
  `.bericht.xml` von `open-iam-testing` verändert:** Je „Bericht weicht vom abgelegten ab“, Einheit `stichprobe FAIL`,
  Stempel und beide Berichtsdateien gelöscht, `make` Exit 1. `contract-test.sh` danach Exit 1
- **M3: roter Test im Testkit (`error("mutation")` in `ContractGateTest` von `blf-testing`, Bericht bereits
  geschrieben):** `make test` Exit 1. `herkunft` zeigt `gelaufen … FAIL`, `contract-test.sh` Exit 1 („Bericht PASS,
  Ergebnis einer Einheit nicht PASS“) und nicht Exit 2, obwohl der rote Lauf auch Stempel unbeteiligter Einheiten
  löschte. Die gelöschten Stempel sind das alte Verhalten der
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) für Gradle-Exit ≠ 0. `stempel.sh check` danach
  Exit 0
- **Mutation A an `stempel.sh`: `cmp` des JSON-Berichts in der Stichprobe abgeschaltet:** `stempel-probe` rot, 5 Fälle
- **Mutation B an `stempel.sh`: Kopfprüfung `bericht_pass` immer wahr:** `stempel-probe` rot, 5 Fälle
- **Mutation C an `stempel.sh`: `bericht_vorhanden` aus `plan` entfernt:** `stempel-probe` rot, 4 Fälle

Alle Mutationen sind zurückgenommen. Zu M3: Die Mutation prüft nur den Zweig „Bericht PASS, Einheit rot“. Ein roter Fall
im Bericht (`ergebnis FAIL`) deckt die Probe von `contract-test.sh` ab (Status FAIL, Exit 1).

---

## Findings

**V-1 · MEDIUM** — Beleg ohne Träger im Artefakt
- Quelle: [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a; `AGENTS.md` §6
  („Beleg mit Commit … nennt die Dateien, die sich bis zum belegten Stand ändern“)
- Pfad: Plan `slice-203` §3 · „Der Beleg steht nach, sobald der Coordinator ihn meldet“
- Befund: Der Durchstich-Beleg liegt in keinem Artefakt. Plan §3 sagt „vom Implementer nicht gefahren … Beleg steht
  nach, sobald der Coordinator ihn meldet“, und kein späterer Commit trägt ihn nach. Die Aussage, w1 habe die drei
  Durchstiche auf `bb3be955` gefahren, je Exit 0, ist eine Meldung außerhalb des Repos. Ich konnte sie ohne Docker nicht
  bestätigen, und der Auftrag schließt Docker aus. Der Beleg nennt einen Stand, der nicht der verifizierte ist: Zwischen
  `bb3be955` und `b65efdb2` ändern sich außerhalb von `docs/`, `stempel/` und Markdown `repo.mk` (neues Target
  `stempel-probe`), `tools/repo/stempel-probe.sh` und Quellen von `open-iam-testing` (slice-195). Nach
  `referenzanwendung/build.gradle.kts` hängt die Referenzanwendung nicht an den Testkit-Modulen. `gradle.sh` und
  `stempel.sh` stehen im Stand von `bb3be955`. Plausibel ist der Beleg also, geschlossen ist er nicht.
- Verifizierbar: nein (Durchstiche brauchen Docker und Netz, `make durchstich`, `make durchstich-keycloak`, `make
  durchstich-ganzer-weg`)

**V-2 · LOW** — Risikoausgang nennt Träger, der noch nicht existiert
- Quelle: `AGENTS.md` §6 (nie zwei Läufe in einer Arbeitskopie); `v7.0.0` · `regelwerk/modul-06-roadmap.md` §Das
  Beobachtungs-Register
- Pfad: Plan `slice-203` §6 · „Träger ist eine Beobachtung `BEO-ALL/ueberlappende-laeufe-in-einer-arbeitskopie`“
- Befund: Plan §6 benennt als Träger des offenen roten Laufs `BEO-ALL/ueberlappende-laeufe-in-einer-arbeitskopie`.
  Dieses Verzeichnis gibt es nicht, Evidence legt laut Plan der Planner bei der Closure an. Das ist der erwartete
  Zustand, aber noch nicht erfüllt. Das Register führt nahe Beobachtungen:
  `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` und `BEO-ALL/flackernder-fall-unter-last` (und
  `messung-unter-fremdlast`). Nach `v7.0.0` · `regelwerk/modul-06-roadmap.md` §Das Beobachtungs-Register gilt:
  vorhandene Kennung zitieren statt neu formulieren. Meine vier Läufe von `open-iam-testing` (M0, M1, M2, M3),
  nacheinander und nie überlappend, zeigten den roten Lauf nicht. Das stützt die Vermutung „Überlappung“, belegt sie
  nicht.
- Verifizierbar: nein

**V-3 · INFO** — Fitness-Tabelle nennt den haltenden Fall nicht
- Quelle: [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) §Fitness Function;
  Plan §3 Tabelle
- Pfad: `docs/plan/adr/0094-*.md` §Fitness Function · „Stempel-Prüfung nach
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) … `make stempel-check`“
- Befund: `make stempel-probe` ist ein neues Gate in `make gates` (`GATE_CHECKS += stempel-probe`, 7,6 s je Lauf,
  ungestempelt). Die DoD-Zeile nennt es korrekt. Es fehlt in der Datei-Tabelle von Plan §3 und in der
  Fitness-Function-Tabelle von [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).
  Diese nennt `make stempel-check` und `make gates` als Halter von Nr. 2 und Nr. 5, gehalten wird aber durch
  `stempel-probe`. [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ist
  `Proposed` und darf deshalb noch geschärft werden.
- Verifizierbar: ja (Lesen von ADR und `repo.mk`)

**V-4 · INFO** — keine Klasse (Stand vor der Closure)
- Quelle: Plan §2, §5, §7
- Pfad: Plan `slice-203` §7 · „offen bis zur Closure“
- Befund: Die DoD-Zeilen 2 bis 10 stehen auf `[ ]`, nur der Architect-Entscheid ist `[x]`. Das passt zum Zustand vor der
  Closure, der Planner hakt bei der Closure ab. Die Closure-Notiz (§7), die Messung dort und die Risiko-Ausgänge sind
  „offen bis zur Closure“.
- Verifizierbar: ja

**V-5 · INFO** — Zeilenlänge in Shell ohne Gate
- Quelle: Review F-7
- Pfad: `tools/repo/contract-test-probe.sh` · „von blf-testing; OHNE_DATEI nennt“ (190 Zeichen)
- Befund: Review-Finding F-7 (Zeilen über 120 Zeichen in `contract-test.sh` und `contract-test-probe.sh`, 10 Zeilen) ist
  unverändert. Der Implementer hat es nicht als eingearbeitet gemeldet, und es ist INFO ohne Gate.
- Verifizierbar: ja (`awk 'length>120'`)

---

## Abgleich der Prüfpunkte

**DoD je Zeile (Behauptung gegen Beleg):**

- **1 Architect-Entscheid ([ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und
  Spezifikation)** — Beleg: [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und
  Spec-Diff gelesen. Eingang des Hashes, Selbstprobe und Rotation sind benannt (ADR Nr. 1 und Nr. 5), die Spezifikation
  trägt sie; Ergebnis: erfüllt
- **2 Umsetzung: ein `make gates` bei gleichem Eingang fährt die Testkits nicht und schreibt
  `build/reports/contract-test/` mit Herkunft** — Beleg: M0 (`uebernommen`, `herkunft`, 0,085 s); Ergebnis: erfüllt
- **2 „jeder Fall FAIL oder ERROR und jede geänderte Eingabe fährt den Lauf voll“** — Beleg: M1 (Hash und Bericht), M3
  (roter Test), Probe-Fälle; Ergebnis: erfüllt. Der Eingang „Zeile in `blf-api`“ habe ich nicht selbst gefahren, nur den
  Eingang `stempel/`
- **2 „belegt durch `make contract-test-probe`, `make stempel-probe`, Mutationsprobe“** — Beleg: 29 und 45 Fälle grün,
  die Mutationen A bis C färben die Probe rot, M1 bis M3 bestätigen; Ergebnis: erfüllt. Review-F-3 ist behoben: Die DoD
  trennt jetzt die Zweige von `contract-test.sh` und von `stempel.sh`
- **3 Messung, Zeile in `harness/README.md` ohne Zahl, Doku** — Beleg: siehe Messung unten; die Closure-Notiz fehlt noch
  (V-4); Ergebnis: Plan-Seite erfüllt, Closure-Notiz offen
- **4 `make gates` grün** — Beleg: Ich habe `make gates` nicht gefahren. Die Teilgates `docs-check` und `stempel-check`
  und M0 sind grün, `architecture-check`, `solid-check` und `build-tools-verify` habe ich nicht gefahren. Die
  Commit-Folge (Stempel „des Laufs“ in `8dd095a8` und `b65efdb2`) deutet auf einen Lauf, die Aussage selbst belege ich
  nicht.; Ergebnis: nicht bestätigt, Behauptung des Implementers
- **5 bis 10** — Beleg: Review liegt vor; Closure, Register und Risiko-Ausgänge sind offen; Ergebnis: Closure-Aufgabe

**[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) (Proposed) konform
umgesetzt:**

- Nr. 1: keine neue Einheit, die Kennungen sind `test-<modul>-jdk<default>`. ✓
- Nr. 2: Berichtsdateien neben dem Stempel (`stempel/<Kennung>.bericht.json|xml`). Der Stempel bleibt vier Zeilen. Ein
  Stempel ohne beide Dateien passt nicht (M1 `gelaufen`), ein `PASS` ohne Bericht wird `ERROR`. ✓
- Nr. 3: `contract-test.sh` fährt nichts, liest die Berichte und `herkunft`, prüft den Hash der Zeile gegen den Stempel.
  Exit 2 bei fehlendem Bericht, fehlender oder ungültiger Zeile oder Hash-Abweichung. Exit 1 bei einem Ergebnis der
  Einheit außer `PASS`. ✓
- Nr. 5: Die Stichprobe vergleicht Byte für Byte und löscht Stempel und Berichtsdateien (M2). ✓
- Nr. 6 (Lockerung nach `AGENTS.md` §3.6):
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ist die verlangte ADR. Sie
  ist `Proposed`, Spezifikation, Code und Index wenden sie schon an (Review F-5, INFO). Das ist ein Prozessstand, kein
  Verstoß gegen die Hard Rule.

**Spec-Entscheid gegen Code:**

- `SPEC-513` Anm. 6 (Berichtsdateien, `ERROR` ohne Bericht, Byte-Vergleich in der Stichprobe, Befund in `check`) gegen
  `stempel.sh`: ✓
- `SPEC-081` („Ergebnis außer PASS → Exit 1 trotz Bericht PASS“, `herkunft`) gegen `contract-test.sh`: ✓
- `SPEC-299` Nr. 2 und `SPEC-024`: Text gelesen, keine Abweichung zu `gradle.sh` (Kommando `contract` entfernt) und
  `repo.mk` (Ordnungskante `contract-test: | test` bleibt).
- Die Gradle-Seite setzt `OPENIAM_CONTRACT_BERICHT` je Test-Task auf `<arbeit>/bericht` (`openiam.stempel.gradle.kts`),
  `stempel.sh` liest denselben Pfad. Die Kopplung ist in beiden Kommentaren genannt.
- Die Spezifikation nennt weiter „Das Release-Gate fährt seine Contract-Tests selbst“ (SPEC-513 Satz 7). Das ist ein
  Soll der Spec. Die Doku in `harness/README.md` und `docs/developer/bauen-und-testen.md` führt den Satz nicht mehr
  (Review F-4 behoben, im Repo kein Treffer mehr).

**Zusage nicht geschwächt:** Die Zusage hält in den vier Mutationen. Eine geänderte Eingabe oder ein manipulierter
Stempel lässt die Einheit fahren (M1). Ein von Hand geänderter Bericht fällt in der Stichprobe (M2), ein roter Fall oder
Test macht das Gate rot (M3). Die Schwelle (Fälle, Verletzungsproben, Status) ist unverändert. Offen bleiben nur die in
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) genannten akzeptierten
Negative: ein Bericht von Hand neben passendem Stempel bis zur Stichprobe, ein `contract-test.sh` ohne `make test`
davor, und das ungebaute Release-Gate.

**Review-Findings:** F-2 (stehende Fälle) und F-3 (DoD-Zeile) sind behoben, F-4 (Release-Gate-Satz) ist entfernt, F-6
(offener roter Lauf) steht jetzt in Plan §6. F-1 ist mit V-1 weiter offen. F-5 bleibt INFO, F-7 gleich (V-5).

**Messung im Plan:** ehrlich. Der Implementer markiert sie als Größenordnung bei Fremdlast, vorher 408 s, nachher 744 s
im ersten Volllauf (alle 44 Einheiten fahren, weil `stempel.sh` Eingang jeder Einheit ist), 611 s nach dem Rebase und 83
s bzw. 76 s mit Treffern. Mein Lauf von `make test` mit 42 von 44 Treffern war 81 s, und `contract-test.sh` allein 0,085
s. Das stützt „unter 0,1 s“ und die Größenordnung von 76 bis 83 s. Die Aussage „über die Zeit schneller“ hängt am ersten
Lauf nach dem Rahmenwechsel, der teurer ist (744 s gegen 408 s), und das nennt der Plan.

**Hard Rules:** §3.2 kein Treffer auf `@Suppress`, `noqa` oder `nolint` im Diff. §3.3 kein Move mit Inhalt in den
Commits des Slice (die `R…`-Renames im Diffbereich gehören zu anderen Slices). §3.6 durch
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) getragen. §3.7 keine Abweichung
der geänderten Kommentare gefunden (stichprobenhaft gelesen). §3.8 Stempel stammen von Läufen (M0 sauber, M1 stellt
Bytes wieder her). §4 keine Zahl in den Target-Zeilen von `make contract-test`, `make contract-test-probe`, `make
stempel-probe`. Die Zeilen sind im selben Commit wie die Umsetzung nachgezogen (`6af369f7` für `stempel-probe`).

**Teilablösung [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md):** korrekt vermerkt.
`docs/plan/adr/0070-*.md` und `0071-*.md` sind nicht verändert (Diff leer). Allein der ADR-Index trägt „Accepted, teils
abgelöst durch …“, und [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) hat die
Umfangstabelle mit Stellen und Ausgang. Keine Überschreibung einer Accepted-ADR.

**Commit-Texte:** keine `SPEC-*`- oder `ARC-*`-Kennung in den Commits des Slice.

## Negativbefunde

- **`tools/repo/stempel.sh` (`plan`, `abschluss`, `loeschen`, `check`):** geprüft, ohne Befund. Drei Mutationen wurden
  von `stempel-probe` rot gesehen
- **`tools/repo/contract-test.sh`:** geprüft, ohne Befund (Exit-Zweige M0, M3 und Probe)
- **`tools/repo/contract-test-probe.sh`, `tools/repo/stempel-probe.sh`:** geprüft, 29 und 45 Fälle grün, nur V-5 für
  Zeilenlänge
- **`tools/repo/gradle.sh`, `repo.mk`, `build-logic/…/openiam.stempel.gradle.kts`:** geprüft, ohne Befund (Diff gelesen)
- **`spec/specification.md` (Diff `74fa4a6e`):** geprüft, ohne Befund
- **`docs/plan/adr/0070`, `0071`:** geprüft, unverändert
- **`harness/README.md`, `docs/developer/bauen-und-testen.md`:** geprüft, ohne Befund (kein Release-Gate-Satz mehr,
  keine Zahl in Target-Zeilen)
- **`stempel/`:** geprüft, ohne Befund (§3.8)
- **`make docs-check`, `make stempel-check`, `shellcheck`:** grün
- **Durchstiche (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`):** nicht geprüft (Docker),
  siehe V-1
- **`make gates` gesamt, `architecture-check`, `solid-check`, Fixtures mit Docker:** nicht gefahren

## Summary

- **HIGH:** 0
- **MEDIUM:** 1
- **LOW:** 1
- **INFO:** 3

**Finding-Klassen dieses Laufs:** Beleg ohne Träger im Artefakt · Risikoausgang nennt Träger, der noch nicht existiert ·
Fitness-Tabelle nennt den haltenden Fall nicht · Zeilenlänge in Shell ohne Gate

## Verdikt

**Merge-blockierend:** nein für den Code. Dieser Stand setzt
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und die Spezifikation um und
hält die Zusage in meinen vier Mutationen. Zwei Zeilen schließen sich nur durch Belege:

- **V-1 (MEDIUM):** Der Durchstich-Beleg gehört in Plan §3 oder die Closure-Notiz. Er braucht Commit `bb3be955`, das
  Ergebnis je Target (Exit 0) und die Dateien bis zum verifizierten Stand (`repo.mk`, `tools/repo/stempel-probe.sh`,
  `harness/README.md`, Quellen von `open-iam-testing`). Die Begründung „kein Einfluss auf die Referenzanwendung“ sollte
  der Planner dazuschreiben. Die Läufe sind vom Operator oder von w1 zu bestätigen. Bis der Beleg im Artefakt steht, ist
  die DoD-Hälfte „Durchstiche“ nicht von mir bestätigt. Das ist keine DoD-Verletzung im Code, sondern ein offener Beleg.
  Der Slice darf erst nach V-1 nach `done/`.
- **DoD „`make gates` grün“:** bleibt Behauptung des Implementers, ich habe es nicht gefahren.

**Übergabe:** Alles geht an den Planner:

- V-1, V-2 und V-4 für die Closure-Notiz.
- V-2: Der Planner entscheidet, ob er `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` oder
  `flackernder-fall-unter-last` zitiert oder eine eigene Beobachtung anlegt. Das Verzeichnis
  `BEO-ALL/ueberlappende-laeufe-in-einer-arbeitskopie` gibt es bis dahin nicht.
- V-3 und V-5 als Hinweis an den Architect bzw. Implementer.

Die Teilablösungen von [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) sind korrekt vermerkt, und
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) braucht für die Annahme
(`Proposed` → `Accepted`) einen Beschluss außerhalb dieser Rolle. Der Plan trägt dafür keinen eigenen Punkt.