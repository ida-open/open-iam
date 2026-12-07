# Review-Report: slice-219 — 2026-12-07

**Review-Art:** Code-Review der Nacharbeit zu F-1 bis F-6.

**Gegenstand:** slice-219, Korrekturdiff `b9a50efd..057378a2` und Gesamtdiff `b5b555a7..057378a2`. Geprüfter
Implementierungsstand `057378a2`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-219 §3 und [F-1 bis F-6 des ersten Code-Reviews](2026-12-07-slice-219-code-review.md#findings).
- [SPEC-126](../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
  [SPEC-239](../../spec/specification.md#spec-239--rückführung),
  [SPEC-241](../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung),
  [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3,
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4, 5 und 7,
  [SPEC-444](../../spec/specification.md#3-defaults-und-konstanten),
  [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung).
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und [AGENTS.md](../../AGENTS.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-7 | MEDIUM | Bei zulässiger Aufbewahrung von einem Tag liegt die erfolgreiche Wiederholung der älteren Aufzeichnung im selben Uhrzeitpunkt wie ihre erstmalige Aufzeichnung. Eine Umsetzung, die den Aufbewahrungsbeginn bei dieser Wiederholung still auf die aktuelle Uhrzeit setzt, liefert alle erwarteten Ergebnisse für diese Konfiguration. | [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 7 und [SPEC-444](../../spec/specification.md#3-defaults-und-konstanten) | [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `fixture.advance(fixture.commandIdRetention.minus(day))` und der unmittelbar folgende Aufruf `port.resume(first, id(1), "ret.id")` | nein, die Gegenprobe im Speicher verwendet die Standarddauer von sieben Tagen | Wiederholung mit unveränderter Testuhr am Konfigurationsminimum |

| Erstbefund | Ergebnis der Nachschau | Pfad |
|---|---|---|
| F-1 · Wirkung und Aufzeichnung durch identische Wiederholung verdeckt | Behoben. Nach `ACTIVE` prüft `009.10` zuerst, dass der versperrte Erstaufruf Lauf 3 nicht geändert hat. Dann verwendet der Fall dieselbe Kennung für Lauf 4 und prüft dessen Zustandswechsel. Eine kombinierte Gegenprobe zeichnet den tatsächlichen Inhalt auf und führt die abgewiesene Mutation aus. | [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `listOf(2L, 3L, 4L)` und `port.resume(resumer, id(4), "new.s")` |
| F-2 · Aufbewahrung ohne gleichzeitig gültigen jüngeren Eintrag | Behoben. Der zweite Principal erzeugt seine Aufzeichnung sechs Stunden vor dem Ablauf der ersten. Sechs Stunden danach hat die jüngere Aufzeichnung ein Alter von zwölf Stunden und gilt daher auch bei eintägiger Aufbewahrung weiter. Die Gegenprobe zur gemeinsamen Bereinigung beider Einträge ist `009.11` zugeordnet. | [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `fixture.advance(quarterDay.multipliedBy(2))`, [RepetitionViolations.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RepetitionViolations.kt) · `RUN_RETENTION_PURGES_ALL` |
| F-3 · Mandantenprüfung mit unbeobachtetem Fachzugriff davor | Behoben am geprüften Double-Pfad. `TenantStates.admit` ruft die verzögerte Command-Abfrage allein bei gezielt abweichender Reihenfolge auf. Objekt- und Freigabezugriffe für die nachgelagerten Verstöße prüfen den zugehörigen Mandanten und laufen erst bei der jeweiligen Gegenprobe. Die öffentlichen Fälle beobachten die Präzedenz über Fehlercodes und sichtbare Wirkungen. | [TenantStates.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/TenantStates.kt) · `if (deferred && isRepetition()) return`, [MemoryReidentification.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryReidentification.kt) · `repetitionDefect == wanted && gone()` und `grantInTenant` |
| F-4 · Fehlender Nachweis der Fixture-Vorbedingung | Behoben. Eine frische, autorisierte Anforderung mit uneingeschränktem Leserecht muss nach `deleteObject` `OBJECT_NOT_FOUND` liefern. Die Löschung ohne Wirkung ist als Gegenprobe eingetragen. `006.9` erwartet derselben Regel entsprechend denselben Code für unbekannte und fremde Objekte und `ACCESS_DENIED` bei fehlendem Leserecht. | [ReidentificationRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ReidentificationRepetitionScenarios.kt) · `requestAs(requester, "del.fresh")`, [ReidentificationScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ReidentificationScenarios.kt) · „uneingeschränktes Leserecht für die Typen und Attribute der Fixture“ |
| F-5 · Zwischenzustand ohne kontrollierte Verarbeitung | Behoben. Die öffentliche Lauf-Fixture gibt einen angehaltenen Worker während des Szenarios vor. Die Entwicklerdokumentation führt diesen Aufbau zusammen mit den Fixture-Mitteln für Uhr, Mandantenzustand und Löschen. | [PseudonymizationRunScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunScenarios.kt) · „Worker der Pseudonymisierung während des Szenarios an“, [Entwicklerdokumentation](../../docs/developer/bauen-und-testen.md#tests) · „damit `PENDING` nach `resume` lesbar bleibt“ |
| F-6 · Sensorbindung bei erweiterten Fällen unverändert | Behoben. Die Sensorzeile von `make contract-test` benennt die Wiederholungsfälle der Pseudonymisierung. | [Sensorübersicht](../../harness/README.md#sensors-feedback-gates) · „`commandId` bei Pseudonymisierung“ |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Öffentliche Fixtures und Rückführungsfall | Geprüft, ohne weiteren Befund. Das erweiterte `canRead` kontrastiert uneingeschränktes Typ-Leserecht und fehlendes Leserecht. Codes bei unbekannten Freigaben bleiben davon getrennt. |
| Mandantenbezogene Testdoubles | Geprüft, ohne weiteren Befund. Die verzögerten Abfragen bleiben den gezielt abweichenden Zweigen zugeordnet. |
| Laufport und Gegenproben | Geprüft, außer F-7 ohne weiteren Befund. Die jüngere Aufzeichnung und der alte Ablaufzeitpunkt sind im positiven Aufbau getrennt. |
| Entwicklerdokumentation, Sensor und Folgeslices | Geprüft, ohne weiteren Befund. Die Folgeaufträge für objektbezogenes Leserecht, die Wirkung abgewiesener Anfragen und die Gleichheit am Ablauf sind weiterhin benannt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wiederholung mit unveränderter Testuhr am Konfigurationsminimum.

## Verdikt

**Merge-blockierend:** ja, F-7. F-1 bis F-6 wurden im Nachreview abgearbeitet.

**Übergabe:** F-7 geht an den Implementer. Dieser Bericht hält die statische Prüfung von `057378a2` fest. Die
erneuerte gestempelte Vertragsausgabe, Ausführung der Gegenproben, `make gates` und die Durchstiche des finalen
Stands stehen zur gesonderten Verifikation aus.
