# Review-Report: SPEC-462 — Sperren im Abschluss einer Activity

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-297-sperren.patch` (SHA-256 `b924d3a5…`) auf `2e2a37650` nach `s-776-access-denied.patch` und
`s-781-arch-neg-19.patch`; Bau in slice-297
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Befunde F-1 und F-2 der zweiten Planprüfung zu slice-297.
- SPEC-462 Nr. 5 g), SPEC-386 Nr. 6, SPEC-401 Nr. 3 c), SPEC-440 Nr. 5 d), SPEC-441 Nr. 2, Nr. 3 a) und Nr. 4 b),
  SPEC-203 Nr. 1.
- [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md).
- Code auf `main`, slice-296, slice-434 und slice-280: jede Stelle in den Hauptquellen, die eine Transaktion eines
  Mandanten öffnet, und ob sie den Rechtezähler sperrt. Zwischen den Ständen unterscheidet sich die Liste der
  Transaktionen allein durch `PseudonymKeyWork` auf slice-280.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Kein Deadlock ist nachgestellt; die Aussagen folgen aus
dem Lesen. Gefahren ist allein d-check auf dem Stand mit allen drei Patches.

## Sperrt jede ändernde Transaktion den Rechtezähler zuerst?

Nein, nicht im heutigen Code.

| Weg | Rechtezähler | Folge für den Abschluss |
|---|---|---|
| Objekt- und Relationsports, Neuberechnung (Übernahme, Zurückschreiben, Fehlerbuchung), Nachholen, Aktivierung und ihr Auftrag | ja, zuerst | keine |
| Prozessschritte, Übernahme, Abbruch, `wake`, `EVENT_PROCESSING`, Rollen des Brokers | ja, zuerst | keine |
| Löschen über Ports und aus dem Löschprotokoll, Anwenden der Vermerke und Ausnehmungen, Betreiberbindungen | ja, zuerst | keine |
| Abgleich des Schlüsselbestands (slice-280) | ja, geteilt | keine |
| **`PROVISIONING_ORDER`** (`OrderProcessor`: Übernahme, Fristen, Nachweise, Ergebnis mit Konto und `account_of`) | **nein, an keiner Stelle** | läuft neben dem Abschluss und sperrt Auftrag, Paar, Konto und Kettenkopf |
| `PROCESS_CLEANUP` | nein | sperrt allein abgelaufene erwartete Ereignisse, kein Kreis möglich |
| Übernahme der Allowlist | nein | sperrt zuerst den Mandantensatz ausschließlich; wartet dort, ohne etwas zu halten |
| Ausbuchen an die Ablage (Löschungen, Vermerke) | nein | allein eigene Tabellen, die kein Befehl sperrt |

Läufe der Pseudonymisierung und der Löschlauf eines Mandanten sind noch nicht gebaut.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Begründung „weil keine andere ändernde Transaktion des Mandanten daneben läuft“ gilt nach der Spezifikation, aber nicht im Code: Der Provisionierungs-Worker nimmt den Rechtezähler nie. Ein Abschluss, dessen Befehle Aufträge anlegen oder überholen, kann mit ihm in einen Deadlock geraten. Der endet als `CONFLICT` und wird wiederholt, ohne die Activity zu rufen. Schon ein einzelner Befehl hat heute diese Lage: Der Worker sperrt Auftrag vor Paar, das Überholen Paar vor Auftrag. | SPEC-386 Nr. 6 | `OrderProcessor.kt` · `claim`, `writeTransition`, `whileLeased`, `recordDelivered`; SPEC-462 Nr. 5 g) | ja, Integration | Code weicht von der Sperrregel ab |
| F-2 | LOW | SPEC-401 Nr. 3 c) schickt einen Schritt, der eine Aufzeichnung seiner `commandId` findet, von der erhöhenden zur geteilten Sperre zurück; SPEC-462 Nr. 5 g) sagt „wechselt nicht zurück“. Im Abschluss kommt die Lage nicht vor, weil Aufzeichnungen und Übergang zusammen festgeschrieben werden. Der Text sagt das nicht. | SPEC-401 Nr. 3 c) | SPEC-462 Nr. 5 g) | ja, am Text | Zwei Sätze für einen Fall |
| F-3 | LOW | Der Lastbericht nennt Halte- und Wartezeit allein für Transaktionen, die den Zähler erhöhen. Ein Abschluss mit mehreren Befehlen hält ihn ebenso ausschließlich und fehlt darin. | SPEC-203 Nr. 1 | „Zweite serielle Grenze“ | ja, am Text | Abgeleitete Stelle nicht nachgezogen |

### Wortlaut

**F-1**, SPEC-462 Nr. 5 g), nach „weil keine andere ändernde Transaktion des Mandanten daneben läuft“:

> ; ein Deadlock mit einer Transaktion, die den Rechtezähler nicht sperrt, ist `CONFLICT` und wiederholt allein den
> Abschluss

Dazu ein eigener Slice, nicht slice-297: „Jede ändernde Transaktion von `PROVISIONING_ORDER` sperrt als erste Anweisung
den Rechtezähler geteilt (`SPEC-386` Nr. 6)“, mit einem Fall je Transaktion, rot unter „ohne Rechtezähler“, und einem
Integrationsfall „Überholen eines Auftrags während seiner Übernahme: kein Deadlock“. In slice-297 als Risiko nennen:

> Bis der Provisionierungs-Worker den Rechtezähler sperrt, kann der Abschluss an ihm mit `CONFLICT` scheitern; er wird
> wiederholt, bei erschöpften Wiederholungen zählt ein Versuch.

**F-2**, ebenda, „und wechselt nicht zurück“ ersetzen:

> und wechselt nicht zurück: Eine Aufzeichnung seiner Befehle findet er nie vor, weil sie zusammen mit dem Übergang der
> Instanz festgeschrieben wird

**F-3**, SPEC-203 Nr. 1, „Der Bericht nennt für jede Transaktion, die den Zähler erhöht und committet“ ersetzen:

> Der Bericht nennt für jede Transaktion, die den Zähler erhöht oder ausschließlich sperrt und committet

## Antworten auf die Fragen

- **Trägt die Begründung?** Für das Zielbild ja. Im Code bleibt eine Lücke mit begrenzter Folge: kein falsches
  Ergebnis und kein Teilzustand, höchstens eine Wiederholung.
- **SPEC-401 Nr. 3 c):** verträglich, siehe F-2. Der Wechsel geht höchstens einmal zur erhöhenden Sperre; das Hin und
  Her aus dem Planreview entfällt.
- **SPEC-440 Nr. 5 d) und SPEC-441 Nr. 4 b):** Je Befehl gilt die Reihenfolge weiter. Die Ausnahme über mehrere Befehle
  steht in SPEC-386 Nr. 6.
- **SPEC-441 Nr. 2 und 3:** `EXCLUSIVE` besteht, und ein geteilter Wiedererwerb in derselben Transaktion ist zulässig.
  Nach dem Erwerb liest der Abschluss den Stand nach dem vorigen Halter.
- **Kettenkopf:** Der Prozesskern sammelt die Ereignisse und hängt sie am Ende an; er hält ihn nicht zwischen Befehlen.
- **Stand des Rechtezählers:** bleibt ohne Erhöhung gleich, wie bei geteilter Sperre; für die Beiträge einer
  Neuberechnung ändert sich nichts.
- **[ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md):** allein Ausführung. Die Entscheidung
  verlangt eine Transaktion für alle Befehle und sagt nichts über die
  Art der Sperre; während der Activity hält das Framework weiter keine.
- **Durchsatz:** Ein Abschluss mit mehreren Befehlen lässt je Mandant keine andere ändernde Transaktion neben sich zu,
  für die Dauer weniger Schreibvorgänge. Das ist vertretbar; andere Mandanten und Abschlüsse mit höchstens einem Befehl
  sind nicht betroffen.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- Alle drei Patches lassen sich nacheinander anwenden; d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Code weicht von der Sperrregel ab; zwei Sätze für einen Fall; abgeleitete Stelle nicht nachgezogen.

## Verdikt

**Frei.** Der Text widerspricht weder Lastenheft noch ADR. F-1 ist eine Lücke im Bestand, kein Fehler des Patches; der
Halbsatz sollte im selben Zug hinein, der Slice zum Provisionierungs-Worker danach.

## Übergabe

Wortlaute an den Verfasser; F-1 als neuer Slice an den Planner.
