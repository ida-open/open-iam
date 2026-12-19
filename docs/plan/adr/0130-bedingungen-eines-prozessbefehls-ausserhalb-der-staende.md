# ADR-0130: Bedingungen eines Prozessbefehls außerhalb der Stände

**Status:** Proposed

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils: Nr. 1 b)
(die Kantenmenge enthält auch die vorgemerkten Zugriffe) und die Liste der Ausnahmen in Nr. 5 c). Die übrige
Entscheidung gilt unverändert: Wachsen, Fortpflanzung, Lesen, Ersatzmenge und Einrichtung. Ergänzen reicht nicht, weil
Nr. 1 die Stände und Nr. 5 c) die Prüfungen ohne Stand abschließend und je mit Grund aufzählen; jeder neue Eintrag
ändert eine dieser Listen.

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md).

**Schärft:**
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 f),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 2,
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 3 und Nr. 4,
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 g),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 5 f),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-53`).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

ADR-0125 lässt einen Prozessbefehl die Stände, die er vor der Wirkung prüft, mit ihrer Urhebermenge lesen und nimmt in
Nr. 5 c) Prüfungen aus, die keinen Stand lesen, je mit Grund. Der Abgleich der Bedingungen nach SPEC-401 Nr. 2 gegen
diese Zuordnung fand drei Lesungen, die weder Stand noch genannte Ausnahme sind; ihr Re-Evaluierungs-Trigger („ein
Befehl prüft einen Zustand außerhalb von Nr. 1 und der Ausnahme in Nr. 5 c)“) lag damit schon bei der Annahme vor.
Eine aktive Suche über alle Bedingungen von SPEC-401 Nr. 2 fand eine vierte und ordnet die übrigen zu
(Vollständigkeit unten). Gelesen am Stand der Spezifikation vom 2026-12-19:

1. **Vorgemerkte Zugriffe** (SPEC-424 Nr. 1, Nr. 2 e), Nr. 3): Ein `AccessGrant` in `SCHEDULED` macht das Anlegen der
   Beziehung zu `ASSIGNMENT_ALREADY_EXISTS` und zählt für `max` (`RELATION_INVALID`). Er ist ein Datensatz in
   `open-iam-access`, keine Relation, und deshalb nicht im Träger der Kantenmenge. Er entsteht aus einer genehmigten
   Anfrage (SPEC-425) und endet über `AccessGrantPort.revoke` (eine Person mit `relation.delete`), die Zeitsteuerung
   oder den Lebenszyklus (SPEC-424 Nr. 4).
2. **Verantwortliche des Zielobjekts** (SPEC-424 Nr. 5): Wirksam ist, wer über die `responsibleRelationTypeId` mit dem
   Ziel verbunden ist; die Lesung geht über das Ziel. Gelesen wird sie bei Anfragen auf Zugriffe
   (`TARGET_RESPONSIBLE_MISSING`, Stufe `OWNERS`, SPEC-425) und beim Entscheiden. Ein Prozessbefehl stellt keine
   Anfrage auf einen Zugriff (SPEC-425 Nr. 2: „Anfragen der Verarbeitung auf Zugriffe gibt es nicht“). Im
   `MutationGuard` eines Prozessbefehls liest die Zugriffsschranke allein, ob ein wirksames Angebot die Art als
   `responsibleRelationTypeId` nennt (Position des Angebots), und die Person der Identität der neuen Beziehung
   (SPEC-424 Nr. 5 a)).
3. **Geführte und geschützte Attribute** (SPEC-356 Nr. 7, SPEC-365 Nr. 4): Ob ein Attribut geführt ist, folgt aus der
   Verknüpfung der Identität mit einer Quelle und der wirksamen Quellenkonfiguration; ob es geschützt ist, aus den
   Abbildungen der Ziele und nicht abgeschlossener Aufträge. Beide Prüfungen weisen allein ab
   (`ATTRIBUTE_SOURCE_MANAGED`) bzw. verlangen eine zusätzliche Erlaubnis. Quellenkonfiguration und Abbildung werden
   erst mit der Freigabe durch eine zweite Person wirksam (SPEC-348 Nr. 8: Zeile „Lauf, Quellenkonfiguration, Konto“
   mit SPEC-356 Nr. 4 b) und Zeile „Zielkonfiguration“ mit SPEC-408 Nr. 1 und Nr. 6).
4. **Entscheidung der Policy für geschützte Merkmale** (SPEC-382 Nr. 5 f), SPEC-365 Nr. 4 c)): Ändert ein Prozessbefehl
   ein geschütztes Merkmal, fragt das Framework die Policy mit `explicit` und `process`. Deren Bedingungen lesen
   Attribute von Ressource und Ziel und einen `target.path` (SPEC-384 Nr. 2 d) und f)). Ein `ALLOW` ermöglicht die
   Wirkung; anders als 1 bis 3 weist diese Prüfung nicht nur ab.

Die Bedrohung ist die der ADR-0125 (Grenze `ARC-004` mit `ARC-087`, Fall `SEC-53` zu `THR-046`): Eine Person setzt
einen Zustand, den die Prüfung eines Befehls liest, und die Verarbeitung wirkt für sie, ohne dass ihre Änderung als
auslösend zählt.

## Entscheidung

Wir wählen je Lesung die Option mit dem geringsten Bau, die die Zusage hält:

1. **Vorgemerkte Zugriffe gehören zur Kantenmenge.** Ein vorgemerkter Zugriff der Identität I mit der Art R zählt für
   `max` wie eine Beziehung (SPEC-424 Nr. 3), und `max` gilt je Quelle (SPEC-125 a)). Er gehört deshalb zur Kantenmenge
   (I, R), die ADR-0125 Nr. 5 c) für `max` und Bestehen schon liest. Jeder Schreibweg eines `AccessGrant` (Vormerken,
   Beginn, `revoke`, Ablauf, Lebenszyklus, Rezertifizierung, `TARGET_DELETED`) vereinigt die Urheber seiner Transaktion
   in den Träger dieser Kantenmenge, wie das Anlegen oder Entfernen einer Beziehung auf demselben Weg (ADR-0125 Nr. 3).
   Kein neuer Stand-Typ, keine neue Leseform. Die Ausnahme „weist allein ab“ trägt hier nicht: Wer eine Vormerkung
   entzieht, gibt einen Platz unter `max` frei, und das ist derselbe Weg, den ADR-0125 bei der Kantenmenge zählt.
2. **Verantwortliche des Zielobjekts: keine neue Leseform.** Ein Prozessbefehl liest sie nicht über das Ziel; er liest
   die Position `responsibleRelationTypeId` des Angebots und die Identität der neuen Beziehung samt ihrer Person, und
   beide zählen nach ADR-0125 Nr. 5 c) (Position) bzw. sind Teil der Prüfung auf eigene Vorteile (SPEC-348 Nr. 5). Die
   Lesung über das Ziel bleibt Anfragen von Principals und dem Entscheiden vorbehalten, die keine Verarbeitung sind.
3. **Geführte und geschützte Attribute: Ausnahme** mit dem Grund, den ADR-0125 Nr. 5 c) für den Zustand der Identität
   gibt, gestützt wie die Kataloge. Beide Prüfungen weisen allein ab (`ATTRIBUTE_SOURCE_MANAGED`) bzw. verlangen eine
   Erlaubnis zusätzlich; sie bestimmen weder Wert noch Identität. Ihre Grundlagen ändert kein Prozess (SPEC-348 Nr. 9),
   sondern allein ihr Use Case: Quellenkonfiguration und Abbildung mit der Freigabe durch eine zweite Person
   (SPEC-348 Nr. 8, SPEC-356 Nr. 4 b), SPEC-408 Nr. 1 und Nr. 6), Verknüpfung und Ausnehmen mit der Prüfung gegen die
   getroffene Identität (SPEC-364). Die Verknüpfung setzt eine Person allein; als reine Kataloge-Ausnahme trüge der
   Punkt deshalb nicht, mit „verhindert nur“ und der Prüfung gegen die getroffene Identität schon.
4. **Entscheidung der Policy: die gelesenen Stände zählen.** Fragt ein Prozessbefehl die Policy nach SPEC-382 Nr. 5 f),
   bringen die Urheber seiner Wirkung (ADR-0125 Nr. 5 a)) die Mengen der Positionen von Ressource und Ziel, die eine
   Bedingung des aktiven Modells für die Aktion nennt, und der Kantenmengen jedes `target.path` dieser Regeln mit, aus
   dem neuesten Stand ihrer Träger. Bei einer eigenen Umsetzung des `PolicyPort` (SPEC-382), deren Bedingungen das
   Framework nicht kennt, ist die Menge `unknown`; der Befehl wirkt dann nur, wenn er entzieht (SPEC-402 Nr. 8).
5. **Vollständige Zuordnung der Bedingungen nach SPEC-401 Nr. 2.** Jede Bedingung liest Stände (Menge zählt), ist eine
   Ausnahme mit Grund (ADR-0125 Nr. 5 c) und Nr. 1 und 3 oben) oder gehört zur Prüfung auf eigene Vorteile selbst:
   - verwaltete Typen und Relationen (`MANAGED_TYPE_WRITE_REJECTED`): Deklaration im Code, mit der Initialisierung
     wirksam, weist allein ab; Ausnahme;
   - Mandantentrennung und Zustand des Mandanten: Kennung der Transaktion, weist allein ab; Ausnahme;
   - Zugriffsschranke (SPEC-424 Nr. 2): Felder des Angebots, Art der Identität und bestehender oder vorgemerkter
     Zugriff (nach 1) als Stände, `responsibleRelationTypeId` nach 2;
   - Zuweisungsschranke und Antrag (SPEC-309 Nr. 3, SPEC-310 Nr. 3): wie ADR-0125 Nr. 5 c), die Vorgesetzte als
     Kantenmenge `identity_manager` samt den Positionen ihres Ziels;
   - Abgleichsmerkmal und geführte Attribute (`MutationGuard`): nach 3, die Policy-Frage dazu nach 4;
   - Person und dieselbe Person (SPEC-348 Nr. 5 und Nr. 11), `RightsChangeGuard` und `DerivedEffectGuard` (SPEC-388
     Nr. 1 b), SPEC-404): Sie sind die Prüfung auf eigene Vorteile, keine Bedingung der Wirkung; was sie lesen,
     bestimmt, wer begünstigt ist, nicht, ob die Wirkung möglich ist.

   Kommt eine Bedingung hinzu, wird sie in dieselbe Liste eingeordnet, bevor Code entsteht; passt sie in keine Gruppe,
   ist das der Trigger.

## Verglichene Alternativen

| Punkt | Option | Pro | Contra |
|---|---|---|---|
| 1 | A1 — Ausnahme „weist allein ab“ wie die offene Anfrage | kein Bau | wer eine Vormerkung entzieht, gibt einen Platz unter `max` frei; ADR-0125 zählt denselben Weg bei der Kantenmenge |
| 1 | **B1 — vorgemerkte Zugriffe gehören zur Kantenmenge (I, R), jeder Schreibweg eines `AccessGrant` vereinigt** | gleich behandelt wie Beziehungen; kein neuer Stand-Typ, keine neue Leseform | ein Aufruf von `StandCauseStore.unite` je Schreibweg in `open-iam-access` |
| 1 | C1 — eigener Stand „Vormerkungslage“ je Identität und Art | trennt Datensatz und Relation | neuer Stand-Typ, neuer Träger, gleiche Wirkung wie B1 |
| 1 | D1 — `unknown` bei jeder Prüfung mit vorgemerkten Zugriffen | kein Bau | jeder Prozessbefehl auf eine Angebotsart wirkt nur noch entziehend, weil die Prüfung immer läuft |
| 2 | **A2 — keine neue Leseform; Position des Angebots und Prüfung auf eigene Vorteile** | kein Bau; entspricht dem, was ein Befehl liest | hängt an „keine Anfrage der Verarbeitung auf Zugriffe“ (Trigger) |
| 2 | B2 — eingehende Kantenmenge je Ziel und Art als neuer Stand | deckt auch eine spätere Lesung über das Ziel | neuer Stand-Typ und zweiter Träger je Relation, für eine Lesung, die kein Befehl hat |
| 2 | C2 — Träger jeder gelesenen Quelle | kein neuer Stand-Typ | eine Lesung über das Ziel nennt die Quellen erst nach dem Lesen; ein Anlegen einer neuen Quelle bliebe ungesehen |
| 2 | D2 — `unknown` | kein Bau | trifft Befehle, die nichts über das Ziel lesen |
| 3 | **A3 — Ausnahme „verhindert nur“, gestützt auf die Freigaben und die Prüfung gegen die getroffene Identität** | kein Bau; Gründe stehen in SPEC-348 Nr. 8 und 9 | gilt nur, solange diese Bedingungen bestehen (Trigger) |
| 3 | A3' — Ausnahme allein wie die Kataloge | kurz | trägt die Verknüpfung nicht, die eine Person allein setzt (SPEC-364) |
| 3 | B3 — Quellenkonfiguration und Abbildung als Stände mit Träger | genau | zwei neue Stand-Typen, Träger in zwei IAM-Modulen, für Prüfungen, die nur abweisen |
| 3 | C3 — `unknown` für jedes geführte oder geschützte Attribut | kein Bau | jede Prozessschreibung an einer verknüpften Identität wirkt nur entziehend |
| 4 | **A4 — Mengen der Positionen und Pfade, die das aktive Modell nennt; eigene Umsetzung `unknown`** | genau für das ausgelieferte Modell, fail-closed sonst | eine eigene Umsetzung kann geschützte Merkmale aus Prozessen nur entziehen |
| 4 | B4 — die Policy meldet ihre Lesungen in der Entscheidung | genau auch für eigene Umsetzungen | ändert den Vertrag des `PolicyPort` und jede Umsetzung |
| 4 | C4 — Mengen aller Positionen und Kantenmengen von Ressource und Ziel | ohne Blick ins Modell | zu weit, und Pfade über mehr als eine Kante bleiben ungesehen |
| 4 | D4 — Ausnahme wie das Regelpaket, weil das Modell zwei Personen freigeben | kein Bau | das Modell ist freigegeben, die Daten seiner Bedingungen nicht; ein `ALLOW` ermöglicht die Wirkung |

## Konsequenzen

- Positiv: Jede Bedingung nach SPEC-401 Nr. 2 hat eine Zuordnung; zwei Bauten behandeln sie gleich.
- Positiv: Für 2 und 3 entsteht kein Bau. Für 1 ein Aufruf je Schreibweg eines Zugriffs in `open-iam-access`, für 4
  ein Abschnitt im Autorisierungsschritt der Prozessbefehle.
- Negativ: Mit einer eigenen Umsetzung des `PolicyPort` ändert kein Prozess ein geschütztes Merkmal, außer er entzieht.
  Die Anwenderdokumentation nennt das.
- Grenze: Was eine Activity aus einer Abweisung schließt, sieht die Regel nicht, wie in ADR-0125 für die offene
  Anfrage. Eine Abweisung nach 3 kann den weiteren Weg einer Activity bestimmen.
- Folgepflicht nach Annahme: Spec-Sätze an den Stellen aus `Schärft:`, Fälle in `SEC-53`, danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fall `SEC-53` (h) im Durchstich | Relation R mit `max` 1 je Identität; I hat einen vorgemerkten Zugriff auf T1; U entzieht ihn; ein Prozess legt danach R von I nach T2 an, weil I keinen hat; I gehört zur Person von U: `OWN_ADVANTAGE_REJECTED`. Rot unter „`revoke` vereinigt nicht“ und „Ablauf durch den Worker vereinigt nicht“ (je eine Variante mit vorgemerktem Ende) | `make e2e-embedded` |
| Prüfung der Befehlsmenge | Die Arten von `ProcessCommand` sind die geschlossene Menge nach SPEC-401 Nr. 1; keine stellt eine Anfrage auf einen Zugriff. Rot, sobald ein Handler eine Art mit einer Zugriffsanfrage anmeldet; dann gilt der Trigger | `make test` |
| bestehende Fälle `SEC-43`, `SEC-77` und die Prüfung gegen die getroffene Identität (SPEC-364) | tragen den Grund der Ausnahme nach 3; jeder ist rot, wenn eine Person allein freigibt oder sich selbst verknüpft | `make test` |
| Fall `SEC-53` (i) im Durchstich | U setzt ein Attribut der Ressource, das die Bedingung der Policy für den Prozess liest; der Prozess ändert danach ein geschütztes Merkmal einer Identität von U: `OWN_ADVANTAGE_REJECTED`. Rot unter „Positionen der Bedingung nicht vereinigt“ und „`target.path` ohne Kantenmengen“; mit eigener Umsetzung des `PolicyPort` `CAUSES_MISSING`, rot unter „eigene Umsetzung ohne `unknown`“ | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

SPEC-401 Nr. 2 erhält eine Bedingung, die in keine Gruppe von Nr. 5 passt; die Befehle eines Prozesses (SPEC-401
Nr. 1) erhalten eine Anfrage auf Zugriffe; eine Zeile „Lauf, Quellenkonfiguration, Konto“ oder „Zielkonfiguration“ in
SPEC-348 Nr. 8 entfällt oder lässt eine Person allein freigeben, oder SPEC-348 Nr. 9 lässt einen Prozess
Konfigurationen, Verknüpfungen oder Zugriffsdatensätze ändern; oder der Vertrag des `PolicyPort` erhält eine Angabe der
gelesenen Daten (dann B4 statt `unknown` für eigene Umsetzungen).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed, aus dem Nachreview der Sätze zu ADR-0125 (drei Lesungen außerhalb von Nr. 5 c)) und einer aktiven Suche über SPEC-401 Nr. 2 | slice-558 |
