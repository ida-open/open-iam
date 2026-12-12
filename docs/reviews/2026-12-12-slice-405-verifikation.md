# Verifikation: slice-405 — 2026-12-12

**Gegenstand:** slice-405, Zweig `slice-405`, Stand `ab164f8e5` (Basis `f9d4dd3ed`). `ab164f8e5` ändert gegenüber
`4f224eabc` allein `stempel/fixtures-umzugsbilanz`; die Nacharbeit des Reviews ist `4f224eabc`.

**Prüfgrundlage:** DoD und §3 des Plans, [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) mit den Stellen aus
`Schärft:` (`SPEC-544` Anm. 11, `SPEC-513` Anm. 6), Review von slice-405 (F-1 bis F-8),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `systemd-run --user --scope -p MemoryMax=4G` und `timeout`. Kein `make test`, kein `make gates`, keine
Durchstiche.

- `bash tools/repo/umzugsbilanz.sh` im Arbeitsbaum des Zweigs auf `ab164f8e5`: Exit 0. Referenz `main`, Basis
  `f9d4dd3ed` (`git merge-base HEAD main`), je 1969 Fälle in Basis und Arbeitsbaum, bilanzpflichtig 0, Befunde 0.
  JSON und JUnit XML liegen unter dem Berichtsverzeichnis und tragen `gate`, `status`, `referenz`, `basis`,
  `befunde`, `hinweise` und `bilanz`.
- `bash tools/repo/umzugsbilanz-fixtures.sh` auf `ab164f8e5`: Exit 0, 38 Beispiele, jeder Grund aus `--gruende` mit
  rotem Beispiel. Die Zahl 38 ist gleich der Zahl der Funktionen `b_*` in `beispiele.sh`.
- Mutationsprobe im Wegwerf-Arbeitsbaum `../open-iam-v405-mut` auf `ab164f8e5`, je Mutation eine Zeile des Gates,
  danach zurückgesetzt. Der Arbeitsbaum ist entfernt.

  - keine: Exit 0.
  - Ziel, Testmethode gilt immer als vorhanden: Exit 1; rot `b_testmethode_fehlt_ohne_annotation`,
    `b_rest_unaufgeloest`, `b_zwei_befunde_einer_zeile`.
  - Träger, Prüfung „nennt“ entfernt: Exit 1; rot `b_traeger_nennt_nicht`.
  - Träger, Prüfung `done/` entfernt: Exit 1; rot `b_traeger_abgeschlossen_und_fehlt`.
  - Träger, Prüfung auf den eigenen Plan entfernt: Exit 1; rot `b_traeger_selbst`.
  - Verbotene Wörter, `verboten()` immer falsch: Exit 1; rot `b_rest_leer_und_verboten`,
    `b_zwei_befunde_einer_zeile`.
  - Quellsatz, Paar nach Kennung statt nach Kennung und Ort: Exit 1; rot `b_wechsel_ohne_zeile`, `b_zwei_orte` u. a.
  - Konstruktor, `val`/`var` löscht die Klasse wieder: Exit 1; rot die Selbstprobe, damit jedes Beispiel.
  - Konstruktor wie oben, Selbstprobe abgeschaltet: Exit 1; rot `b_konstruktor` (`klasse-unerkannt`) und
    `b_selbstprobe`.
  - `--is-shallow-repository`, jede Antwort gilt: Exit 1; rot `b_flach_unbekannt`.

  Jede Mutation nennt den fehlenden Befund und, wo sie einen Grund ganz löscht, „Grund ohne rotes Beispiel“.
- Gegenprobe an den Merges im Wegwerf-Arbeitsbaum `../open-iam-v405-gp` (entfernt), Gate des Zweigs, Basis jeweils
  `HEAD^1`: slice-385 `d18fae611` 67, slice-387 `77f558cf2` 7, slice-397 `a89a7e13c` 1, slice-399 `d8bd41d84` 119
  bilanzpflichtige Paare, je Exit 1, alle Befunde `ohne-zeile`, kein Befund des Aufbaus. Gleich §7 des Plans.

