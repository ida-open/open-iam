# Nachschau: slice-001, Commit 0df6d4d gegen 1762d32

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
wortgleich bis auf verlinkte Kennungen und umbrochene Zeilen abgelegt.

**Rolle:** Reviewer. **Datum:** 2026-12-01. Ein Lauf, kein Messlauf, keine Änderung, kein Commit.
`d691e10` (slice-037) ist nicht geprüft. "Bericht" meint
`/Development/open-iam/docs/plan/planning/messbericht-slice-001.md`.

## Verdikt

Kein HIGH. M1, M2, M3, L1 und L2 sind behoben, L3 teilweise. Neu: 1 MEDIUM, 2 LOW, 2 INFO.

Die Nachmessung ist konform gebaut, und ihre Zahlen stimmen. "In keinem gemessenen Zuschnitt hält
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) bei
Basisarbeit" trägt sie für rechterelevante Werte klar. Für nicht rechterelevante Werte trägt sie "nicht nachgewiesen,
an der Schwelle", aber nicht "hält nicht" (N1). Da nicht mehr gemessen wird, gehört das als offener Punkt in den
Bericht.

## Je Finding

| Finding | Stand | Beleg |
|---|---|---|
| M1 Drei Commits und Preis von B | behoben | §3 nennt Wahlen des Prototyps; §8 misst Bündel mit B; Preis von B berichtigt |
| M2 Fäden und Mandanten | behoben | §1, §4, §8 (1, 4, 8 Fäden); Lücke in §10 nennt beides |
| M3 Amdahl | behoben | §5 mit `min(2, 1 / f)` und Gegenprobe; §11 zum Risiko des Slice; Rest siehe N2 |
| L1 Satz zu 20 ms | behoben | §7 nennt die Ausnahme mit 5 ms innen (6,0 ms) |
| L2 Trigger [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) | behoben | §10 nennt den Trigger und SPEC-386 Nr. 6; dazu der Trigger von [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) |
| L3 Slice-Plan | teilweise | §3 ist nachgezogen; in §6 stehen beide Risiken der Latenzmessung weiter |

Zu L3: "Große Änderungen werden häufig" und "Das Laden des Bestands über die Driving Ports" stehen in
`slice-001` §6. In `slice-036` hat die Suche nach diesen Wortlauten nichts gefunden. Sie brauchen bei der Closure
einen Ausgang.

## Nachmessung: bestätigt

- `protokoll/buendel.txt`: 64 Läufe, alle `OK` mit `unsichtbar=0`; `PLAN`-Zeilen gleichen `plan-buendel.txt`.
- §8: beide Tabellen, Fremdlast 3,5 bis 8,2, Zählersperre rund 95 %, Warten 12 bis 76 ms, 172 bis 287 je Sekunde
  (nicht rechterelevant). §10: "7,3 von 11,2 ms" (vier Fäden, ein Replikat).
- **SPEC-004 b):** `uebernehmenBuendel` setzt je Auftrag `attempts` und `leaseVersion` mit Bedingung auf die alte
  `leaseVersion`; der Commit liegt vor der ersten Verarbeitung. Die zweite Sitzung liest über eine eigene Verbindung.
  Die Gegenprobe zeigt `unsichtbar=10` und `FEHL`; das passt zum Code (je Bündel nur der erste Auftrag unsichtbar).
- **SPEC-386 Nr. 6:** Zähler als erste Anweisung in Übernahme und Schreiben, dann Mandantensatz; der Abschluss liegt
  vor `anhaengen`, der Kettenkopf bleibt letzte Sperre. Alle Reihen laufen mit `nebensperre` ja.
- In `Worker.kt` habe ich bei Fäden und Verbindungen nichts gefunden, das die Messung verfälscht (außer I1).

## Neue Findings

### MEDIUM N1: "Hält nicht" ist für den gebündelten Zuschnitt, nicht rechterelevant, nicht entschieden

- **Quelle:** SPEC-203 Nr. 2, SPEC-190,
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (10.000 Jobs).
- **Pfad:** Bericht
  - §1 "kein gemessener Schnitt ohne Abweichung von der Spezifikation die Quote 1,6"
  - §10 "**Nicht erreicht** bei Basisarbeit" und "gebündelt höchstens 1,59 / 1,26"
  - §10 "Eine Zusage hält nicht: die Quote bei kleiner Arbeit je Auftrag."
