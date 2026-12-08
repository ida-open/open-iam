# Verifikation von slice-240 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `e9df26de0cd2ce807da408bd40a4e4d833a845c0` gegen `3504c0f2` auf `main`.
`4ec3a7a2` trägt den Plan vor Code, `4c945f91` die Fälle und Gegenproben und `e9df26de` die
Korrektur der Positivmessung. Der im Zweitreview geprüfte Quelltext und die zugehörige Doku
stimmen mit dem verifizierten Stand überein.

## Eingangs-Kontext

- `slice-240` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) Nr. 1–2,
  [SPEC-239](../../spec/specification.md#spec-239--rückführung) Nr. 3–4 und
  [SPEC-348](../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 1 und 4–5.
- `45ab5fb8` trägt die Entscheidung zu Selbst-`REJECT`, `58888604` die Reihenfolge der Auflösung.
  [Spec-Review zur Reihenfolge](2026-12-07-slice-216-spec-review-g4-g5.md).
- [Code-Review](2026-12-08-slice-240-code-review.md) und
  [Nachschau](2026-12-08-slice-240-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `e9df26de`. Der Gate-Marker nennt den vollständigen Commit. Architektur und SOLID meldeten 0 Befunde, die Dokumentationsprüfung 1.824 Dateien mit 0 Befunden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. 38 von 44 Einheiten wurden übernommen. Beide Testkit-Module liefen auf JDK 21 und 25. Log `open-iam-slice-240-e9df26de-gates.log`. |
| Vertragsberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM. Die Fallkennungen und alle IAM-Zeilen stimmen mit der Baseline überein. Im BLF-Bericht entfällt allein der Teil-Vermerk zur noch offenen Entscheidung bei `.19`. Der gemeinsame Bericht und die Modulberichte weisen die gleichen Fallkennungen mit gleicher Teil-Markierung in JSON und Vertrags-JUnit-XML aus. |
| JDK 21 und 25 | Je 3.864 BLF- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. `PseudonymViolationTest` führt 617 Ausführungen mit je zwei Einträgen für jede der fünf neuen Gegenproben. `ContractGateTest` führt neun Ausführungen einschließlich des Tests mit der bisherigen Fixture. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `e9df26de` je mit Exit 0. Die drei Gradle-Meldungen belegen Erfolg in 77 s, 19 s und 11 s. Logs `open-iam-slice-240-e9df26de-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 3504c0f2 e9df26de` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Selbst-`REJECT` und `APPROVE` | `PSEUDO-E2E-006.2` prüft beide Entscheidungen am selben Anfordernden. Fehlendes Entscheidungsrecht und Ablauf genau bei `expiresAt` weisen die Ablehnung ab. `.19` prüft zwei getrennte Principals derselben aktiven Personenidentität. `APPROVE` benötigt eine andere Person, und `REJECT` ist derselben Person erlaubt. `.15` hält den Unterschied bei fehlender Zuordnung fest. Die Gegenproben der beiden Selbst-Ablehnungen färben genau `.2` bzw. `.19`. |
| Zustand und Auflösung | `.16` prüft je einen Ausfall von Schlüsselprovider und Tresor. Fremder Principal ergibt `ACCESS_DENIED`, `USED` und `REQUESTED` ergeben `REIDENTIFICATION_GRANT_INVALID`. Die optionale Aufrufbeobachtung misst beide Backends während der drei Abweisungen. Ein gültiges Grant erreicht das ausfallende Backend mit `PSEUDONYMIZATION_UNAVAILABLE` und bleibt `APPROVED`. Die Positivmessung beginnt nach den Statusabfragen und endet vor dem nächsten Lesen. Nach Wiederherstellung liefert es die Klartextwerte und setzt `USED`. Die gezielte Frühaufruf-Gegenprobe erhält den Abweisungscode und färbt genau `.16`. |
| Actor-Records ohne IAM | `.1` vergleicht `requestedBy` vor und nach der Freigabe und prüft das vollständige `approvedBy` bei einem zweiten Aussteller. Der Record-Vergleich fordert `issuer` und `principalId` sowie leere optionale Felder. Gegenproben mit ergänzter Identitätskennung des Anfordernden bzw. Personenkennung des Freigebenden färben jeweils allein `.1`. |
| Teil-Vermerke und Kompatibilität | Der Test mit delegierender Bestands-Fixture führt den vollständigen Katalog erfolgreich aus. Er prüft den Teil-Vermerk für die Backend-Aufrufe in `.16` und für die Zuordnungszugriffe in `.20`. Fixtures mit den optionalen Beobachtungen führen diese Prüfungen aus. Der öffentliche Bestandsvertrag von `ReidentificationFixture`, die öffentliche Aufrufform von `run` und der Subject-Konstruktor bleiben erhalten. |
| Review und Doku | Die unabhängige Nachschau bestätigt die Korrektur von F-1. Die Entwickleranleitung erklärt die Backend-Beobachtungen und ihre Teil-Vermerke. Die Sensorzeile hält den fachlichen Bezug. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Der Diff bleibt beim Rückführungs-Testkit, seinem Speicherdouble, dem Plan und der Dokumentation. Der Kontextfall
`.20` von `slice-239` und die dortige Teil-Grenze bleiben erhalten. Form und Aufbewahrung der Befehlskennung liegen
bei `slice-216`. `slice-168` und `wave-004-kern` tragen die produktiven Rückführungsfälle mit Audit, Scanner und
`SEC-24`. Der vollständige Actor-Record im Port-Fall ist eine Prüfung der zurückgegebenen Freigabeansicht.

## Verdikt

Die drei fachlichen Lieferpunkte, der unabhängige Review, die Doku und die Pflichtläufe sind belegt. Der
Planner übernimmt den Lerneintrag zur Abgrenzung des Positiv-Messintervalls, den Beobachtungsbeleg zu F-1
und den Ausgang des Risikos zum unterschiedlichen Umfang von `REJECT` und `APPROVE` vor dem Lifecycle-Move.
Die drei Paarungen prüft die Wellen-Closure.
