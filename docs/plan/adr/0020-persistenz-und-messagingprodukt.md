# ADR-0020: Testinstanzen der Referenzanwendung

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0021](0021-workflow-engine.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md)

**Schärft:** [`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix),
[`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)

## Kontext

Die Referenzanwendung ist Nachweisträger: Sie trägt die Abnahmetests und Messungen
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) und gehört nicht zum
Framework. Ihre Basiskomposition braucht eine Datenbank für Objektzustand und Outbox, ihre weitere Komposition
zusätzlich einen Broker für die Zustellung zwischen Services
([`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[`SPEC-094`](../../../spec/specification.md#spec-094--outbox-wiederholung-und-konvergenz)), und die E2E-Läufe
([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)) brauchen eine
reproduzierbare Testumgebung mit echten Produkten.
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) schließen
aus, dass der Betrieb in einem JVM-Prozess an einen Broker gebunden wird.

Welches Produkt ein Adapter des Frameworks bindet, legt die Spezifikation fest
([`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)):
PostgreSQL für den Persistenzadapter `blf-persistence-postgresql`
([ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)), Kafka für den Messaging-Adapter
`blf-messaging-kafka`, neben dem das Framework einen Adapter für NATS liefert
([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)), Temporal für `blf-process-temporal`
([ADR-0021](0021-workflow-engine.md)). Der Identity Provider der Referenzanwendung und seine Testinstanz sind nicht
Gegenstand dieser Entscheidung. Die Referenzanwendung setzt diese Adapter ein; zu entscheiden ist, wie ihre
Testinstanzen laufen: in welcher Form, mit welchen Pins und in welcher Hauptversion.

Entscheidungsdruck: Ohne festgelegte Testinstanzen bleiben Port-Contract-Fixtures, Konformitätstest und
kompositionsübergreifende E2E
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen))
ohne reproduzierbaren Gegenstand, und ein Lauf gegen ein anderes Image als das gepinnte belegte nichts über das Release.

## Entscheidung

