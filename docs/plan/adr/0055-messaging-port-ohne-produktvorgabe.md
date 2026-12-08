# ADR-0055: Messaging-Port ohne Produktvorgabe mit Adaptern für Kafka und NATS

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0046](0046-urheber-und-prozessbefehle.md), [ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md)

**Schärft:** [`ARC-009`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-014`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-057`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-104`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-105`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-106`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-354`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-418`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter),
[`SPEC-430`](../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka),
[`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt),
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter)

## Kontext

[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) und b) verlangen in jedem
Release Messaging-Adapter für Kafka und für NATS, produktneutrale Ports und keinen bevorzugten Baustein.
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) verlangt, dass ein versandtes
Ereignis innerhalb einer Frist wirkt und danach abgewiesen wird;
[`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), dass nach einem Neustart nichts
verloren geht. Die Outbox und ihre Konsistenzgrenze entscheidet [ADR-0006](0006-transaktionale-outbox.md), den Betrieb
ohne Messaging-Adapter [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md).

Entscheidungsdruck: Broker unterscheiden sich in dem, was sie bewahren, wann sie bestätigen und wann sie verwerfen. Was
der Port dazu nicht festlegt, entscheidet jeder Adapter und jede Konfiguration des Brokers anders, und Ereignisse gehen
ohne Fehler verloren.

## Entscheidung

Wir wählen **produktneutrale Ports mit einem verbindlichen Zustellvertrag, den je ein einzeln einzubindendes
Adapter-Modul für Apache Kafka und für NATS erfüllt**.

1. **Zwei Ports.** `MessagePublisher` (Driven Port) versendet, `MessageIntakePort` (Driving Port) nimmt an.
   Produktbegriffe stehen allein im Adapter.
2. **Vertrag** ([`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter)). Versand gilt
   erst mit der Bestätigung des Brokers; zugestellt wird mindestens einmal ohne Zusage einer Reihenfolge; quittiert wird
   erst nach dem Commit der Verarbeitung oder einer endgültigen Abweisung; weder Adapter noch Broker verwerfen eine
   unbestätigte Nachricht. Nachrichten tragen weder Urheber noch Secrets noch Attributwerte
   ([ADR-0046](0046-urheber-und-prozessbefehle.md)). Die Dauerhaftigkeit im Broker entscheidet
   [ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md).
3. **Ziele beim Betreiber.** Er legt Ziele und Speicher an. Der Adapter prüft, ob ihre Konfiguration dem Vertrag genügt,
   legt die Abonnements an; erst danach wird versandt und empfangen.
4. **Zwei Adapter ohne Bevorzugung.** Der Kafka-Adapter folgt
   [`SPEC-430`](../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka); der NATS-Adapter verwendet
   ausschließlich JetStream ([`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats)). Ein
   Prozess bindet höchstens einen, alle Prozesse einer Installation denselben Broker. Weitere Adapter sind möglich und
   bestehen dieselben Vertragsfälle.
5. **Optional.** Ohne Messaging-Adapter arbeitet das Framework mit der persistenten lokalen Queue und stellt die
   Ereignisse nach dem Commit im Prozess zu, an angemeldete Verbraucher und an wartende Prozessinstanzen, mit derselben
   Hülle und mindestens einmal
   ([`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter)); Kern und IAM-Module
   kennen kein Produkt. Wartende Instanzen und Verbraucher werden unabhängig voneinander bedient. Nutzt die
   Installation einen Broker, stellt kein Prozess mehr im Prozess zu. Das hält sie als letzten Schritt der ersten
   erfolgreichen Initialisierung eines Prozesses mit Messaging-Adapter fest, vor dessen erstem Aufruf: Eine gescheiterte
   Initialisierung ändert so nichts, und der Prozess schreibt nichts fest, während andere noch im Prozess zustellen
   dürfen. Mit Restore-Angabe entsteht das Merkmal früher, vor den Schritten des Restores, und die Initialisierung nimmt
   es bei Scheitern zurück ([ADR-0084](0084-merkmal-der-installation-vor-den-schritten-des-restores.md)).
6. **Namen, die der Betreiber vorab kennt.** Die Verbraucherrollen haben feste Kennungen, und der Name eines Abonnements
   ist `blf_<INSTALLATION_ID>_<Rolle>`; je Ziel kommt bei NATS ein konfigurierter Kurzname hinzu. Die Kennung der
   Installation ist mit jedem Messaging-Adapter Pflicht. Die Zeichen sind so gewählt, dass beide Broker den Namen
   annehmen (Belege: [`belege/0055/`](belege/0055/README.md)).
