# ADR-0058: Dauerhaftigkeit versandter Ereignisse im Messaging-Broker

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0006](0006-transaktionale-outbox.md),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-104`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-105`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-106`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter),
[`SPEC-430`](../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka),
[`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats)

## Kontext

[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) verlangt, dass ein versandtes
Ereignis den Ausfall eines Broker-Knotens übersteht. Die Outbox ([ADR-0006](0006-transaktionale-outbox.md)) führt ein
bestätigtes Ereignis als versandt und sendet es nicht erneut; bis zur Verarbeitung hält allein der Broker den Inhalt.
Der Prüfwert in der Zeile ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)) stellt ihn nicht wieder her.

Entscheidungsdruck: In den Proben legten beide Broker ein Ziel ohne weitere Angabe mit einer einzigen Kopie an. Der
Versand wird dort bestätigt, und der Ausfall des einen Knotens zeigt den Verlust erst, wenn er eingetreten ist.

## Entscheidung

Wir wählen **feste Mindestbedingungen an den Broker, die jeder Adapter prüft, mit der ausdrücklichen, begründeten
Abweichung als einzigem Ausweg**.

1. **Bedingungen** ([`SPEC-429` Nr. 12](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter)).
   Sie sind produktneutral am Port beschrieben und nicht konfigurierbar; welche Einstellungen sie tragen, steht beim
   Adapter ([`SPEC-430`](../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka),
   [`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats)).
2. **Prüfung.** Der Port hat dafür eine eigene Prüfoperation. Sie läuft bei der Initialisierung
   ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)); bei nicht erreichbarem Broker wird sie
   nachgeholt, und bis dahin wird nichts versandt. Was sich nicht prüfen lässt, gilt als nicht erfüllt.
3. **Abweichung.** Allein ausdrücklich, begründet und für die ganze Installation, bei jeder Initialisierung gemeldet
   und im Audit der Installation erfasst. Auch ein eigener Adapter weicht nur so ab.
4. **Grenze der Prüfung.** Geprüft werden Einstellungen, nicht das Verhalten des Brokers. Der Zeitpunkt des Schreibens
   auf den Datenträger und die Kopien eines Zustellstands, den nicht der Adapter anlegt, bleiben Aufgabe des
   Betreibers.
5. **Keine Anlage.** Die Ziele legt weiter der Betreiber an ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Feste Bedingungen mit Prüfung und ausdrücklicher Abweichung (gewählt)** | Sicher ohne Zutun; wer abweicht, tut es sichtbar | Ein geeigneter Betrieb braucht in der Regel drei Knoten und ein Leserecht auf die Ziele; auch die Entwicklung mit einem Knoten erklärt die Abweichung |
| B — Absicherung allein beim Betreiber | Keine Prüfung, keine zusätzlichen Rechte | Eine Konfiguration mit einer Kopie bleibt ohne Zeichen; widerspricht [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) |
| C — Zusätzlich das Schreiben auf den Datenträger vor der Bestätigung verlangen | Schützt auch beim Ausfall von Knoten, die noch nichts geschrieben hätten, auch gleichzeitig | Kostet je Versand Zeit; bei NATS liest ein Konto der Anwendung die Einstellung nicht, die Bedingung wäre dort nicht prüfbar |
| D — Konfigurierbare Mindestwerte | Passt zu kleineren Aufbauten | Ein niedriger Wert sieht wie erfüllt aus und erscheint in keiner Meldung |
| E — Zusätzlich die Kopien des Zustellstands prüfen (Kafka: Topic der Offsets) | Eine Fehleinstellung fällt vor dem Ausfall auf | Recht auf ein internes Topic; das Topic entsteht erst mit dem ersten Lesen, die Prüfung käme verspätet; die Folge ist ein Stillstand, kein Verlust der Ereignisse |

## Konsequenzen

- Positiv: Fällt der Prozess eines einzelnen Knotens aus, bleibt ein bestätigtes Ereignis bei eingehaltenen Zusagen des
  Brokers auf den übrigen Kopien erhalten.
- Positiv: Wer mit schwächeren Einstellungen arbeitet, sieht das in jedem Bericht der Initialisierung und im Audit.
- Negativ: Bei gleichzeitigem Ausfall der Knoten oder Verlust ihrer Datenträger gehen bestätigte Ereignisse verloren;
  hält der Broker seine Zusagen nicht ein oder bestätigt er vor dem Schreiben auf den Datenträger, kann das auch der
  Ausfall einzelner Knoten bewirken.
- Negativ: Mit zu wenigen verfügbaren Knoten steht der Versand; die Outbox wächst, bis er wieder gelingt.
- Negativ: Eine spätere Änderung der Einstellungen erkennt erst die nächste Initialisierung.
- Negativ: Liegt der Zustellstand auf einem einzigen Knoten, hält dessen Ausfall die Zustellung an.
- Folgepflicht: Die Nachweise nach
  [`SPEC-430`](../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka) und
  [`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats) sind vor der Umsetzung zu belegen.
- Folgepflicht: Die Betreiberanleitung nennt Schreibzeitpunkt, Zustellstand und die nötigen Rechte.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Eine von Hand erzwungene unsaubere Führungswahl verwirft bestätigte Ereignisse, ohne dass das System es erkennt (`THR-058`) | `ARC-105` | Sie ist eine ausdrückliche Handlung am Broker; die Betreiberanleitung verlangt, sie nicht auszuführen | ein Broker eine solche Wahl lesbar macht |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Vertragsfälle | `MSG-CT` a) bis e) je Adapter ([`SPEC-429` Nr. 11](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter)) | `make contract-test` |
| E2E je Adapter | `MSG-E2E-005` bis `MSG-E2E-008` ([`SPEC-307`](../../../spec/specification.md#spec-307--nachweis-je-baustein)) | `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Lauf ein bestätigtes Ereignis zeigt, das beim Ausfall eines einzelnen Knotens eines geeigneten Brokers verloren
  geht (Messgröße: ein Fall);
- ein Broker eines mitgelieferten Adapters eine der Bedingungen nicht mehr prüfen lässt;
- ein Konto der Anwendung den Schreibzeitpunkt lesen kann; dann ist Option C neu abzuwägen;
- ein weiterer Adapter verlangt wird, dessen Broker die Bedingungen nicht erfüllen kann;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Belege

[`belege/0058/`](belege/0058/README.md): Vorgaben, Rechte und Ausfälle bei Kafka und NATS sowie die Schreib- und
`fsync`-Aufrufe von NATS bei drei Kopien (P1 bis P3); P4 bis P6 (2026-12-03): Bestätigung und Führung bei
NATS, die Nachbildung eines Stromausfalls und die Nachweise nach den beiden Adaptern mit den Clients.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
