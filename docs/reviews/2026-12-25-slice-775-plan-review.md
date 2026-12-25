# Review-Report: Planreview slice-775 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-775 auf `90769510f`; Code auf slice-296 `cdc50b01c`, Pseudonymisierung auf
slice-280 `2607c6921`, dazu slice-434 `a5c25175a`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-486 Nr. 1, 3 bis 5, SPEC-124, SPEC-005 Nr. 3 und 4, SPEC-454 Nr. 3 und 7;
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 2; `AGENTS.md` (Hard
Rules); `2026-12-25-spec-486-gestoerter-mandant-review.md`; Nachstellung im Nachtrag des Reviews zu slice-296.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan fasst zwei Arbeiten zusammen, die nicht zugleich beginnen können. Der Teil in `blf-process` berührt weder slice-434 noch den Quelltext von slice-280. Der Rest ändert Dateien, die slice-434 gerade ändert (`RecalculationCatchup.kt`, `RecalculationRunner.kt`, `RuleActivationWork.kt`), und den Lauf aus slice-280. Ungeschnitten wartet die Abhilfe auf beide. | Plan §4 | Plan §3, Dateitabelle | ja — `git diff main...slice-434` | Schnitt verzögert die Abhilfe |
| F-2 | MEDIUM | Die Buchung ohne Übernahme ist ein neuer Schreibort. `AuthorityRules.java` lässt aus `claimOne` genau vier Schreibungen der Instanz zu. Der Plan nennt allein `soll.tsv`; ohne die Ortsregel bleibt `make process-proof-check` rot. | [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 2 | `tools/repo/process-proof/AuthorityRules.java` · „"claimOne", INSTANCES, "write", 4“ | ja — `make process-proof-check` | Prüfregel nicht im Plan |
| F-3 | MEDIUM | Vorhandene Fälle schreiben das alte Verhalten fest: `claim` endet mit `RULE_SNAPSHOT_UNAVAILABLE`, und die Instanz bleibt unverändert. Sie werden rot. Der Plan nennt nur eine neue Klasse; ohne Vorgabe droht, dass Fälle entfallen statt umgestellt werden. | SPEC-124 „Übernahme nicht möglich“ | `ProcessActivationTest.kt` · „worker.claim(tenant)“; `ProcessEmitEventTest.kt` · „without.claim(tenant)“ | ja — `make test` | Bestandsfälle nicht genannt |
| F-4 | MEDIUM | M15 prüft „je Worker“ einen Abstand. Der lange Abstand gehört aber zur Arbeit: `PROCESS_CLEANUP` und `RECALCULATION_CATCHUP` haben je eine Stunde, die übrigen höchstens eine Sekunde. Gerade die beiden kann der Fall auslassen. Auch eine Schleife ohne Wartezeit bliebe unentdeckt. | SPEC-486 Nr. 1 b) „ruft diese Arbeit nach dem Backoff“ | Plan §3 · M15; `ProcessWorker.kt` · „nextCleanup = now + cleanupInterval“ | ja — M15 | Zelle trifft den Fall nicht |
| F-5 | MEDIUM | `ProvisioningWorker` schreibt die gefangene Ausnahme samt Stapel und Ursache ins Log. Mit der Ursache nach SPEC-486 stünde dort die Ausnahme eines Mandanten. Er hat außerdem keine Zeitsteuerung, M15 trifft ihn also nicht. | SPEC-486 Nr. 1 b) „schreibt sie in kein Log“ | `ProvisioningWorker.kt` · „log.log(System.Logger.Level.ERROR“ | ja — Zelle im Folge-Slice | Inhalt der Ausnahme im Log |
| F-6 | MEDIUM | Die Meldung braucht den Beobachtungs-Adapter. Der Prozesskern hat ihn; `RecalculationRunner`, `RecalculationCatchup`, `RuleActivationWork`, `EventProcessing` und `OrderProcessor` haben ihn nicht. Die Verdrahtung in `Basiskomposition.kt` und `BlfModelComposition.kt` fehlt im Plan. | SPEC-486 Nr. 1 c) | Plan §3, Dateitabelle | ja — M9 je Lauf | Verdrahtung nicht im Plan |
| F-7 | LOW | §1 nennt `PSEUDONYMIZATION_RUN` „nicht betroffen“. `PseudonymKeyWork` hat dieselbe Schleife und wirft jeden Code außer `PERSISTENCE_UNAVAILABLE` weiter; nur der Ausfall des Schlüsselanbieters ist abgefangen. | SPEC-486 Nr. 1 b) | `PseudonymKeyWork.kt` (slice-280) · „throw failure“ | ja — M7 | Ist-Angabe zu weit |
| F-8 | LOW | In M5 steht eine Instanz an `BRANCH`. Diesen Zustand gibt es nicht: Anlage und jeder Schritt lösen Branches vorher auf. | SPEC-124 | `ProcessKernel.kt` · „settleBranches“ | ja — M5 | Zelle ohne Gegenstand |

