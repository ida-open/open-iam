# Review-Report: slice-005 — Nachschau — 2026-12-02

**Review-Art:** Code, kurzer Blick auf die Korrekturen nach dem Review
(`docs/reviews/2026-12-02-slice-005.md`); keine volle Runde. Die DoD ist nicht geprüft.
**Gegenstand:** slice-005, Diff `15c7f0f..5d68bc4` (neun Commits: `fa4e768`, `542a662`, `5234af2`, `a8015e9`,
`8abc97f`, `4bff9df`, `ac79adf`, `a55eca0`, `5d68bc4`); Stand `5d68bc4`.
**Skill:** `.harness/skills/reviewer.md` Version 7 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-02
**Eingangs-Kontext:** Befunde F-1 bis F-11 des Reviews; Meldung des Implementers zu A, slice-064, F-2 bis F-11;
`SPEC-080`, `SPEC-111`, `SPEC-513` Nr. 3; [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Konsequenzen,
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §3 und §5.
**Vorbehalt:** Reviewer im Auftrag von w1; w1 hat `tools/repo/stempel.sh` gebaut. Implementer war w2. Die Satzliste in
`stempel.sh` ist hier gegen `SPEC-513` Nr. 3 gelesen und durch einen ungestempelten Lauf belegt, nicht aus der
Erinnerung.
**Grenze dieses Blicks:** F-1 bis F-11 und was die Korrekturen neu öffnen; F-12 bis F-14 sind nicht nachgesehen.
`make gates` ist im Worktree nicht gefahren (`.harness/state` verweist auf den Hauptbaum); gefahren sind die Targets
unter §Proben. F-4 ist ohne leeren Cache nicht nachgeprobt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Ein `typealias` auf `Suppress` in Backticks (`` typealias Ruhe = `Suppress` `` oder `` kotlin.`Suppress` ``) wird nicht erkannt: `letzterName` liest den Rohtext der Typreferenz samt Backticks. `@Ruhe("UNCHECKED_CAST")` endet allein mit Exit 0. Der Compiler (`kotlin-compiler-embeddable` 2.4.21) wertet die Annotation als Unterdrückung: Die Warnung „unchecked cast“ entfällt, ebenso über `typealias Still = Suppress`. Die Sensor-Doku sagt `typealias` „auch in Ketten“ allgemein zu, §Grenze nennt nur den Alias außerhalb der Prüfmenge. | `SPEC-111` `SOLID-SUP-01`; `harness/sensors/solid-check.md` (Regeltabelle); Skill §MEDIUM „Wächter-Rand“ (Quoting) | `tools/repo/solid/pruefer/src/main/java/solid/Suppression.java` · `namen.contains(letzterName(r.getText()))` (Z. 100) | ja — Probe K2, K3 | Wächter-Zusage gilt am Rand nicht |
| N-2 | MEDIUM | Das Java-Muster sucht den Namen nur in den 200 Zeichen hinter `@`. Stehen zwischen `@` und `SuppressWarnings` mehr als 200 Zeichen Kommentar oder Leerraum (ein Blockkommentar mit 200 Punkten, oder 201 Leerzeilen), endet das Gate ohne Befund (Exit 0). Kommentar und Zeilenumbruch zwischen den Teilen sagt der Kopf zu; die Fenstergröße nennt weder er noch die Sensor-Doku. Die Prüfmenge führt heute keine Java-Datei. | `SPEC-111` `SOLID-SUP-01`; `harness/sensors/solid-check.md` (Regeltabelle, „mit Leerraum oder Zeilenumbruch zwischen den Teilen“); Skill §MEDIUM „Wächter-Rand“ (Muster) | `tools/repo/solid-check.sh` · `rest = substr(rein, i + 1, 200); gsub(/[ \t\r\n]+/, "", rest)` (Z. 214) | ja — Probe J2 | Wächter-Zusage gilt am Rand nicht |
| N-3 | LOW | Eine abgelaufene Ausnahme blockiert nicht, wenn eine gültige Ausnahme mit gleicher Regel und Datei daneben steht. Ohne Befund wird die Zeile 0 der abgelaufenen von der gültigen gedeckt und steht als `PASS` mit deren `exceptionId` im Bericht (Exit 0); mit Befund deckt die gültige ihn, die abgelaufene bleibt unsichtbar. Allein blockiert sie (Exit 1). Keine Schutzwirkung fällt aus, denn die gültige Ausnahme ist genehmigt. | `SPEC-080` („Eine abgelaufene … Ausnahme blockiert das Gate“); Korrektur F-7 | `tools/repo/solid-check.sh` · `cut -d'\|' -f1,2 "$arbeit/roh" \| grep -qxF -- "$regel\|$scope" \|\| printf '%s\|%s\|0\n'` (Z. 227) und die Schleife Z. 232–239 | ja — Probe A4, A5 | Zwei Lesarten einer Ausnahme-Regel |
| N-4 | LOW | `AUS-001` bis `AUS-007` haben die Datei als Geltungsbereich und decken bis 2027-03-31 jeden Befund ihrer Regel dort, auch einen neuen. slice-064 §1 sagt dagegen, neue Befunde nach dem Gate halte `make solid-check` selbst; für diese sechs Dateien gilt das bis zum Entfernen der Ausnahmen nicht. Die Sensor-Doku nennt die Reichweite („deckt jeden Befund ihrer Regel in ihrer Datei“), und der Operator hat „je Datei und Regel“ genehmigt. Ein neuer Befund in `OrderProcessor.kt` erscheint als `PASS AUS-005`. | `SPEC-080`; slice-064 §1; `harness/sensors/solid-check.md` §Ausnahmen | `docs/plan/planning/open/slice-064-bestand-unter-die-solid-schwellen.md` · „Neue Befunde, die nach dem Gate entstehen — sie hält `make solid-check` selbst.“ (Z. 44) | nein | Ausnahme deckt mehr als ihren Befund |
| N-5 | INFO | `compileOnly(libs.kotlin.compiler.embeddable)` hängt an der Katalogversion `kotlin` der Artefakte (2.4.21). Die Laufzeitversion bringt Konsist selbst mit (POM von `konsist` 0.18.1: `kotlin-compiler-embeddable` 2.4.21, Scope `runtime`). Heute sind beide gleich, wie der Kommentar sagt; ein Sprung von `kotlin` trennt sie, ohne dass eine Prüfung das meldet. Die Richtung ist sicher: Ohne Prüfsumme bricht `--dependency-verification strict` ab, ein Bruch der Signatur endet über `die` mit Exit 2. | Kopplung (`AGENTS.md` §3.7) | `tools/repo/solid/pruefer/build.gradle.kts` · „uebersetzt wird gegen dieselbe Version.“ (Z. 13 f.) | nein | — |

## Stand der Findings

| Befund der ersten Runde | Stand | Beleg |
|---|---|---|
| F-1 HIGH `solid-check` außerhalb von `make gates` ohne Träger | geschlossen; Rand N-4 | `repo.mk` Z. 95 `GATE_CHECKS += solid-check solid-fixtures`; `make -pn gates` zeigt `solid-check` in `GATE_CHECKS`. `tools/repo/solid/ausnahmen.txt` Z. 3–9. `make solid-check` Exit 0, 8 Befunde, alle `PASS` mit `exceptionId`. Die Entscheidung steht in Plan §3 mit Datum, Uhrzeit und Kanal, das Risiko in §6 mit Ausgang; slice-064 liegt in `open/`. Die Zeile „Rote Gates: keine“ in `harness/README.md` Z. 91 stimmt jetzt. Prüfung nach `SPEC-080`: unter Fragen Nr. 1 |
| F-2 MEDIUM Suppression an Accessor, Setter-Parameter, über `typealias`, an Ausdruck | geschlossen; neuer Rand N-1 | `Suppression.java` Z. 79–83 prüft jedes `KtAnnotationEntry` des Syntaxbaums, Z. 91–108 schließt Ketten von `typealias`; Fall `S06` (Z. 8, 9, 13, 16, 24) grün im ungestempelten Lauf. Eigene Mutation: unter Fragen Nr. 3 |
| F-3 MEDIUM vier Java-Formen ohne Befund | geschlossen; neuer Rand N-2 | `solid-check.sh` Z. 186–219, Vorlauf über Kommentar, Zeichenkette, Zeichen und Textblock; Fall `J02` meldet die vier Formen und `'"'`, schweigt in Zeichenkette und Textblock. §Grenze nennt Unicode-Escapes |
| F-4 MEDIUM Stempel verdeckt fehlendes Werkzeug | Wirkung auf `make gates` geschlossen; Frage an den Architect offen (übergeben) | `solid-check` läuft ungestempelt in `GATE_CHECKS` und fährt immer `gradle.sh solid` mit `--offline` und strikter Verifikation (`gradle.sh` Z. 136); ohne Cache endete es im Review mit Exit 2 (Probe P1), damit endet jetzt `make gates` mit Exit 2. `stempel.sh` ist unverändert (`git diff 15c7f0f..5d68bc4 -- tools/repo/stempel.sh` leer). Die Frage zu „Werkzeugzustand“ führen Plan §6 und Sensor-Doku Z. 38–41. Mit leerem Cache nicht nachgeprobt |
| F-5 LOW abgeschalteter Regelsatz `complexity` | geschlossen | `solid-check.sh` Z. 116 f.; Fall `'statt\|  active: true\|  active: false'` in `faelle_konfig`; ungestempelter Lauf „10 Konfigurationsfaelle … Exit 2 vor den Werkzeugen“ |
| F-6 LOW Messweise von `LongMethod`/`LargeClass` nicht benannt | geschlossen | Sensor-Doku Z. 48 f. „ohne Leer- und Kommentarzeilen“; Fall `H05`. Probe L1, L2 belegt dasselbe für `LargeClass` |
| F-7 LOW abgelaufene Ausnahme ohne Befund blockiert nicht | geschlossen; Rand N-3 | `solid-check.sh` Z. 225–228; Fall `A03` (`FAIL` mit Zeile 0 und `A-OHNE-BEFUND`); Probe A5: allein Exit 1 |
| F-8 LOW sechs Exit-2-Pfade ohne Fall | teilweise | Mit Fall: `includes`, `allowedFunctionsPerFile`/`-Object`/`-Enum` (`solid-fixtures.sh` Z. 42–46), Prüfmenge allein aus Java und fremde Regel `MagicNumber` (Z. 120–132). Ohne Fall, in der Sensor-Doku Z. 75–77 benannt: Pfad mit `:` und eine Datei, die Konsist nicht liest. Das genügt dem Anker „Fall oder benannte Grenze“ |
| F-9 LOW Bestandszahl ohne Prüfung | geschlossen | „acht Befunde“ aus der Werkzeug-Tabelle von `harness/README.md` entfernt; die Sensor-Doku Z. 20 f. nennt keine Zahl. Plan §3 nennt die acht Stellen in Vergangenheit („überschritt beim Bau“), slice-064 §3 die Messwerte als Plan |
| F-10 LOW Plan §6 sagt JUnit, Code fährt `JavaExec` | geschlossen | Plan §6, viertes Risiko: „Konsist läuft als Programm über `JavaExec`“ |
| F-11 INFO `rm` und `sort` ohne Exit 2 | geschlossen | `solid-check.sh` Z. 75 `rm -rf "$bericht" \|\| die`, Z. 229 `sort … >"$arbeit/roh.sortiert" \|\| die "sort scheitert"` |

## Zu den Fragen des Auftrags

1. **Die sieben Ausnahmen gegen `SPEC-080`.** Jede Zeile trägt acht nicht leere Felder in der Reihenfolge des
   Vertrags. `owner` und `approvedBy` nennen `operator`, wie die Entscheidung des Operators es vorsieht. `expiresAt` ist
   2027-03-31 (gültiger Tag), `reviewIssue` ist `slice-064`, `rationale` lautet „Bestand vor dem Gate, Umbau in
   slice-064“. Jede Ausnahme trägt im Lauf mindestens einen Befund, keine steht ohne: `AUS-001` `PostgresStores.kt:195`
   Länge, `AUS-002` `RuleChecker.kt:119`, `AUS-003` `JsonReader.kt:138`, `AUS-004` `RulePackage.kt:187` und `:275`
   (zwei Befunde, eine Regel, eine Datei), `AUS-005` `OrderProcessor.kt:120`, `AUS-006` und `AUS-007`
   `Steuerung.kt:145` (Komplexität bzw. Länge). Regel und Datei stimmen je mit dem Befund überein, keine Ausnahme nennt
   `SOLID-SUP-01`. Über die heutigen Befunde hinaus deckt jede Ausnahme jeden künftigen Befund ihrer Regel in ihrer
   Datei. Das ist die genehmigte und benannte Reichweite; widersprochen wird ihr nur in slice-064 §1 (N-4).
2. **`kotlin-compiler-embeddable` ohne neue Prüfsummen.** Stimmt.
   `tools/repo/solid/pruefer/gradle/verification-metadata.xml` und `gradle/verification-metadata.xml` sind im Diff
   unverändert (letzte Änderung `187ee67`). Die Prüfsummen von `kotlin-compiler-embeddable` 2.4.21 und seinen
   Abhängigkeiten zur Übersetzung standen schon in der Datei des Prüfers
   (Z. 326–333; `kotlin-stdlib`, `kotlin-script-runtime`, `kotlin-daemon-embeddable`, `kotlin-reflect` 1.6.10,
   `kotlinx-coroutines-core-jvm` 1.8.0, `annotations` 13.0), weil Konsist und Detekt sie zur Laufzeit bringen.
   Im frischen Worktree übersetzte `make solid-check` `Suppression.class` mit `--offline` und
   `--dependency-verification strict` (`gradle.sh` Z. 136) ohne Abweichung. `make gates` holt nichts; die neue
   Katalogzeile nutzt allein der Prüfer. Rest: N-5.
3. **Eigene Mutationen.** F-2: Annotation an Typparameter, mit `@param:` am Konstruktorparameter, an einem Lambda, in
   Typposition, in Backticks `` @`Suppress` `` und in einem String-Template — alle rot. `typealias` auf
   `` `Suppress` `` — grün (N-1). F-3: `@ /* c */ SuppressWarnings` und `@java . lang . SuppressWarnings` — rot;
   `@` und Name mit mehr als 200 Zeichen Kommentar oder Leerraum dazwischen — grün (N-2).
4. **Eingangsliste von `fixtures-solid-check`.** `SATZ_EINGANG` in `tools/repo/stempel.sh` Z. 47–49 nennt
   `tools/repo/solid/pruefer` (darin `Suppression.java` und `build.gradle.kts`), `tools/repo/solid/fixtures` (darin
   `S06_Ausdruck.kt`, `J02_Raender.java`, `A03_OhneBefund.kt`, `H05_Messweise.kt`, `ausnahmen.txt`, `erwartet.txt`),
   `tools/repo/solid-check.sh` (Vorlauf, F-7-Zweig) und `gradle/libs.versions.toml` (neue Katalogzeile). Alle neuen
   Dateien sind versioniert. Die Liste ist wortgleich mit `SPEC-513` Nr. 3. Der Stempel `26025be5…` passt zum Baum
   (`make solid-fixtures` übernahm ihn). Der ungestempelte Lauf `bash tools/repo/solid-fixtures.sh` endet grün:
   16 Beispiele, 30 Befunde, 8 Ausnahme- und 10 Konfigurationsfälle.
5. **[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).** Der Diff ändert
   `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh`, Dateien unter `tools/repo/solid/`, `repo.mk` und
   `gradle/libs.versions.toml`, also nicht allein ausgenommene Pfade. Der Pflichtlauf von `make durchstich`,
   `make durchstich-keycloak` und `make durchstich-ganzer-weg` gehört an die Closure auf dem Stand der Verifikation.
   Hier nicht gefahren; der Lauf im ersten Review galt `54862ea`.
6. **Hard Rules.** §3.2: kein `@Suppress`/`@SuppressWarnings` in `*.kt`, `*.kts`, `*.java` außerhalb von
   `tools/repo/solid/fixtures/` (`git grep` auf `5d68bc4`). §3.3: kein Move und keine Löschung im Bereich; slice-064 ist
   neu in `open/`. §3.4 und Decken-Regel: `spec/` ist im Diff unverändert. §3.5: keine ADR geändert. §3.7: Die neuen
   Kommentare in `solid-check.sh`, `solid-fixtures.sh`, `Suppression.java`, `build.gradle.kts` und `repo.mk` sind
   Indikativ, ohne Slice-Nummer, Klassen Zusage, Kopplung und Grenze. `slice-064` steht nur in den Datenfeldern
   `rationale`/`reviewIssue` der Ausnahmen. §3.8: Die 25 geänderten Stempel stammen aus Läufen; `make stempel-check`
   grün, 24 von 26 Test-Einheiten übernommen, Stichprobe 2× `PASS`. §5 Regel 1: keine `SPEC-*`- oder
   `ARC-*`-Kennung in den neun Commit-Nachrichten; jede nennt `slice-005` bzw. `slice-064` und eine `LH-*`-Kennung.

## Proben

Im Worktree `5d68bc4`; Probe-Dateien unter `probe/` (nicht versioniert, danach gelöscht), Berichte im Scratchpad.
Der Worktree ist bis auf diesen Report unverändert. `gates-passed.head` des Hauptbaums blieb `e8829dc`.

| Probe | Ergebnis |
|---|---|
| `make solid-check` | Exit 0, 17,8 s; 72 Kotlin-, 0 Java-Dateien; 8 Befunde, 0 `FAIL`, je mit `AUS-001` bis `AUS-007` |
| `make solid-fixtures` | Exit 0; `fixtures-solid-check uebernommen PASS`; davor `make test` als Ordnungskante, 24 von 26 übernommen |
| `bash tools/repo/solid-fixtures.sh` (ohne Stempel) | Exit 0, 13,3 s; „16 Beispiele, 30 Befunde wie erwartet; 8 Ausnahme-, 10 Konfigurationsfaelle …“ |
| `make stempel-check`, `make docs-check-host`, `make architecture-check` | je Exit 0 |
| `make -pn gates` | `GATE_CHECKS` enthält `solid-check` und `solid-fixtures` |
| K1: Typparameter, `@param:`, Lambda, Typposition, `` @`Suppress` ``, String-Template | je `SOLID-SUP-01 FAIL` |
| K2: `` typealias Ruhe = kotlin.`Suppress` ``, `@Ruhe("…")` an einer Funktion, allein | Exit 0, kein Befund (N-1) |
| K3: `K2JVMCompiler` 2.4.21 aus dem Cache: `x as List<String>` ohne, mit `@Suppress`, mit `` typealias … = `Suppress` `` und mit `typealias Still = Suppress` | Warnung „unchecked cast“ allein ohne Annotation; beide Aliasse unterdrücken sie. Damit ist auch die offene Frage des Reviews beantwortet: Der Compiler wertet `Suppress` über `typealias` |
| J1: `@ /* c */ SuppressWarnings`, `@java . lang . SuppressWarnings` | je `FAIL` |
| J2: `@/* 200 Punkte */SuppressWarnings`, `@` + 201 Leerzeilen + `SuppressWarnings` | Exit 0, kein Befund (N-2) |
| L1: Klasse mit 300 Code-, 298 Kommentar- und 298 Leerzeilen (898 Zeilen) | kein Befund |
| L2: Klasse mit 602 Codezeilen | `MAX_LINES_PER_CLASS FAIL` |
| A4: abgelaufene `X-ALT` und gültige `X-NEU`, gleiche Regel und Datei, ohne Befund | Exit 0, `P1.kt:0: MAX_LINES_PER_CLASS PASS X-NEU` (N-3) |
| A5: `X-ALT` allein | Exit 1, `P1.kt:0: MAX_LINES_PER_CLASS FAIL X-ALT` |

Nicht geprüft: `make gates` als Ganzes; F-4 mit leerem Cache; ein Lauf mit einer Java-Datei in der Prüfmenge des
Bestands; Unicode-Escapes (benannte Grenze).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/solid/ausnahmen.txt` | geprüft; N-4. Acht Felder je Zeile, Bindung je Befund, keine Ausnahme ohne Befund |
| `tools/repo/solid-check.sh` (Konfiguration, Ausnahmen, Java-Vorlauf, Anwenden, Abbruchpfade) | geprüft; N-2, N-3 |
| `tools/repo/solid/pruefer/` (`Suppression.java`, `build.gradle.kts`, Prüfsummen) | geprüft; N-1, N-5 |
| `tools/repo/solid-fixtures.sh`, `tools/repo/solid/fixtures/` | geprüft, ohne Befund: neue Fälle `S06`, `J02`, `H05`, `A03` und Exit-2-Fälle grün im ungestempelten Lauf |
| `tools/repo/stempel.sh` (Satzliste) | geprüft, ohne Befund: unverändert, Liste deckt die neuen Teile |
| `repo.mk`, `harness/README.md`, `AGENTS.md` §3.2, `harness/sensors/solid-check.md` | geprüft, ohne Befund außer N-1, N-2 (Zusage der Regeltabelle). Ordnungskante: `solid-check` hinter `TOOL_CHECKS` über `filter-out` |
| `gradle/libs.versions.toml` | geprüft; N-5 |
| Plan slice-005 §3, §6, §7 | geprüft, ohne Befund: Entscheidung mit Datum und Kanal, jedes neue Risiko mit Ausgang |
| slice-064 (`open/`) | geprüft; N-4. §3 nennt je Funktion Ausnahme und Messwert; §4 setzt den Start vor den Ablauf |
| `stempel/` (26 Dateien, 25 im Diff) | geprüft, ohne Befund: `make stempel-check` grün |
| Commits `fa4e768` bis `5d68bc4` | geprüft, ohne Befund (Fragen Nr. 6) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Wächter-Zusage gilt am Rand nicht (2×) · Zwei Lesarten einer Ausnahme-Regel ·
Ausnahme deckt mehr als ihren Befund

## Ergebnis

Das HIGH F-1 ist geschlossen. Die sieben Ausnahmen erfüllen `SPEC-080`, sind je an ihre Befunde gebunden und vom
Operator genehmigt, und `solid-check` steht grün in `make gates`. F-2, F-3, F-5, F-6, F-7, F-9, F-10 und F-11 sind
geschlossen, F-8 ist teilweise behoben (zwei Pfade als Grenze benannt). F-4 ist für `make gates` geschlossen, die Frage
zum Stempel liegt beim Architect. Neu sind zwei MEDIUM an den Rändern der Korrekturen zu F-2 und F-3 (N-1, N-2). Beide
greifen nur bei gezielt verschleierter Form; den Anker erfüllt dort ein Fall oder eine benannte Grenze. Dazu kommen
zwei LOW (N-3, N-4) und ein INFO (N-5). **Merge-blockierend:** nein, kein HIGH offen. Vor der Closure offen: N-1 und
N-2, die Frage zu F-4 beim Architect und der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). „Wächter-Zusage gilt am
Rand nicht“ tritt erneut auf; Reviewer-Skill §Pflege greift weiter. **Übergabe:** N-1 bis N-4 an den Implementer,
N-5 zur Kenntnis. Widerspricht der Implementer einem MEDIUM, genügt eine Begründung im Plan.
