# Review-Report: slice-297, Teil B — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-297 nach dem Schnitt (registrierte Prozess-Activities ausführen), Commit `2e2a37650`; Code
am Zweig slice-775, Commit `de35dbae9`, dazu dessen noch nicht committeter Arbeitsstand, soweit genannt.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) und ihr Review; erstes Planreview zu slice-297
- SPEC-005 Nr. 4 b), SPEC-301 Nr. 1 f), SPEC-386 Nr. 6, SPEC-401 Nr. 1 e), Nr. 3 und Nr. 4 a) (4), SPEC-402 Nr. 7 und
  Nr. 8, SPEC-428 Nr. 7, SPEC-454 Nr. 3 c) und Nr. 7, SPEC-462 Nr. 5, SPEC-486 Nr. 5, SPEC-1010; `REG-E2E-010`,
  `E2E-024`, `E2E-055`, `SEC-57`
- Pläne zu slice-767, slice-775, slice-776, slice-780
- Code: `ProcessKernel.kt`, `ProcessCommandStep.kt`, `ProcessClaimPlanner.kt`, `ProcessWorker.kt`, `StepFailure.kt`,
  `TenantRun.kt`, Verträge in `blf-api`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen dazu folgen aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Mischt eine Activity Befehle, die den Rechtezähler verschieden sperren, scheitert der Abschluss immer. Der Code verlangt je Befehl genau seinen Modus: `END_ASSIGNMENT` mit Wirkung den erhöhenden, ein gewöhnliches `UPDATE_OBJECT` den geteilten. Auf mehrere Befehle übertragen, wechselt der Abschluss hin und her, bis die Höchstzahl erreicht ist; ein Entzug bleibt aus. Verlangt ist eine Sperre, bestimmt aus allen Befehlen. Keine Zelle prüft das. | SPEC-462 Nr. 5 g); SPEC-386 Nr. 6 | Plan §3, Zellen R5 und B1; `ProcessCommandStep.kt` · `checkMode`, `checkEnding` | ja — Fall unten | Zustand ohne Zelle |
| F-2 | MEDIUM | Die übrigen Sperren kann der Kern nicht aus allen Befehlen bestimmen. `ProcessCommandHandler` kennt allein `execute` und sperrt darin selbst. Schreibt der erste Befehl ein Objekt und weist der zweite eine Rolle zu, stehen die Sperren in falscher Folge. SPEC-462 Nr. 5 g) lässt das nicht zu, der Plan nennt den Widerspruch nicht. | SPEC-462 Nr. 5 g); SPEC-386 Nr. 6 | Plan §3; `Process.kt` in `blf-api` · `ProcessCommandHandler` | nein — Entscheidung | Reaktion ohne Festlegung |
| F-3 | MEDIUM | „Ausnahme“ in R1 ist zu eng. Der Schritt fängt allein `RuntimeException`. Eine Activity, die ein fremdes System ruft, wirft aber auch `IOException`; sie verließe den Schritt, ohne dass der Versuch gebucht wird. Wirft sie `NOT_INITIALIZED` oder `InterruptedException`, endet der Lauf für alle Mandanten dahinter. Hinterlässt sie das Unterbrechungszeichen, endet der Faden des Workers. Nach einem `java.lang.Error` bleiben Platz, `submit` und Kontext offen. | SPEC-462 Nr. 5 d); SPEC-486 Nr. 5; SPEC-454 Nr. 7 | Plan §3, Zelle R1; `ProcessKernel.kt` · `step`; `ProcessWorker.kt` · `loop`; `TenantRun.kt` · `failed` | ja — Fälle unten | Zustand ohne Zelle |
| F-4 | MEDIUM | „Parametertypen über `DataType`“ widerspricht der Spezifikation: Die Parameter bleiben `TypedValue` nach ihrer Deklaration, und `FieldDeclaration` samt Typen ändert sich nicht. `TypedValue` kennt allein Text, Wahrheitswert und ganze Zahl. Die Vorgabe stammt aus meinem ersten Review (F-6 dort) und war falsch. | SPEC-401 Nr. 1 e) (5); SPEC-462 Nr. 5 | Plan §3, Dateitabelle, erste Zeile; Zelle D3 | ja — Vergleich der Texte | Plan widerspricht der Spezifikation |
| F-5 | MEDIUM | Der Slice ist zu groß: 34 Zellen über sieben Module, dazu Worker, Übernahme und Abschalten. Zwei Teile brauchen keine Activity und gelten für jeden Schritt: mehrere Fäden mit begrenztem Abschalten und die Sperre des Mandanten, die nicht als Versuch zählt. Der zweite schützt schon heute Entzüge. | `modul-05-planning-harness.md`, Ziel-Form Slice | Plan §2 und §3 | nein — Schnitt | Slice zu groß |
| F-6 | LOW | Der Start nennt `ProcessClaimPlanner.kt` und `ProcessTransitions.kt` nicht, ebenso wenig den Hauptquelltext von `blf-engine`. slice-561 und slice-568 ändern `ObjectProcessObjectCommands.kt`, slice-615 `ProcessStepEvaluation.kt` und `RuleChecker.kt`. | wave-004-kern §4 | Plan §4 | ja — Vergleich der Pläne | Berührung nicht genannt |
| F-7 | LOW | Keine Zelle belegt, dass die Felder angenommener Befehle in keinem Log stehen. | SPEC-401 Nr. 3 b) | Plan §3, Zelle B5 | ja — Fall unten | Satz ohne Zeile |

