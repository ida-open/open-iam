# ADR-0139: Tatsächliche direkte Positionsbeobachtung über den Kandidatenvertrag

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0135](0135-positionsnachweis-je-objektversion.md).

**Schärft:** [SPEC-457](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung)
Nr. 5 c) und d).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die bisherige Kandidatenauswertung liefert deklarative Herkunftsbezüge. Eine interne
Beobachtung am tatsächlichen fachlichen Attributzugriff liefert eine unabhängige
Vergleichsquelle innerhalb der Engine. Der Prozesskern kann diese Beobachtung über
seinen heutigen neutralen Vertrag noch nicht gesondert empfangen. Erweiterungen
müssen die bestehenden Kandidatenadapter sowie die geltenden Auswertungs-, Herkunfts-
und Persistenzverträge erhalten. Die Zusatzbeobachtung erfasst heutige Auswertungen.
Historische Belege behalten ihre Bedeutung nach [ADR-0135](0135-positionsnachweis-je-objektversion.md).

## Entscheidung

1. `ProcessCandidateEvaluation` behält seine heutige Aufrufform und sein Ergebnis.
   Der ergänzende interne neutrale Vertrag `ObservedProcessCandidateEvaluation`
   erweitert ihn fakultativ um `evaluateObserved` mit den gleichen Eingängen.
   Der Aufruf liefert das reguläre `CandidateStepInputs` und separat tatsächlich
   beobachtete `CandidateRead`-Bezüge in `ObservedCandidateStepInputs`. Beide
   Ergebnisse stammen aus derselben einmaligen Auswertung in der Transaktion
   und sind an ihren konkreten Mandanten, Schritt und Kandidaten gebunden.
2. Die zusätzliche Beobachtung enthält je ausgewerteter Regel bzw. Befehlsfeld
   die direkt fachlich gelesenen Attributpositionen einschließlich gelesener
   Abwesenheit. Ihre Reihenfolge entspricht dem ersten Auftreten der Position.
   Jede Position steht pro Liste genau einmal. Die Zuordnung der Feldkennungen
   und alle Positionslisten sind abgelöste, unveränderliche Snapshots. Die
   Regel- bzw. Feldlisten entsprechen genau der ausgeführten Regel oder den
   tatsächlich ausgewerteten Feldern, einschließlich leerer Listen. Leere
   Beobachtung und fehlende Beobachtungsfähigkeit sind unterscheidbar.
   Das bestehende Ergebnis enthält weiterhin die deklarativen Herkunftsbezüge.
3. Ein Prozesskern kann bei einer gebundenen Beobachtungsfähigkeit den ergänzenden
   Aufruf verwenden. Die zuständige Aufrufoperation des Prozesskerns führt die
   tatsächliche einmalige Auswertung aus und prüft das zugehörige Ergebnis in
   derselben Operation. Die Prüfoperation kann über die erlaubte Testkante des
   Testkits mit dem tatsächlich gebundenen Auswertungsmodul aufgerufen werden.
   Sie eröffnet keine eigene Transaktion und ist ein interner Baustein des
   Prozesskerns. Sie hält die tatsächliche Beobachtung gegen die deklarativen
   direkten Bezüge und den betreffenden Kandidaten. Der Befund gilt für diesen
   Aufruf. Er prüft auch die vollständige Übernahme der beobachteten direkten
   Positionen in die für die Herkunftsprüfung gebildete Kandidatenmenge im
   unterstützten direkten Ausdrucksprofil. Er unterscheidet übereinstimmende,
   abweichende und fehlende Beobachtung.
   Die geltende fachliche Schutzentscheidung verwendet unverändert das reguläre
   Ergebnis und die bisherigen Herkunftsregeln. Der Befund ist eine interne
   Beobachtung zur Verifikation. Er erzeugt keine neue fachliche Auswirkung.
4. Beobachtung und Befund bleiben aufruf- und transaktionslokal. Sie enthalten
   allein technische Bezüge, gehen weder an einen Driving Port noch in Audit,
   Prozesszustand oder Historie. Die Zusatzbeobachtung liefert bei Fehlern kein
   abgeschlossenes Ergebnis. Fehler, Budgets, bestehende Wiederholung und normale
   Auswertungsergebnisse gelten unverändert.
5. Der Befund zur Vollständigkeit tatsächlich gelesener direkter Positionen hat
   den konkret beobachteten Evaluator und Aufruf als Vertrauensgrundlage. Er
   bestätigt keine vollständige Herkunft über historische Schriften oder weitere
   Auswertungsformen hinweg. Eine heute ausgeführte historische Reauswertung
   erzeugt eine Beobachtung dieser heutigen Auswertung. Die Behandlung der
   Bestandsformen, die Auswirkung fehlender erforderlicher Herkunft und die
   Abnahme nach [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)
   sowie [ADR-0135](0135-positionsnachweis-je-objektversion.md) gelten weiter.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A – bisheriger Vertrag | Unveränderter kleiner Auswertungsvertrag. | Dem Prozesskern fehlt die gesondert beobachtete tatsächliche Lesung. |
