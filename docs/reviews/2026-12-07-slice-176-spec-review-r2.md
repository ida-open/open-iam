# Review-Report: slice-176, Nachschau — 2026-12-07

**Review-Art:** Spec. Nachschau zu F-1 und F-2.

**Gegenstand:** `slice-176`, Diff `2b465f42..d4df5e9a`, Stand `d4df5e9a6d27d1c728be0259e44e175465af8d74`.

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

- `slice-176` G-166-1 und G-166-2, F-1 und F-2 des Reviews zu `2b465f42`, [AGENTS.md](../../AGENTS.md).
- [SPEC-239, SPEC-411 und SPEC-484](../../spec/specification.md).
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Berechtigungsprüfung | Behoben. Die Fristprüfung bei `read`, `decide` und `execute` setzt die jeweilige Berechtigung und bei `execute` zusätzlich die Prüfung des Anfordernden voraus. Die besondere Identitätsbedingung der Freigabe steht nach `SPEC-239` Nr. 3 c) weiterhin nach Zustand und Frist. |
| F-2 · Terminaler Fristablauf | Behoben. Bei `now = expiresAt` ist die Frist verstrichen. Ein festgestellter Ablauf bleibt auch bei späterem Uhrstand vor der Grenze `EXPIRED`. Die Umsetzung kann die Art der Speicherung wählen. |
| Audit und Archiv | Der Ablauf fügt der geschlossenen Audit-Phasenmenge keine eigene Phase hinzu. Die Archivschlüssel behalten auf und zwischen Seiten die vorzeichenlose UTF-8-Ordnung ohne Normalisierung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind behoben.

**Übergabe:** Lokal an den Architect. Die Nachschau war statisch.
