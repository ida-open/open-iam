# Verifikationsbericht zu slice-337 — 2026-12-15

**Prüfart:** DoD, Entscheidungs-Konformität und Abgleich von Plan und Diff.

**Gegenstand:** `slice-337`, fachlicher Diff `f7fe22ce1..cce8b364914ff483ea593926288b7e75ba289e2d`.
Die eigenen Sensoren liefen auf `aeb1ad83bbf8a0d821bbc5ebb42ec448c3c5db8f`. Dieser Commit ergänzt den Nachbericht.
Die Nachverifikation prüft `cd4181895007ed70354a909beb50544325e884c2` mit der fachlichen Korrektur
`56ef5ced52c13ab586ba694c4c2d8f3e790af9b2`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- `slice-337` §1 bis §7, Fallmatrix, die Claim-Commits ab `277d14df1` sowie die Vorgaben der Welle 011 §5.
- Ausführung, Wiederanlauf und vollständige Prozesswirkung im Lastenheft.
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- `SPEC-124`, `SPEC-288`, `SPEC-300` Nr. 3, `SPEC-454`, `SPEC-457`, `SPEC-462`, `SPEC-486`, `SPEC-491`,
  `SPEC-539`, `SPEC-542` Anm. 10, `SPEC-545` Anm. 12 sowie `spec/architecture.md` für die Portgrenzen.
- Prozessadapter, Stempel, Abdeckungsregel, Teststufen, Wartepunkte, Fixtures, Testbilanz, Tags und E2E-Auslöser.
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3, §4 und §6, `.claude/commands/implement-slice.md` Schritt 18 und 22,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- Erstbericht `87d4903dd`, Nachbericht `aeb1ad83b` sowie die Make-, Git- und JUnit-Belege des Implementers.

---

## Abgleich der Definition of Done in der Erstprüfung

