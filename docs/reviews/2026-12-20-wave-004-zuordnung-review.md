# Review-Report: wave-004-zuordnung — 2026-12-20

**Review-Art:** Plan-Review

**Gegenstand:** Zuordnung der Nachweise für W004, W005 und W007, zwölf Planungsdateien. Der übergebene Patch hat SHA-256
`a1ec40fa2b1f196bf6e4fb3b19308afe9002210b8bba15f3a1b85df1fe6a919b`. Zwischen der mitgelieferten Basis `1303cd821` und
dem geprüften Hauptzweig `4d3005b55` sind die Planungsdateien identisch. `git apply --check` auf dem Hauptzweig ist
erfolgreich.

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

- Operatorfreigabe zu den drei Übergaben, Planpatch und Übergabetabelle, Roadmap sowie die Pläne der Slices 073, 290,
  303, 460, 508, 510, 512 und 561 bis 563 sowie 567.
- [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary,
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte). SPEC-043, SPEC-047,
  SPEC-057, SPEC-083, SPEC-085 und SPEC-127. ARC-004 und
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) bis
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md).
- AGENTS.md, Harness-Einstieg und Konventionen, Reviewer-Rolle, `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
  §Trigger je Lifecycle-Übergang und `regelwerk/modul-10-review-harness.md` §Drei Review-Arten.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Matrixpflicht verlangt einen bestandenen Fall zum Wortlaut beider Kriterien einschließlich des identischen Ergebnisses in jeder Komposition. Bei Abschluss von 290 liegt allein der Basislauf vor. Damit blockiert die Pflicht die Wellenfolge oder ein Basistag gilt vor dem Lauf von 512 als Vollbeleg. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary, [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | slice-290 §2 · „der ihren Wortlaut prüft“ | nein, die Matrix findet Tags und prüft die fachliche Belegreichweite nicht | DoD-Zeile sagt zu, was der Plan als benannt statt gebaut führt |
| F-2 | MEDIUM | Die Mutationspflicht für jeden Schreibweg von Link schließt in 460 auch die Quellenentfernung aus 510 ein. Bei 510 verlangt der Text einen Einheitsfall zu Link, die ausdrücklich roten Gegenproben betreffen dort Protection. Die Abnahme von 460 hängt so auch vom fremden Schreibweg ab. | [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md), Fitnessfunktion SEC-53 (k) | slice-460 §2 · „Jeder Schreibweg aus 561“ und slice-510 §2 · „Ein Einheitsfall am Aufrufer belegt diesen Schreibweg.“ | nein, Zuordnung im Plan | Pflichtprobe beim abgebenden Träger verblieben |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| W004, Roadmap W005/W007 und M4 | Geprüft, ohne weiteren Befund. Die Folge 302 → 303 → 290 → 567 verlangt im Start von 290 die produktive Basiskomposition. |
| Slices 073 und 512 | Geprüft, ohne Befund. Fixture, beide Outbox-Zustände, Nachholen genau einmal, Rechteentzug und verspätete Ereignisse ohne Prozessstart sind dem verteilten Runner zugeordnet. SEC-05 trennt deterministische Parität und Timeout. |
| Slices 561, 563, 562 und die Durchstiche bei 508, 460, 510 | Geprüft, ohne weiteren Befund. Beide A3-Varianten, A1 und H-4 haben reale Aufrufstellen. 562 behält CNF-01 bis CNF-08 und CAU-E2E-22 bei den Kernständen. |
| Übergabetabelle | Die benannten Empfänger und der Patch stimmen in den übrigen geprüften Zusagen überein. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD-Zeile sagt zu, was der Plan als benannt statt gebaut führt · Pflichtprobe beim
abgebenden Träger verblieben

## Verdikt

**Merge-blockierend:** ja. Beide Befunde betreffen die Abnahmeverantwortung.

**Übergabe:** Zurück an die Planung. Die Nachschau prüft die beiden korrigierten Belegpflichten. Dieser Lauf beurteilt
die Planung. Produktverhalten und Gates waren kein Prüfgegenstand.
