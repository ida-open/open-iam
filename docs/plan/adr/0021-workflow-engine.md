# ADR-0021: Workflow-Engine

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-und-distributed-runtime), [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik), [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [`LH-QA-10`](../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität), [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle), [ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0006](0006-transaktionale-outbox.md), [ADR-0007](0007-deploymentunabhängige-runtime.md), [ADR-0010](0010-transaktionaler-embedded-betrieb.md)

**Schärft:** [`ARC-004`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten), [`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-005`](../../../spec/spezifikation.md#spec-005--prozessdefinition), [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix), [`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz), [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition), [`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter)

## Kontext

[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) verlangt versionierte, persistente Prozesse mit nachvollziehbarem Status, Wiederanlauf und idempotenter Verarbeitung; die Embedded Runtime darf nach [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) nicht an einem Workflow-Server hängen, und [`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-und-distributed-runtime) verlangt gleiche fachliche Ergebnisse in beiden Runtimes. Die Spezifikation legt die Prozessinstanz mit ihrem Status und der Eindeutigkeit je `(definitionId, triggerEventId)` fest ([`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz)) und schließt die Step-Typen einer Prozessdefinition ab ([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)); der Prozesskern `blf-process` darf keine konkrete Workflow-Engine enthalten ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)). [`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten) sieht eine optionale Durable-Prozessausführung in der Distributed Runtime vor, Embedded führt Prozesse über einen persistenten lokalen Adapter ([ADR-0010](./0010-transaktionaler-embedded-betrieb.md)).

Entscheidungsdruck: In der Distributed Runtime sind langlebige Prozesse mit Timern, Warten auf Ereignisse und Wiederholung über Services hinweg zu betreiben; zugleich dürfen Prozessdefinitionen ausschließlich deklarativ bleiben ([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik), [ADR-0003](./0003-deklarative-ausdruckssprache.md)), und die fachliche Semantik muss in beiden Runtimes dieselbe sein.

## Entscheidung

Wir wählen **die eigene deklarative Prozessausführung als einzige Semantik beider Runtimes und Temporal als optionalen Driven Adapter ausschließlich im Betriebsadapter-Artefakt `blf-runtime-distributed`** ([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter) Nr. 4).

1. **Eine Semantik.** Prozessdefinition ([`SPEC-005`](../../../spec/spezifikation.md#spec-005--prozessdefinition)), Step-Typen ([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)) und Instanzstatus ([`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz)) gelten unabhängig von der Engine. Die Embedded Runtime führt Prozesse mit der eigenen Auftragsverarbeitung aus (persistente Aufträge im selben Commit, [ADR-0010](./0010-transaktionaler-embedded-betrieb.md)); `blf-process` bleibt ohne Engine-Abhängigkeit.
2. **Temporal als Adapter.** Der Adapter in `blf-runtime-distributed` führt dieselbe deklarative Definition mit einem generischen, deterministischen Interpreter-Workflow aus; `INVOKE_ACTIVITY` und die anderen Step-Typen werden auf Activities und Timer abgebildet. Es gibt keinen kundenspezifischen Workflow-Code.
3. **Status bleibt fachlich.** Status, Idempotenz und Fortsetzung der Instanz bestimmt [`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz); der Zustand der Engine ersetzt sie nicht.
4. **Optional.** Ohne Betriebsadapter-Artefakt entfällt Temporal ganz ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Eigenbau auf Outbox und Worker, in beiden Runtimes | Eine Implementierung, vollständige Parität, keine zusätzliche Infrastruktur | Dauerhafte Timer, Warten auf Ereignisse, Wiederholung und Sichtbarkeit langlebiger Prozesse über mehrere Services sind selbst zu bauen, zu skalieren und zu betreiben; der Aufwand wächst mit der Last der Distributed Runtime |
| B — Camunda 8 / Zeebe (BPMN) | Etablierte Modellierung und Betriebswerkzeuge | BPMN führt Modellelemente und Ausdrücke ein, die über die geschlossenen Step-Typen ([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)) hinausgehen und Kundenlogik in die Definition tragen könnten ([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)); ein Broker-Cluster ist zusätzlich zu betreiben; seit Camunda 8.6 erlaubt die freie Self-Managed-Edition nur Entwicklung und Test, der Produktivbetrieb erfordert eine Enterprise-Lizenz; das widerspricht der Lizenzpolicy des Release-Gates ([ADR-0013](./0013-sbom-und-software-supply-chain-security.md)) nicht per se, bindet aber den Betrieb des Distributed-Betriebsadapters an eine kommerzielle Lizenz |
| C — Temporal als Pflicht in allen Runtimes | Eine Engine, eine Semantik | Der Embedded-Betrieb bräuchte einen Temporal-Server und verfehlte [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) |
| **D — Eigene Semantik, Temporal als Adapter nur in der Distributed Runtime** | Der Embedded-Betrieb bleibt ohne Infrastruktur; die Distributed Runtime erhält dauerhafte Timer, Signale und Wiederholung durch ein ausgereiftes Produkt; die Semantik ist in der Spezifikation verankert und im Konformitätstest vergleichbar | Die Schrittausführung existiert zweimal (eigene Ausführung und Temporal-Adapter) und muss gleich bleiben; der Interpreter-Workflow muss die Determinismus-Regeln von Temporal einhalten; Temporal-Server und seine Persistenz sind zu betreiben |

## Konsequenzen

- Positiv: Embedded bleibt frei von Workflow-Infrastruktur; Prozesse laufen in beiden Runtimes mit derselben fachlichen Semantik.
- Positiv: Die Distributed Runtime bekommt Timer, Signale und Wiederholung, ohne dass Kundenlogik in der Engine steht.
- Negativ: Zwei Ausführungswege müssen gleichwertig bleiben; Abweichungen zeigen sich im Konformitätstest ([`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) und in `E2E-004` und `E2E-005` ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)).
- Negativ: Die Historie einer sehr langlebigen Prozessinstanz wächst in der Engine; Prozessdefinitionen mit vielen Schritten sind in der Distributed Runtime entsprechend zu begrenzen.
- Folgepflicht: Version und Image von Temporal in der Harness-Konfiguration pinnen ([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter) Nr. 5); der Adapter-Zuschnitt (eigenes Artefakt oder Teil von `blf-runtime-distributed`) folgt dem Kandidatenstand der Modulmatrix ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Weder `blf-process` noch Kern noch IAM-Domänenmodule importieren `io.temporal`; es steht nur in `blf-runtime-distributed` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)) | `make architecture-check` |
| Konformitätstest | Dieselben Fixtures liefern mit der eigenen Ausführung und mit dem Temporal-Adapter denselben Instanzstatus und dieselben Endzustände ([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture), [`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make conformance-check` |
| E2E | `E2E-004` und `E2E-005`: Statusübergänge und Wiederanlauf ohne verlorene oder doppelte Wirkung in jeder ausgelieferten Runtime ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Embedded-Smoke | Der Monolith startet ohne Temporal ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make conformance-check` zwischen eigener Ausführung und Temporal-Adapter einen Diff im Instanzstatus meldet, der sich nicht im Adapter beheben lässt (Messgröße: ein Fall);
- eine Prozessinstanz die Historiengrenze der Engine erreicht;
- in zwei aufeinanderfolgenden Releases kein Betriebsadapter-Artefakt ausgeliefert wird ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3): Dann ist zu prüfen, ob der Adapter weiter gepflegt wird;
- ein Release Prozessdefinitionen verlangt, die sich nicht mit den Step-Typen aus [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition) ausdrücken lassen und eine Erweiterung der geschlossenen Menge erfordern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-11-22 | Lizenzaussage zu Camunda 8 / Zeebe durch die belegte Aussage zur Self-Managed-Edition ersetzt | — |