| Kriterium in §2 | Befund | Abgleich mit dem Beleg |
|---|---|---|
| Zuteilung und Kern | Erfüllt | `ProcessWorkTest` prüft Aufruf vor und am Lease-Ende, Übernahme des gespeicherten Schritts, Versuchslimit, Rückkehr mit neuer Kernbindung, einmalige Handlerwirkung und Restgruppe. `ProcessDispatchTest` beobachtet die gespeicherte Vormerkung, Wake und Cancel mit Referenz, getrennte Generation und Versuch, Backoff und Quittung. `ProcessWorkerTest` hält alle regulären Aufrufe des Durchlaufs bis zum beobachteten Fadenende. Die vorhandenen Replay-Fälle in `ProcessKernelTest` prüfen das Befehlsjournal. |
| Abfragen | Teilweise belegt (V-2) | `get` vergleicht die typisierte Ergebnissicht, entfernt `subjectId` bei fehlendem Objekt und hält die Prozesszeile unverändert. Der vorhandene Gegenbestand prüft unbekannte und fremde Kennung. `list` beobachtet drei unabhängige Filter, Seiten und Grenzwerte sowie unveränderte Prozesssätze und leere Audit-Kette. Die Aussage zum Zähler in §3 hat kein eigenes Orakel. |
| Schrittauswertung | Teilweise belegt (V-1) | Die Fälle unterscheiden Version, Digest, Definition und auslösendes Objekt. Regel und Befehlswerte haben eigene Ergebnisprüfungen. Objektlesung samt Transaktion und ohne Anforderung einer Schreibsperre wird beobachtet. Die Schreibmenge der Aufrufertransaktion bleibt je Aufruf einschließlich Fehlerpfaden gleich. Für die Paketkennung fehlt die getrennte Probe. |
| Untergrenzen | Erfüllt | Eigener `make coverage-check`: Prozess 87,7 % (813/926), Engine 94,8 % (3037/3201). Die Regel ergibt 85 und 90. `SPEC-539`, Spec-Historie und Untergrenzendatei tragen die Erhöhung für Prozess von 65 auf 85. Für beide Module bleibt der Anhebungshinweis aus. |
| Zustandsmatrix und Satztabelle vor neuen Fällen | Chronologie belegt, zwei Beleglücken | `b54284999` fügt die Matrix vor dem Fall-Commit `29facdd39` ein. Die Zeilen unterscheiden Fixture-, Port- und Produktorakel. V-1 und V-2 präzisieren, welche Teilzusagen mit dem Prüfstand offen sind. |
| Einzelmutationen | 29 Gegenproben belegt, Restlücken V-1 und V-2 | Jede übernommene Variante hat einen zugeordneten Vorfahren, Exit 2, einen zur Einzeländerung passenden JUnit-Fehler im Zieltest auf JDK 21 und 25. Die Paketkennung und der in §3 angeführte Zähler stehen außerhalb dieser 29 Varianten. |
| Reiner Test-Slice | Am Prüfstand erfüllt | Der Diff enthält ausschließlich Tests und Testhelfer unter `src/test`, Beschreibungen der Testbindung, Plan, erzeugte Matrix, Stempel sowie die gemessene Untergrenze und ihre Historie. Den Diff zur Closure verankert der Planner in §7. |
| Tags und erzeugte Matrix | Erfüllt für die belegten Orakel | Die für Kernel, Worker, Instanzsicht und Auswertung gelesenen Tags bezeichnen die jeweiligen Klauseln. Der Matrix-Lauf auf `72f8f66f2` folgt dem letzten Hauptzweig-Merge des Implementers. Der eigene Lauf auf `aeb1ad83b` ergibt dieselbe Datei bytegleich. Die vollständige Paket-Zusage im Plan bleibt bei V-1 offen. |
| Vollgate und Einheiten mit Stempel | Am Prüfstand erfüllt | Vollgate auf `cce8b3649` Exit 0. Die eigenen Integrations- und Generatorprüfungen über die Stempel sind gültig. Vollgate am zusammengeführten Hauptstand gehört zur Closure. |
| E2E-Auslöser und zugehörige Closure-Notiz | Auslöser geprüft, Eintrag zur Closure | Der fachliche Diff trifft keinen der Auslöser aus `SPEC-542` Anm. 10 Nr. 7. Die Wellen-Closure behält ihre Pflichtläufe. |
| Unabhängiges Review | Erfüllt | Erstbericht und Nachschau halten die geprüften Stände, F-1 bis F-4, F-5 als Ablaufhinweis und den korrigierten zentralen Hängerschutz fest. |
| Doku bei geänderter öffentlicher Zusage | Bedingung geprüft | Die Testbindung steht im Sensor-Index und in der Sensorbeschreibung. Die Spec-Änderung betrifft die gemessene Untergrenze samt Historie. Signaturen und öffentliche Produktverträge bleiben im Bestand. |
| Closure-Notiz und Steuerungsregel | Zur Closure | Der Planner verankert die Berichte und den zusammengeführten Lauf. |
| Beobachtungs-Register | Zur Closure | Die Closure ordnet die wiederkehrenden Orakelbefunde den vorhandenen Klassen zu und verankert den Ausgang in §7. |
| Risikoausgänge | Zur Closure | Abdeckungsziel und Schwellen sind gemessen. Die Grenzen der Produktbindung haben benannte Träger. `ProcessKernelTest` bleibt bytegleich. Die Closure hält je Risiko genau den beobachteten Ausgang. |
| Drei Paarungen | Zur Wellen-Closure | Die Zusage liegt laut §2 bei der Wellen-Closure. |

## Laufbelege der Erstprüfung

