# ADR-0163: Gleichheit pseudonymisierter Werte in Regeln über die Gleichheitsformen der Lesesicht

**Status:** Proposed

**Datum:** 2026-12-22

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0027](0027-pseudonymisierung-im-framework.md), [ADR-0044](0044-vertrag-des-policy-ports.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0123](0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md).

**Schärft:**
[`ARC-061`](../../../spec/architecture.md#arc-061),
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen),
[`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-393`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports),
[`SPEC-457`](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung),
[`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
lässt in Regeln die Gleichheit zweier Werte desselben pseudonymisierten Attributs zu und sagt in c) zu, dass sie über
einen Schlüsselwechsel entscheidbar bleibt, solange der frühere Schlüssel lesbar ist. Nach einem Wechsel tragen zwei
gleiche stabile Werte im Objektzustand verschiedene Formen. Die Entscheidung über gleich oder ungleich braucht deshalb
die Gleichheitsformen unter allen lesbaren Schlüsseln, und eine Form unter einem vernichteten Schlüssel darf ab der
Vernichtung nicht mehr zählen.

[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)
Nr. 1 legt das Ergebnis des Vergleichs fest, nicht den Weg, auf dem die Engine die Formen liest. Die Ports
der Objekte liefern den Objektzustand ohne Gleichheitsformen. Für die Policy hat
[ADR-0123](0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) den Weg festgelegt: `equalityForms` der
Lesesicht, umschlossen von einem Dekorator der Pseudonymisierung, der vernichtete Schlüssel ausfiltert. Diese
Entscheidung ergänzt sie für Regeln und löst sie nicht ab.

## Entscheidung

1. **Leseweg.** Jede Auswertung der Engine (Validierung, berechnetes Attribut, Entscheidung, Prozessschritt, `validate`,
   `evaluate`) liest gespeicherte Gleichheitsformen über `PolicyReadView.equalityForms` mit demselben Dekorator aus
   [`ARC-061`](../../../spec/architecture.md#arc-061). Es entsteht keine neue Portoperation. Den Vergleich führt die
   Engine.
2. **Mandant und Berechtigung.** Die Sicht gilt für den Mandanten der Auswertung. Die Engine ruft an ihr für Regeln
   allein `equalityForms`, und nur zu Werten, die die Regel ohnehin nennt. Die Regel erhält nur das Ergebnis.
3. **Lesebild.** Gelesen wird in der Transaktion der Auswertung samt ihren eigenen Schreibvorgängen. Passen Wert und
   Gleichheitsformen nicht zum selben Stand des Objekts, ist das `CONFLICT` mit der üblichen Wiederholung. Für einen
   früheren Wert aus einer gespeicherten Position zählt allein dessen eigene Form.
4. **Gesetzte Werte.** Für einen Wert, den die laufende Mutation setzt, gelten die von ihr gebildeten Formen.
5. **Nicht entscheidbar.** Verschiedene Arten von Formen, ein Wert ohne Form und zwei Werte ohne gemeinsamen lesbaren
   Schlüssel ergeben `EVALUATION_ERROR`, nie ungleich.
6. **Ausfall.** Ist der Schlüsselbestand nicht lesbar oder die Frist abgelaufen, endet die Auswertung mit
   `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung. Die Frist ist `POLICY_MAX_DURATION` ab dem Aufruf von `keys`.
7. **Bindung ohne `blf-policy`.** Führt ein registrierter Typ ein stabil pseudonymisiertes Attribut, ist
   `PolicyDataSource` Pflicht, und die Komposition übergibt sie im Dekorator an die Engine. Ohne sie endet der Start mit
   `PORT_NOT_CONFIGURED`.
8. **Durchsetzung.** Der Aufruf von `keys` außerhalb der Pseudonymisierung ist ein Befund der Architekturprüfung.

Die Einzelheiten stehen in
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)
Nr. 1 a) bis f) und
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 7.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A: Lesesicht mit dem Dekorator (gewählt) | Ein Leseweg und ein Filter für vernichtete Schlüssel; keine neue Portoperation; `PDS-CT-06` prüft jeden Persistenzadapter schon | Der Name des Vertrags nennt die Policy; er wird auch ohne `blf-policy` Pflicht, sobald ein stabiles Attribut registriert ist |
| B: neue Operation für Gleichheitsformen am `ObjectStore` | Der Leseweg liegt bei den übrigen Eingaben der Auswertung | Zweite Leseoperation für dieselben Daten mit eigenem Vertragsfall je Adapter; der Filter für vernichtete Schlüssel entsteht ein zweites Mal; die Signatur des Ports wächst |
| C: eigener Port in der Pseudonymisierung | Enger Vertrag nur für diesen Zweck | Neuer Port, neue Umsetzung je Adapter und neue Bindung bei gleichem Inhalt |
| D: Gleichheitsformen mit jedem gelesenen Objekt liefern | Wert und Formen stammen sicher aus demselben Stand | Jeder Leser des Objekts erhält die Formen, auch wo sie nicht hingehören; jede Lesung kostet mehr; vernichtete Schlüssel sind nicht gefiltert |
| E: nichts tun, allein die Form im Objektzustand vergleichen | Kein Aufwand | Nach einem Schlüsselwechsel gelten gleiche Werte als ungleich; das verletzt [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) |

