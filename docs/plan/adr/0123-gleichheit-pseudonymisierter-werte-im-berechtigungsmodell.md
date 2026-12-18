# ADR-0123: Gleichheit pseudonymisierter Werte im Berechtigungsmodell über die Gleichheitsformen der Lesesicht

**Status:** Proposed

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md).

**Schärft:**
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen),
[`SPEC-240`](../../../spec/specification.md#spec-240--löschen-vernichten-und-restore).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt zu, dass die
deklarativen Regeln des Regelkatalogs ein pseudonymisiertes Attribut als Existenz und als Gleichheit mit einem anderen
Wert desselben Attributs sehen, mit reproduzierbarem Ergebnis, und dass Gleichheit über einen Wechsel des Schlüssels
entscheidbar bleibt, solange der frühere lesbar ist (c)). Das Berechtigungsmodell gehört zum Regelkatalog
([`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e)), und für seine Bedingungen gelten diese
Grenzen (b) 3.).

Die Policy liest gespeicherte Werte allein über die Lesesicht, und die führt einen pseudonymisierten Wert nur als Form
([ADR-0044](0044-vertrag-des-policy-ports.md) Nr. 8). Die Form im Objektzustand entsteht unter dem Schlüssel, der beim
Schreiben aktiv war. Zwei Werte mit demselben Klartext tragen nach einem Wechsel des Schlüssels verschiedene Formen;
gleich sind sie nur über die Gleichheitsformen, die das Framework je Wert unter jedem lesbaren Schlüssel speichert
([ADR-0027](0027-pseudonymisierung-im-framework.md) Nr. 5). Die Policy kennt weder Schlüssel noch Klartext. Bisher ist
`eq` bzw. `ne` zweier solcher Werte in einer Bedingung deshalb stets unbekannt: Ein Verbot trifft zu, eine Erlaubnis
nicht. Das Modell sieht die zugesagte Gleichheit nicht.

Annahmen: Die Gleichheitsformen liegen in derselben Datenhaltung wie der Objektzustand, und der Persistenzadapter, der
die Lesesicht bildet, schreibt sie ohnehin. Die Vernichtung eines Schlüssels erfasst das Framework in derselben
Datenhaltung. Eine eigene Umsetzung des Policy-Ports erhält die Form gespeicherter Werte schon heute.

## Entscheidung

Wir wählen **eine Leseoperation der Lesesicht, die die gespeicherten Gleichheitsformen eines Werts nennt, und den
Vergleich in der ausgelieferten Policy nach derselben Regel wie in den Regeln der Engine**.

1. **Lesesicht.** `PolicyReadView` erhält `equalityForms(typeId, objectId, attributeId)`: die Gleichheitsformen des
   Werts eines stabil pseudonymisierten Attributs mit ihrem Schlüssel. Ein unbekanntes Objekt, ein anderes Attribut
   und ein Wert ohne solche Formen ergeben die leere Liste. Formen eines vernichteten Schlüssels zählen ab der
   Vernichtung nicht mehr, mit derselben Bedingung wie in Auswahl und Regeln: Ein Dekorator des Frameworks um die
   Datenquelle der Sicht liest den Schlüsselbestand des Mandanten und lässt sie weg; der Persistenzadapter nennt die
   gespeicherten Formen und kennt den Schlüsselbestand nicht.
   Die Sicht führt pseudonymisierte Werte weiter nur als Form, nie als Klartext; das schärft
   [ADR-0044](0044-vertrag-des-policy-ports.md) Nr. 8 und löst es nicht ab.
2. **Vergleich.** Zwei stabile Formen sind gleich, wenn sie unter einem Schlüssel dieselbe Gleichheitsform haben, und
   ungleich, wenn sie unter einem gemeinsamen Schlüssel verschiedene haben. Zwei rückführbare Formen sind genau bei
   gleicher Form gleich. Ohne gemeinsamen Schlüssel, bei Formen verschiedener Art, bei einem Wert ohne Form und bei
   einem vorgeschlagenen Wert ist der Vergleich unbekannt, kein Auswertungsfehler: Eine Vernichtung ist dauerhaft, und
   ein Fehler ließe asynchrone Verarbeitung ohne Aussicht wiederholen.
3. **Änderungen zu eigenen Gunsten.** Der Vergleich vorher und nachher
   ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)) liest nachher die Formen, die die Mutation gebildet hat. Neben
   einem offenen Teil ist der Vergleich offen, nicht unbekannt; sonst entginge der Prüfung ein Recht, das die Änderung
   möglich macht. Im Restausdruck sind zwei pseudonymisierte Werte gleich, wenn der Vergleich sie gleich nennt.
4. **Kein Wert nach außen.** Weder Form noch Gleichheitsform erreicht Entscheidung, Erklärung, Audit-Ereignis oder
   Fehlermeldung.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: der Vergleich bleibt unbekannt | Kein Eingriff in Port oder Adapter; fail-closed | Das Modell sieht die Gleichheit nie, die [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) dem Regelkatalog zusagt; eine Erlaubnis über Gleichheit ist nicht formulierbar |
| B — Allein die Form im Objektzustand vergleichen | Kein Eingriff in den Port | Nach einem Wechsel des Schlüssels tragen gleiche Klartexte verschiedene Formen; der Vergleich ist dann nicht entscheidbar, solange der frühere Schlüssel noch lesbar ist, was [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) ausschließt |
| **C — Die Sicht nennt die Gleichheitsformen, die Policy vergleicht (gewählt)** | Eine Vergleichsregel im Kern, dieselbe wie für Regeln; der Adapter liest nur, was er schon schreibt; ein Vertragsfall prüft ihn | Der öffentliche Port wächst um eine Operation; eine eigene Umsetzung der Policy erhält die Formen eines Werts unter allen lesbaren Schlüsseln statt einer |
| D — Die Sicht vergleicht selbst und nennt gleich, ungleich oder nicht entscheidbar | Keine weitere Form verlässt den Adapter | Jede Umsetzung der Sicht, auch die der Prüffälle und des Nachherbilds, baut die Vergleichsregel nach; eine Abweichung fällt erst im Vertragsfall auf |
| E — Die Policy erhält den Schlüsselbestand und bildet Formen selbst | Kein Lesen gespeicherter Formen | Ohne Klartext bildet niemand eine Form; der Klartext erreicht die Policy nach [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nicht |

## Konsequenzen

- Positiv: Das Modell entscheidet Gleichheit pseudonymisierter Werte wie die Regeln, auch über einen Wechsel des
  Schlüssels; die Entscheidung hängt nicht davon ab, unter welchem Schlüssel ein Wert zuletzt geschrieben wurde.
- Positiv: Der Persistenzadapter liest eine Tabelle, die er schon führt; die Sicht der Prüffälle vergleicht die
  Textform, ohne Schlüssel.
- Negativ: Jede Umsetzung von `PolicyReadView` muss die Operation führen, und die Komposition legt den Dekorator um
  jede Datenquelle, die sie einer Policy oder dem Vergleich vorher und nachher gibt. Eine Komposition ohne ihn ließe
  Formen eines vernichteten Schlüssels bis zum Lauf, der sie entfernt, zählen.
- Negativ: Der erste Vergleich zweier stabiler Formen in einer Sicht liest den Schlüsselbestand; scheitert das,
  scheitert der Abruf.
- Negativ: Eine eigene Umsetzung des Policy-Ports kann über die Gleichheitsformen Werte verschiedener Objekte
  gleichsetzen, auch unter einem kompromittierten Schlüssel, dessen Formen allein seine Vernichtung schützt.
- Folgepflicht: Vertragsfall `PDS-CT-06` und Fälle des Vergleichs je Stand in Entscheidung und Vergleich vorher und
  nachher.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Port-Contract-Fixtures | `PDS-CT-06` je Persistenzadapter, `portId` `policy-data-source` ([`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 7) | `make contract-test` |
| Tests des Dekorators | Form eines Schlüssels mit `destroyedAt` fehlt ab der Vernichtung, auch ohne Erfassung; Fehler von `keys` wirft ([`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 7 b)) | `make test` |
| Tests von `blf-policy` | Je Stand der Vergleich in Entscheidung und Vergleich vorher und nachher, mit Erlaubnis und Verbot; keine Form in Entscheidung, Erklärung und Fehlermeldung ([`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 4 a), [`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 a)) | `make test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Persistenzadapter die Gleichheitsformen nicht in derselben Datenhaltung führt wie den Objektzustand und
  `PDS-CT-06` deshalb nicht bestehen kann (Messgröße: ein roter Fall in `make contract-test`);
- ein Change Request zu [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
  die Gleichheit in Regeln ändert oder Gleichheit gegenüber Pseudonymen eines vernichteten Schlüssels ausdrücklich
  verlangt oder ausschließt;
- eine Entscheidung mit gleichem Datenstand in zwei Kompositionen verschieden ausfällt, weil ein Vergleich zweier
  pseudonymisierter Werte verschieden ausgeht (Messgröße: ein Fall in `make contract-test` oder einem E2E-Target nach
  [ADR-0102](0102-teststufen-unit-integration-e2e.md)).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-556 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
