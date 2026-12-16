# Review-Report: Slice 472 — 2026-12-16

**Review-Art:** Code gegen Slice-Plan und Konventionen.

**Gegenstand:** `slice-472`, Anspruch `bb0563d7a`, geprüfter Technikstand
`f6975797653a352e49e5696d78337890e2445a44`. Die Nachschau umfasst den Quellstand `6cdb95875`,
Matrix und Unit-Stempel aus `116ac989e` sowie den korrigierten Doku-Stand.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- Slice 472 §1 bis §3, Welle 011 §4 und §5, Roadmap-Driftlog und tatsächlicher Arbeitsbaumdiff.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- `SPEC-007`, `SPEC-043`, `SPEC-164`, `SPEC-166`, `SPEC-174`, `SPEC-213`, `SPEC-542` und `SPEC-545`.
  [Spezifikation](../../spec/specification.md)
- `ARC-003`, `ARC-039` und `ARC-101`. [Architektur](../../spec/architecture.md)
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 bis §3.9, §4 und §6 sowie die Reviews zu
  [Slice 469](2026-12-16-slice-469-abschluss-review.md) und [Slice 471](2026-12-16-slice-471-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die frühe Planformulierung legte eine Rücknahme des Audits nahe. Der Auditaufruf liegt hinter `finish` und wird beim abgewiesenen Abschluss übersprungen. | `AGENTS.md` §3.7 | Vorabplan · „Audit … wieder im Ausgangszustand“ | ja · Code und Fallablauf | Aussage über den Messumfang hinaus |
| F-2 | MEDIUM | Der Sensorvertrag für `make test` überschritt auf dem ersten Quellstand die konfigurierte Höchstlänge von 200 Zeichen. | `.d-check.yml` §`structure` | `harness/README.md` · `Neuberechnungs-Lease und Wiederholung` | ja · `make docs-check-host` | Sensor-Vertragszelle überschreitet die Strukturgrenze |
| F-3 | LOW | Die Dateitabelle ordnete den ablehnenden Testport zusätzlich der Fixture zu. Er steht in `RecalculationTest`. | `AGENTS.md` §3.7 | Slice 472 §3 · „Testport für gezielt abgewiesenen Lease-CAS“ | ja · Git-Diff | Plan nennt abweichenden Prüfträger |
| F-4 | LOW | Das Driftlog bezeichnete die Engine-Fälle als bestehend. Der Diff ergänzt zwei Runner-Fälle. | `AGENTS.md` §3.7 | Roadmap-Driftlog · „Bestehende Engine-Fälle“ | ja · Git-Diff | Zustandsaussage weicht vom Bestand ab |

| Finding | Ausgang der Nachschau |
|---|---|
| F-1 | Geschlossen im veröffentlichten Plan. Er unterscheidet Rücknahme von unverändertem Auditbestand. |
| F-2 | Geschlossen auf `f69757976`. Die Vertragszelle führt Bytebudget und Lease/Backoff unter der Strukturgrenze. |
| F-3 | Geschlossen auf `f69757976`. Die Fixture-Zeile beschreibt allein die Runner-Bindung. |
| F-4 | Geschlossen auf `f69757976`. Das Driftlog führt die Nachweise unter den Engine-Unit-Fällen. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/test/` | Geprüft, ohne offenen Befund. Bytegrenze, 300-s-Lease, Backoff-Termine und das Ende beim achten Versuch haben unabhängige Sollwerte. |
| CAS und Arbeitseinheit | Geprüft, ohne offenen Befund. Der Testport protokolliert die erwartete Lease-Version. Objektversion und Outbox sind vor der Rücknahme am Port beobachtbar. |
| `harness/README.md` und `harness/sensors/test.md` | Geprüft, ohne offenen Befund. Sensorzeile und Beschreibung nennen die beobachteten Grenzen desselben Testquellsatzes. |
| Slice-Plan, Wellenplan und Roadmap | Geprüft, ohne offenen Befund. Die Satzmatrix begrenzt die Aussage auf Defaultbudget und das beobachtete Transaktionsmodell. |
| Generierte Matrix und Unit-Stempel | Geprüft, ohne offenen Befund. Abgänge aus dem Matrixrest sind `SPEC-174` und `SPEC-213`. Für die geänderten Engine-Einheiten liegen beobachtete Läufe vor. |
| Produktionsquellen, Build und E2E-Auslöser | Geprüft, ohne offenen Befund. Der Diff enthält Engine-Testquellen, Markdown und erzeugte Unit-Stempel. Die Auslöser aus `SPEC-542` Anm. 10 Nr. 7 sind unberührt. |

### Beobachtete Laufbelege

`make coverage-check spec-abdeckung` lief auf `6cdb95875` bis 15:22:58 MEZ mit Exit 0.
Je JDK 21 und 25 bestehen im JUnit-Bericht 30 Fälle in `RecalculationTest` und fünf in
`RelationEvaluationBudgetTest`, jeweils ohne Auslassung oder Fehler. Auf `f69757976` sind diese Kotlin-Blobs
unverändert. `technik-faelle.tsv` führt vier Unit-Fälle mit `SPEC-213` und einen mit `SPEC-174`.
Die Matrix meldet 2.359 gekennzeichnete Fälle, 498 Positionen ohne Nachweis und 0 Formbefunde.
Die Coverage-Messung für `blf-engine` meldet 3.028/3.191 Zeilen (94,8 %) und 90 % Untergrenze.
Vollgate, Stempelabgleich des Lieferstands und Gegenproben gehören zum unabhängigen Verifier-Beleg.

## Summary

| Kategorie | Anzahl | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 2 | 0 |
| LOW | 2 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Aussage über den Messumfang hinaus · Sensor-Vertragszelle überschreitet die
Strukturgrenze · Plan nennt abweichenden Prüfträger · Zustandsaussage weicht vom Bestand ab.

## Verdikt

**Merge-blockierend:** nein. Die Nachschau hat alle vier Punkte am beanspruchten Technikstand geschlossen.
`SPEC-007` mit seinem Erschöpfungscode, physischer PostgreSQL-CAS, vorgelagerte Byteermittlung und die
Auswertungsfrist haben eigene Nachweise beziehungsweise offene Zuordnungen.

**Übergabe:** Der Verifier belegt DoD und Technikgate. Der Planner hält die Nachschauergebnisse und die fällige
Registersichtung in §7 fest.
