# Review-Report: wave-004-zuordnung — Nachschau vom 2026-12-20

**Review-Art:** Plan-Review, gezielte Nachschau zu F-1 und F-2 des Erstberichts.

**Gegenstand:** Gesamtpatch auf `4d3005b55`, SHA-256 `7d8d6c8a7743092b4c6166f27b307403fbefb0f60ee8f533ca3e17f55d883f95`.
Prüfsumme und Anwendbarkeit mit `git apply --check` sind bestätigt.

**Skill:** `.harness/skills/reviewer.md` v12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

- Erstbericht [2026-12-20-wave-004-zuordnung-review.md](2026-12-20-wave-004-zuordnung-review.md), korrigierter Planpatch
  und zugehörige Übergabetabelle.
- [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler), SPEC-043, SPEC-047, SPEC-057 Anm.
  1/2, SPEC-173 sowie [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  Fitnessfunktion SEC-53 (k).
- Geprüfte Zuordnungen in den Slices 290, 512, 460, 510 und 561, im Wellenplan 004 und in der Roadmap bei W005, W007, M4
  und den zugehörigen Drift-Einträgen.

## Findings

| ID aus Erstbericht | Ausgang und Beleg |
|---|---|
| F-1 | Behoben. 290 unterscheidet im Bezugsfeld, in §2 und beim Abschluss die Basislieferung vom vollständigen Nachweis. Die Basisfälle tragen die geprüften SPEC-Tags. Der Bericht hält den LH-Teilbeleg fest. 512 verlangt für die Engine-Grenzen beider LH-Kriterien die deterministischen Vergleichsfälle, gesonderte Timeout-Belege je Komposition, LH-Tags und die erzeugte Matrix. Die Pflicht bleibt beim Runner, falls 512 geteilt wird. |
| F-2 | Behoben. Für Anlage und Verknüpfung im Lauf, Entknüpfen, Identitätslöschung und Vermerkanwendung verlangt 460 die rote Probe bei ausgelassener Vereinigung. Für jede beim produktiven `SourcePort.remove` beendete Verknüpfung verlangt 510 den Fall am Aufrufer und dessen rote Gegenprobe für `Link`. Diese Pflicht bleibt bei einer Zerlegung am Teil für die Quellenverwaltung. Die eigenen Gegenproben für `Protection` bleiben im selben Plan erkennbar. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Slice-Pläne 290 und 512 | Die wiederholten Bezüge in den Plänen stimmen mit der zeitlichen Zuordnung der Matrixbelege überein. |
| Slice-Pläne 460, 510 und 561 | Abgebender und übernehmende Träger stimmen für alle betrachteten Schreibwege und ihre Mutationsproben überein. |
| Wellenplan, Roadmap und Übergabetabelle | Die wiederholten Aussagen zur Beleggrenze bei M4 und zur Quellenentfernung stimmen mit den Lieferpunkten überein. |

## Summary

| Kategorie | Offene Findings |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** nein. Beide MEDIUM-Befunde sind im geprüften Patch behoben.

**Übergabe:** Zur unabhängigen Verifikation des Planpakets. Die Nachschau beurteilt die Planverträge. Die
Produktnachweise entstehen bei den jeweils benannten Slices.
