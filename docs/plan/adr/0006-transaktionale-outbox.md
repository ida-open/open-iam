# ADR-0006: Transaktionale Outbox

**Status:** Proposed

**Datum:** 2026-10-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)

**Schärft:** [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-02.a`](../../../spec/spezifikation.md#lh-fa-02a--objektänderung), [`LH-FA-10.a`](../../../spec/spezifikation.md#lh-fa-10a--transaktionaler-monolith), [`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)

## Kontext

[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt, dass nach einer bestätigten Objektmutation Objektzustand, Outbox-Ereignis und fachlicher Audit-Nachweis nicht auseinanderfallen und Queue-Aufträge nach einem Neustart erneut zustellbar sind; gemessen wird mit erzwungenem Prozessabbruch vor und nach dem Commit. Scheitert eine Mutation, etwa an einer verletzten Kardinalität, entstehen weder Relation noch Outbox-Ereignis ([`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)); verteilte ACID-Transaktionen über mehrere Zielsysteme sind dort Out-of-Scope. Der Embedded-Betrieb setzt keinen verteilten Message Broker voraus, und der Host stellt den Transaktionsadapter bereit ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)). In der Distributed Runtime gilt ACID nur innerhalb der Object-Service-Grenze ([Betriebsmodelle und Datenbesitz](../../../spec/architecture.md#betriebsmodelle-und-datenbesitz)), und das Messagingprodukt ist noch nicht entschieden ([Offene Entscheidungen](../../../spec/lastenheft.md#offene-entscheidungen)); die Konsistenzgrenze muss deshalb an der Datenbanktransaktion der Mutation liegen und nicht am Transport. Ein Ereignis kann mehrfach zugestellt werden und muss dennoch wie eine einmalige Verarbeitung wirken ([`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dbqueue), Boundary).

## Entscheidung

Wir wählen **Objektänderung und Outbox in einer lokalen Transaktion**.

Objekt- und Relationsmutation, fachlicher Audit, Outbox-Eintrag und Recalculation-Aufträge werden in einer lokalen Transaktion des Persistenzadapters committet oder zurückgerollt ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox)). Der Versand erfolgt erst nach dem Commit und mindestens einmal; Empfänger sind über stabile Command-IDs und eindeutige Event-IDs idempotent ([`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)). Eine verteilte Transaktion über Persistenz, Messaging und Zielsysteme gibt es nicht. Die Ausprägung im Embedded-Betrieb (UnitOfWork-Port, persistente Recalculation-Aufträge) regelt [ADR-0010](./0010-transaktionaler-embedded-betrieb.md).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Direkte Veröffentlichung nach dem Commit ohne Outbox (Best-effort) | Kein zusätzlicher Speicher und kein Relay; geringste Zustellverzögerung | Bricht der Prozess zwischen Commit und Veröffentlichung ab, ist die Mutation bestätigt und das Ereignis ohne Spur verloren; genau diesen Fall prüft [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) mit Prozessabbruch nach dem Commit |
| B — Verteilte Transaktion über Datenbank und Broker (2PC) | Mutation und Veröffentlichung sind atomar, ohne Outbox-Speicher und Relay | Beide Ressourcen müssten verteilte Transaktionen unterstützen, obwohl Persistenz- und Messagingprodukt offen sind und der Embedded-Betrieb keinen Broker voraussetzen darf ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); die Verfügbarkeit des Brokers würde zur Bedingung jeder Mutation, und die Architektur sieht ACID nur innerhalb der Object-Service-Grenze vor |
| C — Change Data Capture auf dem Transaktionslog | Kein Veröffentlichungscode in der Anwendung; Ereignisse folgen aus dem festgeschriebenen Zustand | Verlangt ein Persistenzprodukt mit nutzbarem Transaktionslog und einen zusätzlichen CDC-Prozess, beides im Embedded-Betrieb ohne verteilte Infrastruktur nicht vorauszusetzen ([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)); das Ereignis `ObjectChanged` entsteht nicht im Use Case, sondern müsste aus Tabellenänderungen rekonstruiert werden |
| **D — Transactional Outbox mit idempotentem Consumer** | Zustand, Audit, Outbox-Eintrag und Aufträge teilen eine lokale ACID-Transaktion: kein bestätigtes Ereignis ohne Zustand und kein Zustand ohne Ereignis; dasselbe Muster trägt lokale persistente Queue und Broker | Der Versand ist mindestens einmal und darf Duplikate erzeugen, jeder Empfänger muss idempotent sein; Outbox-Tabelle und Relay verlangen Betrieb, etwa für Rückstau, Bereinigung und die Quarantäne dauerhaft fehlgeschlagener Aufträge ([`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)) |

## Konsequenzen

- Positiv: Ein Prozessabbruch nach dem Commit lässt den Outbox-Eintrag zurück, den der Versand nach dem Neustart zustellt; ein Rollback hinterlässt weder Zustand noch Ereignis.
- Positiv: Die Konsistenzaussage hängt nicht am Messagingprodukt: Sie gilt mit lokaler Queue und mit Broker gleichermaßen.
- Negativ: Zustellung mindestens einmal bedeutet Duplikate bei Wiederholung; die Reihenfolge unabhängiger Ereignisse ist nicht zugesagt ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-und-distributed-runtime) lässt unterschiedliche Reihenfolgen ausdrücklich zu). Folgeverarbeitung ist erst nach Commit und Versand sichtbar, nicht synchron.
- Negativ: Die Outbox liegt im selben Datenspeicher wie der Objektzustand; der Persistenzadapter muss den Rollback aller Teile garantieren ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox)), im Embedded-Betrieb über den vom Host bereitgestellten Transaktionsadapter.
- Folgepflicht: Die Crash-Punkte vor Commit, nach Commit vor Zustellung und während der Konsumentenverarbeitung werden als Fault-Injection-Fixtures geführt ([`SPEC-087`](../../../spec/spezifikation.md#spec-087--asynchronität-fehler-und-recovery)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Embedded-Smoke | Crash nach Commit verliert kein Event | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `E2E-005` ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) eine verlorene oder doppelte fachliche Wirkung meldet, oder wenn der Vergleichstest mit einem und zwei Workern ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung-abnahmeziel-noch-zu-beschließen)) nach Vereinbarung der Zielwerte den Outbox-Versand oder die Outbox-Tabelle als Engpass ausweist.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |
| 2026-11-21 | Kontext, Alternativen, Konsequenzen und Re-Evaluierungs-Trigger ausgearbeitet | — |
