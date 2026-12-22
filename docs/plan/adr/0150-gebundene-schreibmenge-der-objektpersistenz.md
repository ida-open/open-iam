# ADR-0150: Gebundene Schreibmenge der Objektpersistenz

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** Codex (Architect)

**Baut auf:** [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
[ADR-0135](0135-positionsnachweis-je-objektversion.md),
[ADR-0143](0143-wertgebundene-herkunft-der-standwahl.md).

**Bezug:** [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).

**Schärft:** [SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 und
Nr. 4 g) (2), Nr. 9 (`PERS-CT-29`),
[SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 k),
[SPEC-004](../../../spec/specification.md#spec-004--recalculation-job) j)/l),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 9 a),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 c) (2) und g),
[SPEC-403](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) Nr. 4,
[SPEC-253](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 10 c).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Die geltende Festlegung verlangt die Herkunft jeder fachlich genannten Position, einschließlich gleichwertig
benannter und entfernter Eigenschaften. Der Objektpersistenzport verlangt einen vollständigen `StandCauses`-Eintrag
je geschriebener Position und die Prüfung vor jedem Datenhaltungszugriff (SPEC-441 Nr. 4 g) (2)). Die Portdarstellung
führt beim `update` eine vollständige Objektversion und die Zuordnung `causes`. `ObjectInstance` enthält die
Eigenschaften des Nachzustands. `ObjectWriteChange.Update` führt die ursprünglich benannten Eigenschaften,
einschließlich
`null`. Der derzeitige Objektpersistenzport repräsentiert diese Schreibmenge nicht unabhängig von der
Ursachenzuordnung. Auch die gespeicherte Menge der fachlich geänderten Positionen einer Version nach SPEC-441 Nr. 4 f)
(3) besitzt einen eigenen fachlichen Umfang.

Die Lesung des `EngineObjectWriter`, der beiden PostgreSQL-Objektspeicher und des Memory-Objektspeichers bestätigt
am Stand der Entwicklung diese Vertragsgrenze. Die Eingabedarstellung muss die vollständige Schreibmenge aus dem
regulären geprüften Aufruf bis zum Adapter tragen. Damit wird ihre Relation zu den erforderlichen Urhebern unmittelbar
an der öffentlichen Adaptergrenze prüfbar. Die fachliche Festlegung ist bereits bestimmt.

Die gemeinsame R2-Fassung hat die unabhängige
[Nachschau](../../reviews/2026-12-21-slice-061-adr-0150-spec-plan-nachschau.md) bestanden. Der Operator hat
sie im Zuge der ausdrücklichen Freigabe der nachgeprüften Wellenentscheidungen am 2026-12-22 angenommen.

## Entscheidung

1. `ObjectStore.update` nimmt zusätzlich `writtenProperties: Map<attributeId, ObjectValue?>` als Pflichtangabe. Der
   tatsächliche gültige Schreibvorgang liefert die benannten Attributkennungen und für jede davon den zu speichernden
   Wert oder `null`. Die Schlüssel von `causes` sind genau die Schlüssel von `writtenProperties`. Bei `insert` sind
   sie genau `$id` und die Eigenschaften der übergebenen vollständigen Version. Die Schlüsselmenge wird vor dem
   Datenhaltungszugriff auf fehlende oder zusätzliche Einträge geprüft. An jeder benannten Position stimmt der
   vollständige erwartete Nachzustand mit der angegebenen zu speichernden Eigenschaft überein. Eine Abweichung ist
   der bestehende Programmfehler nach SPEC-446 Nr. 3 h), einschließlich der dortigen Transaktionsfolgen. Für beide
   Wertvergleiche dieser Entscheidung gelten die vorgelagerte Form-/Wertgültigkeit und dieselbe Wertsemantik nach
   SPEC-001, SPEC-254 sowie SPEC-235/236 für Speicherformen pseudonymisierter Werte. Zulässige numerisch gleiche
   Dezimalwerte in geordneten Listen sind je Element gleich; fehlender Wert, leere Liste und `UndeterminedValue`
   behalten ihre verschiedenen Bedeutungen.
2. Das vollständige `ObjectInstance` bleibt die erwartete neue Version. Bei passender erwarteter Version formt der
   Adapter den tatsächlichen Nachzustand aus dem gespeicherten Vorzustand und den angegebenen Eigenschaften nach der
   geltenden Wertsemantik. Der so bestimmte Nachzustand stimmt mit der übergebenen vollständigen Version in ihren
   Eigenschaften überein. Ein Widerspruch beendet die Operation vor dem Schreiben als Programmfehler. Der fachliche
   Bestand, seine Historie und die Fortschreibung der Urhebermengen entstehen in ihrer bestehenden gemeinsamen
   Transaktion. Fehlendes Objekt, Versionskonflikt, Geltungsraum, Gleichheitsformen, fachliche Prüfungen und übrige
   Adapterverträge folgen ihren geltenden Festlegungen.
