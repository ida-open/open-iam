# ADR-0006: Transaktionale Outbox

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)

**Schärft:** [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-02.a`](../../../spec/specification.md#lh-fa-02a--objektänderung),
[`SPEC-003`](../../../spec/specification.md#spec-003--domain-event),
[`SPEC-020`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-291`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[`SPEC-094`](../../../spec/specification.md#spec-094--outbox-wiederholung-und-konvergenz),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)

## Kontext

[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt, dass nach einer
bestätigten Objektmutation Objektzustand, Outbox-Ereignis und Audit-Nachweis nicht auseinanderfallen und Queue-Aufträge
nach einem Neustart erneut zustellbar sind.
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Negative) lässt bei einer
verletzten Kardinalität weder Relation noch Outbox-Ereignis entstehen und schließt verteilte ACID-Transaktionen über
mehrere Zielsysteme aus;
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Boundary)
verlangt, dass ein mehrfach zugestelltes Ereignis wie eine einmalige Verarbeitung wirkt.

Entscheidungsdruck: Das Framework setzt keinen verteilten Message Broker voraus
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)); ist ein
Messaging-Adapter gebunden, gilt ACID nur innerhalb der Object-Service-Grenze ([Betriebsmodelle und
Datenbesitz](../../../spec/architecture.md#betriebsmodelle-und-datenbesitz)), und welche Produkte die Messaging-Adapter
binden ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)), legt
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 3 fest. Die Konsistenzgrenze muss deshalb an der Datenbanktransaktion der Mutation liegen und nicht am Transport.

## Entscheidung

Wir wählen **Objektänderung und Outbox in einer lokalen Transaktion**.

Objekt- und Relationsmutation, fachlicher Audit ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis))
und Outbox-Eintrag werden in einer lokalen Transaktion des Persistenzadapters committet oder zurückgerollt; ohne
Messaging-Adapter gehören die Recalculation-Aufträge dazu, mit Adapter legt der Calculation-Consumer sie aus den
Ereignissen an ([`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md)). Ereignisse sind Domain
Events ([`SPEC-003`](../../../spec/specification.md#spec-003--domain-event)); das Outbox-Ereignis der Objektänderung ist
`ObjectChanged.v2` ([`SPEC-020`](../../../spec/specification.md#6-externe-verträge)). Jedes Outbox-Ereignis trägt die
Mandantenkennung seines Mandanten als Pflichtfeld `tenantId`
([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)), das Ereignis der Relationsänderung gleichermaßen
(`RelationChanged.v2`, [`SPEC-291`](../../../spec/specification.md#6-externe-verträge)); der Nachrichtenschlüssel bleibt
die Objektkennung.

Ereignisse tragen keine Attributwerte, keine Namen, Begründungen oder Urheber; der Inhalt entsteht einmal mit der Zeile
der Outbox und ändert sich nie
([`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt)). Wer den Zustand braucht,
liest ihn mit seiner Berechtigung.