## Entscheidung zum Schnitt

**Vor dem Start schneiden.** slice-775 behält den ganzen Teil in `blf-process` und beginnt, sobald slice-296 auf `main`
liegt. Er behebt den nachgestellten Fall vollständig. Ein neuer Folge-Slice trägt den Rest.

| Teil | slice-775 | Folge-Slice |
|---|---|---|
| Zellen | M1 bis M6, M10 bis M12, M14; M8, M9, M15 und M16 für `ProcessKernel` und `ProcessWorker` | M7, M13; M8, M9, M15 und M16 für die übrigen Läufe |
| Code | `ProcessKernel.kt`, `ProcessClaimPlanner.kt`, `ProcessTransitions.kt`, `StepDeferralSignals.kt`, `ProcessWorker.kt` | `RecalculationCatchup.kt`, `RecalculationRunner.kt`, `RuleActivationWork.kt`, `EventProcessing.kt`, `RecalculationWorker.kt`, `OrderProcessor.kt`, `ProvisioningWorker.kt`, `PseudonymKeyWork.kt`, `PseudonymizationRunWorker.kt`, Komposition, `BackgroundWorkScenarios.kt`, `MemoryBackgroundWork.kt` |
| Start | slice-296 auf `main` | slice-775, slice-434 und slice-280 in `done/` |

## Wortlaute

### slice-775

**§1,** neuer Punkt unter „Ausdrücklich NICHT in diesem Slice“:

> - Kein anderer Lauf über alle Mandanten als die des Prozesskerns und kein Vertragsfall — der Folge-Slice trägt
>   `blf-engine`, `blf-security`, `open-iam-provisioning` und `background-work`; sie ändern Dateien aus slice-434 und
>   slice-280. Bis dahin hält dort ein Fehler außer `PERSISTENCE_UNAVAILABLE` weiter die Mandanten dahinter auf.

**§2,** Liefer-Punkte: „Trennung“ mit M1 bis M6, M8, M10 bis M12, M15 und M16; „Meldung“ mit M9 und M14. Im
Liefer-Punkt „Trennung“ „ein scheiternder Mandant keinen anderen“ ergänzen um „bei den Läufen des Prozesskerns“.

**§3, Dateitabelle:** die Zeilen zu `RecalculationCatchup.kt` und `RecalculationRunner.kt`, `RuleActivationWork.kt`,
`BackgroundWorkScenarios.kt`, `PseudonymKeyWork.kt` und `EventProcessing.kt` streichen, in der Zeile der Worker allein
`ProcessWorker.kt` lassen, in der Zeile der Tests die Klassen in `blf-engine` streichen. Dazu:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| neue Klasse in `blf-process` für den Lauf über alle Mandanten samt Meldung | neu | ersetzt `acrossTenants`; Zähler je Scheitern, Logeintrag je 300 s |
| `tools/repo/process-proof/AuthorityRules.java`, `soll.tsv` | update | die Buchung ohne Übernahme als eigener `InstanceTransition` mit `ProcessAuthority.Package`; ihr Schreibort in der Ortsregel; das Delta wird vor dem Fortschreiben gelesen |
| `ProcessActivationTest.kt`, `ProcessEmitEventTest.kt` und weitere Fälle, die an der Übernahme `RULE_SNAPSHOT_UNAVAILABLE` erwarten | update | erwarten danach die Wiederholung ohne Versuch; kein Fall entfällt |

