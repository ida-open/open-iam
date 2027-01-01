# ADR-0243: Das Framework fragt jede Policy je Attribut

**Status:** Accepted

**Datum:** 2026-12-31

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und b),
[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0044](0044-vertrag-des-policy-ports.md) — bleibt unverändert, diese Entscheidung ergänzt sie

**Schärft:** [`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 8
(`POL-CT-26`) und Nr. 9, [`SPEC-383`](../../../spec/specification.md#spec-383--aktionen),
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 7,
[`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 4 a),
[`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) Nr. 6 a),
[`SPEC-994`](../../../spec/specification.md#spec-994--bestätigen-von-ständen-mit-unbekannten-urhebern) Nr. 4,
[`SPEC-313`](../../../spec/specification.md#spec-313--berechtigungsberichte) Nr. 3, `SPEC-057` (SEC-79, SEC-130),
`SPEC-317` (GOV-E2E-051), [`ARC-082`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) unterstellt jeden lesenden und
schreibenden Zugriff auf Objekte **und Attribute** der Policy. Der Port kennt dafür die Aktionen `attribute.read` und
`attribute.write`. Die Spezifikation sagte an mehreren Stellen, gefragt werde „je geschütztem Attribut“, an anderen „je
Attribut“. Geschützt ist ein Attribut aber durch das Modell der ausgelieferten Policy oder durch ein Merkmal, das das
Framework kennt. Was eine eigene Umsetzung für schützenswert hält, erfährt das Framework nicht.

**Bedrohung:** Eine Policy verbietet ein Attribut, das das Framework nicht als geschützt kennt. Fragt es sie nicht,
liefert, ändert oder wertet es das Attribut aus, und das Verbot wirkt still nicht (THR-048).

## Entscheidung

Wir wählen **die Frage je Attribut bei jeder Umsetzung des Policy-Ports**.

1. **Frage:** Für jedes Attribut, das das Framework einem Aufrufer liefert oder für seinen Aufruf auswertet, fragt es
   `attribute.read`; für jedes, das der Aufruf setzt oder entfernt, `attribute.write`. Ob das Attribut geschützt ist,
   ändert daran nichts.
2. **Antwort:** Allein die Policy entscheidet. Aus der Erlaubnis am Objekt schließt das Framework nichts für ein
   Attribut. Will eine Umsetzung sie auf die Attribute erstrecken, sagt sie es in ihrer Antwort, wie es die
   ausgelieferte für nicht geschützte Attribute tut.
3. **Ausblenden oder Verweigern:** `DENY` auf `attribute.read` weist den Abruf ab, `HIDE` lässt das Attribut weg. Ohne
   ausdrückliche Festlegung antwortet jede Umsetzung für ein nicht lesbares Attribut `HIDE`; ein Vertragsfall hält das.
4. **Berichte:** Das Recht am Bericht öffnet den Bericht, nicht die Attribute der Objekte darin. Ein Attribut steht nur
   mit `object.read` am Objekt und `ALLOW` für `attribute.read`; sonst fehlt es, auch bei `DENY`, und der Bericht
   gelingt. Eine Zuweisung bleibt so prüfbar, ohne dass die Policy den Bericht zum Leserecht erweitert.
5. **Grenze:** Die Wege ohne Frage an den Port bleiben, darunter die Verarbeitung nach freigegebenen Regeln.
6. **Ausnahme Bestellkatalog:** Der Katalog der beantragbaren Rollen und Zugriffsangebote fragt `attribute.read` weiter
   nur für geschützte Attribute. Nach [LH-FA-39](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung)
   m) setzt er keine Erlaubnis zum Lesen voraus. Fragte er jedes Attribut, ließe er bei fehlendem Leserecht auch die
   Namen weg, an denen der Antragsteller einen Eintrag erkennt. Ein ausdrückliches Verbot unterscheidet der Port nicht
   von einer fehlenden Erlaubnis.

Die Signaturen des Ports ändern sich nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Frage je Attribut bei jeder Umsetzung (**gewählt**) | Jedes Verbot wirkt, gleich wer es kennt; ein Vertrag für alle Umsetzungen | Eine eigene Umsetzung, die `attribute.*` ablehnt, muss ergänzt werden; mehr Fragen je Aufruf |
| B — Frage nur für geschützte Attribute | Wenige Fragen; vorhandene eigene Umsetzungen laufen weiter | Das Verbot einer eigenen Umsetzung für ein anderes Attribut wirkt nicht; widerspricht der Zusage für Attribute in [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) |
| C — Die Umsetzung meldet dem Framework, welche Attribute sie entscheidet | Verbote wirken bei wenigen Fragen | Erweitert den öffentlichen Port; eine vergessene Meldung öffnet das Attribut; hängt die Meldung am Modellstand, darf sie nicht gehalten werden |
| D — Frage je Attribut, ein `DENY` ohne Festlegung gilt als „folgt dem Objekt“ | Vorhandene eigene Umsetzungen laufen weiter | Das Framework müsste ein ausdrückliches Verbot von einer fehlenden Festlegung unterscheiden, was der Port nicht ausdrückt; ein Verbot würde als Erlaubnis gelesen |

## Konsequenzen

- Positiv: Ein Attributverbot wirkt beim Lesen, Schreiben, Auswählen und Auswerten bei jeder Umsetzung.
- Negativ: Eine eigene Umsetzung, die Objekte erlaubt und `attribute.*` mit `DENY` beantwortet, weist Lesen und
  Schreiben ab, bis sie die Aktionen beantwortet. Sie versagt dabei zur sicheren Seite. Die Anwenderdokumentation und
  die Hinweise zur Version nennen das.
- Negativ: Die Zahl der Entscheidungen wächst mit der Zahl der gelieferten und gesetzten Attribute.
- Negativ: Verbietet eine eigene Umsetzung ein Attribut, das das Framework nicht als geschützt kennt, wirkt das im
  Bestellkatalog nicht: Name, Beschreibung, Erweiterung oder Anzeigeangabe steht dort trotzdem. Die Betreiberanleitung
  nennt, dass diese Felder keine vertraulichen Angaben tragen sollen.
- Neutral: Ein Attribut ohne eigene Regel bleibt mit der ausgelieferten Policy lesbar, wenn das Objekt lesbar ist.

## Fitness Function

| Prüfung | Erwartung | Rote Mutation | Make-Target |
|---|---|---|---|
| `POL-CT-26` gegen jede Umsetzung des Testkits | `ALLOW` oder `HIDE` ohne `explicit`, `HIDE` mit `explicit` | Die Umsetzung antwortet ohne Festlegung `DENY`, oder sie erlaubt mit `explicit` | `make contract-test` |
| `SEC-130` mit aufzeichnender eigener Policy | Je Attribut eine Frage; Verbot wirkt bei Lesen, Ändern, Anlegen, Auswerten und Auswählen | Die Frage entfällt für ein ungeschütztes Attribut | `make test`, `make e2e-embedded` |
| `GOV-E2E-051` mit `HIDE`, `DENY` und ohne `object.read` | Das Attribut fehlt in jeder Sicht, der Bericht gelingt | `access.report.read` gilt als Leserecht, oder ein `DENY` weist den Bericht ab | `make e2e-embedded` |
| `SEC-79` mit verbotenem ungeschützten Attribut | `ACCESS_DENIED` ohne Aussage über den Wert | Die Auswertung fragt nur geschützte Attribute | `make test`, `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Neu bewerten, sobald eine Messung nach `harness/sensors/skalierungsmessung.md` ein Leistungsziel des Lastenhefts wegen
der Fragen je Attribut verfehlt (festgehalten im Bericht dieser Messung) oder sobald der Port `PolicyPort` in einer
neuen Hauptversion geändert wird. Die Ausnahme für den Bestellkatalog ist neu zu bewerten, sobald eine Änderung von
[LH-FA-39](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) m) ein Leserecht verlangt oder der
Port ein ausdrückliches Verbot von einer fehlenden Festlegung unterscheidet.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-31 | Proposed | Richtungsentscheidung des Auftraggebers, auch zur Ausnahme für den Bestellkatalog; der Wortlaut ist nicht angenommen |
| 2026-12-31 | Accepted | Annahme durch den Auftraggeber samt den zugehörigen Spezifikationstexten |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
