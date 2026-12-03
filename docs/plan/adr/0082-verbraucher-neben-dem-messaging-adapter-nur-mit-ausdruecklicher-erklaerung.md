# ADR-0082: Verbraucher neben einem Messaging-Adapter nur mit ausdrücklicher Erklärung

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-057`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-103`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-104`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-429`](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ohne Messaging-Adapter stellt das Framework Ereignisse im Prozess an angemeldete Verbraucher zu; mit Adapter gibt es
diese Zustellung nicht, und ein angemeldeter Verbraucher lässt die Initialisierung scheitern
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)). Das Verbot schützt davor, dass ein Verbraucher stillschweigend
nie gerufen wird. Es lässt aber keinen Weg für eine Anwendung, die neben dem Broker im eigenen Prozess auf ihre
Ereignisse reagieren will; sie müsste einen eigenen Dienst bauen, der den Broker liest und den Prüfwert der Nachricht
nicht prüft.

Entscheidungsdruck: Der Weg darf den Versand nicht berühren. [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)
hat Verbraucher im Prozess neben dem Broker verworfen, weil zwei Zustellwege zugleich den Versand abschließen müssten.
Er braucht außerdem Absicht, keine neue Zusage gegenüber dem Auftraggeber und kein Audit-Ereignis der Installation:
Die Liste dieser Ereignisse ist im Lastenheft abschließend
([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)), und die Erklärung ändert
keinen Zustand der Installation.

Vorbehalt: Der Satz in [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
nennt für den angemeldeten Verbraucher mit Adapter keine Ausnahme. Die Entscheidung gilt unter der Annahme, dass das
Lastenheft die ausdrückliche Erklärung als Ausnahme nachträgt (eine Lockerung des Wortlauts, keine neue Zusage); bis
dahin ist sie eine Festlegung der Spezifikation über den Wortlaut hinaus.

**Hingenommene Bedrohungen.** Instanzen erklären verschiedene Verbraucher, oder ein erklärter Verbraucher, der dauerhaft
nicht annimmt, hält spätere Nachrichten der Rolle auf, auch für die übrigen erklärten. Der erklärte Verbraucher erhält
die Ereignisse aller Mandanten in jeder Komposition ohne Sicherheitskontext. Die Fälschung einer Nachricht
und die Mitnahme eines nicht erklärten Verbrauchers sind dagegen gemindert (`THR-077`, `SEC-99`, `E2E-049`).

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Abweichende Erklärungen der Instanzen; ein erklärter Verbraucher hält die übrigen auf | `ARC-057`, `ARC-104` | Dieselbe Voraussetzung wie bei der Zustellung im Prozess (alle Instanzen führen dieselben Verbraucher); der Betreiber verantwortet die Komposition; Prozesse und Neuberechnung haben eigene Abonnements und bleiben unberührt; jeder gescheiterte Versuch zählt in Metrik und Log | ein Betreiber meldet einen Fall, in dem ein erklärter Verbraucher einen anderen aufhielt oder eine Instanz einen Typ nicht führte (Messgröße: ein Fall) |
| Der erklärte Verbraucher erhält die Ereignisse jedes Mandanten ohne Sicherheitskontext, auch neben dem Broker | `ARC-057`, `ARC-104` | Er ist Code der Anwendung in der gemeinsamen JVM, den allein die Komposition anmeldet und erklärt; die Hülle trägt keine Werte, Pseudonyme und Urheber, und er erhält allein die Typen seiner Anmeldung; dieselbe Lage wie bei der Zustellung im Prozess, nur über den Broker | ein Betreiber meldet einen Fall, in dem ein Verbraucher Ereignisse eines Mandanten verarbeitete, die er nicht sehen durfte (Messgröße: ein Fall), oder das Lastenheft eine Trennung der Ereignisse nach Mandant für Verbraucher verlangt |

## Entscheidung

Wir wählen **die ausdrückliche Erklärung der Verbraucher bei der Initialisierung
(`InitializationRequest.brokerConsumers { consumerIds[] }`), deren Verbraucher über eine eigene Rolle `consumer` des
Empfangs nach der Bestätigung des Brokers zugestellt bekommen**.

1. **Form.** Die Erklärung nennt jeden angemeldeten Verbraucher. Ein angemeldeter, den sie nicht nennt, eine genannte
   Kennung ohne Verbraucher und eine ungültige Angabe sind `EVENT_CONFIGURATION_INVALID`; ohne Erklärung scheitert die
   Initialisierung wie bisher. Ohne gebundenen Adapter ist sie wirkungslos. Kein neuer Fehlercode.
2. **Zustellweg.** Die Verbraucher sind Teilnehmer der Rolle `consumer`, mit dem Abonnement
   `blf_<INSTALLATION_ID>_<Rolle>` wie die beiden anderen Rollen. Der Empfang prüft Frist, Zeile und Prüfwert wie jeder
   Consumer des Frameworks, ruft jeden erklärten Verbraucher des Typs und quittiert, wenn jeder `ACKNOWLEDGE`
   geliefert hat. Das Framework liest die Outbox nicht für sie; `sentAt` entsteht allein mit der Bestätigung des
   Brokers.
3. **Was der Verbraucher erhält.** Dieselbe Hülle wie im Prozess, mindestens einmal und ohne Reihenfolge, nach der
   Bestätigung des Brokers, auf der Instanz, die die Nachricht vom geteilten Abonnement erhält.
4. **Was nicht zugesagt ist.** Eine Reihenfolge; ein Ereignis bei nicht erreichbarem Broker; ein Ereignis, das vor der
   Erklärung versandt wurde, außer das Abonnement entsteht erst mit ihr und liest ab der ältesten bewahrten Nachricht;
   dass ein erklärter Verbraucher den anderen nicht aufhält.
5. **Kein Audit.** Die Erklärung ändert keine Daten der Installation und erzeugt kein Ereignis; die erklärten
   Verbraucher nennt der Bericht der Initialisierung.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Erklärung und eigene Rolle über den Broker (gewählt)** | Der Versand bleibt allein Sache des Brokers; Fälschung wird wie bei den anderen Rollen abgewiesen; keine neue Anforderung, kein Audit; ein Verbraucher, der dauerhaft scheitert, hält Prozesse und Neuberechnung nicht auf | Der Verbraucher hängt am Broker und erhält erst nach dem Umweg; ein weiteres Abonnement, dessen Rechte der Betreiber vergibt; erklärte Verbraucher halten einander auf |
| B — Zustellung im Prozess aus der Outbox auch neben dem Broker ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) Option D) | Ohne Broker erreichbar, ohne Umweg | Zwei Zustellwege zugleich; ihre Quittungen müssten `sentAt` mittragen, und die Zeile bliebe offen, solange ein Verbraucher sie nicht annimmt |
| C — Die Verbraucher teilen die Rolle `process` | Kein weiteres Abonnement | Ein dauerhaft scheiternder Verbraucher hielte Prozessstarts und wartende Instanzen auf; widerspricht der Zusage, dass ein Verbraucher keine Prozessinstanz aufhält |
| D — Je Verbraucher eine eigene Rolle | Erklärte Verbraucher halten einander nicht auf | Die Menge der Rollen ist geschlossen und hat feste Kennungen; die Namen wüchsen mit der Kennung des Verbrauchers, ihre Länge ist nicht belegt; jedes Abonnement braucht Rechte des Betreibers |
| E — Das Verbot bleibt | Nichts zu bauen | Die Anwendung baut einen Dienst, der den Broker liest und den Prüfwert nicht prüft |

