# Verifikation von slice-201 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** `4168fe502d407854725664866b25192392dc35b3` gegen `515ea30e`. Die Integration von `35170159`
änderte gegenüber dem korrigierten Implementierungsstand `77f0037e` ausschließlich Planungs- und
Spezifikationsdokumente. `770510f1` enthält die vier vom Lauf erzeugten IAM-Stempel und -Berichte.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `4168fe50`, Log `iam201-gates-r3.log`. Beide IAM-Testkit-JDKs und die feste Stichprobe `test-blf-api-jdk21,test-blf-api-jdk25` liefen frisch. 40 von 44 Einheiten wurden übernommen. Dokumentation prüfte 1.765 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht und IAM-Bericht | 514 `PASS` und 0 `FAIL`, davon 369 BLF übernommen und 145 IAM frisch. Alle 504 Bestandszeilen sind inhaltlich unverändert. Neu sind `DEP-SC-10` bis `DEP-SC-13`, `SOD-SC-06` bis `SOD-SC-09` sowie `RPT-SC-09` und `RPT-SC-10`. IAM-JSON und Vertrags-JUnit-XML stimmen je Port und Fall einschließlich der Teil-Kennzeichnung überein und sind bytegleich mit den Berichten in `770510f1`. |
| JDK 21 und 25 im IAM-Testkit | Je 1.506 Tests ohne Fehler, Fehlschläge oder Auslassungen. In `ViolationTests` bestätigt der Vergleich 1.501 exakte Namen mit Häufigkeiten, davon 1.467 aus der Baseline und 34 zusätzlich. Die drei Kataloggruppen stimmen mit dem Quellstand überein: 12 neue Gegenproben zur Vertretung, 15 zur Ausnahme und sieben zum Bericht. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `4168fe50`. Gradle meldete Erfolg in 22 s, 22 s und 11 s. Logs `open-iam-slice-201-4168fe50-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 515ea30e 770510f1` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Vertretung | Die Szenarien prüfen den Ablauf an der Frist über `GOVERNANCE_DUE`, Wirkungen von Lebenszyklus und Vorgesetztenwechsel sowie Audit und Outbox bei Festlegung, Beendigung und Ablauf. Der Scheduler steht im Audit. Die Urheber enthalten bei der verwendeten `PERSON` auch `personId`. [SPEC-412](../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) · [SPEC-402](../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger). |
| Funktionstrennung und Ausnahmen | Der Fristablauf meldet einen bestehenden Konflikt mit Audit und Outbox und lässt Zuweisung und Relation bestehen. Der Ablauf ohne Konflikt erzeugt keine Meldung. Beim Austritt prüft `SOD-SC-08` das sofortige Audit mit `ENDED` und liest den Zustand nach Rückkehr im Konfliktbericht. Das Lesen des physischen Zwischenstands steht im Teil-Vermerk. Die neuen Audit-Fälle verlangen `EXECUTED`. [SPEC-311](../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen) · [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) d). |
| Berechtigungsberichte | `RPT-SC-09` prüft die Felder zur wirksamen Ausnahme und zur bestehenden Angebotsbeziehung ohne Zugriffsdatensatz. `RPT-SC-10` prüft Gültigkeitsfelder vor dem Ende, die Ausblendung an der Grenze in Abruf und Export sowie die dabei unveränderten Datensätze und Relationen. Weitere Herkunftsarten und Berichtsfelder stehen im Teil-Vermerk. [SPEC-313](../../spec/specification.md#spec-313--berechtigungsberichte). |
| Unabhängiger Review und Dokumentation | Die drei Reviews bestätigen die Behebung von F-1 bis F-7 innerhalb der ausgewiesenen Prüfgrenzen. Die Entwickleranleitung und Sensorzeile führen die aktualisierten Fälle. [Erstprüfung](2026-12-07-slice-201-code-review.md) · [Nachprüfung](2026-12-07-slice-201-code-review-r2.md) · [Schlussprüfung](2026-12-07-slice-201-code-review-r3.md) · [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Closure, Beobachtung, Risiken und Verknüpfungen | Der Planner-Entwurf enthält den Lerneintrag, den Registerbeleg und die Risikoausgänge. Er weist die offenen Fachfragen `slice-200`, die fehlenden Fehlercodes und Produktionspfade `wave-005-iam` sowie den Signaturstand `slice-147` zu. Ablage und Verknüpfung folgen mit der Planner-Closure. |

Das Testkit verwendet die öffentlichen Fixture-Mittel und den Arbeitsport desselben Aufbaus. Alle zehn neuen
Fallkennungen haben eine Gegenprobe im Katalog. Auch die älteren Szenarien für Anfrage und Rezertifizierung
bleiben im Vertragsbericht erhalten.

## Verdikt

Die fachlichen Lieferpunkte, der unabhängige Review und alle Pflichtläufe sind belegt. Die Planner-Closure
veröffentlicht den Registerbeleg, verknüpft die Folgearbeiten und integriert den geprüften Stand auf `main`.
