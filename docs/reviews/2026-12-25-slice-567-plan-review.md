# Review-Report: Planreview slice-567 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-567 auf `main` `ffcd48394`; verglichen mit den Zweigen von slice-775
`182e2498e` und slice-280 `71b3bbfe9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-486 Nr. 1 und Nr. 5, SPEC-531 Nr. 5, SPEC-382 Nr. 1 b), SPEC-004, SPEC-119 Nr. 3, SPEC-454
Nr. 3 c), SPEC-455, SPEC-992, SPEC-993;
[LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); Festlegung F03 aus slice-558; Pläne
slice-280, -711, -739, -745, -777, -784, -788; `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf. Den Unterschied der Spezifikation bis
`main` `8274fd7c5` habe ich allein nach den hier berührten Stellen durchsucht.

**Schon gebaut:** nichts von der Behandlung. Jeder Worker fängt allein `RuntimeException`; ein `Error` beendet heute
seinen Faden still. Vorhanden sind die Weitergabe des `Error` (`TenantRun` auf slice-775 fängt allein `Exception`), das
Zurückrollen der Transaktion und `ObservabilityPort.gauge`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Neustart nach einem `Error` verbraucht die Versuche unbeteiligter Einheiten. `RECALCULATION` übernimmt bis zu 16 Aufträge, `PROCESS_STEP` bis zu 500 Instanzen in einer Transaktion und arbeitet sie danach der Reihe nach ab. Wirft eine davon einen `LinkageError`, laufen die übernommenen dahinter nicht, ihre Lease läuft ab und zählt. Die defekte steht jedes Mal wieder davor. Nach der Höchstzahl enden auch die gesunden, ohne je gelaufen zu sein, darunter ein Entzug. Heute steht der Faden nach dem ersten Mal; der Plan macht daraus eine Schleife, die sie verbraucht. | [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); SPEC-486 Nr. 5 b) | `RecalculationRunner.kt` · „batch.claimed.count“; `ProcessKernel.kt` · „picked.claimed.count“ | ja — W4 | Unbeteiligte Einheiten |
| F-2 | MEDIUM | Der Worker kann b) und c) nicht unterscheiden. `runDue` reicht den `Error` unverändert weiter; der Worker kennt nur die Arbeit. In `PROCESS_STEP` gibt es beides, Schritt mit Lease und `BRANCH` ohne, ebenso in `RECALCULATION` und `PROVISIONING_ORDER` ein `Error` vor der Lease (Suche, Laden, Übernahme). Weder Plan noch Spezifikation nennt den Weg. | SPEC-486 Nr. 5 b) und c) | `ProcessWorker.kt` · „private fun run“ | ja — W2, W3 | Information fehlt |
| F-3 | MEDIUM | „Der Auftrag endet nach seiner Zählung“ gilt nicht immer. Nach dem letzten Versuch prüft die Übernahme noch einmal: `PROCESS_STEP` wertet den Schritt erneut aus, `RECALCULATION` lädt die Stände erneut. Derselbe `Error` fällt dann in der Transaktion der Übernahme, ohne Lease. Die Einheit endet nie, und mit c) hält sie die ganze Arbeit des Replikats an. | SPEC-486 Nr. 5 b), SPEC-454 Nr. 3 c) | `ProcessClaimPlanner.kt` · „verifyExpiredLease“; `RecalculationRunner.kt` · „expireFailure“ | ja — W5 | Zusage nicht erfüllbar |
| F-4 | MEDIUM | Zwei Worker haben keinen Träger. `PseudonymizationRunWorker` (slice-280) läuft auf dessen Zweig ohne Behandlung, und der Plan von slice-280 nennt sie nicht, obwohl §1 sie ihm zuweist. slice-745 schließt sie aus und verweist hierher, dieser Plan nennt dessen Worker aber nicht. Das Ziel „drei Worker“ und der Messbefehl in §1 sind überholt. | SPEC-486 Nr. 5 | Plan §1; slice-745 §1 | ja — `git grep` | Fall ohne Träger |
| F-5 | MEDIUM | `ProvisioningWorker` hat weder Faden noch Zeitsteuerung; `runOnce` läuft im Faden des Aufrufers. „Neuer Faden“, „beendet alle Fäden“ und die Wartezeit haben dort keinen Gegenstand. Der Plan verlangt sie trotzdem. | SPEC-531 Nr. 5 | `ProvisioningWorker.kt` · „fun runOnce“ | ja — W8 | Aufbau nicht herstellbar |
| F-6 | MEDIUM | Matrix und Satztabelle fehlen; der Plan sagt es selbst. Nicht genannt sind: mehrere Fäden, zwei Fehler zugleich, `close` während der Wartezeit, `onFatal` aus dem eigenen Faden (`close` wartet auf ihn und käme nie zurück), Scheitern des Logs, Abmelden des Momentwerts. | Modul 5, Ziel-Form Slice | Plan §3 | ja — Review | Matrix fehlt |
| F-7 | LOW | slice-745 ist fachlich kein Vorgänger. Er bringt einen Worker mehr; wer als Zweiter auf `main` geht, bindet ihn an. | Modul 5, Trigger | Plan §4 | ja — Review | Entflechtung |

