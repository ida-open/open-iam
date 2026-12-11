# Verifikation zu slice-328 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation, mit Plan-vs-Code-Diff.

**Gegenstand:** `slice-328`, Diff `a450de2bc..981bf2c49` auf dem Zweig `slice-328` (Merge-Basis mit `main`
`a450de2bc`; 25 Commits). Netto berührt: [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) und
ADR-Index, Plan von `slice-328`, 24 offene Modul-Slices der Welle, Welle §5, `spec/specification.md`,
`harness/README.md`,
zwei Sensor-Dateien, `tools/repo/coverage-check.sh`, `tools/repo/coverage-fixtures.sh`, `tools/repo/stempel.sh`,
66 Dateien unter `stempel/`, vier Reviews.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

**Eingangs-Kontext**

- Plan `slice-328` §1 bis §6 (DoD in §2), [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md)
  (`Accepted` auf Entscheid des Operators),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 und Nr. 4, [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und
  Nr. 8.
- Die Reviews `2026-12-10-slice-328-adr.md`, `-r2.md`, `-r3.md` und `2026-12-11-slice-328-adr-r4.md`. Der Rückbau der
  Ausnahme für reine Test-Diffs samt Gate ist Entscheid des Operators und wird hier nicht neu bewertet; F-33 bis F-35
  der r4 sind hingenommen.
- `SPEC-537` Anm. 8 Nr. 6 und Nr. 9, `SPEC-538`, `SPEC-539`, Historie; AGENTS.md §3.5 bis §3.8, §4, §6.
- Sensor-Belege des Implementers: keine übergeben, §7 des Plans ist leer. Der Gate-Nachweis im Arbeitsbaum stand vor
  diesem Lauf auf `9f30c5be2`, nicht auf HEAD. Alle Sensoren unten hat der Verifier deshalb selbst gefahren.

---

## Eigene Läufe

Alle auf `981bf2c49` im Arbeitsbaum des Zweigs (sauber vor und nach jedem Lauf), strikt nacheinander, je unter
`systemd-run --user --scope -p MemoryMax=12G`.

| Lauf | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|
| `make gates` | 0 | — | — | Einheiten übernommen; Stichprobe `fixtures-coverage-check` und `test-blf-api-jdk25` je `PASS`; `coverage-check` 22 Module, 0 unter der Untergrenze, 21 Messdateien (alle Kennungen der echten Herkunft bestehen die neue Prüfung); `stempel-check` gültig; danach kein Diff unter `stempel/`; `.harness/state/gates-passed.head` = `981bf2c49` |
| `make durchstich` | 0 | 461 s | `durchstichTest` 365, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | 0 | 64 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | 0 | 56 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`. Kein Lauf rot, kein Neulauf. Die
Container haben die Skripte selbst entfernt; `docker ps -a` zeigt danach allein den fremden Container, der vorher lief.

**Mutationsproben** (eigene, in einer Kopie von `coverage-check.sh`, `coverage-fixtures.sh`, `stempel.sh` und den
Beispielquellen im Scratch-Verzeichnis, je ein Lauf von `coverage-fixtures.sh` unter `MemoryMax=4G`; die unveränderte
Kopie: Exit 0):

| Nr. | Mutation | Ergebnis (rote Fälle) |
|---|---|---|
| V1 | Aufruf `stempel.sh gemessen` in `coverage-check.sh` durch `true` ersetzt | rot: `fremde-einheit`, `falsches-jdk`, `default-statt-ziel`, `ohne-praefix`, `angehaengt`, `satz`, `ohne-ziel` |
| V2 | Prüfung gegen die Liste der Einheiten entfernt | rot: `gibtsnicht`, `test-durchstich` |
| V3 | Vergleich JDK gegen Ziel immer wahr | rot: `falsches-jdk`, `default-statt-ziel` |
| V4 | Anker `$` aus dem Muster der Kennung | rot: `angehaengt` |
| V5 | Zeile des Projekts in der Zieldatei übergangen | rot: `ziel-je-projekt`, `default-statt-ziel`, `relativ` |
| V6 | übergebene Zieldatei ignoriert | rot: `ziel-je-projekt`, `default-statt-ziel`, `ohne-ziel`, `relativ` |
| V7 | Exit 2 von `gemessen` angenommen | rot: `ohne-ziel` |

Die Fälle `ohne-zieldatei`, `ohne-einheiten` und beide `relativ-fehlt` macht die r3 (C8, C9) und die r4 (M2 bis M4,
N1 bis N5, F1) rot; jeder Fall des neuen Zweigs hat damit eine Mutation, die ihn rot macht. Grün bleibt allein C5/M1
(`grep -qxF` → `grep -qF`), äquivalent für die realen Kennungen (F-35, hingenommen).

## Was der Diff ändert

| Bereich | Netto gegen die Merge-Basis |
|---|---|
| `tools/repo/` | `coverage-check.sh`: Optionen `--einheiten`, `--jvm-ziele`; je Herkunftszeile `stempel.sh gemessen` (Exit 1 → Exit 2 des Gates „keine gemessene Einheit“, sonst Exit 2 „scheitert“) und Abgleich gegen `build/stempel/einheiten`; relative Optionspfade ab `$PWD`. `stempel.sh`: `gemessen` mit wählbarer Zieldatei und als Unterbefehl. `coverage-fixtures.sh`: eigene Liste der Einheiten und Zieldatei, 16 neue Fälle. |
| `repo.mk`, `.claude/`, `gradle/`, `build-logic/`, `tools/repo/durchstich-abdeckung.sh` | unverändert (das zurückgenommene Gate ist netto spurlos) |
| `spec/specification.md` | `SPEC-538`, `SPEC-539`, `SPEC-537` Anm. 8 Nr. 6 und Nr. 9, vier Historie-Zeilen |
| `docs/plan/adr/` | [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) neu (`Accepted`), Index: Zeile 0101 und Teilablösung bei 0071 |
| `harness/` | Zeilen von `make coverage-check`, `make coverage-fixtures`, `make durchstich-abdeckung` in §Sensors; beide Sensor-Dateien |
| `docs/plan/planning/` | Plan; 24 offene Modul-Slices; Welle §5 |
| `stempel/` | 66 Dateien, je allein die Zeile `hash`, in eigenen Commits (AGENTS.md §3.8); `make gates` auf HEAD schreibt nichts fort |

Der Diff ändert Dateien unter `tools/repo/`, die kein Markdown sind; der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist damit Pflicht. `repo.mk`
liegt netto nicht im Diff (das Gate `durchstich-kante-check` kam und ging wieder). Die drei Läufe oben sind der Beleg.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Folge-ADR `Accepted`, beantwortet a), b), d) für jedes Modul mit Hauptcode außer den Testkits, c) als Randbedingung; je Frage mindestens drei Wege mit Beleg aus dem Bericht von slice-327; je Modul die Bezugsgröße; Fitness Function | erfüllt | [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Status `Accepted`, Geschichte 2026-12-11. a) A1 bis A4, b) B1 bis B4, d) D1 bis D3, je mit Pro/Contra; Zahlen aus dem Bericht (`belege/0099/durchstiche/`) in der Tabelle des Kontexts für alle 20 Module mit Hauptcode außer den Testkits; Nr. 1 nennt die Bezugsgröße für jedes dieser Module, ausdrücklich auch die Adapter; c) als „Gesetzt“ in den Vorgaben, Nr. 2 nennt das Verhältnis der Untergrenzen zur Bezugsgröße. Fitness-Tabelle mit `make coverage-check`, `make coverage-fixtures`, `make stempel-check`, `make docs-check` und einer Zeile „Grenze, kein Gate“. Die Werte der Tabelle stimmen mit dem Bericht von `make coverage-check` dieses Laufs überein (etwa `blf-model` 78,2 %, `open-iam-domain` 73,6 %, `open-iam-identity` 9,6 %). |
| 2 — Spezifikation trägt die Entscheidung in `SPEC-537` bis `SPEC-539`, Historie; ADR-Index nennt die ADR | erfüllt | `SPEC-538`: „gemessen an der Zusammenführung der Messdateien aus `make test` … Tests mit Testumgebung zählen nicht, auch nicht vereinigt“. `SPEC-539`: „Ist ist dieselbe Größe wie beim Ziel nach SPEC-538“. Anm. 8 Nr. 6 (Exit 2) und Nr. 9 (Beispiele) decken sich mit dem Code und den Fällen. Vier Historie-Zeilen ohne ADR, Slice, Welle oder Commit (Decken-Regel; `git diff` der hinzugefügten Zeilen ohne Treffer auf `ADR-`, `slice-`, `wave-`). Index: Zeile 0101 `Accepted`, Zeile 0071 „teils abgelöst durch … und 0101“. |
| 3 — `make coverage-check` weist eine Kennung ab, die keine Einheit des letzten `make test` oder nicht auf dem Übersetzungsziel gemessen ist, Exit 2; Fälle in `make coverage-fixtures`, je eine Mutation, die sie rot macht; Sensor-Dateien und §Sensors nennen die Folge-ADR | erfüllt | Code siehe oben; Fälle laufen in `make gates` (Stichprobe `fixtures-coverage-check` `PASS`); Mutationen V1 bis V7 hier, C1 bis C10, S1 bis S7 (r3) und M2 bis M4, N1 bis N5, F1 (r4) machen jeden neuen Fall mindestens einmal rot. `harness/sensors/coverage-check.md` und `harness/sensors/durchstich-abdeckung.md` nennen [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md); die drei Zeilen in `harness/README.md` §Sensors führen sie in der Bindung (AGENTS.md §4: Zeile im selben Diff nachgezogen). |
| `make gates` grün | erfüllt | eigener Lauf auf `981bf2c49`, Exit 0 |
| Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | erfüllt auf dem Zweig | drei eigene Läufe auf `981bf2c49`, je Exit 0; für den Stand auf `main` siehe V-1 |
| Review | erfüllt | vier Design-Reviews; r4 „merge-blockierend“ wegen F-31 und F-32, beide in `a268a929c` behoben (unten) |
| Doku, Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten; §7 ist noch leer |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen von slice-327.** Keine DoD-Zeile sagt zu, was §1 ausschließt: Punkt 3
ist genau die in §1 ausgenommene Nachrüstung; keine Zeile verlangt die Ausnahme je JDBC-Klasse (§1: „gebaut wird sie
nicht hier“), eine andere Zahl als 80 %, Fälle für Module oder einen Pflichtlauf des Messlaufs. Die Grenze aus slice-327
(der Bericht nennt Zählwerte, keine Zeilen, V-6 dort) hält Nr. 4 der ADR („Zählwerte je Modul, keine Liste der
Zeilen“); zum Wortlaut im Kontext der ADR siehe H-1. Ohne Befund an der DoD.

## Entscheidungs-Konformität

| Entscheidung | Code und Dokumente |
|---|---|
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1, 2 | `SPEC-538`, `SPEC-539`; das Gate liest weiter allein die Herkunft aus `make test`, jetzt mit geprüfter Kennung |
| Nr. 4, 5 | `make durchstich-abdeckung` bleibt außerhalb von `GATE_CHECKS` (`repo.mk` unverändert); Sensor-Datei sagt „ohne Pflichtlauf“, „ersetzt die Pflichtläufe … nicht“; die DoD-Zeile der 23 offenen Modul-Slices nennt jetzt die drei Durchstiche nach Nr. 3 a) |
| Nr. 6 | `tools/repo/durchstich-abdeckung.sh`, `gradle/`, `build-logic/` unverändert |
| Nr. 7, 8 | slice-338 bis slice-341, slice-347 bis slice-350 und slice-353 mit Zeile `src/main/` und Testnaht; slice-351 und slice-352 ohne Naht und ohne Doubles von JDBC; slice-347 mit der Folgepflicht der Ausnahme je Klasse; `git grep "Doubles von JDBC"` in den offenen Slices trifft allein den erlaubten Bestandssatz in slice-347 (F-32 behoben) |
| Fitness Function „Stempel-Prüfung … nie gestempelt“ | `make stempel-check` grün; kein Stempel für den Messlauf unter `stempel/` |
| AGENTS.md §3.5 | keine `Accepted`-ADR inhaltlich geändert; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) unverändert |
| AGENTS.md §3.6 | keine Untergrenze und keine Schwelle geändert; Nr. 8 als Lockerung benannt, nicht gebaut |
| AGENTS.md §3.8 | Stempel allein in eigenen Commits nach den Code-Commits; der Lauf auf HEAD schreibt nichts fort |

F-31 der r4: `git grep "Pflicht-Durchstiche entfallen"` trifft auf dem Zweig allein noch `open/slice-329`; der Plan
überlässt slice-329 seinem eigenen Zweig. Behoben für die übrigen 23.

## Plan-vs-Code-Diff

| Plan §3 | Diff | Abweichung |
|---|---|---|
| neue ADR, Index | ja | — |
| `spec/specification.md` | ja | — |
| drei Skripte unter `tools/repo/` | ja | — |
| offene Modul-Slices: DoD-Zeile Durchstiche | 23 Dateien | — |
| offene Modul-Slices: JDBC-Rand | wie §3 aufgezählt | — |
| Welle §5 (abgeschnitten) | ja | — |
| `stempel/fixtures-coverage-check` | ja, dazu die Stempel der übrigen Einheiten (66 Dateien) | Folge des geänderten Kopfs von `stempel.sh` (Eingang jeder Einheit), Commit `272c47452`; nicht in §3 genannt, aber §3.8-konform |
| Sensor-Dateien, `harness/README.md` | ja | — |
| — | 24 Modul-Slices (slice-329 eingeschlossen): Satz zu `make durchstich-abdeckung` „je Modul, wie viele Zeilen … welche es sind, zeigt er nicht“ | **nicht im Plan**: §1 erlaubt „keine Änderung an den offenen Modul-Slices außer zwei Angleichungen“, §3 nennt keine dritte; slice-329 sollte allein sein eigener Zweig angleichen (V-2) |

## Auflagen

- **V-1 — Beleg auf `main` (Merge-Auflage).** `981bf2c49` liegt nicht auf `main`; `main` ist seit der Merge-Basis um
  34 Commits weiter, darunter der Merge von slice-300 mit Code, `spec/specification.md`, `harness/README.md`,
  `tools/repo/ports/signaturstand.txt` und Stempeln, und die Verschiebung von slice-329 nach `in-progress/`. Nach
  AGENTS.md §6 („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“) laufen nach dem Merge
  `make gates` und die drei Durchstiche auf dem Merge-Commit erneut, und die Closure-Notiz nennt diesen Commit. Beim
  Merge trifft die Änderung an `open/slice-329` auf dessen Verschiebung nach `in-progress/`; die Auflösung gehört auf
  den Pfad unter `in-progress/`.
- **V-2 — Plan nachziehen (vor der Closure).** §1 „Ausdrücklich NICHT“ und §3 nennen die dritte Änderung an den
  offenen Modul-Slices nicht: den Wortlaut zu `make durchstich-abdeckung` nach Nr. 4 der ADR (aus `684e00cac`, in
  24 Dateien, darunter slice-329). Entweder §1 und §3 nennen sie als dritte Angleichung mit Grund, oder sie wird
  zurückgenommen. Der Inhalt ist richtig (er setzt V-6 der Verifikation von slice-327 um); der Mangel ist allein, dass
  der Plan sie ausschließt.

## Hinweise

- **H-1.** Der Kontext der ADR gibt die Vorgabe des Operators wörtlich wieder: „Es zeigt, welche Zeilen bisher allein
  die Durchstiche erreichen“. Nr. 4 entscheidet richtig „Zählwerte je Modul, keine Liste der Zeilen“, und §1 des Plans
  verlangte, „welche Zeilen“ nicht zu übernehmen. Als Zitat einer Vorgabe ist es kein Widerspruch; nach `Accepted` nur
  per Folge-ADR zu ändern. Ohne Auflage.
- **H-2.** Auf `main` trägt `in-progress/slice-329` in der DoD weiter „Pflicht-Durchstiche entfallen für den reinen
  Test-Slice“, im Widerspruch zu [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 und
  zur eigenen Zeile weiter unten („Die Closure fährt die drei Durchstiche …“). Gegenstand des Zweigs von slice-329,
  nicht dieses Slice; an dessen Planner bzw. Verifier.
- **H-3.** Hingenommen laut Auftrag: F-33 (Trigger „parallel zum Review“ ohne Messort), F-34 (Bestand an
  Proxy-Doubles), F-35 (C5 äquivalent). Ohne neue Bewertung.
- **H-4.** Der Implementer hat keine Sensor-Belege übergeben; der Gate-Nachweis im Arbeitsbaum stand auf `9f30c5be2`.
  Alle Belege dieses Reports stammen aus eigenen Läufen. Die Closure-Notiz soll die Läufe mit Commit nennen (V-1).

## Verdikt

**DoD-konform auf dem Zweig: ja.** Die drei Liefer-Punkte sind erfüllt und belegt, `make gates` und die drei
Durchstiche sind auf `981bf2c49` grün. Die Entscheidungen der
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) sind im Diff umgesetzt,
und keine `Accepted`-ADR ist geändert.
**Freigabe mit Auflagen:** V-2 vor der Closure, V-1 mit dem Merge. Keine Auflage betrifft
den Code.

**Übergabe:** an den Planner (Plan-vs-Code-Diff, V-2) und an den Implementer (V-1). Der Report ersetzt kein Review.
