# Review-Report: SPEC-486 — Gestörter Mandant und gestörte Prozessinstanz

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-775-stoerung.patch` (SHA-256 `1b05445d…`) gegen `6f27d502f`; Bau in slice-775
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Patch, Planwortlaut zu slice-775, Befund N-1 der Nachschau zu slice-296.
- SPEC-486, SPEC-531, SPEC-124, SPEC-005 Nr. 3 und 4, SPEC-454 Nr. 3, 4, 7 und 11, SPEC-492 Nr. 3, SPEC-041 i),
  SPEC-128, SPEC-226 Nr. 2, SPEC-230, SPEC-401 Nr. 4 a) (4); Entwurf `s-297-activity-r3.patch` zu SPEC-454 und SPEC-462.
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), Entscheidung.
- Code: `ProcessWorker.kt`, `RecalculationWorker.kt`, `ProcessKernel.kt` (Übernahme).

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist
allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Endet ein Aufruf mit `PERSISTENCE_UNAVAILABLE`, geht `more` verloren, und der Worker wartet seinen Abstand ab. Bisher war das vorübergehend. Ein dauerhaft scheiternder Mandant drosselt so jeden anderen auf eine Gruppe je Abstand, beim Lebenszyklus 500 Übergänge je Stunde, darunter Austritte mit ihren Entzügen. | SPEC-486 Nr. 1 a); SPEC-226 Nr. 2; SPEC-230 | SPEC-486 Nr. 1 b) | ja, `ProcessWorker.run` liefert dann `false` | Aushungern durch verlorenen Rest |
| F-2 | LOW | Ein Programmfehler ohne Fehlercode erscheint allein als Zählung und als Zeile ohne `code`; der Aufrufer erhält `PERSISTENCE_UNAVAILABLE`. Der Betreiber sieht Arbeit und Mandant, aber niemand kommt an die Ausnahme heran. | SPEC-486 Nr. 1 b) und c) | ebenda | ja | Ursache geht verloren |
| F-3 | LOW | Ein Abbruch des aufrufenden Fadens beim Herunterfahren gilt nach dem Wortlaut als Scheitern des Mandanten. Der Aufruf liefe dann noch durch alle übrigen und meldete jeden. | SPEC-428, Herunterfahren; SPEC-486 Nr. 1 b) | ebenda, Liste der sofort endenden Fehler | ja, Unit | Randlage fehlt |
| F-4 | LOW | Die Codetabelle erklärt `PERSISTENCE_UNAVAILABLE` allein mit der Datenhaltung. | Fehlercodes, Zeile `PERSISTENCE_UNAVAILABLE` | Codetabelle | ja, am Text | Abgeleitete Stelle nicht nachgezogen |

### Wortlaut

**F-1**, SPEC-486 Nr. 1 b), nach „Mit `TENANT` endet er mit demselben Code.“:

> Ein Worker, dessen Aufruf mit `ALL_TENANTS` so endet, wartet nicht seinen Abstand ab: Er ruft diese Arbeit nach dem
> Backoff nach SPEC-166 für die so vielte Wiederholung in Folge erneut auf, spätestens nach seinem Abstand. So
> verarbeitet er den Rest der übrigen Mandanten weiter.

**F-2**, ebenda, im Anschluss:

> Die Ausnahme des ersten gescheiterten Mandanten trägt der Fehler im Prozess als Ursache; das Framework schreibt sie in
> kein Log.

**F-3**, ebenda, „Sofort und unverändert enden allein ein `java.lang.Error` (Nr. 5) und die Fehler des Aufrufs selbst:“
ersetzen:

> Sofort und unverändert enden allein ein `java.lang.Error` (Nr. 5), der Abbruch des aufrufenden Fadens, ohne Meldung
> nach c), und die Fehler des Aufrufs selbst:

**F-4**, Codetabelle, nach „oder das Audit einer Abweisung nicht schreibbar (SPEC-442 Nr. 3)“:

> , bei der Hintergrundarbeit jedes Scheitern in einem Mandanten (SPEC-486 Nr. 1 b))

**Zellen für slice-775:** zu F-1 „A scheitert dauerhaft, B hat mehr Fälliges als eine Gruppe; Abstand 1 h“, Erwartung
„B ist lange vor Ablauf des Abstands fertig“, rot unter „Worker wartet den Abstand ab“; zu F-3 „Faden während A
unterbrochen“, Erwartung „kein weiterer Mandant, keine Meldung“.

## Antworten auf die Fragen

- **Programmfehler dauerhaft verdeckt?** Nein. Jedes Scheitern zählt und wird mit Arbeit und Mandant gemeldet. Die
  Ursache selbst geht verloren (F-2). Ein `java.lang.Error` hält die Arbeit weiter an wie bisher.
- **Fehler, die alles anhalten müssen:** Keiner wird umgangen. Schemastand, Bindungen und die Ablage prüft die
  Initialisierung, vor jeder Arbeit. Die Wiederanlaufsperre ist ein Zustand (`HELD`), kein Fehler. Eine beschädigte
  Kette eines Mandanten betrifft allein ihn; ohne Audit wirkt dort nichts. Arbeit im Geltungsraum `INSTALLATION` läuft
  nicht über Mandanten und ist nicht betroffen.
- **Entzüge anderer Pakete:** ja, sie laufen, im Rahmen der Gruppe. Die gestörte Instanz erhält einen späteren
  `nextRunAt` und steht danach hinter den übrigen fälligen; auch mehr gestörte als eine Gruppe verdecken keine andere.
- **Neustart und Replikate:** Die Drossel der Logeinträge gilt je Replikat und beginnt nach einem Neustart neu. Der
  Zähler zählt jedes Scheitern je Replikat. Das Backoff der Instanz steht im Datensatz und gilt für alle Replikate.
- **Personenbezogene Angaben:** keine. Der Eintrag nennt Arbeit, Mandant und Code, keinen Text der Ausnahme.
- **SPEC-124, 005 und 454:** kein Widerspruch. Die Buchung ohne Lease ist ausdrücklich geregelt; Abbruch und
  erschöpftes Budget gehen vor.
- **SPEC-492 Nr. 3 e):** kein Widerspruch; dort steht ausdrücklich „ein Ausfall der Datenhaltung“.
- **Entwurf zu slice-297:** verträglich. Lease, `leaseUntil` und `stepAttempts` bleiben, sodass sich die Sperre des
  Mandanten später noch zuordnen lässt. Eine nicht ladbare Instanz wird nicht übernommen und belegt keinen Platz für
  Activities. Beide ändern SPEC-454 Nr. 3; wer zweiter ist, führt die Sätze zusammen.
- **SPEC-401 Nr. 4, Warten:** verträglich. `blockWaits` bleibt unberührt. `stepDeferrals` zählt gemeinsam; ein
  anschließendes Warten wird dadurch höchstens früher gemeldet.
- **ADR:** keine nötig.
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 2 lässt
  geschlossene Fehlerbuchungen ausdrücklich zu; die neue Buchung muss in die
  Sollmenge von `make process-proof-check`.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- SPEC-128, SPEC-455 Nr. 2 b) und SPEC-684 sind nachgezogen; `SPEC-1011` und `SPEC-1012` waren frei.
- Eine nicht lesbare Zeile hält weiter ihren Mandanten auf; das ist als Grenze benannt und wird gemeldet.
- Der Patch lässt sich anwenden; d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Aushungern durch verlorenen Rest; Ursache geht verloren; Randlage fehlt; abgeleitete Stelle nicht
nachgezogen.

## Verdikt

**Frei.** Der Patch verbessert jeden heutigen Zustand und widerspricht keiner Festlegung. F-1 sollte im selben Zug
übernommen werden, weil sonst ein einzelner Mandant Entzüge anderer weiter verzögert. F-2 bis F-4 blockieren nicht.

## Übergabe

F-1 bis F-4 an den Verfasser, die Zellen an den Planner für slice-775.