F-1 bis F-3 brauchen je einen Satz der Spezifikation, bevor der Slice beginnt. F-4 bis F-7 sind mit den Wortlauten unten
behoben.

## Fragen an den Architect, mit Empfehlung

**Frage 1 (F-1): Was geschieht mit den Einheiten, die derselbe Aufruf schon übernommen hat?**
Empfehlung: Der Aufruf bearbeitet sie noch und wirft den ersten `Error` danach. Einzeln zu übernehmen kostet je Einheit
eine Transaktion; die Lease zurückzugeben braucht einen neuen Übergang samt Nachweis in `process-proof`.
Satz für SPEC-486 Nr. 5 b):

> Hat der Aufruf weitere Einheiten derselben Gruppe schon übernommen, bearbeitet er sie noch und endet danach mit dem
> ersten `Error`; einen weiteren verwirft er, dessen Einheit kommt ebenso nach dem Ablauf ihrer Lease wieder. Danach
> beginnt der Aufruf keine Gruppe und keinen Mandanten mehr. Ein `VirtualMachineError` endet sofort.

In Nr. 1 b) wird „Sofort und unverändert enden allein ein `java.lang.Error` (Nr. 5)“ zu „Unverändert enden allein ein
`java.lang.Error` (Nr. 5, sofort bis auf die Einheiten nach Nr. 5 b))“.

**Frage 2 (F-2): Woher weiß der Worker, ob die Einheit zählt?**
Empfehlung: Die Umsetzung merkt am laufenden Faden, dass dieser `Error` aus einer Einheit mit Lease kam; der Worker
fragt danach mit demselben `Error`. Der Träger liegt in `blf-model` neben `TenantRun`, ohne Port und ohne Änderung am
`Error`. Ohne Merker gilt c): Eine vergessene Stelle hält dann an, statt endlos zu laufen.
Satz für SPEC-486 Nr. 5, vor a):

> Die Umsetzung kennzeichnet für den Worker, ob der `Error` aus einer Einheit nach b) mit gehaltener Lease kam; ohne
> diese Kennzeichnung gilt c). Der `Error` selbst bleibt unverändert.

**Frage 3 (F-3): Was gilt für einen `Error` bei der Prüfung nach dem letzten Versuch?**
Empfehlung: Er zählt wie ein gescheiterter letzter Versuch, und die Einheit endet wie nach jedem anderen Fehler.
Satz für SPEC-486 Nr. 5 b):

> Trifft ein solcher `Error` die Prüfung einer Einheit, deren Versuche verbraucht sind und deren letzte Lease
> abgelaufen ist, gilt der letzte Versuch als gescheitert, und die Einheit endet in derselben Transaktion; der Aufruf
> meldet den `Error` nicht.

Eine ADR ist aus meiner Sicht nicht nötig: Alle drei Sätze führen Nr. 5 aus.

## Wortlaut §1

> **Ziel:** Ein `java.lang.Error` lässt keinen Worker still stehen, kostet keine unbeteiligte Einheit einen Versuch und
> ist für den Betreiber sichtbar. Das gilt für jeden Worker, der beim Start des Slice auf `main` liegt:
> `RecalculationWorker`, `ProcessWorker`, `PseudonymizationRunWorker` (heute allein der Abgleich des Schlüsselbestands)
> und `ProvisioningWorker`. Messbefehl: `git grep -ln 'runDue(' -- '*/adapter/driving/*.kt'`.
>
> **Ausdrücklich NICHT in diesem Slice:**
>
> - `ISSUER_REJECTION_SUMMARY` — slice-745. Wer von beiden als Zweiter auf `main` geht, bindet dessen Worker an die
>   Behandlung und ergänzt W3.
> - `EVENT_DELIVERY` — slice-711; Pseudonymisierungslauf mit Lease — slice-739; Quellenlauf — slice-510.
> - Limits und Fehlerdaten am Laufzeiteinstieg — slice-290.
> - Keine Zeitsteuerung für `ProvisioningWorker`.
> - Keine Zählung für Arbeiten ohne Zählung — in F03 verworfen.

