# ADR-0090: Bestätigte NATS-Ereignisse vor dem Schreiben auf den Datenträger hingenommen

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Claude Code

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md)

**Schärft:** [`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-104`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-105`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) prüft Einstellungen, nicht das Verhalten des
Brokers, und überlässt den Zeitpunkt des Schreibens auf den Datenträger dem Betreiber. Die Proben zeigen, wo das
Verhalten des Servers (NATS-Server 2.15.3, drei Kopien) die Zusage der Bestätigung begrenzt
([`belege/0058/`](belege/0058/README.md), P3, P4):

- Der Server bestätigt erst, wenn zwei Kopien das Ereignis haben, und allein ein Knoten ohne Lücke führt (P4, A und F).
- In der Vorgabe ruft kein Knoten vor der Bestätigung `fsync` auf (P3). Ein bestätigtes Ereignis liegt dann auf zwei
  Knoten im Zwischenspeicher des Betriebssystems.
- Ein Stromausfall ist in der Testumgebung nicht herstellbar. P4 bildet den schlimmsten Fall nach: Der Datenträger
  eines Knotens trägt den Stand vor dem Versand (S1 bis S3). Fällt ein Folgender oder der Führende so aus, bleiben alle
  zehn bestätigten Ereignisse erhalten. Fällt danach der andere Halter der Ereignisse als Prozess aus, bevor der erste
  wieder aufgeschlossen hat, und bilden der zurückgesetzte und der zurückliegende Knoten die Mehrheit, hat der Stream
  nach dem Start null Nachrichten; die Gegenprobe ohne Zurücksetzen behält zehn (S4).

**Hingenommene Bedrohung** (`THR-058`, Verlust bestätigter Ereignisse): Der Stromausfall eines Knotens verliert die
noch nicht geschriebenen bestätigten Ereignisse dieses Knotens; kommt ein zweiter Ausfall hinzu, bevor der Knoten
aufgeschlossen hat, sind sie verloren, obwohl der Server sie bestätigt hat.

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Stromausfall eines NATS-Knotens vor dem Schreiben, danach Ausfall des anderen Halters vor dem Aufschließen | `ARC-104`, `ARC-105` | Zwei unabhängige Ausfälle in kurzer Folge; der Betreiber bestimmt `sync_interval`; die Zusage von [ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) gilt dem Ausfall eines Knotens | siehe Re-Evaluierungs-Trigger |

## Entscheidung

Wir wählen **die Bedrohung hinzunehmen und dem Betreiber den Schreibzeitpunkt zu überlassen**: Das Framework prüft
`sync_interval` nicht (ein Konto der Anwendung liest es nicht, P2 unter [`belege/0058/`](belege/0058/README.md)), die
Betreiberanleitung nennt die Folge und die Einstellung `sync_interval: always`.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Hinnehmen, Betreiberpflicht und Anleitung (gewählt)** | Keine Kosten je Versand; der Betreiber wählt Sicherheit gegen Durchsatz | Der Verlust bleibt möglich und unsichtbar, solange der Betreiber nichts einstellt |
| B — `sync_interval: always` vom Framework verlangen | Schließt die Lücke beim Stromausfall eines Knotens | Das Framework kann es nicht prüfen; die Datei des Streams selbst wird auch dann vor der Bestätigung nicht synchronisiert (P3) |
| C — Verlust erkennen und die Outbox länger halten | Ein verlorenes Ereignis würde erneut versandt | Das Framework erkennt den Verlust im Broker nicht; die Outbox führt ein bestätigtes Ereignis als versandt ([ADR-0006](0006-transaktionale-outbox.md)) |

## Konsequenzen

- Positiv: Kein neuer Zustand in der Outbox und keine Prüfung, die der Server nicht beantwortet.
- Negativ: Ein verlorenes bestätigtes Ereignis fällt nicht auf; die Instanz wartet auf ein Ereignis, das nie eintrifft.
- Folgepflicht: Die Betreiberanleitung nennt Schreibzeitpunkt, Folge und `sync_interval: always`.

## Fitness Function (falls maschinell prüfbar)

Keine: Die Prüfung der Einstellung ist nicht möglich; die Probe liegt als Beleg bei.

## Re-Evaluierungs-Trigger

- Ein Konto der Anwendung kann `sync_interval` lesen (Probe P2 unter [`belege/0058/`](belege/0058/README.md) liefert
  dann ein anderes Ergebnis); dann prüft der Adapter es.
- Ein Betrieb meldet ein bestätigtes, im Broker fehlendes Ereignis (Messgröße: ein Fall).
- Die Vorgabe von `sync_interval` oder das Bestätigungsverhalten ändert sich in einer neuen Hauptversion des Servers.

## Belege

[`belege/0058/`](belege/0058/README.md), P3 und P4.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
