# ADR-0084: Merkmal des Brokers vor den Schritten des Restores, hingenommener Rest

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-08`](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)

**Schärft:** [`ARC-057`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-103`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter),
[`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Eine Installation gilt als Broker nutzend, sobald ein Datensatz sie dafür ausweist; ein Prozess ohne Messaging-Adapter
stellt dann nicht im Prozess zu ([ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) Nr. 5). Das Merkmal entstand
bisher als letzter Schritt der Initialisierung eines Prozesses mit Adapter, damit eine gescheiterte Initialisierung
nichts ändert. Die Ablage wird davor angewendet. Ohne Zurücksetzen ändert das Anwenden nichts
([`SPEC-411`](../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter)
Nr. 8); nach einem Restore erzeugt es Zeilen der Outbox (Entzug von Zuweisungen gelöschter Objekte). Ein schon
bereiter Prozess ohne Adapter stellt diese Zeilen im Prozess zu, und der Broker erhält sie nie; ein Dienst, der aufgrund
des Ereignisses Rechte entzieht, erfährt nichts. Der Satz in
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md), der Prozess schreibe nichts fest, während andere noch im
Prozess zustellen dürfen, trifft dann nicht zu. Zudem lässt ein Restore auf einen Stand ohne Merkmal die Installation
als Installation ohne Broker erscheinen, obwohl sie einen nutzt.

Entscheidungsdruck: Die Reihenfolge muss die Zusage halten, ohne die Zusage des Lastenhefts aufzugeben, dass eine
gescheiterte oder abgebrochene Initialisierung daran nichts ändert, ob die Installation einen Broker nutzt
([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); die Restore-Angabe
nennt der Betreiber ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).

Randbedingung: Eine Installation, die nach einem Restore einen Broker nutzt, hat den Restore ausdrücklich angegeben und
einen Messaging-Adapter ausdrücklich gebunden; beides ist keine Fehlbedienung des ersten Starts.

**Hingenommene Bedrohung** (`THR-079`, Rest nach der Minderung durch `SEC-101` und
`E2E-051`). Drei Reste bleiben; die Trägerspalte nennt, wer sie hält:

| Bedrohung | Grenze | Warum tragbar | Träger | Erneut prüfen, wenn |
|---|---|---|---|---|
| Der Betreiber setzt die Datenhaltung zurück und initialisiert ohne Restore-Angabe: Das Merkmal entsteht erst nach der Ablage, ein Prozess ohne Adapter stellt deren Zeilen zu, der Broker erhält sie nie | `ARC-057`, `ARC-103` | Die Restore-Angabe ist Pflicht des Betreibers; ohne sie unterbleiben ohnehin die Lücke im Audit und weitere Schritte ([`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 6), und der Betreiber kennt sie als Folge; die Wirkung ist auf Zeilen aus dem Anwenden der Ablage begrenzt | Pflicht des Betreibers (`SPEC-428` Nr. 6) und die Anleitung zum Restore | ein Betreiber meldet einen Fall, in dem nach einem Restore Ereignisse den Broker nie erreichten (Messgröße: ein Fall) |
| Nach einem Restore einer Installation mit Broker initialisiert ein Prozess ohne Adapter vor dem Prozess mit Adapter, dessen Merkmal die Sicherung nicht trug: Was er bis dahin zustellt, geht nicht an den Broker | `ARC-057`, `ARC-103` | Dieselbe Hinnahme wie beim ersten Start mit Broker: Was vor dem Anlegen als zugestellt festgeschrieben ist, geht nicht an den Broker ([`SPEC-492`](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 7 d)) | Pflicht des Betreibers zur Reihenfolge der Starts (`SPEC-202` Nr. 6) und die Anleitung zum Restore | ein Betreiber meldet einen Fall (Messgröße: ein Fall); das Framework erhält die Angabe, ob die Installation einen Broker nutzt |
| Der Prozess stürzt zwischen dem Anlegen des Merkmals und seiner Rücknahme ab: Es besteht, Prozesse ohne Adapter stellen nicht zu | `ARC-103` | Restore-Angabe und Adapter waren ausdrücklich; der Absturz ist derselbe Fall wie der Abbruch nach dem Commit beim ersten Start (`E2E-047`) und eine abgebrochene Initialisierung im Sinne von [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen); Folge im Lastenheft: eine Klarstellung, die der Operator freigibt. Die Wiederholung mit derselben `restoreId` schließt die Initialisierung ab | die Rückkehr ([ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md), `SPEC-492` Nr. 7 e)) | ein Betreiber meldet einen Fall, in dem die Zustellung nach einem Absturz bei einem Restore stand und der Weg zurück nicht genügte (Messgröße: ein Fall) |

