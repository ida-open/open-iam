# ADR-0017: Open IAM als Library-First IAM-/IGA-Framework

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[`LH-QA-26`](../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[ADR-0007](0007-deploymentunabhaengiges-framework.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0012](0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-045`](../../../spec/architecture.md#arc-045--produkt--und-modulgrenze),
[`ARC-046`](../../../spec/architecture.md#arc-046--einbettung-des-frameworks-in-der-anwendung),
[`ARC-047`](../../../spec/architecture.md#arc-047--weitere-komposition-der-referenzanwendung),
[`ARC-048`](../../../spec/architecture.md#arc-048--publikations--und-testgrenze),
[`SPEC-099`](../../../spec/specification.md#spec-099--primärer-consumer-vertrag),
[`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen),
[`SPEC-101`](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung),
[`SPEC-102`](../../../spec/specification.md#spec-102--weitere-komposition-und-remote-api),
[`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation),
[`SPEC-104`](../../../spec/specification.md#spec-104--api--abi--und-consumer-gates),
[`SPEC-105`](../../../spec/specification.md#spec-105--library-first-e2e-oracle),
[`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e),
[`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

[`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) verlangt, dass die
IAM-/IGA-Module als veröffentlichte Maven-Artefakte in Kotlin-/Java-Anwendungen einbindbar und über typisierte
In-Process-APIs ohne separaten IAM-Server nutzbar sind;
[`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) verlangt eine
öffentliche, versionierte API, die in der JVM der Anwendung und über weitere Kompositionen nutzbar ist, auch für
Java-Consumer. [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung)
schließt für IAM-API, Identity und Access sowie den BLF-Kern einen IAM-Server, Spring, Micronaut, Kafka, NATS,
Kubernetes und Keycloak als Pflichtabhängigkeit aus, und
[`LH-QA-26`](../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität) verlangt
die Prüfung von IAM-BOM, POMs, ABI-Baselines, SBOM, Provenienz und Parität an den tatsächlichen Release-Artefakten.

Die Komposition bildet die Anwendung ([Zweck und
Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich),
[Glossar](../../../spec/lastenheft.md#6-glossar)); der generische BLF-Kern und beide Betriebsweisen bleiben erhalten
([ADR-0007](./0007-deploymentunabhaengiges-framework.md), [ADR-0008](./0008-generischer-framework-kern.md)). Group-ID,
Basispaket und Veröffentlichungsweg führt [`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten), die
Versionierungs- und Kompatibilitätspolitik einschließlich Kotlin-/JDK-Supportmatrix
[`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten) und
[`SPEC-199`](../../../spec/specification.md#3-defaults-und-konstanten); den Modulzuschnitt der IAM-Artefakte legt die
Spezifikation fest ([`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix)), die Koordinaten des IAM-BOM
[`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation).

Entscheidungsdruck: Das Produkt kann als IAM-Server mit Bibliotheksanteil oder als Bibliothek mit wählbarer Remote-API
entworfen werden; davon hängt ab, welche Laufzeit ein Consumer mitbringen muss und gegen welches Artefakt die Abnahme
prüft.

## Entscheidung

Wir wählen **ein einbettbares IAM-/IGA-Library-Framework als primäres Produkt: IAM-/IGA-Fachmodule als eigene,
veröffentlichbare Maven-Libraries oberhalb des BLF-Kerns, Remote-API und verteilter Betrieb als weitere, wählbare
Kompositionen derselben Use Cases, die die Anwendung bildet**.

1. `open-iam` ist der Projekt- und Produktname; das primäre Produkt ist die einbettbare Library, kein IAM-Server
   ([`ARC-045`](../../../spec/architecture.md#arc-045--produkt--und-modulgrenze)).
2. IAM-/IGA-Fachmodule liegen oberhalb des BLF-Kerns; dessen Freiheit von IAM-Wissen legt
   [ADR-0008](./0008-generischer-framework-kern.md) fest. Abhängigkeiten verlaufen Anwendung → IAM → BLF, niemals BLF →
   IAM ([`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen),
   [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix)).
