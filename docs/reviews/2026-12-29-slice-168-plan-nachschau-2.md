# Review-Report: slice-168 und slice-795 — 2026-12-29

**Review-Art:** Plan, gezielte Nachschau zu N-1 bis N-4.

**Gegenstand:** Patch zu beiden Plänen auf `main` bei `f2a06671f`, vor dem Aufbringen.
SHA-256 `8b7fd2067e1033638d187070e142ff80147d88e468c162087f6f61117066d8e2`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex · **Datum:** 2026-12-29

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

## Eingangs-Kontext

- [Erste Nachschau](2026-12-29-slice-168-plan-nachschau.md), slice-168 S1 bis S9, slice-795 L1 bis L6,
  Übergaben aus slice-279 und slice-739, Abgrenzung zu slice-740.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [ARC-061](../../spec/architecture.md#arc-061), AGENTS.md §§3 und 4.
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- SPEC-443 Nr. 4 und 5, SPEC-484 Nr. 1, SPEC-241 Nr. 3, SPEC-242
  (`PSEUDO-E2E-006`, `PSEUDO-E2E-009`), SPEC-299 Nr. 2 und SPEC-081.
  Gelesen wurden insbesondere die Stellen zur Wiederholung, zur Gleichheitsabfrage und zur `adapterId`.

## Findings

| ID | Ausgang | Nachweis am Patch |
|---|---|---|
| N-1 | geschlossen | S2 beginnt mit einer erfolgreichen Anforderung von O1. A wiederholt nach dem Löschen denselben Inhalt unter derselben Kennung. Mit Leserecht allein an O2 erwartet S2 ACCESS_DENIED, mit Leserecht für den Typ die ursprüngliche grantId. |
| N-2 | geschlossen | S1 und L1 unterscheiden Ausführung und Bericht. ContractGateTest bindet laut Plan je Port einen Katalog mit zusätzlichem Adapter core. Die Mutationen entfernen den zusätzlichen Adapter aus dem Bericht. S1 führt die bisherige Fixture separat, L1 nutzt den bestehenden Lauf mit RunFixture aus PseudonymizationRunPortTest. |
| N-3 | geschlossen | L2 vergleicht Gleichheitsabfrage und Rückführung vor, während und nach dem Lauf. Nach der ersten Gruppe erfasst die Abfrage auch das 501. Objekt. Der Fall unterscheidet so die Suche allein unter dem neuen Schlüssel. |
| N-4 | geschlossen | Beide Dateitabellen enthalten den Index und die Beschreibungen für make test, make contract-test und make e2e-embedded. |

Damit sind auch die Restpunkte zu F-4 und F-7 aus dem [Planreview](2026-12-25-slice-168-plan-review.md)
für die Planung abgedeckt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/open/` | Lieferpunkte und Tabellen beider Pläne gegen N-1 bis N-4 geprüft, ohne weiteren Befund |
| `spec/` | Ersterfolg, Wiederholung, Abfrage und Berichtskennung geprüft, ohne Befund |
| `blf/testing/blf-testing/` | Anschluss an Katalog, vorhandene Fixture und Teil-Vermerke geprüft, ohne Befund |
| `referenzanwendung/src/durchstich/` | Die Beispieldomäne führt die genannten Attribute mail, phone und pin. Geprüft, ohne Befund |
| `harness/` | Zuordnung von Ausführung und Bericht geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die Plankorrektur ist frei. Nach ihrer Übernahme kann slice-168 starten.
slice-795 wartet gemäß §4 auf den Abschluss von slice-168 und slice-740.

**Übergabe:** an die Koordination. `git apply --check` war auf dem genannten Stand erfolgreich.
Die Nachschau bewertet den Plan. Builds, Tests und Mutationen gehören zur Umsetzung.
