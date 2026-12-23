# ADR-0165: Urheber zwischen Aktivierung und Neuberechnung

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** keine.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f), g) und h),
[LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0128](0128-onlyby-der-aktivierung-am-aktivierten-stand.md),
[ADR-0166](0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Schärft:** [LH-FA-03.a](../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 7,
[SPEC-004](../../../spec/specification.md#spec-004--recalculation-job) i),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute)
Nr. 8 b), 8 e) und 9 a),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 c) und e),
[SPEC-403](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) Nr. 3 und 4,
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 6,
[ARC-003](../../../spec/architecture.md#arc-003)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Berechnung schreibt einen Wert nicht, wenn er einer Person ein Recht gibt, die ihn mit ausgelöst hat. Eine neue
Regel gilt sofort, ihre Neuberechnung läuft später. Dazwischen ist zweierlei offen:

1. Rechnet vorher ein anderer Auftrag mit der neuen Regel, kennt er die Person nicht, die sie aktiviert hat. Sie kann
   sich so ein Recht verschaffen, obwohl sie allein mit einer Identität unterschrieben hat, direkt oder über einen
   Prozess, der den Wert liest.
2. Sind Änderungen von vor der Aktivierung noch nicht verarbeitet, zählen deren Urheber für die neue Regel mit; sind sie
   verarbeitet, zählen sie nicht. [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) verlangt für
   das Zusammenwirken einer Aktivierung durch zwei Personen mit vorhandenen Angaben ein Ergebnis, das nicht davon
   abhängt, wann verarbeitet wird.

## Entscheidung

Wir wählen **A: Erst die alten Änderungen mit der alten Regel, dann die neue Regel**.

1. **Urheber der Aktivierung.** Sie zählen überall, wo eine Berechnung die Regel an einem Objekt erstmals rechnet,
   gleich aus welchem Auftrag: in der Prüfung, in der Urhebermenge des Werts, bei einem Wert, den eine Auswertung selbst
   berechnet, und beim Bestätigen. Danach zählen sie nur noch, wenn eine Änderung von vor der Aktivierung nachträglich
   eingeht. Haben zwei verschiedene Personen mit Identität unterschrieben, gilt ihre Ausnahme unverändert.
2. **Reihenfolge.** Eine vor der Aktivierung festgeschriebene Änderung wird mit dem Stand davor gerechnet, auch wenn ihr
   Auftrag erst später entsteht. Die erste Berechnung mit einer neuen oder geänderten Regel wartet, bis keine solche
   Änderung mehr offen ist, die in den Wert eingehen kann. Eine Ausnahme für frühere Änderungen braucht es damit nicht.
3. **Gescheiterte Aufträge.** Auf Aufträge in Quarantäne wartet sie nicht. Deren Urheber zählen mit.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A: Reihenfolge herstellen (gewählt)** | Dasselbe Ergebnis wie bei sofortiger Verarbeitung; keine Lockerung der Prüfung | Eine neue Regel wirkt an betroffenen Objekten erst nach dem Rückstand; ein Feld an Auftrag und Eintrag, eine Operation mehr |
| B: Urheber früherer Änderungen zählen immer | Unabhängig vom Zeitpunkt | Wer irgendwann eine Eingabe gesetzt hat, erhielte aus keiner neuen Regel ein Recht; das Lastenheft nennt als auslösend nur, wessen Handlung die Verarbeitung ausgelöst hat, und nimmt zwei Unterzeichnende auch neben eigenen früheren Angaben aus |
| C: Sie zählen nie | Unabhängig vom Zeitpunkt, ohne Warten | Zwei Personen, die zusammen schon nach der alten Regel einen Vorteil hätten, entgehen der Prüfung, wenn vor der Verarbeitung irgendeine Änderung der Regel aktiviert wird |
| D: Sie zählen je nach neuer oder geänderter Regel und Zahl der Beteiligten | Kein Warten | Das Ergebnis hängt bei zwei Beteiligten und bei mehreren Attributen im Auftrag weiter vom Zeitpunkt ab |
| E: Mit neuer Regel rechnet allein der Auftrag der Aktivierung | Kein Beitrag in fremden Aufträgen | Jede spätere Änderung wartet auf ihn; ein gescheiterter hält alle auf |

## Konsequenzen

- Positiv: Wer eine Regel allein aktiviert, gewinnt durch sie nichts, auch wenn ein anderer Auftrag zuerst rechnet oder
  ein Prozess den Wert liest.
- Positiv: Zwei Unterzeichnende und alle anderen erhalten dasselbe, gleich wie weit die Worker sind.
- Negativ: Bis der Rückstand von vor der Aktivierung verarbeitet ist, gilt der bisherige Wert, auch wenn die neue Regel
  ein Recht entzieht. [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f) lässt das bis zum
  Abschluss der Neuberechnung zu. Wie lange es dauert, ist nicht gemessen.
- Folgepflicht: `asOf` an Auftrag und offenem Eintrag, Operation `openCausesBefore` in beiden Speichern, Stand eines
  Auftrags nach der Änderung statt nach dem Zeitpunkt seiner Anlage.

**Verbleibende Abhängigkeiten vom Zeitpunkt.** Beide gehen allein zu Lasten der betroffenen Person; niemand gewinnt.

| Fall | Warum mit dem Lastenheft vereinbar | Neu zu prüfen, wenn |
|---|---|---|
| Die Aufträge früherer Änderungen stehen in Quarantäne: Ein Wert kann unbestimmt bleiben, den eine gelungene Verarbeitung geschrieben hätte. Rückweg ist das Bestätigen. | Das Ergebnis hängt davon ab, dass die Verarbeitung gescheitert ist, nicht davon, wann sie läuft. Warten hielte auch Regeln auf, die ein Recht entziehen, bis jemand entscheidet | das Lastenheft regelt, was bei gescheiterter Verarbeitung gilt |
| Nach der Aktivierung und vor der Verarbeitung ändert jemand eine weitere Eingabe, und die alte Regel ergäbe nur damit einen Vorteil: Frühere Änderungen zählen dann auch für die neue Regel. | Diese Abhängigkeit besteht ebenso ohne Aktivierung, wenn zwei Änderungen zusammen oder nacheinander verarbeitet werden (`POL-E2E-037`). Die spätere Änderung ist keine Angabe, die die Aktivierung vorfand | das Lastenheft bezieht den Satz zum Zeitpunkt auf jede Änderung |

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `POL-E2E-062` a), b), h) bis m), o) | Urheber der Aktivierung zählen bei der ersten Berechnung und in allem, was den Wert liest; je Teilfall rot unter seiner Mutation | `make test`, a), b) und m) auch `make e2e-embedded` |
| `POL-E2E-062` c) bis g), n), p), q) | Änderungen von vor der Aktivierung: gleiches Ergebnis in jeder Reihenfolge der Aufträge | `make test`, e) und f) auch `make e2e-embedded` |
| `PERS-CT-12` | `activationsOf` und `openCausesBefore` in beiden Speichern gleich | `make contract-test`, `make integration-test` |

## Re-Evaluierungs-Trigger

- Das Lastenheft regelt neu, wer bei einer Aktivierung als auslösende Person zählt.
- Ein Betreiber meldet, dass eine aktivierte Regel wegen des Rückstands zu spät wirkt; der Fall steht im Register
  `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | slice-621 |
| 2026-12-23 | Vor der Annahme überarbeitet: Reihenfolge statt Ausnahme, Folgen und Vermerk in ADR-0166 | slice-621 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
