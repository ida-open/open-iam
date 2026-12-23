# ADR-0158: Quellmenge berechneter Werte und Tilgung nach dem Löschen

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Löschumfang, berechneter
Wert“), [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

**Supersedes:** [ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) teils: in Nr. 2 b) den Satz
„Ein berechneter Wert, dessen Neuberechnung das Anwenden auslöst, wird einmal unbestimmt.“ An seine Stelle tritt Nr. 6
dieser ADR. Alles Übrige der ADR-0129 gilt fort.
[ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) teils: in Nr. 1 die Aussage zum unbestimmten
Wert. Die Position, die ihn trägt, ist ein Stand und wird mit dem Objekt bestätigt; der Wert bleibt dabei unbestimmt.
Alles Übrige jener ADR gilt fort.

**Schärft:** [SPEC-997](../../../spec/specification.md#spec-997--herkunft-berechneter-werte),
[SPEC-998](../../../spec/specification.md#spec-998--tilgung-berechneter-werte-nach-dem-löschen),
[SPEC-999](../../../spec/specification.md#spec-999--berechnete-werte-gelöschter-objekte-in-provisionierungsaufträgen),
SPEC-004 j), SPEC-119 Nr. 3, SPEC-125 e) und k), SPEC-137 Nr. 11 f) und g), SPEC-239 Nr. 2 a), SPEC-363 Nr. 9,
SPEC-365 Nr. 3 a), SPEC-386 Nr. 3 und Nr. 9 a),
SPEC-402 Nr. 8, SPEC-403 Nr. 4, SPEC-404 Nr. 4, SPEC-441 Nr. 4 g), Nr. 6 d) und i) und Nr. 9, SPEC-450 Nr. 2 d) und Nr.
3, SPEC-451, SPEC-486, SPEC-683 und SPEC-994 Nr. 1 der [Spezifikation](../../../spec/specification.md),
[ARC-002](../../../spec/architecture.md#arc-002), [ARC-003](../../../spec/architecture.md#arc-003),
[ARC-005](../../../spec/architecture.md#arc-005)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Lastenheft verlangt, dass mit einem Objekt auch die Werte berechneter Attribute anderer Objekte entfallen, in die
eines seiner Attribute allein über Berechnungen einging: aus dem geltenden Stand, aus jeder früheren Version und aus
Provisionierungsaufträgen, dort mit einer Ausnahme für Entzüge. Dafür muss zum Zeitpunkt des Löschens feststehen, in
welche Werte es einging. Drei Umstände erschweren das:

- Die Beziehung kann lange vor dem Löschen entfernt worden sein. Der heutige Bestand der Relationen zeigt sie nicht
  mehr.
- Ein Wert kann umgeformt sein (Schreibweise, Zusammensetzung) und über weitere berechnete Attribute laufen.
- Die Zahl der betroffenen Objekte ist unbegrenzt; die Transaktion des Löschens darf nicht davon abhängen.

Versionen sind außerdem unveränderlich, und ein Ziel, das ein Konto nur als Ganzes ersetzen lässt, verweigert einen
Entzug ohne ein Pflichtfeld, das es beim Lesen nicht liefert.

## Entscheidung

Wir wählen **eine flache, transitive Quellmenge je berechnetem Wert und Version, eine Tilgung, die nach dem Löschen
über die Neuberechnung läuft, und mitzusendende Felder, die der Connector erklärt**.

1. **Quellmenge:** Jeder berechnete Wert führt je Version die Kennungen aller Objekte, von denen ein Attribut direkt
   oder über berechnete Attribute einging, geschrieben im Commit des Werts. Der Schreiber hält diese Objekte bis zum
   Commit gegen das Löschen. Ein neuer Driven Port `DerivationStore` führt sie.
2. **Tilgung:** Die Löschung schreibt allein einen Tilgungsauftrag ohne Werte. Ein Worker legt je betroffener Position
   eine Neuberechnung an; ihr Ende, gelungen oder nicht, entfernt den Wert in derselben Transaktion aus Versionen,
   Vermerk und Aufträgen. Gelingt sie nicht, ist die Position unbestimmt; auch eine Prüfung über ihrer Grenze beendet
   sie. Gewartet wird je Position, nicht je Auftrag.
3. **Frühere Versionen** bleiben und tragen an der Position `UndeterminedValue`. Das ist die einzige Ausnahme von ihrer
   Unveränderlichkeit.
4. **Aufträge:** `MappingCheck.carriedFields` nennt die Felder, die ein Entzug mitsenden muss und das Ziel nicht
   liefert. Allein solche Werte bleiben, allein im letzten erfolgreichen Auftrag je Konto und allein, bis ein anderer
   Wert geschrieben ist, auch wenn die Regel schon einen neuen ergibt: Ein Entzug hängt nie daran, dass das Ziel den
   neuen annimmt. Ergibt die Neuberechnung denselben Wert, bleibt er im jüngsten und im letzten erfolgreichen Auftrag.
5. **Vergleich ohne früheren Wert:** Entfällt die `baseline` eines Vermerks, gilt der Wert vorher als unbestimmt. Jede
   Erlaubnis aus dem neuen Wert zählt damit als möglicher Vorteil.
6. **Unbekannte Urheber:** Eine Neuberechnung mit unbekannten Urhebern, etwa nach der erneut angewendeten Löschung,
   prüft gegen jede Identität des Mandanten statt pauschal unbestimmt zu enden. Geprüft werden auch Identitäten
   ohne Beziehungsweg zum Objekt, wenn eine Regel keinen verlangt. Gewinnt keine, gilt der neue Wert. Sonst bestätigen
   zwei Personen die Stände des Objekts samt der Position des unbestimmten Werts
   ([ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)) und eine dritte den Wert; der Träger führt
   dafür die Bestätigenden (`confirmedBy`). Das gilt für jede Quelle unbekannter Urheber, weil sich die Herkunft von
   `unknown` in einer vereinigten Menge nicht trennen lässt. Prozesse bleiben auf Entzüge beschränkt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A: flache transitive Quellmenge je Wert und Version (gewählt)** | Betroffene Werte über einen Index nach dem Quellobjekt; trägt entfernte Beziehungen, umgeformte Werte und Ketten; das Löschen bleibt kurz | Zusätzliche Datensätze je berechnetem Wert, ihre Zahl wächst mit den gelesenen Objekten; geteilte Sperre auf die gelesenen Objekte beim Zurückschreiben |
| B: nur direkt gelesene Objekte mit Version, Kette beim Löschen verfolgt | Weniger Datensätze je Wert | Rekursive Suche über Versionen beim Tilgen; ist ein Zwischenobjekt gelöscht, reißt die Kette, und Werte bleiben stehen |
| C: aus `dependencyGraph` und heutigen Relationen ableiten | Kein neuer Bestand | Verfehlt jede früher entfernte Beziehung und damit den ersten Lauf der Boundary in [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| D: Versionen und Aufträge nach den Werten des gelöschten Objekts durchsuchen | Kein neuer Bestand | Verfehlt umgeformte Werte und trifft gleichlautende fremde; das Lastenheft führt genau das als Gegenprobe |
| E: berechnete Werte in früheren Versionen gar nicht speichern oder pauschal entfernen | Einfach, kein Rückstand in der Historie | Nimmt der Versionshistorie jeden berechneten Wert, auch ohne Löschung; löst Aufträge und geltenden Stand nicht |
| F: eine Quellmenge je Position über alle Versionen | Weniger Datensätze, keine Zuordnung der Menge zu Versionen | Hält die Zusage nicht: Ging das Objekt allein in eine frühere Version ein, gälte auch der geltende Wert als betroffen; scheitert seine Neuberechnung, entfiele er samt Rechten, obwohl nichts aus dem gelöschten Objekt in ihm steckt |
| G: je Position zwei Mengen, für den geltenden Wert und für alle früheren zusammen | Hält die Zusage; weniger Datensätze als A | Jedes Löschen eines Objekts, das einmal einging, etwa einer alten Abteilung, nimmt der Historie der Position auch jeden Wert aus anderen Objekten, im laufenden Betrieb und nicht nur im Altbestand. Rückfall, wenn der Trigger unten die Zahl der Datensätze ausweist |
| H: unbekannte Urheber weiter pauschal unbestimmt | Keine Prüfung gegen alle Identitäten | Nach einem Restore gelänge keine Neuberechnung mit neuem Wert; der zweite Lauf der Boundary in [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) wäre nicht erfüllbar |

## Konsequenzen

- Das Löschen bleibt von der Zahl der betroffenen Werte unabhängig; bis zum Ende der Neuberechnung bestehen sie fort,
  wie es das Lastenheft zulässt.
- Werden viele Werte zugleich unbestimmt, entfallen die Erlaubnisse, Konten und Zuordnungen daran, und Verbote treffen
  zu. Das ist die vorsichtige Richtung und kann viele Personen treffen; bestätigt wird je Wert.
- Altbestand hat keine Quellmenge. Geltende Werte erhalten sie durch eine einmalige Neuberechnung bei der
  Bereitstellung. Frühere Versionen gelten beim Löschen als betroffen, sobald eine Regel den Typ des gelöschten Objekts
  liest; dabei entfallen auch Werte, in die es nicht einging.
- Jeder Connector muss `carriedFields` angeben. Ein Connector, der ein Feld verschweigt, scheitert an `TGT-CT-18`.
- Ist der Abgleichswert eines Kontos getilgt, kann ein verschwundenes Konto bis zum nächsten verifizierten Auftrag nicht
  abgelöst werden.
- Nach einem Restore kann die Prüfung gegen alle Identitäten ihre Grenze überschreiten; der Wert ist dann unbestimmt und
  braucht drei Personen. Wie oft das eintritt, ist nicht gemessen.
- Früher entstandene Versionen ohne Quellmenge bleiben allein verschont, wenn die Uhren der Instanzen um weniger als
  eine Stunde abweichen; das sichert der Betreiber.
- **Annahme, nicht gemessen:** Zahl der Datensätze je Wert und Dauer der geteilten Sperren bleiben im Rahmen von
  [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), weil Berechnungen wenige
  Objekte lesen. Hält sie nicht, greift der Trigger unten.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit, PostgreSQL | `PERS-CT-34`, `PERS-CT-35`: Quellmenge je Version, Wettlauf mit dem Löschen, Tilgung allein der betroffenen Position | `make contract-test`, `make integration-test` |
| Testkit der Connectoren | `TGT-CT-18`: `carriedFields` vollständig und ausreichend für einen Entzug | `make contract-test` |
| E2E Kern | `E2E-063`, `E2E-064`, `POL-E2E-047`: Ketten, auch am selben Objekt, unbekannte Urheber, umgeformte Werte, früher entfernte Beziehung, Restore, Altbestand, nicht gelungene Neuberechnung | `make e2e-embedded` |
| E2E Provisionierung | `PROV-E2E-023`: die Läufe der Boundary mit beiden Zielarten und ihren Gegenproben | Target der Familie nach SPEC-155 |

## Re-Evaluierungs-Trigger

Ein Lauf von `make skalierungsmessung` verfehlt sein Ziel, und sein Protokoll weist das Schreiben der Quellmenge oder
das Warten auf die geteilten Sperren als Anteil aus; oder ein Regelpaket wird vorgelegt, dessen Berechnung über eine
unbegrenzte Zahl von Objekten aggregiert.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | Lastenheft 0.115.0 |
| 2026-12-22 | Entwurf nach dem Review überarbeitet: Ausgänge der Neuberechnung, unbekannte Urheber, gehaltene Werte, Alternativen F bis H | `2026-12-22-adr-0158-spec-0115-review.md` |
| 2026-12-22 | Entwurf nach der Nachschau berichtigt: Regeln ohne Weg, Teilablösung von ADR-0131, Randfälle | `2026-12-22-adr-0158-spec-0115-nachschau.md` |
| 2026-12-22 | Accepted durch den Menschen nach gemeinsamer Prüfung von ADR und Spezifikation mit Nachträgen | Operator |
| 2026-12-22 | Nachtrag vor dem Merge allein in `Schärft:`: SPEC-119 Nr. 3, SPEC-125 e) und SPEC-365 Nr. 3 a), nach dem Abgleich mit dem Löschen in Aufträgen; die Entscheidung ist unverändert | `2026-12-22-adr-0158-spec-0115-nachschau.md` |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
