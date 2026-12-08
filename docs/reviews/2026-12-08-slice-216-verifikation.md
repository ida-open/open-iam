# Verifikation von slice-216 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `6bb85616aa19914f780b48b92e2024c05b6ad212` im festgeschriebenen Arbeitsbaum.
Die Planbasis ist `2a435810`. `20e26c55` trägt den Vor-Code-Plan. `35304697`, `aad92fdb`,
`c4d301b2`, `d8925ece` und `cb20146f` tragen die geprüften Änderungen.
Die gemeinsamen Laufbelege umfassen vier Slices. Der fachliche Abgleich dieses Berichts gilt `slice-216`.

## Eingangs-Kontext

- `slice-216` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. `366ebfd7` bindet die Rangfolge und den
  Wiederholungsrand. Maßgeblich sind `SPEC-484` Nr. 8, `SPEC-443` Nr. 1, 4 und 7 und `SPEC-441` Nr. 8 a).
- R2 bestätigt den Zusatzfall bei fehlendem Mandantenkontext nach READY. Die unabhängige Katalog-Nachschau
  bestätigt den zusätzlichen Treffer `PSEUDO-E2E-006.18` für `REID_APPROVE_AFTER_REJECT`.
  [Erstreview](2026-12-08-slice-216-code-review.md) · [R2](2026-12-08-slice-216-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6bb85616`, bestätigt durch den vollständigen Commit im Gate-Marker. Die Dokumentationsprüfung meldet 1.834 geprüfte Dateien und 0 Befunde. Architektur und SOLID melden 0 Befunde. Die Stempelprobe meldet 254 Prüfungen ohne Abweichung. 0 von 44 Einheiten wurden übernommen. Log `open-iam-wave-002-batch-6bb85616-gates.log`. |
| Vertragsberichte | 541 `PASS`, davon 396 BLF und 145 IAM. Die Fallkennungen stimmen mit der verifizierten vorangehenden Wellenbasis überein. JSON und Vertrags-JUnit-XML stimmen für Fallkennung, Adapter, Port und Teil-Markierung überein. |
| JDK 21 und 25 | Je 3.972 BLF-Testkit-, 1.519 IAM-Testkit- und 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. `PseudonymViolationTest` führt je JDK 628 Ausführungen. Die beiden Vorkommen von `RETENTION_EXCLUDES_EQUALITY` färben jeweils allein `PSEUDO-E2E-006.18` bzw. `PSEUDO-E2E-009.11`. `RUN_RESUME_FORM_BEFORE_CONTEXT` und der erweiterte Zustandsmutant `REID_APPROVE_AFTER_REJECT` bestehen mit dem jeweils exakten Fallorakel. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `6bb85616` je mit Exit 0. Die Gradle-Läufe dauerten 27s / 21s / 10s. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Logs `open-iam-wave-002-batch-6bb85616-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 67d77395 6bb85616` endete mit Exit 0. Die Zuordnung der oben genannten Commits wurde gegen die Planbasis `2a435810` geprüft. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Rangfolge · Rückführung | `PSEUDO-E2E-006.17` kombiniert ungültige Form und fehlende Erlaubnis unabhängig für Beantragung und Entscheidung. Getrennte Kontrollen weisen den jeweils ersten Fehler aus. |
| Rangfolge · Laufwiederaufnahme | `PSEUDO-E2E-009.8` prüft bei READY Form vor Erlaubnis und Mandantenkontext vor Form. Gültige und ungültige Form ergeben bei fehlendem Kontext `TENANT_CONTEXT_MISSING`. Die Quarantäne bleibt erhalten. `RUN_RESUME_FORM_BEFORE_CONTEXT` hat genau diesen Fall als betroffenes Orakel. |
| Wiederholungsrand · Rückführung | `PSEUDO-E2E-006.18` wiederholt Beantragung und Ablehnung exakt am Aufbewahrungsrand, verlangt Konflikt bei abweichender Eingabe und beobachtet nach dem Rand eine neue Ausführung mit Zustandsprüfung. Der Gleichheitsmutant ändert allein den Vergleich. Die erneute Ablehnung eines abgelehnten Grants nach Ablauf berührt auch den bestehenden Zustandsmutanten. |
| Wiederholungsrand · Laufwiederaufnahme | `PSEUDO-E2E-009.11` hält am Rand noch die laufende Aufzeichnung fest und prüft eine Millisekunde später die Neubewertung neben einer jüngeren Aufzeichnung. Der Gleichheitsmutant ändert nur den Vergleich im Lauf-Double. |
| Öffentliche Doku | Die Entwickleranleitung und die Sensorzeile halten die erweiterten Fallzusagen fest. Die öffentlichen Portsignaturen sind gleich geblieben. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |


Der Vertragsbericht hält die Grenzen zu Rückführungsereignissen, Scannern sowie Laufgruppen und
Migrationsereignissen fest. Die getrennten Voraussetzungen
für Mandantenkontext und Quarantäne aus `slice-239` und `slice-240` bleiben durch ihre bestehenden Fälle
gebunden. Produktive Ausführung, Auditschreiber und Tresor bleiben in ihren Produktionsaufträgen.

## Verdikt

Die beiden fachlichen Lieferpunkte, die Dokumentation, der unabhängige Review und die Pflichtläufe sind
belegt.
Der Planner hält bei der Closure die Prüfgrenzen in §7, den Steering-Loop-Lerneintrag,
den Beobachtungsbeleg oder dessen Ausbleiben und die Risikoausgänge fest. Die Wellen-Closure prüft
die drei Paarungen.