Das Risiko „kein Träger für den Schlüsselabgleich“ in §6 entfällt; Ausgang: dieser Slice.

## Wortlaut §2, Liefer-Punkte

> - [ ] **Anhalten der JVM:** W1, W6, W7 und W10.
> - [ ] **Fortsetzen oder anhalten:** W2 bis W5, W8 und W9.
> - [ ] **Meldung:** W11 und W12; die Betreiberanleitung nennt beide Metriken und den Neustart.

Die übrigen Haken bleiben.

## Wortlaut §3

**Matrix.** „Anderer `Error`“ ist ein geworfener `LinkageError`. Jeder Fehler wird geworfen, nie ausgelöst. Je Worker
heißt: `RecalculationWorker`, `ProcessWorker`, `PseudonymizationRunWorker`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W1 | `OutOfMemoryError` und `StackOverflowError` aus `runDue`, je Worker, mit und ohne `onFatal` | `onFatal` genau einmal mit demselben Fehler; danach kein Aufruf von `runDue`, und alle Fäden enden; ohne Rückruf endet allein der Worker | Unit | Faden läuft weiter; Rückruf je Faden; `StackOverflowError` wie ein anderer `Error` |
| W2 | anderer `Error` aus einer Einheit mit Lease: `RECALCULATION`, `PROCESS_STEP`, `PROVISIONING_ORDER` vor und nach dem ersten schreibenden Aufruf | die Arbeit läuft weiter; die Einheit kommt nach Ablauf der Lease wieder und endet nach ihrer Höchstzahl (`QUARANTINED` bzw. `FAILED`) | Unit | Arbeit hält an; Ablauf zählt nicht |
| W3 | anderer `Error` ohne Zählung, je ein Fall: `RULE_ACTIVATION`, `RECALCULATION_CATCHUP`, `EVENT_PROCESSING`, `BRANCH` in `PROCESS_STEP`, `PROCESS_WAKE`, `PROCESS_ABORT`, `PROCESS_CLEANUP`, Abgleich des Schlüsselbestands; dazu `RECALCULATION` und `PROVISIONING_ORDER` vor der Übernahme | kein zweiter Aufruf dieser Arbeit; die übrigen Arbeiten desselben Workers laufen weiter | Unit | Einheit ohne Zählung fortsetzen; ganzer Worker hält an; fehlende Kennzeichnung gilt als gezählt |
| W4 | drei übernommene Einheiten A, B und C, der `Error` fällt bei A, bei B, bei A und B; für `RECALCULATION` und `PROCESS_STEP`; mit zweitem Mandanten | C läuft im selben Aufruf und verliert keinen Versuch; der Aufruf endet mit dem ersten `Error`; der zweite Mandant ist beim nächsten Aufruf an der Reihe; ein `OutOfMemoryError` bei A beendet sofort | Unit | Abbruch nach A: C endet ohne einen Lauf nach der Höchstzahl |
| W5 | verbrauchte Versuche, letzte Lease abgelaufen, die erneute Prüfung wirft einen anderen `Error`; für `RECALCULATION` und `PROCESS_STEP`, auch über `advance` | die Einheit endet; eine zweite fällige Einheit desselben Mandanten wird übernommen; ein `OutOfMemoryError` verlässt den Aufruf | Unit | `Error` verlässt die Übernahme; auch `VirtualMachineError` gefangen |
| W6 | `RecalculationWorker` mit zwei Fäden: a) beide zugleich mit `OutOfMemoryError`; b) einer damit, der andere in einem laufenden Aufruf; c) beide zugleich in einer Arbeit, die angehalten wird | a) ein Rückruf; b) der Rückruf wartet nicht auf den anderen Faden; c) nach dem Anhalten beginnt kein Faden sie mehr, ein laufender Aufruf endet | Unit | Rückruf nach dem Warten; Anhalten je Faden |
| W7 | `onFatal` a) ruft `close` des Workers, b) wirft; c) das Schreiben der Logzeile wirft | a) kehrt zurück; b) der Worker ist beendet; c) der Rückruf läuft dennoch | Unit | `close` wartet auf den eigenen Faden; Log vor dem Rückruf ohne Schutz |
| W8 | `ProvisioningWorker.runOnce`: `OutOfMemoryError`; anderer `Error` mit und ohne Lease; danach ein weiterer Aufruf | 0 bearbeitet, keine weitere Gruppe; mit Lease bearbeitet der nächste Aufruf wieder; ohne Lease und nach `OutOfMemoryError` ruft er `runDue` nicht mehr | Unit | `Error` erreicht den Aufrufer; angehaltene Arbeit läuft wieder an |
| W9 | Fortsetzen: Wartezeit, dann ein neuer Faden; `close` während der Wartezeit; Abbruch des Fadens | nicht vor der Wartezeit; nach `close` entsteht kein Faden; genau so viele Fäden wie vorher | Unit | sofortiger Neustart; Faden nach `close`; alter und neuer Faden zugleich |
| W10 | Basiskomposition: Rückruf an jedem Worker | die austauschbare Stelle erhält den Aufruf mit Status 1; ihr Standardwert ist `Runtime.halt` | Unit | ein Worker ohne Rückruf; `exit` statt `halt` |
| W11 | Logzeile bei W1, W2 und W3; der Fehler trägt einen Prüfwert als Nachricht und Ursache | eine Zeile je Fehler mit `operation` und `error` (`VIRTUAL_MACHINE_ERROR` bzw. `ERROR`), sonst weder Typ noch Nachricht noch Stapel; auch ohne Adapter | Unit | Typ oder Ausnahme im Log |
| W12 | Momentwert vor und nach dem Anhalten, zwei angehaltene Arbeiten, nach `close`, ohne Adapter | vorher kein Wert, danach je Arbeit 1 mit `work`; `iam.work.halted` für `PROVISIONING_ORDER`; nach `close` abgemeldet; ohne Adapter ohne Wirkung | Unit | Zähler statt Momentwert; Name des Kerns für die IAM-Arbeit; nicht abgemeldet |