## Belege des Implementers (gelesen)

- Ausgabe von `make gates` auf `4f224eabc`: ein Auszug von zwölf Zeilen mit `rc=0` und „exited with code 0“. Er nennt
  `umzugsbilanz: PASS`, die 38 Beispiele, `fixtures-umzugsbilanz gelaufen PASS (4b568fa7…)` und
  `stempel-check: Selbstprobe und Stempel gueltig`. Der Hash ist der in `stempel/fixtures-umzugsbilanz` auf
  `ab164f8e5`; die Eingänge des Satzes ändern sich nach `4f224eabc` nicht. Der Auszug nennt außerdem vier
  Einheiten mit ungültigem Stempel (V-1).
- `mut.log` (35 Beispiele, Stand vor dem Review) und `mut2.log` (38 Beispiele, Stand `4f224eabc`): stimmen mit den
  eigenen Läufen überein. Die eigene Probe auf `ab164f8e5` ersetzt sie als Beleg der DoD.

## Befunde des Reviews

- **F-1 behoben.** `if (klammer == wk) wartKlasse = ""`: `val`/`var` in der Klammer des Konstruktors lässt die
  Klasse stehen. Die Selbstprobe `Konstruktor.kt` führt `DTest(@TempDir val dir: Path, var n: Int = 0)` und
  `inner class Sub(val x: Int)` neben `ETest.e1`; Sollzeilen `DTest d1`, `M ETest e1` und `Sub e1`. `b_konstruktor`
  nennt den Wegfall von `Sub` „e1“ als `ohne-zeile` und schließt `klasse-unerkannt` aus. Selbstprobe und Beispiel
  fangen die Mutation je für sich.
- **F-2 behoben.** Grund `traeger-selbst` in `pruefe()` vor jeder anderen Träger-Prüfung, für Ziel und Rest.
  `b_traeger_selbst` erwartet `traeger-selbst` und `rest-unaufgeloest` mit dem Text `traeger-selbst: <plan>`. Die
  Mutation macht es rot.
- **F-3 behoben.** `SPEC-544` Anm. 11 Nr. 2: „ohne erkennbare Methode oder ohne umgebende Klasse“, mit Historienzeile
  ohne ADR- und Slice-Kennung.
- **F-4 behoben.** Der Trap gibt Exit 0 und 1 nur mit `ende=1` weiter, gesetzt unmittelbar vor `exit "$fehler"`;
  `fehler` ist 0 oder 1. Jeder frühere Abbruch endet mit 2. Kopf und Kommentar sagen dasselbe.
- **F-5 behoben, anders als vorgeschlagen.** Kein Mindeststand im Inventar, sondern Exit 2 bei jeder Antwort außer
  `true` und `false`. `b_flach_unbekannt` stellt das alte git nach, die Mutation macht es rot, die
  Sensor-Beschreibung nennt den Fall. Das reicht: Ein altes git wird rot statt still grün.
- **F-7 behoben.** §Grenze Nr. 6 der Sensor-Beschreibung nennt die Beispielbäume anderer Gates.
- **F-8 behoben.** Die Zeile in `harness/README.md` nennt die Basis (Vorfahr mit `main`, auf `main` `HEAD^1`).

**Abweichung zu F-2 (vom Auftraggeber angenommen):** `SPEC-544` Anm. 11 Nr. 3 b) sagt „ein Link auf einen anderen
Slice-Plan als den der Zeile“. Code und Spec stimmen überein. Der Vergleich `r == norm(plan)` normalisiert beide
Seiten, auch ein Selbstverweis über `../in-progress/` trifft. Im Rest folgt der Befund aus Nr. 3 c) („Formen …
*Träger*“) und Nr. 3 d) („Angabe des Rests, die nicht auflöst“). Den neuen Grund deckt Nr. 6 (die geschlossene
Menge führt das Skript) und Nr. 8 (`b_traeger_selbst` als sein rotes Beispiel).

