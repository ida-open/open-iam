# Review-Report: slice-191 — 2026-12-07

**Review-Art:** Code-Review gegen den Slice-Plan, die verbindlichen Modulverträge und die Registrierungsvorgaben.

**Gegenstand:** slice-191, Implementierungsstand `b594bc1d` „Sechs Modulverträge und Isolationsfälle an die
Spezifikation angleichen“ gegen `main` bei `57345ac7`. Die Nacharbeit an den sechs Deklarationen, ihren
öffentlichen Fällen und der Registrierung wurde zusätzlich gegen ihren direkten Vorgänger gelesen.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan von slice-191, Plan-Review und die Reviews von slice-163 und slice-226. Der vollständige Abgleich
  beider Verzeichnisse und die Exit-Zuordnung des Gates liegen bei `slice-147`.
  [Plan-Review](2026-12-07-slice-191.md), [Review von slice-163](2026-12-04-slice-163-review.md), [Nachschau
  zu slice-226](2026-12-07-slice-226-review-r2.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
-
  [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
  Nr. 1 a) bis f), [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1 und
  [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
  Nr. 2.
- Architektursicht [ARC-082 bis ARC-085](../../spec/architecture.md#autorisierung--arc-082-bis-arc-088),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) und [Hard
  Rules](../../AGENTS.md#3-harte-regeln).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Mandantenmodelle setzen für `object.read` einen `relationTypes`-Filter, den die Spezifikation nur bei `relation.*` zulässt. Ein konformer Compiler meldet beim Lesen dieser Stände einen Inhaltsfehler, während `ISO-01` einen fehlerfreien Bericht und für den Erlaubnispfad `ALLOW` erwartet. | [SPEC-384](../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung) Nr. 2 b), e) und Nr. 3, [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1 | [PolicyModelCompilerContract.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyModelCompilerContract.kt) · `relationTypeIds = setOf(relation)` und `expectReport("unter A", a, standA.ref, report` | nein, das Speicher-Double prüft Inhaltsfehler aus `seed.faults` und wertet den Pfad im eingebetteten Prüffall nicht aus | Ungültiger fachlicher Fixture-Aufbau |
| F-2 | MEDIUM | Die Map überschreibt eine doppelt registrierte Modulvertragskennung beim Aufbau. Wenn der verbleibende Katalog die erwarteten Fälle meldet, bleiben die Schlüssel- und Fallprüfungen in `ContractGateTest` grün und die Doppelregistrierung im lokalen Verzeichnis bleibt unerkannt. | [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) Nr. 2, slice-191 §3 | [PolicyMemoryContracts.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/PolicyMemoryContracts.kt) · `val modules: Map<String, (PolicyDefect?, ModuleScopeFault?) -> ContractReport> = linkedMapOf(` | nein, `make test` erhält bereits die Map mit höchstens einem Eintrag je Schlüssel | Doppelte Kennung beim Registrieren überschrieben |
| F-3 | MEDIUM | `CVP-CT-01` legt im Speicheraufbau nur in B einen bestehenden Neuberechnungsauftrag an und die öffentliche Vorbereitung garantiert in A auch keine vorhandenen Ereignisse oder Audit-Einträge. Eine Vorschau, die beim Commit bestehende Aufträge aus dem aufrufenden Mandanten A entfernt, besteht den Fall mit leerem Auftragsbestand in A. | [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1, `CVP-CT-01`; slice-191 §3 | [CalculatedValuePreviewContract.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/CalculatedValuePreviewContract.kt) · `world.addObject(instance(A, pending, INPUT * FACTOR_A), false)` und `val before = listOf(A, B).associateWith(state::snapshot)` | nein, `make test` liest den vorhandenen Aufbau, dessen Auftragsbestand in A vor der Vorschau leer ist | Unverändertheitsprüfung ohne Anfangsbestand |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-api/src/main` · sechs Modulverträge einschließlich der Typen für Änderungsdaten und Vorschau | geprüft, ohne Befund |
| `blf-testing/src/main` · Guard und drei Zugriffsdatenquellen einschließlich Mengen-, Zeit- und Ruheorakel | geprüft, ohne Befund |
| `blf-testing/src/main` · übrige Bindungsproben für Compiler und Vorschau | geprüft, ohne Befund über F-1 und F-3 hinaus |
| `blf-testing/src/test` · Soll-Fallmengen, Unterscheidbarkeit im Bericht und Gegenproben | geprüft, ohne Befund über F-1 bis F-3 hinaus |
| `harness/README.md` und `docs/user/eigenen-adapter-schreiben.md` · Zuordnung der Modulverträge und Fallkennungen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ungültiger fachlicher Fixture-Aufbau · Doppelte Kennung beim Registrieren
überschrieben · Unverändertheitsprüfung ohne Anfangsbestand.

## Verdikt

**Merge-blockierend:** ja, F-1 bis F-3.

**Übergabe:** Die Befunde gehen an den Implementer. F-2 betrifft die doppelte Registrierung innerhalb des
lokalen Katalogs. `slice-147` trägt den vollständigen Abgleich beider Verzeichnisse und die Fehlerabbildung
des Gates. Der Review beruht auf statischer Lesung im separaten Arbeitsbaum. Gate-Läufe und Verifikation
liegen bei den dafür vorgesehenen Rollen.
