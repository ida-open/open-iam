# ADR-0059: Sammelanfrage als gemeinsam eingereichte Einzelanfragen

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[`LH-FA-40`](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)

**Schärft:** [`ARC-077`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-329`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-436`](../../../spec/specification.md#spec-436--sammelanfrage),
[`SPEC-437`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-314`](../../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz)

## Kontext

[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n) verlangt, mehrere Zugriffe für
eine Identität gemeinsam zu prüfen und einzureichen, bei Genehmigung und Ausführung je Posten.

Entscheidungsdruck: Stellt die Anwendung die Anfragen einzeln, bleiben Konflikte zwischen ihnen beim Antrag unsichtbar,
weil die Funktionstrennung
([`LH-FA-40`](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod)) nur bestehende Zuweisungen prüft, und ein
Teil der Anfragen entsteht, während ein anderer abgewiesen wird.

## Entscheidung

Wir wählen **Sammelanfragen als gewöhnliche Einzelanfragen mit gemeinsamer Sammelkennung, die in einer Transaktion
entstehen und vorher gegeneinander geprüft werden**.

1. **Kein eigener Datensatz der Sammlung.** Jede Anfrage führt `bundleId`, auch in ihren Audit-Ereignissen
   ([`SPEC-314`](../../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz));
   Zustände, Stufen, Fristen, Leserechte und Ausführung bleiben die der Anfrage
   ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)).
2. **Dieselbe Prüfung wie einzeln.** Je Posten läuft die Funktion des Antrags, wie im Bestellkatalog
   ([ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)); Funktionstrennung und Kardinalität
   sehen die übrigen Posten als bestehend. Anders als beim einzelnen Antrag bricht sie nicht beim ersten Fehler ab:
   Vorschau und Abweisung nennen je Posten jeden Grund, soweit er nach einem früheren Fehler noch bestimmbar ist
   ([`SPEC-436`](../../../spec/specification.md#spec-436--sammelanfrage)).
3. **Ganz oder gar nicht nur beim Einreichen.** Ein unzulässiger Posten verhindert alle; nach dem Einreichen hängt keine
   Anfrage an einer anderen.
4. **Enger Umfang.** Eine Identität, nur Anfragen der Art Zuweisung (keine Entzüge), auf Rollen und Zugriffe,
   Höchstzahl je Installation
   ([`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n),
   [`SPEC-436`](../../../spec/specification.md#spec-436--sammelanfrage) Nr. 2).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Einzelanfragen mit gemeinsamer Kennung, in einer Transaktion (gewählt)** | Genehmigung, Frist, Bericht und Leserechte bleiben unverändert; Konflikte der Posten fallen beim Einreichen auf | Keine gemeinsame Entscheidung; eine Transaktion über mehrere Anfragen |
| B — Eine Anfrage mit mehreren Posten und eigenem Zustand | Ein Vorgang für Antragsteller und Genehmigende | Posten haben verschiedene Genehmigende und Fristen; Teilzustände; das Lastenheft schließt ein gemeinsames Ergebnis aus |
| C — Die Anwendung stellt die Anfragen selbst nacheinander | Nichts im Framework | Konflikte zwischen den Posten bleiben unerkannt; bei einem Fehler bleibt ein Teil stehen |
| D — Zulässige Posten anlegen, unzulässige melden | Weniger Nacharbeit | Von einem Konfliktpaar entschiede die Reihenfolge, welcher Posten entsteht |

Zu den genannten Gründen:

| Option | Pro | Contra |
|---|---|---|
| **A — Je Posten jeder Grund (gewählt)** | Ein Antragsteller berichtigt in einem Durchgang | Die Prüfungen laufen auch nach einem Fehler und brauchen Regeln, wann eine entfällt |
| B — Je Posten der erste Fehler wie beim einzelnen Antrag | Dieselbe Funktion ohne Sonderweg | Jede Berichtigung brächte den nächsten Grund erst im folgenden Versuch |
| C — Allein ein Gesamtergebnis | Verrät am wenigsten | Der unzulässige Posten bliebe unbekannt |

## Konsequenzen

- Positiv: Konflikte zwischen den Posten nennt schon die Vorschau, auf beiden Seiten.
- Positiv: Genehmigende, Rezertifizierung und Berichte brauchen keinen neuen Begriff.
- Negativ: Ein Teil einer Sammelanfrage kann ausgeführt und ein anderer abgelehnt werden.
- Negativ: Konflikte mit früher gestellten offenen Anfragen zeigen sich erst bei Genehmigung oder Ausführung.
- Negativ: Die Vorschau erzeugt wie ein abgewiesener Antrag kein Audit; wer beantragen darf, erfährt so ohne Spur, was
  eine Abweisung nennt.
- Negativ: Das Einreichen hält die Serialisierung je Person über mehrere Prüfungen; die Höchstzahl begrenzt das.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Governance-E2E | `GOV-E2E-036` ([`SPEC-317`](../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates)) | `make governance-e2e-embedded`, `make governance-e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft ein gemeinsames Ergebnis, mehrere Identitäten oder Entzüge in einer Sammelanfrage verlangt;
- das Einreichen mit der Höchstzahl die Antwortzeit der Schnittstelle verfehlt (Messung der Leistungsfälle);
- ein weiterer Prüfschritt des Antrags von anderen offenen Anfragen abhängt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Nr. 4 auf „nur Anfragen der Art Zuweisung (keine Entzüge), auf Rollen und Zugriffe“ gefasst, wie [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n) und die Spezifikation es führen | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
