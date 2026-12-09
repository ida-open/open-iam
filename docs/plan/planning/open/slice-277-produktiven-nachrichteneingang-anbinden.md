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

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** `blf-engine` verarbeitet Brokerzustellungen über `MessageIntakePort` mit geprüftem Mandanten,
Prüfwert und Urhebern und quittiert gegenüber dem Adapter zum spezifizierten Zeitpunkt.

**Abgrenzung:** [slice-153](slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md) baut
`MSG-CT-15` mit dem Mittel für eine ausstehende Verarbeitung und
bindet den Fall an die Kernumsetzung. Brokerprodukte, Broker-Initialisierung und Aufbewahrungsworker
haben eigene Träger. Der lokale Versand- und Verarbeitungspfad behält seine eigenen Quittungsregeln.

## 2. Definition of Done

- [ ] Der produktive Port ordnet gebundene Abonnements den Rollen zu. Er leitet den Mandanten aus der Nachricht
      ab, liest den `OutboxTrace` in der Mandantentransaktion und prüft Frist und `CauseSet` vor dem Prüfwert.
- [ ] Eine gültige Nachricht nutzt den gebundenen fachlichen Verbraucher. Ein gezielter Test je Rolle und ein
      erneuter Empfang derselben `eventId` belegen idempotente Kernwirkungen und den Zustellvertrag für
      erklärte Verbraucher.
- [ ] Tests am Port belegen Commit vor `ACKNOWLEDGE`, endgültige Abweisung ohne Wirkung und `RETRY` bei
      temporärem Fehler oder Rollback. Der Integritätsfall verändert Prüfwertfelder und prüft die Abweisungsmetrik.
- [ ] `make gates` grün.
- [ ] Unabhängiger Review und Verifikation unter `docs/reviews/` mit geprüftem Commit.
- [ ] Dokumentation angepasst, soweit ein öffentlicher Vertrag oder seine Bedienung berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [ ] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [ ] Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`: Nachrichteneingang und `OutboxEventWriter` | neu / Update | Eingang an `UnitOfWork` und `OutboxStore.trace` binden. Der Schreiber bildet den derzeitigen Prüfwert aus dem Body. Sender und Empfänger brauchen gemeinsam dieselbe längenkodierte Form aus `SPEC-402` Nr. 3 g). |
| `blf-engine`: `RecalculationScheduler` und Bindung der Teilnehmer | Update | Bestehende fachliche Verarbeitung für Neuberechnung, Prozesse und erklärte Verbraucher nach bestandener Eingangsprüfung anbinden. |
| `blf-engine`: Tests am Driving Port | neu | Zustellung, falscher Mandant und veränderter Prüfwert, exakte Fristgrenze, Zustellung vor `sentAt`, Rollenfilter, Doppelzustellung und Commitfehler. |

`OutboxStore.trace` liefert die Metadaten auch nach dem Versand. Die Nachrichtenfelder bleiben für die
Prüfwertbildung bytegenau. Urheber kommen allein aus der Outbox. Der Rollenpfad verarbeitet die Nachricht
in der vorgesehenen Transaktionsgrenze. Ein globales `handledAt` kann nicht als gemeinsamer Empfangsmarker
für mehrere Abonnements dienen. Beim Prozesspfad nutzt die Komposition den vorhandenen `ProcessStarter`
und die spezifizierte Vormerkung für wartende Instanzen.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet. Die Implementierungsträger für die vorgesehenen Rollen
sind anhand von `SPEC-026`, `SPEC-462` Nr. 6 und `SPEC-492` Nr. 8 benannt. Für ausstehende und bereits versandte
Altzeilen liegt ein Übergangsbeleg vor. `SPEC-402` Nr. 3 g) und h) bindet den Übergang an die unveränderlichen
Outbox-Zeilen und Nachrichten sowie an die Prüfung über die vier längenkodierten Nachrichtenfelder bei jeder
Zustellung. Für fachliche Folgen aus abgewiesenen Altzeilen ist der Nachhol- oder Wiederanlaufweg geklärt.

**Rückführungen:**

- `in-progress` → `next`: Es zeigt sich, dass fachliche Rollenhandler oder eine Bestandsübernahme einen eigenen
  Lieferumfang brauchen.
- `in-progress` → `open`: Die produktive Bindung einer benötigten Rolle oder die Entscheidung zum Prüfwertbestand fehlt.

## 5. Closure-Trigger

Port und Produktionsbindung liegen auf dem Hauptzweig. Zustellentscheid und Persistenzwirkung sind dort
unabhängig geprüft, die Gates sind grün und §7 enthält den Lerneintrag. Der Produktivport steht
[slice-153](slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
für `MSG-CT-15` zur Verfügung.

## 6. Risiken und offene Punkte

- Ein alter Body-Prüfwert weist bereits ausstehende Zustellungen ab. **Ausgang:** bei Closure.
- Ein Empfangsvermerk wirkt versehentlich über mehrere Rollen. **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** [slice-153](slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md).
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`).
Pfade und Zusagen berühren den bestehenden Scope des BLF-Kerns.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
(ein Beleg). Die Porttests prüfen daher Eingabebindung, Fehlerfolgen und Wirkungen am realen Kernport.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
