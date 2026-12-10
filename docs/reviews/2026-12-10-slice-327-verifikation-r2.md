# Verifikation zu slice-327, zweite Runde — 2026-12-10

**Review-Art:** Nachverifikation gegen Definition of Done, Entscheidungen und Spezifikation.

**Gegenstand:** `slice-327`, Diff `33712e028..7a9817f52` auf dem Zweig `slice-327` (fünf Commits: `1a82663a8`,
`9f40e9670`, `d5d6e8a55`, `33033bba1`, `7a9817f52`). Vorlauf ist die erste Verifikation
(`2026-12-10-slice-327-verifikation.md`, Stand `33712e028`, Freigabe mit den Auflagen V-1 und V-2).

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-10.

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

- Erste Verifikation (V-1 bis V-5), die drei Code-Reviews `2026-12-10-slice-327-code.md`, `-code-r2.md` und
  `-code-r3.md` (F-1 bis F-14).
- Entscheid des Operators (aus dem Auftrag; auf `main` in `slice-328` unter „zu a)“ und „zu b)“ eingetragen,
  `04470b005`): `make durchstich-abdeckung` ist ein Diagnosewerkzeug ohne Pflichtlauf an der Closure nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3; das Abdeckungsziel misst
  allein die Unit-Tests; die Folge-ADR aus `slice-328` hält das fest.
- `slice-327` §1, §2 (unverändert im Diff), §3 „Einordnung“, §8; `SPEC-540` Anm. 9; Sensor-Dateien
  `durchstich-abdeckung.md` und `coverage-check.md`; Zeile von `make durchstich-abdeckung` in `harness/README.md`;
  `tools/repo/durchstich-abdeckung.sh` (im Diff unverändert, letzte Änderung `0999b2e7d`).
- **Eigene Läufe** in einem Wegwerf-Arbeitsbaum (`git worktree add --detach`) auf `7a9817f52`, Werkzeuge aus
  `.harness/state/bin` und `.harness/state/tools` kopiert, danach entfernt: `make durchstich` (Exit 0, 581 s,
  `durchstichTest` 365 Fälle), `make durchstich-keycloak` (Exit 0, 60 s, 13 Fälle), `make durchstich-ganzer-weg`
  (Exit 0, 52 s, 1 Fall), je ohne Fehlschlag, Fehler oder Auslassung in den JUnit-Berichten; danach kein Verzeichnis
  `build/durchstich-abdeckung/`. Dann `make gates` (Exit 0, 97 s; Stempel aus `9f40e9670` übernommen, zwei Einheiten
  in der Stichprobe `PASS`, `stempel-check` gültig, `contract-test` `PASS`); `git status` danach leer.
- Im Hauptarbeitsbaum: `tools/harness/working-tree-hash.sh` gleich `gates-passed.diffsha`, `gates-passed.head` gleich
  `7a9817f52`.

---

## Was der Diff ändert

| Commit | Dateien | Art |
|---|---|---|
| `1a82663a8` | `repo.mk` (Kommentar), `spec/specification.md`, beide Sensor-Dateien, Plan | Kommentar und Dokumente |
| `9f40e9670` | 63 Dateien unter `stempel/` | je Datei allein die Zeile `hash` |
| `d5d6e8a55`, `33033bba1`, `7a9817f52` | Reviews, `spec/specification.md`, Sensor-Datei, Plan | allein Markdown |

Die einzige Änderung außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und Markdown ist der Kommentar
in `repo.mk` Zeile 172 (Verweis auf [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
Nr. 4 gestrichen; keine Fortsetzungszeile, Rezept und Ordnungskante unverändert). Er macht den Durchstich-Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) dennoch nötig. Die Aussage
des Implementers (Durchstiche grün auf `9f40e9670`) war für den Verifier nicht einsehbar; er hat die drei Targets
deshalb selbst auf `7a9817f52` gefahren, alle drei Exit 0 (Eingangs-Kontext). Von `9f40e9670` bis `7a9817f52`
ändern sich allein Markdown-Dateien. `tools/repo/durchstich-abdeckung.sh` und `build-logic/` sind im Diff unverändert;
der Beleg des Berichts (`0999b2e7d`) passt weiter zum Code.