Wir wählen **je ein per Digest gepinntes Container-Image von PostgreSQL und Kafka als Testinstanzen der
Referenzanwendung und ihrer Kompositionen, mit je Produkt genau einer Hauptversion**
([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 2 und 3,
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 2 und 3); die Produkte der Adapter legt die Spezifikation fest, eine Komposition einer Anwendung bleibt
produktfrei.

1. **Persistenz.** Die Testdatenbank der Referenzanwendung ist PostgreSQL hinter dem Persistenzadapter
   `blf-persistence-postgresql` ([ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)); Objektzustand,
   Audit und Outbox liegen in einer lokalen Transaktion ([ADR-0006](./0006-transaktionale-outbox.md)), ohne
   Messaging-Adapter auch die Aufträge, mit Adapter legt der Calculation-Consumer sie aus den Ereignissen an. Die
   Ablage außerhalb der Datenhaltung
   ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)) läuft in beiden
   Kompositionen in einer eigenen PostgreSQL-Instanz mit eigenem Volume
   ([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 9).
2. **Messaging.** Der Broker der weiteren Komposition der Referenzanwendung ist Kafka hinter dem Adapter
   `blf-messaging-kafka` ([`SPEC-430`](../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka));
   Zustellung, Schlüssel und Service-Authentisierung sind nicht Gegenstand dieser Entscheidung. In Läufen, die
   Release-Gate sind, besteht er aus drei Brokern ohne erklärte Abweichung
   ([ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md)). NATS bindet die Referenzanwendung nicht ein
   ([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 10).
3. **Basiskomposition.** Die Basiskomposition der Referenzanwendung läuft mit persistenter lokaler Queue und lokalem
   Worker, ohne Broker ([`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
   [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten)).
4. **Testinstanzen.** Beide Produkte laufen in den Tests als Container, per Digest gepinnt; weicht der aufgelöste
   Digest vom gepinnten ab, bricht der Lauf ab
   ([`SPEC-187` Nr. 3](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung),
   [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3).
   Unterstützt ist je Produkt die jüngste Hauptversion, für die der Hersteller Sicherheitskorrekturen bereitstellt; ein
   Wechsel von Hauptversion oder Digest ist eine reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Keine festgelegten Testinstanzen: Datenbank und Broker der Referenzanwendung je Lauf frei | Keine Produktbindung der Läufe; die Referenzanwendung folgt der Plattform des Laufs | Konformitätstest und kompositionsübergreifende E2E hätten keinen reproduzierbaren Gegenstand ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)); die weitere Komposition bräuchte eigene Fixtures, und ein Paritätsnachweis ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)) wäre nicht erbringbar |
| B — Die Produkte der Adapter als Testinstanzen mit Tag statt Digest | Geringerer Pflegeaufwand; neue Patch-Stände ohne Änderung der Harness-Konfiguration | Ein Tag zeigt zu verschiedenen Zeitpunkten auf verschiedene Images; ein Lauf wäre nicht reproduzierbar, und ein Tag allein ist nach [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3 unzulässig |
| **C — PostgreSQL und Kafka als Container per Digest, je Produkt eine Hauptversion** | Reproduzierbare Läufe durch Digest-Pins; die Testinstanzen sind die Produkte der Adapter ([ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md), [`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)), die Referenzanwendung prüft also, was das Framework liefert | Betriebsaufwand beider Produkte in den Läufen; jeder Wechsel von Hauptversion oder Digest ist eine reviewte Änderung mit eigenen E2E-Läufen |

## Konsequenzen

- Positiv: Konformitätstest, Port-Contract-Fixtures und die kompositionsübergreifende E2E laufen gegen reproduzierbare
  Produkte; die Konsistenzaussage aus [ADR-0006](./0006-transaktionale-outbox.md) bleibt vom Produkt unabhängig.
- Positiv: Der Betrieb in einem JVM-Prozess wird nicht berührt; die Kern-Abnahmetests brauchen keinen Broker
  ([`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)).
- Negativ: Die weitere Komposition der Referenzanwendung verlangt zwei betriebene Produkte, und ihre Läufe gehören zu
  jedem Release.
- Negativ: Ein anderes Produkt als Testinstanz prüfte einen anderen Adapter; wer es nachweisen will, schreibt den
  Adapter mit dem Testkit und lässt ihn eigene Läufe bestehen
  ([ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)).
- Folgepflicht: Je Produkt genau eine Hauptversion, Image per Digest in der Harness-Konfiguration ([`SPEC-187`
  Nr. 3](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung)); die Lizenzen der Treiber
  und Clients werden im Lizenz-Gate geprüft
  ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)). Das gilt
  auch für den Temporal-Server ([ADR-0021](./0021-workflow-engine.md)), den die weitere Komposition der
  Referenzanwendung als Testinstanz einsetzt.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Läufe der Referenzanwendung | Weicht der aufgelöste Digest einer Testinstanz vom gepinnten ab, bricht der Lauf mit Exit 2 ab ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3) | `make e2e-embedded`, `make e2e-distributed` |
| Smoke der Basiskomposition | Der Monolith der Referenzanwendung startet und erholt sich nach Crash ohne Broker ([`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit und Wiederanlauf erzeugen mit PostgreSQL als Testdatenbank keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `E2E-005` bei ordnungsgemäß ausgeführtem Lauf eine verlorene oder doppelte fachliche Wirkung meldet, deren Ursache an
  einer Testinstanz und nicht an einem Empfänger liegt;
- der Vergleichstest mit einem und zwei Workern
  ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) gegen die vereinbarten
  Zielwerte die Datenbank als Engpass ausweist;
- für die gepinnte Hauptversion eines der beiden Produkte der Testinstanzen keine Sicherheitskorrekturen mehr
  erscheinen;
- der Adapter einer Testinstanz ein anderes Produkt bindet
  ([ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md),
  [`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)):
  dann folgt die Testinstanz dem Adapter.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Aufträge in der lokalen Transaktion nur ohne Messaging-Adapter, mit Adapter legt sie der Calculation-Consumer an | Review-Report [`2026-12-02-adr-paket-persistenz.md`](../../reviews/2026-12-02-adr-paket-persistenz.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (persistenz) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
