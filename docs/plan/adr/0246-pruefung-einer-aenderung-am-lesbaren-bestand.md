# ADR-0246: Prüfung einer Änderung allein am lesbaren Bestand

**Status:** Accepted

**Datum:** 2027-01-01

**Autor:** Claude (Architect)

**Bezug:** [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[ADR-0243](0243-attributfragen-an-jede-policy.md), [ADR-0244](0244-leserecht-vor-dem-aendern.md) — beide bleiben
unverändert, diese Entscheidung ergänzt sie

**Schärft:** [`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)
Nr. 2 a), Nr. 3 und Nr. 6 a) und d) bis g), `SPEC-010` und `SPEC-025` (Anpassung),
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen) Nr. 4 b) und f),
[`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 b) und Nr. 4 c),
[`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge)
Nr. 4,
`SPEC-057` (SEC-133, SEC-134), THR-048 im Bedrohungsregister und `REG-E2E-012`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`validate` und `evaluate` mit `simulate` prüfen eine Änderung, ohne sie zu schreiben. Sie prüfen den ganzen Stand nach
der Änderung, also auch Attribute, die der Aufruf nicht nennt, und Relationen, deren Ziel der Aufrufer nicht lesen darf.

**Bedrohung:** Wer ein Objekt, aber nicht alles daran lesen darf, ruft eine Prüfung auf und schließt aus der Antwort auf
das Verborgene (THR-048). Die Wege:

- Ein Befund an einem verborgenen Attribut sagt, dass dort ein Wert fehlt oder gegen das Schema verstößt.
- Ein Befund zur Kardinalität zeigt eine Relation zu einem verborgenen Ziel oder eine Relation, deren Lesen die
  Objektports ausschließen, etwa zur Vorgesetzten.
- Der Hinweis auf fehlende betroffene Objekte zeigt, dass ein verborgenes Objekt vom geprüften abhängt.
- Ein verborgenes neues Ziel antwortet anders als ein fehlendes, sobald eine Regel der Relationsart folgt.

[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) schließt das aus.

Der Auftraggeber hat am 2027-01-01 entschieden: Die Prüfung umfasst allein, was der Aufrufer lesen darf, und sagt ihm
das. Diese Entscheidung legt fest, was das im Einzelnen heißt.

Dass ein Objekt allein unter seinem eigenen Typ als vorhanden gilt, folgt schon aus
[ADR-0244](0244-leserecht-vor-dem-aendern.md) Nr. 1 und 2. Die Spezifikation sagt es jetzt ausdrücklich; eine eigene
Entscheidung ist das nicht.

## Entscheidung

Wir wählen **die Prüfung am lesbaren Bestand mit einem Hinweis, der allein von den Rechten abhängt**.

1. **Attribute:** `validate` fragt zu einem gespeicherten Objekt `attribute.read` für jedes Attribut, das der Aufruf
   nicht nennt. Einen Befund daran nennt es nur mit dieser Erlaubnis. An einem genannten Attribut steht allein der
   Befund zur Angabe des Aufrufs, nie einer zum gespeicherten Wert.
2. **Relationen:** Darf der Aufrufer den Zieltyp nicht uneingeschränkt lesen, zählen allein Relationen mit lesbarem
   Ziel. Eine überschrittene Höchstzahl ist dann ein Befund, eine unterschrittene Mindestzahl nicht: Weitere Relationen
   können bestehen, und der Befund wäre womöglich falsch.
3. **Neues Ziel:** Ein neues Ziel, das der Aufrufer nicht lesen darf, gilt für den ganzen Aufruf als nicht vorhanden,
   auch für die Regeln.
4. **Ausgeschlossene Relationsart:** Nennt der Aufruf eine Relationsart, deren Lesen die Objektports ausschließen, ist
   er `ACCESS_DENIED`, gleich welcher Bestand vorliegt. Solche Arten sind verwaltet; die Objektports ändern sie nie.
5. **Betroffene Objekte:** `evaluate` mit `simulate` nennt nur solche, zu denen der Aufrufer den ganzen Weg der
   Berechnung lesen darf. Führt ein Weg über eine ausgeschlossene Relationsart, fehlt das Objekt für jeden Aufrufer; der
   Hinweis steht dann immer.
6. **Hinweis:** `restrictedToReadable` steht in den Ergebnissen beider Operationen und folgt allein aus den Rechten des
   Aufrufers, den Deklarationen und den aktiven Regeln, gleich ob etwas in der Antwort fehlt.
7. **`evaluate`:** Ein gespeicherter Wert, den der Aufruf nicht nennt, weist ihn nicht mehr ab, auch wenn er dem Schema
   nicht entspricht.
8. **Restauskunft beim Ändern:** Ein Aufruf, der wirklich ändert, prüft weiter den ganzen Stand. Er scheitert an einem
   verborgenen Verstoß und zeigt damit, dass es einen gibt. Der Fehlertext nennt weder das Attribut noch die Art des
   Verstoßes, wenn der Aufruf es nicht nennt. Wir akzeptieren das, weil das Framework sonst ungültige Stände schriebe
   oder einen falschen Grund nennte und weil der Aufruf die Schreiberlaubnis verlangt. Diese Abweisung steht nicht im
   Audit. Die Spezifikation verlangt dafür einen Logeintrag; der Kern schreibt ihn noch nicht. Bis dahin hinterlässt
   wiederholtes Probieren keine Spur.
9. **Restauskunft aus Regeln:** Das Ergebnis einer Regel zeigt, was sie an lesbaren Objekten liest, auch eine
   Relation mit ausgeschlossenem Lesen zwischen ihnen. Wir akzeptieren das: Zwei verschiedene
   Principals haben die Regel unterschrieben; die Freigabe weist auf diese Auskunft nicht hin, die Anleitung schon. Ein
   Verbot nähme jedem Aufrufer die Prüfung und Simulation jedes Typs, zu dem eine Regel einer solchen Relation folgt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Lesbares prüfen, Hinweis nach den Rechten (**gewählt**) | Die Prüfung bleibt mit eingeschränkten Rechten nutzbar; Befund und Hinweis sagen nichts über Verborgenes | `valid` ist bei gesetztem Hinweis keine Zusage für das Schreiben; je Aufruf kommen Fragen an die Policy hinzu |
| B — `ACCESS_DENIED` für den ganzen Aufruf, sobald ein Attribut oder Zieltyp nicht lesbar ist | Einfachste Regel; `valid` gilt immer für den ganzen Stand | Ein einziges verborgenes Attribut macht `validate` für den ganzen Typ unbrauchbar |
| C — Befund ohne Namen des Attributs | Der Aufrufer weiß, dass das Schreiben scheitert | Sagt weiter, dass ein verborgener Wert ungültig ist oder fehlt |
| D — wie A, aber Hinweis nur, wenn ein Befund oder ein betroffenes Objekt entfiel | Weniger Hinweise | Der Hinweis selbst verrät den verborgenen Befund oder das verborgene Objekt |
| E — wie A, dazu `ACCESS_DENIED`, sobald eine ausgewertete Regel einer ausgeschlossenen Relationsart folgt | Keine Restauskunft nach Nr. 9 | Für Identitäten mit einer solchen Regel könnte niemand mehr prüfen oder simulieren |

## Konsequenzen

- Positiv: Antworten von `validate` und `evaluate` hängen von verborgenen Werten und Relationen nur noch dort ab, wo
  `SPEC-456` Nr. 6 d) es nennt.
- Negativ: `validate` kann `valid` melden, und der ändernde Aufruf scheitert trotzdem. Der Hinweis sagt es, die
  Anwenderdokumentation ebenso.
- Negativ: `evaluate` nennt auch dem, der alles lesen darf, einen ungültigen gespeicherten Wert nicht mehr von sich aus;
  dafür ist `validate` da.
- Negativ: `validate` stellt je nicht genanntem Attribut eine Frage an die Policy, `evaluate` mit `simulate` je Typ auf
  den Wegen der Berechnung.
- Negativ: Wer einen dieser Typen nur eingeschränkt lesen darf, sieht den Hinweis bei jeder Simulation, auch wenn
  nichts fehlt.
- Negativ: Hängt ein Objekt über ein verborgenes oder eine ausgeschlossene Relationsart ab, fehlt es in der Simulation,
  auch wenn der Aufrufer es selbst lesen darf; im zweiten Fall bei jedem Aufrufer.
- Negativ: Eine Änderung an Vorgesetzten, Verantwortlichen, Einheiten oder Rollenzuweisungen lässt sich mit `validate`
  und `evaluate` nicht prüfen oder simulieren. Die Ports ihrer Module führen sie aus; eine Simulation bieten sie nicht.
- Negativ: `ValidationResult` erhält ein Feld. Wer den Typ selbst baut, etwa in einem eigenen Double, muss es angeben.
- Restauskunft: Nr. 8 und Nr. 9 stehen bei THR-048 neben der verletzten Eindeutigkeit.

## Fitness Function

| Prüfung | Erwartung | Rote Mutation | Make-Target |
|---|---|---|---|
| `SEC-134` | Gleiche Antworten von `validate` und `evaluate` bei jedem verborgenen Stand, Gegenprobe mit vollem Leserecht nennt den Befund | Befund ohne Frage; Hinweis nur bei entfallenem Befund; verborgene Relation zählt mit; Hinweis nur bei entfallenem betroffenem Objekt; verborgenes neues Ziel geht in die Regel ein; ausgeschlossene Relationsart wird gezählt; zweiter Befund am genannten berechneten Attribut; Mindestzahl als Befund trotz verborgener Ziele; `evaluate` scheitert am nicht genannten Wert; Fehlertext nennt das verborgene Attribut oder die Art des Verstoßes | `make test`, `make e2e-embedded` |
| `SEC-133` | Ein Objekt eines anderen Typs antwortet wie eine Kennung, die es nicht gibt | Frage am gefundenen Typ; Unterscheidung bei nicht deklarierter Relationsart | `make test`, `make e2e-embedded` |
| `BLR-SC-07` | `validate` mit eingeschränktem Leserecht setzt den Hinweis und nennt keinen Befund an Verborgenem | Hinweis stets falsch; Befund am verborgenen Attribut | `make contract-test` |

## Re-Evaluierungs-Trigger

Neu bewerten, sobald eine Änderung des Lastenhefts zusagt, dass eine Prüfung ohne Schreiben das Ergebnis des Schreibens
verbindlich vorhersagt, oder sobald ein Modul dem Kern die Leserechte an seinen ausgeschlossenen Relationsarten
beantworten kann (dann Nr. 4, 5 und 9).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-01 | Proposed | Der Auftraggeber hat die Richtung (Option A) entschieden; diese ADR und die Texte der Spezifikation sind nicht angenommen |
| 2027-01-01 | Accepted | Entscheidung des Auftraggebers samt den zugehörigen Spezifikationstexten; Reviews `2027-01-01-slice-822-review` und `2027-01-01-slice-822-review-r2`, deren Befunde vor der Annahme eingearbeitet sind |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
