# ADR-0021: Workflow-Engine

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md)

**Schärft:** [`ARC-004`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-005`](../../../spec/spezifikation.md#spec-005--prozessdefinition),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz),
[`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus)

## Kontext

[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) verlangt versionierte,
persistente Prozesse mit nachvollziehbarem Status, Wiederanlauf und idempotenter Verarbeitung; das Framework darf nach
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) nicht an
einem Workflow-Server hängen, und
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) verlangt gleiche fachliche
Ergebnisse in jeder Komposition. Die Spezifikation legt die Prozessinstanz mit ihrem Status und der Eindeutigkeit je
`(definitionId, triggerEventId)` fest ([`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz)) und
schließt die Step-Typen einer Prozessdefinition ab
([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition));
der Prozesskern `blf-process` darf keine konkrete Workflow-Engine enthalten
([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)).
[`ARC-015`](../../../spec/architecture.md#3-externe-abhängigkeiten) sieht eine optionale Durable-Prozessausführung bei
gebundenem Prozess-Adapter vor; ohne ihn führt das Framework Prozesse über einen persistenten lokalen Adapter
([ADR-0010](./0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md)).

Entscheidungsdruck: Bei verteiltem Betrieb sind langlebige Prozesse mit Timern, Warten auf Ereignisse und
Wiederholung über Services hinweg zu betreiben; zugleich dürfen Prozessdefinitionen ausschließlich deklarativ bleiben
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0003](./0003-deklarative-ausdruckssprache.md)), und die fachliche Semantik muss in jeder Komposition dieselbe sein.

## Entscheidung

Wir wählen **die eigene deklarative Prozessausführung als einzige Semantik jeder Komposition und Temporal als optionalen
Driven Adapter ausschließlich im eigenen Framework-Modul `blf-process-temporal`**
([`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 4).

1. **Eine Semantik.** Prozessdefinition ([`SPEC-005`](../../../spec/spezifikation.md#spec-005--prozessdefinition)),
   Step-Typen nach
   [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
   und Instanzstatus ([`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz)) gelten unabhängig von der
   Engine. Ohne Prozess-Adapter führt das Framework Prozesse mit der eigenen Auftragsverarbeitung aus (persistente
   Aufträge im selben Commit, [ADR-0010](./0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md)); `blf-process`
   bleibt ohne Engine-Abhängigkeit.
2. **Temporal als Adapter.** Der Adapter `blf-process-temporal` (Rolle Driven Adapter) führt dieselbe deklarative
   Definition mit einem generischen, deterministischen Interpreter-Workflow aus; `INVOKE_ACTIVITY` und die anderen
   Step-Typen werden auf Activities und Timer abgebildet. Es gibt keinen kundenspezifischen Workflow-Code.
3. **Status bleibt fachlich.** Status, Idempotenz und Fortsetzung der Instanz bestimmt
   [`SPEC-124`](../../../spec/spezifikation.md#spec-124--prozessinstanz); der Zustand der Engine ersetzt sie nicht.
4. **Optional, Sache der Anwendung.** Das Framework liefert den Adapter, aber keine Komposition: Eine Anwendung bindet
   ihn in ihre Komposition ein, wenn sie Prozessinstanzen von Temporal ausführen lassen will. Ohne den Adapter entfällt
   Temporal ganz. Eine andere Engine ist ein anderer Adapter hinter demselben Port, den ein Anwender nach
   [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) selbst schreiben kann, mit
   dem öffentlichen Port und den Vertragsfällen des Testkits ([`SPEC-299`](../../../spec/spezifikation.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Eigenbau auf Outbox und Worker, in jeder Komposition | Eine Implementierung, vollständige Parität, keine zusätzliche Infrastruktur; die Eigenbau-Ausführung trägt Timer, Warten auf Ereignisse und Wiederholung ohnehin selbst ([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition) Nr. 1), diese Last entsteht also auch bei E | Der Unterschied zu E liegt allein beim verteilten Betrieb: Skalierung sehr vieler gleichzeitiger Timer und Instanzen über mehrere Services, Sichtbarkeit und Abfrage langlebiger Prozesse sowie Betriebswerkzeuge müssten selbst gebaut werden; ob dieser Vorteil von E trägt, hängt vom Volumen langlebiger Prozesse ab und wird im Trigger gemessen |
| B — Camunda 8 / Zeebe (BPMN) | Etablierte Modellierung und Betriebswerkzeuge | BPMN führt Modellelemente und Ausdrücke ein, die über die geschlossenen Step-Typen ([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)) hinausgehen und Kundenlogik in die Definition tragen könnten ([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)); ein Broker-Cluster ist zusätzlich zu betreiben; die Lizenzbedingungen der Self-Managed-Edition sind vor einer Aufnahme im Lizenz-Gate zu klären, denn eine Lizenz außerhalb der Liste von [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) wird zur manuellen Klärung markiert |
| C — Eingebettete JVM-Workflow-Engine (BPMN, etwa Flowable oder Operaton) in jeder Komposition | Läuft ohne Server in der JVM der Anwendung; eine Engine und eine Semantik für jede Komposition | BPMN-Elemente und Ausdrücke gehen über die geschlossenen Step-Typen ([`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)) hinaus; ob die Engine ihren Zustand im selben Commit wie die `UnitOfWork` und die Outbox der Mutation ([ADR-0006](0006-transaktionale-outbox.md)) schreibt, wäre je Engine und Version nachzuweisen, bevor die Zusage aus [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) gilt; der Ausschluss stützt sich auf die BPMN-Elemente über die geschlossenen Step-Typen hinaus |
| D — Temporal als Pflicht in jeder Komposition | Eine Engine, eine Semantik | Der Betrieb ohne Workflow-Server bräuchte einen Temporal-Server und verfehlte [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) |
| **E — Eigene Semantik, Temporal als optionaler Adapter im eigenen Modul `blf-process-temporal` für Kompositionen mit verteiltem Betrieb** | Der Betrieb ohne Prozess-Adapter bleibt ohne Infrastruktur; bei gebundenem Adapter gibt es dauerhafte Timer, Signale und Wiederholung durch ein ausgereiftes Produkt; die Semantik ist in der Spezifikation verankert und im Konformitätstest vergleichbar | Die Schrittausführung existiert zweimal (eigene Ausführung und Temporal-Adapter) und muss gleich bleiben; die Eigenbau-Last der lokalen Ausführung entfällt nicht; der Interpreter-Workflow muss die Determinismus-Regeln von Temporal einhalten; Temporal-Server und seine Persistenz sind zu betreiben; das Framework pflegt ein weiteres Modul mit Temporal-SDK |
| F — Das Framework liefert nur den Prozess-Port, den Temporal-Adapter baut jede Anwendung selbst | Das Framework trägt keine Temporal-Abhängigkeit und kein Modul dafür | Jede Anwendung baut den deterministischen Interpreter-Workflow neu; die Gleichheit der Semantik ist dann im Konformitätstest ([`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) nicht für einen gemeinsamen Adapter nachweisbar, und die Determinismus-Regeln von Temporal würden mehrfach und unterschiedlich umgesetzt |

## Konsequenzen

- Positiv: Ohne Prozess-Adapter bleibt das Framework frei von Workflow-Infrastruktur; Prozesse laufen in jeder
  Komposition mit derselben fachlichen Semantik.
- Positiv: Mit Prozess-Adapter gibt es Timer, Signale und Wiederholung, ohne dass Kundenlogik in der Engine steht.
- Negativ: Zwei Ausführungswege müssen gleichwertig bleiben; Abweichungen zeigen sich im Konformitätstest
  ([`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) und in `E2E-004` und `E2E-005`
  ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)).
- Negativ: Die Historie einer sehr langlebigen Prozessinstanz wächst in der Engine; Prozessdefinitionen mit vielen
  Schritten sind bei gebundenem Prozess-Adapter entsprechend zu begrenzen.
- Folgepflicht: Der Zuschnitt des Moduls `blf-process-temporal` folgt dem Kandidatenstand der Modulmatrix
  ([`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Weder `blf-process` noch Kern noch IAM-Domänenmodule importieren `io.temporal`; es steht nur in `blf-process-temporal` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix)) | `make architecture-check` |
| Konformitätstest | Dieselben Fixtures liefern mit der eigenen Ausführung und mit dem Temporal-Adapter denselben Instanzstatus und dieselben Endzustände ([`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture), [`SPEC-036`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make conformance-check` |
| E2E | `E2E-004` und `E2E-005`: Statusübergänge und Wiederanlauf ohne verlorene oder doppelte Wirkung in jeder gebildeten Komposition des Nachweises ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Smoke der Basiskomposition | Das Framework startet ohne Temporal ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make conformance-check` zwischen eigener Ausführung und Temporal-Adapter einen Diff im Instanzstatus meldet, der sich
  nicht im Adapter beheben lässt (Messgröße: ein Fall);
- eine Prozessinstanz die Historiengrenze der Engine erreicht;
- eine Komposition mit Prozess-Adapter so wenige langlebige Prozesse und Timer trägt, dass die eigene Ausführung die
  Zielwerte aus
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) erreicht und der Adapter
  keinen messbaren Vorteil bringt (Messgröße: Vergleichslauf mit eigener Ausführung statt Temporal);
- in zwei aufeinanderfolgenden Releases keine Komposition des Nachweises den Adapter einsetzt
  ([`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3): Dann ist zu
  prüfen, ob der Adapter weiter gepflegt wird;
- ein Release Prozessdefinitionen verlangt, die sich nicht mit den Step-Typen aus
  [`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition)
  ausdrücken lassen und eine Erweiterung der geschlossenen Menge erfordern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
