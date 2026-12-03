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
  zehn bestätigten Ereignisse erhalten. In S3 liefen beim Versand nur zwei Knoten (die beiden Halter); fällt der eine
  durch Stromausfall aus und der andere als Prozess, beide gleichzeitig, und starten der zurückgesetzte und der
  zurückliegende dritte Knoten, hat der Stream null Nachrichten; die Gegenprobe ohne Zurücksetzen behält zehn (S4).
- Nicht gefahren ist ein gemeinsamer Stromausfall mehrerer Knoten bei drei laufenden Knoten und ein Ausfall des
  zweiten Halters mit zeitlichem Abstand; [ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) führt den
  gleichzeitigen Ausfall der Knoten als Grenze. Diese ADR belegt für ihn nichts.

**Hingenommene Bedrohung** (`THR-058`, Verlust bestätigter Ereignisse): Der Stromausfall eines Knotens verliert die
noch nicht geschriebenen bestätigten Ereignisse dieses Knotens; fällt gleichzeitig der andere Halter aus, sind sie
verloren, obwohl der Server sie bestätigt hat (Beleg: S3).

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Stromausfall eines NATS-Knotens vor dem Schreiben bei gleichzeitigem Ausfall des anderen Halters | `ARC-104`, `ARC-105` | Verlangt den Ausfall beider Halter eines Ereignisses (zwei von drei Knoten) vor dem Aufholen, einen davon durch Stromausfall; der Betreiber bestimmt `sync_interval`; die Zusage von [ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) gilt dem Ausfall des Prozesses eines einzelnen Knotens | siehe Re-Evaluierungs-Trigger |

**Stufe und Weg nach [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates).**
Das Register führt das **inhärente** Risiko, das ohne Gegenmaßnahme: `THR-058` steht auf „Hoch“. Die Hinnahme dieser ADR
ist **keine Risikoakzeptanz** und ersetzt keine; sie hält fest, dass das Framework den Rest nicht beseitigt und warum
das tragbar ist. Das Lastenheft verlangt für eine Hoch-Zeile eine geprüfte Gegenmaßnahme oder eine befristete,
signierte Risikoakzeptanz des Security Owners (höchstens 90 Tage, einmal verlängerbar); ob `residualRisk` nach
bestandenem Fall hoch bleibt, entscheidet er nach
[`SPEC-039`](../../../spec/specification.md#spec-039--threat-record), und bleibt es hoch, blockiert das Release-Gate
([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess) Nr. 4). Diese ADR setzt weder Stufe
noch Datum noch Person. Träger: die Release-Zeile der Roadmap.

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
- Offen: Für `THR-058` (inhärent „Hoch“) setzt der Security Owner `residualRisk` herab oder führt eine befristete
  Risikoakzeptanz; bleibt es hoch, blockiert das Release-Gate. Träger: der Abschnitt „Stufe und Weg“ und die
  Release-Zeile der Roadmap.
- Folgepflicht: Die Betreiberanleitung nennt Schreibzeitpunkt, Folge und `sync_interval: always`.

## Fitness Function (falls maschinell prüfbar)

Keine: Die Prüfung der Einstellung ist nicht möglich; die Probe liegt als Beleg bei.

## Re-Evaluierungs-Trigger

- Ein Konto der Anwendung kann `sync_interval` lesen (Probe P2 unter [`belege/0058/`](belege/0058/README.md) liefert
  dann ein anderes Ergebnis); dann prüft der Adapter es.
- Ein Betrieb meldet ein bestätigtes, im Broker fehlendes Ereignis (Messgröße: ein Fall).
- Die Vorgabe von `sync_interval` oder das Bestätigungsverhalten ändert sich in einer neuen Hauptversion des Servers
  (diese ADR teilt den Trigger mit [ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md), deren
  Entscheidung sie für den Schreibzeitpunkt bei NATS präzisiert); wiederholt wird je Release P2 bis P5 mit der gepinnten
  Version des Servers.
- Ein Betreiber meldet den Verlust bestätigter Ereignisse bei einem Mehrfachausfall (gemeinsamer Stromausfall mehrerer
  Knoten oder Ausfall mit zeitlichem Abstand); beides ist nicht gefahren.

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
