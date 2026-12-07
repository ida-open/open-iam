# Review-Report: slice-219 — 2026-12-07

**Review-Art:** Code-Review gegen den Slice-Plan und die Verträge für Mandantenzustand, Wiederholung und Aufbewahrung.

**Gegenstand:** slice-219, Diff `b5b555a7..b9a50efd`. Geprüfter Implementierungsstand `b9a50efd`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-219 §§1 und 3, Vorgänger [slice-167](2026-12-04-slice-167-review.md) und die Folgeaufträge in `slice-168`
  und `slice-216`. [AGENTS.md](../../AGENTS.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3,
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4, 5 und 7 und
  [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) Nr. 1
  bis 5.
- [ARC-061](../../spec/architecture.md#arc-061) und [ARC-071](../../spec/architecture.md#arc-071).
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `009.10` ruft nach `ACTIVE` `resume(run3, new.s)` mit dem Inhalt auf, den der gesperrte Erstaufruf trug, und prüft `run3` erst danach. Ändert die abgewiesene Operation den Lauf und zeichnet dieselbe Eingabe auf, liefert der Aufruf nach dem Entsperren das gespeicherte Ergebnis und das Orakel sieht erwartungsgemäß `PENDING`. | [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 d), [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 5 | [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `port.resume(resumer, id(3), "new.s")` und `statusOf(resumer, 3)`, [MemoryPseudonymizationRuns.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPseudonymizationRuns.kt) · `Recorded(UUID(0L, 0L), now)` | ja, isolierte Gegenprobe für gleichzeitige Aufzeichnung des tatsächlichen Inhalts und Zustandswechsel | Wirkung und Aufzeichnung durch identische Wiederholung verdeckt |
| F-2 | MEDIUM | `009.11` erzeugt die Aufzeichnung des zweiten Principals erst nach dem Ablauf der ersten. Eine fehlerhafte Bereinigung, die beim ersten Ablauf zugleich alle bis dahin vorhandenen jüngeren Aufzeichnungen löscht, passiert den Fall. Die vorhandene Gegenprobe bestimmt den Fristbeginn aus dem noch gespeicherten alten Eintrag. | [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 7 und slice-219 §3 „je Aufzeichnung“ | [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `fixture.advance(day.multipliedBy(2))` vor `port.resume(second, id(2), "ret.id")`, [MemoryPseudonymizationRuns.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPseudonymizationRuns.kt) · `commands.values.minOf { it.createdAt }` | ja, isolierte Gegenprobe mit jüngerer Aufzeichnung vor Ablauf der älteren | Aufbewahrung ohne gleichzeitig gültigen jüngeren Eintrag |
| F-3 | MEDIUM | Beide Speicher-Doubles lesen bei der Aufnahme den Command-Bestand vor `tenants.admit`, auch im konformen Zweig. `006.21` und `009.10` beobachten den Fehlercode und spätere Wirkungen. Ein zu früher Zugriff auf die Aufzeichnung mit anschließender richtiger Abweisung besteht beide Fälle. | [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 b) und d), [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4, [ARC-071](../../spec/architecture.md#arc-071) | [MemoryReidentification.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryReidentification.kt) · `commandId != null && isRepetition(context, operation, commandId)`, [MemoryPseudonymizationRuns.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPseudonymizationRuns.kt) · `commandId != null && live(recordKey(context, commandId)) != null` | nein, die aktuellen Fallorakel beobachten keinen Zugriff auf den Command-Bestand | Mandantenprüfung mit unbeobachtetem Fachzugriff davor |
| F-4 | MEDIUM | `006.22` prüft auf `deleteObject` durchweg aufgezeichnete Anforderung und Entscheidung. Eine Fixture, deren Löschoperation ohne Wirkung bleibt, liefert für die Proben dieselben Ergebnisse und Berechtigungsfehler. Der Fall weist dann kein Verhalten bei fehlendem Objekt nach. | [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4, slice-219 §3 | [ReidentificationRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ReidentificationRepetitionScenarios.kt) · `subject.fixture.deleteObject(objectRef)` und `requestAs(requester, "del.id") == first` | ja, isolierte Gegenprobe mit einer wirkungslosen Lösch-Fixture | Fehlender Nachweis der Fixture-Vorbedingung |
| F-5 | MEDIUM | `009.10` und `009.11` erwarten beim späteren `read` den genauen Zustand `PENDING`. Die öffentliche Fixture spezifiziert die Kontrolle des Workers und die Anwenderdokumentation den dazugehörigen Aufbau nicht. Ein konformer Worker kann einen wiederaufgenommenen Lauf vor dem Lesen auf `RUNNING` oder `COMPLETED` setzen. | [SPEC-241](../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2, [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) Nr. 4 und 7, [AGENTS.md](../../AGENTS.md) §6 | [PseudonymizationRunScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunScenarios.kt) · `interface PseudonymizationRunFixture`, [PseudonymizationRunRepetitionScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymizationRunRepetitionScenarios.kt) · `statusOf(inB, 5) == PseudonymizationRunStatus.PENDING` und `statusOf(second, 2) == PseudonymizationRunStatus.PENDING` | nein, das Speicher-Double führt keinen Worker aus | Zwischenzustand ohne kontrollierte Verarbeitung |
| F-6 | LOW | Das Gate erhält vier weitere Szenarien und geänderte Teil-Vermerke. Die Zeile `make contract-test` bleibt unverändert. Der Slice-Plan beruft sich darauf, dass die Zeile beide Ports nennt, doch die Zeile nennt weder den Rückführungs- noch den Laufport. | [AGENTS.md](../../AGENTS.md) §4 | [Sensorübersicht](../../harness/README.md#sensors-feedback-gates) · „Modulverträge `ISO-01`, Vorschau `CVP-CT-01`“ | nein, Zeile und geänderte Bindung gelesen | Sensorbindung bei erweiterten Fällen unverändert |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing/src/main` · `006.21`, `006.22`, `009.10`, `009.11` | Geprüft. Die Status- und Inhaltskontraste, der zweite Mandant und die expliziten Teil-Vermerke sind außerhalb von F-1 bis F-5 nachvollziehbar. |
| `blf-testing/src/test` · Registrierung und Gegenproben | Geprüft. Die Soll-Liste führt alle vier neuen Fälle unter ihren bestehenden Portkennungen. Die negativen Testdoubles werden getrennt geführt. Die Lücken ihrer Aussagekraft stehen unter F-1 bis F-5. |
| `docs/plan/planning/open` · Übergaben | Geprüft, ohne Befund. `slice-168` trägt `G-219-1` für das ressourcenbezogene Leserecht und `G-219-2` für Freigaben nach einem abgewiesenen `request`. `slice-216` trägt den Ablaufzeitpunkt selbst für `006.18` und `009.11`. |
| `stempel/` · Bericht des Testkits | Die eingecheckten Momentaufnahmen des Prüfstands enthalten die vier neuen Zeilen, verlieren gegenüber der Vergleichsbasis jedoch sieben weiterhin registrierte Modulvertragsfälle. Die Registrierungen dieser Verträge sind im Quelldiff unverändert. Der neu erzeugte Bericht und die passenden Stempel bleiben zu belegen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wirkung und Aufzeichnung durch identische Wiederholung verdeckt · Aufbewahrung
ohne gleichzeitig gültigen jüngeren Eintrag · Mandantenprüfung mit unbeobachtetem Fachzugriff davor · Fehlender
Nachweis der Fixture-Vorbedingung · Zwischenzustand ohne kontrollierte Verarbeitung · Sensorbindung bei erweiterten
Fällen unverändert.

## Verdikt

**Merge-blockierend:** ja, F-1 bis F-5.

**Übergabe:** Die Befunde gehen an den Implementer. Die vorhandenen Folgeaufträge behalten ihren beschriebenen
Umfang. Der Review beruht auf statischer Lesung im separaten Arbeitsbaum. Gegenproben, erneuerter Vertragsbericht
und Gate-Ergebnisse stehen zur gesonderten Verifikation aus.
