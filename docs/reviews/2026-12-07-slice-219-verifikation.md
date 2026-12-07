# Verifikation von slice-219 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** `7de8a9de` auf `slice-219` gegen den Vorgänger `b5b555a7` auf `main`.
`1537793c` enthält allein sechs vom Gate-Lauf erneuerte Stempel- und Berichtsdateien.

**Eingang:** Slice-Plan §§1–7, [AGENTS.md](../../AGENTS.md) §6, Workflow Schritte 18 und 21–25 und die
unabhängigen Reviews. Die Verifikation las die festen Git-Objekte und die Belege der beobachteten Läufe.
[Erstbericht](2026-12-07-slice-219-code-review.md) · [Erste Nachschau](2026-12-07-slice-219-code-review-r2.md) ·
[Nachschau zur Mindestfrist](2026-12-07-slice-219-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `7de8a9de5261828d780d1422d27a49b00d22ba39` in 609,02 s. BLF und IAM liefen frisch, 35 von 44 stempelbaren Einheiten wurden übernommen. Architektur- und SOLID-Prüfung meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `open-iam-slice-219-final-gates.log`. |
| `make contract-test` · Bericht des Gate-Laufs | 369 BLF- und 131 IAM-Fälle, zusammen 500 `PASS`. JSON und JUnit XML aus `1537793c` stimmen für die BLF-Fallidentitäten und Teil-Kennzeichnung überein. Alle sieben Fälle aus `slice-191` sind unverändert. Die vier neuen Fälle sind die einzigen zusätzlichen Kennungen. |
| `PseudonymViolationTest` · frische JUnit-Berichte | Je JDK 21 und 25 sind 557 Tests ohne Fehler, Fehlschläge oder Auslassungen belegt. Darunter sind 44 portspezifische Gegenproben zu 33 Verletzungen, ihre Katalogprüfungen und die gesonderte Mindestfristprobe. |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | Je Exit 0 auf `7de8a9de5261828d780d1422d27a49b00d22ba39`. Die drei Logs `open-iam-slice-219-final-durchstich*.log` melden `BUILD SUCCESSFUL`. |
| `git diff --check b5b555a7 7de8a9de` | Exit 0 und leere Ausgabe im Verifier-Kontext. |

## DoD-Konformität

| DoD aus §2 | Befund |
|---|---|
| Beide Fixtures stellen den Mandantenzustand her, Rückführung löscht Objekt, Laufport hat Uhr | `TenantStateFixture` wird von beiden Fixtures geerbt. `ReidentificationFixture.deleteObject` und die öffentliche Leserechts-Zusage tragen die Löschprobe. `PseudonymizationRunFixture.advance` und `commandIdRetention` steuern die Uhr. Der Fixture-Vertrag hält den Worker während der Szenarien an. |
| Vier neue Fälle und Gegenproben | Die Fallorakel sind unten beschrieben. Alle vier neuen Fälle sind `PASS`, mit den vorgesehenen Teil-Vermerken. `PseudonymViolationTest` prüft je Verletzung die genaue Menge fehlschlagender Fälle. Die beiden JDK-Berichte belegen die dafür vorgesehenen dynamischen Tests. |
| `make gates` grün | Exit 0 auf `7de8a9de`. Der Stempelcommit `1537793c` enthält allein die aus dem erfolgreichen Lauf erzeugten Nachweise. |
| Unabhängiger Review unter `docs/reviews/` | Der Erstbericht belegt F-1 bis F-6. Die erste Nachschau auf `057378a2` bestätigt ihre Behebung und benennt F-7. Die zweite Nachschau auf `7de8a9de` bestätigt dessen Behebung. Der Diff enthält keine Spezifikationsänderung. |
| Doku-Update zum öffentlichen Vertrag | Die Entwickleranleitung dokumentiert frische Fixture-Aufbauten, Mandantenzustand, Löschung, Uhr und angehaltenen Worker. Der Sensor-Index bindet die Wiederholungsfälle an `make contract-test`. [Anleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Closure-Notiz mit Steering-Loop-Lerneintrag | §7 enthält Platzhalter. Planner-Closure. |
| Beobachtungs-Register | §7 enthält einen Platzhalter für Registerbeleg oder Angabe ohne Beobachtung. Planner-Closure. |
| Jedes Risiko aus §6 mit Ausgang | Die Risikoausgänge sind zu vervollständigen. Planner-Closure. |
| Anker, Folge-Slice und Register verknüpft | In der Planner-Closure zu vervollständigen. Die nächste Welle-Closure prüft die Paarungen. |

## Fälle gegen Spezifikation

| Fall | Geprüfte Abdeckung |
|---|---|
| `PSEUDO-E2E-006.21` | Gesperrter bzw. gelöschter Mandant, Wiederholung mit gleichem oder geändertem Inhalt und fehlender Berechtigung. Der andere Mandant behält seinen Beleg. Nach `ACTIVE` prüft der Fall die Wirkungslosigkeit und die Wiederverwendung einer abgewiesenen Kennung mit geändertem Inhalt. |
| `PSEUDO-E2E-006.22` | Ein neuer Aufruf stellt `OBJECT_NOT_FOUND` nach der Löschung fest. Die Wiederholung liefert bei hinreichendem Recht die aufgezeichnete Freigabe und prüft das Leserecht auf Typebene. Andere Eingabe und fehlende Rechte sind getrennt beobachtbar. |
| `PSEUDO-E2E-009.10` | Gesperrter bzw. gelöschter Mandant am Laufport. Nach `ACTIVE` prüft der Fall den Laufzustand vor der neuen Aktion und verwendet dieselbe Kennung für einen anderen Lauf. Die Probe erfasst damit auch eine Abweisung, die gleichzeitig fälschlich schreibt und fortsetzt. |
| `PSEUDO-E2E-009.11` | Die ältere Aufzeichnung wird sechs Stunden vor und sechs Stunden nach ihrem Ablauf geprüft. Beim zweiten Aufruf gilt die jüngere Aufzeichnung weiter. Einen Tag nach dem Ablauf wird die Kennung mit geändertem Inhalt wieder verwendet. Bei der Mindestfrist von 24 Stunden liegt der frühere Aufruf bei Stunde 18 und der spätere bei Stunde 30. Eine fälschlich verlängerte Aufzeichnung gälte bis Stunde 42. Eine eigene JUnit-Probe prüft diesen Fall mit intaktem und abweichendem Double. |

Die Mandantenprüfung in beiden konformen Speicher-Doubles erfolgt vor dem Lesen einer Befehlsaufzeichnung. Die
übergebene Abfrage ist verzögert und wird an dieser Stelle nur durch explizite Verletzungen der Reihenfolge
aufgerufen. Das ist am Code geprüft. Die Fälle beobachten Fehler, Zustand und Wiederverwendung der Kennung.
[SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 ·
[SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 4, 5 und 7 ·
[SPEC-444](../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) ·
[SPEC-126](../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute).

## Plan gegen Diff und Entscheidungen

Der Diff liefert die öffentliche Fixture-Form, ihre vier Fälle, die Speicher-Doubles und Gegenproben sowie die
Dokumentation und Folgeaufträge. Die produktive Umsetzung bleibt in `wave-004-kern`. `slice-168` trägt das
objektbezogene Leserecht (`G-219-1`) und den Nachweis, dass eine abgewiesene Anforderung keine Freigabe anlegt
(`G-219-2`). `slice-216` trägt die Gleichheit am Ablaufzeitpunkt. Die Teil-Vermerke nennen diese Grenzen.

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md#entscheidung) | Das Testkit prüft Wiederholung der Rückführung und Wiederaufnahme von Läufen an den dafür vorgesehenen Ports. `execute` bleibt ohne `commandId`. |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md#entscheidung) | Die Fälle bewahren den Mandantenzustand und den Aufzeichnungsrahmen der Wiederholung. Die Datenhaltung des produktiven Transaktionsskripts bleibt Folgelieferung. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) | Die Kotlin-Änderungen verlangen die drei Durchstiche nach Nr. 3 a). Ihre Belege stehen im Sensor-Abschnitt. |

## Verdikt

Die fachlichen Lieferpunkte, der unabhängige Review mit Nachschauen und alle Pflichtläufe sind belegt. F-1 bis
F-7 sind abgearbeitet. Die sieben Modulvertragsfälle aus `slice-191` sind im finalen Bericht erhalten. Die
Integration auf `main` und der Nachweis des integrierten Stands folgen vor der Planner-Closure. In der Closure
stehen Lerneintrag, Registerbeleg, Risikoausgänge und die Verknüpfungen aus §2 aus.
