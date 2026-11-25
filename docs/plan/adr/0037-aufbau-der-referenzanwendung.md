# ADR-0037: Aufbau der Referenzanwendung: Komposition und Schichtung

**Status:** Proposed

**Datum:** 2026-11-25

**Autor:** Architekturentwurf

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen),
[ADR-0001](0001-hexagonale-kotlin-module.md), [ADR-0007](0007-deploymentunabhängige-runtime.md),
[ADR-0019](0019-web-framework-referenzanwendung-betriebsadapter.md)

**Schärft:** [`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis),
[`SPEC-101`](../../../spec/spezifikation.md#spec-101--embedded-bootstrap),
[`SPEC-279`](../../../spec/spezifikation.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung)

## Kontext

[ADR-0001](0001-hexagonale-kotlin-module.md) legt die hexagonale Schichtung des Frameworks fest; die Komposition, die
Driving- und Driven-Seite verdrahtet, ist kein Modul des Frameworks, sondern Sache der Anwendung
([`SPEC-101`](../../../spec/spezifikation.md#spec-101--embedded-bootstrap)). Die Referenzanwendung ist die Anwendung,
die das Projekt zum Nachweis bereitstellt: Sie bildet die Embedded Runtime in jedem Release und optional weitere
Kompositionen ([`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung)
Nr. 2). Sie ist kein veröffentlichtes Artefakt und steht nicht im BOM. Zu entscheiden ist, wie sie aufgebaut ist,
damit der Nachweis aussagekräftig bleibt: Die Prüfung des Frameworks im E2E ist nur so viel wert wie die Komposition,
in der sie läuft; eine Komposition, die Fachlogik enthält oder Adapter an den Ports vorbei aufruft, belegt nicht das
Framework, sondern sich selbst.

Entscheidungsdruck: Ohne festgelegten Aufbau wächst die Komposition der Referenzanwendung zur zweiten Fachschicht, und
die Parität der Kompositionen
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen))
bewiese nur, dass zwei Verdrahtungen gleich sind. Der Aufbau ist zugleich das Beispiel, das die Anwender-Anleitung zur
Komposition (`docs/user/komposition.md`) beschreibt.

## Entscheidung

Wir wählen **eine Referenzanwendung mit einer Komposition je Betriebsform, die nur verdrahtet: je Komposition eine
Wurzel (Bootstrap), die als einzige Stelle Driving- und Driven-Adapter und deren Ports kennt, ohne Fachregel, mit dem
REST-Driving-Adapter der Anwendung in einem eigenen Modul der Referenzanwendung und mit denselben Hexagon-Regeln wie das
Framework**.

