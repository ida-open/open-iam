# ADR-0036: Kafka als Produkt des Broker-Adapters

**Status:** Proposed

**Datum:** 2026-11-25

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md)

**Schärft:** [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge),
[`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture),
[`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister),
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)

## Kontext

Eine Komposition mit mehreren Services stellt die Ereignisse der Outbox zwischen Services zu; der Kern kennt dafür nur
den Port für Messaging ([`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge),
[`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)).
[ADR-0006](./0006-transaktionale-outbox.md) legt die Konsistenzgrenze an die lokale Datenbanktransaktion und macht sie
vom Transport unabhängig, [ADR-0010](./0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) führt die Aufträge
ohne Messaging-Adapter mit lokalen Workern aus;
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) schließen
aus, dass der Betrieb in einem JVM-Prozess an einen Broker gebunden wird. Die Komposition bildet die Anwendung, nicht
das Framework; das Framework liefert Adapter-Module, die ein Produkt an einen Port binden
([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)).

Entscheidungsdruck: Ohne einen Broker-Adapter im Framework baut jede Anwendung mit mehreren Services ihren Relay
selbst, und die Parität nach
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)
hätte keinen gemeinsamen Gegenstand für die Port-Contract-Fixtures
([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)). Zu entscheiden ist, welches Produkt der
Adapter bindet, ohne dass Kern, IAM-Module oder eine Komposition ohne Messaging-Adapter es kennen.

## Entscheidung

Wir wählen **Apache Kafka als das Produkt, das der einzeln einzubindende Adapter `blf-messaging-kafka` an den
Messaging-Port bindet**
([`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 3); der Port bleibt produktfrei, und eine Komposition ohne Messaging-Adapter braucht ihn nicht.

1. **Ort.** Kafka-Clients stehen ausschließlich in `blf-messaging-kafka`. Kern, IAM-Domänenmodule und
   Application-Schicht importieren sie nicht
   ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln),
   [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)); der Adapter ist
   für keine Komposition Pflicht.
2. **Zustellung.** Der Relay liest die Outbox nach dem Commit und veröffentlicht mindestens einmal; die Empfänger sind
   idempotent ([`SPEC-094`](../../../spec/spezifikation.md#spec-094--outbox-wiederholung-und-konvergenz)).
   Nachrichtenschlüssel ist die Objektkennung, eine Reihenfolgezusage entsteht daraus nicht
   ([`SPEC-020`](../../../spec/spezifikation.md#6-externe-verträge)).
3. **Authentisierung.** Services authentisieren sich am Broker per mTLS oder gleichwertig und sind per ACL beschränkt
   ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister), `THR-008`).
4. **Austausch.** Ein anderer Broker ist ein anderer Adapter hinter demselben Port; er gilt, sobald er die
   Port-Contract-Fixtures ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) besteht. Ein
   Anwender kann ihn nach
   [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) selbst schreiben, mit dem
   öffentlichen Port und den Vertragsfällen des Testkits
   ([`SPEC-299`](../../../spec/spezifikation.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur der Port, kein Broker-Adapter im Framework | Keine Produktbindung und keine Client-Abhängigkeit im Projekt; jede Anwendung wählt ihren Broker | Jede Anwendung mit mehreren Services baut Relay, Schlüsselwahl und Service-Authentisierung neu; für die Parität ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)) gäbe es keinen gemeinsam geprüften Adapter, nur den Port-Vertrag |
| B — Broker-freier Relay auch zwischen mehreren Services: Services lesen die Outbox des Object-Service als Datenbank-Queue | Kein zusätzlicher Broker, dieselbe Mechanik wie ohne Messaging-Adapter | Koppelt Services über die Datenbank des Object-Service und verletzt den alleinigen Writer ([`SPEC-034`](../../../spec/spezifikation.md#spec-034--externe-commands-über-driving-adapter)); Skalierung und Replay des Lesens ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) hingen an einer Tabelle |
| C — RabbitMQ (Streams) oder NATS JetStream statt Kafka | Persistente, wiederabspielbare Logs sind vorhanden (RabbitMQ Streams und Super Streams, JetStream); einfacheres Betriebsmodell für reine Arbeitswarteschlangen und geringerer Ressourcenbedarf | Kein Funktionsmangel, sondern eine Präferenz: Partitionierte Topics mit Consumer-Groups sind das etablierte Modell für horizontal skalierende Worker und den Vergleichstest mit einem und zwei Workern ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)), und Clients und Testwerkzeuge sind für Kafka breiter vorhanden; ein Wechsel bleibt ein Adapterwechsel hinter dem Messaging-Port |
| **D — Kafka im einzeln einzubindenden Adapter `blf-messaging-kafka`** | Dauerhaftes, partitioniertes Log mit Consumer-Groups für horizontale Worker und Replay, mTLS und ACLs; ein gemeinsam geprüfter Adapter für jede Komposition mit mehreren Services | Betriebsaufwand eines Kafka-Clusters in jeder Anwendung, die den Adapter einsetzt; Zustellung mindestens einmal verlangt idempotente Empfänger; das Framework trägt eine Client-Abhängigkeit in einem Modul, das nur einbindet, wer es braucht |

Nicht belegt sind die Aussagen der Alternative C über RabbitMQ und NATS (Streams, Betriebsmodell); kein Lauf und keine
Fundstelle stützt sie.

## Konsequenzen

- Positiv: Port-Contract-Fixtures und Konformitätstest haben für das Messaging einen gemeinsamen Adapter als
  Gegenstand; die Konsistenzaussage aus [ADR-0006](./0006-transaktionale-outbox.md) bleibt vom Produkt unabhängig.
- Positiv: Eine Komposition ohne Messaging-Adapter wird nicht berührt; die Kern-Abnahmetests brauchen weder Kafka noch
  einen Broker ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)).
- Negativ: Eine Anwendung mit mehreren Services betreibt einen Kafka-Cluster, wenn sie den Adapter einsetzt; ein
  anderer Broker ist ein eigener Adapter mit eigenen Fixtures.
- Folgepflicht: Die Lizenzen der Clients werden im Lizenz-Gate geprüft
  ([ADR-0013](./0013-sbom-und-software-supply-chain-security.md)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kern, IAM-Domänenmodule und Application-Schicht importieren keine Kafka-Clients; sie stehen nur in `blf-messaging-kafka` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Port-Contract-Tests | Der Adapter besteht die Fixtures des Messaging-Ports gegen Kafka ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Smoke der Basiskomposition | Der Monolith startet und erholt sich nach Crash ohne Kafka ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen über Kafka keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Port-Contract-Fixture des Messaging-Ports
  ([`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture)) nur mit einem Kafka-spezifischen Mittel
  bestehbar ist, das sich nicht im Adapter kapseln lässt (Messgröße: ein Fixture);
- `E2E-005` bei ordnungsgemäß ausgeführtem Lauf eine verlorene oder doppelte fachliche Wirkung meldet, deren Ursache in
  der Zustellung über Kafka und nicht in einem Empfänger liegt;
- der Vergleichstest mit einem und zwei Workern
  ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) gegen die vereinbarten
  Zielwerte den Outbox-Relay oder die Partitionierung als Engpass ausweist;
- für die Hauptversion der Kafka-Clients keine Sicherheitskorrekturen mehr erscheinen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
