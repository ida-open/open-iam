# Review-Report: slice-545 — Nachschau des Positionsnachweises — 2026-12-20

**Review-Art:** Design-Review, gezielte Nachschau zu F-1 und F-2.

**Gegenstand:** R2 des gemeinsamen Entwurfs von [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) und
Spezifikation auf Basis `29eaae10888ca1d33a6f575e3cd09f7118b1020e`. Geprüfter SHA-256 des Patches
`c9db61d3f63d694ab4188c49a6b14307e4cbf6e2bc8874b35c9eb26c31567dc6`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- Erstbericht `2026-12-20-slice-545-positionsnachweis-spec-review.md`, F-1 und F-2, und die Änderungen vom dort
  geprüften Entwurf zu R2.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und AGENTS.md. Maßgeblich für F-1 sind
  SPEC-401 Nr. 3 b) und 4, SPEC-402 Nr. 7 e) und f), SPEC-441 Nr. 4 f) und SPEC-457. F-2 betrifft SPEC-401 Nr. 4 b) und
  g) sowie die Prüfform in [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md).

## Findings

| Erstbefund | Ausgang | Nachweis am korrigierten Entwurf |
|---|---|---|
| F-1 · HIGH · Geltungsbereich der Feldbelege | geschlossen | [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) Nr. 1 und SPEC-441 Nr. 4 f) (3) verlangen die genaue Deckung mit Feldbelegen beim endgültigen `apply` der Kandidatenwahl. Für das reguläre `execute` gilt die allgemeine Pflicht zur Positionsmenge. Der Fall „Activity mit zwei Parametern“ hat den beobachtbaren Ausgang, dass `execute` das Attribut P schreibt und die Version P in der Menge führt, auch wenn der Activity-Code keine Feldabhängigkeit meldet. Das wahrt die Erfassungsgrenze aus SPEC-402 Nr. 7 f). |
| F-2 · MEDIUM · Bestandsfassung mit nachgewiesener Berührung | geschlossen | SPEC-401 Nr. 4 g) und die Fitness Function nennen denselben unterscheidenden Fall. Trotz fehlender Positionsmenge und gleicher Pseudonymform belegt der gültige frühere Feldbeleg einer fremden Instanz die Berührung von P. Die Standwahl läuft und N führt die relevanten Fremdurheber von P. Ein pauschaler `PROVENANCE_MISSING`-Abschluss bei fehlender Menge verletzt dieses Orakel. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/` · Entscheidung und Fitness Function | Hinsichtlich F-1 und F-2 geprüft, ohne offenen Befund. |
| `spec/` · Geltungsbereich von Schreib- und Lesevertrag | Hinsichtlich F-1 und F-2 geprüft, ohne offenen Befund. |

## Summary

| Offene Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Beide Klassen des Erstberichts sind am korrigierten Entwurf nachgeprüft.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind geschlossen.

**Übergabe:** Der gemeinsam geprüfte Entwurf ist aus Sicht des Reviews zur Vorlage an den Operator bereit. Die Nachschau
prüfte die Verträge und ihre Prüfformen statisch. Ein Lauf der künftigen Implementierungsfälle steht aus.
