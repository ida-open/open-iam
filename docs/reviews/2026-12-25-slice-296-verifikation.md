# Verifikations-Report: slice-296 — Deklarierte Ereignisse aus einem Prozess erzeugen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-296`, Zweig `slice-296`, Stand `b0ff40c30`, Basis `8da020439` auf `main`. Bis `cdc50b01c` kamen
allein Dateien unter `docs/` dazu; Notiz und Ausgänge der Risiken von dort sind gelesen, nicht geprüft.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-296` §1 bis §8, Plan-Review, Code-Review mit Nachtrag, Bericht des Implementers
- SPEC-005 Nr. 5, SPEC-386 Nr. 8 c), SPEC-401 Nr. 4 a) (7), SPEC-402 Nr. 7 e), SPEC-454, SPEC-457, SPEC-462,
  SPEC-465, SPEC-486, SPEC-492 Nr. 3 a), E2E-013, POL-E2E-033
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)
- [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Urheber am Ereignis, eigener Vorteil (E7, P3): sicherheitskritisch.** Fehlt ein Urheber, verschafft sich eine Person
  über einen fremden Prozess selbst ein Recht.
- **Mandantentrennung (E13): sicherheitskritisch.** Ein Ereignis darf keinen Prozess eines anderen Mandanten fortsetzen.
- **Eine Transaktion, kein Verlust, kein Doppel (R1 bis R4, W1, W3): korrektheitskritisch.** Sonst bleibt ein Prozess
  stehen oder wirkt zu Unrecht.
- **Zulässige Namen und Typen (D2, D5, D6, D8): korrektheitskritisch.** Ein Prozess könnte sonst ein Ereignis des
  Frameworks vortäuschen.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Paketübergabe und Aktivierung | erfüllt | D1 bis D10; Namen und Typen unter neun eigenen Mutationen rot |
| Ein Ereignis und Ausgang in einer Transaktion, Umschlag, Urheber | Verhalten erfüllt, Beleg mit Lücken | R1, E1, E7, E13, P3 unter eigenen Mutationen rot; V-1 und V-2 |
| Ausfall, verlorene Bestätigung, doppelte Fortsetzung | erfüllt | R1, R3, R4, R10 unter eigenen Mutationen rot; Worker und `advance` rufen dieselbe Funktion |
| Tags und Matrix | nicht erfüllt | Tags vorhanden, `spec-abdeckung.sh` mit 0 Befunden; der Matrix fehlt seit dem letzten Merge von `main` die Zeile SPEC-1009 (V-4) |
| E2E-Szenario P3 | erfüllt | Beide Fälle grün im Laufnachweis; ohne die Urheber am Ereignis entsteht die unerlaubte Beziehung |
| `make gates` | erfüllt auf `a58d6f805`, auf `main` offen | Nachweis nennt `a58d6f805`; bis `b0ff40c30` ändern sich allein `docs/` und `spec/` |
| Review | erfüllt | Code-Review mit Nachtrag zum neuen Teil; N-1 ist in §6 eingetragen |
| Öffentliche Verträge und Bedienung | erfüllt | `komposition.md` und `regelpakete.md`; V-5 betrifft allein den Plan |
| Closure-Notiz, Register, Ausgang der Risiken | nicht geprüft | liegt nach dem geprüften Stand |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Eigene Mutationen

Umschaltbar in einer Wegwerfkopie von `b0ff40c30`, danach gelöscht. „U“ ist ein Lauf der Unit-Fälle, „E“ einer von
`ProzessEreignis*` und `ProzessBrokerDurchstichTest` gegen PostgreSQL. Beide Grundläufe waren grün.

| Zusage | Mutation | Ergebnis |
|---|---|---|
| Urheber (E7) | Regelresultate am `BRANCH` fehlen; `unknown` geht verloren (U) | rot |
| Urheber (E7, W1) | Ereignis ohne Personen; Verarbeitung gibt die Personen nicht weiter (U, E) | rot |
| Eigener Vorteil (P3) | Ereignis trägt `OPERATION` ohne Person (E) | rot; die Beziehung zugunsten der auslösenden Person entsteht |
| Mandantentrennung (E13) | Ereignis geht an jeden Mandanten (U, E) | rot |
| Dieselbe Transaktion (R1) | Anhängen in eigener Transaktion (U, E) | rot |
| Kein Verlust (W1, W3) | deklarierte Typen übergangen; eigene Instanz übergangen (U, E) | rot |
| Kein Doppel (W1, W3) | Vormerken im Commit des Schreibers (U, E); erneute Vormerkung derselben `eventId` (U) | rot |
| Wiederanlauf (R3, R4, R10) | Ablauf der Lease, `leaseVersion` bzw. der ganze Vergleich ungeprüft; Übernahme ohne Ausnahme für den Schritt (U) | rot |
| Umschlag (E1, E10) | neue Korrelation; Version stets 1; `eventId` aus Instanz und Schritt (U) | rot |
| Entzug (V1, V2), Anlage (D10) | Suche geht über das Ereignis hinweg; `next` nicht verfolgt (U) | rot |
| Namen (D5, D6) | Muster sucht nur; führende Null; Umlaut und fremde Ziffer; Framework-Name; ein Name fehlt; Doppel (U) | rot, alle sechs |
| Typen im Paket (D2, D3) | nicht deklariert; Framework-Typ; Sprung ungeprüft (U) | rot, alle drei |
| Dieselbe Menge (D7) | Kern liest die Konstante (U); Regelstände lesen sie (E) | rot |
| **Zeitpunkt des Ereignisses** | Zeitpunkt des Auslösers statt des Schritts (U, E) | **grün — V-1** |
| **Urheber mehrerer `BRANCH`** | allein der erste bzw. allein der letzte zählt (U) | **grün — V-2** |
| **`next` am Ereignis bei der Standwahl** | ausdrückliches Ziel nicht beachtet (U) | **grün — V-3** |

Zwei weitere Mutationen blieben ohne Befund grün: Entfällt allein der Vergleich des Schritts oder allein die Prüfung des
geschriebenen Ausgangs, hält eine zweite Prüfung.

**Nicht selbst mutiert:** Menge im Brokereingang (D7, W8; der Lauf wurde abgebrochen), D4, D8, D9, E3 bis E6, E8, E9,
E11, E12, R2, R6 bis R9 und V3. Ihre Fälle sind gelesen; für einen Teil liegen rote Mutationen im Code-Review.

## Satztabelle

Die Zellen haben Fälle, die den Satz prüfen. Drei Zeilen tragen ihren Satz nicht ganz:

| Zeile | Lücke |
|---|---|
| SPEC-465 Nr. 1, Umschlag → E1 | `occurredAt` (V-1) |
| SPEC-402 Nr. 7 e), „jedes `BRANCH`“ → E7 | mehr als ein `BRANCH` (V-2) |
| SPEC-401 Nr. 4 a) (7) → V1 bis V3 | `next` am Schritt (V-3) |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Kein Fall hält `occurredAt` des erzeugten Ereignisses. E1 vergleicht es, während die Uhr des Tests steht. Trüge das Ereignis den Zeitpunkt des Auslösers, zählte es an einer Instanz nicht, die danach begann: Es ginge verloren, sie liefe in ihre Frist. | SPEC-465 Nr. 1, SPEC-462 Nr. 6 | `ProcessEventStep.kt` · `occurredAt = clock.now()` | ja, Mutation und Probe | Zusage ohne rote Mutation |
| V-2 | LOW | E7 führt nur ein `BRANCH` auf dem Weg. Zählte allein das erste oder letzte, fehlten Urheber am Ereignis. Die gemeinsame Funktion `branchCauses` halten Fälle in `ProcessUndeterminedReadStandTest`; offen ist der Aufruf am Ereignis. | SPEC-402 Nr. 7 e) | `ProcessEventStep.kt` · `branchCauses` | ja, Mutation und Probe | Zusage ohne rote Mutation |
| V-3 | LOW | Kein Fall der Standwahl hat ein `EMIT_EVENT` mit `next`. Ginge die Angabe dort verloren, suchte sie den Entzug auf dem falschen Weg. | SPEC-401 Nr. 4 a) (7), SPEC-462 Nr. 1 | `ProcessStandwahl.kt` · `is Step.EmitEvent -> step.next` | ja, Mutation und Probe | Zusage ohne rote Mutation |
| V-4 | LOW | Die Matrix entstand vor dem letzten Merge von `main`; neu erzeugt kommt die Zeile SPEC-1009 unter „Ohne Nachweis“ dazu. §7 auf dem Zweig nennt das bereits. | DoD „Tags“ | `docs/developer/spec-abdeckung.md` | ja, in der Kopie neu erzeugt | Erzeugte Matrix veraltet |
| V-5 | INFO | §3 „Dateien“ nennt `harness/README.md` als geändert, der Diff ändert sie nicht. Für die Anleitung nennt §3 die „Grenze beim Auslöser“; sie steht dort nicht. Nennt ein Prozess heute einen deklarierten Typ als `trigger`, weist der Reader ihn ab. | Plan §3 | Plan, Tabelle „Dateien“ | ja, Diff | Plan weicht vom Diff ab |

Der Code ist in V-1 bis V-3 richtig: Eigene Probefälle sind ohne Mutation grün und unter ihr rot.

**Vorschlag, je ein Fall:**

- **V-1**, `ProcessEmitEventTest`: Instanz anlegen, Uhr um 90 Sekunden weiterstellen, Schritt ausführen; `occurredAt`
  im Rumpf ist `2026-03-01T08:01:30.000Z`.
- **V-2**, `ProcessEmitEventTest`: zwei `EVALUATE_RULE` mit je einem `BRANCH` und verschiedenen Urhebern vor dem
  Ereignis; `causes` nennt beide. `ProcessWorld` braucht dafür Urheber je Regelschritt.
- **V-3**, `ProcessUndeterminedAttributeTest`: wie „hinter einem ausgeführten Ereignis wirkt der Entzug“, aber mit
  `next` auf den Entzug und einer Zuweisung dazwischen.

## Weitere Prüfungen

| Gegenstand | Ergebnis |
|---|---|
| `@spec` an den neuen Fällen | jeder Fall trägt mindestens eine Kennung |
| Signaturstand der Ports | `port-signaturen.sh check` selbst gefahren, Exit 0; im Diff unverändert |
| Prozessbeleg `soll.tsv` | Berichte beider JDKs aus dem Gate-Lauf ohne Befund; Zeilen im Diff betreffen die geänderten Klassen. Nicht selbst gefahren |
| Stempel, Umzugsbilanz | als Skripte in der Kopie gefahren: Stempel gültig, 0 Befunde der Umzugsbilanz |
| Neue Spezifikation aus dem letzten Merge | kein Widerspruch gefunden |
| Worker endet an einem gestörten Mandanten | Bestand, vom Code-Review bestätigt; im Plan an slice-775 übergeben |

## Läufe der E2E

Der Diff ändert Dateien unter `referenzanwendung/`, also einen Auslöser nach SPEC-542 Anm. 10 Nr. 7. Geprüft sind die
Laufnachweise und JUnit-Berichte, nicht selbst gefahren:

| Target | Commit | Exit | Fälle |
|---|---|---|---|
| `make e2e-embedded` | `a58d6f805`, Baum sauber | 0 | 300, kein Fehler, keiner übersprungen |
| `make keycloak-e2e-embedded` | `b0ff40c30`, Baum sauber | 0 | 14 und 1, kein Fehler, keiner übersprungen |

Seit `a58d6f805` ändern sich allein Dateien unter `docs/` und `spec/`; der erste Lauf gilt weiter.

## Verdikt

**Kein Fehler im Code. Vor der Closure V-1 schließen**, V-2 und V-3 im selben Zug; alle drei sind allein Testfälle.
V-4 löst der ohnehin fällige Lauf von `make spec-abdeckung`. V-5 blockiert nicht.

## Ausstehend für die Closure

1. V-1 bis V-3 mit Fall und roter Mutation. Testdateien sind keine Ausnahmedateien: Danach laufen `make test`, Stempel,
   `make gates` und beide E2E-Targets erneut (SPEC-542 Anm. 10 Nr. 6 b)).
2. Matrix nach dem letzten Merge von `main` neu erzeugen.
3. Merge nach `main`, `make gates` dort.
4. V-5 als Planzeile, Befunde dieses Reports in §7 und im Register, Häkchen der DoD.

## Nachtrag — Nachprüfung zu V-1 bis V-5

**Stand:** `e3bcede70`, Datum 2026-12-25. Geprüft sind allein die drei neuen Fälle, die Plankorrektur und die Matrix.

Der Grundlauf beider Testklassen auf JDK 21 in einer Wegwerfkopie war grün: 24 Fälle in
`ProcessUndeterminedAttributeTest`, 22 in `ProcessEmitEventTest`. Unter jeder Mutation wurde genau der neue Fall rot,
alle übrigen blieben grün. Die Kopie ist gelöscht.

| Befund | Fall | Eigene Mutation | Ergebnis |
|---|---|---|---|
| V-1 | E14, `das Ereignis trägt den Zeitpunkt des Schritts` | `occurredAt` ist der Zeitpunkt des Auslösers | rot: 08:00:00 statt 08:01:30 |
| V-2 | E15, `die Urheber der Regeln an jedem BRANCH des Wegs zählen` | allein das erste `BRANCH` zählt | rot: `zweite` fehlt |
| V-2 | ebenda | allein das letzte `BRANCH` zählt | rot: `erste` fehlt |
| V-3 | V5, `der Entzug am ausdrücklichen Ziel eines Ereignisses wirkt` | Standwahl beachtet `next` am Ereignis nicht | rot: `RETRY` statt `STEPPED` |

| Befund | Ausgang | Beleg |
|---|---|---|
| V-1 | behoben | E14 prüft Rumpf und Zeile; die Satztabelle nennt den Fall bei SPEC-465 Nr. 1 |
| V-2 | behoben | E15 verlangt genau die Urheber der Instanz und beider Regeln; Satztabelle bei SPEC-402 Nr. 7 e) |
| V-3 | behoben | Die Zuweisung zwischen Ereignis und Entzug endet mit `END`, der falsche Weg führt also nicht zum Entzug; Satztabelle bei SPEC-401 Nr. 4 a) (7) |
| V-4 | behoben | SPEC-1009 steht unter „Ohne Nachweis“. Auch auf `ca40907ce`, dem Merge von `main`, fehlt der Matrix keine Kennung der Spezifikation |
| V-5 | behoben | §3 nennt `harness/README.md` nicht mehr; das Entfernen einer Deklaration und das Ereignis je Ausführung stehen in den genannten Anleitungen. Die Grenze beim Auslöser trägt `slice-736` |

**Läufe nach der Änderung:** Die Laufnachweise von `make e2e-embedded` und `make keycloak-e2e-embedded` nennen
`2ea2ea2e3`, sauberen Baum und Exit 0, der Gate-Nachweis nennt denselben Commit. Selbst gefahren sind sie nicht. Bis
`ca40907ce` ändern sich allein Dateien unter `docs/` und `spec/`; die Läufe gelten weiter (SPEC-542 Anm. 10 Nr. 6 b)).

**Nicht geprüft:** Der Merge von `main` ändert auch SPEC-401 Nr. 4, bei den offenen Positionen. Ob der Code diesem neuen
Text schon folgt, ist nicht Gegenstand dieser Nachprüfung.

### Neues Verdikt

**Closure frei.** V-1 bis V-5 sind behoben, kein neuer Befund. Damit sind die Punkte „Ein Ereignis und Ausgang in einer
Transaktion“ und „Tags und Matrix“ der DoD erfüllt. Dieses Verdikt ersetzt das obige.

Es bleiben die Schritte der Closure selbst: `make gates` auf `main` nach dem Merge, in §7 der Punkt „Ausstehend“ und die
Zeile zu `main`, Häkchen der DoD.