## Abgleich mit der Definition of Done

§2 ist im Diff unverändert. Je Punkt nach den Textänderungen:

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Target außerhalb von `make gates`, Agent, Auswertung, Exit 0/2, nie ein Bericht über einen roten Lauf | erfüllt | Code unverändert seit der ersten Verifikation (M0 bis M9 dort). `repo.mk` ändert allein den Kommentar; das Target bleibt außerhalb von `GATE_CHECKS`. |
| 2 — `SPEC-540` in §7; Zeile in `harness/README.md` unter den Werkzeugen | erfüllt | `SPEC-540` Anm. 9 Nr. 1, 7, 8 präzisiert ohne neue Zusage; Zeile in `harness/README.md` unverändert unter „Werkzeuge — … kein Gate“. Abgleich unten. |
| 3 — erster Bericht auf einem Stand von `main` als Beleg | erfüllt bis auf den Stand (V-1) | Beleg unverändert, Kopf `# stand 0999b2e7d… sauber`; `0999b2e7d` liegt weiter allein auf `slice-327`. |
| 4 — Mutationsproben je Liefer-Punkt | erfüllt, Grenze wie V-3 der ersten Runde | Tabelle in §3 unverändert. |
| `make gates` grün | erfüllt | eigener Lauf auf `7a9817f52`, Exit 0; Nachweis im Hauptarbeitsbaum gleich HEAD und Arbeitsbaum. |
| Review, Doku, Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten des Planners; drei Code-Reviews liegen unter `docs/reviews/`. |

Abgleich der DoD-Zeilen gegen „Benannt statt gebaut“, „Ausdrücklich NICHT“ und die Grenzen von `slice-320`: keine
Zeile sagt einen Wert je Target, einen Pflichtlauf des Werkzeugs oder eine Schwelle zu. Ohne Befund an der DoD.

## Übereinstimmung SPEC-540, Sensor-Doku, harness/README.md, Plan und Skript

| Aussage | `SPEC-540` Anm. 9 | Sensor-Datei | `harness/README.md` | Plan §3/§8 | Skript |
|---|---|---|---|---|---|
| kein Gate, keine Schwelle, nie gestempelt | Nr. 1 | Vertrag | „ohne Schwelle, nie gestempelt“ | §1, §3 | Kopf „Kein Gate“; einziger Vergleich „mehr als null gedeckt“ |
| ersetzt die drei Läufe nicht, fährt sie mit Agent | Nr. 1 (neu) | Vertrag | — | §3 Einordnung | fährt die drei Skripte mit `OPENIAM_DURCHSTICH_ABDECKUNG` |
| Diagnosewerkzeug ohne Pflichtlauf nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 | — (Prozess, nicht Technik) | Vertrag | — | §3 Einordnung | — |
| Exit 2 bei Aufruf mit Argument | Nr. 7 (neu) | Ausgänge (neu) | — | — | Zeile 32 `[ $# -eq 0 ] \|\| die` |
| übrige Exit-2-Zweige | Nr. 7 | Ausgänge | — | §3 Exit | Zeilen 39–55, 70–73, 85–92, 119, 121 |
| kein Wert je Target, keine Zeilen allein eines Targets | Nr. 8 | Grenze | — | §8 (angeglichen) | eine Auswertung über alle drei Messdateien |
| was der Bericht zeigt | Nr. 6: je Projekt Zahlen | „zeigt, welche Zeilen bisher allein die Durchstiche erreichen“ | — | — | `bericht.tsv`: Zählwerte je Modul, keine Zeilen (V-6) |

Die Einordnung nach Nr. 4 ist aus `repo.mk`, Sensor-Datei, Plan und Spezifikation entfernt; `git grep` findet zu
`make durchstich-abdeckung` keine Nennung von Nr. 4 oder „Messwerkzeug“ mehr. Der Satz zur Zeilenlänge ist aus beiden
Sensor-Dateien entfernt.

## Decken-Regel der Spezifikation

