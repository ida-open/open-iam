# Verifikation von slice-185 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** Gemeinsamer Prüfstand `6a1596cbd9a948a67b7e566658c1aa1178166107` gegen `18081a85`.
Die Audit-Fälle stammen aus `9e6e6050` bis `e4fa1cc0` mit der Fixture-Umbenennung in `9c315e2f`.
`69cedfe9` enthält die 42 erzeugten JVM-Stempel und die zwei erneuerten BLF-Vertragsberichte.

## Eingangs-Kontext

- `slice-185` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-481](../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse),
  [SPEC-482](../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits) und
  [SPEC-222](../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel).
- [Code-Review](2026-12-07-slice-185-code-review.md) · [Nachprüfung](2026-12-07-slice-185-code-review-r2.md) ·
  [Schlussprüfung](2026-12-07-slice-185-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6a1596cb`, Log `open-iam-wave-002-gates-combined-final.log`. Gradle meldete Erfolg in 10 min 17 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.785 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Alle 516 Bestandszeilen sind inhaltlich unverändert. Beide Modulberichte stimmen zwischen JSON und JUnit XML je Port und Fall einschließlich der Teil-Kennzeichnung überein. Vierzehn neue Fälle gehören zu den fünf Audit- und Aussteller-Ports. |
| JDK 21 und 25 | Je 3.823 BLF- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. In `AuditDrivingViolationTest` stimmen je 46 Testnamen und ihre Häufigkeiten exakt mit dem Katalog überein. Dazu gehören 40 Verletzungen, fünf Port-Vollständigkeitsprüfungen und eine Prüfung des gesamten Katalogs. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `6a1596cb`. Gradle meldete Erfolg in 18 s, 20 s und 12 s. Logs `open-iam-wave-002-6a1596cb-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 18081a85 69cedfe9` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Port und Fälle | Beleg |
|---|---|
| `audit-query` · `AUQ-SC-01` bis `03` | Getrennte Ketten, gemeinsamer Seitenübergang für Archiv und Online nach Kettenposition, fremde oder unbekannte Cursor und Abweisung vor Kettenzugriff. Das Feldorakel nutzt die Lebenszyklusfelder aus `slice-186` und prüft die exakte Projektion einschließlich eines weiterhin erlaubten Datums. |
| `audit-verifier` · `AVR-SC-01` bis `03` | Unterschiedliche Ketten und Prüfgrenzen, Abgleich eines signierten Prüfpunkts mit dem tatsächlich behaltenen Kopf sowie Verlust des jüngsten Prüfpunkts. Fehlende geladene Schlüssel führen zu `NOT_EXECUTED`. |
| `audit-retention` · `ART-SC-01` bis `03` | Entfernung nur am abgelaufenen Kettenanfang, unveränderter Eintrag hinter der Grenze und Kopf unmittelbar vor dem eigenen Prüfpunkt-Ereignis. Signaturfehler, Bestandsort der jungen Zeile, Ketten- und Mandantengrenze bleiben beobachtbar. |
| `issuer-rejection` · `IRP-SC-01` bis `03` | Inhalt des Installationsereignisses, ausstellergetrennte Zähler und Fenstergrenze, sowie die Fehler bei fehlender Installationskennung oder fehlschlagender Persistenz. [SPEC-352](../../spec/specification.md#spec-352--audit-der-installation) Nr. 7. |
| `issuer-key-record` · `IKR-SC-01` und `02` | Online- und Archivtreffer für den richtigen Mandanten, Aussteller und numerischen Wert, sowie die Fehlermeldung bei nicht lesbarer Kette. [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6 f). |
| Integration und Doku | Die Betreiber-Fixtures heißen `FixtureAuditRetention` und `FixtureAuditVerifier`. Die Namen unterscheiden sie von den Driving Ports. Architektur und Dokumentation prüfen die gemeinsame Fassung. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Vier neue Fälle tragen Teil-Vermerke. `ART-SC-01` und `ART-SC-03` grenzen die jeweilige Ereignisnutzlast aus.
`AVR-SC-02` grenzt NOTICE und weitere Befundursachen aus. `IRP-SC-02` prüft Einzelereignisse und Fensterwechsel.
Sammelnutzlast, Verwaltungsweg und Worker stehen in seinem Teil-Vermerk.

Die Portfälle beobachten die öffentliche API über Speicher-Fixtures. Die offenen fachlichen Festlegungen und die
formale Aufnahme der Fixture-Kennungen führt `slice-187`. Die produktiven Audit-Ports, Schlüsseloperationen
und Durchstichfälle der Audit-Kette trägt `wave-004-kern`. Die Isolationsfälle des Driving Adapters bleiben
`slice-152` zugeordnet.

## Verdikt

Die fünf Port-Suiten, die besonderen Cursor-, Kettenkopf- und Feldschutzorakel sowie Review und Pflichtläufe
sind belegt. Die Planner-Closure ordnet die offenen Festlegungen und produktiven Nachweise zu.
