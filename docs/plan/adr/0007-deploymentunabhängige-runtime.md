# ADR-0007: Deploymentunabhängige Runtime

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur),
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität),
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)

**Schärft:** [`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-022`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-09.a`](../../../spec/spezifikation.md#lh-fa-09a--framework-als-embedded-library),
[`LH-FA-11.a`](../../../spec/spezifikation.md#lh-fa-11a--betriebsmodell-konformität),
[`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture),
[`SPEC-031`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder),
[`SPEC-033`](../../../spec/spezifikation.md#spec-033--embedded-driving-port),
[`SPEC-034`](../../../spec/spezifikation.md#spec-034--distributed-driving-port),
[`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung),
[`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-122`](../../../spec/spezifikation.md#spec-122--logische-komponenten),
[`SPEC-175`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox),
[`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln)

## Kontext

[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
verlangt einen Framework-Kern, der weder ein Kubernetes-Cluster noch einen Netzwerkdienst voraussetzt;
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) machen den Betrieb im
modularen Monolithen zu einem produktiv nutzbaren Betriebsmodell statt zu einem Demo- oder Testmodus, und
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) nennt Kubernetes zusätzlich
als Zielplattform des optional verteilten Betriebs. Dieselben Typmodule, veröffentlichten Snapshots und Regelpakete
müssen in beiden Betriebsmodellen ohne fachliche Anpassung laufen und nach Abschluss aller Aufträge dieselben
kanonischen Ergebnisse liefern
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
[`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität)). Die Komposition, also
die Verdrahtung von Kern, Ports und Adaptern zur Embedded Runtime, zur Distributed Runtime oder zu einem Server, bildet
die Anwendung; das Framework liefert die Bausteine und beschreibt die Komposition in der Anwenderdokumentation
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[Glossar](../../../spec/lastenheft.md#6-glossar)). Die Referenzanwendung bildet die Embedded Runtime in jedem Release
und optional eine weitere Komposition; für jede weitere Komposition der Referenzanwendung sind Parität und
Dual-Runtime-E2E Release-Gate ([Zweck und Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich)).
Zulässig sind dagegen Unterschiede bei Zustellung, Latenz und Transaktionsgrenzen: Der Monolith committet lokal atomar,
die Distributed Runtime garantiert ACID nur innerhalb der Object-Service-Grenze
([Betriebsmodelle und Datenbesitz](../../../spec/architecture.md#betriebsmodelle-und-datenbesitz)). Weil die
Kompositionen denselben Engine-Kern verwenden müssen
([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)), dürfen sich die
Betriebsmodelle nur in Adaptern und Bootstrap unterscheiden, nicht in der Fachsemantik. Persistenz- und Messagingprodukt
der Referenzanwendung legt
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)
fest, die Dauer des Testzeitfensters für asynchrone Verarbeitung
[`SPEC-175`](../../../spec/spezifikation.md#3-defaults-und-konstanten).

## Entscheidung

Wir wählen **eine gemeinsame Engine mit zwei Kompositionen: Embedded Runtime und Distributed Runtime; die Anwendung
bildet die Komposition, das Framework liefert die Bausteine**.

Das Framework liefert Kern, IAM-Module, Ports und Adapter-Module, aber keine Komposition: Es gibt kein Framework-Modul
`blf-runtime-embedded` oder `blf-runtime-distributed`. Die Referenzanwendung bildet die Embedded Runtime in jedem
Release und eine Distributed Runtime oder einen Server optional als weitere Komposition.

Embedded Runtime ([`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht)) und Distributed Runtime
([`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht)) komponieren dieselbe fachliche Engine und dieselben
Port-Contracts; keine der beiden implementiert Geschäftsregeln
([Schichten und Constraints](../../../spec/architecture.md#2-schichten-und-constraints)). Beide verwenden dieselbe
Engine-Version ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln)). Sie unterscheiden
sich im Driving Adapter (lokale JVM-API nach
[`SPEC-033`](../../../spec/spezifikation.md#spec-033--embedded-driving-port), versionierte Commands nach
[`SPEC-034`](../../../spec/spezifikation.md#spec-034--distributed-driving-port)), in den Driven Adaptern und im
Bootstrap. Kubernetes ist die Deployment-Variante der Distributed Runtime und für die Embedded Runtime nicht
erforderlich ([`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten)). Die fachliche Gleichheit beider
Kompositionen wird mit denselben Fixtures nachgewiesen
([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture)); eine Abweichung blockiert die
Veröffentlichung der betroffenen Runtime-Version
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
Negative). Eine Referenzanwendung ohne weitere Komposition ist zulässig; welche Kompositionen ein Release bildet,
entscheidet das Release-Manifest
([`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung)), wann die
Läufe gegen eine weitere Komposition entfallen und wie der Bericht das ausweist, legt
[`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 fest. Die Aufteilung
der logischen Komponenten auf Services ist in der Distributed Runtime Sache des Betriebs
([`SPEC-122`](../../../spec/spezifikation.md#spec-122--logische-komponenten)). Transaktion und Queue der Embedded
Runtime regelt [`SPEC-026`](../../../spec/spezifikation.md#spec-026--unitofwork-und-outbox), die Freiheit des Kerns von
IAM-Wissen [`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Microservices auf Kubernetes (die Distributed Runtime als einziges Betriebsmodell) | Ein Betriebsmodell und eine Testmatrix; die Komponenten skalieren als eigene Deployments unabhängig voneinander ([`ARC-011`](../../../spec/architecture.md#3-externe-abhängigkeiten)) | [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) verlangen den produktiven Monolithen ohne Kubernetes; ohne Cluster oder Broker wäre das Framework nicht einsetzbar, obwohl keine Pflicht zu Kubernetes oder Kafka im Monolithen besteht ([Globale Out-of-Scope-Punkte](../../../spec/lastenheft.md#5-globale-out-of-scope-punkte)) |
| B — Nur modularer Monolith, verteilter Betrieb später | Alle Komponenten laufen in einer JVM unter einer lokalen ACID-Transaktion; Service-Grenzen, verteilte Worker und Konsistenz über Services entfallen | Die Distributed Runtime ist optional, jede weitere Komposition der Referenzanwendung unterliegt aber Parität und Dual-Runtime-E2E ([Zweck und Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich), [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)); entstünde das Framework ohne diese Festlegung nur für den Monolithen, müsste ein später ergänzter verteilter Betrieb Ports bedienen, die nur das Monolith-Konsistenzmodell kennen, und wiederholte oder umgeordnete Zustellung nachträglich vertragen (Boundary von [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)) |
| C — Zwei getrennte Implementierungen der Fachlogik, je Betriebsmodell optimiert | Jede Variante nutzt ihr Konsistenz- und Zustellmodell ohne Rücksicht auf die andere; der Monolith könnte abhängige Auswertungen in einer Transaktion bündeln | [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen) verlangt dieselbe versionierte Engine, und [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) lässt die Adapter nur den gemeinsamen Engine-Kern verwenden; jede Regeländerung wäre doppelt umzusetzen, und eine Abweichung zeigte sich erst, wenn der Konformitätstest einen Ergebnis-Diff meldet ([`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität)) |
| **D — Eine Engine, zwei Kompositionen** | Ein Regelpaket und ein Schema-Snapshot bedeuten in beiden Betriebsmodellen dasselbe; die Embedded Runtime läuft über dieselben Port-Contracts und ist kein Testmodus; Abweichungen sind auf Adapter und Bootstrap eingegrenzt und dort auffindbar | Die Ports müssen beide Konsistenzmodelle tragen, die gemeinsame Fachsemantik darf also nicht auf Transaktionsgrenzen oder Reihenfolgen bauen, die nur der Monolith bietet ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen), Out-of-Scope); es braucht zwei Adapter-Sätze und zwei Test-Harnesses, Embedded mit echter Testdatenbank, Distributed mit Services, Broker und Containerumgebung ([`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix)) |

## Konsequenzen

- Positiv: Ein für den Monolithen veröffentlichtes Regelpaket läuft ohne fachliche Anpassung in Microservices und
  umgekehrt; die Embedded Runtime braucht weder Kubernetes noch Broker noch Workflow-Server, weil dort eine
  persistente lokale Queue und ein lokaler Prozessadapter an deren Stelle treten
  ([`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten)).
- Positiv: Ein fachlicher Unterschied zwischen den Runtimes ist ein Fehler mit benanntem Ort: Der Konformitätstest
  schlägt mit Regelversion, Eingabedaten und Ergebnis-Diff fehl
  ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
  Negative).
- Negativ: Die Parität der Distributed Runtime ist erst nach Queue-Leerlauf prüfbar, und ein Timeout gilt als Testfehler
  (`CONFORMANCE_TIMEOUT`, [`SPEC-031`](../../../spec/spezifikation.md#4-fehler-codes-und-logging-felder)), nicht als
  erlaubte Abweichung ([`LH-FA-11.a`](../../../spec/spezifikation.md#lh-fa-11a--betriebsmodell-konformität)); das
  Zeitfenster ist der Default `TEST_DEADLINE_BUDGET`
  ([`SPEC-175`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Technische IDs, Zeitstempel und die
  Reihenfolge unabhängiger Ereignisse sind vom Vergleich ausgenommen, Fachregeln dürfen deshalb nicht von ihnen
  abhängen.
- Negativ: Ohne weitere Komposition der Referenzanwendung bleibt die Parität zwischen den Betriebsmodellen ungeprüft;
  der Bericht weist das nach
  [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 als „nicht
  gebildet“ aus, und die Aussage „Parität nachgewiesen“ gilt nur für gebildete Kompositionen.
- Negativ: Die Anwendung bildet ihre Komposition selbst; das Framework trägt dafür die Anwenderdokumentation und die
  Konformitätsfixtures ([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture)), keine fertige
  Verdrahtung. Embedded- und Distributed-Adapter, ihre Test-Harnesses und die Umgebung der Distributed-Läufe sind
  dauerhaft zu pflegen; jede neue Port-Fähigkeit braucht beide Ausprägungen.
- Folgepflicht: Beide Runtimes laufen gegen dieselben Fixtures mit demselben Regelpaket-Digest
  ([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture),
  [`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Embedded-Smoke | Der Monolith startet ohne Kubernetes, Kafka und Temporal; Commit/Crash-Recovery und lokale Port-Aufrufe funktionieren ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| Konformitätstest | Dieselben Fixtures liefern in Embedded und Distributed Runtime identische kanonische fachliche Ergebnisse; Timeout und Diff sind Fehler; der Lauf gegen eine weitere Komposition entfällt nach [`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge) und [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 | `make conformance-check` |
| Architekturtest | Kein Framework-Modul, das eine Embedded-Komposition braucht (Kern, Ports, Persistenzadapter), hat eine Pflichtabhängigkeit auf Kafka, Spring oder Kubernetes, und jede Komposition der Referenzanwendung hängt vom gemeinsamen Kern ab ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| E2E | Die Szenarien `E2E-001` bis `E2E-010` laufen mit denselben Orakeln in jeder gebildeten Komposition der Referenzanwendung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `make conformance-check` zwischen Embedded und Distributed Runtime einen fachlichen Diff meldet,
dessen Ursache in der Engine und nicht in einem Adapter oder einer Fixture liegt, oder wenn ein Produkt der
Referenzbestückung
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung))
ein Transaktions- oder Zustellmodell hat, das sich nicht hinter denselben Ports beider Runtimes abbilden lässt
(Messgröße: ein Port-Contract-Fixture, [`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture),
besteht nicht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
