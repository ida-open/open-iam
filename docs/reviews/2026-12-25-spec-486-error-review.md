# Review-Report: SPEC-486 `Error` im Worker — 2026-12-25

**Review-Art:** Design (Spezifikation) · **Gegenstand:** `s-567-error.patch` (40eb306c) mit `slice-567-planwortlaut.md`,
gelesen gegen `main` `54aa0657a` und slice-775 `182e2498e`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-486, SPEC-531, SPEC-004, SPEC-119 Nr. 3, SPEC-124, SPEC-408 Nr. 7 d), SPEC-442, SPEC-454;
[LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); Planreview zu slice-567; Pläne
slice-775, slice-784; `RecalculationRunner.kt`, `ProcessKernel.kt`, `ProcessClaimPlanner.kt`, `ProcessTransitions.kt`,
`PostgresRecalculationStore.kt`, `TenantRun.kt`.

**Verfahren:** gelesen, kein Testlauf, kein Wettlauf nachgestellt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Die Zusage „höchstens einen Versuch und nie den letzten“ hält nach a) und nach einem Absturz nur mit einem Faden. A und B aus einer Übernahme haben dieselbe `leaseUntil` und werden nach dem Neustart zugleich wieder fällig. Ein Faden übernimmt A allein, ein zweiter B allein. Endet die JVM an A, während B läuft, verliert B erneut einen Versuch. Das kann sich bis zu ihrem letzten wiederholen; dann endet B in `FAILED` oder `QUARANTINED`, auch wenn sie einen Entzug trägt. `PROCESS_WORKER_THREADS` ist mindestens 2. | [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); SPEC-486 Nr. 5 e); SPEC-1010 | Patch, Nr. 5 e) · „So kostet eine Einheit“ | ja — W4 mit zwei Fäden | Unbeteiligte Einheiten |
| F-2 | MEDIUM | Die weitere Transaktion nach f) nennt keine Bedingung. Zwischen beiden kann ein anderes Replikat dieselbe Einheit geprüft und nach `PENDING` zurückgestellt haben. `RECALCULATION` behält dabei die `leaseVersion`; ein Vergleich allein darauf beendet die Einheit fälschlich. | SPEC-004 b); SPEC-486 Nr. 5 f) | `RecalculationRunner.kt` · „private fun recordFailure“ | ja — W5 | Unbedingtes Beenden |
| F-3 | LOW | Nr. 1 b) sagt „sofort“ für jeden `VirtualMachineError`, Nr. 5 f) verlangt davor eine weitere Transaktion. | SPEC-486 | Patch, Nr. 1 b) · „Sofort und unverändert“ | ja — Review | Satz widerspricht Ausnahme |
| F-4 | LOW | Nr. 5 e) gilt dem Wortlaut nach für jede Einheit mit Zählung, also auch für `PROVISIONING_ORDER`. Diese Arbeit übernimmt je Auftrag einzeln; eine eigene Gruppe verlangsamt sie ohne Nutzen. | SPEC-531 Nr. 1 | Patch, Nr. 5 e) · „bildet eine Einheit mit Zählung“ | ja — Review | Geltung zu weit |

F-1 ist dieselbe Klasse wie F-1 des Planreviews. Der Wortlaut deckt sie deshalb vollständig ab: eine Gruppe, mehrere
Gruppen und mehrere Fäden, und er nennt, was offen bleibt.

## Wortlaute

**F-1 und F-4**, Nr. 5 e): alles ab „So kostet eine Einheit“ ersetzen durch

> Je Replikat und Arbeit läuft zugleich höchstens eine Einheit, deren vorige Lease ohne Ausgang ablief. Sie belegt
> diesen Platz ab der Übernahme oder der Prüfung nach f), bis ihr Lauf endet oder ihre Lease abläuft. Ist er belegt,
> bleibt jede weitere solche unverändert fällig, ohne Übernahme und ohne Versuch, und `more` zählt sie nicht. So kostet
> eine Einheit, an der Aufrufe enden, jede andere ihrer Gruppe höchstens einen Versuch und nie den letzten, auch bei
> mehreren Fäden. Das gilt nach a), nach b) und nach einem Absturz. Endet der Prozess, verliert auch eine Einheit einer
> anderen Gruppe, die gerade in einem anderen Faden läuft, diesen Versuch; er kann ihr letzter sein. Dieser Buchstabe
> gilt für `runDue` mit `RECALCULATION` und `PROCESS_STEP`; jede andere Arbeit nach b) folgt ihrem Abschnitt.

