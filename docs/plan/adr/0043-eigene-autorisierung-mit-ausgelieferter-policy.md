# ADR-0043: Eigene Autorisierung im Framework mit ausgelieferter Policy

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0009](0009-zentraler-business-logic-catalog.md), [ADR-0044](0044-vertrag-des-policy-ports.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)

**Schärft:** [`ARC-006`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-027`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-082`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-083`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-084`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-384`](../../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung),
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates),
[`SPEC-400`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) verlangt, dass das Framework selbst entscheidet,
wer was darf: mit einer ausgelieferten Umsetzung der Policy, die aus einem Berechtigungsmodell je Mandant über Rollen,
Beziehungen des Objektmodells und Bedingungen entscheidet, im Prozess der Anwendung, ohne eigenen Dienst und ohne
zweiten Datenbestand. Die Policy bleibt ein Port, hinter dem eine eigene Umsetzung stehen kann.
[`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) verlangt dazu erklärbare Entscheidungen und
vollständige Listen. Ein eigener Autorisierungsserver, ein eigener Rechtespeicher, zur Laufzeit definierte
Beziehungstypen und wählbare Konsistenzstufen sind ausgeschlossen. Kundenlogik ist ausschließlich deklarativ
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)).

Entscheidungsdruck: Rechte hängen an Daten, die das Framework führt: Zuweisungen mit Befristung, Zustand der Identität,
ruhende Beziehungen, Beziehungen und Attribute der Objekte. Liegt die Entscheidung außerhalb, wird dieser Stand kopiert,
und ein Entzug wirkt erst mit der Kopie. Liegt sie allein in jeder Anwendung, ist Deny-by-default keine Zusage des
Frameworks. Der Weg bestimmt, welche Daten die Autorisierung lesen und schützen kann.

## Entscheidung

Wir wählen **den Autorisierungsschritt im Framework mit einem Policy-Port und einer ausgelieferten, optional
eingebundenen Umsetzung `blf-policy`, die ein freigegebenes Berechtigungsmodell im Prozess über den Datenbestand der
Installation auswertet**.

1. **Schritt und Port.** Jeder Use Case, der den Zugriff eines Principals prüft, geht durch den Autorisierungsschritt
   des Frameworks; er fragt den Policy-Port ([ADR-0044](0044-vertrag-des-policy-ports.md)). Bedingungen des Frameworks,
   etwa Vier-Augen-Regeln, Zuweisungsschranke und Mandantentrennung, gelten neben jeder Erlaubnis und bei jeder
   Umsetzung.
2. **Ausgelieferte Umsetzung.** `blf-policy` ist ein Modul des Kerns ohne Abhängigkeit zu IAM-Modulen und Adaptern. Es
   führt keinen eigenen Datenbestand und liest Objekte, Beziehungen, Rollen und Modell über Verträge aus der
   Datenhaltung der Installation. Was die IAM-Module beisteuern (wirksame Rollen, Verantwortungen), liefern sie über
   diese Verträge; fehlt ein Pflichtvertrag, startet die Komposition nicht.
3. **Modell als Regelpaket.** Das Berechtigungsmodell ist ein Teil des Regelkatalogs
   ([ADR-0009](0009-zentraler-business-logic-catalog.md)): versioniert, mit zwei Unterschriften freigegeben, in der
   Reihenfolge des Frameworks aktiviert, mit Prüffällen und simulierbar. Bedingungen nutzen die deklarative
   Ausdruckssprache ([ADR-0003](0003-deklarative-ausdruckssprache.md)).
4. **Ohne Modell verweigert.** Solange kein Modell aktiv ist, wird alles verweigert, worüber die Policy entscheidet,
   und einen Startweg, der Rechte zuteilt, gibt es nicht. Über die Mandantenverwaltung entscheidet allein ein eigenes
   Modell der Installation. Das Aktivieren eines freigegebenen Stands braucht keine Erlaubnis der Policy, sodass
   niemand sich aussperrt.
5. **Eigene Umsetzung.** Eine eigene Umsetzung ersetzt `blf-policy` hinter dem Port und weist die Konformität mit den
   Port-Contract-Fixtures nach. Ohne angebundene Umsetzung startet das Framework nicht. Berechtigungsabfragen und die
   Prüfung der Rechte auf eigene Vorteile ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)) gelten für die
   ausgelieferte.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Eigener Autorisierungsschritt, Port und ausgelieferte Umsetzung im Prozess ohne eigenen Datenbestand (**gewählt**) | Entscheidungen lesen den Stand, den das Framework führt; ein Entzug wirkt ohne Synchronisation; Betrieb in einer JVM; erklärbare Entscheidungen und Listen aus derselben Auswertung | Eigene Auswertung mit Grenzen, Abfragen und Prüfung auf eigene Vorteile ist eigener, sicherheitskritischer Code, den das Projekt pflegt und nachweist; jede Entscheidung kostet Lesezugriffe |
