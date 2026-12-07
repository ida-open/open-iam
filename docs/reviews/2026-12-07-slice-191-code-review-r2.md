# Review-Report: slice-191 — 2026-12-07

**Review-Art:** Code-Review der Nacharbeit zu F-1 bis F-3.

**Gegenstand:** slice-191, Diff `b594bc1d..6c0270d1`. Geprüfter Implementierungsstand `6c0270d1`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form.** Der Report zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag und Pfad
> in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).
> Das Feld `Pfad` hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [F-1 bis F-3 des ersten Code-Reviews](2026-12-07-slice-191-code-review.md#findings) und slice-191 §3.
- [SPEC-384](../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung) Nr.
  2 bis 4,
  [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
  Nr. 2 und [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und [Hard Rules](../../AGENTS.md#3-harte-regeln).

---

## Findings

Die Nachschau ergab keine offenen oder neuen Befunde.

| Erstbefund | Ergebnis der Nachschau | Pfad |
|---|---|---|
| F-1 · Ungültiger fachlicher Fixture-Aufbau | Behoben. Die `object.read`-Regeln führen den Relationsschritt im `path`. Der eingebettete Prüffall enthält den Principal mit aktiver Identität, das abgefragte Objekt und die verbindende Relation. Im Modell von B trifft auf dieser Ausgangslage ein Verbot neben der Erlaubnis zu. Das Double berücksichtigt den Schritt im Prüfergebnis und ermittelt die rechterelevante Relationskennung aus dem Pfad. | [PolicyModelCompilerContract.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyModelCompilerContract.kt) · `val path = listOf(StepSeed(relation, PathDirection.FORWARD))`, [MemoryModelCompiler.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryModelCompiler.kt) · `val pathMatches = step == null` |
| F-2 · Doppelte Kennung beim Registrieren überschrieben | Behoben. Der lokale Katalog prüft beim Eintragen jeden Schlüssel. `ContractGateTest` übergibt derselben Registrierung zwei gleichnamige Einträge und erwartet die Abweisung. Der vollständige Abgleich beider Verzeichnisse und die Exit-Zuordnung bleiben Gegenstand von `slice-147`. | [PolicyMemoryContracts.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/PolicyMemoryContracts.kt) · `check(!containsKey(id))`, [ContractGateTest.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt) · `PolicyMemoryContracts.registerModules(entry, entry)` |
| F-3 · Unverändertheitsprüfung ohne Anfangsbestand | Behoben. Der Aufbau legt einen bestehenden Auftrag auch in A sowie Ereignis und Audit in beiden Mandanten an. Der Fall fordert vor der Vorschau belegte Bestände und vergleicht sie nach dem Commit. Die Gegenprobe zur Löschung von Aufträgen in A ist `CVP-CT-01` zugeordnet. | [CalculatedValuePreviewContract.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/CalculatedValuePreviewContract.kt) · `requireInventory(tenantId, it)`, [PolicyViolationTest.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/PolicyViolationTest.kt) · `PREVIEW_REMOVES_JOBS_IN_OWN_TENANT` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing/src/main` · überarbeitete Compiler- und Vorschaufälle | geprüft, ohne Befund |
| `blf-testing/src/test` · lokale Registrierung und überarbeitete Doubles samt Gegenproben | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind behoben.

**Übergabe:** Der Nachreview hält die statische Prüfung des Änderungsdiffs fest. Ausführung der Fälle und
Gate-Belege folgen in der Verifikation.
