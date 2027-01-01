# ADR-0246: Prüfung einer Änderung allein am lesbaren Bestand

**Status:** Proposed

**Datum:** 2027-01-01

**Autor:** Claude (Architect)

**Bezug:** [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[ADR-0243](0243-attributfragen-an-jede-policy.md), [ADR-0244](0244-leserecht-vor-dem-aendern.md) — beide bleiben
unverändert, diese Entscheidung ergänzt sie

**Schärft:** [`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)
Nr. 2 a), Nr. 3 und Nr. 6 d) und e), [`SPEC-383`](../../../spec/specification.md#spec-383--aktionen) Nr. 4 b) und f),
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

**Bedrohung:** Wer ein Objekt, aber eines seiner Attribute nicht lesen darf, ruft `validate` für ein anderes Attribut
auf. Ein Befund am verborgenen Attribut sagt ihm, dass dort ein Wert fehlt oder gegen das Schema verstößt. Ebenso zeigt
ein Befund zur Kardinalität, dass das Objekt eine Relation zu einem verborgenen Ziel hat (THR-048).
[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) schließt das aus.

Der Auftraggeber hat am 2027-01-01 entschieden: Die Prüfung umfasst allein, was der Aufrufer lesen darf, und sagt ihm
das. Diese Entscheidung legt fest, was das im Einzelnen heißt.

Dass ein Objekt allein unter seinem eigenen Typ als vorhanden gilt, folgt schon aus
[ADR-0244](0244-leserecht-vor-dem-aendern.md) Nr. 1 und 2. Die Spezifikation sagt es jetzt ausdrücklich; eine eigene
Entscheidung ist das nicht.

## Entscheidung

Wir wählen **die Prüfung am lesbaren Bestand mit einem Hinweis, der allein von den Rechten abhängt**.

1. **Attribute:** `validate` fragt zu einem gespeicherten Objekt `attribute.read` für jedes Attribut, das der Aufruf
   nicht nennt. Einen Befund daran nennt es nur mit dieser Erlaubnis.
2. **Relationen:** Darf der Aufrufer den Zieltyp nicht uneingeschränkt lesen, zählen allein Relationen mit lesbarem
   Ziel. Eine überschrittene Höchstzahl ist dann ein Befund, eine unterschrittene Mindestzahl nicht: Weitere Relationen
   können bestehen, und der Befund wäre womöglich falsch.
3. **Hinweis:** Das Ergebnis von `validate` erhält das Feld `restrictedToReadable`. Es ist wahr, sobald dem Aufrufer ein
   Leserecht für die Prüfung fehlt, gleich ob deshalb ein Befund entfiel.
4. **`evaluate`:** Ein gespeicherter Wert, den der Aufruf nicht nennt, weist ihn nicht mehr ab, auch wenn er dem Schema
   nicht entspricht.
5. **Restauskunft:** Ein Aufruf, der wirklich ändert, prüft weiter den ganzen Stand. Er scheitert an einem verborgenen
   Verstoß und zeigt damit, dass es einen gibt. Der Fehlertext nennt das Attribut nicht, wenn der Aufruf es nicht nennt.
   Wir akzeptieren das, weil das Framework sonst ungültige Stände schriebe oder den Grund des Scheiterns falsch angäbe;
   der Aufruf verlangt die Schreiberlaubnis und steht im Audit.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Lesbares prüfen, Hinweis nach den Rechten (**gewählt**) | Die Prüfung bleibt mit eingeschränkten Rechten nutzbar; Befund und Hinweis sagen nichts über Verborgenes | `valid` ist bei gesetztem Hinweis keine Zusage für das Schreiben; je Aufruf kommen Fragen an die Policy hinzu |
| B — `ACCESS_DENIED` für den ganzen Aufruf, sobald ein Attribut oder Zieltyp nicht lesbar ist | Einfachste Regel; `valid` gilt immer für den ganzen Stand | Ein einziges verborgenes Attribut macht `validate` für den ganzen Typ unbrauchbar |
| C — Befund ohne Namen des Attributs | Der Aufrufer weiß, dass das Schreiben scheitert | Sagt weiter, dass ein verborgener Wert ungültig ist oder fehlt |
| D — wie A, aber Hinweis nur, wenn ein Befund entfiel | Weniger Hinweise | Der Hinweis selbst verrät den verborgenen Befund |

## Konsequenzen

- Positiv: Antworten von `validate` und `evaluate` hängen nicht mehr von Werten und Relationen ab, die der Aufrufer
  nicht lesen darf. Was Regeln lesen, war schon geregelt.
- Negativ: `validate` kann `valid` melden, und der ändernde Aufruf scheitert trotzdem. Der Hinweis sagt es, die
  Anwenderdokumentation ebenso.
- Negativ: `evaluate` nennt auch dem, der alles lesen darf, einen ungültigen gespeicherten Wert nicht mehr von sich aus;
  dafür ist `validate` da.
- Negativ: `validate` stellt je nicht genanntem Attribut eine Frage an die Policy.
- Negativ: `ValidationResult` erhält ein Feld. Wer den Typ selbst baut, etwa in einem eigenen Double, muss es angeben.
- Restauskunft: Nr. 5 steht bei THR-048 neben der verletzten Eindeutigkeit.

## Fitness Function

| Prüfung | Erwartung | Rote Mutation | Make-Target |
|---|---|---|---|
| `SEC-134` | Gleiche Antworten von `validate` und `evaluate` bei jedem verborgenen Stand, Gegenprobe mit vollem Leserecht nennt den Befund | Befund ohne Frage; Hinweis nur bei entfallenem Befund; verborgene Relation zählt mit; Mindestzahl als Befund trotz verborgener Ziele; `evaluate` scheitert am nicht genannten Wert; Fehlertext nennt das verborgene Attribut | `make test`, `make e2e-embedded` |
| `SEC-133` | Ein Objekt eines anderen Typs antwortet wie eine Kennung, die es nicht gibt | Frage am gefundenen Typ; Unterscheidung bei nicht deklarierter Relationsart | `make test`, `make e2e-embedded` |
| `BLR-SC-07` | `validate` mit eingeschränktem Leserecht setzt den Hinweis und nennt keinen Befund an Verborgenem | Hinweis stets falsch; Befund am verborgenen Attribut | `make contract-test` |

## Re-Evaluierungs-Trigger

Neu bewerten, sobald eine Änderung des Lastenhefts zusagt, dass eine Prüfung ohne Schreiben das Ergebnis des Schreibens
verbindlich vorhersagt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-01 | Proposed | Der Auftraggeber hat die Richtung (Option A) entschieden; diese ADR und die Texte der Spezifikation sind nicht angenommen |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
