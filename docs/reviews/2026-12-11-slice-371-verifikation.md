# Verifikation zu slice-371 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Modul 11). Die Frage ist
„Bauen wir es richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-371`, Zweig `slice-371`, Basis `c97ee46f0` (`main`), Commits `02fa85d7f` (Übergabe per
Argumentdatei), `faeea97b4` (Code-Review), `c37cbb3e7` (Befunde des Reviews), `96a88c346` (Stempel); verifizierter
Stand `96a88c346`.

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

- slice-371 §1 (Ziel, Befund, Optionen, Ausdrücklich NICHT), §2 (DoD), §3 (Ergänzung des Implementers und Ergebnisse),
  §4, §6.
- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md);
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel);
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) (Durchstiche).
- `SPEC-080`, `SPEC-081` (deterministische Exit-Codes; fehlende Tools gelten nicht als Erfolg), `SPEC-121` Nr. 4.
- AGENTS.md §3.1 (Inventar), §3.6 (keine Lockerung ohne ADR), §3.8 (Stempel), §4 (Sensor-Zeile im selben Commit).
- Code-Review vom 2026-12-11 (Datei `2026-12-11-slice-371-code.md` in diesem Verzeichnis): 1 LOW, 4 INFO, behoben bzw.
  übernommen in `c37cbb3e7`.
- Sensor-Belege des Implementers: §3 „Ergebnisse des Laufs“ (Vergleich der Berichte, Teil (4), zwei Gegenproben, Probe
  Leerraumzeichen), Stempel in `96a88c346`. Die Sensoren unten hat der Verifier selbst gefahren; keine Zahl aus §3 ist
  ungeprüft übernommen.

---

## Eigene Läufe

Strikt nacheinander. `make gates` und die Durchstiche im Arbeitsbaum `/Development/ida-open/open-iam-slice-371` unter
`systemd-run --user --scope -p MemoryMax=12G`, die Gegenproben in einer Wegwerfkopie
(`git worktree add --detach /Development/ida-open/open-iam-verify-371 96a88c346`, danach entfernt) je unter
`MemoryMax=6G`.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `96a88c346` | 0 | 68 s | — | `solid-check: Werkzeuge starten (893 Kotlin-, 4 Java-Dateien)`, 0 Befunde; `fixtures-solid-check` übernommen mit Hash `fbd19b60…`; zwei Stichproben `PASS`; `coverage-check` 22 Module, 0 unter der Untergrenze; kein Diff unter `stempel/`, also kein Stempel-Commit; `.harness/state/gates-passed.head` = `96a88c346` |
| `make durchstich` | `96a88c346` | 0 | 778 s | `durchstichTest` 432, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | beim Start lief ein fremder Keycloak-Lauf (`openiam-keycloak-2138109-…`) noch einige Minuten mit; siehe unten |
| `make durchstich-keycloak` | `96a88c346` | 0 | 74 s | `keycloakTest` 13, 0/0/0 | allein |
| `make durchstich-ganzer-weg` | `96a88c346` | 0 | 49 s | `ganzerWegTest` 1, 0/0/0 | allein |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`. Vor `make durchstich` wartete der
Verifier, bis ein fremder PostgreSQL-Durchstich fertig war. Zwischen dieser Prüfung und dem Start begann ein fremder
Keycloak-Lauf, den `docker ps` beim Start zeigte; die Compose-Projekte tragen je eigene Namen, beide Läufe blieben
unter zwei schweren Läufen, und `make durchstich` endete grün. Vor den beiden anderen Durchstichen zeigte `docker ps`
allein die Registry von k3d. Die Skripte entfernten ihre Container selbst; danach lief kein Container des Verifiers
mehr. Damit liegt der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) auf dem verifizierten
Stand vor.

## Gegenproben des Verifiers

Alle in der Wegwerfkopie am Stand `96a88c346`. Die alte Form ist `tools/repo/solid/pruefer/detekt/build.gradle.kts`
und `tools/repo/solid-check.sh` aus `c97ee46f0`.

