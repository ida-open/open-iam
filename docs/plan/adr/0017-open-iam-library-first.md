# ADR-0017: Open IAM als Library-First IAM-/IGA-Framework

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[`LH-QA-26`](../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[ADR-0007](0007-deploymentunabhängige-runtime.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0012](0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md)

**Schärft:** [`ARC-045`](../../../spec/architecture.md#arc-045--produkt--und-modulgrenze),
[`ARC-046`](../../../spec/architecture.md#arc-046--embedded-komposition-in-der-anwendung),
[`ARC-047`](../../../spec/architecture.md#arc-047--server-und-distributed-als-kompositionen),
[`ARC-048`](../../../spec/architecture.md#arc-048--publikations--und-testgrenze),
[`SPEC-099`](../../../spec/spezifikation.md#spec-099--primärer-consumer-vertrag),
[`SPEC-100`](../../../spec/spezifikation.md#spec-100--iam-modulgrenzen),
[`SPEC-101`](../../../spec/spezifikation.md#spec-101--embedded-bootstrap),
[`SPEC-102`](../../../spec/spezifikation.md#spec-102--optionale-server-distributed-komposition),
[`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation),
[`SPEC-104`](../../../spec/spezifikation.md#spec-104--api--abi--und-consumer-gates),
[`SPEC-105`](../../../spec/spezifikation.md#spec-105--library-first-e2e-oracle),
[`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates),
[`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix),
[`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e),
[`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-200`](../../../spec/spezifikation.md#3-defaults-und-konstanten)

## Kontext

[`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) verlangt, dass die
IAM-/IGA-Module als veröffentlichte Maven-Artefakte in Kotlin-/Java-Anwendungen einbindbar und über typisierte
In-Process-APIs ohne separaten IAM-Server nutzbar sind;
[`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) verlangt
eine öffentliche, versionierte API, die embedded und über weitere Kompositionen nutzbar ist, auch für Java-Consumer.
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) schließt für
IAM-API, Identity und Access sowie die Embedded Runtime einen IAM-Server, Spring, Kafka, Kubernetes und Keycloak als
Pflichtabhängigkeit aus, und
[`LH-QA-26`](../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität) verlangt
die Prüfung von IAM-BOM, POMs, ABI-Baselines, SBOM, Provenienz und Parität an den tatsächlichen Release-Artefakten.

Die Komposition (Embedded Runtime, Distributed Runtime, Server) bildet die Anwendung; die Referenzanwendung bildet die
Embedded Runtime in jedem Release und weitere Kompositionen optional ([Zweck und
Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich),
[Glossar](../../../spec/lastenheft.md#6-glossar)); der generische BLF-Kern und beide Betriebsmodelle bleiben erhalten
([ADR-0007](./0007-deploymentunabhängige-runtime.md), [ADR-0008](./0008-generischer-framework-kern.md)). Group-ID,
Basispaket und Veröffentlichungsweg führt [`SPEC-201`](../../../spec/spezifikation.md#3-defaults-und-konstanten), die
Versionierungs- und Kompatibilitätspolitik einschließlich Kotlin-/JDK-Supportmatrix
[`SPEC-200`](../../../spec/spezifikation.md#3-defaults-und-konstanten) und
[`SPEC-199`](../../../spec/spezifikation.md#3-defaults-und-konstanten); das Web-Framework der Referenzanwendung legt
[`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 1 fest. Den
Modulzuschnitt der IAM-Artefakte führt die Spezifikation als Kandidatenstand
([`SPEC-100`](../../../spec/spezifikation.md#spec-100--iam-modulgrenzen),
[`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix)), die Koordinaten des IAM-BOM
[`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation).

Entscheidungsdruck: Das Produkt kann als IAM-Server mit Bibliotheksanteil oder als Bibliothek mit optionalem Server
entworfen werden; davon hängt ab, welche Laufzeit ein Consumer mitbringen muss und gegen welches Artefakt die Abnahme
prüft.

## Entscheidung

Wir wählen **ein einbettbares IAM-/IGA-Library-Framework als primäres Produkt: IAM-/IGA-Fachmodule als eigene,
veröffentlichbare Maven-Libraries oberhalb des BLF-Kerns, Server und Distributed Runtime als optionale weitere
Kompositionen derselben Use Cases, die die Anwendung bildet**.

1. `open-iam` ist der Projekt- und Produktname; das primäre Produkt ist die einbettbare Library, kein IAM-Server
   ([`ARC-045`](../../../spec/architecture.md#arc-045--produkt--und-modulgrenze)).
2. IAM-/IGA-Fachmodule liegen oberhalb des BLF-Kerns; dessen Freiheit von IAM-Wissen legt
   [ADR-0008](./0008-generischer-framework-kern.md) fest. Abhängigkeiten verlaufen Anwendung → IAM → BLF, niemals BLF →
   IAM ([`SPEC-100`](../../../spec/spezifikation.md#spec-100--iam-modulgrenzen),
   [`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix)).
3. Die Embedded Runtime ist ein vollständiges, serverloses JVM-Betriebsmodell, das die Anwendung bildet; die
   Referenzanwendung bildet sie in jedem Release. Prozess, Lebenszyklus und Transaktionsgrenzen gibt das Framework
   nicht vor, es bezieht sie über seine Ports
   ([`ARC-046`](../../../spec/architecture.md#arc-046--embedded-komposition-in-der-anwendung),
   [`SPEC-099`](../../../spec/spezifikation.md#spec-099--primärer-consumer-vertrag),
   [`SPEC-101`](../../../spec/spezifikation.md#spec-101--embedded-bootstrap)). Kein separater IAM-Server, Kubernetes,
   Kafka, Temporal, Spring oder Keycloak ist erforderlich.
4. Server-/REST- und Distributed-Runtime sind optionale Kompositionen derselben Use Cases, keine
   eigenständige Fachimplementierung und keine Lieferung des Frameworks
   ([`ARC-047`](../../../spec/architecture.md#arc-047--server-und-distributed-als-kompositionen),
   [`SPEC-102`](../../../spec/spezifikation.md#spec-102--optionale-server-distributed-komposition)). Für jede
   weitere Komposition der Referenzanwendung gelten Parität und Dual-Runtime-E2E als Release-Gate; wann die Läufe gegen
   eine weitere Komposition entfallen und wie der Bericht das ausweist, legt
   [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3 fest.
5. Das IAM-BOM (`open-iam-bom`) und das BLF-BOM bleiben logisch getrennt
   ([`ARC-048`](../../../spec/architecture.md#arc-048--publikations--und-testgrenze),
   [`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation)). Das Gegenargument gegen mehrere BOMs
   ([ADR-0012](0012-maven-modularisierung-bom-versionierung.md), Option C) trägt hier nicht, weil beide BOMs disjunkte
   Koordinaten verwalten und das IAM-BOM die kompatible BLF-Versionsspanne nennt, statt BLF-Koordinaten selbst zu
   setzen; die Politik führt [`SPEC-200`](../../../spec/spezifikation.md#3-defaults-und-konstanten)
   ([`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation)).
6. Kotlin- und Java-Consumer-Tests, ABI- und Dependency-Gates sind Freigabekriterien
   ([`SPEC-104`](../../../spec/spezifikation.md#spec-104--api--abi--und-consumer-gates),
   [`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates)); die E2E-Parität gilt
   für jede gebildete Komposition der Referenzanwendung
   ([`SPEC-105`](../../../spec/spezifikation.md#spec-105--library-first-e2e-oracle),
   [`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)). Ein
   Consumer, der nur den BLF-Kern einbindet, belegt
   [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) nicht, weil
   die Anforderung an IAM-Modulen gemessen wird
   ([`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)).
7. Kundenspezifische Geschäftsregeln bleiben deklarativ im zentralen Catalog; es gibt keine beliebigen Skripte oder
   Plugins ([`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
   Out-of-Scope).

Keycloak ist ein optionaler IdP bzw. Provisionierungsziel und keine Voraussetzung
([ADR-0016](./0016-identity-provider-und-provisioning-connector-integration.md)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Server-First: IAM-Server als primäres Produkt, Embedded als Sonderfall | Eine Laufzeit zum Betreiben und Aktualisieren; zentrale Durchsetzung von Richtlinien an einer Stelle | [`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) verlangen In-Process-Nutzung ohne IAM-Server; neben der Anwendung liefe eine zusätzliche Laufzeit mit eigenem Netzwerkzugriff, obwohl [`SPEC-099`](../../../spec/spezifikation.md#spec-099--primärer-consumer-vertrag) den API-Einstieg ohne Netzwerkzugriff verlangt |
| B — IAM-Funktionen nur im BLF, ohne eigenes IAM-Modul-Set | Ein Modul-Set und ein BOM; keine Kompatibilitätsfrage zwischen BLF- und IAM-Version | Der domänenunabhängige Kern verlöre seine Wiederverwendbarkeit ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)); IAM-Typen im Kern widersprächen [ADR-0008](./0008-generischer-framework-kern.md), und im Classpath einer Anwendung anderer Domäne lägen IAM-Klassen |
| C — Sofortige Aufteilung in getrennte Repositories für BLF und IAM | Harte Repository-Grenze und unabhängige Release-Zyklen | Der gemeinsam getestete Release-Train ([`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)) müsste repositoryübergreifend koordiniert werden; der Modulzuschnitt ist noch Kandidatenstand ([`SPEC-100`](../../../spec/spezifikation.md#spec-100--iam-modulgrenzen)), und eine Repository-Grenze wäre teurer zu korrigieren als eine Modulgrenze |
| **D — Library-First: IAM-Libraries oberhalb des Kerns, Server und Distributed Runtime als optionale weitere Kompositionen der Anwendung, ein gemeinsamer Quellbaum** | Der Consumer bindet nur ein, was er braucht; die Abnahme läuft ohne Server ([`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e)); Server und Distributed Runtime teilen die Use Cases und prüfen sich über dieselben Orakel | Zwei BOMs und zwei Kompatibilitätsachsen (BLF- und IAM-Version) sind zu pflegen; jede Port-Fähigkeit braucht Embedded- und Adapter-Ausprägung; das Framework liefert keinen Server und keine fertige Komposition für den Betrieb |

## Konsequenzen

- Positiv: IAM-Funktionen sind ohne eigene Laufzeit einbindbar; unbenutzte Module sind keine
  Pflichtabhängigkeit ([`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
  Boundary).
- Positiv: Die Abnahme der Library-Eigenschaften läuft an externen Kotlin- und Java-Consumern und an den
  Release-Artefakten, nicht an einem Server.
- Negativ: Wer einen betriebsfertigen IAM-Dienst erwartet, bekommt vom Framework nur die Bausteine und die
  Beschreibung der Komposition; eine Server-Komposition bildet die Anwendung, und die Referenzanwendung bildet sie
  optional ([`SPEC-102`](../../../spec/spezifikation.md#spec-102--optionale-server-distributed-komposition)). Welche
  Kompositionen ein Release bildet, zeigt sein Release-Manifest
  ([`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung)).
- Negativ: Das BLF-BOM und das IAM-BOM sind getrennt zu versionieren; die gemeinsame Kompatibilitätspolitik führt
  [`SPEC-200`](../../../spec/spezifikation.md#3-defaults-und-konstanten).
- Negativ: Jede neue Port-Fähigkeit des Kerns berührt IAM-Module und Adapter; die Consumer-, ABI- und Paritätsgates
  ([`SPEC-104`](../../../spec/spezifikation.md#spec-104--api--abi--und-consumer-gates),
  [`SPEC-105`](../../../spec/spezifikation.md#spec-105--library-first-e2e-oracle)) sind je Release zu pflegen.
- Folgepflicht: Group-ID, Basispaket und Veröffentlichung führt
  [`SPEC-201`](../../../spec/spezifikation.md#3-defaults-und-konstanten), die Versionierungs- und Kompatibilitätspolitik
  [`SPEC-200`](../../../spec/spezifikation.md#3-defaults-und-konstanten)
  ([`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation)); die Gates nach
  [`SPEC-104`](../../../spec/spezifikation.md#spec-104--api--abi--und-consumer-gates) prüfen gegen die jeweils letzte
  freigegebene Baseline.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Keine Rückkante BLF → IAM und keine technischen Pflichtadapter in den IAM-Kernmodulen ([`SPEC-106`](../../../spec/spezifikation.md#spec-106--dependency--sbom--und-security-gates), [`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e), `ARCH-NEG-09`) | `make architecture-check` |
| Consumer- und ABI-Gates | Kotlin- und Java-Consumer kompilieren gegen den Release-Kandidaten; öffentliche APIs und binäre Kompatibilität werden gegen Baselines geprüft ([`SPEC-104`](../../../spec/spezifikation.md#spec-104--api--abi--und-consumer-gates)) | `make consumer-smoke`, `make api-compatibility-check` |
| E2E-Parität | IAM-Libraries sind in einer externen Consumer-Anwendung ohne IAM-Server nutzbar; Embedded und jede weitere Komposition der Referenzanwendung teilen dieselben Orakel ([`SPEC-105`](../../../spec/spezifikation.md#spec-105--library-first-e2e-oracle), [`SPEC-118`](../../../spec/spezifikation.md#spec-118--library-first-verifikation-und-iam-consumer-e2e), [`SPEC-121`](../../../spec/spezifikation.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 3) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- sich die Maven-Koordinaten, das Ziel-Repository oder die Versionierungs- und Kompatibilitätspolitik
  ([`SPEC-201`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
  [`SPEC-200`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
  [`SPEC-103`](../../../spec/spezifikation.md#spec-103--iam-bom-und-publikation)) ändern: Die Änderung wird gegen diese
  ADR geprüft und bestätigt oder durch eine Folge-ADR ersetzt;
- eine Änderung des Modulzuschnitts ([`SPEC-100`](../../../spec/spezifikation.md#spec-100--iam-modulgrenzen)) eine
  Rückkante BLF → IAM oder eine technische Pflichtabhängigkeit in den IAM-Kernmodulen erzwingt, die
  `make architecture-check` meldet;
- `make consumer-smoke` in einem Release eine Pflichtabhängigkeit (IAM-Server, Spring, Kafka, Kubernetes, Keycloak) im
  aufgelösten Baum der Module aus
  [`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) meldet, die
  sich nur durch eine Server-Komposition vermeiden lässt;
- ein IAM-Anwendungsfall embedded und in einer Server-Komposition nicht dieselben Orakel besteht
  ([`SPEC-105`](../../../spec/spezifikation.md#spec-105--library-first-e2e-oracle)) und die Ursache im Zuschnitt der
  Use-Case-Ports liegt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