## Schnittvorschlag

| Teil | Inhalt | Beginn |
|---|---|---|
| Neuer Slice davor, in wave-004-kern | mehrere Fäden im `ProcessWorker` (`PROCESS_WORKER_THREADS`), gemeinsames Backoff und gemeinsamer Takt je Arbeit, Abschalten mit Frist; Sperre des Mandanten zählt bei keinem Schritt als Versuch | nach slice-775; wartet weder auf slice-767 noch auf slice-776 |
| slice-297 | alles Übrige: Registrierung, Start, Lauf, Abschluss, Plätze für Activities | nach dem neuen Slice, slice-776 und slice-767 |

Zellen des neuen Slice, Stufe Unit, F2 dazu E2E:

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| F1 | zwei Fäden, ein angehaltener Schritt von A, eine fällige Instanz von B; `PROCESS_WORKER_THREADS` 1 | B wirkt, bevor A weiterläuft; `INSTALLATION_CONFIGURATION_INVALID` | ein Faden; Wert nicht geprüft |
| F2 | `EVALUATE_RULE` und `APPLY_COMMAND` mit `END_ASSIGNMENT`, `maxAttempts` 1: Sperre des Mandanten nach der Übernahme, Aufheben vor und nach Ablauf der Lease; Gegenlauf: Sperre begann und endete vor der Übernahme, dann Absturz | der Schritt wirkt danach, `stepAttempts` 1; im Gegenlauf `FAILED` | Sperre zählt als Versuch; jede Sperre in `locks` zählt; Korrektur erst nach der Prüfung der Höchstzahl |
| F3 | zwei Fäden, eine Arbeit scheitert dauerhaft; dazu `PROCESS_CLEANUP` | zwischen zwei Aufrufen der gescheiterten Arbeit liegt das Backoff, gleich welcher Faden sie ruft; `PROCESS_CLEANUP` läuft je Abstand einmal | jeder Faden führt eigene Zeiten |
| F4 | Abschalten mit Frist, während ein Schritt angehalten ist; Gegenlauf: Er endet vorher | endet mit der Frist, `unfinished` zählt ihn; im Gegenlauf wirkt er | Warten ohne Grenze |

In slice-297 bleiben dann A4 ohne den Teil zu `EVALUATE_RULE`, W3 ohne den abgewiesenen Wert und W5 ohne den Bau des
Abschaltens; die drei Fälle mit Activity bleiben dort. Aus der Dateitabelle entfallen `ProcessClaimPlanner.kt`,
`ProcessTransitions.kt` und `ProcessWorker.kt`; die Plätze zählt der Kern.

## Wortlaut

**F-1 und F-3, §3, Matrix, neue Zeilen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B9 | eine Activity gibt `UPDATE_OBJECT` ohne Rechtebezug und `END_ASSIGNMENT` mit Wirkung, in beiden Folgen; dasselbe mit `END_ASSIGNMENT` ohne bestehende Zuweisung | beide wirken in einem Abschluss mit höchstens einem Wechsel der Sperre; die Activity lief einmal | Unit | je Befehl genau sein Modus verlangt; Modus allein aus dem ersten Befehl |
| R6 | die Activity endet mit `IOException`, `InterruptedException`, `BlfException` je mit `NOT_INITIALIZED`, `POLICY_UNAVAILABLE` und `OWN_ADVANTAGE_REJECTED`, selbst gebildetem `CommandRejected`, `TransactionFailed` | je ein gezählter Versuch mit Backoff, kein Ereignis der Abweisung, kein `FAILED` vor der Höchstzahl; der Mandant dahinter läuft | Unit | allein `RuntimeException` gefangen; Code der Activity wie einer des Kerns gewertet |
| R7 | die Activity kehrt mit gesetztem Unterbrechungszeichen zurück | die Befehle wirken; der Faden des Workers läuft weiter | Unit | Zeichen bleibt gesetzt |
| R8 | die Activity endet mit einem `java.lang.Error` | er verlässt den Aufruf unverändert; kein Befehl wirkt; der Platz ist frei, `submit` und der Kontext sind beendet; die Lease läuft ab | Unit | Platz bleibt belegt; Kontext bleibt offen |

