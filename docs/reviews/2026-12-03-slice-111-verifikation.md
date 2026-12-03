# Verifikations-Report: slice-111 — 2026-12-03

**Rolle:** Verifier (Modul 11). Frage: Bauen wir es richtig, gegen Plan und DoD. Kein zweites Review, keine Validierung.

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8): Bauer, Reviewer und Verifier sind w3-Subagenten, je in
frischem Kontext. Kein Beleg des Bauers ist ungeprüft übernommen; was nicht gefahren wurde, steht unten als solches.

**Stand:** `origin/main` ab `467b73e2` (Arbeitsbaum `../open-iam-ver111`, Vergleichsbaum der Basis `452ec676` in
`../open-iam-ver111-basis`, beide nach dem Lauf entfernt). **Modell:** claude-sonnet-5-5.

**Gegenstand:** Plan `docs/plan/planning/in-progress/slice-111-zeilen-der-hauptquellen-auf-120-zeichen-umbrechen.md`,
Review `docs/reviews/2026-12-03-slice-111.md` (`9d6bdb18`, 0 HIGH, 1 MEDIUM, 1 LOW, 5 INFO); Bezug
[LH-QA-25](../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung).
Der Umbruch liegt in 15 Commits `slice-111: <modul>: …` (`6c620584` bis `d83e7218`), dazu Plan/Stempel `e150ffcb`,
Review `9d6bdb18`, Plan-Nacharbeit `467b73e2` (18 Commits mit `slice-111:`).

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| Build der Hauptquellen, Basis und HEAD: `gradlew classes --offline --dependency-verification strict`, JDK 21 | je Exit 0 (31 s), ohne Netz, ohne Docker, kein Daemon |
| Klassenvergleich `javap -c -p` (JDK 21.0.13.1 aus dem Pin), 337 Klassen in 15 Modulen, dazu `referenzanwendung` (13) | siehe unten: 13 Klassen weichen im Wortlaut ab, 13 von 13 als Übersetzer-Form erklärt |
| Tests `:blf-engine:test`, `:blf-engine:testJdk25`, `:open-iam-provisioning:test`, `:open-iam-provisioning:testJdk25` im Wegwerfbaum, Umgebung wie `make test` (`env -i`, `TZ=UTC`, `LANG=C.UTF-8`) | Exit 0; 33 und 227 Tests je JDK, 0 Fehler, 0 übersprungen |
| Stempel-Hashes: Plan von `stempel.sh` für alle 28 Test-Einheiten gegen die Dateien unter `stempel/` | 28 von 28 gleich (`uebernommen` bzw. `stichprobe`) |
| `tools/repo/solid-check.sh` (Detekt und Konsist, ohne Docker; `make solid-check` selbst scheitert in der Umgebungsprüfung an fehlendem d-check) | 7 Befunde, 0 FAIL; Basis ebenso 7 und 0 |
| Eigene Zählung Zeilen über 120 (Zeichen, auch UTF-16-Einheiten, Importe und `package` mitgezählt, keine Ausnahme) | 55 Dateien, 0 Zeilen, längste 120, keine Tabs |
| Eigener Token-Vergleich Basis gegen HEAD für die 46 geänderten Dateien | 46 von 46 gleich (siehe unten) |
| Probe LongMethod: `ObjectComponent.write`, Argumente von `TriggerEvent(` je Zeile statt gepackt, Wegwerfbaum | `MAX_LINES_PER_FUNCTION FAIL`, Änderung zurückgenommen |
| `make gates`, `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | **nicht gefahren** (Auftrag); siehe V-1 |

## Verhaltensgleichheit: Klassenvergleich (DoD 2)

**Machbar, und gefahren.** Der Weg braucht keine neue Abhängigkeit: der Wrapper `gradlew` mit den Optionen von
`tools/repo/gradle.sh` (offline, strenge Prüfsummen, gepinnte JDKs) übersetzt die Hauptquellen beider Stände in je 31
Sekunden, `javap` liegt in der gepinnten JDK. Der Plan (§3) sagt, ein solcher Weg sei „nicht gesucht worden“ (V-2).

**Ergebnis.** Dateimenge je Modul gleich (0 Unterschiede der Klassenliste). Von 337 Klassen sind 324 bytegleich oder
im Ergebnis von `javap -c -p` gleich (`-l` nicht verwendet, also ohne Zeilennummern-Tabelle); `referenzanwendung`
(13) ist bytegleich. **13 Klassen** unterscheiden sich im Wortlaut von `javap -c -p`; die Erwartung „keine“ trifft
damit wörtlich nicht zu:

`RulePackageReader`, `DesiredStateRecorder`, `OrderWriter`, `Revocations`, `RecordIdentityDirectory`,
`PackageApprovals`, `RulePackageCatalog`, `GrantPolicy`, `ProcessKernel`, `ProcessStepEvaluation`,
`RecalculationScheduler`, `PostgresAuditLog`, `UserGrants`.

**Erklärung.** Kotlin legt den Bytecode je nach Zeilenlage anders an; die Unterschiede sind vier Formen:

1. zusätzliche `nop` an Zeilenwechseln inline expandierter Funktionen (etwa `Revocations`: ein `nop` vor `ifeq`);
2. verschobene Sprungziele und Slot-Nummern lokaler Variablen, die daraus folgen (etwa `PostgresAuditLog`: ab einem
   Punkt `lstore 18` statt 17, Ausnahmetabelle mit anderen Offsets);
3. Sicherheitsaufruf `?.` über einen Zeilenwechsel: `dup; ifnull; …; pop; aconst_null` gegen
   `astore n; aload n; ifnull; aload n; …; aconst_null` (`OrderWriter`, `RecordIdentityDirectory`,
   `DesiredStateRecorder`, `UserGrants`);
4. Pool-Verweis `ldc_w` statt `ldc`, weil die Konstanten-Pool-Nummer über 255 wächst (`OrderWriter`).

Ein eigener Normalisierer (Scratchpad, nicht im Repo: `nop` entfernt, Slots nach Erstauftreten nummeriert, Sprung-
und Ausnahmeziele auf Instruktionsnummern gebracht, Pool-Nummern entfernt, Form 3 auf eine Gestalt gebracht,
`ldc_w` gleich `ldc`) macht **12 der 13 Klassen gleich**. Die dreizehnte, `ProcessKernel`, trägt eine Form 5, von Hand
gelesen: Der Basis-Stand übersetzt `if (records.get(…) != null) return@forEach` in einer Zeile zu
`ifnonnull <Schleifenende>`, der Umbruch (`if (…)` und `return@forEach` auf zwei Zeilen) zu
`ifnull <weiter>; goto <Schleifenende>`; bei Null läuft der Rumpf, sonst springt die Schleife zum Ende, in beiden
Ständen gleich. Alle anderen Abweichungen dort sind die Verschiebungen um eine Instruktion, die daraus folgen.

**Aussage.** Bestätigt: Der Bytecode der Hauptquellen ist nach dem Umbruch gleich bis auf Formen, die der Übersetzer
aus der Zeilenlage ableitet; kein Aufruf, kein Literal und keine Verzweigung ist hinzugekommen oder weggefallen.
**Grenze:** Der Normalisierer ist ein Scratchpad-Werkzeug dieser Verifikation; er nummeriert Slots nach Erstauftreten
und könnte den Tausch zweier gleichartiger lokaler Variablen übersehen. Die Erklärungen zu Form 1 bis 4 sind aus den
Unterschieden gelesen, nicht aus dem Übersetzer belegt. Die Gleichheit trägt zusammen mit dem Token-Vergleich unten.

**Token-Vergleich, unabhängig vom Wächter des Bauers und des Reviewers.** Ein eigener Lexer (Zeichenketten mit
`${…}`, Raw-Strings, Zeichen, Kommentare getrennt) vergleicht je Datei `452ec676` gegen `origin/main`: Schlusskomma
vor `)` und `]` und Fugen `"a" + "b"` zusammengefasst, Kommentare nach Entfernen von Leerraum, `*` und `/`.
**46 von 46 Dateien gleich**, Kommentarwortlaut gleich.

## DoD, Zeile für Zeile

Der Plan trägt in `docs/plan/planning/in-progress/` kein gesetztes Häkchen; dieser Lauf setzt keines (Planner).

| # | DoD-Zeile | Urteil | Beleg |
|---|---|---|---|
| 1 | Alle Zeilen ≤ 120 Zeichen, kleine Gruppen, von Hand, ohne Verhaltensänderung; Einstellungen vor dem ersten Umbruch festgehalten | **teilweise bestätigt** | 0 Zeilen über 120; 15 Commits je Modul; Einstellungen in §3 (`excludeImportStatements: true`, `excludePackageStatements: true`, `excludeCommentStatements: false`, `excludeRawStrings: true`); „von Hand“ stimmt mit §3 nicht überein (V-4) |
| 2 | `make test` grün, Klassenvergleich nur wenn machbar, sonst §7 | **bestätigt für den Vergleich und zwei Module, `make test` insgesamt nicht nachgefahren** | Klassenvergleich oben; zwei Module je zwei JDKs grün; 28 von 28 Stempel gleich dem Hash des Stands; der Bauer fuhr den Vergleich nicht (V-2) |
| 3 | Messung nach dem Umbruch: 0 Zeilen über 120; Zahl und Zählweg in §7 | **bestätigt für die Zahl, §7 offen** | eigene Zählung 0 in 55 Dateien, strenger als Detekt (Zeichen, Importe mitgezählt); die Basis zählt 473 Zeilen in 46 von 55 Dateien, wie der Plan; §7 trägt „offen bis zur Closure“ |
| 4 | `make gates` grün | **nicht bestätigt** | nicht gefahren (Auftrag); Beleg nur als Aussage (V-1) |
| 5 | Review durchgeführt, Report unter `docs/reviews/` | **bestätigt** | `docs/reviews/2026-12-03-slice-111.md`, `9d6bdb18`, 0 HIGH, 1 MEDIUM, 1 LOW, 5 INFO; Reviewer in eigenem Kontext |
| 6 | Doku-Update, falls ein öffentlicher Vertrag berührt | **bestätigt (nicht berührt)** | der Diff ändert `src/main` und `stempel/`; kein Vertrag, keine Zeile des Sensor-Index betroffen |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen | §7 „offen bis zur Closure“; Planner |
| 8 | Beobachtungs-Register fortgeschrieben | offen | §7; Planner |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | **nicht bestätigt** | §6 trägt drei Ausgänge „Bei Closure“; die Grenzen aus dem Review stehen in §8 (V-3); Planner |

## Plan §3 gegen den Diff

| Zusage in §3 | Befund |
|---|---|
| „46 von 55 Dateien“ | stimmt: `git diff --name-only 452ec676..origin/main -- iam blf` nennt 46 Dateien, alle `.kt`, `git ls-files` unter `src/main` von `blf/` und `iam/` zählt 55 |
| `stempel/` update | 28 Dateien, 14 Projekte mit Tests je zwei JDKs; jede trägt den Hash, den `stempel.sh` für den Stand rechnet; kein fremdes Feld |
| Messung 473 Zeilen in 46 von 55 Dateien (Python, Zeichen) | stimmt auf der Basis (473, 46 von 55, keine Importzeile darunter); die 469 des Detekt-Laufs nicht nachgefahren |
| Parameter und Argumente je Zeile, „außer wo `LongMethod` es verbietet“ | an `ObjectComponent.write` belegt: je Zeile gäbe `MAX_LINES_PER_FUNCTION FAIL`. Rund 25 gepackte Stellen (Review F-4) einzeln nicht geprüft |
| Kein Literal verändert, Kommentare nur umbrochen | Token-Vergleich 46 von 46; Bytecode wie oben |
| Außerhalb der Prüfmenge nichts geändert | `git diff --stat 452ec676..e150ffcb` nennt außer den 46 Dateien nur 28 Stempel und den Plan; `tools/repo/solid/detekt.yml` und `ausnahmen.txt` unverändert |
| Wächter nur im Scratchpad | kein Skript, keine Datei im Repo dazu |
| Regel `MaxLineLength` nicht eingeschaltet | `detekt.yml` unverändert, `make`-Bindung unverändert |

Der Diff `452ec676..origin/main -- iam blf` enthält allein diese 46 Dateien; Code anderer Slices kam in dieser
Prüfmenge nicht hinzu.

## Review-Befunde F-1 bis F-7

| # | Behandlung | Beleg |
|---|---|---|
| F-1 | als Grenze geführt, Ort falsch (V-3) | §3 sagt „8 von 18 verhaltensändernden Mutationen“ und nennt die zehn blinden Stellen als Lücke; die Grenze mit Trigger und Träger steht unter §8; die genannten Zeilen `wave-003-persistenz`, `wave-004-kern`, `wave-005-iam` stehen in der Roadmap |
| F-2 | behoben | §1 sagt: der Slice schaltet `MaxLineLength` nicht ein, Träger ist der Roadmap-Halbsatz der Closure, Trigger `Accepted` von [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md); „47 Dateien“ steht dort als Zahl des Messberichts, nicht als Bestand |
| F-3 | hingenommen, in §8 genannt | Ausgang „hingenommen“ |
| F-4 | nicht behandelt (INFO) | §3 ändert den Wortlaut des Vorgehens nicht; V-7 |
| F-5 | behandelt | §3 „Beleg-Stand“ nennt `e150ffcb` und den Diff gegen `6f1aa6ed`; V-6 |
| F-6 | beantwortet durch diese Verifikation | Klassenvergleich oben; §3 und §7 ziehen nach (V-2) |
| F-7 | in §8 als Beobachtung ohne Träger geführt | Trigger: ein `FAIL` von `LongMethod`; das Register ist offen (DoD 8) |

## Abgleich mit „Ausdrücklich NICHT“ und den Grenzen der Vorgänger

Der Plan führt keine Liste „Benannt statt gebaut“. Gegen „Ausdrücklich NICHT“ (§1): Keine DoD-Zeile sagt zu, was dort
steht: Die Regel `MaxLineLength` ist in keiner DoD-Zeile, ein Formatierer oder `ktlint` kommt in keiner vor,
Referenzanwendung, Testquellen und `tools/` sind nicht Teil der Prüfmenge, Umbenennungen und Umbauten gibt es nicht.
Die Messung nach `slice-099` (CLI-Lauf, kein Gate) bleibt ohne Gate. Die Zusage „von Hand“ in DoD 1 deckt §3 nicht
(V-4); das ist ein Befund an der DoD-Zeile, nicht am Code.

## Befunde

| # | Stufe | Befund |
|---|---|---|
| V-1 | MEDIUM | Der Beleg von `make gates` und der drei Durchstiche (Exit 0, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) liegt der Verifikation nur als Aussage vor: Der Plan nennt sie in §3 ohne Ausgabe, das Gate- und Durchstich-Ergebnis steht in keinem Artefakt. Auf Auftrag nicht gefahren. Belegt ist die Gleichheit des Stands: `git diff --name-only 6f1aa6ed e150ffcb` nennt nur Markdown, `git diff --name-only e150ffcb origin/main` außer Markdown nichts; `6f1aa6ed` selbst ist kein Vorfahr von `main`. Vor der Closure fahren die drei Targets und `make gates` auf `origin/main` oder die Closure-Notiz nennt den Beleg mit Commit auf dem Hauptzweig (AGENTS.md §6). |
| V-2 | LOW | DoD (2) verlangt den Klassenvergleich, „wenn mit den gepinnten Werkzeugen ohne neue Abhängigkeit machbar“; §3 sagt, ein Weg sei „nicht gesucht worden“, §8 führt ihn als Lücke mit Trigger „ein Weg zum Vergleich“. Der Weg besteht (zwei Läufe von je 31 s, `javap` der gepinnten JDK), die Bedingung der DoD war erfüllt. Plan nachziehen: §3 und §8 nennen den Weg und das Ergebnis dieses Reports; kein Raum mehr für „Lücke“. Der Vergleich ist wörtlich nicht gleich (13 Klassen, V-5), §7 sagt das so. |
| V-3 | LOW | Die Grenzen aus dem Review (zehn blinde Mutationen, fehlender Klassenvergleich, SQL-Fugen, Funktionslängen, Regel nicht eingeschaltet) stehen als Aufzählung am Ende von §8 unter dem Modus-Begründungsblock, nicht in §6 „Risiken und offene Punkte“. DoD 9 liest §6; die drei ersten Risiken dort tragen weiterhin „Bei Closure“. Der Planner setzt die Ausgänge in der Closure; die Verschiebung nach §6 gehört mit. |
| V-4 | LOW | DoD (1) sagt „von Hand“ und §1 grenzt Formatierer ab („hier gilt Handarbeit“); §3 Vorgehen sagt „ein Umbruch-Werkzeug im Scratchpad (nicht im Repo) und Handnacharbeit“. Das ist kein Formatierer des Repos, doch die DoD sagt zu, was §3 nicht tut. Wortlaut angleichen („Werkzeug im Scratchpad, dann von Hand“); der Code ist davon nicht berührt. |
| V-5 | INFO | Der Klassenvergleich ist wörtlich nicht gleich: 13 von 337 Klassen weichen im Ergebnis von `javap -c -p` ab, alle als Form des Übersetzers aus der Zeilenlage erklärt und nach Normalisierung gleich (12) bzw. von Hand gelesen (`ProcessKernel`: `ifnonnull` zu `ifnull` plus `goto`). Grenze des Normalisierers oben. |
| V-6 | INFO | Plan §3 nennt `6f1aa6ed` als Commit, der „auf `main` nicht auflöst“. Im gemeinsamen Objektspeicher dieser Arbeitsbäume löst er auf (`git cat-file -t` gibt `commit`), er ist aber kein Vorfahr von `origin/main` und liegt auf keinem Remote-Zweig; ein frischer Klon kann den Diff nicht nachfahren. Der Wortlaut sollte „liegt nicht auf `main`“ sagen. |
| V-7 | INFO | Review F-4 (gepackte Argumente an rund 25 Stellen gegen „je Zeile“) steht im Plan unbehandelt. Die Ausnahme „außer wo `LongMethod` es verbietet“ ist an einer Stelle belegt (`ObjectComponent.write` fiele durch); ob sie an jeder der übrigen gilt, ist nicht geprüft. Kein Handlungsbedarf im Code; der Plan kann „je Zeile, sofern die Funktionslänge es zulässt“ sagen. |
| V-8 | INFO | Der Betreff von `467b73e2` ist 146 Zeichen lang; die übrigen Betreffzeilen der 18 Commits liegen darunter. Jede Message nennt eine `LH-QA`-Kennung, keine `SPEC-*`- oder `ARC-*`-Kennung, jede trägt die Schlusszeile. Kein Gate prüft die Länge. |

HIGH 0 · MEDIUM 1 · LOW 3 · INFO 4.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zeilen über 120 Zeichen in der Prüfmenge (55 Dateien, Zeichen, UTF-16-Einheiten, Importe mit) | 0, längste 120; keine Tabs; `git diff --check` auf `iam blf` ohne Treffer |
| Diff an anderen Dateien als die 46 in `iam` und `blf` | keiner; außerhalb nur 28 Stempel, der Plan, der Review-Report und andere Slices (Markdown) |
| `@Suppress`, `@SuppressWarnings`, `noqa`, `nolint` in `src/main` von `blf/` und `iam/` | keine |
| `tools/repo/solid/detekt.yml`, `ausnahmen.txt` | unverändert (kein Diff seit `452ec676`) |
| Neue Verhaltensänderung in Code oder Literal | keine: Token-Vergleich 46 von 46, Kommentarwortlaut gleich, Bytecode bis auf Übersetzer-Formen gleich |
| `SPEC-`/`ARC-`-Kennung in den 18 Commit-Messages | keine |
| Von Hand geschriebener Stempel | nicht gefunden; alle 28 Hashes gleich dem Hash, den das Skript für den Stand rechnet. Dass ein Lauf sie schrieb, belegt das nicht, nur ihre Passung zum Eingang |
| Kein Test im Diff geändert, kein Test gelöscht oder übersprungen | `git diff --stat` ohne `src/test`; 0 übersprungen in den vier gefahrenen Läufen |
| Referenz-Richtung (Spec zeigt nicht auf ADR oder Slice) | kein Diff an `spec/` durch diesen Slice |
| Hard Rule `Accepted` nicht überschrieben | keine ADR berührt |
| Kein Docker, kein Netz gebraucht | Builds und Tests liefen mit geschlossenem Proxy-Port, ohne Docker |

## Offen für die Closure

V-1 (Beleg `make gates` und drei Durchstiche auf einem Commit des Hauptzweigs), Plan-Nachzug V-2 bis V-4 und V-6,
§7 (Closure-Notiz mit Steering-Loop-Eintrag, Zahl und Zählweg aus DoD 3), Ausgänge der Risiken in §6 samt den
verschobenen Grenzen, Register (DoD 8), der Roadmap-Halbsatz für `MaxLineLength` (Träger der Regel; Trigger:
[ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) `Accepted`).
Dieser Lauf hat nur diesen Report angelegt; kein Häkchen im Plan, kein Code geändert.
