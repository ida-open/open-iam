# Verifikation von slice-179 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** Quellstand `d7d4295d4da00d0c87d5b5e04218bd4b06e2d0a7` gegen den Anspruchsstand `41ca035a`.
`99b5cfce` enthält die vom Lauf erneuerten Stempel und Berichte.
Die Verifikation las feste Git-Objekte, die archivierte Baseline und die Laufberichte.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `d7d4295d` in 10 min 44,759 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.754 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `open-iam-slice-179-gates-d7d4295d.log`. |
| Gemeinsamer Vertragsbericht und BLF-Bericht | 504 `PASS` und 0 `FAIL`, davon 369 BLF und 135 IAM, beide frisch. Alle 504 Bestandskennungen blieben erhalten. Alle 135 IAM-Zeilen sind inhaltlich unverändert. Nur `BGW-SC-03` ergänzt den Teil-Vermerk zur Prüfung paralleler Aufrufe im Mandanten. JSON und Vertrags-JUnit-XML des BLF-Testkits stimmen je Port und Fall einschließlich der Teil-Kennzeichnung überein. |
| `EntryViolationTest` auf JDK 21 und 25 | Je JDK liefen in 19 BLF-Suiten 3.656 Tests ohne Fehler, Fehlschläge oder Auslassungen. In `EntryViolationTest` bestätigt der Vergleich exakt 384 Namen mit ihren Häufigkeiten. Neun neue Katalogverletzungen ergeben je drei zusätzliche Ausführungen. Die 118 Bestandsverletzungen behalten ihre Zielfälle. Auch die drei Tests in `BackgroundWorkOwnershipTest` bestanden je JDK. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `d7d4295d`. Gradle meldete Erfolg in 18 s, 19 s und 10 s. Logs `open-iam-slice-179-d7d4295d-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 41ca035a d7d4295d` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Öffentliche Arbeitsart im Kern-Port | `BackgroundWork.ISSUER_REJECTION_SUMMARY` steht in `blf-api`. Die Arbeitsart hat den Geltungsraum `INSTALLATION`. Eine bearbeitete Einheit ist eine fällige Zählerzeile eines Ausstellers. Den Signaturstand führt `slice-147`. [SPEC-486](../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) Nr. 1 · [SPEC-532](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge). |
| Testkit und Gegenproben | `BGW-SC-01` prüft ohne fällige Zählerzeile `WorkResult(0, false)` und leere Bestände. `BGW-SC-02` prüft die Fixture-Gruppengröße, `more` bei Rest, den Abschluss mit `WorkResult(1, false)` und die tatsächlichen Kennungen bearbeiteter und fälliger Zeilen. `BGW-SC-05` verlangt `SCHEMA_VALIDATION_FAILED` für `TENANT` und `ALL_TENANTS` ohne Bestandsänderung sowie für `INSTALLATION` bei einer fremden Umsetzung. |
| Unabhängiger Review und Dokumentation | Die unabhängige Nachprüfung bestätigt auf `d7d4295d` die Behebung von F-1 und meldet keine neuen Befunde. [Code-Review](2026-12-07-slice-179-code-review.md) · [Nachprüfung](2026-12-07-slice-179-code-review-r2.md). Entwickleranleitung, Sensorzeile und Adapter-Anleitung benennen die Installationsarbeit und den Fixture-Aufbau. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates) · [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md). |
| Closure, Beobachtung, Risiko und Verknüpfungen | Der Planner-Entwurf enthält den Lerneintrag, den Registerbeleg zur fehlenden Enum-Art und die Folgearbeiten. Die erfolgreiche Scope-Gegenprobe belegt den vorgesehenen Ausgang des Risikos zur Installationsgeltung. Ablage und Verknüpfung folgen mit der Planner-Closure. |

`BGW-SC-01` und `BGW-SC-02` rufen die Sammelarbeit vor dem Anlegen von Mandanten auf. Die Gegenprobe
`WORK_ISSUER_REQUIRES_TENANT` färbt genau diese beiden Szenarien rot. Das Testkit führt einen installationsweiten
Bestand im Speicher. Die Fixture liefert die Gruppengröße.
Die produktive Zählerablage, Audit- und Outbox-Wirkungen, Metrik und Einbindung der Aufrufer liegen in den
nachfolgenden Wellen. `BGW-SC-03` weist die Prüfung paralleler Aufrufe für die Mandantenarbeit aus.

| Szenario | Zusätzliche Gegenproben |
|---|---|
| `BGW-SC-01` | Leerer Bestand meldet eine bearbeitete Zeile. |
| `BGW-SC-02` | Übergröße der Gruppe, verborgener Rest, gemeldete Bearbeitung ohne Bestandsänderung. |
| `BGW-SC-05` | Annahme der Tenant- und All-Tenants-Aufrufe, Ablehnung nach Bearbeitung, Annahme installationsweiter Arbeit durch eine fremde Umsetzung. |

## Verdikt

Die öffentliche Arbeitsart, ihre Vertragsfälle, der unabhängige Review und alle Pflichtläufe sind belegt.
Die Planner-Closure veröffentlicht den Registerbeleg, bestätigt die Folgearbeiten und integriert den geprüften
Stand auf `main`.