| Sensor bzw. Probe | Stand und Beobachtung |
|---|---|
| `make stempel-check` | Eigener Lauf `aeb1ad83b`, Exit 0. Gültige Stempel und Selbstprobe. Keine ungültige Integrations- oder Generator-Einheit. |
| `make spec-abdeckung` | Eigener Lauf `aeb1ad83b`, Exit 0. 1.996 Fälle mit Kennung, 512 Festlegungen ohne Nachweis im Bestand und 0 Formbefunde. Die erzeugte Matrix ist bytegleich mit `cce8b3649`. |
| `make umzugsbilanz` | Eigener Lauf `aeb1ad83b`, Exit 0, Basis `f7fe22ce1`. 2.434 → 2.453 Fälle, 0 bilanzpflichtige Änderungen und 0 Befunde. |
| `make coverage-check` | Eigener Lauf `aeb1ad83b`, Exit 0. `blf-process` 87,7 % Zeilen und 63,2 % Zweige, `blf-engine` 94,8 % Zeilen und 82,1 % Zweige. Die Untergrenzen sind 85 und 90. |
| `make -j2 gates` | Implementer-Lauf auf `cce8b3649`, Exit 0 in 318 s. 558 Vertragsfälle und gültige Stempel. Der Nachweis auf `72ac81768` mit der später wiederhergestellten JaCoCo-Datei bleibt als Beobachtung des Zwischenstands protokolliert. |
| `make integration-test` | Beobachtet auf `abb18a6c6`, Exit 0 in 226 s. Drei Adaptereinheiten neu, ein DDL-Beleg als Stichprobe und ein DDL-Beleg übernommen. `8a5e0bbb3` enthält die erneuerten Adapterstempel. Der eigene Stempelcheck bestätigt die Gültigkeit nach den späteren Änderungen. |
| `make test` in getrennten Arbeitsbäumen | 29 Einzelvarianten mit Exit 2 und je zwei JUnit-Belegen auf JDK 21 und 25 nachvollzogen. Ein früherer Worker-Vorlauf ist zusätzlich vorhanden und aus den 29 Varianten ausgeschieden. Vier Gegenproben auf `f14e9f5d` bestätigen die ursprünglichen Review-Korrekturen am beobachteten Worker-/Adapteraufruf und an der Schreibmenge. |

## Plan-vs-Code und Auslöser

Die Quelländerungen verteilen sich auf `blf-process` im Unit-Quellsatz und `blf-testing` im Unit-Quellsatz.
Der Core läuft über gebundene Speicher und die öffentlichen Prozessports. Die Leseprobe benutzt den vorhandenen
Satzschlüssel. Kandidatengrundlagen und Folgeninstanz samt neuem Startschlüssel liegen bei `slice-057`.
Aktivierungsbeginn und Abbruch liegen bei `slice-289`. Der Test zur Cancel-Quittung setzt den Abbruchzustand
vor dem Aufruf des gebundenen Adapters. Die offene Mandantenauswahl, Bereinigungsfehler und Sperrfolge sind in
`slice-444` Nr. 9 bis 11 verankert. `slice-463` führt die offenen E2E-Orakel zu echter Wiederzustellung und
vollständiger Wirkung in `E2E-004` und `E2E-005`. Die Befehlsfelder für `APPLY_COMMAND` sind von der produktiven
Activity-Bindung in `slice-297` und den Ausdrücken in `slice-312` abgegrenzt. Die Trace-Form hat ihren Anker in
den Anschlussbedingungen der Kernwelle.

Der geschlossene Auslöserkatalog umfasst `referenzanwendung/`, den Rahmen nach `SPEC-513` Anm. 6 Satz 3 und die
Skriptkette der E2E-Targets. Der Vergleich der Namen und der Spec-Hunks ergibt für alle drei Gruppen eine
leere Treffermenge. Die beiden Harness-Dokumente beschreiben die Unit-Bindung von `make test`.
Damit hat Slice 337 keinen E2E-Pflichtlauf.
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Findings

