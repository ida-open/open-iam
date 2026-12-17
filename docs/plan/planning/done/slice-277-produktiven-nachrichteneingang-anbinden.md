# Slice slice-277: Produktiven Nachrichteneingang anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md).

**Berührte Spec-Stellen:** `SPEC-429` Nr. 1, 3–6 · `SPEC-402` Nr. 3 · `SPEC-300` Nr. 8 ·
`SPEC-026` · `SPEC-462` Nr. 6 · `SPEC-492` Nr. 8 · `ARC-104`.

**Verantwortlich:** Codex (Zweig `slice-277`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** `blf-engine` verarbeitet Brokerzustellungen über `MessageIntakePort` mit geprüftem Mandanten,
Prüfwert und Urhebern und quittiert gegenüber dem Adapter zum spezifizierten Zeitpunkt.

**Abgrenzung:**
[slice-153](../in-progress/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md) baut
`MSG-CT-15` mit dem Mittel für eine ausstehende Verarbeitung und
bindet den Fall an die Kernumsetzung. Dieser Slice liefert den transaktionalen Rollenanschluss für
`recalculation`. [Slice 288](../done/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md)
verwendet ihn für den fachlichen Calculation-Consumer und belegt die gemeinsame Rückwärtssuche mit `E2E-002`.
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) trägt die
`ExpectedEvent`-Vormerkung beim Prozesseingang und ihre Wiedervorlage an wartende Instanzen. Slice 289 trägt
Wirkbeginn und Abbruch bei Aktivierung. Die Rollenbindung quittiert eine fehlende Fachwirkung nicht als Erfolg.
Brokerprodukte, Broker-Initialisierung und Aufbewahrungsworker haben eigene Träger. Der lokale Versand- und
Verarbeitungspfad behält seine Quittungsregeln. Kafka bleibt der Adapterwelle nach der Roadmap zugeordnet
([ADR-0036](../../adr/0036-kafka-als-produkt-des-broker-adapters.md), Status `Proposed`).

## 2. Definition of Done

- [x] Der produktive Port ordnet gebundene Abonnements den Rollen zu. Er leitet den Mandanten aus der Nachricht
      ab, liest den `OutboxTrace` in der Mandantentransaktion und prüft Frist und `CauseSet` vor dem Prüfwert.
- [x] Eine gültige Nachricht erreicht den für das Abonnement gebundenen Handler in der vorgesehenen
      Transaktionsgrenze. Je Rolle belegt ein Porttest Dispatch und Wiederholung; bei erklärten Verbrauchern
      belegt er Quittung und erneute Zustellung nach `RETRY`. Die produktive Rollenbindung ist im Handoff angegeben.
      Der Anschluss für `recalculation` ist mit dem neutralen Testadapter für Slice 288 aufrufbar. Die fachlichen
      Nachweise für Regelpfade und Prozessvormerkung liegen bei den in §1 benannten Trägern.
- [x] Tests am Port belegen Commit vor `ACKNOWLEDGE`, endgültige Abweisung ohne Wirkung und `RETRY` bei
      temporärem Fehler oder Rollback. Der Integritätsfall verändert Prüfwertfelder und prüft die Abweisungsmetrik.
      Die Übergangsprobe aus §4 zeigt, dass alte Zeilen unverändert bleiben und neue Zeilen verarbeitbar sind.