7. **Echtheit der Nachricht.** Die Zeile der Outbox führt die Nachricht so, wie sie versandt wird, und ihren Prüfwert
   über Typ, Mandant, Ereigniskennung und Inhalt. Die Adapter geben diese Werte unverändert weiter. Die Verarbeitung des
   Frameworks wirkt allein auf eine dazu passende Nachricht und weist jede andere mit `EVENT_MESSAGE_MISMATCH` endgültig
   ab ([`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3 g) und h)). Wer
   in die Datenhaltung schreibt, ändert beides; Verbraucher außerhalb des Frameworks prüfen nichts.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Produktneutraler Vertrag mit zwei Adaptern (gewählt)** | Anwender wählen den Broker; eine Zusage und dieselben Vertragsfälle für jeden Adapter | Der Vertrag stützt sich nur auf das, was beide leisten, ohne Reihenfolge; zwei Adapter und zwei Testumgebungen in jedem Release |
| B — Ports mit den Begriffen eines Brokers (Partitionen, Offsets) | Ein Adapter nutzt sein Produkt voll, auch dessen Reihenfolge | Der andere müsste die Begriffe nachbilden; widerspricht den produktneutralen Ports von [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) b) |
| C — Eine fremde Abstraktionsbibliothek über Broker als Port | Anbindungen weiterer Broker ohne eigenen Code | Ihre Semantik würde zum Vertrag, und die Ports des Kerns hingen an einer weiteren Abhängigkeit, die die Zusagen zu Bestätigen und Verwerfen mittragen müsste |
| D — Nur die Ports liefern, Adapter baut jede Anwendung | Keine Client-Abhängigkeiten im Projekt | [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) verlangt beide Adapter in jedem Release |

Zu den Namen der Abonnements:

| Option | Pro | Contra |
|---|---|---|
| **A — Aus Installationskennung und fester Rolle gebildet (gewählt)** | Der Betreiber vergibt Rechte vor dem ersten Lauf; zwei Installationen an einem Broker teilen kein Abonnement | Die Kennung ist mit jedem Messaging-Adapter Pflicht; eine geänderte Kennung ergibt neue Abonnements |
| B — Vom Adapter erzeugter Name | Keine Angabe nötig | Rechte lassen sich erst nach dem ersten Lauf vergeben |
| C — Allein die Rolle | Einfach | Zwei Installationen an einem Broker teilen das Abonnement |
| D — Frei konfigurierter Name je Rolle | Volle Freiheit des Betreibers | Der Schutz gegen geteilte Abonnements hinge an jeder einzelnen Angabe |

Zur Echtheit der Nachricht:

| Option | Pro | Contra |
|---|---|---|
| **A — Prüfwert in der Zeile der Outbox (gewählt)** | Kein Schlüssel; Schreibrecht am Broker genügt nicht, um eine Wirkung zu fälschen; die Zeile wird ohnehin gelesen | Schützt nicht vor Schreibrecht in der Datenhaltung; ein Wert mehr je versandter Zeile |
| B — Nachricht signieren oder mit einem MAC versehen | Auch Verbraucher außerhalb des Frameworks könnten prüfen | Schlüsselbestand und Wechsel in jeder Installation; Verteilung an Verbraucher ungeregelt |
| C — Der Nachricht nicht glauben und den Inhalt aus der Zeile lesen | Kein Vergleich nötig | Der Inhalt bliebe nach dem Versand in der Datenhaltung stehen |
| D — Allein den Zugangsrechten am Broker vertrauen | Nichts zusätzlich | Eine fremde Nachricht unter bekannter Kennung wirkte mit den Urhebern der echten |

Zu Ereignissen ohne Messaging-Adapter:

| Option | Pro | Contra |
|---|---|---|
| **A — Zustellung im Prozess aus der Outbox (gewählt)** | Verbraucher und wartende Instanzen arbeiten ohne Broker mit derselben Hülle; Zeilen werden versandt und entfallen | Ein weiterer Zustellweg mit eigenen Fällen; Verbraucher werden je Bindung verschieden angebunden |
| B — Ohne Broker keine Zustellung | Nichts zu bauen | Wartende Instanzen und Verbraucher erhalten nichts, und die Outbox wächst |
| C — Messaging-Adapter für jede Zustellung verlangen | Ein Zustellweg | Widerspricht dem Betrieb ohne Broker nach [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) |
| D — Verbraucher im Prozess auch neben dem Broker | Gleiche Anmeldung in jeder Bindung | Zwei Zustellwege zugleich, deren Quittungen den Versand abschließen müssten; ein Verbraucher neben dem Broker läuft allein über den Broker und ohne Einfluss auf den Versand, wenn die Komposition ihn ausdrücklich erklärt ([ADR-0082](0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md)) |

Zu einem Prozess ohne Messaging-Adapter in einer Installation mit Broker:

| Option | Pro | Contra |
|---|---|---|
| **A — Merkmal der Installation, geprüft in der Transaktion des Abschlusses (gewählt)** | Kein Ereignis gilt ohne Broker als zugestellt, auch nicht durch schon laufende Prozesse | Der Weg zurück zur Zustellung im Prozess ist allein die ausdrückliche Handlung des Betreibers ([ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)); mit Restore-Angabe entsteht das Merkmal vor den Schritten des Restores ([ADR-0084](0084-merkmal-der-installation-vor-den-schritten-des-restores.md)); eine Sperre je Abschluss |
| B — Benannte Grenze ohne Prüfung | Nichts zusätzlich | Ein falsch konfigurierter Prozess entzöge dem Broker Ereignisse, ohne dass es auffällt |
| C — Initialisierung eines Prozesses ohne Adapter abweisen | Früh sichtbar | Wirkt nicht auf schon laufende Prozesse und verhindert Wartungsläufe |

## Konsequenzen

- Positiv: Konsistenz und Zustellung hängen am Vertrag, nicht am Produkt.
- Positiv: Ein bei der Initialisierung nicht erreichbarer Broker hält die Initialisierung nicht auf
  ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)); die Outbox puffert.
- Negativ: Der Betrieb braucht in der Regel drei Knoten; was dennoch verloren gehen kann, nennt
  [ADR-0058](0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md).
- Negativ: Eine dauerhaft scheiternde Nachricht kann spätere aufhalten.
- Negativ: Im Prozess hält ein dauerhaft scheiternder Verbraucher die Zeilen offen; andere Verbraucher können sie
  erneut erhalten. Die Fehlversuche stehen in Metrik und Log.
- Negativ: Eine Installation, die einen Broker nutzt, kehrt nicht von selbst zur Zustellung im Prozess zurück; den Weg
  zurück öffnet allein die Angabe des Betreibers nach
  [ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md).
  Alle Instanzen ohne Broker müssen dieselben Verbraucher anmelden.
- Negativ: Eine geänderte Installationskennung oder ein geänderter Kurzname ergibt neue Abonnements, die bewahrte
  Nachrichten erneut lesen; abweichende Kurznamen zwischen Prozessen und doppelte Installationskennungen erkennt das
  System nicht.
- Negativ: Eine spätere Änderung der Konfiguration des Brokers erkennt erst die nächste Initialisierung.
- Negativ: Nach Ablauf der Aufbewahrungsfrist bleibt die Reaktion von Prozessen und Verbrauchern auf ein verspätetes
  Ereignis aus; die Neuberechnung unterbleibt nicht
  ([ADR-0061](0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)).
- Folgepflicht: Vor der Umsetzung des NATS-Adapters sind die Nachweise nach
  [`SPEC-431`](../../../spec/specification.md#spec-431--messaging-adapter-für-nats) zu belegen; ohne Nachweis eines
  zugesagten Verhaltens gibt es keine Freigabe.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Vertragsfälle | `MSG-CT` je Adapter ([`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter)) | `make contract-test` |