| B – Beobachtung in `CandidateStepInputs` aufnehmen | Ein Auswertungsrückgabewert wie bisher. | Bestehende Konstruktor-, Kopier- und Gleichheitssemantik des Datentyps wird berührt. Fehlende Fähigkeit und ausgeführte Beobachtung müssten darin neu vereinbart werden. |
| **C – optionalen ergänzenden Vertrag binden** | Bestehende Aufrufe und Adapter erhalten ihre Form. Die tatsächliche Beobachtung bleibt separat und dem regulären Ergebnis zugeordnet. | Ergänzender neutraler Typ und eine Auswertungsfähigkeit, deren Bindung und Reichweite zu prüfen sind. |

## Konsequenzen

- Eine tatsächliche Beobachtung am regulären Auswertungspfad kann pro Aufruf
  mit den deklarativen Positionsbezügen verglichen werden.
- Die bestehende Referenzbindung verwendet den ergänzenden Vertrag über dieselbe
  Kandidatenauswertung. Andere gültige Adapter behalten ihren Aufruf und ihre
  bisherige Wirkung. Eine Beobachtungslücke ist ein Befund über die Belegform.
- `ProcessCandidateEvaluation`, `CandidateStepInputs` sowie die öffentlichen
  Driving Ports behalten ihre bestehenden Signaturen. Der neue neutrale Vertrag
  und dessen Ergebnisform sowie die Aufrufoperation des Prozesskerns sind
  additive Verträge. Das Review prüft den öffentlichen Diff auf additive
  Kompatibilität. `make port-signaturen-check` vergleicht den aktuellen
  Textstand der Ports mit der eingecheckten Datei. Die unabhängige ABI-Prüfung
  beim Release nach SPEC-063 und SPEC-079 bleibt vorgeschrieben.
- Der Nachweis der Herkunft über die vollständige historische Kette bleibt eine
  gesonderte Beweisobligation. Keine neue Modell-, Speicher- oder Schutzarchitektur
  ist Bestandteil dieses ergänzenden Vertrags.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit-Unit mit regulär gebundener Engine und tatsächlicher Aufrufoperation des Prozesskerns | Ein beobachteter Aufruf liefert unveränderte Auswertung, je Regel/Feld die tatsächlichen direkten Bezüge und deren gebundene Positionsversion sowie den zugehörigen lokalen Vergleichsbefund. Ein Aufruf erzeugt genau eine Auswertung. | `make test` |
| Prozess-Unit am gebundenen internen Kandidatenpfad | Bestehende Adapter liefern ihr reguläres Ergebnis. Ein ergänzender Adapter liefert die separat beobachteten Bezüge. Fehlende Fähigkeit, leere Beobachtung und tatsächliche Positionsbeobachtung bleiben unterscheidbar und die Kandidatenlesemenge übernimmt alle beobachteten direkten Kennungen. | `make test` |
| Unabhängiger Vergleich reiner Belegdaten | Gültige künstliche Beobachtung stimmt mit Aufruf, deklarativer direkter Abhängigkeit und übernommener Kandidatenmenge überein. Abweichende Belegdaten ergeben den entsprechenden Diagnosebefund. Die fachliche Auswertung und alle Schutzentscheidungen bleiben auf dem bisherigen Weg. | `make test` |
| Signaturstand der Portmodule | Die zusätzliche Vertragsform wird im Signaturstand erfasst. Der Lauf prüft den aktuellen Quelltextstand. | `make port-signaturen-check` |
| Schnittstellenreview | Bisherige Aufrufformen, Resultate und Adapter bleiben kompatibel, der Diff ist additiv. | Review, kein Gate |

## Re-Evaluierungs-Trigger

Das Auswertungsergebnis oder die Auswertung einer historisch gebundenen Herkunft
soll zusätzliche tatsächliche Lesungen über den derzeit geprüften direkten
Attributpfad hinaus ausweisen oder der Diagnosebefund soll eine Schutzentscheidung
beeinflussen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-21 | Proposed | slice-545 |
| 2026-12-21 | Accepted. Der Operator nimmt den begrenzten Zusatzvertrag und die Spezifikation in Fassung R2 an. | [Design-Review](../../reviews/2026-12-21-slice-545-adr-0139-review.md) und [Nachschau](../../reviews/2026-12-21-slice-545-adr-0139-nachschau.md) |
