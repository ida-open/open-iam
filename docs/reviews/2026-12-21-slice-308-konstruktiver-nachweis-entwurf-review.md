# Vor-Bau-Review: zusätzlicher konstruktiver Nachweis slice-308 — 2026-12-21

**Review-Art:** Design und Prüfplan, unabhängiger Abgleich des begrenzten Nachweiswegs.

**Prüfgegenstand:** Architect-Entwurf `/tmp/308-konstruktiver-nachweis-entwurf.md`, feste Produktgrundlage
`81d59ce24` (Produkt- und Testkorrektur `599612565`).

**Kontext:** `AGENTS.md`, Reviewer-Skill Version 12, Plan slice-308 §2/§3/§5, SPEC-460 Nr. 1–6, SPEC-253 Nr. 2,
SPEC-383 Nr. 2, SPEC-384 Nr. 4, SPEC-385 und SPEC-387. Die bereits angenommenen Entscheidungen
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
[ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) und
[ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) liefern den fachlichen beziehungsweise
methodischen Bezug. Die besondere neue technische Prüfung ist Gegenstand des Entwurfs.

## Befunde zum begrenzten Vor-Bau-Kreis

| ID | Kategorie | Befund | Quelle und Anker | Klasse |
|---|---|---|---|---|
| F-1 | MEDIUM | A/B/C nennen die verbindliche Muster- und Feldquelle sowie die Methodenkörper. Die tatsächliche Initialisierung der statischen Pattern- und Feld-/Snapshot-Zuordnung und die aufgelösten delegierten Prüfbrücken müssen ausdrücklich zur geschlossenen Form gehören. | Entwurf A/B/C; `RulePackageReader.attributeName`, `setCalculatedRule`, `matches`, tatsächliche Pattern-Felder; `RecordFields` Feld- und Snapshot-Initialisierung | Quelle der geschlossenen Form nicht vollständig verankert |
| F-2 | MEDIUM | C/D beschreiben die Typ- und Fallwertprojektion bis zum ausgewerteten Feld und `ModelTestResult.actual`, nennen die unmittelbar zurückführenden Modell-/Ergebnisklammern noch unscharf. Für den verlangten Konsumnachweis gehören diese tatsächlichen Methode-/Wertbindungen ausdrücklich in den lokalen Kreis. | Entwurf C/D; `ModelPackageReader.condition/read`, `ModelCaseReader.entries/read`, `TenantModelPolicy.evaluate`, `ModelRules.decide/matches/result`, `ModelEvaluation.matches` | Tatsächliche Rückgabeklammer nicht vollständig benannt |

Die beiden Ergänzungen betreffen den Umfang der zusätzlichen lokalen technischen Prüfung bereits vorhandener
regulärer Produktformen. Die tatsächlichen fachlichen Relationen sind im festen Produktstand lesend bestätigt.
Es ist keine Änderung des Produktverhaltens geschuldet, soweit die vorhandenen Formen sich bei der tatsächlichen
Sensorprüfung bestätigen.

## Präzise Eingrenzung der technischen Nachweisform

- A/B halten die jeweils tatsächlich deklarierte Patternquelle, den gemeinschaftlichen `matches`-Aufruf und
  die Verwendung des tatsächlichen Rückgabewerts im Ausdruck beziehungsweise der Wirkung. Der Leser des
  regulären Pakets und der Model-Reader konsumieren dieselbe je Kontext geltende Form.
- C hält die tatsächliche Feld-/Domänenquelle mit ihren initialisierten Werten, die konkrete Typbindung sowie
  sämtliche relevante tatsächliche Rückgaben und deren Konsum durch Vergleich, Sammlungszugehörigkeit und
  Typzweige. Die bereits existierende Modellprüfung konsumiert den konkreten Ausdruck und den tatsächlichen
  Typprüf-/Verstoßausgang. Die unabhängige fachliche Wertetabelle bleibt ein eigener Beleg.
- D hält den regulären Fall-/Ressourcenverbrauch der tatsächlichen gelesenen Feldtupel sowie die Weitergabe in
  den regulären ausgewerteten Modellfall. Der tatsächliche Konsumkreis enthält die genannten Aufruf- und
  Ergebnisbrücken, einschließlich Kotlin-Lambdas, und den tatsächlichen JUnit-Orakelvergleich. Erwartungswert und
  beobachteter Wert stehen als voneinander unabhängige Belege im normalen Fall.
- Die geschlossene JVM-Form muss relevante Methodendeskriptoren, Feld- und Konstruktorzuordnungen, tatsächlich
  aufgelöste Instruktionssymbole einschließlich Sprung-/Switch- und Bootstrapbindung sowie die Ausgabekonsumform
  erfassen. Der bereits tatsächlich integrierte Parser/Normalform-Träger aus 289 ist dafür ein geeigneter
  Wiederverwendungskandidat, dessen vollständige tatsächliche Klassenpfadbindung geprüft werden muss.
  Ein regulärer Testbericht beobachtet jede neutrale technische Prüfform in der tatsächlich gebauten Teststufe.
- Vorhandene Produktwächter, reguläre Testorakel, die sechs besonderen bisherigen Belegpflichten und die allgemeine
  Gate-/E2E-Abnahme gelten vollständig. Die neutralen Sensorfälle prüfen ausschließlich die technische Prüfform
  und verändern keine Produktregel. Ein endgültiger Gleichwertigkeitsentscheid braucht den tatsächlichen
  vollständig beobachteten Sensorlauf und die unabhängige Bewertung aller sechs einzeln zugeordneten Aussagen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| A/B · Reader und Wirkungsziel | tatsächliche Produktkette gelesen, ohne neue fachliche Abweichung, F-1 zur Nachweisform |
| C · gemeinsame Feld-/Domänenquelle | tatsächliche Produktkette gelesen, ohne neue fachliche Abweichung, F-1/F-2 zur Nachweisform |
| D · reguläre Modellfallprojektion und ausgewerteter Feldwert | tatsächliche Produktkette gelesen, ohne neue fachliche Abweichung, F-2 zur Nachweisform |
| Reguläre lokale Tabellen, tatsächliche Unit-/PG-/E2E-Pflichten | geprüft, keine vorweggenommene Ablösung |
| Scope der zusätzlichen Prüfung und mögliche später angenommene Präzisierung | geprüft, keine Änderung allgemeiner Schwellen oder Regeln |

## Summary und Verdikt

HIGH 0, MEDIUM 2, LOW 0, INFO 0. Die beiden Befunde sind eng begrenzte Präzisierungen des realen Prüfumfangs.
Mit ihrer Aufnahme in den zusätzlichen lokalen Struktur-/Konsumkreis kann der Entwurf die sechs besonderen
Kausalaussagen prinzipiell konstruktiv tragen. Eine fachliche Gleichwertigkeit bestätigt der Reviewer hier
noch nicht, da der tatsächliche zusätzliche Sensorlauf und die unabhängige Verifikation folgen.

Die Ergänzungen wurden unmittelbar vor dem Bau an Implementer und Hauptagenten gemeldet. Keine eigenständigen
Testläufe, keine Änderungen der Produkt- oder Harness-Regeln und keine Repository-Änderungen ausgeführt.
