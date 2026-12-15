# ADR-0114: Kennungen aus Vertragsberichten prüfen und in der Abdeckungsmatrix verlinken

**Status:** Accepted

**Datum:** 2026-12-15

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 b), 2 b),
3 b) und 4 für Definition, Fallidentität und Formprüfung der Kennungen in Vertragsberichten. Für die
Linkdarstellung aller definierten Kennungen und die Prüfung ihrer Ziele ersetzt diese ADR außerdem
ADR-0111 Nr. 2 b), 2 c) und 4 sowie die Zusage gleicher Matrixausgaben bei befundfreien Eingängen aus
[ADR-0113](0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4. Die übrigen Zusagen dieser Nummern
gelten weiter.

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0102](0102-teststufen-unit-integration-e2e.md),
[ADR-0113](0113-existenz-von-stellen-in-abdeckungstags-pruefen.md).

**Schärft:** [`SPEC-545`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 1 a),
2 b), 3 b), 4, 5 und 6.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der veröffentlichte Stand `ad940fdd4` enthält Vertragskennungen mit Teilnummern, etwa `PSEUDO-E2E-009.10`.
Der Szenariokatalog führt ihre Elternkennung. Die Vertragsberichte enthalten außerdem generierte Kennungen,
die als vollständige Kotlin-Literale fehlen. Der Slice-450-Abgleich ergibt 558 Einträge und 489 verschiedene
Kennungen. Für 335 der 456 Basiskennungen fehlt eine Katalogzeile. Diese 335 Werte bilden 32 zusammenhängende
Familienbereiche. Sechs ausgegebene Katalogkennungen haben Definitionen unter verschiedenen Überschriften.

## Entscheidung

Wir wählen **exakte Vertragsbereiche und Links über auflösbare Spec-Überschriften**.

1. `make spec-abdeckung` prüft die tatsächlich ausgegebenen Einträge der Vertragsberichte der beiden Testkits.
   Herkunft und Berichte bleiben die Eingänge nach Anm. 12 Nr. 2 b). `portId` und `ruleId` bestimmen zusammen
   einen Vertragsfall. Das Werkzeug erlaubt dieselbe `ruleId` an verschiedenen Ports. Die Fallliste führt die
   Portzuordnung, die unveränderte Kennung und das Berichtsergebnis. Nur gültige Paare mit `ergebnis` `PASS`
   erhöhen die Contract-Spalte der Matrix unter dieser Kennung. Ein gültiges Paar mit `FAIL` bleibt in der
   Fallliste und unter *Getaggt, nicht bestanden*. Ein alleiniger `FAIL` lässt die Contract-Spalte auf `0`.
2. Eine bestehende Katalogzeile definiert eine einzelne Vertragskennung. Für Familien ohne Katalogzeilen führt
   die Spezifikation zusätzlich eine geschlossene Menge aus Einzelwerten und inklusiven Bereichen. Eine
   Deklaration bindet genau einen Familienpräfix und die geschriebene dezimale Breite. `01` und `1` bleiben
   verschiedene Schreibungen. Die Bereiche erlauben nur die ausdrücklich angegebenen Werte.
   Die Vertragsfälle zu `PSEUDO-E2E-006` und `PSEUDO-E2E-009` führen die numerischen Teilmengen `1` bis `24`
   beziehungsweise `1` bis `11` am jeweiligen Szenario. Die Teilkennung verwendet positive Dezimalzahlen
   ohne führende Null. Der Link der Teilkennung führt zur Überschrift der Szenariotabelle.
3. Jede definierte Kennung in der Matrix führt zu einer vorhandenen Überschrift. Die Regel gilt für
   reine Tag-Zeilen und für die Blöcke der Matrix einschließlich *Ohne Nachweis* und *Festlegungen eines
   Werkzeugs*. Lastenheft-IDs und Verfeinerungen führen zu ihrer Überschrift. Spec-IDs führen zu ihrer
   eigenen Überschrift oder, wenn allein eine Tabellenzeile sie definiert, zur Überschrift dieser Tabelle.
   Katalogkennungen führen zur Überschrift ihrer Katalogzeile oder ihres Vertragsbereichs. Mehrere
   Definitionen unter derselben Überschrift ergeben ein Ziel. Ergeben die Zielregeln für eine Kennung
   mehrere Überschriften, muss die Spezifikation genau eine davon ausdrücklich als kanonisch zuordnen.
   Eine fehlende oder mehrfache Zuordnung, ein nicht auflösbarer Anker und eine Überschrift außerhalb
   der Definitionsstellen ergeben je Kennung den Formbefund `matrix-linkziel-ungueltig`. Der Befund
   nennt den Spezifikationspfad, die Kennung, die Zeile der Zuordnung oder bei fehlender Zuordnung die
   erste Definitionszeile, das angegebene Ziel, soweit vorhanden, und die zulässigen Zielüberschriften.
   Das Werkzeug meldet den Befund wie die übrigen Formbefunde, endet mit Exit 1 und lässt eine vorhandene
   Matrix unverändert. Ohne vorhandene Matrix erzeugt es keine Datei. Exit 2 hat Vorrang.
