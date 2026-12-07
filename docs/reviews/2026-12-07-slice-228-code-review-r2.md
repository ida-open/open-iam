# Review-Report: slice-228 — 2026-12-07

**Review-Art:** Code-Review der Nacharbeit zu F-1 und F-2.

**Gegenstand:** slice-228, Korrekturdiff `4444c942..a4ea3bce` und Gesamtdiff `ade2281a..a4ea3bce`. Geprüfter
Implementierungsstand `a4ea3bce`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-228 §§1 und 3 und [F-1 und F-2 des ersten Code-Reviews](2026-12-07-slice-228-code-review.md#findings).
- [SPEC-061](../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
  [SPEC-076](../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
  [SPEC-513](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 3 und 5.
- [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
  [Hard Rules](../../AGENTS.md#3-harte-regeln).

---

## Findings

Die Nachschau ergab keine offenen oder neuen Befunde.

| Erstbefund | Ergebnis der Nachschau | Pfad |
|---|---|---|
| F-1 · Verbraucherkante außerhalb der Build-Allowlist | Behoben. Die Konfiguration des internen Testprojekts bindet in allen Projekten des Hauptbuilds einen Wächter an `ProjectDependency`-Einträge. Im regulären Make-Build prüft er beim Konfigurieren sowohl vorhandene als auch später hinzugefügte Projektkanten und weist die Referenzanwendung beim Bezug auf das interne Projekt ab. Die Shape bindet den Wächter als erforderliche Build-Anweisung. | [Build des Testprojekts](../../blf/testing/blf-model-tests/build.gradle.kts) · `dependencies.withType<ProjectDependency>().all` und `require(path != internesTestprojekt)`, [.a-check.yml](../../.a-check.yml) · `val internesTestprojekt = path` |
| F-2 · Sensorbeschreibung lässt Voraussetzung aus | Behoben. Die Sensorzeile beschreibt wieder den Erhalt gültiger Belege mit abweichenden Hashes. Die Erläuterung zur Architekturprüfung nennt die Gradle-Konfigurationsprüfung für Hauptquellen und eingehende Projektabhängigkeiten. | [Harness-Sensorübersicht](../../harness/README.md#sensors-feedback-gates) · „bei Fehllauf gültige Belege anderer Hashes erhalten“ |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Gradle-Hauptquellsatz, JDK-Matrix und deklarierte Projektkanten | Geprüft, ohne Befund. Der einzige vom internen Projekt deklarierte Projektbezug liegt weiter in `testImplementation`. Die Prüfung eingehender Abhängigkeiten erfasst die Konfigurationen des Hauptbuilds. |
| `settings.gradle.kts`, Build-Sollform und Veröffentlichung | Geprüft, ohne Befund. Das interne Projekt bleibt getrennt von den Artefaktdeklarationen. Der Diff enthält keine Änderung an Produktionsquellen, Publikationskonfigurationen, BOM oder öffentlicher API. |
| Testquellen und Stempelbestand | Geprüft, ohne Befund. Der Gesamtdiff zeigt fünf `R100`-Renames und trägt als einzige Entfernungen die zwei alten Modellstempel. Der Korrekturcommit ändert weder die Hash- und Abschlusslogik noch Stempeldateien. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind behoben.

**Übergabe:** Der Nachreview hält die statische Prüfung von `a4ea3bce` fest. Eine vorausgegangene lokale Gegenprobe
am Prototyp meldete beim Hinzufügen der Referenzkante `:blf-model-tests darf keine Projektabhängigkeit sein`. Die
Gegenprobe am committeten Stand, die exakten Stempel- und Gate-Ergebnisse und die drei Durchstiche nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) stehen zur gesonderten Verifikation
aus.
