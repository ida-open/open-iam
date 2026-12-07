# Verifikation von slice-186 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** Audit-Quellstand `e15bc565` gegen `2939b6f3` und integrierter Prüfstand
`5e7d80d6dae1c54230ce912e92beb6df1311f11f` gegen den veröffentlichten Stand `cc8373c4`.
`da82fa97` enthält die Stempel des ersten Laufs. `0ada3cf5` enthält die IAM-Stempel des Integrationslaufs.
Die Verifikation las feste Git-Objekte, die archivierte Baseline und die Laufberichte.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` auf `e15bc565` | Exit 0 in 10 min 53,381 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.763 Dateien mit 0 Befunden. Die frischen Modulberichte enthielten 504 bestandene Fälle. Log `open-iam-slice-186-gates-e15bc565.log`. |
| `make gates` auf `5e7d80d6` | Exit 0 in 92,040 s. Beide BLF-API- und IAM-Testkit-JDKs liefen frisch. Die Architektur- und SOLID-Fixtures bestanden die feste Stichprobe. 38 von 44 Einheiten wurden übernommen. Dokumentation prüfte 1.770 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `open-iam-slice-186-gates-5e7d80d6-canary.log`. |
| Gemeinsamer Vertragsbericht und Modulberichte | Auf `e15bc565` 504 `PASS` aus beiden frischen Modulberichten. Auf `5e7d80d6` 514 `PASS` und 0 `FAIL`, davon 369 BLF übernommen und 145 IAM frisch. Alle 514 Zeilen stimmen mit `cc8373c4` überein. Der integrierte Bericht erhält die 504 bisherigen Zeilen und die zehn bereits veröffentlichten Governance-Fälle aus `slice-201`. Die JSON- und JUnit-XML-Modulberichte stimmen einschließlich der Teil-Kennzeichnung überein. |
| JDK 21 und 25 | Auf `e15bc565` je sechs `AuditEventDraftTest`, 16 `SecurityTest` und acht `ContractGateTest`. Die Namen stimmen je JDK exakt mit dem Quellstand überein. Die sechs API-Tests liefen auf `5e7d80d6` erneut. Der Integrationslauf übernahm die Ergebnisse der Sicherheits- und Vertrags-Gate-Tests aus den Stempeln. Die frische IAM-Suite meldet je JDK 1.506 Tests mit exakt 1.501 Namen in `ViolationTests`. Alle verglichenen Suiten melden 0 Fehler, Fehlschläge und Auslassungen. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `5e7d80d6`. Gradle meldete Erfolg in 20 s, 19 s und 11 s. Logs `open-iam-slice-186-5e7d80d6-durchstich*.log`. Auf `e15bc565` endeten die drei Targets ebenfalls mit Exit 0. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 2939b6f3 e15bc565` und `git diff --check cc8373c4 5e7d80d6` endeten mit Exit 0 und leerer Ausgabe. `blf/` und `referenzanwendung/` sind zwischen den beiden geprüften Quellständen unverändert. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Genau eine Kettenkennung | `AuditEventDraft` prüft die exklusive Wahl von `tenantId` und `installationId` sowie die Form der Installationskennung. `AuditEvent` trägt den Draft. Die Persistenz-Fixtures verwenden eine echte Installationskennung. Der Chain-Store-Fall liest sie aus der separat gespeicherten Installationskette. [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) a) · [SPEC-352](../../spec/specification.md#spec-352--audit-der-installation). |
| Die drei Feldgruppen | `lifecycle` ist an `LIFECYCLE_CHANGE` im Mandanten gebunden. Die Gründe und vier Kalendertage sind einzeln optional. `policyChange` bindet bei `SECURITY_POLICY_RELAXED` jeden Parameter an seinen Zahl- oder Enum-Typ. `tenantChange` ist bei einem `TENANT_CHANGE` im Mandanten Pflicht. Die Installationsabweisung lässt sich ohne Zustandsgruppe ausdrücken. [Lebenszyklus](../../spec/specification.md#spec-227--audit-datenschutz-und-fehlerklassen-des-lebenszyklus) · [Policy](../../spec/specification.md#spec-267--tls-profil-der-transportabsicherung) · [Mandantenverwaltung](../../spec/specification.md#spec-301--mandantenverwaltung). |
| Bestehende Java-Aufrufform | Der API-Test sucht den öffentlichen JVM-Konstruktor mit den 13 bisherigen Parametertypen in derselben Reihenfolge, ruft ihn über Reflection auf und vergleicht den vollständigen Draft. Beide JDKs führen den Test aus. |
| Bestehende Kette und Reconciliation | Zwei feste kanonische Hash-Vektoren und die Tests zu `governance` und `drift` schützen die bisherigen Mandanten-Bytes. Der Schreiber prüft alle Drafts vor dem ersten `AuditLog.append` auf Kettenkennung und kodierbare Felder. Eine Installationstransaktion darf für eine explizit gewählte Mandantenkette schreiben. Der Positivfall beobachtet Zielkette und Hashwurzel. |
| Review und Dokumentation | Die unabhängige Nachprüfung bestätigt auf `e15bc565` die Behebung von F-1 bis F-3 und meldet keine neuen Befunde. Die Adapter-Anleitung und Sensorzeile führen die neue Scope-Form und Fixture-Bindung. [Code-Review](2026-12-07-slice-186-code-review.md) · [Nachprüfung](2026-12-07-slice-186-code-review-r2.md) · [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Closure, Beobachtung, Risiken und Verknüpfungen | Der Planner-Entwurf enthält den Lerneintrag, die drei Risikoausgänge und die Folgearbeiten. Das Roadmap-Drift-Log trägt den Umfangsschnitt. Die Notiz dokumentiert den Verzicht auf einen zusätzlichen Registereintrag. Ablage und Verknüpfungen folgen mit der Planner-Closure. |

Die Installations-Fixture verwendet `AUDIT_CHECKPOINT` mit `EXECUTED`. Die Prüfhülle für `AuditLog` verlangt
diese Eingangsform beim Seal. Die bestehende Mandanten-Kodierung bleibt für die vorhandenen Felder wirksam.
Die kanonische Kodierung der neuen Feldgruppen samt produktiven Schreibern und Lesern trägt `wave-004-kern`.
`slice-185` trägt die Driving-Port-Fälle, `slice-187` die noch offene Feldform der Installationsabweisung und
`slice-236` bis `slice-238` die übrigen Feldgruppen.

Bei der Integration von `slice-201` gleicht das Vertretungsorakel das optionale Mandantenfeld mit Mandant A ab.
Eine Installationskennung oder ein anderer Mandant erfüllt das Orakel weiterhin nicht. Die Sensorzeile hält
die Audit- und Governance-Bindungen fest.

## Verdikt

Die beiden fachlichen Lieferpunkte, der unabhängige Review und alle Pflichtläufe sind belegt. Die Planner-Closure
ordnet die Folgearbeiten zu und integriert den verifizierten Stand auf `main`.