**Satztabelle**

| Satz | Ausgang |
|---|---|
| SPEC-486 Nr. 5, Einleitung: `Error` unverändert, Transaktion ohne Wirkung, Lease bleibt | W2; an `TenantRun`: Ausnahme, slice-775 M8 |
| ebenda, neu: Kennzeichnung; ohne sie gilt c) | W2, W3 |
| Nr. 5 a): Fäden, keine Einheit mehr, Zeile, Rückruf, `halt(1)`, ohne Rückruf | W1, W6, W7, W10 |
| Nr. 5 b): Zeile, Wartezeit, neuer Faden, Ende über die Zählung | W2, W9, W11 |
| ebenda, neu: übernommene Einheiten der Gruppe; Prüfung nach dem letzten Versuch | W4, W5 |
| ebenda: Pseudonymisierungslauf, `DOMAIN_PROVISIONING_ORDER`, Neuableitung, Quellenlauf | Ausnahme: slice-739, slice-660, slice-510; die Neuableitung trägt der Slice ihres Workers |
| Nr. 5 c): Arbeit hält an, übrige laufen; Neustart nimmt sie wieder auf | W3, W6, W8; Neustart: der Zustand liegt allein im Worker, Review |
| ebenda: Beginn eines Quellenlaufs, Probelauf | Ausnahme: slice-510 |
| Nr. 5 d), SPEC-128 | W11 |
| SPEC-531 Nr. 5, SPEC-993 | W8, W12 |
| SPEC-531 Nr. 5 mit SPEC-486 Nr. 5 b): neuer Faden bei `PROVISIONING_ORDER` | Ausnahme: der Worker hat keinen eigenen Faden (W8) |
| SPEC-992, SPEC-455 Nr. 2 c) und Nr. 5 | W12 |

**Dateitabelle**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| neue Klasse in `blf-model` neben `TenantRun.kt` | neu | Kennzeichnung am Faden (Frage 2), dazu die gemeinsame Behandlung: Fehlerart, angehaltene Arbeiten, Rückruf einmal, Zeile, Momentwert |
| `FrameworkLog.kt` (`blf-model`) | update | Momentwert an- und abmelden, ohne Adapter ohne Wirkung |
| `RecalculationWorker.kt` | update | Behandlung, neuer Faden |
| `RecalculationRunner.kt` | update | Kennzeichnung, Rest der Gruppe, Prüfung nach dem letzten Versuch |
| `ProcessWorker.kt`, `WorkRounds.kt` | update | Behandlung; angehaltene Arbeit fällt aus dem Takt |
| `ProcessKernel.kt`, `ProcessClaimPlanner.kt` | update | wie `RecalculationRunner.kt` |
| `PseudonymizationRunWorker.kt` | update | Behandlung |
| `ProvisioningWorker.kt`, `OrderProcessor.kt` | update | Behandlung in `runOnce`; Kennzeichnung |
| `Basiskomposition.kt` | update | Rückruf hinter einer austauschbaren Stelle, Beobachtungs-Adapter an die Worker |
| Tests: `RecalculationWorkerTest.kt`, `ProcessWorkerTest.kt`, `BasiskompositionTest.kt`, neue Klassen in `blf-model`, `blf-security` und `open-iam-provisioning` | neu / update | Zellen |
| `docs/user/auftraege-und-warteschlangen.md`, `docs/user/komposition.md` | update | Metriken, Neustart, Rückruf |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update, soweit nötig | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

