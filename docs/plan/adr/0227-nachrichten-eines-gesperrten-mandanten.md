# ADR-0227: Nachrichten eines gesperrten Mandanten quittieren und ruhen lassen

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und c),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) und [ADR-0006](0006-transaktionale-outbox.md) — beide bleiben,
[ADR-0081](0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) —
ergänzt um Einträge ohne Ablauf

**Schärft:** [SPEC-057](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-92`),
[SPEC-301](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 5 b) und Nr. 6,
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 6 g),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3 c),
[SPEC-429](../../../spec/specification.md#spec-429--messaging-port-vertrag-und-adapter) Nr. 6,
[SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 1 und Nr. 5,
[SPEC-486](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns),
[ARC-101](../../../spec/architecture.md#arc-101), [ARC-104](../../../spec/architecture.md#arc-104)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Mit Messaging-Adapter teilen sich alle Mandanten einer Installation die Ziele und je Rolle ein Abonnement. Wird ein
Mandant gesperrt, können Nachrichten von ihm noch im Broker liegen. Für sie gelten vier Festlegungen zugleich:

- Aufträge ruhen und werden nach dem Aufheben verarbeitet; die Daten bleiben unverändert
  ([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b)).
- `RETRY` wiederholt ohne Höchstzahl, und eine dauerhaft scheiternde Nachricht kann spätere aufhalten. Bei Kafka liest
  der Adapter die Partition ab ihr erneut.
- Nach `EVENT_CAUSES_RETENTION` (Default 30 Tage) weist die Verarbeitung ein Ereignis endgültig ab. Eine Sperre kann
  länger dauern.
- Nach dem Versand entfällt der Inhalt in der Outbox. Die Zeile reicht nicht, um ein Ereignis später zu verarbeiten.

Für die Zustellung ohne Messaging-Adapter ist das Ruhen festgelegt
([SPEC-492](../../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 5): Dort liegt der Inhalt
noch in der Outbox. Zu den Rollen `recalculation` und `process` am Broker sagte die Spezifikation nichts. Gebaut sind
zwei verschiedene Antworten: `RETRY` bei der Neuberechnung, Verarbeiten trotz Sperre bei den Prozessen.

## Entscheidung

Wir wählen **Quittieren und Ruhen beim Mandanten**:

1. Der Empfang prüft die Nachricht wie jede andere und quittiert sie nach dem Commit, nie mit `RETRY` wegen der Sperre.
2. Die Rolle `recalculation` legt die Aufträge an. Sie ruhen, weil kein Worker Aufträge eines gesperrten Mandanten
   übernimmt, und laufen nach dem Aufheben.
3. Die Rolle `process` ändert keine Instanz. Sie hält das Ereignis als ruhendes fest: Typ, Art der
   Änderung, Kennungen, Version, Zeitpunkt des Entstehens und Urheber, ohne weiteren Inhalt. Die Arbeit
   `PROCESS_RESTING_EVENT` verarbeitet es, sobald der Mandant wieder aktiv ist.
4. Die Aufbewahrungsfrist gilt beim Empfang. Ein ruhendes Ereignis läuft nicht ab; der Löschlauf entfernt es.

**Warum die Rollen verschieden ruhen:** Ein Auftrag der Neuberechnung ist selbst die ruhende Form, die
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) nennt. Die Verarbeitung für Prozesse ändert
dagegen den Zustand von Instanzen, legt neue an und führt Abbrüche mit Audit aus.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `RETRY`, bis die Sperre endet | Kein neuer Datensatz | Hält Nachrichten anderer Mandanten auf; nach der Frist ist das Ereignis für Prozesse verloren |
| **B — Quittieren und beim Mandanten ruhen lassen (gewählt)** | Andere Mandanten laufen; kein Verlust durch eine lange Sperre | Eine Tabelle und eine Arbeit mehr; Urheber bleiben über die Frist hinaus gespeichert |
| C — Quittieren und aus vorhandenem Bestand nachholen | Keine neue Tabelle | Trägt nur die Neuberechnung (offene Urheber), und dort erst nach Ablauf der Frist; für Prozesse müsste die Outbox den Inhalt nach dem Versand behalten, gegen [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) |
| D — Trotz Sperre verarbeiten | Kein Aufwand bei Prozessen | Ändert Instanzen und führt Abbrüche in der Sperre aus, gegen [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) |
| E — Ziele oder Abonnements je Mandant | `RETRY` träfe nur den eigenen Mandanten | Der Betreiber legt je Mandant Ziele an; der Verlust nach der Frist bleibt; löst [ADR-0055](0055-messaging-port-ohne-produktvorgabe.md) in Teilen ab |

## Konsequenzen

- Positiv: Eine Sperre wirkt auf keinen anderen Mandanten, und ihre Dauer kostet kein rechtzeitig zugestelltes Ereignis.
- Negativ: `blf-process` erhält eine Tabelle, `BackgroundWork` einen Wert in `blf-api`.
- Akzeptiert, Bedrohung `THR-069`: „Der Bestand erwarteter Ereignisse wächst mit jeder verarbeiteten Änderung und hält
  die Urheber für die Dauer der Aufbewahrungsfrist.“ Ruhende Ereignisse halten Urheber ohne Frist. Tragbar, weil ein
  gesperrter Mandant keine Commands annimmt: Die Menge ist auf das beim Sperren Unverarbeitete begrenzt, dazu Ereignisse
  aus dem Anwenden der Ablage.
- Akzeptiert: [ADR-0081](0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  nimmt `THR-069` für Einträge mit Ablauf hin; diese Entscheidung ergänzt ruhende Ereignisse ohne Ablauf. Scheitert
  eines nach dem Aufheben dauerhaft, bleibt es mit seinen Urhebern, bis die Ursache behoben ist; jeder Versuch zählt in
  `blf.events.processing.failed`.
  Ruht ein auslösendes Ereignis länger als die Frist, zählt ein davor verarbeitetes erwartetes nicht mehr
  ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Warten auf ein Ereignis“).
- Akzeptiert: Lief die Frist eines Warteschritts in der Sperre ab, kann der Ablauf vor dem ruhenden Ereignis wirken. Der
  Worker ruft die ruhenden zuerst; bei mehreren Replikaten ist das nicht zugesagt. Ohne Broker gilt dasselbe.
- Akzeptiert: Kommt eine Nachricht erst nach Ablauf der Frist an, wird sie wie bisher abgewiesen.
- Voraussetzung: [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) nimmt das Festhalten
  zugestellter Ereignisse von „seine Daten bleiben unverändert“ aus, und
  [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) sagt, dass ein
  rechtzeitig zugestelltes Ereignis nach der Sperre auch nach Fristende wirkt. Ohne den zweiten Satz
  gilt die Entscheidung nicht in Punkt 4.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| `RETRY` im gesperrten Mandanten, je Rolle | Fall „Nachricht im gesperrten Mandanten“ je Rolle | `make test` |
| Rolle `process` prüft den Zustand nicht | derselbe Fall: Instanz unverändert | `make test` |
| Eintrag und Quittung in getrennten Transaktionen | Fall „Abbruch vor dem Commit“ | `make integration-test-blf-persistence-postgresql` |
| Ruhendes Ereignis nach der Frist verworfen | Fall „Aufheben nach Fristende“ | `make test` |
| Zustand allein bei der Auswahl geprüft | Fall „Erneut gesperrt vor der Verarbeitung“ | `make test` |
| Vorhandener `ExpectedEvent` beim Empfang nicht beachtet | Fall „Vor der Sperre verarbeitet, in ihr erneut zugestellt“ | `make test` |
| Gescheiterte Verarbeitung nicht gezählt | Fall „Ruhendes Ereignis scheitert dauerhaft“ | `make test` |
| Eintrag trägt ein weiteres Feld | `SEC-92` | `make security-negative-test` (Soll, wie unten) |
| Eintrag beim Löschlauf vergessen | Fall „Löschlauf“ | `make integration-test-blf-persistence-postgresql` |
| `RETRY` hält einen anderen Mandanten auf | `MSG-E2E-011` | `make e2e-distributed` (Soll, [SPEC-136](../../../spec/specification.md#spec-136--zielbild-der-gates)) |

## Re-Evaluierungs-Trigger

- Ein Betreiber meldet, dass ruhende Ereignisse eines Mandanten seine Datenhaltung belasten oder Löschfristen für
  Urheber verletzen.
- Eine Änderung der Spezifikation führt Ziele oder Abonnements je Mandant ein.

Ort der Meldung: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | — |
| 2026-12-25 | Weiter Proposed: Kontext und Signal an die Spezifikation angepasst | — |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0227`.
