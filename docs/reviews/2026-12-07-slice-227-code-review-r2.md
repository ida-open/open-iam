# Review-Report: slice-227, Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 und F-2 des ersten Reviews.

**Gegenstand:** `slice-227`, Korrekturcommit `857e2a49`, Diff `09dab0df..857e2a49` im separaten, festen Arbeitsbaum.
Der Vorgänger des Slice auf `main` ist `8da1b07f`.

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

- [Erstes Code-Review, F-1 und F-2](2026-12-07-slice-227-code-review.md#findings) und §3 des Slice-Plans.
- [SPEC-513 Anm. 6 und SPEC-081](../../spec/specification.md), [AGENTS.md](../../AGENTS.md).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 und 7–8 und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2–3 und 5–6.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Entwertung und Ablagefehler | Behoben. Der Abschluss wertet den Plan vollständig aus und entwertet fällige Belege vor der Ablage der Diagnoseberichte. Bei einem Kopierfehler endet er mit Exit 2 ohne veröffentlichten Laufstatus. Die Probe prüft einen früh blockierten Berichtspfad bei Gradle-Exit 0 und 17, die Entwertung der späteren Stichprobe und alle Bytes des abweichenden Altbelegs. |
| F-2 · Unterbrochene Veröffentlichung und Wiederholung | Behoben. Die Vorbereitung liegt im ignorierten `build/stempel/` außerhalb der Stempelprüfung. Beim Ersetzen entzieht der Abschluss den bisherigen Stempel und legt den neuen erst nach beiden Berichtsdateien ab. Die Probe erzwingt einen Fehler beim zweiten Bericht und prüft Teilgruppe, erneute Ausführung und Stempelprüfung mit verbliebener Arbeitsdatei. |
| Spezifikation, Slice-Plan und Sensorbindung | Geprüft, ohne Befund. Der Werkzeugfehler endet ohne Laufstatus. Die neue Bindung der Ablagefehler und Wiederholung steht in der Sensorbeschreibung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 des ersten Reviews sind behoben.

**Übergabe:** Lokal an den Implementer per Nachschau-Report. Die Nachschau war statisch. Die Ausführung der
Gates und die DoD-Verifikation sind getrennte Nachweise.
