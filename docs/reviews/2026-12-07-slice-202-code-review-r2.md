# Review-Report: slice-202, Nachschau zum Rollenauftrag — 2026-12-07

**Review-Art:** Code. Nachschau zu F-6 und F-7.

**Gegenstand:** `slice-202`, Korrekturcommit `04a9c8b9`, Diff `fb7c6999..04a9c8b9`.
Basis des vollständigen Slice-Diffs ist `c36e276d` auf `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-202` §1 und §3, [AGENTS.md](../../AGENTS.md), Befunde des Code-Reviews zu `c344768b`.
- [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [SPEC-299, SPEC-308, SPEC-348 und SPEC-402](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 1–3.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-6 · Vollständiger Personenstand | Behoben. Der Rollenfall vergleicht beide vollständigen `ActorRecord`s. Für die zugeordneten Identitäten der Art `PERSON` ist die Person die jeweilige Identität. Die Rollenfreigabe setzt bei diesem Aufbau keine zusätzlichen Urhebermarkierungen. |
| F-6 · Getrennte Gegenproben | Geprüft. `MISSING_PERSON` entfernt die Person des Vorschlagenden. `WRONG_PERSON` ersetzt sie durch die Person des Freigebenden, während Aussteller, Principal und Identität gleich bleiben. Der Katalog ordnet beide Verletzungen ausschließlich `ROL-SC-15` zu. |
| F-7 · Metadatenfreigabe mit wirksamer Zuweisung | Behoben. Die Kontrolle benennt dieselbe zugewiesene Rolle bei unveränderter Berechtigung um und verlangt weiterhin genau den schon ausstehenden Auftrag. `METADATA_JOB` legt bei der unveränderten Berechtigung einen weiteren Auftrag an, wenn eine wirksame Zuweisung besteht. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-6 und F-7 sind behoben.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
Gate-Ausführung, Durchstiche und Verifikation sind getrennte Nachweise.
