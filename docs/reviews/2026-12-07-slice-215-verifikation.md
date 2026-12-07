# Verifikation von slice-215 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** Gemeinsamer Prüfstand `6a1596cbd9a948a67b7e566658c1aa1178166107` gegen `18081a85`.
Die Ausfallorakel stammen aus `bcd416c3` und der Integrationskorrektur `f0381a18`.
`69cedfe9` enthält die 42 erzeugten JVM-Stempel und die zwei erneuerten BLF-Vertragsberichte.

## Eingangs-Kontext

- `slice-215` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-087](../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery) und
  [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 b).
- [Code-Review](2026-12-07-slice-215-code-review.md) · [Nachprüfung](2026-12-07-slice-215-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6a1596cb`, Log `open-iam-wave-002-gates-combined-final.log`. Gradle meldete Erfolg in 10 min 17 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.785 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Alle 516 Bestandszeilen sind inhaltlich unverändert. Beide Modulberichte stimmen zwischen JSON und JUnit XML je Port und Fall einschließlich der Teil-Kennzeichnung überein. Die sieben betroffenen Fälle behalten ihre Kennungen, Teil-Vermerke und grünen Ergebnisse. |
| JDK 21 und 25 | Je 3.823 BLF- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. Die exakten Namen und Häufigkeiten der vier Katalog-Suiten stimmen auf beiden JDKs. Die 14 zusätzlichen `ERROR`-Proben führen zu 26 zusätzlichen Ausführungen einschließlich der Enum-Prüfungen. `PseudonymViolationTest` zählt 595, `ContractViolationTest` 631, `EngineContractViolationTest` 113 und `AuditViolationTest` 45 Ausführungen. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `6a1596cb`. Gradle meldete Erfolg in 18 s, 20 s und 12 s. Logs `open-iam-wave-002-6a1596cb-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 18081a85 69cedfe9` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Vertragsfall | Unabhängig injizierte Ausfallaufrufe |
|---|---|
| `LKP-CT-03` | `readableKeyIds` und `mac`. |
| `DLA-CT-02` und `DMA-CT-03` | Jeweils `append` bei Schreibfehler und `list` ohne Lesezugriff. |
| `AKP-CT-03` | Jeweils `keys` und `sign` für Mandant und Installation. |
| `PKP-CT-03` | `keys` bei ausgefallener Verwahrung. |
| `SPV-CT-03` | `resolve` bei ausgefallener Verwahrung. Die Gegenprobe verlangt die Berichtsmeldung mit Fehlerklasse ohne Adaptermeldung. |
| `PRC-CT-06` | `wake` und `cancel` bei ausgefallener Prozess-Engine. |

Die Hülle umfasst je den bezeichneten Adapteraufruf. Ein `Error` liefert das erwartete `ERROR`, die vertragliche
`Exception` bleibt Teil des grünen Ausfallorakels und fehlerhafter Erfolg ergibt `FAIL`. Der Mutationstest
verlangt je Gegenprobe die exakte Fallkennung und das exakte Verdikt. Alle übrigen Fälle desselben Ports
müssen grün bleiben. Der Wiederholungskatalog behält nach der Integrationskorrektur sein ausdrückliches
`FAIL`-Orakel. Bestehende fachliche Abweisungen und Produktionspfade liegen außerhalb der Ausfalltabelle.

Die Entwickleranleitung und die gemeinsame Sensorzeile bilden die geänderte Fallauswertung ab.
[Entwickleranleitung](../developer/bauen-und-testen.md#tests) ·
[Sensor-Index](../../harness/README.md#sensors-feedback-gates).

## Verdikt

Alle sieben Vertragsfälle und vierzehn einzeln geprüften Ausfallaufrufe sind belegt. Die unabhängige
Nachprüfung bestätigt die Integrationskorrektur. Die Planner-Closure führt den Signaturstand als Folgearbeit.