Die folgenden Befunde gehören zum Erststand `cce8b3649`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die DoD verlangt die beobachtete Paketbindung. Alle gebundenen `StepRef` verwenden das Paket `process-evaluation`. Der Test ändert Version, Digest, Definition und Objekt, und das CatalogView-Double zeichnet die Argumente von `standContent` nicht auf. Die Paketkennung hat kein eigenes Orakel. | `slice-337` §2 Schrittauswertung, `SPEC-457` Nr. 1 | `ProcessStepEvaluationTest.kt` · `catalog`, `activeCatalog`, `ref` und `rulePackage` | ja, Codeabgleich aller erzeugten Eingaben | Teilzusage ohne unterscheidbares Orakel |
| V-2 | MEDIUM | §3 nennt unveränderte Zähler als Teil des Listen-Belegs. Der Fall vergleicht vor und nach der Liste die Prozesssätze und liest die Audit-Kette. Ein Rechtezählerstand oder Zählerschreibaufruf wird dabei nicht beobachtet. | `slice-337` §3 Zeile zu `SPEC-491` Nr. 3 und `SPEC-288`, §2 Zuordnung der Sollausgänge | `ProcessInstanceQueriesTest.kt` · „jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus“ · `SatzWelt.records(scope)` | ja, statischer Abgleich der Assertions und der gelesenen Fixture | Teilzusage ohne unterscheidbares Orakel |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Kern, Worker und Wiederanlauf | Scope, Aufrufliste, festgeschriebener Fortschritt und getrennte Ledger-Belege geprüft, ohne Befund. |
| Portfehler und Filter der Instanzsicht | Fremde, unbekannte und fehlende Objektkennung, drei einzeln gebrochene Filter sowie Cursor und Grenzen geprüft. V-2 bleibt auf die Zählerbehauptung begrenzt. |
| Schreibfreiheit und übrige Bindungsfelder | Aufrufertransaktion, Objektlesung, vollständige Schreibmenge, Version, Digest, Definition und Ergebniswerte geprüft. V-1 bleibt auf die Paketauswahl begrenzt. |
| Grenzen der Produktbelege | Die genannten Träger und der E2E-Auslöser wurden am fachlichen Diff abgeglichen. Der lokale Testscope enthält keine Behauptung über eine echte E2E-Wiederzustellung. |
| Ablaufbeleg | F-5 hält zwei Textbearbeitungen ohne systemd-Scope fest. Die hier bewerteten Sensor- und Stempelbelege stammen aus den danach protokollierten Make-Läufen. |

## Summary

Die Tabelle zählt die Erstbefunde.

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klasse dieses Laufs:** Teilzusage ohne unterscheidbares Orakel.

## Verdikt der Erstprüfung

**Merge-blockierend:** ja. Paketbindung und der im Plan ausgewiesene Zählerbeleg bleiben auf diesem Prüfstand offen.

**Übergabe:** V-1 und V-2 gehen mit den jeweiligen Orakeln an den Implementer. Die Closure verankert anschließend
Vollgate, Risikoausgänge und Beobachtungen auf dem zusammengeführten Stand.

## Nachverifikation

Der Diff `cce8b3649..cd4181895` schließt die beiden Lücken in den vorhandenen Unit-Fällen. Die Korrektur bleibt bei
`src/test`, Testbindung, Plan und den aus den Läufen übernommenen Stempeln. Beide Sensorbeschreibungen benennen die
ergänzte Bindung. `cd4181895` verankert alle 31 Einzelvarianten im Plan. Die ursprüngliche Chronologie
`b54284999` → `29facdd39` für Fallmatrix und Erstfälle bleibt auflösbar.

| Befund | Prüfung des Orakels | Einzelprobe auf `56ef5ced5` |
|---|---|---|
| V-1 · geschlossen | `ProcessStepEvaluationTest` bindet zwei Paketkennungen derselben Version und dieselbe Definition. Für dieselben Objekte müssen entgegengesetzte Regelergebnisse entstehen. Die getrennte Version, Aufrufertransaktion, Objektlesefolge und unveränderte Schreibmenge werden weiter geprüft. §3 bildet die Paketwahl nach `SPEC-457` Nr. 1 ab. | `evaluation-falsches-paket` ersetzt nur die dynamische Paketkennung durch eine feste. JUnit meldet in `test` und `testJdk25` den gezielten Fehler `RULE_PACKAGE_INTEGRITY_FAILED`. `make test` Exit 2 in 163 s. |
| V-2 · geschlossen | `ProcessInstanceQueriesTest` setzt den Rechtezähler vor der Liste auf einen gespeicherten Stand und vergleicht ihn nach den drei Listenaufrufen in einer eigenen Lesetransaktion. Prozesssätze, Audit-Kette und Seiten behalten ihre separaten Orakel. §3 benennt genau diesen Zähler. | `lesesicht-rechtezaehler` ersetzt nur `SHARED` durch `ADVANCE`. Der Zieltest meldet in `test` und `testJdk25` „Rechtezähler nach der Prozessliste“ mit erwartet 1 und gemessen 4. `make test` Exit 2 in 88 s. |