4. Ein gültiger Bericht mit nicht definierter `ruleId` ergibt `vertrag-kennung-nicht-definiert`. Ein wiederholtes
   Paar ergibt ab der zweiten Berichtszeile `vertrag-kennung-doppelt`. Beide Gründe führen zu Exit 1. Der
   Befund nennt Berichtspfad, Zeilennummer, `portId` und `ruleId`. Beanstandete Einträge gehen weder in die
   Fallliste noch in die Zählungen der Matrix ein. Eine unlesbare Eingabe ergibt nach der bestehenden
   Fehlerreihenfolge Exit 2. Festlegungen ohne nachgewiesenen Fall werden weiter ausgewiesen und sind
   für sich allein kein Befund. `make spec-abdeckung` bleibt ein Diagnosewerkzeug außerhalb von
   `make gates`. Sein Selbsttest bleibt Teil von `make gates`.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Kennungen ohne auflösbaren Verweis weiter ausgeben | Keine Migration. | Tippfehler und unklare Fundstellen bleiben. |
| B — Jede Fallkennung als Einzelzeile führen | Jede Nummer hat eine eigene Zeile. | 335 Zeilen allein für Lücken. |
| **C — Exakte Bereiche und Verweise zur Überschrift** | Explizite Mitgliedschaft mit 32 Familienbereichen. | Zielregeln für mehrfach definierte Kennungen. |
| D — Einheitliche Prüfung direkt an allen Kotlin-Aufrufen | Fehler erscheinen am Quelltext. | Dynamische Kennungen verlangen eine zweite Erkennung. |

## Konsequenzen

- Ein Tippfehler in einer Vertragskennungsnummer erscheint als Formbefund am Bericht. Der Bericht hält die
  dynamisch gebildeten Kennungen, einschließlich der `PQP-SC`-Familie.
- Die Spec nennt explizit zulässige Nummern und sechs eindeutige Linkziele für bislang mehrdeutige Kennungen.
  Eine neue Nummer außerhalb vorhandener Bereiche benötigt eine Ergänzung der Spec.
- Die Stellenprüfung nach [ADR-0113](0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) behält den
  strukturierten Freitext für gebundene Spec-Tags. Matrixschlüssel, Fallliste für Tag-Fälle und
  Zählregeln bleiben nach der bisherigen Bewertung erhalten. Für E2E-Kataloge gelten weiter die Regeln
  aus [ADR-0102](0102-teststufen-unit-integration-e2e.md).
- Nach Annahme folgt die Umsetzung im Abdeckungswerkzeug. Sie trägt Erkennung, Beispiele und
  Matrixregeneration.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Abdeckungsmatrix | Gültige Vertragskennungen, eindeutige Paare und auflösbare Linkziele | `make spec-abdeckung` |
| Berichtsbeispiele | Teilnummer, Padding, undefinierte Nummer, verschiedene Ports, doppeltes Paar, `FAIL` zählt null | `make spec-abdeckung-selbsttest` |
| Linkbeispiele | Reiner Unit-Tag, Kennung ohne Nachweis, korrektes sowie fehlendes, unauflösbares und falsches kanonisches Ziel | `make spec-abdeckung-selbsttest` |
| Dokumentation | Markdown-Linkziele der regenerierten Matrix existieren | `make docs-check-host` |

## Re-Evaluierungs-Trigger

Eine neue Vertragsberichtsstufe oder mehr als zwei unterschiedliche Stellen für dieselbe Katalogkennung in
einem Bericht eröffnet die Prüfung von Geltungsbereich und Zielregel erneut.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-15 | Proposed | [Slice 450](../planning/in-progress/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) |

| 2026-12-15 | Accepted | Menschliche Annahme der Variante C: „adr 0114 accepted“ |

Nach `Accepted` erhält eine spätere Schärfung eine Folge-ADR mit `Supersedes`.
