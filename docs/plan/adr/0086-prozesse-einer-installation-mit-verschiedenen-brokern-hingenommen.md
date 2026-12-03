# ADR-0086: Prozesse einer Installation mit verschiedenen Brokern: Pflicht des Betreibers, nicht geprüft

**Status:** Accepted

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)

**Schärft:** [`ARC-104`](../../../spec/architecture.md#arc-104),
[`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter),
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Grenze ist der Broker ([`ARC-104`](../../../spec/architecture.md#arc-104), Vertrauensgrenze `TB-06`). Die
Spezifikation legt fest, dass ein Prozess höchstens einen Messaging-Adapter bindet und alle Prozesse einer Installation
denselben Broker verwenden ([`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter)
Nr. 1); das Framework vergleicht das nicht. Das Lastenheft nennt Kafka und NATS als Adapter, von denen keiner bevorzugt
ist ([`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) b)); dass eine Installation
beide gleichzeitig nutzt, sagt es nicht.

**Bedrohung `THR-082` (Register,
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)).** Binden zwei Prozesse einer Installation
verschiedene Broker, etwa Kafka und NATS oder zwei Cluster, geht eine Zeile der Outbox an den Broker des Prozesses, der
sie zuerst bestätigt bekommt (`sentAt` entsteht mit der ersten Bestätigung,
[`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 2). Ein Verbraucher am
anderen Broker erhält sie nie, ohne Fehler und ohne Meldung; dazu zählt ein Dienst, der aufgrund des Ereignisses
Rechte entzieht.

**Aufbau, herstellbar.** Ausgangszustand: eine Installation mit einer Datenhaltung, zwei Prozessen P1 (Adapter Kafka,
Broker K) und P2 (Adapter NATS, Broker N), ein Verbraucher C, der an K den Typ T abonniert, und eine Zeile Z vom Typ T
in der Outbox. Orakel: Z trägt nach der ersten Bestätigung `sentAt`; versendet P2 sie zuerst, steht Z auf N, und C
erhält sie nie. Gegenprobe: bindet P2 ebenfalls K, erhält C die Zeile. Kein Fall des Registers fährt den Aufbau; er
braucht zwei Produkte und gehört zum Betrieb, nicht zum Framework.

**Stufe und Weg nach [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates).**
Das Register führt das **inhärente** Risiko, also das ohne Gegenmaßnahme
([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)); eine Rechenregel für die Stufe gibt es
dort nicht. `THR-082` steht auf „Hoch“, weil die Folge die von `THR-079` ist (Hoch): Ein Dienst, der aufgrund des
Ereignisses Rechte entzieht, erhält es nie, ohne Fehler und ohne Meldung. Die Hinnahme dieser ADR ist **keine
Risikoakzeptanz** und ersetzt keine; sie hält fest, dass das Framework die Broker nicht vergleicht und warum das
tragbar ist. Das Lastenheft verlangt für eine Hoch-Zeile eine geprüfte Gegenmaßnahme oder eine befristete, signierte
Risikoakzeptanz des Security Owners (höchstens 90 Tage, einmal verlängerbar); ob `residualRisk` hoch bleibt,
entscheidet er nach [`SPEC-039`](../../../spec/specification.md#spec-039--threat-record), und bleibt es hoch,
blockiert das Release-Gate
([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess) Nr. 4). Diese ADR setzt weder Stufe
noch Datum noch Person; der Ausgang bleibt offen bis zur Annahme der ADR und zur Entscheidung des Security Owners.
Träger: die Release-Zeile der Roadmap.

## Entscheidung

Wir wählen **A: hinnehmen**. Die Gleichheit der Broker ist Pflicht des Betreibers; das Framework prüft sie nicht.

1. **Regel.** Die Pflicht steht in
   [`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 1 und in der
   Anwenderdokumentation zum Verteilen auf mehrere Services; `THR-082` führt sie im Register als „Nicht verhindert“.
2. **Warum tragbar.** Der Fehler ist eine abweichende Bestückung eines Prozesses: Der Betreiber bindet je Prozess
   einen Adapter und trägt den Broker in dessen Konfiguration ein, beides aus seiner Betriebskonfiguration. Die Folge
   trifft allein die Zustellung an Verbraucher am anderen Broker; Datenhaltung, Outbox und Audit bleiben in einer
   Transaktion, und die Zeile bleibt für den Versand erhalten, bis ein Broker sie bestätigt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — hinnehmen; Pflicht des Betreibers, Anleitung nennt sie** | keine neue Mechanik; kein Recht am Cluster | Ein Fehler zeigt sich nur daran, dass Verbraucher Ereignisse nicht erhalten |
| B — Kennung des Brokers im Datensatz der Installation, die Initialisierung scheitert bei Abweichung | fängt den Fehler beim Start | neues Feld mit Restore-Folgen; ein gewollter Wechsel des Brokers braucht einen eigenen Weg; die Kennung ist je Produkt verschieden (Cluster-Kennung, Servername) |
| C — Adapter liest die Kennung des Clusters und vergleicht beim Start | keine Änderung am Datensatz | verlangt Rechte am Cluster, die der Adapter nach Vertrag nicht hat (`Describe` allein auf dem Topic); je Produkt eine eigene Prüfung |
| D — mehrere Broker je Installation zusagen | das Lastenheft nennt beide Produkte | jede Zeile müsste an jeden Broker; Bestätigung, Reihenfolge und Wiederholung vervielfachen sich |

## Konsequenzen

- Positiv: keine neue Fehlerklasse und kein Recht am Cluster.
- Negativ: Eine Installation mit verschiedenen Brokern fällt nicht auf; Ereignisse bleiben beim anderen Broker aus.
- Folgepflicht: Die Spezifikation führt `THR-082` als „Nicht verhindert“ (steht dort); die Anwenderdokumentation nennt
  die Pflicht (steht dort). Kein Folge-Slice.

## Fitness Function (falls maschinell prüfbar)

Keine. Das Hinnehmen ist ein *akzeptiertes Negativ*: Ein Verzicht auf Prüfung lässt sich nicht als rot werdender Fall
fassen. Das Register vermerkt, dass kein Fall den Betrieb mit zwei Brokern fährt; der Aufbau steht oben im Kontext.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Betreiber, ein Review oder eine Verifikation einen Fall meldet, in dem Ereignisse einer Installation über zwei
  Broker gingen (Messgröße: ein Fall), oder
- der Datensatz der Installation für das Merkmal des Brokers ein Feld erhält, das die Kennung des Brokers aufnehmen
  kann (dann kostet Option B kein neues Feld), oder
- das Lastenheft den Betrieb mit mehr als einem Broker je Installation zusagt oder die Erkennung verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