Die geänderten Zeilen von `SPEC-540` Anm. 9 Nr. 1, 7 und 8 nennen keine ADR, keinen Slice, keine Welle, keinen Commit,
auch nicht umschrieben; der Satz „ist offen und wird mit der Festlegung des Abdeckungsziels entschieden“ (F-9) ist
gestrichen und steht in keinem Zwischenstand mehr auf HEAD. Der Satz „Er ersetzt die Läufe der drei Targets nicht“
sagt eine Eigenschaft des Werkzeugs, keinen Planungsstand. Die Historie-Zeile vom 2026-12-10 deckt die Änderung.
Ohne Befund.

## Befunde der drei Code-Reviews und der ersten Verifikation

| Befund | Stand auf `7a9817f52` |
|---|---|
| F-1 (Nr.-4-Lesart) / V-2 | per Entscheid erledigt: Diagnosewerkzeug ohne Pflichtlauf; in Sensor-Datei und Plan §3, auf `main` in `slice-328` „zu b)“ als Vorgabe für die Folge-ADR. |
| F-2 / V-4 (§8 gegen „Benannt statt gebaut“) | behoben: §8 sagt, dass der Bericht die Zeilen allein von `make durchstich-ganzer-weg` nicht zeigt. |
| F-3 (Review-Regel der Zeilenlänge in Sensor-Dateien) | behoben, in beiden Dateien gestrichen. |
| F-4 / V-1 (Beleg-Commit nicht auf `main`) | offen, Auflage für den Merge (unten). |
| F-5 (keine wiederholbare Probe der Exit-2-Zweige) | unverändert, INFO; mit dem Entscheid „Diagnosewerkzeug“ ohne Folge für eine Closure. |
| F-6 (Rechnerpfad in `lauf.log`) | unverändert, INFO. |
| F-7 (Exit-Liste kürzer als das Skript) | behoben: „ein Aufruf mit Argument“ in `SPEC-540` Nr. 7 und in den Ausgängen der Sensor-Datei. |
| F-8 (Werkzeug in einem Hash-Eingang) | unverändert, INFO an den Architect von `slice-328`; der Diff belegt ihn erneut (Kommentar in `repo.mk` → 63 Stempel neu). |
| F-9 (Planungsstand in der Spezifikation) | behoben (`33033bba1`). |
| F-10, F-10 (Rest), F-12, F-14 (Pflichtlauf, Träger, Auslöser, Beleg-Form) | per Entscheid erledigt: ohne Pflichtlauf braucht es weder Träger in `implement-slice.md`/`close-welle.md` noch einen Auslöser oder eine Beleg-Form. |
| F-11 (Umfang „aller Module mit Durchstichen“ in §1) | offen; der Absatz ist der Merge-Konflikt mit `main` (unten). |
| F-13 (Herkunft über reportlokale Befundnummer) | weitgehend behoben: §3 nennt die Reports. Rest siehe V-7. |
| V-3, V-5 der ersten Runde | unverändert, INFO. |

## Plan gegen Code

| Plan | Code | Abweichung |
|---|---|---|
| §3 Datei-Tabelle `repo.mk` | Kommentar ohne Nr. 4 | — |
| §3 Einordnung (Diagnosewerkzeug) | Skript und Target ohne Bezug zu einer Closure | — |
| §3 Exit, `SPEC-540` Nr. 7 | Skript Zeile 32 ff. | — |
| `stempel/` | 63 Hash-Zeilen, Klassenzeilen und `ergebnis` gleich; eigener `make gates` übernimmt sie (AGENTS.md §3.8) | — |

## Befunde