3. Der reguläre `ObjectWriter` bildet die Schreibmenge und ihre Ursachen aus den tatsächlich genannten Eigenschaften
   des gültig geprüften Schreibvorgangs und dem wirksamen `WriteContext`. Beim Rückschreiben und Bestätigen berechneter
   Ergebnisse trägt jedes nach dem Vorrang zurückgeschriebene oder bestätigte Ergebnisattribut seine eigene Menge aus
   den Auftragsurhebern und den Eingangsständen seines Ausdrucks nach SPEC-402 Nr. 7 c) (2), einschließlich der
   genannten Zweige und Kantenmengen. Der jeweils geschuldete Attributumfang beim Setzen von `UndeterminedValue` und
   Beenden eines Vermerks nach SPEC-386 Nr. 9 a) erhält dieselbe verbindliche Zuordnung. Ohne neue Version und bei
   erfolgreichem `NO_EFFECT` vereinigt der Schreiber den geschuldeten Umfang über `StandCauseStore.unite`.
   Bei `COMPLETED` und bei der Wiederholung nach `POLICY_LIMIT_EXCEEDED` mit der geschuldeten Vermerkwirkung bindet
   der jeweils geltende Compare-and-Set auf die `leaseVersion` den geschuldeten Auftragszustand und alle Wirkungen an
   denselben Commit. Verlust der Lease oder Fehlschlagen des Compare-and-Set rollen diese Wirkungen zurück, reine
   `POLICY_UNAVAILABLE`-Wiederholung und ausgelassene Ergebnisse haben ihre geltenden wirkungslosen Ausgänge. Der
   bestehende Auftrag- und Vermerkvertrag für das autorisierte Verwerfen nach SPEC-004 l) und das Bestätigen nach
   SPEC-403 Nr. 4 bindet die konkret geschuldeten Attribute und ihre geltenden Ursachen an dieselbe jeweilige
   Transaktion einschließlich Zustand, Vermerk und Audit. Die bereits bestehenden fachlichen Regeln über das Ende
   eines Vermerks und überholte Werte gelten fort.
4. Der direkte Konto-Schreiber des Provisioning-Moduls bildet die Schreibmenge aus den tatsächlich zur Anlage bzw.
   Nachführung verlangten Eigenschaften nach SPEC-253 Nr. 10 c), einschließlich gleicher und zu entfernender
   optionaler Felder, und den Urhebern des verifizierten Auftrags nach SPEC-402 Nr. 2 (`PROVISIONING`) und Nr. 7.
   Die Urheberfortschreibung gehört zur selben `VERIFIED`-Transaktion, auch wenn sie keine neue Objektversion
   erzeugt. Eine reine Zielverifikation ohne nach dieser Nummer geschuldete Kontoschreibung benennt keine Position.
   Die Führerschaft des Paars, ungenannte Erweiterungsattribute, die vorhandene Schutzprüfung und die
   Versionssemantik der Kontofortschreibung bleiben gültig.
5. Der Beleg `changedAttributeIds` und die Feldbelege der Versionsherkunft folgen vollständig SPEC-441 Nr. 4 f) und
   SPEC-401 Nr. 4. Ihre tatsächliche Versionspositionsmenge bestimmt sich nach der wirksamen Mutation. Alle fachlichen
   Voraussetzungen, Schutz- und Integritätsprüfungen, Audit-/Outbox-Folgen, Mandantengrenze, Wiederholungs- und
   Abnahmepflichten gelten fort.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| Bisherige Portform | Vollständige erwartete Version als Eingabe, etablierter Speicherablauf. | Die Vollständigkeit der Ursachenzuordnung lässt sich am Eingang aus unabhängigen Angaben zur benannten Schreibmenge noch nicht feststellen. |
| Nur die tatsächlichen benannten Eigenschaften als Eingabe der Aktualisierung | Die Wertmutation und ihre vollständige Urheberzuordnung sind explizit verbunden. | Der bisherige vollständige Versionsübergabevertrag müsste ersetzt werden, einschließlich weiterer Adapter- und Aufrufersemantik der erwarteten Version. |
| **Vollständige erwartete Version mit verpflichtender Schreibmenge und vollständiger Urheberzuordnung** | Frühzeitige Prüfung der benannten Eigenschaften und zugehörigen Urheber, verbindlicher Nachzustandsabgleich unter der bestehenden Versionsprüfung, bestehende vollständige Versions-/Historienrepräsentation. | Betroffene Adapter und Aufrufer benötigen die zusätzliche verpflichtende Eingabe und den Nachzustandsabgleich; der öffentliche Vertrag ist fortzuschreiben. |

