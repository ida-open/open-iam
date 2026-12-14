# Verifikations-Report: slice-413 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und die Hard Rules
(`AGENTS.md` §3.7, §3.8). Gefragt ist „Bauen wir es richtig?“, nicht das Review des Diffs (Report
`2026-12-14-slice-413-review.md`) und nicht „das Richtige?“ (Validator). Keine weitere Nachschau.

**Gegenstand:** slice-413, Zweig `slice-413`, Kopf `240d2d7e4`; `main` (`6aab53bbe`) ist enthalten, elf Commits vor
`main`, 16 Dateien im Diff.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, `git diff main...HEAD`. Läufe: fünf Mutationen in einer Wegwerfkopie des Kopfs
(`git worktree`, `:open-iam-identity:test` unter `systemd-run` mit `MemoryMax=8G` und `timeout`, Kopie danach entfernt).
Kein `make gates`, kein `make test`, kein `make stempel-check`, kein E2E-Target, kein Push.

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die Sensor-Datei.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| E2: `zone` fällt bei unbekannter Zone auf `UTC` zurück | rot: `IdentityViewGapsTest` Zeitzone |
| E3: `check(mac.size == 32)` entfällt | rot: `IdentityViewGapsTest` `mac` ohne 32 Bytes |
| E7: `takeIf { event.outcome == "EXECUTED" }` entfällt | rot: `ModuleCreationTest` abgewiesene Anlage |
| E8: Sperre `records.get(… REVISION_TABLE …, SHARED)` in `PrincipalRecords.lock` entfällt | rot: `IdentityViewGapsTest` `lockAssignments` |
| E8: `requireIdentityScope` in `PrincipalRecords.lock` entfällt | rot: derselbe Fall und `SamePersonTest` fremder Mandant |
| `git status` | sauber (vor diesem Report) |
| `.harness/state/gates-passed.head` und `.diffsha` | Kopf `240d2d7e4`; `.diffsha` gleich `working-tree-hash.sh` |
| Diff-Pfade außerhalb `open-iam-identity`, `spec/specification.md`, `docs/`, `stempel/` | keine |

Nicht nachgefahren: E1 und E4 (der Reviewer fuhr sie), E5 (Namen und zweite Bindung, vom Implementer rot gesehen),
E6; E2 nur in der Hälfte „unbekannte Zone“, nicht „Zeile fehlt“. Die Matrix habe ich nicht neu erzeugt.

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Je E1 bis E7 eine Entscheidung | erfüllt | E1, E4 Code (`RecordIdentityDirectory`, `PrincipalRecords.find`, nur `open-iam-identity`); E2, E3, E5, E6, E7 ein Satz in `SPEC-339` Nr. 2, `SPEC-346` Nr. 2 b), `SPEC-440` Nr. 6 j), `SPEC-356` Nr. 7, `SPEC-341` Nr. 3 b); E4 zusätzlich `SPEC-346` Nr. 3 g). Eine Historienzeile vom 2026-12-14 ohne ADR und Slice; kein Satz nennt ADR oder Slice (Decken-Regel, Diff gelesen) |
| 2 | Je Punkt ein Fall mit `@spec` und rot gesehene Mutation | erfüllt | 15 neue Tags im Diff, je E1 bis E7 mindestens einer (`DeletedIdentityTest`, `IdentityViewGapsTest`, `ModuleCreationTest`, `RecordSourceAttributesTest`); Mutationen: E2, E3, E7 von mir rot; E1, E4 vom Reviewer rot; E5, E6 laut Plan §3 rot, von mir nicht nachgefahren |
| 3 | E8: Sperre geteilt, anderer Mandant `ScopeViolation`, zwei Mutationen rot | erfüllt | Fall `lockAssignments sperrt den Zähler geteilt …` prüft `REVISION_TABLE` mit `LockMode.SHARED`, genau einen Aufruf, dann `ScopeViolation` ohne Aufruf; beide Mutationen von mir rot |
| 4 | Tags und Matrix | erfüllt, Matrix nicht neu gefahren | Matrix liegt in `240d2d7e4` nach dem Merge von `main`; die Zählung der Tags (`SPEC-346` +3, `-348` +2, `-338`, `-339`, `-340`, `-341`, `-356`, `-382`, `-440`, `-441` je +1, [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) +1) stimmt mit den 15 Tags im Diff überein |
| 5 | `make gates` grün; E2E bei Auslöser | erfüllt, nicht neu gefahren | Nachweis am Kopf (siehe Läufe); Diff berührt weder `referenzanwendung/`, noch `tools/repo/durchstich*`, `Makefile`, `repo.mk` oder ein Gate: kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, also kein E2E-Lauf. Stempel liegen nur als Lauf-Ergebnis im Diff (`AGENTS.md` §3.8), keiner von Hand erkennbar |
| 6 | Review und Verifikation, Closure-Notiz, Register | offen (Closure) | Review liegt, F-1 bis F-4 geschlossen; §7 des Plans leer; nichts unter `observations/` im Diff |
| 7 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | §6 nennt eines: Fälle außerhalb des Moduls. Vorschlag: entfallen (Plan §3 nennt `open-iam-access` und Referenzanwendung grün) |