## DoD

1. **`make umzugsbilanz` in `make gates` nach `SPEC-544`: erfüllt.** `GATE_CHECKS` in `repo.mk`; Zeile 797 des
   Gate-Auszugs; eigener Lauf Exit 0 mit JSON und XML. Basis, Erkennung, Tabelle und Exit belegen die 38 Beispiele
   und die Mutationsprobe. Messung in §7, Gegenprobe an vier Merges selbst wiederholt. Entscheidung a) ist
   umgesetzt: Das Skript kennt allein `--bericht` und `--gruende` und liest keine Konfiguration.
2. **`make umzugsbilanz-fixtures` mit Stempel, Matrix, Mutation, Satztabelle: erfüllt bis auf den Plan.** Satz in
   `SATZ_LAUF` und `SATZ_EINGANG`, vor `stempel-check` und nach `test`; Stempel `PASS` mit dem Hash des Laufs. Jede
   der vier verlangten Mutationen macht den Satz rot. Matrix und Satztabelle führen die drei neuen Beispiele und
   `traeger-selbst` nicht (Nachträge unten).
3. **Sensor-Beschreibung, `harness/README.md`, `repo.mk`, `implement-slice.md`: erfüllt.** Die Beschreibung trägt
   Vertrag, Beispiele und Grenze 1 bis 6; beide Zeilen stehen in §Sensors; beide Targets haben Hilfetexte; der
   Absatz in `.claude/commands/implement-slice.md` hat Anker, Durchsetzung und Auflösungs-Trigger.
4. **`make gates` grün: erfüllt.** Auszug Exit 0 auf `4f224eabc`; `ab164f8e5` fügt allein den Stempel dieses Laufs
   hinzu.
5. **Durchstiche und `make stempel-check` an der Closure: offen, Befund V-1.** Der Auszug nennt schon jetzt vier
   Integrations- und Generator-Einheiten ohne gültigen Stempel.
6. **Review: erfüllt.** `docs/reviews/2026-12-12-slice-405-review.md`.
7. **Closure-Notiz, Register, Risiken, Paarungen: offen.** Sache der Closure.

Abgleich der DoD mit „Ausdrücklich NICHT“ (§1): Keine Zeile der DoD sagt etwas zu, das dort ausgeschlossen ist. Zum
Diff siehe V-2.

## Befunde der Verifikation

### V-1 — Integrations- und Generator-Stempel ungültig (DoD 5)

`make stempel-check` nennt auf `4f224eabc` vier Einheiten ohne gültigen Stempel: `ddl-blf-persistence-postgresql`,
`integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21` und
`integration-open-iam-connector-keycloak-jdk21`. Ursache ist der Diff dieses Slice: Der Eingang dieser Einheiten
umfasst `tools/repo/stempel.sh` und `*.mk` (`stempel.sh`, Funktion der Integrations-Eingänge), und der Slice ändert
`stempel.sh` und `repo.mk`. Auf der Basis waren sie nicht betroffen: Die Stempel stammen aus `860f86a56`, und
zwischen ihm und `f9d4dd3ed` ändert sich keiner dieser Eingänge. Nach der Regel der Verifikation ist das ein Befund.
Er sperrt nicht die Arbeit am Code, aber die Closure: Vor dem Gang nach `main` läuft `make integration-test`
(Docker), und die Stempel, die der Lauf schreibt, werden committet. Danach belegt `make stempel-check`, dass keine
solche Einheit mehr genannt wird. Dasselbe trat bei slice-401 auf.

### V-2 — Stempel der Test-Einheiten im Diff trotz §1 (INFO)

