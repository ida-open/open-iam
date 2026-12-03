# ADR-0079: Rückkehr zur Zustellung im Prozess als Angabe des Betreibers bei der Initialisierung

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-08`](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-057`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-103`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-354`](../../../spec/specification.md#3-defaults-und-konstanten)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Eine Installation gilt als Broker nutzend, sobald die Initialisierung eines Prozesses mit Messaging-Adapter
erfolgreich abgeschlossen ist; danach stellt auch ein Prozess ohne Adapter nicht mehr im Prozess zu
([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md)). Das Lastenheft sagt eine Rückkehr zur Zustellung im Prozess
nach Beginn der Nutzung nicht zu
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)), verbietet sie aber
nicht. Ohne Weg zurück macht ein versehentlicher Start mit Broker die Installation dauerhaft zu
einer, deren Ereignisse ohne Broker nicht zugestellt werden; der Betreiber bliebe auf einen Eingriff in die
Datenhaltung angewiesen, der weder die Sperre der Zustellung noch das Audit kennt.

Entscheidungsdruck: Die Handlung kann Ereignisse dem Broker entziehen. Sie braucht deshalb Absicht, Begründung und
Spur, darf aber keine neue Anforderung im Lastenheft und keine neue Rolle erzeugen.

Randbedingung: Betreiber-Handlungen ohne Principal sind Driving Ports ohne Sicherheitskontext, die der Betreiber
absichert ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Nr. 7); die Menge der
Systemrollen ist geschlossen und führt allein `security-officer`
([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 3).

**Hingenommene Bedrohung.** Der Betreiber löst die Rückkehr aus, obwohl noch ein Prozess mit Messaging-Adapter
versendet oder Zeilen im Ausgang offen sind, die ein Dienst über den Broker erwartet. Die Folge sind doppelt
zugestellte Zeilen bzw. Ereignisse, die der Broker nie erhält. Der Missbrauch durch Principals und durch fehlerhafte
Angaben ist dagegen gemindert (`THR-063`, `SEC-86`, `E2E-048`).

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Rückkehr bei laufendem Prozess mit Adapter oder offenem Ausgang durch den Betreiber | `ARC-057`, `ARC-103` | Der Betreiber löst sie ausdrücklich mit Begründung aus; Zustellung mindestens einmal bleibt, Verbraucher sind idempotent; das Audit der Installation hält die Handlung fest; ein Prozess mit Adapter legt das Merkmal bei seiner nächsten Initialisierung wieder an | ein Betreiber meldet einen Fall, in dem ein Dienst Ereignisse verlor, die bei der Rückkehr im Ausgang lagen (Messgröße: ein Fall) |

## Entscheidung

Wir wählen **die Rückkehr als ausdrückliche Angabe des Betreibers bei der Initialisierung eines Prozesses ohne
Messaging-Adapter**: `InitializationRequest.deliveryReturn { justification }`.

1. **Wer.** Allein der Betreiber über `FrameworkLifecycle`, wie die Restore-Angabe. Kein Principal, keine Policy,
   keine Systemrolle, kein weiterer Driving Port; den Aufruf zu sichern ist Pflicht des Betreibers und steht in der
   Anwenderdokumentation.
2. **Voraussetzung und Abweisung.** Kein Messaging-Adapter gebunden, Begründung als Verweis (1 bis 128 Zeichen, kein
   Freitext), `INSTALLATION_ID` gesetzt; sonst `MESSAGING_CONFIGURATION_INVALID` bzw.
   `INSTALLATION_CONFIGURATION_INVALID` ohne Wirkung. Keine neuen Fehlercodes.
3. **Wirkung.** Als letzter Schritt, der scheitern kann, entfernt eine Transaktion den Datensatz
   `blf_installation_messaging` und hängt `MESSAGING_DELIVERY_RETURN` an das Audit der Installation; beides oder
   keines. Das Ereignis ist eigens benannt, damit die Rückkehr im Audit von der Abweichung der Dauerhaftigkeit
   unterscheidbar bleibt.
4. **Ausgang.** Kein Nachliefern: Die Rückkehr ändert keine Zeile der Outbox. Zeilen mit `sentAt` bleiben zugestellt,
   Zeilen ohne `sentAt` stellen die Prozesse im Prozess zu, und der Broker erhält sie nie.
5. **Rückfall.** Jede spätere Initialisierung mit Messaging-Adapter legt den Datensatz erneut an.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Angabe bei der Initialisierung eines Prozesses ohne Adapter (gewählt)** | Keine neue Anforderung, keine Rolle, kein neuer Port; Absicht, Begründung und Audit wie bei Ablage und Dauerhaftigkeit; unwirksam bei gebundenem Adapter; gilt allein für diese Initialisierung | Braucht einen Neustart des Prozesses; laufende Prozesse nehmen die Zustellung mit dem nächsten Auslöser auf |
| B — Eigener Driving Port ohne Sicherheitskontext (wie [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Nr. 7) | Im laufenden Betrieb, ohne Neustart | Neuer Port mit eigener Zustandsregel und eigener Angriffsfläche in jeder Komposition; dieselbe Wirkung, mehr Fläche |
| C — Berechtigung einer Policy oder neue Systemrolle | Der handelnde Principal steht im Audit | Die Menge der Systemrollen ist geschlossen; eine neue Rolle ändert den Rollen- und Berechtigungskatalog und damit das Lastenheft; ein Principal im Mandanten könnte Ereignisse der ganzen Installation entziehen |
| D — Selbsttätige Rückkehr, etwa wenn kein Prozess mit Adapter mehr läuft | Kein Eingriff des Betreibers | Verwirft still und widerspricht dem sicheren Standard, dass ein Prozess ohne Adapter nicht zustellt |
| E — Kein Weg zurück, Eingriff von Hand in der Datenhaltung | Nichts zu bauen | Der Eingriff umgeht Sperre und Audit; ein versehentlicher Start mit Broker bleibt dauerhaft |

## Konsequenzen

- Positiv: Ein versehentlicher Start mit Broker hat einen Ausweg, ohne dass Ereignisse still verloren gehen; die
  Handlung steht mit Begründung im Audit der Installation.
- Negativ: Bei offenem Ausgang erhält der Broker Zeilen nie, die die Prozesse im Prozess zustellen; das Framework
  prüft weder den Ausgang noch die übrigen Instanzen.
- Folgepflicht: Die Anwenderdokumentation nennt dem Betreiber die Voraussetzungen (alle Instanzen ohne Adapter), die
  Wirkung auf den Ausgang und die Pflicht, den Aufruf zu sichern.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E-Katalog | `E2E-048`: Abweisungen, Handlung, Abbruch und unbekannter Ausgang des Commits, einmaliges Ereignis, keine Zeile an den Broker, Rückfall ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |
| Security-Negativtest | `SEC-86`: kein Principal und kein anderer Port erreicht die Rückkehr ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

- das Lastenheft eine Rückkehr ohne Neustart oder durch einen Principal verlangt;
- ein Betreiber meldet einen Fall, in dem ein Dienst Ereignisse verlor, die bei der Rückkehr im Ausgang lagen
  (Messgröße: ein Fall);
- die Menge der Systemrollen um eine Rolle des Betreibers wächst.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
