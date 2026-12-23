# ADR-0165: Urheber zwischen Aktivierung und Neuberechnung

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** keine.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f), g) und h),
[LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0128](0128-onlyby-der-aktivierung-am-aktivierten-stand.md),
[ADR-0166](0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Schärft:** [SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute)
Nr. 8 b) und 9 a) (1),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 c) (2) und e),
[SPEC-403](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) Nr. 4,
[ARC-003](../../../spec/architecture.md#arc-003)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Berechnung schreibt einen Wert nicht, wenn er einer Person ein Recht gibt, die ihn mit ausgelöst hat. Eine neue
Regel gilt sofort, ihre Neuberechnung läuft später. Rechnet dazwischen ein anderer Auftrag mit der neuen Regel, kennt er
die Person nicht, die sie aktiviert hat. Hat sie allein mit einer Identität unterschrieben, kann sie sich so ein Recht
verschaffen, direkt oder über einen Prozess, der den Wert liest.
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) schließt das aus.

## Entscheidung

Wir wählen **A: Die Urheber der Aktivierung zählen bei der ersten Berechnung mit der Regel, gleich aus welchem
Auftrag**.

1. **Erste Berechnung.** Rechnet ein Auftrag eine Regel an einem Objekt erstmals, zählen die Urheber ihrer Aktivierung
   in seiner Prüfung und in der Urhebermenge des Werts. Dasselbe gilt für einen Wert, den eine Auswertung selbst
   berechnet, und beim Bestätigen.
2. **Nachträglich eingehende Zwischenwerte.** Geht nach der ersten Berechnung ein berechneter Zwischenwert ein, der auf
   einer Änderung von vor der Aktivierung beruht, zählen sie noch einmal.
3. **Unverändert** bleiben der Auftrag der Aktivierung selbst und die Ausnahme für zwei verschiedene unterzeichnende
   Personen mit Identität. Keine Berechnung wartet auf eine andere.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A: Urheber bei der ersten Berechnung (gewählt)** | Schließt die Lücke ohne Warten, ohne neues Feld und ohne neue Operation | Löst die Abhängigkeit vom Zeitpunkt unten nicht |
| B: Urheber allein im Auftrag der Aktivierung | Keine Änderung | Wer allein aktiviert, gewinnt, sobald ein anderer Auftrag zuerst rechnet |
| C: Frühere Änderungen erst mit der alten Regel verarbeiten, die neue Regel wartet | Löst auch einen Teil der Abhängigkeit vom Zeitpunkt | Ein Auftrag, der seine Grenze überschreitet und immer wieder läuft, hält die neue Regel auf, auch einen Entzug; bei mehreren Attributen im Auftrag und bei gescheiterten Aufträgen bleibt das Ergebnis vom Zeitpunkt abhängig |
| D: Mit neuer Regel rechnet allein der Auftrag der Aktivierung | Kein Beitrag in fremden Aufträgen | Jede spätere Änderung wartet auf ihn; ein gescheiterter hält alle auf |
| E: Urheber früherer Änderungen zählen für eine neue Regel nie | Unabhängig vom Zeitpunkt, ohne Warten | Lockerung: Zwei Personen, die zusammen schon nach der alten Regel einen Vorteil hätten, entgehen der Prüfung, wenn vorher irgendeine Änderung der Regel aktiviert wird |

## Konsequenzen

- Positiv: Wer eine Regel allein aktiviert, gewinnt durch ihre erste Berechnung nichts, auch wenn ein anderer Auftrag
  zuerst rechnet oder ein Prozess den Wert liest.
- Positiv: Haben zwei Personen unterschrieben, gilt ihre Ausnahme auch im fremden Auftrag. Eine einzelne geprüfte
  frühere Änderung hebt sie dort so wenig auf wie im Auftrag der Aktivierung.
- Negativ: Ein fremder Auftrag prüft alle seine Attribute mit den Urhebern der Aktivierung. Ein anderes Attribut, das
  darin zu Gunsten der allein aktivierenden Person wirkt, wird für alle unbestimmt: Auch Unbeteiligte verlieren die
  Rechte, die sie aus dem bisherigen Wert hatten, und jedes Verbot, das den Wert liest, trifft zu. Bestimmt wird er
  wieder, wenn eine unbeteiligte Person ihn bestätigt, die daraus selbst nichts gewinnt, oder wenn die geänderten
  Eingaben auf andere Werte neu geschrieben sind. Bisher galt das nur, wenn der Auftrag der Aktivierung zuerst lief.

**Offene Grenze, hier nicht gelöst.** Zwei Personen haben vor der Aktivierung je eine geprüfte Eingabe geändert, und die
neue Regel, unterschrieben von zwei weiteren Personen, gibt einer der beiden ein Recht. Sind die Änderungen schon
verarbeitet, wird der Wert geschrieben; sind sie noch offen, wird er unbestimmt. Zum selben Mangel gehören zwei weitere
Wege:

- **Anderes Attribut desselben Auftrags:** Die neue Regel liest die geänderten Eingaben nicht, aber ein anderes
  Attribut, das derselbe Auftrag rechnet. Die Urheber der noch offenen Änderungen zählen dann auch für die neue Regel.
- **Wiederaufnahme nach `QUARANTINED`:** Die Aufträge der früheren Änderungen sind gescheitert. Werden sie vor der
  ersten Berechnung mit der neuen Regel wiederaufgenommen, wird der Wert geschrieben; danach bleibt er unbestimmt.

[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt zu, dass das Ergebnis nicht davon abhängt.
Diese Entscheidung ändert daran nichts, sie verschlechtert es nicht und gibt dabei niemandem ein Recht, das ihm nach g)
nicht zusteht. Es bleibt ein Mangel gegenüber dem Lastenheft, keine hingenommene Bedrohung; ihn behebt eine eigene
Änderung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `POL-E2E-062` a), b), d) bis f), i) | Urheber der Aktivierung zählen bei der ersten Berechnung und beim Bestätigen, danach nicht mehr; je Teilfall rot unter seiner Mutation | `make test`, a) und b) auch `make e2e-embedded` |
| `POL-E2E-062` c) | Ein nach der Aktivierung angelegtes Objekt zählt nicht dazu | `make test` |
| `POL-E2E-062` g), h) | Prozess, der den Wert liest, und nachträglicher Zwischenwert | `make test`, g) auch `make e2e-embedded` |
| `POL-E2E-062` j) | Ein anderes Attribut des Auftrags wird für alle unbestimmt und auf beiden Wegen wieder bestimmt | `make test` |

## Re-Evaluierungs-Trigger

- Das Lastenheft regelt neu, wer bei einer Aktivierung als auslösende Person zählt.
- Eine Folge-ADR legt fest, wie Änderungen von vor einer Aktivierung mit der neuen Regel zusammenwirken.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | slice-621 |
| 2026-12-23 | Vor der Annahme überarbeitet: Reihenfolge statt Ausnahme, Folgen und Vermerk in ADR-0166 | slice-621 |
| 2026-12-23 | Vor der Annahme verkleinert: allein die Urheber bei der ersten Berechnung, keine Reihenfolge; die Abhängigkeit vom Zeitpunkt bleibt offen und bekommt einen eigenen Slice | slice-621 |
| 2026-12-23 | Accepted | Freigabe durch den Operator |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
