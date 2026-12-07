# Verifikation von slice-239 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `b51d8bdb1ddb1e7ab8def61ab679522551b40014` gegen den veröffentlichten Merge-Elternstand
`c91f3c93`. `e22bd057`, `50ef779b` und `12773c3b` tragen die Fallmatrix, die Zugriffsmessung und die
Kompatibilitätskorrektur. `49304f43` enthält die vier erneuerten JVM-Stempel und den BLF-JSON-Bericht.

## Eingangs-Kontext

- `slice-239` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals) Nr. 3 und
  [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3.
- [Spec-Review](2026-12-07-slice-216-spec-review-g4-g5.md).
- [Code-Review](2026-12-07-slice-239-code-review.md) · [Nachprüfung](2026-12-07-slice-239-code-review-r2.md) ·
  [Schlussprüfung](2026-12-07-slice-239-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `b51d8bdb` in 11 min 17,720 s. Beide Testkit-Module liefen auf JDK 21 und 25 frisch. 38 von 44 Einheiten wurden übernommen. Dokumentation prüfte 1.805 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `iam239-gates-final.log`. |
| Gemeinsamer Vertragsbericht und Modulberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Alle 541 Fallkennungen und sämtliche IAM-Zeilen blieben erhalten. Einzig der Teil-Vermerk von `PSEUDO-E2E-006.20` änderte sich. Die neue Fassung nennt den echten Verwaltungskontext und die verbleibenden Audit-Grenzen. JSON und Vertrags-JUnit-XML beider Module stimmen je Port und Fall einschließlich Teil-Kennzeichnung überein. Die frischen Modulberichte sind bytegleich mit den Berichten in `49304f43`. |
| JDK 21 und 25 | Je 3.836 BLF- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. Die vollständigen Namensmultisets stimmen mit der Baseline und den erwarteten Zugängen überein. `PseudonymViolationTest` führt 607 Ausführungen mit je zwei Einträgen pro neuer Gegenprobe. `ContractGateTest` führt neun Ausführungen einschließlich des neuen Tests mit der bisherigen Fixture. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `b51d8bdb`. Gradle meldete Erfolg in 80 s, 20 s und 11 s. Logs `open-iam-slice-239-b51d8bdb-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check c91f3c93 49304f43` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Identitätsabgleich in `PSEUDO-E2E-006.20` | `request`, `read`, `decide` und `execute` prüfen getrennte Aufbauten mit fehlendem oder inaktivem Identitätsdatensatz bei vorhandener Principal-Zuordnung. Abweichend genannte aktive Identität ergibt `IDENTITY_CONTEXT_MISMATCH`. Passende oder weggelassene Angabe ergibt `ACCESS_DENIED`. Nach Wiederherstellung der aktiven Zuordnungen vergleicht der Fall beide vollständigen vorbereiteten Freigabeansichten. Ein Auftrag mit geänderten Attributen zeigt, dass seine abgewiesene Befehlskennung wiederverwendbar bleibt. |
| Vorgelagerter Mandantenkontext | Die Aufrufe im Zustand `READY` ergeben auch bei konkurrierendem Identitäts-, Berechtigungs- oder Formfehler `TENANT_CONTEXT_MISSING`. Die optionale Lesesicht hält den Zugriffszähler bei fehlendem Mandanten unverändert. Der zulässige Kontrollaufruf erhöht ihn. Eine eigene Gegenprobe liest die Principal-Zuordnung und gibt weiterhin denselben Abweisungscode zurück. [SPEC-484](../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung) Nr. 5. |
| Bisherige Fixture und Teil-Vermerk | `ReidentificationFixture`, die öffentliche Aufrufform von `ReidentificationScenarios.run` und der Subject-Konstruktor bleiben erhalten. Ein Regressionstest führt den vollständigen Rückführungskatalog mit einer delegierenden Bestands-Fixture ohne Zählersicht aus. In diesem Aufbau nennt der Bericht zusätzlich die unbeobachteten Zuordnungszugriffe. Im offiziellen Speicheraufbau ist der Zugriffszähler beobachtbar. |
| Audit und Verwaltungspfad | `.20` nennt den fehlenden Auditnachweis einschließlich `IDENTITY_CONTEXT_REJECTED` und den echten Verwaltungskontext im Teil-Vermerk. Die Roadmap trägt diesen produktiven Nachweis zur Mandantenverwaltung in `wave-005-iam`. Die Fälle beobachten vorbereitete Freigabeansichten und die Wiederverwendung einer Request-Kennung. Andere Freigaben und Aufzeichnungen von `decide` gehören zu den Grenzen dieser Beobachtung. [Roadmap](../plan/planning/in-progress/roadmap.md#nächste-wellen). |
| Review und Doku | Die unabhängigen Nachprüfungen bestätigen F-1 bis F-3. Entwickleranleitung und Sensorzeile verorten die Kontextprüfung in der Rückführung. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die sechs neuen Gegenproben richten sich ausschließlich auf `PSEUDO-E2E-006.20`. Vier Bestandszuordnungen
wurden für `.15`, `.19` und `.20` an die getrennten Prüfungen angepasst. `.19` verwendet eine aktive
Dienstidentität derselben Person, um die spätere Schranke für entscheidende Handlungen zu beobachten.
[SPEC-348](../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 2.

## Verdikt

Die beiden fachlichen Lieferpunkte, der unabhängige Review und die Pflichtläufe sind belegt. Der produktive
Verwaltungspfad und die im Teil-Vermerk benannten Auditbelege verbleiben bei ihren Folgearbeiten.
Der parallel veröffentlichte Planungs- und Spezifikationsstand bis `0e11d914` enthält gegenüber `c91f3c93`
keine Änderungen unter `blf/`, `iam/` oder `referenzanwendung/`.