§1 schließt „eine Änderung … an den Stempeln der Test-Einheiten“ aus. Der Diff ändert in 69 Dateien unter `stempel/`
allein die Zeile `hash`: alle Stempel `test-*` mit ihren `.abdeckung`, dazu `fixtures-architecture-check`,
`fixtures-solid-check` und `fixtures-coverage-check`. Ursache ist `tools/repo/stempel.sh` als Eingang jeder Einheit;
der Plan verlangt die Änderung an `stempel.sh` selbst. Die Stempel schrieb der Lauf von `make gates` (`AGENTS.md`
§3.8), kein `ergebnis` und kein Format ändert sich. Gemeint war in §1 die Mechanik der Stempel; das hält der Diff
ein. Die Closure nennt die Folge, damit der Ausschluss nicht als verletzt gelesen wird.

## Plan gegen Code

Die bekannte Lücke ist nicht die einzige Abweichung, aber die einzige im Gegenstand. Die übrigen betreffen die
Datei-Tabelle und den Ausschluss aus V-2. Der Code tut nichts, was der Plan nicht vorsieht, und der Plan nichts, was
der Code nicht tut. Nachzutragen an der Closure:

1. **§3 Matrix „Beispiele je Zelle“**, drei Zeilen:
   - `Ziel` · Träger ist der Plan der Zeile, im Ziel und im Rest · `b_traeger_selbst` · `traeger-selbst`,
     `rest-unaufgeloest` (3 b), c), d)).
   - `Quelltext` · Klassenkopf mit `val`/`var` im primären Konstruktor; innere Klasse mit Konstruktor neben einer
     Methode gleichen Namens der äußeren · `b_konstruktor` · Exit 1, `ohne-zeile` für `Sub` „e1“, kein
     `klasse-unerkannt` (2).
   - `Basis` · `git` antwortet auf `--is-shallow-repository` weder `true` noch `false` · `b_flach_unbekannt` ·
     Exit 2 (1).
2. **§3 Matrix, Zeile `Ziel | Träger offen …`:** „anderer Plan als der der Zeile“ ergänzen, wie `SPEC-544` Anm. 11
   Nr. 3 b).
3. **Satztabelle (§2):** Nr. 1 um `b_flach_unbekannt`, Nr. 2 um `b_konstruktor`; Nr. 7 nennt die Selbstprobe mit
   Konstruktor-Parametern und innerer Klasse (`Konstruktor.kt`).
4. **Zustandsraum (§2), wenn er Matrix und Satztabelle gleich halten soll:** Ziel „Träger ist der Plan der Zeile“,
   Basis „`git` ohne `--is-shallow-repository`“, Quelltext „Klassenkopf mit Konstruktor-Parametern“.
5. **§3 Datei-Tabelle:**
   - `spec/specification.md` §7, `SPEC-544` Anm. 11 Nr. 2 und Nr. 3 b), Nacharbeit des Reviews mit Historienzeile.
   - `stempel/test-*`, `stempel/*.abdeckung`, `stempel/fixtures-*`: neuer Hash durch den Lauf, Folge von `stempel.sh`
     als Eingang (V-2).
   - Die Stempel der Integrations- und Generator-Einheiten aus `make integration-test` (V-1).
6. **§7:** Mutationsprobe mit Stand und Ergebnis (DoD 2; diese Verifikation auf `ab164f8e5` oder ein Lauf der
   Closure), Exit und Commit der drei Durchstiche, der Lauf von `make integration-test` und `make stempel-check` ohne
   genannte Integrations- oder Generator-Einheit, die Finding-Klassen des Reviews.

## Verdikt

**DoD-konform bis auf die Closure-Pflichten; ADR und Spec gefolgt.** Das Gate und sein Fixture-Satz halten
`SPEC-544` Anm. 11 und [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md). Jede verlangte Mutation macht den Satz
rot, und die Gegenprobe an vier Merges trifft die Zählung des Plans. F-1 bis F-5, F-7 und F-8 sind behoben, und die
präzisierte Nr. 3 b) stimmt mit dem Code überein.

Offen für die Closure: V-1 (`make integration-test`, dann `make stempel-check` ohne Integrations- oder
Generator-Einheit), die Durchstiche, die Nachträge 1 bis 6 und V-2 als Satz in der Notiz. Keiner davon verlangt eine
Änderung am Code.