## Entscheidung

Wir wählen **das Merkmal des Brokers als ersten Schritt des Restores, allein mit Restore-Angabe und gebundenem
Messaging-Adapter**; ohne die Angabe bleibt es der letzte Schritt, der scheitern kann.

1. **Reihenfolge.** Mit `RestoreNotice` und gebundenem Adapter legt die Initialisierung das Merkmal nach den
   Verbindungen und vor den Schritten des Restores und vor dem Anwenden der Ablage an, in derselben Transaktion wie
   bisher (Schlüssel ausschließlich gesperrt, keine andere Sperre). Besteht es schon, bleibt es.
2. **Scheitern.** Scheitert oder bricht die Initialisierung nach dem Commit des Merkmals ab, auch durch `shutdown`,
   nimmt sie das Merkmal zurück, das sie in dieser Initialisierung angelegt hat; ein vorhandenes bleibt. Gelingt die
   Rücknahme nicht, endet sie mit `PERSISTENCE_UNAVAILABLE`, und der nächste Versuch beginnt wie beim ersten Mal. Ein
   zweiter Prozess mit Adapter und Restore-Angabe legt es im letzten Schritt an, wenn der erste es zurückgenommen hat.
   Davor hat kein Schritt des Restores gewirkt. Ein unbekannter Ausgang des Commits wird wie bisher gelesen.
3. **Restore und Rückkehr.** Beide Angaben stehen in einer Anfrage zulässig nebeneinander; die Rückkehr wirkt nach den
   Schritten des Restores, ihr Ereignis steht hinter `AUDIT_RESTORE`, und ein Stand ohne Merkmal ergibt
   `NONE_RECORDED` ohne Ereignis.
4. **Pflicht des Betreibers.** Er startet nach dem Restore einer Installation mit Broker die Prozesse mit Adapter
   zuerst; das Framework prüft es nicht.