## Konsequenzen

- Positiv: Regeln und Policy beurteilen denselben Datenstand gleich, auch zwischen der Vernichtung eines Schlüssels und
  dem Löschen seiner Formen.
- Positiv: Ein Ausfall der Schlüsselverwaltung führt nie zu einem falschen „ungleich“.
- Negativ: Eine Regel mit einem solchen Vergleich hängt an der Erreichbarkeit der Schlüsselverwaltung, auch beim Anlegen
  einer Relation und in einem Prozessschritt.
- Negativ: Der Vergleich mit einem früheren Wert aus einer gespeicherten Position ist nach einem Schlüsselwechsel in der
  Regel nicht entscheidbar, weil zu früheren Werten keine Gleichheitsformen geführt werden.
- Folgepflicht: Komposition der Engine mit der Quelle im Dekorator; Regel und Beispiel in der Architekturprüfung; Fälle
  der Tabelle unten.

## Fitness Function

Jede Zeile hat eine Mutation, die sie rot macht.

| Tooling | Regel | Rote Mutation | Make-Target |
|---|---|---|---|
| a-check mit Beispiel | Aufruf von oder Verweis auf `keys` außerhalb von `blf-security` und Testkit ist ein Befund ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | Regel entfernen: Das Beispiel in `blf-engine` bleibt ohne Befund | `make architecture-check`, `make architecture-fixtures` |
| Test an der gebauten Komposition, ohne und mit `blf-policy` | Schlüssel vernichtet, Formen noch gespeichert: `eq` ist `EVALUATION_ERROR` | Quelle ohne Dekorator an die Engine übergeben | `make test` |
| Test des Starts | Stabiles Attribut ohne `PolicyDataSource` und ohne `blf-policy`: `PORT_NOT_CONFIGURED`; ohne solches Attribut startet die Komposition | Pflicht nur an `blf-policy` binden | `make test` |
| Engine-Tests, Werte | Gleicher Wert unter zwei Schlüsseln ist gleich; gesetzter Wert zählt mit den Formen der Mutation; `D1` neben `T1` und Wert ohne Form sind `EVALUATION_ERROR` | Nur die Form im Objektzustand vergleichen; gespeicherte Formen für den gesetzten Wert nehmen; „ungleich“ statt Fehler | `make test` |
| Engine-Tests, Sicht | Eine aufzeichnende Quelle sieht allein `equalityForms`, den Mandanten der Auswertung und deren Transaktion, höchstens eine Sicht je Ausführung | `find` an der Sicht rufen; eigene Transaktion öffnen | `make test` |
| Engine-Tests, Lesebild | Versionswechsel zwischen beiden Lesungen ist `CONFLICT`; frühere Position zählt allein mit eigener Form | Prüfung der Zugehörigkeit entfernen | `make test` |
| Engine-Tests, Ausfall | Fehler und Fristablauf von `keys` ergeben `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung, nur wenn die Auswertung den Vergleich erreicht | Fehler als leere Liste behandeln | `make test` |
| Port-Contract-Fixtures | `PDS-CT-06`: fremder Mandant leere Liste; nach dem Ersetzen in derselben Transaktion die neuen Formen | Mandantenbedingung im Adapter entfernen; aus einer eigenen Verbindung lesen | `make contract-test` |
| E2E | `PSEUDO-E2E-011` und `PSEUDO-E2E-014` ([`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates)) | wie oben | E2E-Target nach [`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates) |

Grenze: Die Architekturprüfung kennt den Typ des Empfängers nicht. Ob die Komposition den Dekorator benutzt, belegt
allein der Test an der gebauten Komposition.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Persistenzadapter `PDS-CT-06` nicht bestehen kann (Messgröße: roter Fall in `make contract-test`);
- ein Change Request zu
  [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
  die Gleichheit in Regeln ändert oder die Gleichheit früherer Werte über einen
  Schlüsselwechsel verlangt;
- Regeln in einem E2E-Lauf ohne eingespielten Ausfall mit `PSEUDONYMIZATION_UNAVAILABLE` enden (Messgröße: roter Fall im
  Bericht von `make e2e-report`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