Die Patchdateien, Einzelprozesse und alle vier JUnit-XMLs passen zu den erwarteten einzelnen Ursachen und zum benannten
Zieltest. Bei den ursprünglichen Varianten zeigen die XMLs in 28 Fällen auf beiden JDKs eine Assertion und beim auf 999
verringerten Listenhöchstwert die Ablehnung von 1000 mit `SCHEMA_VALIDATION_FAILED`.

Der E2E-Auslöserabgleich bleibt auch für `f7fe22ce1..cd4181895` ohne Treffer. Der Test-Slice liefert die beschriebenen
Unit- und Port-Belege. Echte Wiederzustellung und vollständige Außenwirkungen haben weiterhin die benannten Träger.
Ein Validator-Lauf entfällt für den internen Test-Slice.

| Sensor bzw. Probe | Stand und Beobachtung der Nachverifikation |
|---|---|
| `make stempel-check` | Eigener gemeinsamer Lauf auf `cd4181895`, Exit 0 in 75 s. Selbstprobe und Stempel gültig. Gültige Stempel auch für sämtliche Integrations- und Generator-Einheiten. |
| `make spec-abdeckung` | Im selben Lauf 1.996 Fälle mit Kennung, 512 Festlegungen ohne Nachweis im Bestand und 0 Formbefunde. `cmp` bestätigt die eingecheckte Matrix auf `cd4181895` bytegleich. Die beiden korrigierten Fälle behalten ihre präzisen Tags für `SPEC-457` Nr. 1 bzw. `SPEC-491` Nr. 3. |
| `make umzugsbilanz` | Im selben Lauf 2.434 → 2.453 Fälle gegen `f7fe22ce1`, ohne bilanzpflichtige Änderung oder Befund. Netto bleiben 19 neue Unit-Fälle. |
| `make coverage-check` | Im selben Lauf `blf-process` 87,7 % (813/926), Zweige 63,2 %, Untergrenze 85. `blf-engine` 94,8 % (3037/3201), Zweige 82,1 %, Untergrenze 90. Beide ohne Anhebungshinweis. |
| `make integration-test` | Implementer auf `be5651873`, Exit 0 in 228 s, 5/5 Einheiten gültig. Drei Adaptereinheiten liefen neu, eine DDL-Einheit als Stichprobe. Eine DDL-Einheit wurde übernommen. Die drei erneuerten Adapterstempel stehen in `5fd5b8884`. |
| `make -j2 gates` | Implementer auf `cd4181895`, Exit 0 in 316 s. Alle 558 Vertragsfälle PASS, `make stempel-check` gültig, Doku ohne Befund. Der Arbeitsbaum blieb sauber. |

## Verdikt

**Merge-blockierend:** nein. Die Nachverifikation auf `cd4181895` schließt V-1 und V-2 und bestätigt die fachliche DoD
und die Entscheidungs-Konformität. Die Prüfung umfasst 31 einzelne Gegenproben mit ihrem jeweiligen Zieltest auf JDK 21
und 25. Die bestätigten Unit- und Integrationsbelege bleiben auf ihre jeweilige Stufe begrenzt.

**Übergabe:** Der Planner verankert Erstprüfung, Nachschau und Nachverifikation auf `main`, bestätigt das Vollgate des
zusammengeführten Stands und vollzieht die dokumentierten Closure-Pflichten. Das Beobachtungs-Register hält die Klasse
„Teilzusage ohne unterscheidbares Orakel“ mit den beiden geschlossenen Ankern fest.