**Größe:** etwa 6 Kotlin-Dateien im Hauptquelltext.

**§3,** nach der Matrix:

> **Buchung:** `FailedAttempt` passt nicht, es löscht die Lease. Der neue Übergang schreibt allein `step_deferrals` und
> `next_run_at`. Er entsteht unter der Paketsperre, nachdem der Abbruch dort erneut geprüft ist, in derselben
> Transaktion wie die Übernahme der übrigen. Die Meldung folgt nach dem Commit.

**§3, Matrix:** in M5 „an `BRANCH`,“ streichen. M8 und M16 gelten je Arbeit des Prozesskerns; in M8 „bei `ALL_TENANTS`
laufen davor A und C“ ersetzen durch „bei `ALL_TENANTS` laufen A und C“. M7 und M13 streichen. M15 ersetzen:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M15 | `ProcessWorker`: A scheitert dauerhaft, B hat mehr Fälliges als eine Gruppe; je `PROCESS_CLEANUP` mit `cleanupInterval` 1 h und `PROCESS_STEP` mit `idleWait` 1 h; danach A wieder gesund | B ist lange vor Ablauf des Abstands fertig; zwischen zwei Aufrufen der gescheiterten Arbeit liegt das Backoff; die übrigen Arbeiten des Workers laufen in ihrem Takt; nach dem ersten Erfolg gilt wieder der Abstand | Unit | Worker wartet den Abstand ab; ruft ohne Wartezeit erneut auf; `PROCESS_CLEANUP` ausgenommen |

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 b) und c), `SPEC-1011`, für den Prozesskern | M8, M9, M15, M16; übrige Läufe: Ausnahme, Folge-Slice |
| `SPEC-1012`; `SPEC-486` Nr. 4, Vertragsfall; `SPEC-492` Nr. 3 e) | Ausnahme: Folge-Slice |
| `SPEC-486` Nr. 3: allein die genannten Codes verlassen den Port | M8; übrige Läufe: Ausnahme, Folge-Slice |
| DoD Trennung / Meldung / Anleitung | M1 bis M6, M8, M10 bis M12, M15, M16 / M9, M14 / Review |

**§4, Start:**

