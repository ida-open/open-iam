# ADR-0010: Transaktionaler Embedded Betrieb

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [ADR-0006](./0006-transaktionale-outbox.md)

**Schärft:** [`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten), [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten), [`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-022`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-10.a`](../../../spec/spezifikation.md#lh-fa-10a--transaktionaler-monolith), [`SPEC-004`](../../../spec/spezifikation.md#spec-004--recalculation-job), [`SPEC-007`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-021`](../../../spec/spezifikation.md#6-externe-verträge), [`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen), [`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)

## Kontext

[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt für persistente Mutationen der Embedded Runtime atomare Transaktions- und Outbox-Grenzen mit einem vom Host bereitgestellten Transaktionsadapter und erlaubt lokale Worker und persistente Warteschlangen ohne verteilten Message Broker; [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) macht den Embedded-Betrieb zum vollwertigen Betriebsmodell ohne Broker oder Workflow-Server, [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) verlangt die erneute Zustellbarkeit von Queue-Aufträgen nach einem Neustart, und [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) verlangt, dass eine Neuberechnung nach einem Abbruch zwischen Commit und Verarbeitung ohne doppelte fachliche Wirkung wiederaufgenommen wird.

Entscheidungsdruck: Die Referenzprodukte für Persistenz und Messaging legt [ADR-0020](./0020-persistenz-und-messagingprodukt.md) fest, der Embedded-Betrieb darf an keines gebunden sein. Die Atomarität von Zustand, Audit und Outbox entscheidet [ADR-0006](./0006-transaktionale-outbox.md); hier ist zu entscheiden, wie die Embedded Runtime die Transaktionsgrenze bereitstellt und die Recalculation-Aufträge ohne Broker dauerhaft macht.

## Entscheidung

Wir wählen **einen UnitOfWork-Port, dessen Transaktionsadapter der Host bereitstellt, und persistente Recalculation-Aufträge, die im selben Commit erfasst und von lokalen Workern verarbeitet werden**.

Jede persistente Mutation der Embedded Runtime läuft über `UnitOfWork`; der Transaktionsadapter des Hosts garantiert den Rollback aller Teile ([`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), [`LH-FA-10.a`](../../../spec/spezifikation.md#lh-fa-10a--transaktionaler-monolith)). Objekt- und Relationsmutation, Audit, Outbox-Eintrag und Recalculation-Aufträge ([`SPEC-004`](../../../spec/spezifikation.md#spec-004--recalculation-job); interner Command `RecalculateObject.v1`, [`SPEC-021`](../../../spec/spezifikation.md#6-externe-verträge)) werden in einem lokalen Commit festgeschrieben; die Atomarität der Outbox und der Versand nach dem Commit gelten nach [ADR-0006](./0006-transaktionale-outbox.md). Ein lokaler Worker führt einen Auftrag erst nach dem Commit mit derselben Engine aus und nimmt offene Aufträge nach einem Neustart wieder auf; Wiederholungen sind über den Aufgabenschlüssel `(objectId, ruleVersion, causeVersion)` deduplizierbar ([`LH-FA-03.a`](../../../spec/spezifikation.md#lh-fa-03a--recalculation)). Nach `MAX_RECALC_ATTEMPTS` ([`SPEC-007`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) endet die Wiederholung mit `RECALCULATION_ATTEMPTS_EXHAUSTED` ([`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)), und der Auftrag geht in einen Quarantäne-Zustand mit manueller Wiederaufnahme ([`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 1). Verteilte Infrastruktur ist keine Voraussetzung; Persistenz- und Messagingprodukt bleiben hinter den Ports ([`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten), [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Embedded mit Broker oder Workflow-Engine (Kafka, Temporal) für Zustellung und Wiederaufnahme | Dieselbe Zustellmechanik wie in der Distributed Runtime; Wiederholung und Wiederaufnahme leistet das Produkt | Die Kern-Abnahmetests dürfen nicht an fehlendem Kafka oder Temporal scheitern ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), Negative); die Embedded Runtime wäre nicht ohne Broker oder Workflow-Server lauffähig, wie es [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) misst, und der Host trüge dauerhaft zusätzliche Infrastruktur, die ihm global nicht vorgeschrieben ist |
| B — In-Memory-Queue im Host-Prozess, Neuberechnung nach dem Commit ohne persistenten Auftrag | Kein Auftragsspeicher und keine Retry-Persistenz; geringste Verzögerung bis zur Neuberechnung | Bricht der Prozess zwischen Commit und Verarbeitung ab, ist die Mutation bestätigt und der Auftrag verloren; das ist das Boundary-Szenario von [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und widerspricht der Neustart-Zustellbarkeit aus [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| C — Framework-eigener Speicher für Aufträge neben der Datenbank des Hosts | Unabhängig vom Persistenzprodukt des Hosts; das Framework bestimmt Schema und Semantik der Queue selbst | Objektzustand und Auftrag lägen in zwei Datenspeichern, ein gemeinsamer Commit bräuchte eine verteilte Transaktion, die [ADR-0006](./0006-transaktionale-outbox.md) verwirft; [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) legt den Transaktionsadapter in die Verantwortung des Hosts, und zusätzlich entstünde ein zweites Persistenzprodukt neben der noch offenen Entscheidung |
| **D — UnitOfWork-Port mit Host-Transaktionsadapter und Auftrag im selben Commit** | Zustand, Audit, Outbox und Auftrag teilen eine lokale Transaktion des Hosts; nach einem Abbruch nach dem Commit liegt der Auftrag vor und wird wiederaufgenommen; der Host behält Persistenzprodukt und Transaktionsgrenzen, und der Port hält die Produktentscheidung aus der Fachlogik heraus | Die Garantie hängt am Adapter des Hosts: Ein Adapter, der den Rollback aller Teile nicht sichert, bricht die Atomarität, und das Framework kann dies nur durch Tests gegen eine echte Datenbank belegen ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix)); Auftragsrückstau, Wiederholungen und Quarantäne laufen im Datenspeicher des Hosts und gehören zu seinem Betrieb |

## Konsequenzen

- Positiv: Der Embedded-Betrieb ist produktiv nutzbar ohne Kafka, Temporal oder Kubernetes: Ein Abbruch zwischen Commit und Verarbeitung lässt den persistenten Auftrag zurück, der nach dem Neustart abgearbeitet wird.
- Positiv: Der Host bestimmt Persistenzprodukt und Transaktionsgrenzen; die Fachlogik kennt nur den Port ([`SPEC-099`](../../../spec/spezifikation.md#spec-099--primärer-consumer-vertrag): Hostanwendungen kontrollieren die Transaktionsgrenzen).
- Negativ: Ein Host ohne transaktionsfähige Persistenz kann die Embedded Runtime nicht produktiv betreiben, und jeder Transaktionsadapter ist gegen eine echte Testdatenbank auf Rollback aller Teile zu testen.
- Negativ: Wiederholungen sind begrenzt ([`SPEC-007`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); danach bleibt ein Auftrag in Quarantäne, bis ihn jemand manuell wieder aufnimmt, und der Auftragsbestand wächst im Datenspeicher des Hosts mit.
- Folgepflicht: Replay und Idempotenz der lokalen Outbox und des lokalen Workers werden für Embedded zusätzlich als `SEC-07E` geprüft ([`SPEC-053`](../../../spec/spezifikation.md#spec-053--runtime-abdeckungsmatrix)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Embedded-Smoke | Der Monolith startet ohne Kubernetes, Kafka und Temporal; Commit/Crash-Recovery und lokale Port-Aufrufe werden geprüft ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen in der Embedded Runtime keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded` |
| Security-Negativtest | `SEC-07E`: Ein lokaler Outbox-Auftrag, nach einem Crash erneut ausgeführt, hat genau einen fachlichen Effekt ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest | `blf-runtime-embedded` hat keine Pflichtabhängigkeit auf Kafka, Spring oder Kubernetes ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)) | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `make embedded-smoke` einen nach dem Commit verlorenen oder nach der Wiederaufnahme doppelt wirksamen Recalculation-Auftrag meldet, der nicht am Transaktionsadapter, sondern am Zuschnitt des UnitOfWork-Ports liegt, oder wenn die Produktwahl nach [ADR-0020](./0020-persistenz-und-messagingprodukt.md) ein Produkt wählt, dessen Transaktionsadapter Objektzustand, Audit, Outbox und Aufträge nicht in einem lokalen Commit festschreiben kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-11-21 | Kontext, Alternativen, Konsequenzen und Re-Evaluierungs-Trigger ausgearbeitet | — |
| 2026-11-21 | Kontext auf Anforderungsbezug gekürzt, Abgrenzung zu ADR-0006 geklärt (ARC-002 entfällt, es gehört zu ADR-0006), `Schärft` um SPEC-007, SPEC-021, SPEC-119, SPEC-120, ARC-013 und ARC-014 ergänzt | — |
| 2026-11-22 | Offen-Aussage zu Persistenz- und Messagingprodukt durch Verweis auf ADR-0020 ersetzt | — |