## Konsequenzen

- Der gemeinsame öffentliche Objektpersistenzvertrag und sämtliche tatsächlichen Schreiber erhalten die neue
  obligatorische Bindung. Sie nutzen die tatsächliche fachliche Eingabe für die benannte Menge und die geltende
  Ursachenzuordnung. Die Dokumentation und der Signaturstand der Ports werden nachgezogen.
- Die Entwicklung ist gemäß dem Repository-Stand vor dem ersten freigegebenen Release. Diese Entscheidung legt die
  öffentliche Form für die Entwicklung fest. Die Kompatibilität zum jeweiligen veröffentlichten Vorgänger wird im
  Release nach SPEC-079 geprüft. Bei einem dort festgestellten Bruch gelten die vorgeschriebene Versionsanhebung,
  Migrationsnotiz und gemeinsam signierte Versionsentscheidung nach
  [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)/21.
- Die reguläre Abnahme prüft den vollständigen Vertrag in beiden tatsächlich gebundenen Adapterimplementierungen und
  den tatsächlichen Produktwegen. PERS-CT-29 und seine übrigen Basis- und ergänzenden Teile gelten in demselben
  Vertragsbestand. Die bereits bestehenden Versionsherkunftsnachweise bleiben verpflichtend.

## Fitness Function

| Prüfung | Beobachtung | Make-Target |
|---|---|---|
| Vollständiger öffentlicher Speichervertrag | Tatsächlich ausgeführte PERS-CT-29-Teilfälle in Memory und PostgreSQL halten die gültige Schreibmengen-/Ursachenrelation und die bestehenden Versionen, Historien und Geltungsräume. Die Wertfälle unterscheiden fehlende Eigenschaft, leere Liste und `UndeterminedValue`, prüfen zwei zulässige numerisch gleiche Dezimallisten-Kodierungen in beiden Vergleichen sowie zulässige Entfernung und vorhandene Nachbarpositionen. Die öffentliche Eingabegültigkeit besitzt neutrale Vertragsfälle mit beobachteten vorgeschriebenen Fehlerausgängen einschließlich fehlender und zusätzlicher Zuordnungen; Versionskonflikt und Geltungsraum behalten die geschützten Standmengen. | `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Tatsächliche Objekt- und Recalculation-Schreibwege | Reguläre Fachfälle beobachten die vollständige Herkunft im gespeicherten Wert-/Versionsstand bei Gleichwertschreibung, erfolgreichem `NO_EFFECT`, neuer Version und bestätigtem Ergebnis. Eine Berechnung mit verschiedenen Ausgaben und getrennten Eingangsständen, einschließlich genannter Zweige und Kantenmengen, weist die je Attribut tatsächliche Herkunft bei neuer Version und Bestätigung nach. Die Fälle beobachten je geltendem Zustandsausgang die geschuldete Attribut-/Vermerk-/Auditwirkung und ihren Auftragszustand, auch bei Wiederholung nach `POLICY_LIMIT_EXCEEDED`, unveränderter Wiederholung nach `POLICY_UNAVAILABLE` und beim Beenden eines Vermerks. Verwerfen und Bestätigen nutzen ihre bereits zugeordneten produktiven Träger. | `make test`, `make integration-test` |
| Tatsächlicher Konto-Schreibweg | Reguläre verifizierte Anlage, Nachführung, Entfernen eines optionalen Felds und verlangte Gleichwertfortschreibung prüfen das vollständige Auftrag-CauseSet, die benannten gespeicherten Positionen, erhaltene Nachbarposition und unveränderte Objektversion im Gleichwertfall. Der reguläre Verifikations-/Versionsvertrag und die Führerschaft des Paars werden beobachtet (SEC-103 h)). | `make test`, `make integration-test` |
| Versionsherkunft und Komposition | Die vorhandenen vollständigen Feldbeleg-, Versions-, Policy- und Abschlussdurchstichprüfungen sowie die allgemeinen Abnahmebelege gelten einschließlich der PostgreSQL-Pfade. | `make gates`, `make integration-test`, `make e2e-embedded`, `make keycloak-e2e-embedded` |

## Re-Evaluierungs-Trigger

Eine Änderung der öffentlichen Objekt-Schreibrepräsentation, der fachlichen Benennung von Eigenschaften oder des
Vertrags zur Persistenz neuer Versionen und ihrer Herkunft erfordert den erneuten Abgleich von Schreibmenge,
Urheberzuordnung, tatsächlichem Nachzustand und Versionspositionsbeleg. Bei einem neuen Adapter gelten die vollständigen
Port-Contract-Fixtures für seinen real gebundenen Speicher.
