# Verifikation von slice-172 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** Gemeinsamer Prüfstand `6a1596cbd9a948a67b7e566658c1aa1178166107` gegen `18081a85`.
Die Teilnehmerfälle stammen aus `0ede6d69`, `a2e73752` und der Reihenfolgekorrektur `362d950c`.
`69cedfe9` enthält die 42 erzeugten JVM-Stempel und die zwei erneuerten BLF-Vertragsberichte.

## Eingangs-Kontext

- `slice-172` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und
  [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6.
- [Spec-Nachprüfung](2026-12-07-slice-172-spec-review-r2.md).
- [Code-Review](2026-12-07-slice-172-code-review.md) · [Nachprüfung](2026-12-07-slice-172-code-review-r2.md) ·
  [Schlussprüfung](2026-12-07-slice-172-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6a1596cb`, Log `open-iam-wave-002-gates-combined-final.log`. Gradle meldete Erfolg in 10 min 17 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.785 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Alle 516 Bestandszeilen sind inhaltlich unverändert. Beide Modulberichte stimmen zwischen JSON und JUnit XML je Port und Fall einschließlich der Teil-Kennzeichnung überein. Alle elf neuen Fälle `FLC-SC-13` bis `FLC-SC-23` laufen ohne Teil-Vermerk unter der bisherigen Portkennung `framework-lifecycle`. |
| JDK 21 und 25 | Je 3.823 BLF- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. In `EntryViolationTest` stimmen je 453 Testnamen und ihre Häufigkeiten exakt mit dem Katalog überein. Die 23 neuen Teilnehmerverletzungen liefern je drei Ausführungen. Die Bestandsausführungen blieben erhalten. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `6a1596cb`. Gradle meldete Erfolg in 18 s, 20 s und 12 s. Logs `open-iam-wave-002-6a1596cb-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 18081a85 69cedfe9` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Öffentlicher Kompositionsvertrag | `blf-api` deklariert die zehn Operationen von `InitializationParticipant` und die spezifizierte `IssuerKeyPolicy` mit Aussteller, Mindestbitzahl, Begründung und Mandantengeltung. Die bisherigen Deklarationen von `FrameworkLifecycle` und `InitializationReport` bleiben erhalten. Die Standardmethoden ergeben leere Angaben und wirkungslose Signale. |
| Bindung, Prüfung, Restore und Ablage | `FLC-SC-13` bis `FLC-SC-17` beobachten ausdrückliche Bindung, Port- und Konfigurationsprüfung, Bestandszugriff, Audit-Restore und Teilnehmer-Restore sowie je Mandant die Arbeit nach dem Löschprotokoll. Ein Archivfehler hält spätere Phasen zurück. |
| Aussteller und Arbeitsaufnahme | `FLC-SC-18`, `FLC-SC-19` und `FLC-SC-23` prüfen einmal gelesene Ausstellerangaben, dokumentierte Abweichung, Audit und den korrekten Zeitpunkt der Quittierung. `FLC-SC-20` bis `FLC-SC-22` prüfen ausstehendes Startsignal, neutralen Teilnehmer und Sperre weiterer Arbeitsaufnahme. |
| Bestehender Einstieg und Doku | Der ursprüngliche Testkit-Einstieg bleibt aufrufbar. Der Gate-Einstieg verwendet die erweiterte Teilnehmer-Fixture. Die Schlussprüfung belegt die fachlich vorgesehene Reihenfolge in `FLC-SC-18`, wobei Ablagezugriffe in der vorgeschriebenen Phase bleiben. [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die Speicher-Fixtures beobachten die Teilnehmer und die Wirkung ihrer Anschlüsse. Die produktive Initialisierung
und dauerhaften Restore-Schritte je Geltungsraum bleiben bei `wave-004-kern` und `wave-005-iam`.
Die Tokenannahme über den OIDC-Adapter trägt `wave-006-adapter`. `slice-173` führt die übrigen
Initialisierungsfehler und `slice-147` den Signaturstand.

## Verdikt

Die beiden fachlichen Lieferpunkte, der unabhängige Review und alle Pflichtläufe sind belegt.
Die Planner-Closure ordnet die Folgelieferungen zu und integriert den verifizierten Stand auf `main`.