3. Das Framework läuft vollständig und serverlos in der JVM der Anwendung, die die Komposition bildet. Prozess,
   Lebenszyklus und Transaktionsgrenzen gibt das Framework nicht vor, es bezieht sie über seine Ports
   ([`ARC-046`](../../../spec/architecture.md#arc-046--einbettung-des-frameworks-in-der-anwendung),
   [`SPEC-099`](../../../spec/specification.md#spec-099--primärer-consumer-vertrag),
   [`SPEC-101`](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung)). Initialisiert wird es
   ausdrücklich ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)). Kein separater IAM-Server,
   Kubernetes, Messaging-Broker, Temporal, Spring, Micronaut oder Keycloak ist erforderlich.
4. Eine Komposition mit Remote-API (REST) oder verteiltem Betrieb steht der Anwendung frei, nutzt dieselben Use Cases
   und ist keine eigenständige Fachimplementierung und keine Lieferung des Frameworks
   ([`ARC-047`](../../../spec/architecture.md#arc-047--weitere-komposition-der-referenzanwendung),
   [`SPEC-102`](../../../spec/specification.md#spec-102--weitere-komposition-und-remote-api)). Der Nachweis bildet eine
   solche weitere Komposition in jedem Release; Parität und End-to-End-Tests sind Release-Gate.
5. Das IAM-BOM (`open-iam-bom`) und das BLF-BOM bleiben logisch getrennt
   ([`ARC-048`](../../../spec/architecture.md#arc-048--publikations--und-testgrenze),
   [`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation)). Das Gegenargument gegen mehrere BOMs
   ([ADR-0012](0012-maven-modularisierung-bom-versionierung.md), Option C) trägt hier nicht, weil beide BOMs disjunkte
   Koordinaten verwalten und das IAM-BOM die kompatible BLF-Versionsspanne nennt, statt BLF-Koordinaten selbst zu
   setzen; die Politik führt [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten)
   ([`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation)).
6. Kotlin- und Java-Consumer-Tests, ABI- und Dependency-Gates sind Freigabekriterien
   ([`SPEC-104`](../../../spec/specification.md#spec-104--api--abi--und-consumer-gates),
   [`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates)); die E2E-Parität gilt
   für beide Kompositionen des Nachweises
   ([`SPEC-105`](../../../spec/specification.md#spec-105--library-first-e2e-oracle),
   [`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)). Ein
   Consumer, der nur den BLF-Kern einbindet, belegt
   [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) nicht, weil
   die Anforderung an IAM-Modulen gemessen wird
   ([`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)).
7. Kundenspezifische Geschäftsregeln bleiben deklarativ im zentralen Catalog; es gibt keine beliebigen Skripte oder
   Plugins ([`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
   Out-of-Scope).

Keycloak als IdP oder Provisionierungsziel ist keine Voraussetzung der Nutzung
([ADR-0016](./0016-identity-provider-und-provisioning-connector-integration.md)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Server-First: IAM-Server als primäres Produkt, Einbettung als Sonderfall | Eine Laufzeit zum Betreiben und Aktualisieren; zentrale Durchsetzung von Richtlinien an einer Stelle | [`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) verlangen In-Process-Nutzung ohne IAM-Server; neben der Anwendung liefe eine zusätzliche Laufzeit mit eigenem Netzwerkzugriff, obwohl [`SPEC-099`](../../../spec/specification.md#spec-099--primärer-consumer-vertrag) den API-Einstieg ohne Netzwerkzugriff verlangt |
| B — IAM-Funktionen nur im BLF, ohne eigenes IAM-Modul-Set | Ein Modul-Set und ein BOM; keine Kompatibilitätsfrage zwischen BLF- und IAM-Version | Der domänenunabhängige Kern verlöre seine Wiederverwendbarkeit ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)); IAM-Typen im Kern widersprächen [ADR-0008](./0008-generischer-framework-kern.md), und im Classpath einer Anwendung anderer Domäne lägen IAM-Klassen |
| C — Sofortige Aufteilung in getrennte Repositories für BLF und IAM | Harte Repository-Grenze und unabhängige Release-Zyklen | Der gemeinsam getestete Release-Train ([`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)) müsste repositoryübergreifend koordiniert werden; eine Repository-Grenze im Modulzuschnitt ([`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen)) wäre teurer zu korrigieren als eine Modulgrenze |
| **D — Library-First: IAM-Libraries oberhalb des Kerns, Remote-API und verteilter Betrieb als weitere, wählbare Kompositionen der Anwendung, ein gemeinsamer Quellbaum** | Der Consumer bindet nur ein, was er braucht; die Abnahme läuft ohne Server ([`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)); weitere Kompositionen teilen die Use Cases und prüfen sich über dieselben Orakel | Zwei BOMs und zwei Kompatibilitätsachsen (BLF- und IAM-Version) sind zu pflegen; jede Port-Fähigkeit braucht eine lokale und eine Adapter-Ausprägung; das Framework liefert keinen Server und keine fertige Komposition für den Betrieb |

## Konsequenzen

- Positiv: IAM-Funktionen sind ohne eigene Laufzeit einbindbar; unbenutzte Module sind keine
  Pflichtabhängigkeit ([`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
  Boundary).
- Positiv: Die Abnahme der Library-Eigenschaften läuft an externen Kotlin- und Java-Consumern und an den
  Release-Artefakten, nicht an einem Server.
- Negativ: Wer einen betriebsfertigen IAM-Dienst erwartet, bekommt vom Framework nur die Bausteine und die Beschreibung
  der Komposition; eine Komposition mit Remote-API bildet die Anwendung
  ([`SPEC-102`](../../../spec/specification.md#spec-102--weitere-komposition-und-remote-api)).
- Negativ: Das BLF-BOM und das IAM-BOM sind getrennt zu versionieren; die gemeinsame Kompatibilitätspolitik führt
  [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten).
- Negativ: Jede neue Port-Fähigkeit des Kerns berührt IAM-Module und Adapter; die Consumer-, ABI- und Paritätsgates
  ([`SPEC-104`](../../../spec/specification.md#spec-104--api--abi--und-consumer-gates),
  [`SPEC-105`](../../../spec/specification.md#spec-105--library-first-e2e-oracle)) sind je Release zu pflegen.
- Folgepflicht: Group-ID, Basispaket und Veröffentlichung führt
  [`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten), die Versionierungs- und Kompatibilitätspolitik
  [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten)
  ([`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation)); die Gates nach
  [`SPEC-104`](../../../spec/specification.md#spec-104--api--abi--und-consumer-gates) prüfen gegen die jeweils letzte
  freigegebene Baseline.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Keine Rückkante BLF → IAM und keine technischen Pflichtadapter in den IAM-Kernmodulen und im BLF-Kern ([`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates), [`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e), `ARCH-NEG-09`) | `make architecture-check` |
| Consumer- und ABI-Gates | Kotlin- und Java-Consumer kompilieren gegen den Release-Kandidaten; öffentliche APIs und binäre Kompatibilität werden gegen Baselines geprüft ([`SPEC-104`](../../../spec/specification.md#spec-104--api--abi--und-consumer-gates)) | `make consumer-smoke`, `make api-compatibility-check` |
| E2E-Parität | IAM-Libraries sind in einer externen Consumer-Anwendung ohne IAM-Server nutzbar; die Basiskomposition und die weitere Komposition des Nachweises teilen dieselben Orakel ([`SPEC-105`](../../../spec/specification.md#spec-105--library-first-e2e-oracle), [`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- sich die Maven-Koordinaten, das Ziel-Repository oder die Versionierungs- und Kompatibilitätspolitik
  ([`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten),
  [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten),
  [`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation)) ändern: Die Änderung wird gegen diese
  ADR geprüft und bestätigt oder durch eine Folge-ADR ersetzt;
- eine Änderung des Modulzuschnitts ([`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen)) eine
  Rückkante BLF → IAM oder eine technische Pflichtabhängigkeit in den IAM-Kernmodulen erzwingt, die
  `make architecture-check` meldet;
- `make consumer-smoke` in einem Release eine Pflichtabhängigkeit (IAM-Server, Spring, Micronaut, Kafka, NATS,
  Kubernetes, Keycloak) im aufgelösten Baum der Module aus
  [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) meldet, die
  sich nur durch eine Komposition mit Remote-API vermeiden lässt;
- ein IAM-Anwendungsfall in der eingebundenen Nutzung und in einer weiteren Komposition nicht dieselben Orakel besteht
  ([`SPEC-105`](../../../spec/specification.md#spec-105--library-first-e2e-oracle)) und die Ursache im Zuschnitt der
  Use-Case-Ports liegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
