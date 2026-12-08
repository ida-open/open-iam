# Review-Report: slice-198 — 2026-12-08

**Review-Art:** Code und Plan gegen die festgelegten Port-Verträge und Konventionen.

**Gegenstand:** `e3730640..c88441e9`.

**Skill:** `.harness/skills/reviewer.md` @ `c88441e9` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Plan von `slice-198`, Plan-Commit `4f2b4ca5` und übernommene Abgrenzungen aus `slice-171` und `slice-173`.
- Spezifikation `SPEC-336`, `SPEC-354`, `SPEC-357`, `SPEC-358`, `SPEC-463` Nr. 6 c) und `SPEC-506` Nr. 1. Sicht
  `ARC-025` und `ARC-090`.
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- [ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- `AGENTS.md` §3 und frühere Berichte zu `slice-171`, `slice-173` und `slice-196`.

---

## Findings

Jedes Finding folgt §Output-Schema des Reviewer-Skills und
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Wiederholung in ALW-SC-10 beobachtet Version und Ereignis, aber der nach dem Schreibfehler erneut angenommene Eintrag wird aus dem Stand nie gelesen. Ein Adapter kann bei dieser Wiederholung Versionswechsel und Ereignis melden und die alte Liste beibehalten, ohne dass der Fall rot wird. | `SPEC-336` Nr. 3 und 5, [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/AllowlistScenarios.kt` · `val next = apply(tenant, entry("k1", 1), entry("k2", 2))` | ja, `make test` mit Gegenadapter am erneuten erfolgreichen Schreibweg | Prüfungsumfang kleiner als Zusage |
| F-2 | MEDIUM | OBP-SC-04 erfasst bei SuccessFactors einen fehlenden Endpunkt und ein fehlendes Secret. Das Double akzeptiert auch eine SuccessFactors-Quelle mit einem lokalen Pfad als location, obwohl SPEC-357 Nr. 2 dort die HTTPS-Form aus SPEC-506 Nr. 1 verlangt. | `SPEC-357` Nr. 2, `SPEC-506` Nr. 1 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryOperatorBindings.kt` · `if (binding.adapterType == "successfactors" || ownProfile == true) return networkSourceInvalid(binding)` | ja, `make test` mit SuccessFactors-Bindung mit vorhandenen Netzangaben und falscher location-Form | Prüfungsumfang kleiner als Zusage |
| F-3 | MEDIUM | OBP-SC-08 hat jeweils höchstens ein Ziel je entfernter Kennung. Ein Adapter, der von mehreren durch dieselbe Kennung benannten Zielen nur das erste entfernt und die Kennung im Audit führt, passiert den Lauf. | `SPEC-357` Nr. 2 und 3, [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/OperatorBindingScenarios.kt` · `fixture.nameTarget(A, "target-7", "sole")` | ja, `make test` mit Gegenadapter zur Zielmenge je Kennung | Prüfungsumfang kleiner als Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ALW-SC zu Startversion, Schlüsselform und Installationskennung | Geprüft, ohne weiteren Befund. Gültige Ed25519- und P-256-SPKIs, abgeschnittenes Padding, geänderte Restbits, DER-Endbyte, vertauschte Algorithmen und P-384 stehen als unterscheidbare Eingaben. Die Installations-Fixture kombiniert fehlende oder ungültige Kennung jeweils mit gültiger und ungültiger Liste. |
| OBP-SC zu Sortierung, fehlgeschlagenem Schreiben und Zielersatz | Geprüft, ohne weiteren Befund. Die Permutation folgt auf dieselbe Liste. Beim Fehlschreiber bleiben vorheriger Stand und Zielentfernung unverändert. Zwei Mandanten beobachten alte und neu beantragte Belegungen getrennt. Das gemischte Zielbeispiel unterscheidet ersetzte und entfernte Ziele. |
| Mutantenkatalog und Regeldurchsetzung | Geprüft, ohne weiteren Befund. Die Zuweisung geänderter Fallmengen ist im Katalog nachvollziehbar. Der DER-Gegenadapter versucht das kürzere Bytearray allein nach gescheiterter kanonischer Auswertung des vollständigen SPKI. Der Diff enthält keine Inline-Suppression und keine handgeänderten Stempel. |
| Sensorbeschreibung und Slice-Grenzen | Geprüft, ohne weiteren Befund. Produktive Registrierung der reservierten Adapter, Auswirkungen auf Aktivierungen und Quellen- oder Zielläufe nach Schreibfehler sowie konkurrierende Übernahme haben den benannten Träger in der Kernwelle. Die allgemeinen Grenzen zu SPEC-357 Nr. 4 a) bis i) umfassen die produktive Wirkung nach einer Zielentfernung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfungsumfang kleiner als Zusage.

## Verdikt

**Merge-blockierend:** ja.

**Übergabe:** F-1 bis F-3 an die Implementer-Rolle. Der Review bezieht sich auf den festen Diff
`e3730640..c88441e9`. Die abschließende Verifikation und ihr Gate-Beleg werden getrennt geführt.