| ID | Schwere | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW (Auflage) | Fortgeschrieben aus der ersten Runde. Beleg (`0999b2e7d`), Durchstiche und Gates liegen auf Commits allein des Zweigs. `main` steht auf `cbfd27d4b`; seit der Merge-Basis `f86cf6275` ändert `main` allein Dateien unter `docs/plan/planning/` (u. a. `slice-328` umbenannt und nach `in-progress/` bewegt), keinen Code. `git merge-tree --write-tree main slice-327` meldet genau einen Inhaltskonflikt: §1 von `slice-327`, Absatz „Der Bericht ist die Datengrundlage …“. Beim Merge zu tun: (a) Konflikt auflösen — Wortlaut des Zweigs mit dem Link auf den Pfad von `slice-328` auf `main` (oder nur die Kennung), damit F-11 mit entschieden ist; (b) `make docs-check` auf dem gemergten Stand (Verweise auf `slice-328` liefen über die Umbenennung); (c) `make gates` auf dem gemergten Stand; (d) die Closure nennt für Bericht, Durchstiche und Gates einen Commit auf `main` — mit Merge-Commit lösen `0999b2e7d` und `7a9817f52` dort auf; nach einem Rebase nennt sie den Vorgänger auf `main` und die Dateien bis zum belegten Stand (hier allein Markdown unter `docs/plan/planning/`) oder fährt die drei Durchstiche neu (AGENTS.md §6). | DoD 3, AGENTS.md §6, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | `docs/plan/adr/belege/0099/durchstiche/bericht.tsv` »# stand 0999b2e7d« |
| V-6 | LOW | Die Sensor-Datei sagt im Vertrag, der Lauf „zeigt, welche Zeilen bisher allein die Durchstiche erreichen“. `SPEC-540` Anm. 9 Nr. 6 und `bericht.tsv` liefern je Modul Zählwerte (gesamt, Durchstiche, `make test`, vereinigt); welche Zeilen es sind, nennt kein Ausgang, und „allein die Durchstiche“ ist nur als Differenz „vereinigt minus `make test`“ ablesbar. Dieselbe Klasse wie F-2/V-4: eine Zusage einer Eigenschaft, die der Lauf nicht hat. Der Wortlaut stammt aus der Vorgabe des Operators in `slice-328` auf `main`; die Folge-ADR sollte ihn nicht übernehmen. Richtig wäre etwa „zeigt je Modul, wie viele Zeilen bisher allein die Durchstiche erreichen“. | `SPEC-540` Anm. 9 Nr. 6 | `harness/sensors/durchstich-abdeckung.md` »Er zeigt, welche Zeilen bisher allein die Durchstiche erreichen« |
| V-7 | INFO | §3 „Einordnung“ führt als Herkunft „Reports `-code-r2.md` und `-r3.md`, Befunde F-1, F-10 und F-12“. F-1 ist im ersten Report (`2026-12-10-slice-327-code.md`) definiert; r2 und r3 zitieren ihn nur. Die Herkunft löst für F-1 erst über einen Umweg auf. | AGENTS.md §3.7 | slice-327 §3 »Befunde F-1, F-10 und F-12« |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Code im Diff | allein der Kommentar in `repo.mk`; Skript, `build-logic/`, `gradle.sh` unverändert. Ohne Befund. |
| Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | vom Verifier auf `7a9817f52` gefahren, drei Mal Exit 0. Ohne Befund (Merge-Stand: V-1). |
| `stempel/` (AGENTS.md §3.8) | nur Hash-Zeilen; eigener `make gates` übernimmt die Stempel auf gleichem Hash, Stichprobe `PASS`. Ohne Befund. |
| Decken-Regel | siehe oben. Ohne Befund. |
| Accepted-ADRs | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) im Diff unverändert. Ohne Befund. |
| Commits | jede Nachricht nennt `slice-327` und ADR-Kennungen, keine `SPEC-*`/`ARC-*`; kein `git mv`. Ohne Befund. |
| DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“ | keine Zeile sagt einen Wert je Target oder einen Pflichtlauf zu. Ohne Befund. |
| `make docs-check` | Exit 0 mit diesem Report. |

## Verdikt

**DoD-konform, Freigabe für die Closure bleibt bestehen, mit Auflage V-1.** Der Diff `33712e028..7a9817f52` ändert
keinen Code außer einem Kommentar in `repo.mk`; die drei Durchstiche und `make gates` liefen beim Verifier auf
`7a9817f52` mit Exit 0. `SPEC-540`, Sensor-Dateien, `harness/README.md`, Plan und Skript stimmen überein bis auf V-6.
Die Spezifikation hält die Decken-Regel. Die Befunde der drei Reviews sind behoben (F-2, F-3, F-7, F-9), per Entscheid
des Operators erledigt (F-1/V-2, F-10, F-12, F-14) oder INFO ohne Folge für die Closure (F-5, F-6, F-8); F-11 fällt
mit dem Merge-Konflikt. V-2 ist durch den Entscheid erledigt. V-6 vor der Closure oder mit der Folge-ADR von
`slice-328` korrigieren; V-7 ist INFO.