1. **Eine Wurzel je Komposition.** Die Embedded Runtime
   ([`ARC-020`](../../../spec/architecture.md#1-komponenten-übersicht)) und jede weitere Komposition
   ([`ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht)) haben je eine Wurzel. Sie bindet Kern,
   IAM-Module, Typmodule und die Adapter der Bestückung
   ([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)) an die Ports
   ([`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht)). Sie enthält keine Fachregel
   ([`SPEC-035`](../../../spec/spezifikation.md#spec-035--geschäftslogik-verbot-in-adaptern)).
2. **Dieselben Bausteine, verschiedene Wurzeln.** Die Kompositionen unterscheiden sich nur in den Adaptern und in der
   Wurzel; Kern, Anwendungsschicht und Typmodule sind dieselben. Was in der einen Komposition fachlich gilt, gilt in
   jeder weiteren.
3. **Der REST-Driving-Adapter gehört der Anwendung.** Er liegt in einem eigenen Modul der Referenzanwendung, ruft nur
   Driving Ports auf und bildet Transport-DTOs ab (`HEX-03`,
   [`SPEC-279`](../../../spec/spezifikation.md#spec-279--hexagonale-struktur-und-nachweis)); der REST-Vertrag selbst
   bleibt Festlegung des Frameworks. Welches Web-Framework er nutzt, entscheidet
   [ADR-0019](0019-web-framework-referenzanwendung-betriebsadapter.md).
4. **Die Hexagon-Regeln gelten auch für die Referenzanwendung.** Der `architecture-check` läuft über ihre Komposition
   ([`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)): Keine Kante von Kern oder Anwendungsschicht in
   ein Modul der Referenzanwendung, keine Fachregel in einer Wurzel oder einem Adapter, keine Wurzel, die nach innen
   greift, ohne einen Port zu nutzen.
5. **Kein Artefakt der Library.** Die Referenzanwendung steht nicht im BOM und trägt keine Kompatibilitätszusage
   ([`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 1); ihr
   Aufbau ist ein Beispiel, keine Vorgabe für andere Anwendungen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Wurzel je Komposition, REST-Adapter in der Anwendung, Hexagon-Regeln auch hier (gewählt)** | Der Nachweis belegt das Framework und nicht die Verdrahtung; die Parität der Kompositionen ist aussagekräftig, weil sie sich nur in Adaptern und Wurzel unterscheiden; die Regeln sind dieselben wie im Framework und mit demselben Werkzeug prüfbar; die Referenz ist ein tragfähiges Beispiel für die Anleitung | Eine zusätzliche Prüfung des `architecture-check` über die Referenzanwendung; je weiterer Komposition eine weitere Wurzel zu pflegen |
| B — Kompositionen als Module des Frameworks (`blf-runtime-*`) | Eine Anwendung bindet eine fertige Komposition ein; kein Verdrahtungsaufwand | Das Framework legte Betriebsform, Adapter und Produkte fest, die die Anwendung wählen soll; die Komposition wäre Teil des Kompatibilitätsvertrags; widerspricht der Trennung von Framework und Anwendung |
| C — Eine Wurzel für alle Betriebsformen, gesteuert über Konfiguration | Weniger Code; ein Start | Die Embedded Runtime hinge im Classpath an den Adaptern der verteilten Komposition (Messaging, Workflow); [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur) (Embedded ohne verteilte Infrastruktur) wäre nur über Konfiguration, nicht über den Aufbau belegt |
| D — Komposition und Adapter in einem Modul ohne Schichtprüfung | Geringster Aufwand | Adapter und Wurzel sind nicht unterscheidbar, die Hexagon-Regeln nicht prüfbar; eine Fachregel in der Wurzel fiele nicht auf |

## Konsequenzen

- Positiv: Der E2E-Nachweis ([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme))
  prüft das Framework in zwei Kompositionen, die nur Verdrahtung unterscheidet.
- Positiv: Die Referenzanwendung ist das lauffähige Beispiel zur Anleitung `docs/user/komposition.md`; was dort steht,
  zeigt sie.
- Negativ: Die Referenzanwendung ist Code des Projekts, der geprüft, gebaut und gepflegt wird, ohne Zusage an Dritte;
  jede weitere Komposition verdoppelt die Pflege der Wurzel und ihrer E2E-Läufe.
- Negativ: Der REST-Adapter in der Anwendung ist kein Baustein des Frameworks; wer REST braucht, baut ihn nach dem
  REST-Vertrag selbst und kann sich am Aufbau der Referenzanwendung orientieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Hexagon-Regeln über die Komposition ([`SPEC-279`](../../../spec/spezifikation.md#spec-279--hexagonale-struktur-und-nachweis)) | `HEX-01` bis `HEX-06` gelten für die Module der Referenzanwendung; eine Fachregel in einer Wurzel oder einem Adapter, eine Kante von Kern oder Anwendungsschicht nach außen und ein Aufruf eines Driven Adapters aus einem Driving Adapter lassen den Check fehlschlagen | `make architecture-check` |
| Konformitätssuite ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-embedded-runtime-und-weiteren-kompositionen)) | Dieselben fachlichen Fälle laufen in der Embedded Runtime und in jeder weiteren Komposition mit gleichem Ergebnis | `make conformance-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft eine Komposition als Lieferung des Frameworks verlangt (Option B);
- eine weitere Komposition der Referenzanwendung Adapter braucht, die der Embedded Runtime widersprechen (Option C);
- der `architecture-check` die Referenzanwendung nicht erfassen kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