| Nr. | Probe | Ergebnis |
|---|---|---|
| G1 | `tools/repo/solid-fixtures.sh` direkt (ohne `stempel.sh`, damit kein Stempel entsteht) | Exit 0 in 19 s: 19 Beispiele, 36 Befunde, Teil (4) mit 131307 Bytes und dem Befund von `H02`, alle Abweisungen vor den Werkzeugen. Bestätigt den übernommenen Stempel von `fixtures-solid-check` mit einem eigenen Lauf. |
| G2 | dasselbe mit `build.gradle.kts` in der alten Form | Exit 1; einzige Meldung: „Uebergabe ueber der Grenze (131307 Bytes): Exit 2, erwartet 1 mit dem Befund von H02“. Liefer-Punkt 1 ist rot ohne den Diff. |
| G3 | reale Prüfmenge unter der Wurzel `/Development/ida-open/open-iam-verify-371` (893 Kotlin-Pfade, alte Form 131322 Bytes, eigene Zählung wie `solid-check.sh`) | alte Form Exit 2 („A problem occurred starting process … java“, „der Lauf von Detekt und Konsist scheiterte“); neue Form Exit 0, 0 Befunde. Dieselbe Rechnung ergibt im Hauptklon 121499 und im Arbeitsbaum `open-iam-slice-371` 130429 Bytes, wie §3. |
| G4 | Vergleich der Berichte alt gegen neu, ganze Prüfmenge, Wurzel über die Verknüpfung `/Development/ida-open/v371` (kurz genug für die alte Form), `--heute 2026-12-11` | am Stand: beide Exit 0, 0 Befunde. Mit eingespielten Befunden (Kopien von `H01`, `H02`, `H04`, `S01` unter `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/…/verify371/`): beide Exit 1, dieselben vier Befunde (`MAX_CYCLOMATIC_COMPLEXITY`, `MAX_LINES_PER_FUNCTION`, `MAX_FUNCTIONS_PER_INTERFACE`, `SOLID-SUP-01`). stdout, `befunde.txt`, `solid-check.json`, `solid-check.xml`, `detekt.xml`, `suppression.txt` in beiden Paaren byteweise gleich (`cmp`). |
| G5 | eigene Probe Leerraum: `--quellen probe` mit `probe/a/H01_Komplexitaet.kt` und `probe/a b/H02_Funktionslaenge.kt`; der Teil vor dem Leerraum ist ein vorhandenes Verzeichnis | mit dem Gate: Exit 2 vor den Werkzeugen, „Kotlin-Pfad mit Leerraum: probe/a b/H02_Funktionslaenge.kt“. Ohne den Zweig `*[[:space:]]*.kt`: Exit 1, „Werkzeuge starten (2 Kotlin-, 0 Java-Dateien)“, aber nur der Befund von `H01` — der Befund von `H02` fehlt still. Fehlt das Verzeichnis vor dem Leerraum (`probe/c` statt `probe/a`), endet derselbe Lauf mit Exit 2 nach den Werkzeugen. |
| G6 | beide Muster `*[[:space:]]*` in `solid-check.sh` auf `*' '*` verengt, `solid-fixtures.sh` | Exit 1: „Kotlin-Pfad mit Tab“, „Kotlin-Pfad mit Wagenruecklauf“ und „Wurzel mit Tab“ rot. Die Fälle aus F-3 des Code-Reviews tragen. |

Nach jeder Probe war `git status --short` der Wegwerfkopie leer; Kopie und Verknüpfung sind entfernt.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Beispiel über 131072 Bytes in `make solid-fixtures`, gleicher Befund wie mit kurzer Eingabe, rot bei der alten Form | erfüllt | Teil (4) von `tools/repo/solid-fixtures.sh`: misst an der Liste von git 131307 Bytes, verlangt Exit 1 und genau die Befundzeile von `H02` aus Teil (1) mit langem Verzeichnis; G1 grün, G2 mit der alten Form rot allein in Teil (4); §3 nennt das Ergebnis |
| 2 — Befundmenge unverändert, Vergleich vor und nach dem Diff am selben Stand | erfüllt | G4 am Stand und mit eingespielten Befunden, sechs Berichte byteweise gleich; deckt sich mit §3 |
| 3 — `make gates` im Arbeitsbaum `open-iam-slice-371` grün „(heute dort rot, §1)“ | erfüllt, aber ohne Trennschärfe | Lauf oben Exit 0. Die Klammer trifft am Start-Stand nicht zu: 130429 Bytes liegen unter der Grenze, §3 sagt das selbst. Die Trennschärfe liefert G3 (eine Zeichenstelle mehr in der Wurzel: alt rot, neu grün). V-1 |
| `make gates` grün | erfüllt | Lauf oben; auf `main` nach dem Merge zu wiederholen (§5) |
| Review mit Report | erfüllt | Code-Review vom 2026-12-11, kein HIGH/MEDIUM; F-1 bis F-4 in `c37cbb3e7` umgesetzt (Sensor-Zeile, Kommentar `freeCompilerArgs`, Fälle Tab/`\r`/Wurzel mit Tab, Inventar `mkdir`/`cp`), F-5 ohne Aktion |
| Doku-Update Sensor, Zeilen in §Sensors, Stempel allein durch den Lauf | erfüllt | `harness/sensors/solid-check.md` und beide Zeilen in `harness/README.md` im Commit `02fa85d7f` bzw. `c37cbb3e7` mit dem Code; der Stempel `fbd19b60…` passt zu den Eingängen (`make gates` übernimmt ihn) und G1 reproduziert `PASS` |
| Closure-Notiz, Beobachtungs-Register, Ausgänge der Risiken, Paarungen der Welle | offen | Closure-Pflichten; Auflagen A-1 bis A-4 |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger.** Keine Zeile der DoD sagt zu, was §1 ausschließt:
Regeln, Schwellen und Ausnahmen bleiben (`git diff c97ee46f0 96a88c346` über `tools/repo/solid/detekt.yml`,
`tools/repo/solid/ausnahmen.txt`, `tools/repo/solid/pruefer/build.gradle.kts`, `tools/repo/gradle.sh`, `gradle/`,
`spec/` ist leer); die Auswahl der Prüfmenge in `tools/repo/solid-check.sh` ist unverändert, hinzugekommen sind allein
zwei Abweisungen vor den Werkzeugen; die Detekt-Version bleibt; `make architecture-check` ist unberührt. Der Fall „Pfad
mit `:`“ ist neu, die Abweisung selbst ist es nicht — ein Fall zu einer bestehenden Abweisung ist keine Änderung, die
§1 ausschließt. Ohne Befund an der DoD außer V-1.