- **Befund:**
  - Die Quote der Mediane ist 11,45 / 7,18 = 1,595. Die Paare sind 1,83, 1,54, 1,64, 1,60 und 1,65: Median 1,64,
    3 von 5 ab 1,6.
  - Gemessen sind 2000 statt 10000 Aufträge unter Fremdlast. Der Abstand zur Schwelle ist kleiner als die Streuung.
  - §7 nennt 1,58 und 1,61 "an der Schwelle". §1 sagt das im zweiten Punkt auch für 1,59, die Leitaussage und §10
    ziehen daraus aber ein Nein.
- **Fehlerszenario:** Architect und Auftraggeber behandeln die Zusage auch für nicht rechterelevante Werte als
  widerlegt und ändern [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) oder den
  Entwurf, obwohl der konforme Zuschnitt von 1,6 nicht unterscheidbar ist.
- **Verifizierbar:** ja, rechnerisch aus `buendel.txt`. **Klasse:** Aussage über den Messumfang hinaus.

### LOW N2: Bei 1,59 begrenzt schon die Audit-Kette, das steht nirgends

- **Quelle:** SPEC-203 Nr. 2 (serieller Anteil).
- **Pfad:** Bericht §1 "Nicht rechterelevant begrenzt dann die Audit-Kette"; §5 "Sie bindet in der Basis nicht."
- **Befund:** Mit einem Faden und Bündeln leisten zwei Replikate 279 Aufträge je Sekunde, also die in §8 genannte
  Grenze "nahe 280"; `anteil_seriell` ist 0,92. §1 ordnet die Kettengrenze nur 4 und 8 Fäden zu. §5 gilt für die
  Hauptreihe, nicht für diese Basisarbeit im gebündelten Zuschnitt. Ein schnelleres einzelnes Replikat (etwa das
  ungemessene A mit D) würde die Quote dort eher senken; das ist eine Folgerung, keine Messung.
- **Verifizierbar:** ja, aus `buendel.txt`. **Klasse:** Begrenzender Anteil nicht benannt.

### LOW N3: Der Beleg zeigt den früheren Stand nur noch über den Commit

- **Quelle:** `/Development/open-iam/docs/plan/adr/belege/README.md` ("Eine Probe wird abgelegt, wie sie gelaufen ist").
- **Pfad:** `/Development/open-iam/docs/plan/adr/belege/0023/README.md`
  - "**Zwei Stände.** Hauptreihe, Stufen und Nachtrag liefen mit dem Stand aus Commit `1762d32`"
  - "Die älteren Pläne laufen auch mit diesem Stand"
- **Befund:**
  - Womit die früheren Reihen liefen, ist nachvollziehbar benannt, samt den zwei Abweichungen (Kommentare,
    Gegenprobe). Im Baum liegt dieser Stand aber nicht mehr; `Modell.kt`, `Worker.kt`, `Steuerung.kt` und
    `schema.sql` sind überschrieben. Der Beleg hängt daran, dass `1762d32` erreichbar bleibt.
  - Dass die älteren Pläne mit dem neuen Stand laufen, belegt kein Protokoll. Nach dem Code (Vorgabe je 1) ist es
    plausibel, ausgeführt ist es laut Ablage nicht.
- **Verifizierbar:** ja, Textabgleich. **Klasse:** Beleg und gelaufener Stand getrennt.

### INFO

- **I1** `Worker.kt` ("if (lauf.buendel > 1) sichtbarkeitPruefen(auftrag)"): Die Prüfung kostet in den gebündelten
  Reihen je Auftrag eine zusätzliche Abfrage innerhalb der gemessenen Dauer, in den früheren Reihen nicht. §8 nennt
  das nicht. Da zwei Replikate an der Kette anstoßen, wirkt der Zusatz vermutlich leicht zugunsten der Quote;
  gemessen ist er nicht, und der Abstand in N1 ist sehr klein.
- **I2** Bericht "Die Berichtigung und die Nachmessung in §8 sind nicht reviewt." ist nach diesem Lauf nachzuziehen.

## Geprüft, ohne Befund

- `neuberechnung-kotlin-pg19/`: `schema.sql`, `Modell.kt`, `Steuerung.kt`, neue Pläne und Protokolle; außer I1 und
  N3 kein Befund.
- Slice-Plan §3: Tabelle und Ansatz passen zur Lieferung.

## Ungeprüft

- Kein Messlauf, kein Bau; ob der abgelegte Code der gelaufene ist, ist nicht prüfbar.
- §5 bis §7 nur an den geänderten Sätzen; die Zahlen dort hatte der erste Lauf abgeglichen.
- Der Review-Report unter `docs/reviews/` (Commit `e9e2b72`) ist nicht gegen meinen Text verglichen.
- Links, Zeilenlängen, `make gates`, slice-037 und die DoD: nicht geprüft.