Der Platz endet mit der Lease. Sonst hielte ein Lauf, der nie zurückkehrt, alle weiteren solchen Einheiten auf.

**F-2**, Nr. 5 f): „Eine weitere beendet die Einheit … ohne erneut zu prüfen.“ ersetzen durch

> Eine weitere beendet die Einheit wie nach einem gescheiterten letzten Versuch, ohne erneut zu prüfen, aber allein,
> wenn sie unter ihrer Sperre noch denselben Zustand, dieselbe `leaseVersion` und dieselbe abgelaufene Lease hat und ihr
> Mandant `ACTIVE` ist; sonst ändert sie nichts.

**F-3**, Nr. 1 b): „enden allein ein `VirtualMachineError`,“ ersetzen durch

> enden allein ein `VirtualMachineError` (in der Prüfung nach Nr. 5 f) nach deren weiterer Transaktion),

**Plan slice-567:**

- W4, dazu: zwei Fäden auf demselben Bestand; A und B nach Ablauf zugleich fällig, A angehalten; daneben eine
  gewöhnliche Einheit D. Erwartung: B beginnt nicht, solange A läuft, D läuft; kehrt A nicht zurück, beginnt B nach
  Ablauf der Lease von A. Rote Mutationen: kein Platz; Platz bis zur Rückkehr; `more` zählt B.
- W5, dazu: Zwischen beiden Transaktionen stellt ein anderer Aufruf die Einheit nach `PENDING` zurück, oder der Mandant
  wird gesperrt. Erwartung: Die Einheit bleibt. Rote Mutation: Vergleich allein auf `leaseVersion`.
- Akzeptierte Grenze 1 ersetzen durch den vorletzten Satz des Wortlauts zu F-1.

## Antworten auf die Fragen

- **Höchstens ein Versuch, nie der letzte:** Bei einem Faden ja, auch mit mehreren defekten Einheiten. Jede defekte
  steht nach ihrem ersten Ende allein. Verliert eine gesunde einen Versuch, läuft sie danach allein, bis ein Ausgang
  gebucht ist. Danach kann eine andere defekte sie wieder einen kosten, aber nie den letzten. Mehrere Instanzen ändern
  daran nichts, weil allein die eigene JVM endet. Bei mehreren Fäden gilt es erst mit F-1.
- **Woran erkennbar:** an vorhandenen Feldern. `RECALCULATION` steht in `IN_PROGRESS` mit abgelaufener `leaseUntil`;
  jeder gebuchte Ausgang setzt den Zustand und entfernt die Lease. Bei `PROCESS_STEP` steht `leaseUntil` noch;
  `StepProgress`, `FailedAttempt` und jedes Ende entfernen sie. Kein neues Feld nötig.
- **Verhungern:** nein. Die einzelne läuft in der Folge ihrer Fälligkeit, `more` bringt den nächsten Aufruf, und die
  übrigen Mandanten laufen je Aufruf. Mit dem Wortlaut zu F-1 warten Einheiten mit abgelaufener Lease aufeinander, je
  höchstens eine Lease lang; gewöhnliche warten nicht.
- **Entzüge:** vertretbar. Ein mitgerissener Entzug kommt einmal um eine Lease später, wie heute nach jedem Absturz.
  Verloren ginge er allein durch F-1 oder F-2.
- **Nie fälschlich, nie endlos:** Fälschlich nur nach F-2. Trifft ein flüchtiger `OutOfMemoryError` die Prüfung, endet
  eine Einheit, deren Versuche verbraucht sind; ohne diese Regel startete ein fester Fehler die JVM ohne Ende neu.
  Endlos bleibt allein eine Einheit ohne Zählung, so in Nr. 5 c) festgelegt.
- **slice-775:** verträglich, wenn der Patch nach dessen Closure auf `main` kommt. `TenantRun` fängt heute allein
  `Exception`, M8 belegt „`Error` sofort“; W13 löst diesen Teil ab.
- **slice-784:** verträglich; besser vorher. F-1 wird mit seinen Fäden wirksam. Seine Rücknahme eines Versuchs nach
  einer Sperre des Mandanten gilt vor der Frage nach dem letzten Versuch.