## Entscheidungs-Konformität

| Entscheidung | Ergebnis |
|---|---|
| §1 Optionen, Wahl in §3 vor dem Code | Option (a) mit Beleg am gepinnten Werkzeug (`detekt-cli` `2.0.0-alpha.6`, JCommander 1.85, Expansion von `@datei` voreingestellt); keine andere Version, keine ADR nötig, keine Rückführung nach §4. Das Code-Review hat die Expansion am Artefakt nachgelesen; G1 bis G4 belegen sie am Lauf. |
| AGENTS.md §3.6, Gate nicht gelockert | eingehalten: gleiche Regeln, Schwellen, Ausnahmen und Prüfmenge (G4, leerer Diff oben). Neu ist Exit 2 für einen Kotlin-Pfad mit Leerraum und eine Wurzel mit `:` oder Leerraum; vorher lief das Gate dort. Das ist strenger, nicht lockerer: Statt eines Laufs, der mit der neuen Form still Eingaben verlöre (G5), endet das Gate mit `ERROR`. Auf `main` führt kein Kotlin-Pfad Leerraum (`git ls-files -co --exclude-standard -- '*.kt'`, 0 Treffer). |
| `SPEC-081`, `SPEC-121` Nr. 4 | eingehalten: jede neue Abweisung über `die`, Exit 2, `status` `ERROR` im JSON; kein neuer Weg zu Exit 0. |
| `SPEC-080` | unberührt; die Ausnahme-Fälle der Beispiele laufen in G1 unverändert. |
| AGENTS.md §3.1, Inventar | eingehalten: Teil (4) ruft `tar`, `ln`, `mkdir`, `cp`, `git`, `awk`, `sed`, `grep`, `tail`, `cmp`; jedes steht in einem Inventar, `make environment-check-repo` lief in `make gates` grün. Die Nutzer-Spalte nennt `tools/repo/solid-fixtures.sh` bei `tar`, `ln`, `mkdir`, `cp`. |
| AGENTS.md §3.8, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | eingehalten: Der Stempel-Commit `96a88c346` ändert allein den Hash; alle Dateien, die Teil (4) in seine Wurzel kopiert, stehen in `SATZ_EINGANG` von `fixtures-solid-check` (`tools/repo/stempel.sh`). |
| AGENTS.md §4, Zahlen in Sensor-Zeilen | eingehalten: „131072 Bytes“ hält das Skript als Konstante `grenze`. |
| Commits | ohne Struktur-ID, mit `slice-371` und der ADR-Kennung des Slice, Co-Author gesetzt. |

## Plan-vs-Code-Diff