> slice-296 liegt auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt` (Ort: die Pläne in
> `in-progress/`). Das Planreview ist eingearbeitet; der Bau ist freigegeben. **Berührung:** slice-280 ändert ebenfalls
> `soll.tsv`; beide dürfen zugleich laufen, wer später auf `main` geht, erzeugt die Sollform neu. slice-434 berührt
> keine Datei dieses Slice.

**§4, Rückführung „zu groß“:**

> M9 und M15 gehen als eigener Slice direkt danach; M1 bis M8, M10 bis M12, M14 und M16 bleiben.

### Folge-Slice

**Titel:** Gestörten Mandanten in den übrigen Läufen überspringen.

**Ziel:**

> Scheitert die Hintergrundarbeit eines Mandanten in der Neuberechnung, beim Nachholen, bei der Aktivierung, der
> Verarbeitung von Ereignissen, der Pseudonymisierung oder der Provisionierung, laufen die übrigen Mandanten weiter,
> und der Betreiber erfährt es.

**Zellen:** M13 unverändert. M7 unverändert, dazu `PSEUDONYMIZATION_RUN` mit einem Code außer `PERSISTENCE_UNAVAILABLE`.
M8, M9 und M16 je Lauf. Dazu:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M8 (Zusatz) | `TENANT` mit unbekanntem Mandanten; fremde Arbeit; vor `READY`, wo der Lauf es prüft | `TENANT_UNKNOWN`, `SCHEMA_VALIDATION_FAILED`, `NOT_INITIALIZED` unverändert, keine Meldung | Unit | jeder Fehler wird `PERSISTENCE_UNAVAILABLE` |
| M15 | `RecalculationWorker` je Arbeit, auch `RECALCULATION_CATCHUP` mit `catchupInterval` 1 h; `PseudonymizationRunWorker` mit `idleWait` 1 h | wie M15 in slice-775 | Unit | wie dort; `RECALCULATION_CATCHUP` ausgenommen |
| M17 | `ProvisioningWorker`: der Port scheitert mit einer Ursache, deren Text einen Prüfwert trägt | ein Logeintrag mit Arbeit und Code, ohne Text, Stapel und Ursache; `lastFailure` trägt die Ausnahme | Unit | Ausnahme an den Logger übergeben |

**Dateitabelle:** die in slice-775 gestrichenen Zeilen, dazu:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `Basiskomposition.kt`, `BlfModelComposition.kt` | update | Beobachtungs-Adapter an alle Läufe |
| `PseudonymKeyWork.kt`, `PseudonymizationRunWorker.kt` in `blf-security` | update | derselbe Lauf, derselbe Abstand |
| `ProvisioningWorker.kt` | update | Log ohne Ausnahme (M17); keine eigene Zeitsteuerung, also kein Backoff |

**Festzulegen vor dem Bau:** wo der Lauf über alle Mandanten samt Meldung liegt, den dann vier Module brauchen. Der
Plan nennt den Ort oder begründet eine Fassung je Modul.

**Start:** slice-775, slice-434 und slice-280 in `done/`; kein Slice in `in-progress/` nennt in §3
`RecalculationRunner.kt`.

**Berührungen:** slice-642 und slice-774 ändern `RecalculationRunner.kt`. slice-642 reicht dort ebenfalls den
Beobachtungs-Adapter an; wer zweiter ist, nutzt ihn. slice-642 wartet nicht auf den Folge-Slice.

**slice-775 §1, Tabelle „Ist“ (F-7),** Zeile `PSEUDONYMIZATION_RUN`, in den Folge-Slice übernommen:

> betroffen allein bei einem Code außer `PERSISTENCE_UNAVAILABLE`: dieselbe Schleife. Ein Ausfall des Schlüsselanbieters
> ist abgefangen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ursache in §1 | stimmt mit Code und Nachstellung überein |
| M1 bis M4, M6 | ohne Befund; M3 trägt, weil die gebuchten Instanzen einen späteren `nextRunAt` erhalten und die Gruppe einen Rest meldet |
| M11, M12, M14 | ohne Befund; Abbruch und Abschluss gehen vor |
| M9 (Zahlen) | stimmt: vier Zählungen, drei Logeinträge |
| M10 | nötig und ausreichend als einziger E2E-Fall |
| [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | keine neue Entscheidung nötig; Nr. 2 lässt geschlossene Fehlerbuchungen zu |
| Größe von `ProcessKernel` | kein Hindernis: rund 440 Zeilen ohne Leerzeilen und Kommentare gegen 600. Eng ist `claimDue` gegen 60 Zeilen und Komplexität 15; die Buchung gehört in eine eigene Funktion |
| `EventProcessing.kt` | Ergänzung richtig: Der Lauf über die Mandanten wirft fremde Codes weiter. Er geht in den Folge-Slice |
| slice-642, slice-774 | slice-642 nach slice-775, wie in §4; slice-774 berührt allein den Folge-Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Schnitt verzögert die Abhilfe · Prüfregel nicht im Plan · Bestandsfälle nicht genannt · Zelle
trifft den Fall nicht · Inhalt der Ausnahme im Log · Verdrahtung nicht im Plan · Ist-Angabe zu weit · Zelle ohne
Gegenstand

## Verdikt

**Baubar:** ja, geschnitten: slice-775 beginnt, sobald die Wortlaute zu F-1 bis F-4 und F-8 eingearbeitet sind und
slice-296 auf `main` liegt. Eine Nachschau ist nicht nötig, wenn sie unverändert übernommen werden. F-5 bis F-7 gehören
in den Folge-Slice und halten slice-775 nicht auf; dessen Plan braucht wegen des Orts der gemeinsamen Klasse eine
eigene kurze Nachschau.
