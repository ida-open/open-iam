# ADR-0010: Transaktionaler Betrieb mit lokaler Auftragsverarbeitung

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)

**Schärft:** [`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-022`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-10.a`](../../../spec/specification.md#lh-fa-10a--transaktionaler-monolith),
[`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job),
[`SPEC-007`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-021`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)

## Kontext

[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt für
persistente Mutationen atomare Transaktions- und Outbox-Grenzen, deren Transaktion das Framework
über einen dokumentierten Port bezieht (Transaktionsadapter), und erlaubt lokale Worker und persistente Warteschlangen
ohne verteilten Message Broker;
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) macht den
Betrieb ohne Broker oder Workflow-Server zu einem vollwertigen Betriebsmodell,
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt die erneute Zustellbarkeit
von Queue-Aufträgen nach einem Neustart, und
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) verlangt, dass
eine Neuberechnung nach einem Abbruch zwischen Commit und Verarbeitung ohne doppelte fachliche Wirkung wiederaufgenommen
wird.

Entscheidungsdruck: Die Produktbindung der Persistenz- und Messaging-Adapter legt
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
fest; das Framework darf an keines gebunden sein. Die Atomarität von Zustand, Audit und Outbox entscheidet
[ADR-0006](./0006-transaktionale-outbox.md); hier ist zu entscheiden, wie das Framework ohne gebundenen
Messaging-Adapter die Transaktionsgrenze bereitstellt und die Recalculation-Aufträge dauerhaft macht.

## Entscheidung

Wir wählen **einen UnitOfWork-Port, über den das Framework die Transaktion bezieht (Transaktionsadapter), ohne den die
Initialisierung scheitert, und persistente Recalculation-Aufträge, die im selben Commit erfasst und von lokalen Workern
verarbeitet werden**.

Ist bei der Initialisierung ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)) kein
Transaktionsadapter angebunden, also keine Implementierung des Ports `UnitOfWork`, scheitert sie mit
`TRANSACTION_ADAPTER_NOT_CONFIGURED`, bevor es eine Anfrage annimmt und ohne Zugriff auf die Datenhaltung (fail-closed;
[`LH-FA-10.a`](../../../spec/specification.md#lh-fa-10a--transaktionaler-monolith),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)). Eine
Voreinstellung ohne Transaktion, etwa ein `UnitOfWork` im Speicher, gibt es nicht, auch nicht für Entwicklung und Test.

Jede persistente Mutation läuft über `UnitOfWork`; wer in ihr entscheidet und schreibt, regelt
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md); der Vertrag des Ports verlangt vom Transaktionsadapter den
Rollback aller Teile ([`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[`LH-FA-10.a`](../../../spec/specification.md#lh-fa-10a--transaktionaler-monolith)). Objekt- und Relationsmutation,
Audit, Outbox-Eintrag und Recalculation-Aufträge
([`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job); interner Command `RecalculateObject.v1`,
[`SPEC-021`](../../../spec/specification.md#6-externe-verträge)) werden in einem lokalen Commit festgeschrieben; die
Atomarität der Outbox und der Versand nach dem Commit gelten nach [ADR-0006](./0006-transaktionale-outbox.md). Ein
lokaler Worker führt einen Auftrag erst nach dem Commit mit derselben Engine aus und nimmt offene Aufträge nach einem
Neustart wieder auf; Wiederholungen sind über den Aufgabenschlüssel `(objectId, ruleVersion, causeId, causeVersion)`
deduplizierbar ([`LH-FA-03.a`](../../../spec/specification.md#lh-fa-03a--recalculation)). Nach `MAX_RECALC_ATTEMPTS`
([`SPEC-007`](../../../spec/specification.md#3-defaults-und-konstanten)) endet die Wiederholung mit
`RECALCULATION_ATTEMPTS_EXHAUSTED`
([`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)), und der
Auftrag geht in einen Quarantäne-Zustand mit manueller Wiederaufnahme
([`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr.
1) über einen eigenen Driving Port
([`SPEC-489`](../../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge)). Ist kein Messaging-Adapter
gebunden, legt das Framework die Aufträge im selben Commit an und verarbeitet sie mit lokalen Workern aus einer
persistenten Queue; ist einer gebunden, legt ein Consumer sie aus den Ereignissen an und dedupliziert sie, und was kein
Ereignis mehr bewirken kann, entsteht aus den offenen Urhebern
([ADR-0061](0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)). Verteilte Infrastruktur ist keine Voraussetzung;
Persistenz- und Messagingprodukt bleiben hinter den Ports
([`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Broker oder Workflow-Engine (Messaging-Broker, Temporal) als Pflicht für Zustellung und Wiederaufnahme | Dieselbe Zustellmechanik wie bei verteiltem Betrieb; Wiederholung und Wiederaufnahme leistet das Produkt | Die Kern-Abnahmetests dürfen nicht an fehlendem Messaging-Broker oder Temporal scheitern ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), Negative); das Framework wäre nicht ohne Broker oder Workflow-Server lauffähig, wie es [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) misst, und der Betrieb verlangte dauerhaft zusätzliche Infrastruktur, die global nicht vorgeschrieben ist |
| B — In-Memory-Queue im Prozess der Anwendung, Neuberechnung nach dem Commit ohne persistenten Auftrag | Kein Auftragsspeicher und keine Retry-Persistenz; geringste Verzögerung bis zur Neuberechnung | Bricht der Prozess zwischen Commit und Verarbeitung ab, ist die Mutation bestätigt und der Auftrag verloren; das ist das Boundary-Szenario von [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und widerspricht der Neustart-Zustellbarkeit aus [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| C — Framework-eigener Speicher für Aufträge neben der Datenbank der Anwendung | Unabhängig vom Persistenzprodukt der Anwendung; das Framework bestimmt Schema und Semantik der Queue selbst | Objektzustand und Auftrag lägen in zwei Datenspeichern, ein gemeinsamer Commit bräuchte eine verteilte Transaktion, die [ADR-0006](./0006-transaktionale-outbox.md) verwirft; [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) bezieht die Transaktion über den Port des Transaktionsadapters, und zusätzlich entstünde ein zweites Persistenzprodukt neben dem der Anwendung |
| D — Ohne angebundenen Transaktionsadapter mit einem `UnitOfWork` im Speicher starten (durch [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), Negative, ausgeschlossen, zum Vergleich) | Start ohne Datenbank, etwa für Entwicklung und Test | Mutationen, Audit und Aufträge gingen beim Neustart verloren, ohne dass ein Aufrufer es bemerkt; ein versehentlich so gestarteter Betrieb bestätigte Mutationen ohne Dauerhaftigkeit; Tests gegen den Speicher belegen den Rollback aller Teile nicht |
| **E — UnitOfWork-Port mit Transaktionsadapter und Auftrag im selben Commit, ohne Adapter keine Initialisierung (gewählt)** | Zustand, Audit, Outbox und Auftrag teilen eine lokale Transaktion des Transaktionsadapters; nach einem Abbruch nach dem Commit liegt der Auftrag vor und wird wiederaufgenommen; das Framework legt Persistenzprodukt und Transaktionsgrenzen nicht fest, und der Port hält die Produktentscheidung aus der Fachlogik heraus | Die Garantie hängt am Transaktionsadapter: Ein Adapter, der den Rollback aller Teile nicht sichert, bricht die Atomarität, und das Framework kann dies nur durch Tests gegen eine echte Datenbank belegen ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)); Auftragsrückstau, Wiederholungen und Quarantäne laufen im Datenspeicher hinter dem Transaktionsadapter und gehören zu dessen Betrieb |

## Konsequenzen

- Positiv: Der Betrieb ohne Messaging-Adapter ist produktiv nutzbar ohne Messaging-Broker, Temporal oder Kubernetes: Ein
  Abbruch zwischen Commit und Verarbeitung lässt den persistenten Auftrag zurück, der nach dem Neustart abgearbeitet
  wird.
- Positiv: Das Framework legt Persistenzprodukt und Transaktionsgrenzen nicht fest; die Fachlogik kennt nur den Port
  ([`SPEC-099`](../../../spec/specification.md#spec-099--primärer-consumer-vertrag)).
- Negativ: Ohne angebundenen Transaktionsadapter scheitert in jedem Betrieb die Initialisierung
  (`TRANSACTION_ADAPTER_NOT_CONFIGURED`); jede Installation, auch eine Test- oder Entwicklungsumgebung, braucht eine
  transaktionsfähige Persistenz hinter dem Port, und jeder Transaktionsadapter wird gegen eine echte Testdatenbank auf
  Rollback aller Teile getestet.
- Negativ: Wiederholungen sind begrenzt ([`SPEC-007`](../../../spec/specification.md#3-defaults-und-konstanten)); danach
  bleibt ein Auftrag in Quarantäne, bis ihn jemand manuell wieder aufnimmt, und der Auftragsbestand wächst im
  Datenspeicher hinter dem Transaktionsadapter mit.
- Folgepflicht: Replay und Idempotenz der lokalen Outbox und des lokalen Workers werden ohne Messaging-Adapter
  zusätzlich als
  `SEC-07E` geprüft ([`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Smoke der Basiskomposition | Das Framework startet ohne Kubernetes, Messaging-Broker und Temporal; Commit/Crash-Recovery und lokale Port-Aufrufe werden geprüft ([`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen in der Basiskomposition keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded` |
| E2E | `E2E-017`: Die Initialisierung ohne angebundenen Transaktionsadapter wird mit `TRANSACTION_ADAPTER_NOT_CONFIGURED` abgewiesen, bevor eine Anfrage angenommen wird; die Datenhaltung bleibt unverändert ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtest | `SEC-07E`: Ein lokaler Outbox-Auftrag, nach einem Crash erneut ausgeführt, hat genau einen fachlichen Effekt ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest | Kein Framework-Modul, das den Betrieb ohne Broker und Workflow-Server braucht (Kern, Ports, Persistenzadapter), hat eine Pflichtabhängigkeit auf Kafka, NATS, Spring, Micronaut oder Kubernetes ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn der Smoke der Basiskomposition (`make embedded-smoke`) einen nach dem Commit verlorenen oder nach
der Wiederaufnahme doppelt
wirksamen Recalculation-Auftrag meldet, der nicht am Transaktionsadapter, sondern am Zuschnitt des UnitOfWork-Ports
liegt, oder wenn der Transaktionsadapter eines Produkts Objektzustand, Audit, Outbox und Aufträge nicht in einem lokalen
Commit festschreiben kann (Messgröße: ein Port-Contract-Fixture,
[`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture), besteht nicht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