**DoD gegen §1 „Ausdrücklich NICHT“ und Vorgänger:** Das Lastenheft ist unverändert (kein Diff); keine DoD-Zeile sagt
zu, was §1 ausschließt; `responsibility.lost` wurde nicht angefasst.

**Plan gegen Diff:** Erwartet und vorhanden: `open-iam-identity` (zwei Quelldateien, vier Testdateien), Sätze in
`spec/specification.md`, Matrix, Stempel, Plan, Review. Nicht erwartet und nicht vorhanden: Autorisierungsschritt,
Kompositionen, Referenzanwendung (die Rückführung nach §4 trat nicht ein).

---

## Befunde

Keine Verletzung von DoD, Plan, ADR oder Hard Rule am Code. Zwei Auflagen an die Closure.

**A-1 (Closure):** Plan §7 trägt die Closure-Notiz mit Steering-Loop-Lerneintrag und verankert Review und diesen
Report; das Beobachtungs-Register wird fortgeschrieben oder §7 nennt, dass nichts anfiel. Die Zeile „`make gates` auf
`main` grün“ (§5) bleibt Bedingung der Closure: Der Nachweis gilt dem Kopf; ein weiterer Merge von `main` ersetzt ihn.

**A-2 (Closure):** §6 bekommt für sein Risiko einen Ausgang (Vorschlag: entfallen, Beleg Plan §3).

---

## Folgepunkte beim Planner

- **F-5 des Reviews** (INFO): In `SPEC-339` Nr. 2 steht der neue Satz zur fehlenden oder unbekannten Zone vor dem
  alten Satz zur unbekannten Zone; die Reihenfolge der zwei Sätze ist Sache des Planners. Kein Code hängt daran.
- **Träger fehlt** für den Ausgang von `RecordDormancy.isDormant` und für `samePerson`, `belongsTo` und
  `identitiesOfActors` mit einem Principal ohne UTF-8-Form (`ACCESS_DENIED`): `SPEC-346` Nr. 3 g) nennt allein die
  Auflösung. Plan §3 führt es als Ist ohne Festlegung; kein Slice in `open/` führt den Gegenstand. Vorschlag aus dem
  Plan: ein Satz in `SPEC-346` Nr. 3 g) oder ein Folge-Slice des Architects.
- **Überlebende Mutationen** `source_id` der Verknüpfung und `columns` der Konfiguration in
  `RecordSourceAttributes.led`: durch Daten nicht erreichbar (beide Spalten im Schema `required`/`NOT NULL`), im Plan
  als akzeptiert benannt. Kein Fall, kein Träger nötig; bricht das Schema die Pflicht, ist es eine neue Frage.

---

## Verdikt

**Erfüllt mit Auflagen.** Der Code folgt der Spezifikation (E1, E4), die Sätze des Architects stehen ohne Verweis nach
unten, jeder Punkt E1 bis E8 hat einen getaggten Fall, und die von mir nachgefahrenen Mutationen (E2, E3, E7, zweimal
E8) färben je einen Fall rot. A-1 und A-2 setzt die Closure; F-5 und der fehlende Träger gehen an den Planner.
