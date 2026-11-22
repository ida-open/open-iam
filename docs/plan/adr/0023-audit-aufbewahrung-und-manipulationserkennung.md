# ADR-0023: Audit-Aufbewahrung und Manipulationserkennung

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-und-privilegientrennung), [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [ADR-0006](0006-transaktionale-outbox.md), [ADR-0011](0011-threat-modeling-und-security-architecture.md)

**Schärft:** [`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis), [`SPEC-191`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-192`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-193`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)

## Kontext

[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) verlangt append-only erfasste Audit-Ereignisse mit einer Aufbewahrung von 12 Monaten im Online-Speicher und danach im Archiv bis zum Ablauf der regulatorischen Frist; [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-und-privilegientrennung) verlangt, dass eine Manipulation am Speicher erkennbar ist. Der Anwendungspfad lehnt Änderung und Löschung ab ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)); offen ist, wie ein Eingriff am Speicher selbst auffällt, etwa durch einen Administrator der Datenbank, und wie die Entfernung nach der Frist die Nachweiskette nicht bricht.

Entscheidungsdruck: Datenbankrechte allein verhindern keinen Eingriff eines privilegierten Betreibers, und die Lösung muss in der Embedded Runtime ohne zusätzlichen Dienst laufen ([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)).

## Entscheidung

Wir wählen **eine Hash-Verkettung der Audit-Ereignisse mit täglich signiertem Kettenkopf** ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)).

1. Jedes Ereignis trägt `previousHash` und `eventHash` über seinen kanonischen Inhalt; die Hashes werden in derselben Transaktion wie das Ereignis geschrieben ([ADR-0006](0006-transaktionale-outbox.md)).
2. Der Kettenkopf wird im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` (24 h, [`SPEC-193`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) mit dem Verfahren der Release-Signatur ([`SPEC-168`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) signiert und getrennt vom Audit-Speicher abgelegt.
3. Das Aufbewahrungsverfahren überführt Ereignisse nach `AUDIT_ONLINE_RETENTION` (12 Monate, [`SPEC-191`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) unverändert ins Archiv und entfernt sie dort erst nach `AUDIT_ARCHIVE_RETENTION` ([`SPEC-192`](../../../spec/spezifikation.md#3-defaults-und-konstanten)); jeder Lauf ist ein Ereignis und trägt den Hash des letzten entfernten Ereignisses als Anker.
4. Audit-Ereignisse tragen nur Kennungen und keine Klartext-Personendaten ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Datenbankrechte und Trigger, die `UPDATE` und `DELETE` verweigern | Einfach, ohne zusätzliche Daten, in jeder Datenbank vorhanden | Ein privilegierter Betreiber umgeht Rechte und Trigger; eine Manipulation bleibt unbemerkt, die Anforderung der Erkennbarkeit ist nicht erfüllt |
| **B — Hash-Kette mit täglich signiertem Kettenkopf** | Erkennt Änderung, Entfernung und Einfügung ohne zusätzlichen Dienst; in Embedded und Distributed gleich; die Signatur beweist den Stand zu einem Zeitpunkt | Ein Eingriff innerhalb des Signaturintervalls ist erst am nächsten Kettenkopf nachweisbar; Verwaltung der Signaturidentität und Archivierung der Köpfe nötig; die Entfernung nach der Frist braucht den Anker im Ereignis |
| C — Unveränderlicher Objektspeicher (WORM, etwa Objektsperre) als Archiv | Verhindert Änderung auf Speicherebene, auch für Betreiber | Bindet an ein Speicherprodukt und verlangt einen zusätzlichen Dienst im Embedded-Betrieb ([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)); die Entfernung nach der Frist ist an die Sperrfrist des Produkts gebunden |
| D — Externer manipulationssicherer Log-Dienst (Transparency Log) | Starke Nachweiskraft durch Dritte | Zusätzlicher Dienst mit Netzabhängigkeit; die Gates laufen ohne Netz ([`AGENTS.md`](../../../AGENTS.md#31-docker-only)); Audit-Daten verlassen die Installation |

## Konsequenzen

- Positiv: Eine Manipulation wird erkennbar, ohne die Embedded Runtime an einen Dienst zu binden; die Prüfung ist ein lokaler Lauf über die Kette.
- Positiv: Die Entfernung nach der regulatorischen Frist bleibt nachvollziehbar, weil das Entfernen selbst ein Ereignis mit Anker ist.
- Negativ: Zwischen zwei Kettenköpfen ist ein Eingriff erst mit dem nächsten Kopf nachweisbar; das Intervall ist konfigurierbar.
- Negativ: Das Anfügen eines Ereignisses serialisiert über den Hash des Vorgängers und begrenzt die Parallelität des Audit-Pfads; die Leistungsmessung ([`SPEC-203`](../../../spec/spezifikation.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) weist den Einfluss aus.
- Folgepflicht: Die Signaturidentität des Kettenkopfs und der Ablageort der Köpfe liegen beim Host; der Security Owner ([`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben)) verantwortet sie.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Der Audit-Port bietet nur `append`; kein Modul schreibt oder löscht Audit-Ereignisse außerhalb von Audit-Port und Aufbewahrungsverfahren ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)) | `make architecture-check` |
| Security-Negativtest | `SEC-13`: Änderung und Löschung über den Anwendungspfad abgelehnt; ein geänderter, entfernter oder eingefügter Eintrag bricht die Kette und wird gemeldet ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `SEC-13` einen Eingriff am Speicher nicht meldet oder die Kette nach einem Lauf des Aufbewahrungsverfahrens nicht mehr prüfbar ist;
- die Leistungsmessung ([`SPEC-203`](../../../spec/spezifikation.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) die Serialisierung über die Kette als Engpass der Schreibzeit ausweist (Messgröße: Anteil des Audit-Anfügens an der Schreibzeit über dem Zielwert von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance));
- die regulatorische Frist eines Auftraggebers einen Speicher mit Sperrfrist (WORM) verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
