# ADR-0023: Audit-Aufbewahrung und Manipulationserkennung

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance), [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [ADR-0006](0006-transaktionale-outbox.md), [ADR-0014](0014-solid-und-architecture-fitness-functions.md)

**Schärft:** [`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht), [`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis), [`SPEC-191`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-192`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-193`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-207`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel), [`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister), [`SPEC-198`](../../../spec/spezifikation.md#3-defaults-und-konstanten), [`ARC-056`](../../../spec/architecture.md#1-komponenten-übersicht)

## Kontext

[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) verlangt append-only erfasste Audit-Ereignisse mit 12 Monaten im Online-Speicher und danach im Archiv bis zum Ablauf der regulatorischen Frist; [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) verlangt, dass eine Manipulation am Audit-Speicher erkennbar ist, eine verfahrensgemäße Entfernung die Prüfung der übrigen Ereignisse aber besteht. Der Anwendungspfad lehnt Änderung und Löschung ab ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)); zu lösen ist, wie ein Eingriff am Speicher selbst auffällt, etwa durch einen Administrator der Datenhaltung, und wie die Entfernung nach der Frist die Nachweiskette nicht bricht.

Entscheidungsdruck: Datenbankrechte allein verhindern keinen Eingriff eines privilegierten Betreibers. Die Lösung muss in der Embedded Runtime ohne Netzdienst laufen, weil die Kernfunktionen in einem JVM-Prozess aufrufbar bleiben und fehlende verteilte Infrastruktur sie nicht scheitern lassen darf ([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur), [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)). Und sie darf den Schreibdurchsatz nicht unter die Zielwerte drücken ([`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance), [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)), denn nach [ADR-0006](0006-transaktionale-outbox.md) entsteht das Audit-Ereignis in der Transaktion der Mutation.

## Entscheidung

Wir wählen **eine Hash-Kette je Installation mit Prüfpunkten, die der Host mit einem Laufzeit-Signaturverfahren signiert** ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)).

1. Jede Installation führt genau eine Kette mit eigener Wurzel; Ereignis und Kettenglied entstehen in der Transaktion der Mutation ([ADR-0006](0006-transaktionale-outbox.md)), und das Anfügen ist deren letzter Schritt.
2. Ein Prüfpunkt signiert den Kettenkopf und den Anker der Entfernung. Er entsteht täglich ([`SPEC-193`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) und bei jedem Lauf des Aufbewahrungsverfahrens, damit das Verfahren Ereignisse legitim entfernen kann, ohne die Kette der verbleibenden Ereignisse zu brechen; jede andere Entfernung hat keinen Prüfpunkt und fällt auf.
3. Die Signatur folgt einem eigenen Laufzeit-Verfahren mit Schlüssel beim Host und Prüfung ohne Netz ([`SPEC-207`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), nicht dem Verfahren der Release-Signatur: Dessen Vertrauensanker ist die Identität des Build-Workflows ([`SPEC-198`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), und es hängt an einem externen Dienst, den eine Embedded-Installation nicht voraussetzen darf.
4. Das Zeitfenster zwischen dem jüngsten Prüfpunkt und der Prüfung bleibt als Restrisiko in `THR-003` ausgewiesen ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)); das Intervall ist konfigurierbar.
5. Audit-Ereignisse tragen nur Kennungen und keine Klartext-Personendaten ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nur Datenbankrechte und Trigger, die `UPDATE` und `DELETE` verweigern | Einfach, ohne zusätzliche Daten, in jeder Datenhaltung vorhanden | Ein privilegierter Betreiber umgeht Rechte und Trigger; eine Manipulation bleibt unbemerkt, die Erkennbarkeit aus [`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ist nicht erfüllt |
| **B — Hash-Kette je Installation, Host-signierte Prüfpunkte** | Erkennt Änderung, Entfernung und Einfügung; läuft in Embedded und Distributed ohne Netzdienst; ein Prüfpunkt je Aufbewahrungslauf hält die Kette der verbleibenden Ereignisse prüfbar | Das Anfügen sperrt den Kettenkopf der Installation bis zum Commit und serialisiert die Mutationen; ein Eingriff nach dem jüngsten Prüfpunkt bleibt bis zum nächsten unerkannt; der Host verwaltet den Signaturschlüssel |
| C — Hash-Ketten je Partition (etwa je Aggregat oder Batch) mit einem Prüfpunkt über die Köpfe | Appends verschiedener Partitionen laufen ohne gemeinsame Sperre, der Durchsatz skaliert mit der Zahl der Partitionen | Die Reihenfolge ist nur je Partition prüfbar; eine ganze Partitionskette kann unbemerkt fehlen, wenn der Prüfpunkt die Menge der Köpfe nicht vollständig bindet; Aufbewahrungslauf und Prüfung werden aufwendiger; die Partitionierung ist eine zusätzliche Festlegung |
| D — Unveränderlicher Objektspeicher (WORM, etwa Objektsperre) als Archiv | Verhindert Änderung auf Speicherebene, auch für Betreiber | Schützt nur das Archiv, nicht die 12 Monate im Online-Speicher; bindet an ein Speicherprodukt und verlangt im Embedded-Betrieb einen zusätzlichen Dienst ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); die Entfernung nach der Frist ist an die Sperrfrist des Produkts gebunden |
| E — Externer Transparency-Log-Dienst | Starke Nachweiskraft durch einen Dritten | Netzabhängigkeit für jede Installation, auch für Embedded ([`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)); zusätzlicher Dienst im Betrieb; Prüfpunkte verlassen die Installation |

## Konsequenzen

- Positiv: Eine Manipulation am Speicher wird erkennbar, ohne die Embedded Runtime an einen Dienst zu binden; die Prüfung ist ein lokaler Lauf über Kette und Prüfpunkte.
- Positiv: Die Entfernung nach der regulatorischen Frist bleibt nachvollziehbar und prüfbar, weil das Verfahren einen signierten Prüfpunkt mit dem Anker setzt.
- Negativ: Alle Mutationen einer Installation und die Recalculation-Aufträge, die Audit-Ereignisse erzeugen, serialisieren am Kettenkopf; die Sperrdauer ist durch das Anfügen als letzten Schritt der Transaktion begrenzt, die Lastmessung mit aktiver Kette ([`SPEC-203`](../../../spec/spezifikation.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) weist den Einfluss aus.
- Negativ: Zwischen zwei Prüfpunkten ist ein Eingriff erst mit dem nächsten nachweisbar; das Intervall ist konfigurierbar.
- Folgepflicht: Schlüssel und Ablageort der Prüfpunkte liegen beim Host; der Security Owner ([`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben)) verantwortet Besetzung und Rotation.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Der Audit-Port bietet nur `append`; kein Modul schreibt oder löscht Audit-Ereignisse außerhalb von Audit-Port und Aufbewahrungsverfahren ([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis)) | `make architecture-check` |
| Security-Negativtest | `SEC-13`: Änderung und Löschung über den Anwendungspfad abgelehnt; ein geänderter, entfernter oder eingefügter Eintrag bricht die Kette bzw. widerspricht einem Prüfpunkt und wird gemeldet; nach dem Aufbewahrungsverfahren besteht die Prüfung ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Lastmessung | Die Zielwerte von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) und [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) gelten mit aktiver Kette ([`SPEC-203`](../../../spec/spezifikation.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) | `make performance-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `SEC-13` einen Eingriff am Speicher nicht meldet oder die Kette nach einem Lauf des Aufbewahrungsverfahrens nicht mehr prüfbar ist;
- die Lastmessung mit aktiver Kette ([`SPEC-203`](../../../spec/spezifikation.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) einen Zielwert von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) oder die Mindest-Beschleunigung von [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verfehlt und der Anteil der Sperrwartezeit am Kettenkopf der größte Anteil der Schreibzeit ist (dann Option C bewerten);
- die regulatorische Frist eines Auftraggebers einen Speicher mit Sperrfrist (WORM) verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
