# ADR-0123: Gleichheit pseudonymisierter Werte im Berechtigungsmodell über die Gleichheitsformen der Lesesicht

**Status:** Accepted

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md).

**Schärft:**
[`ARC-061`](../../../spec/architecture.md#arc-061),
[`ARC-083`](../../../spec/architecture.md#arc-083),
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-237`](../../../spec/specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym),
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen),
[`SPEC-240`](../../../spec/specification.md#spec-240--löschen-vernichten-und-restore),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister).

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

Der Vergleich vorher und nachher ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)) erhält die Änderung als
Überlagerung der Lesesicht; die gespeicherten Gleichheitsformen gehören dort zum vorherigen Wert.

Annahmen: Die Gleichheitsformen liegen in derselben Datenhaltung wie der Objektzustand, und der Persistenzadapter, der
die Lesesicht bildet, schreibt sie ohnehin. Ob ein Schlüssel vernichtet ist, nennt allein der Port der Schlüssel; ihn
liest im Lesepfad nur die Pseudonymisierung. Eine eigene Umsetzung des Policy-Ports erhält die Form gespeicherter Werte
schon heute.

## Entscheidung

Wir wählen **eine Leseoperation der Lesesicht, die die gespeicherten Gleichheitsformen eines Werts nennt, und den
Vergleich in der ausgelieferten Policy über dieselben Formen wie die Regeln der Engine**. Wo die Engine ohne
gemeinsamen Schlüssel einen Auswertungsfehler meldet, ist der Vergleich im Modell unbekannt (Nr. 2).

1. **Lesesicht.** `PolicyReadView` erhält `equalityForms(typeId, objectId, attributeId)`: die Gleichheitsformen des
   Werts eines stabil pseudonymisierten Attributs mit ihrem Schlüssel. Ein unbekanntes Objekt, ein anderes Attribut
   und ein Wert ohne solche Formen ergeben die leere Liste. Die Sicht führt pseudonymisierte Werte weiter nur als
   Form, nie als Klartext; das schärft [ADR-0044](0044-vertrag-des-policy-ports.md) Nr. 8 und löst es nicht ab.
2. **Vergleich.** Zwei stabile Formen sind gleich, wenn sie unter einem Schlüssel dieselbe Gleichheitsform haben, und
   ungleich, wenn sie unter einem gemeinsamen Schlüssel verschiedene haben. Zwei rückführbare Formen sind genau bei
   gleicher Form gleich. Ohne gemeinsamen Schlüssel, bei Formen verschiedener Art, bei einem Wert ohne Form und bei
   einem vorgeschlagenen Wert ist der Vergleich unbekannt, kein Auswertungsfehler wie in den Regeln: Eine Vernichtung
   ist dauerhaft, ein Fehler ließe jede Entscheidung mit diesem Wert scheitern, und unbekannt hält Erlaubnis und
   Verbot ohnehin auf der sicheren Seite.
3. **Vernichtete Schlüssel.** Formen eines vernichteten Schlüssels zählen ab der Vernichtung nicht mehr, mit derselben
   Bedingung wie in Auswahl und Regeln, nicht erst ab ihrer Erfassung. Ein Dekorator der Pseudonymisierung um die
   Datenquelle der Sicht liest dafür den Schlüsselbestand des Mandanten und lässt sie weg; der Persistenzadapter nennt
   die gespeicherten Formen und kennt den Schlüsselbestand nicht. Der Dekorator gehört zur Pseudonymisierung, sodass
   der Lesepfad der Policy den Port der Schlüssel nur dort liest. Er ruft ihn wie den Port der Systemrollen über das
   Paket der Frist auf eigenem Thread: in der Entscheidung mit ihrer Restfrist, im Vergleich vorher und nachher und in
   der Vorschau, die keine Dauer begrenzt, mit der Frist der Policy ab dem Aufruf. Ausfall oder Ablauf gelten als
   nicht lesbare Datenhaltung und ergeben `POLICY_UNAVAILABLE`, nie unbekannt.
4. **Änderungen zu eigenen Gunsten.** Die vorgesehene Änderung trägt je gesetztem stabilem Wert die Gleichheitsformen,
   die die Mutation gebildet hat; das Feld hat keinen Standardwert, und jeder Schreibweg, der pseudonymisiert und auf
   eigene Vorteile prüft, füllt es und pseudonymisiert dafür vor dem Vergleich. Ein Schreibweg, der nicht
   pseudonymisieren kann, weist den Wert ab. Das Nachherbild nennt diese Formen, nie die des vorherigen Werts; fehlen
   sie, nennt es keine, und der Vergleich nachher ist offen, sodass ein Vorteil abgewiesen wird statt still
   durchzugehen. Dass der Vergleich vorher und nachher die Formen eines noch nicht gespeicherten Werts erhält, steht
   nicht gegen die Zusage, dass die Policy zu einem solchen Wert weder Klartext noch Form erhält: Er ist nicht die
   Policy des Ports, sondern die Prüfung auf eigene Vorteile, die
   [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) neben das Unterliegen unter die Policy
   stellt; ihn setzt allein die ausgelieferte Policy um, und keine Form verlässt ihn (Nr. 5). Neben einem offenen Teil
   ist der Vergleich offen, nicht unbekannt; sonst entginge der Prüfung ein Recht, das die Änderung möglich macht. Im
   Restausdruck sind zwei pseudonymisierte Werte gleich, wenn der Vergleich sie gleich nennt.
5. **Kein Wert nach außen.** Weder Form noch Gleichheitsform erreicht Entscheidung, Erklärung, Audit-Ereignis oder
   Fehlermeldung.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: der Vergleich bleibt unbekannt | Kein Eingriff in Port oder Adapter; fail-closed | Das Modell sieht die Gleichheit nie, die [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) dem Regelkatalog zusagt; eine Erlaubnis über Gleichheit ist nicht formulierbar |
| B — Allein die Form im Objektzustand vergleichen | Kein Eingriff in den Port | Nach einem Wechsel des Schlüssels tragen gleiche Klartexte verschiedene Formen; der Vergleich ist dann nicht entscheidbar, solange der frühere Schlüssel noch lesbar ist, was [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) ausschließt |
| **C — Die Sicht nennt die Gleichheitsformen, die Policy vergleicht (gewählt)** | Eine Vergleichsregel im Kern, dieselbe Formenbasis wie für Regeln; der Adapter liest nur, was er schon schreibt; ein Vertragsfall prüft ihn | Der öffentliche Port und die vorgesehene Änderung wachsen; eine eigene Umsetzung der Policy erhält die Formen eines Werts unter allen lesbaren Schlüsseln statt einer |
| D — Die Sicht vergleicht selbst und nennt gleich, ungleich oder nicht entscheidbar | Keine weitere Form verlässt den Adapter | Jede Umsetzung der Sicht, auch die der Prüffälle und des Nachherbilds, baut die Vergleichsregel nach; eine Abweichung fällt erst im Vertragsfall auf |
| E — Die Policy erhält den Schlüsselbestand und bildet Formen selbst | Kein Lesen gespeicherter Formen | Ohne Klartext bildet niemand eine Form; der Klartext erreicht die Policy nach [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nicht |
| F — Vernichtung am erfassten Schlüsselstand in der Datenhaltung filtern | Kein Zugriff auf den Port der Schlüssel im Lesepfad | Formen eines vernichteten Schlüssels zählten bis zur Erfassung; das Modell stünde schlechter als die Regeln, gegenüber denen sie ab der Vernichtung nicht mehr gelten |

## Konsequenzen

- Positiv: Das Modell entscheidet Gleichheit pseudonymisierter Werte über dieselben Formen wie die Regeln, auch über
  einen Wechsel des Schlüssels; die Entscheidung hängt nicht davon ab, unter welchem Schlüssel ein Wert zuletzt
  geschrieben wurde.
- Positiv: Der Persistenzadapter liest eine Tabelle, die er schon führt; die Sicht der Prüffälle vergleicht die
  Textform, ohne Schlüssel.
- Negativ: Jede Umsetzung von `PolicyReadView` muss die Operation führen, und die Komposition legt den Dekorator um
  jede Datenquelle, die sie einer Policy, dem Vergleich vorher und nachher oder der Vorschau gibt. Eine Komposition
  ohne ihn ließe Formen eines vernichteten Schlüssels bis zum Lauf, der sie entfernt, zählen.
- Negativ: Der erste Vergleich zweier stabiler Formen in einer Sicht liest den Schlüsselbestand; fällt der Port aus,
  ist die Entscheidung `POLICY_UNAVAILABLE`, auch wenn ohne die Gleichheit ein Verbot zuträfe.
- Negativ: Jeder Anwendungsfall, der einen stabilen Wert setzt und den Vergleich vorher und nachher ruft, muss vorher
  pseudonymisieren und die Formen in die vorgesehene Änderung legen; jeder Erzeuger der Änderung nennt das Feld, auch
  leer. Den produktiven Schreibweg baut ein eigener Slice; bis dahin weist der Schreibweg der Engine neue
  pseudonymisierte Werte ab.
- Negativ: Eine eigene Umsetzung des Policy-Ports kann über die Gleichheitsformen Werte verschiedener Objekte
  gleichsetzen, auch unter einem kompromittierten Schlüssel, dessen Formen allein seine Vernichtung schützt.
- Folgepflicht: Vertragsfall `PDS-CT-06`, Sicherheitsfall `SEC-530` und Fälle des Vergleichs je Stand in
  Entscheidung und Vergleich vorher und nachher.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Port-Contract-Fixtures | `PDS-CT-06` je Persistenzadapter, `portId` `policy-data-source` ([`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 7) | `make contract-test` |
| Tests des Dekorators | Form eines Schlüssels mit `destroyedAt` fehlt ab der Vernichtung, auch ohne Erfassung; Fehler und Ablauf von `keys` ergeben `POLICY_UNAVAILABLE` ([`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 7 b), `SEC-530` (d)) | `make test` |
| Tests von `blf-policy` | Je Stand der Vergleich in Entscheidung und Vergleich vorher und nachher, mit Erlaubnis und Verbot; Nachherbild mit den Formen aus `afterEqualityForms`; keine Form in Entscheidung, Erklärung und Fehlermeldung ([`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 4 a), [`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 a), `SEC-530` (a) bis (c)) | `make test` |
| Signaturstand | `equalityForms` und `afterEqualityForms` im Textstand der Port-Module | `make port-signaturen-check` |

`ARCH-NEG-11` hält das Review, nicht `make architecture-check`
([`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Persistenzadapter die Gleichheitsformen nicht in derselben Datenhaltung führt wie den Objektzustand und
  `PDS-CT-06` deshalb nicht bestehen kann (Messgröße: ein roter Fall in `make contract-test`);
- ein Change Request zu [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
  die Gleichheit in Regeln ändert oder Gleichheit gegenüber Pseudonymen eines vernichteten Schlüssels ausdrücklich
  verlangt oder ausschließt;
- eine Entscheidung mit gleichem Datenstand in zwei Kompositionen verschieden ausfällt, weil ein Vergleich zweier
  pseudonymisierter Werte verschieden ausgeht (Messgröße: ein Fall in `make contract-test` oder einem E2E-Target nach
  [ADR-0102](0102-teststufen-unit-integration-e2e.md));
- `ARCH-NEG-11` als Regel in die Architekturprüfung kommt und den Dekorator meldet.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-556 |
| 2026-12-18 | Accepted | Annahme durch den Operator |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