- [x] `make gates` grün.
- [x] Unabhängiger Review und Verifikation unter `docs/reviews/` mit geprüftem Commit.
- [x] Dokumentation angepasst, soweit ein öffentlicher Vertrag oder seine Bedienung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [ ] Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`: Nachrichteneingang und `OutboxEventWriter` | neu / Update | Eingang an `UnitOfWork` und `OutboxStore.trace` binden. Der Schreiber bildet den derzeitigen Prüfwert aus dem Body. Sender und Empfänger brauchen gemeinsam dieselbe längenkodierte Form aus `SPEC-402` Nr. 3 g). |
| `blf-engine`: Rollen-Dispatch und Teilnehmerbindung | neu / Update | Transaktionaler Dispatch nach Eingangsprüfung, fachliche Wirkungen nach §1. |
| `blf-engine`: Tests am Driving Port | neu | Zustellung, falscher Mandant und veränderter Prüfwert, exakte Fristgrenze, Zustellung vor `sentAt`, Rollenfilter, Doppelzustellung und Commitfehler. |

`OutboxStore.trace` liefert die Metadaten auch nach dem Versand. Die Nachrichtenfelder bleiben für die
Prüfwertbildung bytegenau. Urheber kommen allein aus der Outbox. Der Rollenpfad verarbeitet die Nachricht
in der vorgesehenen Transaktionsgrenze. Ein globales `handledAt` kann nicht als gemeinsamer Empfangsmarker
für mehrere Abonnements dienen. `ProcessStarter` kann Instanzen anlegen. Die Rolle `process` benötigt für
SPEC-462 Nr. 6 zusätzlich den gemeinsamen Eingang für Vormerkung und Instanzanlage unter der
Korrelationssperre. Der Prozesshandler verwendet `occurredAt` und `causes` aus dem Outbox-Trace. Bis der
Fachhandler bindbar ist, gilt der Anschluss allein als Dispatch-Beleg. Für erklärte Verbraucher gelten
Auswahl und Quittung nach SPEC-492 Nr. 8. `receive` liefert vor `READY` und nach dem Aufnahmestopp `RETRY`
(SPEC-428 Nr. 2 b)).

Die explizite Brokerbindung erzeugt Abonnements nur für vorhandene Kernhandler und die bei der
Initialisierung erklärten Verbraucher. Der Prozessfilter übernimmt die Grundtypen des Kernwriters und die
Modul- und Anwendungsdeklarationen für Trigger und Warteschritte nach SPEC-005 Nr. 5. Der Nachrichtenport
nimmt neue Arbeit nach erfolgreicher Brokerprüfung und dem Lebenszyklussignal in `READY` an. Intake
und Lebenszyklus verwenden dieselbe Zustandszelle. Ein Zustellversuch nach dem Zustandswechsel zu
`SHUTTING_DOWN` muss auch vor `stopWorkers` ohne neue Transaktion bleiben. Erreicht der Lebenszyklus
`CLOSED` bei gehaltenem Commit, führt der anschließende Commit zu `RETRY`. Bei der Wiederholung bleibt
die festgeschriebene Wirkung einmalig. Vor `CLOSED` darf eine bereits angenommene und erfolgreich
festgeschriebene Zustellung quittiert werden. Die konkurrierende und wiederholte Ansteuerung derselben
erfolgreichen Brokerprüfung ruft den Adapter insgesamt einmal auf.
Die neutrale Testkomposition verwendet dieselbe Bindung und den produktiven Writer.

Kernhandler erhalten Mandant, Ereigniskennung, bestätigte Zeit und Urheber in der Transaktion der
Trace-Prüfung. Benötigte erste Sperren werden vor der Trace-Abfrage angefordert. Erklärte Verbraucher
erhalten nach dem bestätigten Prüfcommit eine eigene Hülle mit den Transportfeldern nach SPEC-492 Nr. 2.
SPEC-492 Nr. 8 g) lässt den Aufruf eigener Driving Ports zu. Der Prüflauf hält außen keine Transaktion
offen, weil deren Aufrufe sonst an der Grenze für verschachtelte Transaktionen scheitern würden.
Die Quittung folgt auf alle erfolgreichen Aufrufe. Die fachlichen Kernrollenfolgen behält §1.

Den Digest prüft ein unabhängig berechneter Bytevektor. Die PostgreSQL-Fälle halten zusätzlich falsche
Header, geänderten Typ und Body, Alt-Digest, die exakte Fristgrenze und fehlende Urheber gegen die
Abweisungsreihenfolge. Der Commit-Haltepunkt beobachtet die ausstehende Bestätigung, der Rollbackfall
erhält den bisherigen Bestand. Wiederholung über zwei Abonnements und ein erneut gelieferter Callback
prüfen die Rollentrennung.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet. Dispatch-Grenze und Träger für `recalculation`,
`process` und erklärte Verbraucher sind anhand von SPEC-026, SPEC-462 Nr. 6 und SPEC-492 Nr. 8 festgehalten.
Für das erste Profil ist der Übergangsbeleg unten vor dem Claim am festgehaltenen Quellstand zu führen.
Der Planstatus allein ersetzt den Beleg nicht.

- **Erstprofil:** Im vorhandenen PostgreSQL-Durchstich-Aufbau das Schema für `Basiskomposition` neu aus dem
  gepinnten Grundschema erzeugen. Vor dem ersten Writer und vor Freigabe des Testadapters liefert die Abfrage
  `SELECT count(*) FROM blf_outbox` auf genau dieser Datenbank `0`. Der Beleg nennt Quellstand und
  Schemaerzeugung, die frische DB fasst alle Mandanten. Der Testadapter hat in diesem Aufbau keine frühere
  Zustellung. Ein separater Bestandsaufbau zeigt auf gleichem Schema eine ausstehende Altzeile und eine lokal
  abgeschlossene Altzeile, jeweils mit altem Body-Prüfwert. Die nachstehende Freigabeprüfung erkennt die
  ausstehende Zeile; die abgeschlossene bleibt nach SPEC-492 Nr. 7 d) vom Brokerübergang ausgeschlossen.
  Beide Altzeilen und ihre Prüfwerte bleiben unverändert. Die endgültige Intake-Abweisung einer zugestellten
  Altzeile und die Verarbeitung der Neuzeile nach SPEC-402 Nr. 3 g) und h) gehören zum Lieferbeleg.
- **Übernahme einer Installation:** Vor Freigabe alle Altwriter und andere Nachrichtenproduzenten am
  Umschaltpunkt anhalten. Nach vollständiger lokaler Verarbeitung und bei weiterhin stillstehenden Writern
  muss `SELECT count(*) FROM blf_outbox WHERE sent_at IS NULL` auf der gemeinsamen Datenbank installationsweit
  `0` liefern. Falls vorher ein Broker im Einsatz war, ist die Abarbeitung aller betroffenen Abonnements
  zusätzlich am tatsächlichen Adapter nachzuweisen. Das PostgreSQL-Ergebnis allein erfasst keinen
  Broker-Rückstand. Bei nicht belegbarer Abarbeitung braucht die Bestandsübernahme einen eigenen fachlichen
  Wiederanlaufentscheid. SPEC-402 Nr. 3 g) und h) gilt ohne Umschreiben historischer Prüfwerte.

**Vorabbeleg für das Erstprofil (2026-12-09):** `make durchstich` bestand auf Hauptstand `e6e48b4a6` mit
der isolierten Ergänzung `MessageIntakeTransitionProbe`. Beide PostgreSQL-Fälle bestanden. Der erste Fall
erzeugte das Schema mit `Referenzschema.registry(Basiskomposition.registry())` und las vor Anlage eines
Mandanten oder Writers installationsweit null Outbox-Zeilen. Der zweite ließ den bestehenden Writer zwei
Altzeilen mit dem Digest über den Body schreiben. Nach `markHandled` blieben beide ausstehend. `markSent`
nahm genau die zweite Zeile aus der Auswahl. `trace` lieferte für beide den ursprünglichen Digest.
Der Beleg gilt für das neu eingerichtete Profil. Die Übernahme eines Betreiberbestands folgt der gesonderten
Freigabeprüfung oben. Die spätere Intake-Abweisung und die eventuelle Verarbeitung der Neuzeile werden mit
dem Produktport geprüft.

**Rückführungen:**

- `in-progress` → `next`: Es zeigt sich, dass fachliche Rollenhandler oder eine Bestandsübernahme einen eigenen
  Lieferumfang brauchen.
- `in-progress` → `open`: Die produktive Bindung einer benötigten Rolle oder die Entscheidung zum Prüfwertbestand fehlt.

## 5. Closure-Trigger

Port und Produktionsbindung liegen auf dem Hauptzweig. Zustellentscheid und Persistenzwirkung sind dort
unabhängig geprüft, die Gates sind grün und §7 enthält den Lerneintrag. Der Produktivport steht
[slice-153](../in-progress/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
für `MSG-CT-15` zur Verfügung.

## 6. Risiken und offene Punkte

- Ein alter Body-Prüfwert ergibt bei eingehender Altzustellung `EVENT_MESSAGE_MISMATCH`. Der Übergangsbeleg
  trägt ausschließlich das nachgewiesene Profil. **Ausgang: entfallen im bezeugten Erstprofil.**
  Die PostgreSQL-Probe liest beide Altprüfwerte unverändert zurück und weist eine Altzustellung ohne Wirkung ab.
  Die Freigabe für Betreiberbestände richtet sich nach §4.
- Ein Empfangsvermerk wirkt versehentlich über mehrere Rollen. **Ausgang: entfallen.**
  Die Rollen erhalten je einen eigenen Versuch. Die Probe belässt die Wiederholung bei der jeweiligen Rolle.

## 7. Closure-Notiz

- **Prüfstand:** `b9bbdd61` bestand Vollgate, PostgreSQL-, Keycloak- und Gesamtweg. Der fokussierte
  PostgreSQL-Nachweis auf `af7b3e66` belegt zusätzlich die Fälle des Ports und des regulären Objektwriters.
- **Was hat funktioniert:** Der Writer bindet Typ, Mandant, Kennung und Body an denselben Digest.
  Der Port verifiziert den Trace und behandelt wiederholte Zustellungen je Rolle. Der Kern entscheidet die
  Quittung nach dem Commit gegen den Lifecycle-Zustand. Der späte Commit bleibt im realen PostgreSQL-Fall
  bestehen und die wiederholte Zustellung hinterlässt dieselbe einmalige Wirkung.
- **Was ging anders als geplant:** Eine SQL-NULL im regulären Prüfwertfeld weist das Schema ab. Der mögliche
  fehlende Prüfwert wird am Vertrag geprüft. Der Datenbankfall verwendet einen vorhandenen falschen Prüfwert.
  Erklärte Verbraucher rufen öffentliche Ports erst nach der bestätigten Trace-Prüfung in ihrer Transaktion auf.
- **Steering-Loop-Eintrag:** Der PG-Haltepunkt verankert die Abschaltfrist zwischen Zustellannahme und Commit.
  Ein ACK vor der Frist und ein RETRY nach CLOSED prüfen beide Seiten derselben Lifecycle-Grenze.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-277-code.md) ·
  [Schlussnachschau](../../../reviews/2026-12-09-slice-277-code-r3.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-277-verifikation.md).
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-277.md).
- **Folge-Slices:**
  [Slice 153](../in-progress/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md),
  Slice 278 und Slice 288 für die fachlichen Handler. Der produktive Brokeradapter folgt in seiner Adapterwelle.


## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`).
Pfade und Zusagen berühren den bestehenden Scope des BLF-Kerns.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
(ein Beleg). Die Porttests prüfen daher Eingabebindung, Fehlerfolgen und Wirkungen am realen Kernport.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