Unter der Matrix:

> Der Abschluss sperrt den Rechtezähler erhöhend, wenn ein Befehl das verlangt, sonst geteilt. Hält er ihn erhöhend,
> genügt das jedem Befehl. Was aus `execute` der Activity kommt, trägt nie eine Bedeutung für den Kern: Jede Ausnahme
> ist ein gescheiterter Versuch ohne Code.

**F-2, `SPEC-462` Nr. 5 g), dritter Satz, Vorschlag; der Architect entscheidet:** „Sie nimmt die Sperren nach SPEC-386
Nr. 6, bestimmt aus allen Befehlen, und prüft …“ ersetzen durch:

> Den Rechtezähler sperrt sie vorab, bestimmt aus allen Befehlen; hält sie ihn erhöhend, genügt das auch einem Befehl,
> der ihn geteilt braucht. Die übrigen Sperren nimmt jeder Befehl, wenn er ausgeführt wird. Ein daraus entstehender
> Deadlock ist `CONFLICT`. Sie prüft …

Das entspricht der Ausnahme, die SPEC-386 Nr. 6 für die Standwahl schon macht. Dort im vorletzten Satz ergänzen: „ebenso
mehrere Befehle im Abschluss einer Activity (SPEC-462 Nr. 5 g))“. R5 belegt die Wiederholung.

**F-4, §3, Dateitabelle, erste Zeile, Begründung ersetzen:** „Verträge; Parameter als `FieldDeclaration` mit ihren vier
Typen, Werte als `TypedValue`“. D3 ergänzen: „je Typ `TEXT`, `BOOLEAN`, `INTEGER` und `UUID`“. D2 ergänzen:
„Ausdruck vom Typ `DECIMAL`, `DATE`, `DATETIME` oder `LIST<T>`“, ebenfalls `PROCESS_DEFINITION_INVALID`.

**F-6, §4, Start, den Satz „Kein Slice in `in-progress/` nennt …“ ersetzen:**

> Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt`, `ProcessStandwahl.kt`, `ProcessWorker.kt` oder
> `RulePackage.kt` oder ändert den Hauptquelltext von `blf-engine` oder `blf-rules` (Ort: die Pläne in `in-progress/`);
> das betrifft slice-561, slice-568, slice-569, slice-615, slice-641, slice-648, slice-699, slice-736, slice-762 und
> slice-777.

**F-7, B5 ergänzen:** Klasse „; ein Prüfwert in den Feldern, je bei Erfolg, Abweisung und Ausnahme“; Erwartung „; der
Prüfwert steht in keinem Logeintrag“; rote Mutation „; Felder im Text der Meldung“.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Ablauf in drei Abschnitten gegen [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) | jede Zeile der Fitness Function hat ihre Zelle |
| D5 gegen slice-767 | stimmt; die Zelle nutzt dessen Warten und verlangt kein zweites |
| O7 und O15 in slice-780 | stimmt; B7 schreibt den Beleg, slice-780 liest ihn |
| Urheber aus Parametern, Weg und Instanz | U1 bis U3 decken SPEC-402 Nr. 7 e) und Nr. 8 |
| Abbruch und Aktivierung | A1 bis A3 decken `E2E-024` und SPEC-005 Nr. 4 b) |
| `ARCH-NEG-19` | trägt slice-781; `SEC-57` ist in der DoD richtig aufgeteilt |
| Plätze für Activities | W4 deckt SPEC-454 Nr. 7 samt gescheitertem Start |
| `locks` am Mandantensatz | besteht in Port und Schema; keine DDL nötig |
| [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) | kein neuer Weg: Ein Paket nennt allein registrierte Activities und Ausdrücke |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Zustand ohne Zelle (2) · Reaktion ohne Festlegung (1) · Plan widerspricht der Spezifikation (1) ·
Slice zu groß (1) · Berührung nicht genannt (1) · Satz ohne Zeile (1)

## Verdikt

**So noch nicht baubar.** Offen sind der Schnitt (F-5) und ein Satz des Architects (F-2). Mit beidem und dem Wortlaut
ist slice-297 nach slice-767, slice-776 und dem neuen Slice baubar. Eine Nachschau ist nicht nötig, wenn der Wortlaut
unverändert übernommen wird; der neue Slice braucht ein eigenes kurzes Planreview.

**Übergabe:** Der Architect entscheidet F-2. Der Planner schneidet und arbeitet den Wortlaut ein.