Die Behandlung steht einmal in `blf-model`, nicht je Worker: Jeder dieser Worker darf das Modul schon verwenden, auch
`open-iam-provisioning`. Ohne sie entstehen vier Fassungen, und slice-745 und slice-711 schreiben die fünfte und
sechste.

**Größe:** etwa 11 Kotlin-Dateien im Hauptquelltext (Schätzung). Wird es zu viel, ist die Schnittstelle: W4 und W5 mit
`RecalculationRunner.kt`, `ProcessKernel.kt` und `ProcessClaimPlanner.kt` zuerst, die Worker danach. Umgekehrt nicht:
Ohne W4 schadet der Neustart.

## Wortlaut §4, Start

> slice-777 liegt in `done/` (und mit ihm slice-775 und slice-280). Die drei Sätze zu SPEC-486 Nr. 1 b) und Nr. 5
> stehen auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt`, `ProcessClaimPlanner.kt`,
> `ProcessWorker.kt`, `RecalculationRunner.kt`, `OrderProcessor.kt` oder die Basiskomposition (Ort: die Pläne in
> `in-progress/`), namentlich slice-784, slice-785 und slice-788. slice-745 und slice-711 halten den Start nicht
> an. Der Nutzer gibt den Bau eigens frei.

**Reihenfolge zu slice-784:** besser danach. slice-784 gibt dem `ProcessWorker` mehrere Fäden und eine Frist beim
Abschalten; W6 und W9 gelten dann auch für ihn. Beginnt dieser Slice vorher, nimmt slice-784 beide Zellen auf.

Die Rückführung „eine Arbeit hat weder eine Zählung noch eine Nennung in c)“ entfällt: c) nennt jede andere Einheit.

## Nachträge an andere Pläne

- **slice-280:** nichts zu bauen. Im Plan genügt: „Behandlung eines `java.lang.Error` im Worker — slice-567.“
- **slice-745:** im Ausschluss ergänzen: „Wer als Zweiter auf `main` geht, bindet den Worker an die Behandlung.“
- **slice-739:** Für seinen Lauf mit Lease eine Zelle wie W2 und W4 aufnehmen; die Ausnahme in seiner Satztabelle nennt
  slice-567, dieser baut den Lauf aber nicht.
- **slice-711:** Z4 und I4 behalten; Bindung über die gemeinsame Behandlung.
  „oder nicht in `in-progress/`“ kann bleiben.
- **wave-004-kern:** „slice-280 → slice-745 → slice-567“ wird „slice-280 → slice-777 → slice-567“.

## Negativbefunde

- `PROVISIONING_ORDER` übernimmt je Auftrag einzeln; F-1 trifft ihn nicht. Eine ohne schreibenden Aufruf abgelaufene
  Lease zählt dort als lesende Wiederholung und endet ebenso in `QUARANTINED`.
- `PostgresUnitOfWork` rollt bei jedem `Throwable` zurück und wirft ihn weiter; die Transaktion bleibt ohne Wirkung.
- `DefaultAuthorizationStep` schreibt bei `Error` sein Log geschützt und wirft den ursprünglichen Fehler.
- Rückruf als Parameter des Workers: keine Änderung an `blf-api` oder `open-iam-api`.
- E2E: Kein Fall braucht eine Testumgebung; die Läufe an der Closure genügen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 5 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Unbeteiligte Einheiten · Information fehlt · Zusage nicht erfüllbar · Fall ohne Träger · Aufbau
nicht herstellbar · Matrix fehlt · Entflechtung

## Verdikt

**Baubar: nein**, bis die drei Sätze zu SPEC-486 stehen (Fragen 1 bis 3). Danach baubar nach slice-777, ohne slice-745.
