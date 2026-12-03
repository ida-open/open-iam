# ADR-0056: Ausdrückliche Initialisierung und Integrationen für Anwendungsframeworks

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[ADR-0007](0007-deploymentunabhaengiges-framework.md), [ADR-0012](0012-maven-modularisierung-bom-versionierung.md),
[ADR-0017](0017-open-iam-library-first.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)

**Schärft:** [`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-046`](../../../spec/architecture.md#arc-046--einbettung-des-frameworks-in-der-anwendung),
[`ARC-103`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-107`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-108`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-09.a`](../../../spec/specification.md#lh-fa-09a--framework-als-eingebundene-bibliothek),
[`SPEC-099`](../../../spec/specification.md#spec-099--primärer-consumer-vertrag),
[`SPEC-101`](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-432`](../../../spec/specification.md#spec-432--integrationen-für-spring-boot-und-micronaut),
[`SPEC-434`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

Das Framework besteht aus Bibliotheken und startet nicht selbst
([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).
Bevor Anfragen bedient werden, sind die Ports zu prüfen, die Ablage außerhalb der Datenhaltung anzuwenden und offene
Aufträge wieder aufzunehmen. Die Komposition bildet die Anwendung
([ADR-0007](0007-deploymentunabhaengiges-framework.md)).
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) und b) verlangen Integrationen
für Spring Boot und Micronaut, die beide optional und nicht bevorzugt sind; das Framework ist ohne jede nutzbar.

Entscheidungsdruck: Ohne festen Zeitpunkt kann ein Aufruf einen zurückgesetzten Stand lesen, bevor Löschungen erneut
angewendet sind, oder ein Worker arbeiten, bevor ein Pflichtvertrag geprüft ist.

## Entscheidung

Wir wählen **genau eine ausdrückliche Initialisierung über den Driving Port `FrameworkLifecycle`, vor der jeder
Anwendungsfall abweist, und je ein optionales Integrationsmodul für Spring Boot und für Micronaut, das sie selbst
aufruft**.

1. **Ausdrücklicher Aufruf.** Weder Konstruktion noch Verdrahtung initialisieren. Bis zum Zustand `READY` weist jede
   Operation jedes anderen Driving Ports ab, vor jeder anderen Prüfung und ohne Wirkung, und kein Worker oder Consumer
   läuft; die Driving Ports prüfen das selbst.
2. **Feste Reihenfolge** ([`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten)): Ports
   und Konfiguration, Typen, Verbindungen, die Schritte eines angegebenen Restores, die Einstellungen der Installation,
   die Ablage, dann `READY` und das Aufnehmen der offenen Arbeit. Module und Adapter nehmen über einen Vertrag teil,
   sodass der Kern kein IAM-Modul kennt.
3. **Was erreichbar sein muss.** Datenhaltung und Ablage ja. Ein nicht erreichbarer Broker oder eine nicht erreichbare
   Workflow-Engine lässt die Initialisierung nicht scheitern; der Bericht nennt sie, und Verbindung und Prüfung werden
   nachgeholt.
4. **Fehler.** Er nennt Code und Gegenstand, nichts wird bedient, und dieselbe Komposition darf erneut aufrufen; die
   Schritte sind idempotent. Das Framework wiederholt nicht selbst und beendet den Prozess nicht.
5. **Restore vom Betreiber.** Dass die Datenhaltung zurückgesetzt wurde, nennt er mit der Anfrage; das Framework erkennt
   es nicht selbst ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)).
6. **Integrationen**
   ([`SPEC-432`](../../../spec/specification.md#spec-432--integrationen-für-spring-boot-und-micronaut)).
   `blf-spring-boot-starter` und `blf-micronaut` bilden `FrameworkLifecycle` aus den von der Anwendung bereitgestellten
   Ports, reichen die Konfiguration durch und rufen Initialisierung und Abschalten selbst auf. Sie binden keinen
   Adapter, enthalten keine Fachlogik und sind keine Komposition.

## Verglichene Alternativen

Für die Initialisierung:

| Option | Pro | Contra |
|---|---|---|
| **A — Ein ausdrücklicher Aufruf, davor Abweisung (gewählt)** | Reihenfolge und Fehler stehen an einer Stelle und in jeder Komposition gleich; Wiederholen ist möglich | Die Komposition muss aufrufen; jeder Driving Port prüft den Zustand |
| B — Beim ersten Anwendungsfall initialisieren | Kein Aufruf nötig | Fehler zeigen sich erst bei Anfragen; ohne Anfrage läuft keine offene Arbeit; gleichzeitige erste Aufrufe |
| C — Beim Konstruieren bzw. Verdrahten | Ein fertiges Objekt ist bereit | Verdrahten hätte Wirkung auf Datenhaltung und Broker, ein Wiederholen verlangte neue Objekte, und der Zeitpunkt hinge am Verdrahtungsrahmen |
| D — Jedes Modul initialisiert sich selbst | Keine zentrale Stelle | Ablage und Restore wären nicht vor allem anderen angewendet |

Zu nicht erreichbarem Broker oder nicht erreichbarer Workflow-Engine:

| Option | Pro | Contra |
|---|---|---|
| **A — Initialisierung gelingt, Verbindung wird nachgeholt (gewählt)** | Ein Ausfall des Brokers verhindert keine Instanz; Outbox und Instanzen warten | Eine ungeeignete Konfiguration zeigt sich dann erst nach `READY` im Log |
| B — Initialisierung scheitert | Jede Fehlkonfiguration fällt vor dem Betrieb auf | Alle Neustarts hingen am Broker, obwohl die Mutationen ihn nicht brauchen |
| C — Verbindungen erst beim ersten Gebrauch prüfen | Kein Aufwand beim Initialisieren | Auch ein erreichbarer, falsch konfigurierter Broker fiele erst im Betrieb auf |

Für die Integrationen:

| Option | Pro | Contra |
|---|---|---|
| **A — Je ein dünnes Modul für Spring Boot und Micronaut (gewählt)** | Wer eines davon nutzt, vergisst den Aufruf nicht; ohne sie bleibt das Framework frei davon | Zwei Module je Release zu pflegen, je eine unterstützte Hauptversion; zu Micronaut sind Prüfungen offen |
| B — Nur eine Integration | Halber Aufwand | Widerspricht [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) und b) |
| C — Keine Integration, jede Anwendung verdrahtet selbst | Keine Fremdabhängigkeit | [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) verlangt beide |
| D — Integrationen, die Adapter mitbinden und eine fertige Komposition liefern | Wenig Verdrahtung | Das Framework legte Adapter und Produkte fest; eine Komposition liefert es nicht ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)) |

## Konsequenzen

- Positiv: Vor der Initialisierung einer Instanz wirkt in ihr kein Anwendungsfall; die genannten Grenzen unten bleiben.
- Negativ: Ist die Ablage nicht lesbar, bedient eine neu gestartete Instanz nichts.
- Negativ: Ohne Restore-Angabe wird die Ablage dennoch angewendet, aber keine Lücke des Audits erfasst, nichts Offenes
  verworfen und kein zeitgesteuerter Übergang aufgeschoben
  ([`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 6); eine Instanz ohne
  Angabe kann bedienen, bevor eine andere diese Schritte beendet hat.
- Negativ: Bei Aufteilung auf mehrere Prozesse wartet keiner auf das, was allein ein anderer anwendet.
- Folgepflicht: Ein neuer Driving Port prüft den Zustand; die Nachweise zu Micronaut und zu den
  Laufzeitversionen ([`SPEC-432`](../../../spec/specification.md#spec-432--integrationen-für-spring-boot-und-micronaut))
  sind vor der Umsetzung zu belegen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-028` (Initialisierung und Abschalten) ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| E2E je Integration | `START-E2E-001` bis `START-E2E-004` an je einem Testaufbau ([`SPEC-307`](../../../spec/specification.md#spec-307--nachweis-je-baustein)) | `make e2e-embedded` |
| Security-Negativtest | `SEC-70` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Abhängigkeitsprüfung | Kein Artefakt von Spring oder Micronaut und kein Integrationsmodul ist Pflichtabhängigkeit der IAM-Module ([`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates)) | `make dependency-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Integration einen Fehler der Initialisierung nicht in den Abbruch ihres Starts übersetzen kann;
- eine Operation vor `READY` oder nach dem Abschalten wirkt (Messgröße: ein Fall);
- die Dauer der Initialisierung durch das Anwenden der Ablage das Recovery Time Objective von
  [`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) verfehlt;
- das Lastenheft eine weitere Integration oder eine Komposition als Lieferung verlangt.

## Belege

[`belege/0057/`](belege/0057/README.md), P2: Startereignis, Fehlerweg und Kotlin-Verarbeitung von Micronaut 5.2.26.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