## Konsequenzen

- Positiv: Eine Anwendung reagiert neben dem Broker im eigenen Prozess auf ihre Ereignisse, ohne den Versand zu
  berühren und ohne Verbraucher außerhalb des Frameworks, die nichts prüfen.
- Negativ: Der Verbraucher erhält erst über den Broker; fällt er aus, erhält er nichts. Erklärte Verbraucher halten
  einander auf; das Framework prüft nicht, ob alle Instanzen dieselben erklären.
- Negativ: Das Abonnement `blf_<INSTALLATION_ID>_consumer` bleibt beim Broker, auch wenn eine spätere Initialisierung
  keine Erklärung nennt; der Betreiber entfernt es.
- Folgepflicht: Die Anwenderdokumentation nennt die Erklärung, den Namen des Abonnements und die Rechte am Broker, die
  Idempotenz und die Voraussetzung, dass alle Instanzen dieselben Verbraucher erklären. Das Lastenheft trägt die
  Ausnahme zu [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) nach
  (Lockerung, keine neue Zusage).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E-Katalog | `E2E-049`: Erklärung und Abweisungen, Zustellung nach der Bestätigung des Brokers, `sentAt` unabhängig vom Verbraucher, verändertes Byte, zweite Instanz, Ausfall des Brokers ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |
| Security-Negativtest | `SEC-99`: Verbraucher ohne oder mit abweichender Erklärung, gefälschte und abgelaufene Nachricht ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

- das Lastenheft die Ausnahme für den erklärten Verbraucher nicht aufnimmt oder anders fasst;
- ein Betreiber meldet einen Fall, in dem ein erklärter Verbraucher einen anderen aufhielt oder eine Instanz einen Typ
  nicht führte (Messgröße: ein Fall);
- das Lastenheft eine Zustellung an Verbraucher unabhängig vom Broker verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
