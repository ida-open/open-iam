# ADR-0083: Verwerfen quarantänierter Neuberechnungsaufträge mit unbestimmtem Wert danach

**Status:** Accepted

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)

**Schärft:** [`ARC-003`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job),
[`SPEC-489`](../../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge),
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein Neuberechnungsauftrag, dessen Wiederholungen erschöpft sind, steht in `QUARANTINED`
([`SPEC-004`](../../../spec/specification.md#spec-004--recalculation-job) e)). Das Lastenheft kennt für
Neuberechnungsaufträge keine Quarantäne; sie ist eine Festlegung der Spezifikation. Heute gibt es dafür allein die
Wiederaufnahme. Ein Auftrag, dessen Ursache sich nicht beheben lässt, bleibt dauerhaft in der Quarantäne, zählt im
Alarm der Metrik und lässt den Wert als „ausstehend“ gelten
([`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 4 g)).

Entscheidungsdruck: Verwerfen lässt den Wert des Attributs stehen, an dem ein Recht, ein Konto oder eine Zuordnung
hängen kann. Das Lastenheft nennt den Wert nach einer abgewiesenen Neuberechnung unbestimmt, damit darauf weder ein
Recht noch ein Konto noch eine Zuordnung entsteht
([`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l)); das Verwerfen soll nicht schwächer
sein. Die Menge der Systemrollen ist geschlossen
([`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)), die Liste der entscheidenden
Handlungen im Lastenheft abschließend
([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)); die Entscheidung darf
keines von beiden berühren.

**Hingenommene Bedrohung.** Ein berechtigter Principal verwirft einen Auftrag zu Unrecht oder absichtlich: Rechte, die
auf dem Attribut beruhen, entfallen, bis die nächste Berechnung es schreibt oder eine berechtigte Person es bestätigt.
Das trifft die Verfügbarkeit, nicht den Schutz: Das Verwerfen gewährt nichts. Der Missbrauch durch Principals ohne
Berechtigung, in anderen Zuständen und auf anderen Wegen ist dagegen gemindert (`THR-078`, `SEC-100`, `E2E-050`).

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Berechtigter verwirft zu Unrecht; Rechte am Attribut entfallen bis zur nächsten Berechnung oder Bestätigung | `ARC-003` | Wer wiederaufnehmen darf, entscheidet schon heute über den Auftrag; die Wirkung entzieht und gewährt nie; die Handlung steht mit der handelnden Person im Audit; eine zweite berechtigte Person bestätigt den Wert | ein Betreiber meldet einen Fall, in dem ein Verwerfen Rechte entzog, die gelten sollten (Messgröße: ein Fall), oder das Lastenheft das Verwerfen zur entscheidenden Handlung erklärt |

## Entscheidung

Wir wählen **das Verwerfen aus `QUARANTINED` mit der Berechtigung der Wiederaufnahme, mit einem unbestimmten Wert
danach und einem Audit-Ereignis der Neuberechnung in derselben Transaktion**.

1. **Berechtigung.** `DiscardRecalculationJob` über `RecalculationJobPort.discard`; die Aktion `recalculation.resume`
   gilt auch dafür, am Objekt des Auftrags (Deny-by-default). Keine neue Aktion, keine Systemrolle, keine entscheidende
   Handlung.
2. **Zustand.** Allein `QUARANTINED → DISCARDED`; `DISCARDED` ist endgültig. In jedem anderen Zustand ist es
   `RECALCULATION_JOB_STATE_INVALID` ohne Änderung; keine Frist und kein Worker verwirft.
3. **Audit.** `RECALCULATION_DECISION` mit `DISCARDED` in der Kette des Mandanten (nicht im Audit der Installation);
   eine Abweisung ohne Berechtigung ist dasselbe Ereignis mit `REJECTED`.
4. **Wert.** Jedes berechnete Attribut, das der Auftrag zurückgeschrieben hätte, erhält den Vermerk des Verwerfens und
   den Wert `UndeterminedValue`, soweit der Wert noch aus dem verworfenen Stand stammt; einen Wert, den ein Auftrag
   desselben Objekts mit gleicher Ursache und nicht älterer Version der Ursache schon geschrieben hat, lässt es
   unverändert (kein Vergleich von `jobId` und Regelversion; die Version eines Pakets hat keine Ordnung). Auf dem alten
   Wert beruht kein Recht, kein Konto, keine Zuordnung, und ein Verbot, das ihn liest, trifft zu. Der Vermerk endet mit
   der nächsten Berechnung des Attributs, die zurückgeschrieben wird, oder mit dem Bestätigen durch eine berechtigte
   Person.
5. **Atomar.** Zustand, Eintrag der offenen Urheber, Vermerk, Wert und Ereignis in einer Transaktion; scheitert ein
   Schritt, auch das Anhängen des Ereignisses, bleibt der Auftrag `QUARANTINED` mit `PERSISTENCE_UNAVAILABLE`.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Berechtigung der Wiederaufnahme, Wert danach unbestimmt (gewählt)** | Keine neue Aktion und kein Eingriff ins Lastenheft; ein Recht beruht nie auf einem Wert, den die Regel nicht mehr ergibt; Rückweg über vorhandene Wege | Ein Verwerfen entzieht Rechte bis zur nächsten Berechnung; ohne Änderung einer Eingabe und ohne eingebundene Identitätsverwaltung bleibt der Wert unbestimmt |
| B — Verwerfen, der letzte Wert bleibt | Einfacher, kein Vermerk | Ein Recht beruht auf einem Wert, den die Regel nicht mehr ergibt, ohne Signal |
| C — Eigene Aktion `recalculation.discard` | Wiederaufnehmen und Verwerfen getrennt vergebbar | Die Menge der Aktionen ist abschließend, und jedes Berechtigungsmodell müsste sie vergeben; die Provisionierung entscheidet über beides mit einer Aktion |
| D — Verwerfen als entscheidende Handlung mit zweiter Person | Vier Augen für eine Handlung mit Wirkung auf Rechte | Die Liste der entscheidenden Handlungen steht im Lastenheft und ändert sich nur durch dessen Change; die Wirkung entzieht und gewährt nie |
| E — Kein Verwerfen, selbsttätiges Verwerfen nach einer Frist | Nichts zu entscheiden | Ein Auftrag mit nicht behebbarer Ursache bleibt dauerhaft in der Quarantäne bzw. verschwindet still |

## Konsequenzen

- Positiv: Ein nicht behebbarer Auftrag lässt sich mit Spur beenden, ohne dass ein Recht auf einem veralteten Wert
  stehen bleibt.
- Negativ: Wer wiederaufnehmen darf, darf auch verwerfen; ein Verwerfen entzieht Rechte, bis der Wert wieder
  bestimmt ist. Ohne Änderung einer Eingabe bestätigt allein eine berechtigte Person, wo die Identitätsverwaltung
  eingebunden ist, und ein Vermerk mit unbekannten Urhebern lässt sich nicht bestätigen.
- Folgepflicht: Die Anwenderdokumentation nennt das Verwerfen, die Wirkung auf den Wert und den Rückweg.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E-Katalog | `E2E-050`: Berechtigung, Abweisung in jedem anderen Zustand, Wert und Rechte danach, Wiederholung mit `commandId`, Scheitern beim Anhängen des Ereignisses ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtest | `SEC-100`: kein Verwerfen ohne Berechtigung, über andere Wege, selbsttätig ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

- das Lastenheft das Verwerfen zur entscheidenden Handlung erklärt oder eine eigene Berechtigung dafür verlangt;
- ein Betreiber meldet einen Fall, in dem ein Verwerfen Rechte entzog, die gelten sollten (Messgröße: ein Fall);
- das Lastenheft den Wert nach einer abgewiesenen Neuberechnung anders bestimmt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |
| 2026-12-04 | Accepted nach Freigabe des Operators | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