Der Versand erfolgt erst nach dem Commit und mindestens einmal, mit Messaging-Adapter über den Broker, ohne ihn im
Prozess ([`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter)); Empfänger sind über
stabile Command-IDs und eindeutige Event-IDs idempotent
([`SPEC-094`](../../../spec/specification.md#spec-094--outbox-wiederholung-und-konvergenz)). Eine verteilte Transaktion
über Persistenz, Messaging und Zielsysteme gibt es nicht. Diese ADR entscheidet die Atomaritäts- und Zustellsemantik für
jede Komposition; wer die Transaktionsgrenze bereitstellt (UnitOfWork-Port), legen
[`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox) und
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md) fest, wer die Recalculation-Aufträge dauerhaft macht
(persistente Aufträge), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md); diese ADR begründet
die Outbox-Atomarität.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Direkte Veröffentlichung nach dem Commit ohne Outbox (Best-effort) | Kein zusätzlicher Speicher und kein Relay; geringste Zustellverzögerung | Bricht der Prozess zwischen Commit und Veröffentlichung ab, ist die Mutation bestätigt und das Ereignis ohne Spur verloren; genau diesen Fall prüft [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) mit Prozessabbruch nach dem Commit |
| B — Verteilte Transaktion über Datenbank und Broker (2PC) | Mutation und Veröffentlichung sind atomar, ohne Outbox-Speicher und Relay | Beide Ressourcen müssten verteilte Transaktionen unterstützen, obwohl das Framework keinen Broker voraussetzen darf ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); die Verfügbarkeit des Brokers würde zur Bedingung jeder Mutation, und die Architektur sieht ACID nur innerhalb der Object-Service-Grenze vor |
| C — Change Data Capture auf dem Transaktionslog | Kein Veröffentlichungscode in der Anwendung; Ereignisse folgen aus dem festgeschriebenen Zustand | Verlangt ein Persistenzprodukt mit nutzbarem Transaktionslog und einen zusätzlichen CDC-Prozess, beides ohne verteilte Infrastruktur nicht vorauszusetzen ([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)); das Ereignis `ObjectChanged` entsteht nicht im Use Case, sondern müsste aus Tabellenänderungen rekonstruiert werden |
| **D — Transactional Outbox mit idempotentem Consumer** | Zustand, Audit und Outbox-Eintrag teilen eine lokale ACID-Transaktion, ohne Messaging-Adapter auch die Aufträge (mit Adapter legt der Calculation-Consumer sie aus den Ereignissen an): kein bestätigtes Ereignis ohne Zustand und kein Zustand ohne Ereignis; dasselbe Muster trägt lokale persistente Queue und Broker | Der Versand ist mindestens einmal und darf Duplikate erzeugen, jeder Empfänger muss idempotent sein; Outbox-Tabelle und Relay verlangen Betrieb, etwa für Rückstau, Bereinigung und die Quarantäne dauerhaft fehlgeschlagener Aufträge ([`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)) |

Zum Inhalt der Ereignisse:

| Option | Pro | Contra |
|---|---|---|
| **A — Allein Kennungen und Zustände (gewählt)** | Löschen und Pseudonymisierung brauchen kein Ereignis zu ändern; keine Personendaten im Broker über Kennungen hinaus; optionale Felder bleiben verträglich ergänzbar | Verbraucher lesen nach und sehen den Stand beim Lesen, nicht den beim Ereignis |
| B — Alte und neue Attributwerte im Ereignis | Verbraucher brauchen keinen Rückweg | Personendaten in Outbox und Broker mit eigener Löschpflicht, die zugestellte Nachrichten nicht erreicht; Leserechte würden umgangen |
| C — Verweis auf eine gesondert gehaltene Nutzlast | Werte löschbar, Ereignis klein | Ein weiterer Bestand mit Port, Aufbewahrung und Zugriffsschutz |

## Konsequenzen

- Positiv: Ein Prozessabbruch nach dem Commit lässt den Outbox-Eintrag zurück, den der Versand nach dem Neustart
  zustellt; ein Rollback hinterlässt weder Zustand noch Ereignis.
- Positiv: Die Konsistenzaussage hängt nicht am Messagingprodukt: Sie gilt mit lokaler Queue und mit Broker
  gleichermaßen.
- Negativ: Zustellung mindestens einmal bedeutet Duplikate bei Wiederholung; die Reihenfolge unabhängiger Ereignisse ist
  nicht zugesagt
  ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)
  lässt unterschiedliche Reihenfolgen ausdrücklich zu). Folgeverarbeitung ist erst nach Commit und Versand sichtbar,
  nicht synchron.
- Negativ: Die Outbox liegt im selben Datenspeicher wie der Objektzustand; der Persistenzadapter muss den Rollback aller
  Teile garantieren ([`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox)), ohne
  Messaging-Adapter
  über den Port des Transaktionsadapters.
- Folgepflicht: Die Crash-Punkte vor Commit, nach Commit vor Zustellung und während der Konsumentenverarbeitung werden
  als Fault-Injection-Fixtures geführt
  ([`SPEC-087`](../../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Smoke der Basiskomposition | Crash nach Commit verliert kein Event | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| E2E | `E2E-011`: Nach dem Löschen eines Objekts mit noch nicht zugestelltem Outbox-Ereignis ist das Ereignis unverändert und trägt keine Attributwerte; `REG-E2E-011`: Umschlag und `payload` je Ereignis wie festgelegt, kein Treffer des Payload-Scanners in Outbox und Broker ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-466`](../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis)) | `make e2e-embedded`, `make e2e-distributed` |

Soll wie die Zeilen darüber: `E2E-011` und `REG-E2E-011` haben noch keinen Code, und die beiden E2E-Targets gibt es noch
nicht.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `E2E-005`
([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) eine verlorene oder
doppelte fachliche Wirkung meldet, oder wenn der Vergleichstest mit einem und zwei Workern
([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) gegen die Zielwerte den
Outbox-Versand oder die Outbox-Tabelle als Engpass ausweist.

Zum Inhalt der Ereignisse: erneut prüfen, wenn ein Verbraucher den Stand beim Ereignis braucht und das Nachlesen mit
seiner Berechtigung ihn nicht liefert, oder wenn eine Anforderung Attributwerte im Ereignis verlangt
(Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Recalculation-Aufträge in der Transaktion nur ohne Messaging-Adapter, mit Adapter legt sie der Calculation-Consumer an, [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) genannt; Re-Evaluierungs-Trigger zum Inhalt der Ereignisse | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Option D der Alternativen nennt die Aufträge in der Transaktion nur ohne Messaging-Adapter; Fitness Function zum Inhalt der Ereignisse (`E2E-011`, `REG-E2E-011`) als Soll | Review-Report [`2026-12-02-adr-paket-persistenz.md`](../../reviews/2026-12-02-adr-paket-persistenz.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (persistenz) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