| Plan §3 | Code | Abweichung |
|---|---|---|
| `build.gradle.kts`: Übergabe nach der Option, Kommentar zu `:` | Argumentdatei `eingaben.txt` im `temporaryDir`, `@<datei>` statt `--input <liste>`; Zeichenkette der Eingaben unverändert; Kommentar nennt Trennung an Leerraum, `#`, `freeCompilerArgs` und die Kopplung an `solid-check.sh` | keine |
| `solid-check.sh`: Exit 2 für Leerraum im Kotlin-Pfad und `:`/Leerraum in der Wurzel; `gradle.sh` unverändert | genau diese zwei Zweige; `gradle.sh` unverändert | keine |
| `solid-fixtures.sh`, `tools/repo/solid/fixtures/` | allein `solid-fixtures.sh` (Teil (4)); unter `fixtures/` keine Datei | der Plan nannte das Verzeichnis als möglichen Ort; die DoD lässt „ein Lauf in `make solid-fixtures`“ zu. Ohne Befund |
| Fälle laut §3: Pfad mit Leerraum, Pfad mit `:`, Wurzel mit Leerraum | dazu Tab und `\r` im Kotlin-Pfad, Wurzel mit Tab und Wurzel mit `:` | Erweiterung aus F-3 des Reviews, in §3 nachgetragen. Ohne Befund |
| Sensor-Beschreibung, `harness/README.md` §Sensors | beide nachgezogen; Exit-2-Gründe, Argumentdatei, Teil (4) und die verbleibenden Lücken (`\v`, `\f`, Datei, die Konsist nicht liest) stimmen mit den Skripten | keine |
| Inventar: `tar`, `ln` | dazu `mkdir`, `cp` (F-4) | ohne Befund |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Liefer-Punkt 3 setzt voraus, dass `make gates` im Arbeitsbaum `open-iam-slice-371` am Start-Stand rot war; dort lagen die Pfade bei 130429 Bytes, unter der Grenze. Der Punkt ist erfüllt, trennt aber alte und neue Form nicht; die Trennschärfe liegt in Liefer-Punkt 1 und in G3. | slice-371 §2 gegen §3 „Zählung am Start-Stand“ | Plan §2 · „`make gates` ist in einem Arbeitsbaum `/Development/ida-open/open-iam-slice-371` grün (heute dort rot, §1).“ | ja — Zählung wie `solid-check.sh` gegen die Wurzel | DoD-Punkt mit nicht zutreffender Vorbedingung |
| V-2 | INFO | Ob Detekt jede Datei der Liste liest, prüft das Gate nicht; für Konsist tut es das. Ohne die Abweisung von Leerraum verliert die neue Form einen Befund still (G5). Der Kommentar im Build nennt die Kopplung, die Abweisung trägt sie allein. | `SPEC-081` | `tools/repo/solid/pruefer/detekt/build.gradle.kts` · „Dass kein Pfad geteilt wird, haelt allein tools/repo/solid-check.sh“ | ja — G5 | Eingangsmenge eines Werkzeugs ungeprüft |

## Auflagen an die Closure

- **A-1** — §7 nennt zu Liefer-Punkt 3, dass seine Klammer am Start-Stand nicht zutraf (130429 Bytes), und verweist für
  die Trennschärfe auf Liefer-Punkt 1 und G3 dieses Berichts (V-1).
- **A-2** — §7 gibt den drei Risiken aus §6 je einen Ausgang: Vorabversion — entfallen (Expansion am Werkzeug belegt,
  G1 bis G4); Option (b)/(d) — entfallen (Option (a) gewählt, keine Restgrenze der Befehlszeile); andere Werkzeuge —
  mit dem Befund des Code-Reviews (Negativbefund „Andere Werkzeuge mit derselben Grenze“).
- **A-3** — Das Beobachtungs-Register wird fortgeschrieben oder §7 nennt den Ausgang ohne Beobachtung; §8 lässt offen,
  ob der Fund zu `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` zählt. V-2 ist ein Kandidat für eine eigene
  Beobachtung oder einen Slice in `open/`, nicht für §6.
- **A-4** — `make gates` auf `main` nach dem Merge (§5) und die Finding-Klassen von Review und Verifikation im
  Lerneintrag.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

## Verdikt

**DoD erfüllt, soweit sie vor der Closure prüfbar ist; Merge-blockierend: nein.** Belegt auf `96a88c346` sind
Liefer-Punkt 1 (Beispiel über der Grenze, rot mit der alten Form), Liefer-Punkt 2 (Berichte alt gegen neu byteweise
gleich, auch mit eingespielten Befunden), Liefer-Punkt 3 (`make gates` im Arbeitsbaum grün; Trennschärfe über G3,
V-1), die Doku und der Stempel aus einem Lauf, `make gates` und die drei Durchstiche. Das Gate ist nicht gelockert;
die neue Abweisung von Leerraum trägt allein, dass die Argumentdatei keine Eingabe still verliert (G5). Offen bleiben
die Closure-Pflichten in A-1 bis A-4.

**Übergabe:** an den Planner zur Closure. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht den Diff
gegen Plan und Hard Rules.
