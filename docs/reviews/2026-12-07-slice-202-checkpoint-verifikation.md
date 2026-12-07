# Verifikation des Teilstands von slice-202 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** Quellstand `eb2f2135bfc4b6923cbfb987d0cf67f7cadcbbed` gegen den Anspruchsstand `0ccac15b`.
`bfb0c44d` enthält die zwei erneuerten IAM-Stempel und die dazu erzeugten JSON- und XML-Berichte.
Die Verifikation verglich feste Git-Objekte, die archivierte Baseline und die Belege des Gate-Laufs.

**Eingang:** [Erstprüfung](2026-12-07-slice-202-checkpoint-review.md) und
[Nachprüfung](2026-12-07-slice-202-checkpoint-review-r2.md) durch eine unabhängige Reviewer-Rolle.
Die Nachprüfung bestätigt auf `eb2f2135` die Behebung von F-1 bis F-5 für den Teilstand.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates STICHPROBE=test-blf-api-jdk21,test-blf-api-jdk25` | Exit 0 auf `eb2f2135` in 69,028 s. Beide IAM-Testkit-JDKs und beide Einheiten der Stichprobe liefen frisch. 38 von 44 Einheiten wurden übernommen. Dokumentation prüfte 1.744 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `open-iam-slice-202-gates-eb2f2135.log`. |
| Vertragsbericht des Gate-Laufs | 504 `PASS` und 0 `FAIL`, davon 369 BLF unverändert übernommen und 135 IAM frisch. Der Vergleich mit `0ccac15b` bestätigte alle 131 IAM-Bestandskennungen. Genau zwei Bestandszeilen wurden ergänzt und genau vier Fälle kamen hinzu. IAM-JSON und Vertrags-JUnit-XML stimmen je Port und Fall einschließlich der Teil-Kennzeichnung überein. |
| JUnit-Ergebnisse aus dem IAM-Testkit | Je JDK 21 und 25 liefen 1.458 Tests ohne Fehler, Fehlschläge oder Auslassungen. Davon entfallen 1.453 auf `ViolationTests`, vier auf `ContractGateTest` und einer auf `OneRunnerTest`. |
| `git diff --check 0ccac15b bfb0c44d` | Exit 0 und leere Ausgabe im Verifier-Kontext. |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | Für den Teilstand ohne Durchstichbeleg. Die drei Läufe auf dem abschließenden Stand sind wegen der Kotlin-Änderungen für die Closure erforderlich. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |

Die Verifikation leitete das erwartete JUnit-Namensmultiset aus den festen Testquellen und der Baseline ab.
Für `ViolationTests` blieben je JDK alle 1.389 Baseline-Ausführungen erhalten. Der Abgleich bestätigte 64 zusätzliche
Ausführungen mit den exakten Namen und Häufigkeiten sowie der Reihenfolge innerhalb der Kataloggruppen.

| Zusätzliche Ausführungen | Je JDK |
|---|---:|
| Fälligkeit für Zuweisung und Grant | je 12 |
| Audit und Outbox für Rolle und Zugriffsangebot | je 7 |
| Audit und Outbox für Zuweisung und Grant | je 6 |
| Zusätzliche Grant-Gegenproben im bestehenden Katalog | 8 |
| Vollständigkeitsprüfungen der sechs neuen Gruppen | 6 |
| Summe | 64 |

## Abgleich mit dem Slice-Plan

| Lieferpunkt | Beleg und Grenze |
|---|---|
| Zustand, Audit und Ereignisse | `ROL-SC-15` und `OFR-SC-13` prüfen echte Definitionsänderungen, den Zustand vor Anwendung, vollständige Audit-Definitionen vor und nach Anwendung sowie korrelierte Outbox-Ereignisse. `ASG-SC-08` und `GRT-SC-06` prüfen die Nachweise der fälligen Übergänge. `ROL-SC-15` führt die Lesesicht des Neuberechnungsauftrags und den Aufruf `ROLE_RECALCULATION` ausdrücklich im Teil-Vermerk. Die Audit- und Outbox-Nachweise laufen mit Speicher-Doubles. [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) · [SPEC-531](../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module). |
| Fristgesteuerte Übergänge | `ASG-SC-08` und `GRT-SC-06` rufen `ASSIGNMENT_DUE` über `IamBackgroundWorkPort` mit gesetzter Uhr auf. Die Fälle prüfen Zustand, Version, Relation und Folgen der Übergänge, einschließlich erstmaliger Verarbeitung nach Beginn und Ende. Die Gegenproben `START_ONLY_AT_DUE` und `END_ONLY_AT_DUE` laufen in beiden Gruppen. Weitere Grenzen stehen in beiden Teil-Vermerken. [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung). |
| Mandantentrennung und Erlaubnis am Grant | `GRT-SC-02` prüft fremde und unbekannte Kennung im selben Mandant-B-Kontext und vergleicht Fehlercode und Text. Der exakte Code `ACCESS_NOT_GRANTED` steht im Vertragsbericht als Teil-Vermerk. Der Plan nennt dafür `wave-005-iam`; der Vermerk selbst nennt den fehlenden Code. `GRT-SC-03` prüft Quelle, Art und Ziel einzeln und verlangt bei Abweisung unveränderten Datensatz, bestehende Relation und keine neue Outbox-Zeile. Der frühere Teil-Vermerk zu Quelle, Art und Ziel ist entfallen. [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) · [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung). |
| Doku-Update und Reviews | Entwickleranleitung, Sensorzeile und Adapter-Anleitung wurden für den Teilstand fortgeschrieben. Die statische Nachprüfung schließt alle fünf Befunde der Erstprüfung. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates) · [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md). |

Der Plan weist die Port-Implementierung und die fehlenden Fehlercodes der Umsetzungswelle zu. Die neuen
Vertragsszenarien prüfen den Testkit-Aufbau und dessen öffentliche Ports anhand der Speicher-Doubles.

## Verdikt

Der bereitgestellte Teilstand ist mit grünem Gate und unabhängiger Nachprüfung belegt. Der Slice bleibt offen.
Die Entscheidung zur eigenen öffentlichen Lesesicht des Rollen-Neuberechnungsauftrags steht aus. Erst mit dieser
Grundlage lässt sich die offene Zusage für `ROLE_RECALCULATION` prüfen. Die drei Durchstiche und die Closure-Pflichten
stehen für den abschließenden Stand aus.
