# ADR-0007: Deploymentunabhängiges Framework

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität),
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0021](0021-workflow-engine.md), [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-022`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-09.a`](../../../spec/specification.md#lh-fa-09a--framework-als-eingebundene-bibliothek),
[`LH-FA-11.a`](../../../spec/specification.md#lh-fa-11a--betriebsmodell-konformität),
[`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture),
[`SPEC-031`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-033`](../../../spec/specification.md#spec-033--lokaler-driving-port),
[`SPEC-034`](../../../spec/specification.md#spec-034--externe-commands-über-driving-adapter),
[`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-122`](../../../spec/specification.md#spec-122--logische-komponenten),
[`SPEC-175`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten)

## Kontext

[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
verlangt einen Framework-Kern, der weder ein Kubernetes-Cluster noch einen Netzwerkdienst voraussetzt;
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) machen den
Betrieb im modularen Monolithen zu einem produktiv nutzbaren Betriebsmodell statt zu einem Demo- oder Testmodus, und
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) nennt Kubernetes zusätzlich
als Zielplattform des wahlweise verteilten Betriebs. Dieselben Typmodule, abgeleiteten Snapshots und Regelpakete müssen
in jeder Komposition ohne fachliche Anpassung laufen und nach Abschluss aller Aufträge dieselben kanonischen Ergebnisse
liefern ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität)). Die Komposition, also die
Verdrahtung von Kern, Ports und Adaptern zu einer lauffähigen Anwendung, bildet die Anwendung selbst; das Framework
liefert die Bausteine und beschreibt die Komposition in der Anwenderdokumentation
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[Glossar](../../../spec/lastenheft.md#6-glossar)). Jedes Release prüft neben der Basiskomposition die weitere
Komposition des Nachweises; Parität und End-to-End-Tests sind Release-Gate ([Zweck und
Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich)). Zulässig sind dagegen Unterschiede bei
Zustellung, Latenz und Transaktionsgrenzen: Ohne Messaging-Adapter committet das Framework lokal atomar, mit
Messaging-Adapter und mehreren Services gilt ACID nur innerhalb der Object-Service-Grenze ([Betriebsmodelle und
Datenbesitz](../../../spec/architecture.md#betriebsmodelle-und-datenbesitz)). Weil die Kompositionen denselben
Engine-Kern verwenden müssen ([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)),
dürfen sich die Kompositionen nur in Adaptern und Bootstrap unterscheiden, nicht in der Fachsemantik. Die Dauer des
Testzeitfensters für asynchrone Verarbeitung legt [`SPEC-175`](../../../spec/specification.md#3-defaults-und-konstanten)
fest.

## Entscheidung

Wir wählen **eine gemeinsame Engine, deren Verhalten an den gebundenen Adaptern hängt; die Anwendung bildet die
Komposition, das Framework liefert die Bausteine**.

Das Framework liefert Kern, IAM-Module, Ports und Adapter-Module, aber keine Komposition: Es gibt kein Framework-Modul,
das Kern,
Ports und Adapter zu einer lauffähigen Anwendung verdrahtet.

Jede Komposition bindet dieselbe fachliche Engine und dieselben Port-Contracts; keine implementiert Geschäftsregeln
([Schichten und Constraints](../../../spec/architecture.md#2-schichten-und-constraints)). Alle verwenden dieselbe
Engine-Version ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)). Sie unterscheiden
sich im Driving Adapter (lokale JVM-API nach
[`SPEC-033`](../../../spec/specification.md#spec-033--lokaler-driving-port), versionierte Commands nach
[`SPEC-034`](../../../spec/specification.md#spec-034--externe-commands-über-driving-adapter)), in den Driven Adaptern
und im Bootstrap. In jeder Komposition wird die Initialisierung ausdrücklich aufgerufen, selbst oder durch eine
Integration ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)); kein Adapter und keine Integration
ist bevorzugt ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)). Ist kein Messaging-Adapter gebunden, legt das
Framework die Neuberechnungsaufträge im selben Commit an und verarbeitet sie mit lokalen Workern aus einer persistenten
Queue; ist ein Messaging-Adapter gebunden, legt ein Consumer sie aus den Ereignissen an und dedupliziert sie. Ohne
Prozess-Adapter führt das Framework Prozesse mit der eigenen Auftragsverarbeitung aus; mit Prozess-Adapter weckt die
Engine, das Framework führt jeden Schritt ([ADR-0021](0021-workflow-engine.md) Nr. 2). Kubernetes ist die
Deployment-Variante des verteilten Betriebs mit mehreren Services und für das Framework nicht erforderlich
([`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten)). Die fachliche
Gleichheit der Kompositionen wird mit denselben Fixtures nachgewiesen
([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture)); eine Abweichung blockiert die
Veröffentlichung des betroffenen Releases
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen), Negative). Jedes Release
enthält die Läufe der Basiskomposition und der weiteren Komposition des Nachweises; ein fehlender, nicht ausgeführter
oder fehlgeschlagener Lauf blockiert es. Die Aufteilung der logischen Komponenten auf Services ist bei verteiltem
Betrieb Sache des Betriebs ([`SPEC-122`](../../../spec/specification.md#spec-122--logische-komponenten)). Transaktion
und lokale Queue regelt [`SPEC-026`](../../../spec/specification.md#spec-026--unitofwork-und-outbox), die Freiheit des
Kerns von IAM-Wissen [`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Microservices auf Kubernetes (verteilter Betrieb als einzige Betriebsweise) | Eine Betriebsweise und eine Testmatrix; die Komponenten skalieren als eigene Deployments unabhängig voneinander ([`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten)) | [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) verlangen den produktiven Monolithen ohne Kubernetes; ohne Cluster oder Broker wäre das Framework nicht einsetzbar, obwohl keine Pflicht zu Kubernetes oder einem Messaging-Broker im Monolithen besteht ([Globale Out-of-Scope-Punkte](../../../spec/lastenheft.md#5-globale-out-of-scope-punkte)) |
| B — Nur modularer Monolith, verteilter Betrieb später | Alle Komponenten laufen in einer JVM unter einer lokalen ACID-Transaktion; Service-Grenzen, verteilte Worker und Konsistenz über Services entfallen | Ob eine Anwendung verteilt, steht ihr frei; die weitere Komposition des Nachweises läuft aber in jedem Release und unterliegt Parität und End-to-End-Tests ([Zweck und Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich), [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)); entstünde das Framework ohne diese Festlegung nur für den Monolithen, müsste ein später ergänzter verteilter Betrieb Ports bedienen, die nur das Monolith-Konsistenzmodell kennen, und wiederholte oder umgeordnete Zustellung nachträglich vertragen (Boundary von [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)) |
| C — Zwei getrennte Implementierungen der Fachlogik, je Betriebsweise optimiert | Jede Variante nutzt ihr Konsistenz- und Zustellmodell ohne Rücksicht auf die andere; der Monolith könnte abhängige Auswertungen in einer Transaktion bündeln | [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) verlangt dieselbe versionierte Engine, und [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) lässt die Adapter nur den gemeinsamen Engine-Kern verwenden; jede Regeländerung wäre doppelt umzusetzen, und eine Abweichung zeigte sich erst, wenn der Konformitätstest einen Ergebnis-Diff meldet ([`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität)) |
| **D — Eine Engine, Verhalten nach gebundenen Adaptern** | Ein Regelpaket und ein Schema-Snapshot bedeuten in jeder Komposition dasselbe; der Betrieb ohne Broker und Workflow-Server läuft über dieselben Port-Contracts und ist kein Testmodus; Abweichungen sind auf Adapter und Bootstrap eingegrenzt und dort auffindbar | Die Ports müssen beide Konsistenzmodelle (lokal atomar, ereignisgetrieben) tragen, die gemeinsame Fachsemantik darf also nicht auf Transaktionsgrenzen oder Reihenfolgen bauen, die nur der Monolith bietet ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen), Out-of-Scope); es braucht zwei Adapter-Sätze und zwei Test-Harnesses, eines mit echter Testdatenbank, eines mit Services, Broker und Containerumgebung ([`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)) |

## Konsequenzen

- Positiv: Ein für den Monolithen veröffentlichtes Regelpaket läuft ohne fachliche Anpassung in Microservices und
  umgekehrt; das Framework braucht weder Kubernetes noch Broker noch Workflow-Server, weil dort eine
  persistente lokale Queue und ein lokaler Worker der Prozessausführung an deren Stelle treten
  ([`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten)).
- Positiv: Ein fachlicher Unterschied zwischen Kompositionen ist ein Fehler mit benanntem Ort: Der Konformitätstest
  schlägt mit Regelversion, Eingabedaten und Ergebnis-Diff fehl
  ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
  Negative).
- Negativ: Die Parität einer Komposition mit Messaging-Adapter ist erst nach Queue-Leerlauf prüfbar, und ein Timeout
  gilt als Testfehler
  (`CONFORMANCE_TIMEOUT`, [`SPEC-031`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)), nicht als
  erlaubte Abweichung ([`LH-FA-11.a`](../../../spec/specification.md#lh-fa-11a--betriebsmodell-konformität)); das
  Zeitfenster ist der Default `TEST_DEADLINE_BUDGET`
  ([`SPEC-175`](../../../spec/specification.md#3-defaults-und-konstanten)). Technische IDs, Zeitstempel und die
  Reihenfolge unabhängiger Ereignisse sind vom Vergleich ausgenommen, Fachregeln dürfen deshalb nicht von ihnen
  abhängen.
- Negativ: Jedes Release braucht die Läufe beider Kompositionen des Nachweises; ein Fehler nur in der Umgebung mit
  Broker und Services blockiert auch eine Änderung, die allein den Betrieb in einem JVM-Prozess betrifft.
- Negativ: Die Anwendung bildet ihre Komposition selbst; das Framework trägt dafür die Anwenderdokumentation und die
  Konformitätsfixtures ([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture)), keine fertige
  Verdrahtung. Die Adapter beider Betriebsweisen, ihre Test-Harnesses und die Umgebung der Läufe mit Broker und Services
  sind
  dauerhaft zu pflegen; jede neue Port-Fähigkeit braucht beide Ausprägungen.
- Folgepflicht: Beide Kompositionen des Nachweises laufen gegen dieselben Fixtures mit demselben Regelpaket-Digest
  ([`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture),
  [`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Smoke der Basiskomposition | Das Framework startet ohne Kubernetes, Messaging-Broker und Temporal; Commit/Crash-Recovery und lokale Port-Aufrufe funktionieren ([`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| Konformitätstest | Dieselben Fixtures liefern in der Basiskomposition und in der weiteren Komposition identische kanonische fachliche Ergebnisse; Timeout und Diff sind Fehler ([`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make conformance-check` |
| Architekturtest | Kein Framework-Modul, das die Komposition ohne Broker und Workflow-Server braucht (Kern, Ports, Persistenzadapter), hat eine Pflichtabhängigkeit auf Kafka, NATS, Spring, Micronaut oder Kubernetes, und jede Komposition des Nachweises hängt vom gemeinsamen Kern ab ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix), [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| E2E | Die Szenarien des Katalogs ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) laufen mit denselben Orakeln in beiden Kompositionen des Nachweises ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make conformance-check` zwischen der Basiskomposition und einer weiteren Komposition einen fachlichen Diff meldet,
  dessen Ursache in der Engine und nicht in einem Adapter oder einer Fixture liegt;
- ein Produkt, an das ein Adapter bindet, ein Transaktions- oder Zustellmodell hat, das sich nicht hinter denselben
  Ports jeder Komposition abbilden lässt (Messgröße: ein Port-Contract-Fixture,
  [`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture), besteht nicht);
- ein fachlicher Diff zwischen der Basiskomposition und einer weiteren Komposition seine Ursache in der Verdrahtung
  einer Anwendung hat und nicht in Engine, Adapter oder Fixture (Messgröße: ein Fall, den eine Anwendung meldet oder
  `make conformance-check` findet); dann prüft diese ADR, ob das Framework eine Komposition liefert, statt sie der
  Anwendung zu überlassen.

`make conformance-check` ist das Soll-Target nach
[`SPEC-036`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge); das Repo führt es noch nicht. Bis es
besteht, gilt für die beiden Trigger zum fachlichen Diff die Meldung eines Falls aus dem Lauf einer Anwendung; sie
melden nichts, solange niemand einen Fall nennt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Prozessausführung mit Prozess-Adapter wie in [ADR-0021](0021-workflow-engine.md) Nr. 2 (die Engine weckt, das Framework führt jeden Schritt); Trigger für die Entscheidung „keine Komposition“; Kopf-Datum angeglichen | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Der Trigger zur Verdrahtung einer Anwendung hängt nicht mehr allein am Target `make conformance-check`; es ist als Soll benannt, bis das Repo es führt, und ein gemeldeter Fall gilt als Messgröße | Review-Report [`2026-12-02-adr-paket-adapter.md`](../../reviews/2026-12-02-adr-paket-adapter.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