Keine neue Anforderung, kein neuer Port, kein neuer Fehlercode, kein neues Audit-Ereignis.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Merkmal als erster Schritt des Restores, nur mit Restore-Angabe und Adapter, bei Scheitern zurückgenommen (gewählt)** | Schließt den Fall, der nach der Ablage entsteht; hält die Zusage von [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), dass eine gescheiterte Initialisierung nichts ändert; ändert den ersten Start ohne Restore nicht | Die Rücknahme ist ein zweiter Schreibschritt, der selbst scheitern oder durch einen Absturz ausfallen kann; ein Zurücksetzen ohne Angabe und ein Prozess ohne Adapter, der vorher startet, bleiben offen (oben hingenommen) |
| B — Merkmal bei jeder Initialisierung mit Adapter vor dem Anwenden der Ablage | Eine Regel, schützt auch das Zurücksetzen ohne Angabe | Ohne Zurücksetzen ändert das Anwenden nichts, der Preis fällt aber bei jedem Start an: Jede gescheiterte Initialisierung mit Adapter, etwa beim Lesen der Ablage, stellt alle Prozesse ohne Adapter still; hebt die Eigenschaft von [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) auf, dass eine gescheiterte Initialisierung nichts ändert |
| C — Eine Transaktion oder Sperre über Anwenden und Merkmal | Kein Fenster, Scheitern hinterlässt nichts | Das Anwenden ist seitenweise je Anweisung angelegt und wächst mit dem Löschprotokoll ([`SPEC-411`](../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) Nr. 8); eine Transaktion über alles hielte den Schlüssel und stellte jeden Abschluss ohne Adapter stundenlang an und widerspricht den idempotenten, festgeschriebenen Schritten |
| D — Merkmal nach dem Anlegen bestehen lassen, der Weg zurück ist die Rückkehr | Keine Rücknahme, nichts zu scheitern | Widerspricht [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen): Eine gescheiterte Initialisierung änderte etwas; ein Fehlstart stellte alle Prozesse ohne Adapter still (Entscheid des Menschen gegen diese Option) |
| E — Prozess ohne Adapter wartet nach einem Restore auf das Merkmal oder die Rückkehr | Keine Zeile geht im Prozess verloren | Ein Prozess ohne Adapter erkennt nicht, ob die Installation keinen Broker nutzt oder das Merkmal fehlt; nach jedem Restore stünde die Zustellung jeder Installation ohne Broker still, bis eine neue Angabe kommt |
| F — Nichts tun | Nichts zu bauen | Der Fall bleibt bei jedem Restore einer Installation mit Broker und laufendem Prozess ohne Adapter; „stellt nicht zu“ gilt nach einem Restore nicht |

## Konsequenzen

- Positiv: Nach einem Restore mit Angabe stellt kein Prozess ohne Adapter Zeilen zu, die das Anwenden der Ablage
  erzeugt; der erste Start ohne Restore verhält sich wie bisher.
- Positiv: Restore und Rückkehr haben in einer Anfrage eine Reihenfolge, die das Audit der Installation lesbar hält.
- Negativ: Die drei Reste in der Tabelle des Kontexts; das Framework meldet keine davon.
- Negativ: Die Rücknahme ist ein zweiter Schreibschritt: Gelingt sie nicht, endet die Initialisierung mit
  `PERSISTENCE_UNAVAILABLE` und das Merkmal besteht bis zum nächsten Versuch; stürzt der Prozess ab, bis die Rückkehr
  ([ADR-0079](0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)) es entfernt.
- Hinweis: [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) Nr. 5 nennt das Merkmal „als letzten Schritt“; diese
  ADR schärft das für den Restore mit Adapter.
- Folgepflicht: Die Anwenderdokumentation nennt die Reihenfolge der Starts nach einem Restore und das Merkmal als Folge
  der Restore-Angabe.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E-Katalog | `E2E-051`: Merkmal vor `AUDIT_RESTORE` und Ablage, Haltepunkt, Scheitern, Abbruch, unbekannter Ausgang, `shutdown`, Gegenproben; `E2E-052`: Restore und Rückkehr in einer Anfrage ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-distributed` |
| Security-Negativtest | `SEC-101`: Zeilen des Restores gehen an den Broker, die Grenze ohne Restore-Angabe ist beobachtbar ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

`E2E-051` prüft auch die Rücknahme, ihr Scheitern, den Absturz und den zweiten Prozess. Kein Fall prüft die
Reihenfolge der Starts durch den Betreiber; sie steht als Pflicht
([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 6) und in der Anleitung.

## Re-Evaluierungs-Trigger

- ein Betreiber meldet einen Fall, in dem nach einem Restore Ereignisse den Broker nie erreichten oder die Zustellung
  nach einer gescheiterten Initialisierung mit Restore-Angabe stand (Messgröße: ein Fall);
- die Restore-Angabe oder die Initialisierung erhält die Angabe, ob die Installation einen Broker nutzt;
- ein Betreiber meldet, dass die Rücknahme des Merkmals ausfiel und die Zustellung stand (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