| E2E je Adapter | `MSG-E2E-001` bis `MSG-E2E-004`, `MSG-E2E-009`, `MSG-E2E-010` ([`SPEC-307`](../../../spec/specification.md#spec-307--nachweis-je-baustein)) | `make e2e-distributed` |
| E2E ohne Messaging-Adapter | `E2E-041`, `E2E-044`, `E2E-045`, `E2E-047` ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| E2E | `E2E-027` (Aufbewahrungsfrist, [`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |
| Security-Negativtests | `SEC-66`, `SEC-71` und `SEC-72` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest | Kern und IAM-Module importieren weder Kafka noch NATS (`ARCH-NEG-01`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | `make architecture-check` |
| Smoke der Basiskomposition | Betrieb und Wiederanlauf ohne Broker ([`SPEC-037`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make embedded-smoke` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Vertragsfall nur mit einem Mittel eines Produkts bestehbar ist, das sich nicht im Adapter kapseln lässt;
- die Nachweise zu NATS zeigen, dass der Vertrag dort nicht erfüllbar ist;
- ein Lauf ein Ereignis zeigt, das innerhalb der Frist verloren geht, ohne dass der Broker ausgefallen ist (Messgröße:
  ein Fall);
- das Lastenheft eine Reihenfolgezusage oder einen weiteren Adapter verlangt.

## Belege

[`belege/0055/`](belege/0055/README.md): Namen von Consumer-Gruppe und Consumer in der geplanten Länge bei
Kafka und NATS.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-03 | Nachzug, weiter Proposed: Weg zurück zur Zustellung im Prozess nach [ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) | — |
| 2026-12-03 | Nachzug, weiter Proposed: Verbraucher neben dem Broker nur mit ausdrücklicher Erklärung nach [ADR-0082](0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) | — |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |
