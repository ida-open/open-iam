# Review-Report: slice-228 — 2026-12-07

**Review-Art:** Code-Review gegen den Slice-Plan, die Architekturgrenzen und den Vertrag der Teststempel.

**Gegenstand:** slice-228, Diff `ade2281a..4444c942`. Geprüfter Implementierungsstand `4444c942`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-228 §§1 und 3, Verifikation des Stempelabschlusses in [slice-227](2026-12-07-slice-227-verifikation.md),
  [Hard Rules](../../AGENTS.md#3-harte-regeln).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).
- [SPEC-061](../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
  [SPEC-076](../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
  [SPEC-107](../../spec/specification.md#spec-107--blf-modulmatrix),
  [SPEC-279](../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1 und
  [SPEC-513](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6.
- [ARC-027](../../spec/architecture.md#arc-027),
  [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md),
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das interne Testprojekt bietet über `java-library` konsumierbare Produktionsvarianten, auch bei leerem Hauptquellsatz. Eine produktive Projektkante der Referenzanwendung kann deshalb auf `:blf-model-tests` auflösen und bleibt außerhalb der Build-Allowlists. | [SPEC-061](../../spec/specification.md#spec-061--modul-abhängigkeitsregeln), slice-228 §3 und [Grenze 4 der Architekturprüfung](../../harness/sensors/architecture-check.md#grenze--was-das-grün-nicht-abdeckt) | [Build des Testprojekts](../../blf/testing/blf-model-tests/build.gradle.kts) · `id("openiam.library")`, [Gradle-Konvention](../../build-logic/src/main/kotlin/openiam.library.gradle.kts) · `` `java-library` `` und [Build der Referenzanwendung](../../referenzanwendung/build.gradle.kts) · `implementation(project(":blf-model"))` | ja, eine isolierte Gegenprobe für die Referenzanwendung mit Architekturprüfung und Auflösung ihres Produktionsklassenpfads würde die Lücke bestätigen | Verbraucherkante außerhalb der Build-Allowlist |
| F-2 | LOW | Die Sensorzeile beschreibt den Erhalt beim Fehllauf über einen abweichenden Hash allein. Der Abschluss verlangt zusätzlich einen gültigen Altstempel und bei einer Testkit-Einheit die vollständige gültige Berichtsgruppe. | [SPEC-513](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 5, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | [Harness-Sensorübersicht](../../harness/README.md#sensors-feedback-gates) · „bei Fehllauf andere Hashes erhalten“ | nein, Dokumentation gegen den Vertrag gelesen | Sensorbeschreibung lässt Voraussetzung aus |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `settings.gradle.kts` und `tools/repo/architecture-settings.gradle.kts` | geprüft, ohne Befund. Ein gesonderter Include führt das Testprojekt außerhalb der Artefaktdeklaration. Die Sollform stimmt bytegleich mit den Settings überein. |
| `blf-model` und `blf-model-tests` | geprüft, ohne Befund über F-1 hinaus. Fünf `R100`-Renames erhalten Paket, Testcode und Orakel. Der Diff enthält keine Änderung an Produktionsquellen oder API. Das gemeinsame Profil bindet die Matrix und die einzelnen Test-Tasks, die Prüfung des Hauptquellsatzes steht in der Projektkonfiguration. |
| `.a-check.yml` | geprüft, ohne Befund über F-1 hinaus. Die neue Shape bindet Plug-in, `testImplementation` und die Hauptquellsatzprüfung als exakte Statements mit `unused: fail`. Die Allowlist von `blf-testing` lässt ausschließlich ihre bisherigen Ziele zu. |
| Publikationsmatrix, BOM, ABI und Produktionssicht | geprüft, ohne Befund. Das Testprojekt hat im geprüften Stand keine Publikationskonfiguration und keinen Eintrag in den Artefaktbeständen. |
| `stempel/`, Gradle-Hülle und Abschluss | geprüft, ohne Befund. Der Diff entfernt ausschließlich die beiden entfallenen `test-blf-model`-Belege. Die Einheiten und Hüllen werden weiter aus dem aufgelösten Gradle-Graphen ermittelt. Regeln für Schreibfreigabe, Rücknahme und Testkit-Berichte behalten ihre vorhandenen Träger. |
| Entwicklerdokumentation und Harness | geprüft, ohne Befund über F-2 hinaus. Der Testort sowie die Bindung an `make test` und die Build-Sollform sind beschrieben. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Verbraucherkante außerhalb der Build-Allowlist · Sensorbeschreibung lässt
Voraussetzung aus.

## Verdikt

**Merge-blockierend:** ja, F-1. Der Diff enthält aktuell keine solche Verbraucherkante. Die zugesagte Projektgrenze
braucht auch für die Referenzanwendung einen durchsetzbaren Ausschluss.

**Übergabe:** F-1 und F-2 gehen an den Implementer. Dieser Bericht hält die statische Prüfung im separaten
Arbeitsbaum fest. Ausgeführte Modellfälle beider JDKs, Gegenproben, erfolgreiche Stempelerzeugung, `make gates` und
die drei Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) stehen
zur gesonderten Verifikation aus.