| B — Fremde Autorisierungsbibliothek, eingebettet und ausgeliefert hinter dem Port | Weniger eigener Auswertungscode; eine vorhandene Modellsprache | Befristete Zuweisungen, ruhende Beziehungen, der Zustand der Identität, die Prüffälle und die Freigabe als Regelpaket und die Abfragen müssten auf deren Modell abgebildet werden; eine Abhängigkeit des Kerns an eine fremde Semantik und ihre Versionen |
| C — Eigener Autorisierungsserver als Dienst mit eigenem Bestand | Unabhängig skalierbar; eine Entscheidung für mehrere Anwendungen | Vom Lastenheft ausgeschlossen; zweiter Datenbestand mit Verzögerung beim Entzug; zusätzlicher Dienst im Betrieb |
| D — Nur der Port ohne ausgelieferte Umsetzung | Kleinster Umfang; jede Anwendung wählt ihr Verfahren | [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und [`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) blieben unerfüllt; jede Anwendung baute Deny-by-default und den Schutz rechtegebender Daten neu |

## Konsequenzen

- Positiv: Eine Anwendung hat ohne weiteren Dienst eine Autorisierung, die Rollen, Beziehungen und Bedingungen auswertet
  und ihre Entscheidungen erklärt.
- Positiv: Der Port lässt eine andere Umsetzung zu, ohne dass die Bedingungen des Frameworks entfallen.
- Negativ: Weder Entscheidungen noch ihre Eingaben werden über eine Entscheidung bzw. Seite hinaus gehalten; jede
  Instanz liest aus der Datenhaltung der Installation, nicht aus einer verzögerten Kopie. Das begrenzt, wie weit sich
  die Autorisierung entlasten lässt. Ein Zeitwert für Entscheidungen und Abfragen ist nicht festgelegt; gemessen wird in
  jedem Release.
- Negativ: Ein neuer Mandant ohne Modell darf nichts, worüber die Policy entscheidet. Das erste Modell braucht zwei
  Unterschriften; die ersten Rechte kann es allein an Berechtigungen des Sicherheitskontexts knüpfen, weil noch keine
  Zuweisung besteht.
- Negativ: Mit einer eigenen Umsetzung fehlen die Berechtigungsabfragen und die Prüfung der Rechte auf eigene Vorteile;
  die Anwendung, die ersetzt, verliert damit Zusagen der ausgelieferten.
- Negativ: Leserechte eines Modells schließen die Gleichheitsauswahl über pseudonymisierte Attribute nicht ein; wer sie
  braucht, nennt `pseudonym.query` ausdrücklich ([ADR-0027](0027-pseudonymisierung-im-framework.md)).
- Negativ: Wer die Liste der zugelassenen Freigeberschlüssel ändert, bestimmt, wer aktivierbare Modellstände erzeugt.
- Folgepflicht: Die Port-Contract-Fixtures des Ports liegen im Testkit, und `blf-policy` besteht sie in jedem Release.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Eine eigene Umsetzung des Policy-Ports außerhalb des Prozesses ist so verfügbar, wie sie betrieben wird (`THR-049`) | `ARC-082` | Bei einem Ausfall verweigert das Framework; die Wahl einer eigenen Umsetzung trifft die Anwendung | eine Anforderung eine Verfügbarkeit der Autorisierung zusagt |
| Ein Mandant ohne aktives Modell darf nichts, worüber die Policy entscheidet; einen Startweg, der Rechte zuteilt, gibt es nicht (Nr. 4) | `ARC-083` | Deny-by-default ist die verlangte Eigenschaft; das Aktivieren eines freigegebenen Stands braucht keine Erlaubnis der Policy, sodass sich niemand aussperrt, und das erste Modell knüpft Rechte allein an Berechtigungen des Sicherheitskontexts | ein Mandant ohne Modell erreicht ein Recht, worüber die Policy entscheidet (Messgröße: ein Fall), oder ein Betreiber verlangt einen Startweg, der Rechte zuteilt |
| Wer die Liste der zugelassenen Freigeberschlüssel ändert, bestimmt, wer aktivierbare Modellstände erzeugt | `ARC-083` | Die Liste verantwortet der Security Officer des Mandanten ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md) Nr. 7), das Framework erfasst jede Änderung im Audit, bevor sie gilt, und ein Modellstand braucht zwei Unterschriften (Nr. 3) | ein Modellstand wird mit einem Schlüssel aktiviert, den eine Person ohne Befugnis in die Liste aufgenommen hat (Messgröße: ein Fall), oder das Lastenheft verlangt für das Ändern der Liste eine zweite Person |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | `blf-policy` hängt von keinem IAM-Modul und keinem Adapter ab; kein Modul hat eine Pflichtabhängigkeit auf `blf-policy` ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) | `make architecture-check` |
| Port-Contract-Fixtures | `POL-CT-01` bis `POL-CT-19` gegen `blf-policy` ([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt)) | `make contract-test` |
| Autorisierungs-E2E | `POL-E2E-001` bis `POL-E2E-009`, `POL-E2E-012`, `POL-E2E-013`, `POL-E2E-018` und `POL-E2E-019`; eine Komposition mit `blf-policy` ohne Pflichtvertrag, die startet, lässt das Gate fehlschlagen ([`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates)) | `make authz-e2e-embedded`, `make authz-e2e-distributed` |
| Security-Negativtests | `SEC-47` und `SEC-49` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft einen eigenen Autorisierungsserver, einen eigenen Rechtespeicher, wählbare Konsistenzstufen, Rechte
  über Mandantengrenzen oder zur Laufzeit definierte Beziehungstypen verlangt;
- ein Zeitwert für Entscheidungen oder Abfragen festgelegt wird
  ([`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung)) und die ausgelieferte Umsetzung ihn
  ohne Zwischenspeicher verfehlt, oder die Zielwerte nach
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) mit ihr verfehlt werden;
- eine Anforderung an Rechte entsteht, die das Berechtigungsmodell ohne ausführbaren Kundencode nicht ausdrücken kann;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Fitness Function auf `POL-CT-01` bis `POL-CT-19` wie in der Spezifikation; Trigger zu Nr. 4 („ohne Modell verweigert“) und zur hingenommenen Folge der Liste der Freigeberschlüssel | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Bezug nennt [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md), auf dessen Nr. 7 die Zeile zur Liste der Freigeberschlüssel verweist | Review-Report [`2026-12-02-adr-paket-governance.md`](../../reviews/2026-12-02-adr-paket-governance.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
