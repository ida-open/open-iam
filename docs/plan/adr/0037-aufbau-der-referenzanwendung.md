# ADR-0037: Aufbau der Referenzanwendung: Komposition und Schichtung

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[ADR-0001](0001-hexagonale-kotlin-module.md), [ADR-0007](0007-deploymentunabhaengiges-framework.md),
[ADR-0019](0019-web-framework-referenzanwendung-betriebsadapter.md),
[ADR-0039](0039-keycloak-als-identity-provider-der-referenzanwendung.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis),
[`SPEC-101`](../../../spec/spezifikation.md#spec-101--bootstrap-in-der-jvm-der-anwendung),
[`SPEC-279`](../../../spec/spezifikation.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung),
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)

## Kontext

[ADR-0001](0001-hexagonale-kotlin-module.md) legt die hexagonale Schichtung des Frameworks fest; die Komposition, die
Driving- und Driven-Seite verdrahtet, ist kein Modul des Frameworks, sondern Sache der Anwendung
([`SPEC-101`](../../../spec/spezifikation.md#spec-101--bootstrap-in-der-jvm-der-anwendung)). Die Referenzanwendung ist
die Anwendung, die das Projekt zum Nachweis bereitstellt: Sie bildet in jedem Release die Basiskomposition und die
weitere Komposition (mit Broker, Workflow-Engine, mehreren Services und Kubernetes-Testbereitstellung)
([`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2). Sie ist
kein veröffentlichtes Artefakt und steht nicht im BOM. Zu entscheiden ist, wie sie aufgebaut ist, damit der Nachweis
aussagekräftig bleibt: Die Prüfung des Frameworks im E2E ist nur so viel wert wie die Komposition, in der sie läuft;
eine Komposition, die Fachlogik enthält oder Adapter an den Ports vorbei aufruft, belegt nicht das Framework, sondern
sich selbst.

Entscheidungsdruck: Ohne festgelegten Aufbau wächst die Komposition der Referenzanwendung zur zweiten Fachschicht, und
die Parität der Kompositionen
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen))
bewiese nur, dass zwei Verdrahtungen gleich sind. Der Aufbau ist zugleich das Beispiel, das die Anwender-Anleitung zur
Komposition (`docs/user/komposition.md`) beschreibt.

## Entscheidung

Wir wählen **eine Referenzanwendung mit Kompositionen, die nur verdrahten: je Komposition eine
Wurzel (Bootstrap), die als einzige Stelle Driving- und Driven-Adapter und deren Ports kennt, ohne Fachregel, mit dem
REST-Driving-Adapter der Anwendung in einem eigenen Modul der Referenzanwendung und mit denselben Hexagon-Regeln wie das
Framework**.

1. **Eine Wurzel je Komposition.** Die Basiskomposition und die weitere Komposition haben je eine Wurzel. Sie bindet
   Kern, IAM-Module, Typmodule und die Adapter der Bestückung
   ([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)) an die Ports
   ([`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht)). Sie enthält keine Fachregel
   ([`SPEC-035`](../../../spec/spezifikation.md#spec-035--geschäftslogik-verbot-in-adaptern)). Sie konfiguriert den
   OIDC-Adapter mit dem Identity Provider ([ADR-0039](0039-keycloak-als-identity-provider-der-referenzanwendung.md)).
   Sie ruft die Initialisierung selbst auf ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)) und
   bindet keine Integration für ein Anwendungsframework. Als Messaging-Adapter bindet die weitere Komposition den für
   Kafka ([ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md)), als Web-Framework Ktor
   ([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 1, 10 und 11).
2. **Dieselben Bausteine, verschiedene Wurzeln.** Die Kompositionen unterscheiden sich nur in den Adaptern und in der
   Wurzel; Kern, Anwendungsschicht und Typmodule sind dieselben. Was in der einen Komposition fachlich gilt, gilt auch
   in der anderen.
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

6. **Nachweisträger für das Framework.** Die Basiskomposition ist die Anwendung, in der die folgenden Fitness
   Functions der Framework-ADRs laufen; die Framework-ADRs nennen sie nicht, der Verweis zeigt von hier aufwärts.
   Welche Läufe gegen die Referenzanwendung führen, legt
   [`SPEC-283`](../../../spec/spezifikation.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2 fest. Die
   Tabelle nennt nur Läufe, die in der Basiskomposition stattfinden; Architektur-, Consumer- und Liefergates führt sie
   nicht. Gewinnt oder verliert eine Framework-ADR einen solchen Lauf, wird die Tabelle nachgezogen.

| Lauf in der Basiskomposition | Framework-ADRs, deren Fitness Function er trägt |
|---|---|
| `make embedded-smoke` | [ADR-0006](0006-transaktionale-outbox.md), [ADR-0007](0007-deploymentunabhaengiges-framework.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md), [ADR-0021](0021-workflow-engine.md), [ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md), [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) |
| `make e2e-embedded` | [ADR-0002](0002-code-first-objektmodell.md), [ADR-0005](0005-opentelemetry-collector.md), [ADR-0006](0006-transaktionale-outbox.md), [ADR-0007](0007-deploymentunabhaengiges-framework.md), [ADR-0008](0008-generischer-framework-kern.md), [ADR-0009](0009-zentraler-business-logic-catalog.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md), [ADR-0015](0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md), [ADR-0017](0017-open-iam-library-first.md), [ADR-0021](0021-workflow-engine.md), [ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md), [ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md), [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), [ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md) |
| Governance-E2E der Basiskomposition (`make governance-e2e-embedded`) | [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md), [ADR-0047](0047-zielaenderungen-mit-zweiter-person.md), [ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md), [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), [ADR-0053](0053-genehmigungsstufen-und-vertretung.md), [ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md) |
| Autorisierungs-E2E der Basiskomposition (`make authz-e2e-embedded`) | [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](0046-urheber-und-prozessbefehle.md), [ADR-0047](0047-zielaenderungen-mit-zweiter-person.md) |
| Identitäts-E2E der Basiskomposition (`make identity-e2e-embedded`) | [ADR-0026](0026-lebenszyklus-der-identitaet.md), [ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md), [ADR-0051](0051-fuehrende-quellen-und-bestandsaufnahme.md), [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) |
| `make conformance-check` | [ADR-0007](0007-deploymentunabhaengiges-framework.md), [ADR-0021](0021-workflow-engine.md), [ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0027](0027-pseudonymisierung-im-framework.md) |
| `make security-negative-test` | [ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md), [ADR-0011](0011-threat-modeling-und-security-architecture.md), [ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0026](0026-lebenszyklus-der-identitaet.md), [ADR-0027](0027-pseudonymisierung-im-framework.md), [ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md), [ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md), [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md), [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](0046-urheber-und-prozessbefehle.md), [ADR-0047](0047-zielaenderungen-mit-zweiter-person.md), [ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md), [ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md), [ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md), [ADR-0051](0051-fuehrende-quellen-und-bestandsaufnahme.md), [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), [ADR-0053](0053-genehmigungsstufen-und-vertretung.md), [ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md), [ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md) |
| Adapter- und IAM-E2E der Basiskomposition (`make keycloak-e2e-embedded`, `make scim-e2e-embedded`, `make jdbc-e2e-embedded`, `make ldap-e2e-embedded`, `make cloud-e2e-embedded`, `make ad-e2e-embedded`, `make lifecycle-e2e-embedded`, `make pseudonymization-e2e-embedded`) | [ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md), [ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0024](0024-testumgebungen-der-cloud-ziele.md), [ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md), [ADR-0026](0026-lebenszyklus-der-identitaet.md), [ADR-0027](0027-pseudonymisierung-im-framework.md), [ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md) |
| `make performance-test` | [ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0051](0051-fuehrende-quellen-und-bestandsaufnahme.md) |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Wurzel je Komposition, REST-Adapter in der Anwendung, Hexagon-Regeln auch hier (gewählt)** | Der Nachweis belegt das Framework und nicht die Verdrahtung; die Parität der Kompositionen ist aussagekräftig, weil sie sich nur in Adaptern und Wurzel unterscheiden; die Regeln sind dieselben wie im Framework und mit demselben Werkzeug prüfbar; die Referenz ist ein tragfähiges Beispiel für die Anleitung | Eine zusätzliche Prüfung des `architecture-check` über die Referenzanwendung; zwei Wurzeln zu pflegen |
| B — Kompositionen als Module des Frameworks (`blf-runtime-*`) | Eine Anwendung bindet eine fertige Komposition ein; kein Verdrahtungsaufwand | Das Framework legte Komposition, Adapter und Produkte fest, die die Anwendung wählen soll; die Komposition wäre Teil des Kompatibilitätsvertrags; widerspricht der Trennung von Framework und Anwendung |
| C — Eine Wurzel für alle Kompositionen, gesteuert über Konfiguration | Weniger Code; ein Start | Die Basiskomposition hinge im Classpath an den Adaptern der verteilten Komposition (Messaging, Workflow); [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) (Betrieb ohne verteilte Infrastruktur) wäre nur über Konfiguration, nicht über den Aufbau belegt |
| D — Komposition und Adapter in einem Modul ohne Schichtprüfung | Geringster Aufwand | Adapter und Wurzel sind nicht unterscheidbar, die Hexagon-Regeln nicht prüfbar; eine Fachregel in der Wurzel fiele nicht auf |

## Konsequenzen

- Positiv: Der E2E-Nachweis ([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme))
  prüft das Framework in zwei Kompositionen, die nur Verdrahtung unterscheidet.
- Positiv: Die Referenzanwendung ist das lauffähige Beispiel zur Anleitung `docs/user/komposition.md`; was dort steht,
  zeigt sie.
- Negativ: Die Referenzanwendung ist Code des Projekts, der geprüft, gebaut und gepflegt wird, ohne Zusage an Dritte;
  die zweite Komposition verdoppelt die Pflege der Wurzel und ihrer E2E-Läufe, und beide gehören zu jedem Release.
- Negativ: Der REST-Adapter in der Anwendung ist kein Baustein des Frameworks; wer REST braucht, baut ihn nach dem
  REST-Vertrag selbst und kann sich am Aufbau der Referenzanwendung orientieren.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Hexagon-Regeln über die Komposition ([`SPEC-279`](../../../spec/spezifikation.md#spec-279--hexagonale-struktur-und-nachweis)) | `HEX-01` bis `HEX-06` gelten für die Module der Referenzanwendung; eine Fachregel in einer Wurzel oder einem Adapter, eine Kante von Kern oder Anwendungsschicht nach außen und ein Aufruf eines Driven Adapters aus einem Driving Adapter lassen den Check fehlschlagen | `make architecture-check` |
| Konformitätssuite ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)) | Dieselben fachlichen Fälle laufen in der Basiskomposition und in der weiteren Komposition mit gleichem Ergebnis | `make conformance-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft eine Komposition als Lieferung des Frameworks verlangt (Option B);
- die weitere Komposition der Referenzanwendung Adapter braucht, die der Basiskomposition widersprechen (Option C);
- der `architecture-check` die Referenzanwendung nicht erfassen kann;
- eine Framework-ADR eine Fitness Function verlangt, die die Basiskomposition nicht ausführen kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
