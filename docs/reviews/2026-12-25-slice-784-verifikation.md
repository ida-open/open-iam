# Verifikations-Report: slice-784 — Fäden, Abschalten und Mandantensperre im Prozess-Worker — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** slice-784 am Stand `e5174200c`, Diff gegen `main` `339d8eb89`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand ist davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von slice-784, [Review samt Nachschau](2026-12-25-slice-784-review.md), Plan von slice-522
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)
- [SPEC-301](../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 1 f),
  [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 2, 4 und 7,
  [SPEC-454](../../spec/specification.md#spec-454--prozess-port) Nr. 3 c) und Nr. 7,
  [SPEC-486](../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) Nr. 1,
  [SPEC-1010](../../spec/specification.md#3-defaults-und-konstanten)
- [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

**Selbst gefahren**, in einer Wegwerfkopie von `e5174200c` auf JDK 21: die Tests des Workers, `ProcessLifecycleTest`,
`ProcessTenantLockTest`, `KompositionsStartTest`, `AbschaltenTest` und `ArchiveTransportTest`; acht eigene Mutationen;
eine Wiederholungsmessung; `stempel.sh check` mit der Einheitenliste aus dem Arbeitsbaum. **Nicht gefahren:**
`make gates`, `make integration-test`, E2E.

---

## Kritikalität

- **Sperre des Mandanten: sicherheitskritisch.** Zählt sie als Versuch, endet eine Instanz `FAILED`, und ein Entzug
  bleibt aus.
- **Fäden und Abschalten: korrektheitskritisch.** Schreibt ein später Schritt fest, wirkt er neben dem Replikat, das
  ihn wiederaufnimmt; hält ein Schritt alle auf, verzögern sich Entzüge anderer Mandanten.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Fäden (F1, F3 bis F5) | erfüllt | Code gelesen; jede Zelle hat ihre Fälle. Mutationen H, E, A, B, C und F rot. Zwei Schwächen der Fälle: V-1, V-2 |
| Sperre des Mandanten (F2) | erfüllt auf der Stufe Unit | `attemptsBefore` folgt dem Wortlaut von `SPEC-454` Nr. 3 c), über `runDue` und `advance`, auch für die Höchstzahl. Mutation D rot. E2E-Fall gelesen, sein Lauf auf dem Endstand steht aus |
| Jede Zelle mit Fall und roter Mutation, Satztabelle | erfüllt | Zellen und Satztabelle stimmen mit dem Code überein. Die Mutation des Beispiels (F-3) führt der Plan am Stand `e5174200c` richtig nicht als gesehen |
| `@spec`, Matrix | erfüllt | Alle neuen Fälle tragen Tags, außer einem ohne eigene Festlegung in `WorkRoundsTest`. Matrix in `2b7940fe7` neu erzeugt, `SPEC-1010` mit vier Nachweisen |
| `make stempel-check` | erfüllt | Selbst gefahren: gültig, keine Integrations- oder Generator-Einheit genannt |
| E2E-Targets an der Closure | offen | Der Diff ändert die Komposition; beide Targets sind geschuldet |
| `make e2e-embedded` vor dem Review | erfüllt mit Einschränkung | Nach Angabe des Koordinators auf `c118373f3` 316 von 317; rot war `NeuberechnungTest` wegen des alten Fadennamens, angepasst in `f146bb1ad`. Den Lauf habe ich nicht gesehen |
| `make gates` | erfüllt auf `2b7940fe7` | Der Nachweis im Arbeitsbaum nennt diesen Commit; `e5174200c` ändert danach allein eine Zeile im Plan. Nach V-1 neu |
| Review | erfüllt | F-1 bis F-4, F-6 und N-1 bis N-3 sind umgesetzt; N-1 ist hier gegengelesen |
| Closure-Notiz, Register, Risiken, Paarungen | offen | §7; ein Risiko in §6 ohne Ausgang |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Korrektur zu N-1 (`6df815a9c`)

**Richtig.** `Basiskomposition.close` führt sieben Schritte über `closeAll` aus. Jeder läuft, auch wenn ein früherer
scheitert; geworfen wird der erste Fehler, die weiteren hängen an ihm. Auch `closeWithin` beendet jeden Worker nach dem
Scheitern eines früheren, und der Zustand wird trotzdem `CLOSED`.

- **Unterbrechung:** Der Worker beendet sein Warten und setzt das Zeichen wieder, der Archivtransport ebenso. Er meldet
  danach die Metrik ab. Brokereingang und Vorrat warten auf nichts, was eine Unterbrechung abbricht.
- **Restarbeit nach einer Unterbrechung:** Der Faden des Archivtransports kann noch laufen, während der Vorrat schließt.
  Seine geliehene Verbindung schließt die Rückgabe; eine neue bekommt er nicht.
- **Zweites `close` nach einem Fehler:** liefert 0. Das ist jetzt unschädlich, weil kein Teil offen bleibt.
- **Rückgabe bei einem Fehler:** Die Zahl der laufenden Aufrufe geht dann verloren. Das KDoc sagt, dass `close` wirft.
- **Beide Fälle zeigen, was sie behaupten**, siehe Mutationen A bis C und F.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Zwei Fälle scheitern gelegentlich am unveränderten Code. Beide verlangen sofort nach `close(Duration.ZERO)` genau einen laufenden Aufruf. Der zweite Faden fragt alle 10 ms nach Arbeit; trifft ihn das Schließen mitten in einem leeren Aufruf, sind es zwei. `make gates` wird dann ohne Fehler im Code rot | DoD: `make gates` grün | `ProcessLifecycleTest.kt` · 117 und 144 | ja — 2 von 500 Wiederholungen des zweiten Falls rot, dazu einmal in einem gewöhnlichen Lauf; mit dem Vorschlag 0 von 1000 | Fall hängt an der Einteilung der Fäden |
| V-2 | LOW | Kein Fall hält, dass die Komposition `CLOSED` erreicht, bevor Archivtransport und Brokerrollen enden. Der Code ist richtig. Steht der Wechsel zuletzt, bleiben alle Fälle grün; ein Schritt könnte dann nach der Frist festschreiben, solange der Archivtransport noch endet | Plan §3 „erreicht `CLOSED`, bevor …“; [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 7 | `Basiskomposition.kt` · `close(timeout)` | ja — Mutation I grün; mit dem Vorschlag rot | Zusage ohne Prüfform |
| V-3 | LOW | Die Frage aus F-2 des Reviews an den Architect hat keinen Träger: Soll ein geordnetes Abschalten nicht begonnene Übernahmen zurückgeben? Weder dieser Plan noch ein offener Slice nennt sie. §8 nennt genau diese Beobachtung (`BEO-ALL/uebergebener-befund-ohne-traeger`) | Review F-2 | Plan §6 | ja — Suche in `open/` und `in-progress/` | Übergabe ohne Gegenstück |
| V-4 | LOW | Die Anleitung nennt als vor der Komposition zu beenden nur Neuberechnung und Schlüsselabgleich. Der selbst gebaute Zeitplan der Provisionierung fehlt; das KDoc von `close` verlangt auch ihn. Läuft er weiter, bekommt ein laufender Aufruf keine Verbindung mehr | KDoc von `Basiskomposition.close`, Grenze | `docs/user/komposition.md` · unter der Tabelle der Worker | ja — Lesen | Anleitung enger als die Grenze |
| V-5 | INFO | §3 führt `ArchiveTransportTest.kt` und die Änderung am Plan von slice-522 nicht. Eine KDoc-Zeile von `close` ist nach N-2 nicht umbrochen | Plan §3 | Plan §3; `Basiskomposition.kt` | ja — Diff | Plan-Tabelle hinter dem Diff |

### Vorschläge

**V-1:** An beiden Stellen vor `assertEquals(1, worker.close(Duration.ZERO))`:

```kotlin
// Der andere Faden darf einen leeren Aufruf noch beenden; der angehaltene bleibt.
while (worker.close(Duration.ZERO) > 1) Thread.onSpinWait()
```

Nach dem ersten `close` beginnt kein Aufruf mehr, die Zahl fällt also nur noch bis zum angehaltenen. Hängt sie,
endet der Fall an seiner Zeitgrenze von 20 Sekunden.

**V-2:** In `KompositionsStartTest`, Fall „Ein gescheitertes Ende eines Teils lässt die übrigen Teile enden“, fragt das
Abmelden der Metrik den Prozesskern:

```kotlin
val closing = AtomicReference<Basiskomposition>()
val late = AtomicReference<Throwable?>()
// im Beobachter
Registration {
    late.set(runCatching { closing.get().processes.claim(TenantId("t")) }.exceptionOrNull())
    throw failure
}
// vor bzw. nach app.close()
closing.set(app)
assertEquals(ErrorCode.NOT_INITIALIZED, (late.get() as? BlfException)?.code)
```

In der Tabelle der gesehenen Mutationen, F4: „die Komposition erreicht `CLOSED` erst nach dem Ende der übrigen Teile“.

**V-3:** In §6 des Plans:

> - Ein geordnetes Abschalten kostet auch übernommene, noch nicht begonnene Schritte einen Versuch; beim letzten
>   endet die Instanz `FAILED`, und ein Entzug bleibt aus. Offen ist, ob das Abschalten sie zurückgeben soll;
>   das entscheidet der Architect (Review F-2). — **Ausgang:** bei der Closure.

Bleibt die Frage bei der Closure offen, geht sie als DoD-Punkt an slice-522.

**V-4:** In `docs/user/komposition.md` statt „Neuberechnung und Schlüsselabgleich beenden Sie vor ihr“:

> Neuberechnung, Schlüsselabgleich und Ihren Zeitplan der Provisionierung beenden Sie vor ihr

**V-5:** `ArchiveTransportTest.kt` in die Zeile von `AbschaltenTest.kt` aufnehmen, slice-522 als „update, übernimmt
Frist und Zählung aller Worker“ eintragen, die KDoc-Zeile umbrechen.

## Startfehler, den `close` verdeckt

Gehört **nicht in diesen Slice**, sondern als DoD-Punkt zu slice-522. Das Verhalten bestand vorher, `closeAll` macht es
weder häufiger noch schlimmer: Alle Teile enden jetzt auch in diesem Fall. Verloren geht allein die Ursache; dafür legt
[SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 4 den Code von
`InitializationFailed` fest, und `initialize` baut slice-522. Wortlaut:

> - [ ] **Startfehler bleibt sichtbar**, übernommen aus slice-784: Scheitert die Initialisierung und danach auch das
>       Schließen der Komposition, wirft sie den Fehler der Initialisierung mit seinem Code; der Fehler des Schließens
>       hängt an ihm als `suppressed`. Fall: Der Start scheitert nach der Anmeldung der Momentmetrik, und ihr Abmelden
>       wirft. Rote Mutation: Der Fehler des Schließens verlässt den Start.

## Mutationen

Grundlauf grün: 47 Fälle in acht Klassen. Je Mutation derselbe Lauf.

| Mutation | Ergebnis |
|---|---|
| A: Schritte von `close` nacheinander, ohne `closeAll` | rot (`KompositionsStartTest`, gescheitertes Ende); `ProcessLifecycleTest` daneben zufällig rot, V-1 |
| B: Archivtransport setzt das Unterbrechungszeichen nicht wieder | rot (`ArchiveTransportTest`, `KompositionsStartTest`) |
| C: Worker setzt das Unterbrechungszeichen nicht wieder | rot (`KompositionsStartTest`) |
| D: Sperre zählt nur, wenn sie vor Ablauf der Lease auch endet | rot (`ProcessTenantLockTest`) |
| E: Nach dem Ende beginnt der Kern noch eine Transaktion | rot (`ProcessLifecycleTest`, `KompositionsStartTest`) |
| F: `closeWithin` bricht nach einem gescheiterten Worker ab | rot (`AbschaltenTest`) |
| H: `PROCESS_STEP` läuft nur in einem Faden zugleich | rot (`ProcessLifecycleTest`) |
| I: `CLOSED` erst nach allen übrigen Teilen | **grün**, V-2 |

## Plan gegen Diff

Jede Datei aus §3 ist geändert; umgekehrt fehlen die zwei Einträge aus V-5. Das Delta in `soll.tsv` betrifft die Körper
aus der Tabelle des Plans. An `spec/` ändert der Diff nichts. Die Grenze zu slice-522 steht auf beiden Seiten.

## Anwenderdoku gegen Code

| Aussage | Ergebnis |
|---|---|
| `komposition.md`: Zahl der Fäden, Default 2, Wert unter 2 abgewiesen, ein Faden mit Adapter | stimmt |
| Frist, gemeinsame Frist der Worker aus `processWorker`, Zahl der laufenden Aufrufe, zweiter Aufruf liefert 0 | stimmt |
| Ab dem Aufruf keine Nachricht des Brokers | stimmt |
| Später Schritt ohne Wirkung, zählt als Versuch, beim letzten `FAILED` | stimmt |
| Vor der Komposition zu beendende Worker | unvollständig, V-4 |
| Beide Seiten: Sperre nach der Übernahme und vor ihrem Ablauf zählt nicht | stimmt |
| Beispiel gleich mit `Hintergrundarbeit.kt`; kein Baustand, keine Planung | stimmt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Fall hängt an der Einteilung der Fäden · Zusage ohne Prüfform · Übergabe ohne
Gegenstück · Anleitung enger als die Grenze · Plan-Tabelle hinter dem Diff

„Zusage ohne Prüfform“ gab es schon in F-6 des Reviews, „Übergabe ohne Gegenstück“ in N-3. V-2 und V-3 sind nach der
Suche über alle Schritte von `close` und alle Fragen des Reviews die einzigen verbliebenen.

## Verdikt

**Frei: noch nicht, allein wegen V-1.** Der Code erfüllt beide Liefer-Punkte. V-1 betrifft nur zwei Fälle, macht aber
jeden späteren Gate-Lauf unzuverlässig. V-2 bis V-5 passen in dieselbe Korrektur und sperren nicht. Werden die Wortlaute
übernommen, braucht es keine Nachverifikation; `make gates` läuft danach neu.

## Ausstehend

1. Gezielte Durchstiche auf dem Endstand, darunter `ProzessMandantensperreDurchstichTest` und `NeuberechnungTest`.
2. Die Mutation des Beispiels zu F-3. `510040f5f` führt sie inzwischen als gesehen; dieser Commit liegt nach dem
   geprüften Stand, den Beleg habe ich nicht gesehen.
3. `make e2e-embedded` und `make keycloak-e2e-embedded` an der Closure auf dem Stand für `main`.
4. §7, Register, Ausgang der Risiken, Häkchen; danach `git mv` nach `done/` als eigener Commit.