- **ADR:** nicht nötig. Kein neuer Port, kein Feld, keine Modulkante; auch der Platz zu F-1 lebt allein im Prozess.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-119 | Aufträge werden einzeln übernommen; ohne Befund außer F-4 |
| SPEC-124, SPEC-454 | Ladeabweisung und Warteschritte ohne Versuch bleiben; Gruppe einer Activity verträglich |
| SPEC-408 Nr. 7 d) (5) | Paare einzeln nach Ablauf der Lease; dieselbe Regel, kein Widerspruch |
| SPEC-442 | die weitere Transaktion beginnt nach dem Ende der ersten; kein Ereignis verlangt |
| SPEC-492 | Zeilen der Outbox haben keine Zählung; Nr. 5 c) gilt |
| Kennzeichnung | „jeder `Error` des Aufrufs“ deckt mehrere Mandanten; ohne sie gilt c) |
| [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) | `Error` bricht die Operation ab und wird nicht umgesetzt; bleibt so |
| Lastenheft, Decken-Regel | keine Änderung nötig; kein Verweis auf ADR oder Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Unbeteiligte Einheiten · Unbedingtes Beenden · Satz widerspricht Ausnahme · Geltung zu weit

## Verdikt

**Nicht frei** wegen F-1. Mit dem Wortlaut zu F-1 frei; F-2 gehört in denselben Patch, F-3 und F-4 blockieren nicht.
Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.

## Nachtrag: Platz bei der Prüfung nach dem letzten Versuch (r3)

Gelesen: `s-567-error-r3.patch` (1a41b8dc), Nr. 5 e) und f), dazu W4 und W5 in `slice-567-planwortlaut.md`.

**Der neue Satz ist richtig.** Bei der Prüfung nach f) ist die Lease schon abgelaufen; nach meinem Wortlaut wäre der
Platz dort sofort frei gewesen. Zwei Lücken bleiben. Die zweite stand schon in meinem Wortlaut.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-5 | MEDIUM, blockiert | Hängt die Prüfung, etwa an einer toten Verbindung zur Datenhaltung, bleibt der Platz dauerhaft belegt. Eine Zeitgrenze für ihre Anweisungen legt die Spezifikation nicht fest. In diesem Replikat läuft dann in keinem Mandanten mehr eine Einheit mit abgelaufener Lease, auch kein Entzug. | SPEC-486 Nr. 5 e) | r3 · „eine nach f) geprüfte“ | ja — W5 | Platz ohne Ende |
| F-6 | MEDIUM, blockiert | Der Platz wird mit dem `VirtualMachineError` frei, bevor der Rückruf die JVM beendet. Ein zweiter Faden kann B in diesem Fenster übernehmen, und B verliert einen weiteren Versuch. Das kann sich bei jedem Versuch von A wiederholen. | [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); SPEC-486 Nr. 5 a) und e) | r3 · „bis ihr Lauf endet“ | ja — W4 | Unbeteiligte Einheiten |

**Wortlaut**, Nr. 5 e): „Eine übernommene belegt … weiteren Transaktion endet.“ ersetzen durch

> Eine übernommene belegt diesen Platz, bis ihr Lauf endet oder ihre neue Lease abläuft, eine nach f) geprüfte, bis die
> Prüfung samt der weiteren Transaktion endet, auch mit einem Fehler, längstens für `ORDER_LEASE_DURATION` (SPEC-164) ab
> Beginn der Prüfung. Endet der Lauf oder die Prüfung mit einem `VirtualMachineError`, wird der Platz nicht wieder frei;
> der Worker nimmt dann nach a) ohnehin keine Einheit mehr an.

**Plan slice-567:**

- W4, dazu: A wirft einen `StackOverflowError`, ein zweiter Faden ruft `runDue` vor dem Rückruf auf; B wird nicht
  übernommen. Rote Mutation: Platz nach einem `VirtualMachineError` frei.
- W5, dazu: Die angehaltene Prüfung kehrt nicht zurück; nach `ORDER_LEASE_DURATION` beginnt die andere Einheit. Die
  weitere Transaktion wirft einen `LinkageError`; der Platz ist danach frei. Rote Mutationen: Platz bis zur Rückkehr der
  Prüfung; Platz nach einem Fehler der weiteren Transaktion belegt.

**Antworten:** Ein anderer `Error` in der weiteren Transaktion gibt den Platz frei; der nächste Aufruf prüft erneut. Mit
dem Wortlaut hält die Zusage aus F-1. Offen bleibt ein Lauf, der seine Lease überdauert und erst danach die JVM beendet;
das nimmt F-1 bewusst hin, damit ein hängender Faden niemanden dauerhaft aufhält.

**Verdikt zu r3: nicht frei**, mit diesem Wortlaut frei, ohne weitere Nachschau.
