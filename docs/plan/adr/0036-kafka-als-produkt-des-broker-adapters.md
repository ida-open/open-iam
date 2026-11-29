# ADR-0036: Kafka als Produkt eines Messaging-Adapters

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)

**Schärft:** [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-105`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-078`](../../../spec/spezifikation.md#spec-078--port-contract-fixture),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister),
[`SPEC-298`](../../../spec/spezifikation.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-429`](../../../spec/spezifikation.md#spec-429--messaging-port-vertrag-und-adapter),
[`SPEC-430`](../../../spec/spezifikation.md#spec-430--messaging-adapter-für-apache-kafka)

## Kontext

[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) verlangt in jedem Release
einen Messaging-Adapter für Kafka, daneben einen für NATS, ohne einen von beiden zu bevorzugen. Ports und Zustellvertrag
entscheidet [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md); der Kern kennt kein Produkt.
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Negative) und
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) schließen
aus, dass der Betrieb in einem JVM-Prozess an einen Broker gebunden wird.

Entscheidungsdruck: Zu entscheiden ist, wie der Kafka-Adapter den Vertrag erfüllt, insbesondere wann eine Nachricht als
bestätigt gilt und was Kafka von selbst verwerfen dürfte.

## Entscheidung

Wir wählen **Apache Kafka im einzeln einzubindenden Adapter `blf-messaging-kafka` mit Consumer-Gruppen je
Verbraucherrolle, Festschreiben des Offsets erst nach der Verarbeitung und vom Betreiber angelegten, geprüften Topics
ohne Verdichtung**.

1. **Ort.** Kafka-Clients stehen ausschließlich in `blf-messaging-kafka`. Kern, IAM-Domänenmodule und
   Application-Schicht importieren sie nicht
   ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln),
   [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)); der Adapter ist
   für keine Komposition Pflicht.
2. **Abbildung** ([`SPEC-430`](../../../spec/spezifikation.md#spec-430--messaging-adapter-für-apache-kafka)). Ein Ziel
   ist ein Topic, der Nachrichtenschlüssel der Schlüssel des Datensatzes; eine Reihenfolgezusage entsteht daraus nicht.
   Versendet wird mit Bestätigung aller synchronen Kopien und idempotentem Producer.
3. **Quittieren.** Ein Offset wird erst festgeschrieben, wenn diese und jede frühere Nachricht der Partition
   abschließend angenommen sind; sonst wird erneut gelesen.
4. **Topics.** Sie legt der Betreiber an; der Adapter prüft, dass sie weder verdichten noch vor der Aufbewahrungsfrist
   oder wegen ihrer Größe entfernen.
5. **Zugang.** Jeder Dienst authentisiert sich mit eigener Identität und ist per ACL auf seine Topics und Gruppen
   beschränkt ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister), `THR-008`).
6. **Eigener Adapter.** Ein Anwender kann nach
   [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) einen eigenen schreiben,
   mit dem öffentlichen Port und den Vertragsfällen des Testkits
   ([`SPEC-299`](../../../spec/spezifikation.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Offset nach der Verarbeitung, je Partition lückenlos (gewählt)** | Kein Verlust bei Abbruch oder Wiederholung; keine weiteren Topics | Eine dauerhaft scheiternde Nachricht hält ihre Partition auf; Wiederholungen lesen auch schon Verarbeitetes erneut |
| B — Selbsttätiges Festschreiben der Offsets | Kein Zustand im Adapter | Ein Abbruch nach dem Festschreiben und vor dem Commit verliert die Nachricht, entgegen [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| C — Scheiternde Nachrichten in Wiederholungs- oder Fehler-Topics verschieben | Spätere Nachrichten laufen weiter | Der Vertrag lässt kein selbsttätiges Verschieben unbestätigter Nachrichten zu ([`SPEC-429`](../../../spec/spezifikation.md#spec-429--messaging-port-vertrag-und-adapter)) |
| D — Verdichtete Topics je Objektkennung | Begrenzter Speicher | Verdichtung entfernte unverarbeitete Nachrichten mit gleichem Schlüssel |
| E — Kein Kafka-Adapter | Keine Client-Abhängigkeit | [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) verlangt ihn in jedem Release |

## Konsequenzen

- Positiv: Der Adapter erfüllt den Vertrag mit Mitteln, die allein in seinem Modul liegen.
- Negativ: Wer ihn einsetzt, betreibt einen Kafka-Cluster, in der Regel mit mindestens drei Brokern
  ([ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md)), samt Topics, Haltezeit der Offsets und mehreren
  Kopien auch des Topics der Offsets.
- Negativ: Laufen Offsets ab, liest eine Gruppe ab dem Anfang; das tragen nur idempotente Empfänger.
- Negativ: Die Prüfung der Topics braucht das Recht, ihre Konfiguration zu lesen.
- Folgepflicht: Die Lizenzen der Clients werden im Lizenz-Gate geprüft
  ([`SPEC-070`](../../../spec/spezifikation.md#spec-070--vulnerability-license-policy)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Kern, IAM-Domänenmodule und Application-Schicht importieren keine Kafka-Clients; sie stehen nur in `blf-messaging-kafka` ([`SPEC-061`](../../../spec/spezifikation.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/spezifikation.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Vertragsfälle | Der Adapter besteht `MSG-CT` gegen Kafka ([`SPEC-429`](../../../spec/spezifikation.md#spec-429--messaging-port-vertrag-und-adapter)) | `make contract-test` |
| E2E des Adapters | `MSG-E2E-001` bis `MSG-E2E-004` ([`SPEC-307`](../../../spec/spezifikation.md#spec-307--nachweis-je-baustein)) | `make e2e-distributed` |
| Smoke der Basiskomposition | Der Betrieb in einem JVM-Prozess startet und erholt sich nach Crash ohne Kafka ([`SPEC-037`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |
| E2E | `E2E-005`: Crash nach Commit, Wiederanlauf und Replay erzeugen über Kafka keine verlorene oder doppelte fachliche Wirkung ([`SPEC-085`](../../../spec/spezifikation.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Vertragsfall des Messaging-Ports nur mit einem Kafka-spezifischen Mittel bestehbar ist, das sich nicht im Adapter
  kapseln lässt (Messgröße: ein Fall);
- `E2E-005` bei ordnungsgemäß ausgeführtem Lauf eine verlorene oder doppelte fachliche Wirkung meldet, deren Ursache in
  der Zustellung über Kafka und nicht in einem Empfänger liegt;
- der Vergleichstest mit einem und zwei Workern
  ([`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) gegen die vereinbarten
  Zielwerte den Outbox-Relay oder die Partitionierung als Engpass ausweist;
- für die Hauptversion der Kafka-Clients keine Sicherheitskorrekturen mehr erscheinen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
