# Review-Report: SPEC-492 — Signal gescheiterter Verarbeitung

**Review-Art:** Spec-Review (Änderung an der Spezifikation)
**Gegenstand:** `s-492-verarbeitung-signal.patch` (SHA-256 `3caee36b…`) gegen `3aaa523a5`
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- SPEC-492 Nr. 3 bis 7, SPEC-128, SPEC-455 Nr. 2, SPEC-486 Nr. 1, SPEC-166, SPEC-493, SPEC-1009, `SEC-88`, `E2E-044`,
  `THR-065`; Sicht, Absatz zur Zustellung ohne Messaging-Adapter.
- Als Beleg `EventProcessing.kt` auf dem Zweig slice-735; Maßstab ist die Spezifikation.

**Nicht gefahren:** `make gates`, Tests, Mutationen. Gefahren ist allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Sicht beschreibt beide Teile der Zustellung und sagt danach „Jeder gescheiterte Versuch zählt in `blf.events.delivery.failed`“. Für die wartenden Instanzen gilt jetzt der neue Zähler. | SPEC-492 Nr. 3 e) | `spec/architecture.md`, Zustellung ohne Messaging-Adapter | ja, am Text | Abgeleitete Stelle nicht nachgezogen |

### F-1: Wortlaut

> Jeder gescheiterte Zustellversuch zählt in `blf.events.delivery.failed`, jede gescheiterte Verarbeitung für die
> wartenden Instanzen in `blf.events.processing.failed`; beide erzeugen einen Logeintrag der Stufe `WARN`

## Geprüft

- **Wiederholung ohne Höchstzahl:** richtig. Sie entspricht der Zustellung an Verbraucher (Nr. 3 d)); verworfen wird
  nichts, und die übrigen Zeilen laufen weiter.
- **Ausnahmen vom Zählen:** richtig abgegrenzt. Eine ruhende Zeile ist kein Versuch, ein verlorenes Compare-and-Set hat
  keinen Fehler, und ein Ausfall der Datenhaltung meldet sich selbst.
- **Datenschutz:** Metrik und Logeintrag tragen Kennungen, Typ und Code, keinen Inhalt und keinen Text der Ausnahme.
- **Geschlossene Listen:** SPEC-128, SPEC-455 Nr. 2 b) und die Metriktabelle sind ergänzt. `SPEC-1009` war frei.
- **Nachweis:** `E2E-044` nennt Lage, Orakel und rote Mutation.
- **Decken-Regel:** Der Patch nennt keine ADR und keinen Slice.
- **ADR:** keine nötig; ein Signal, keine geänderte Entscheidung.

## Abstand des Codes auf slice-735

Kein Befund am Patch, aber vor dem Abschluss von slice-735 oder in einem Folge-Slice zu bauen:

- `EventProcessing` führt den Zähler noch nicht.
- Sein Logeintrag nennt Ereignis, Mandant, Versuch und Grund, aber weder `event_type` noch `correlation_id`; als Grund
  steht ohne Fehlercode der Klassenname der Ausnahme statt keines `code`.
- Backoff, fehlende Höchstzahl, Weiterlaufen der übrigen Zeilen und der Abbruch bei Ausfall der Datenhaltung stimmen
  mit dem Text überein.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Abgeleitete Stelle nicht nachgezogen.

## Verdikt

**Frei.** F-1 blockiert nicht und geht an den Verfasser.

**Nachtrag:** F-1 ist im selben Commit wie dieser Bericht in `spec/architecture.md` eingearbeitet.
