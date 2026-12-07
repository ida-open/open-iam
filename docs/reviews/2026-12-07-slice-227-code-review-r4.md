# Review-Report: slice-227, Nachschau zum offenen Belegentzug — 2026-12-07

**Review-Art:** Code. Nachschau zu F-3.

**Gegenstand:** `slice-227`, Korrekturcommit `f6590f6f`, Diff `bba1f5e3..f6590f6f`.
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

- `slice-227` §3 und [Nachschau zur Veröffentlichung, F-3](2026-12-07-slice-227-code-review-r3.md#findings).
- [SPEC-513 Anm. 6 und SPEC-081](../../spec/specification.md), [AGENTS.md](../../AGENTS.md).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7–8 und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2–3.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-3 · Ablagefehler mit anschließendem Löschfehler | Behoben. Der Abschluss vermerkt die Kennung jeder betroffenen Gruppe vor ihrer ersten Änderung. Wenn ihr Entzug scheitert, behält das Skript die Vormerkung. Der nächste Plan versucht den Entzug vor jeder Auswahl erneut und bricht mit Exit 2 ab, wenn das Löschen weiter scheitert. |
| Abschlussstatus und Freigabe | Geprüft, ohne Befund. Der Abschluss verschiebt die Vormerkungen erst nach Ablage der Gruppen und des Laufstatus atomar aus dem aktiven Pfad. Ein offener Entzug sperrt den Vertragsbericht und die Stempelprüfung. |
| Proben und Sensorbindung | Geprüft, ohne Befund. Die Fälle beobachten die frühere Veröffentlichung vor dem Löschfehler, die fehlende Auswahl bei blockiertem Entzug und die erneute Ausführung nach seiner Auflösung. Der Berichtstest verlangt trotz vorliegendem PASS den Abbruch ohne Summenbericht. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-3 ist behoben.

**Übergabe:** Lokal an den Implementer per Nachschau-Report. Die Nachschau war statisch. Die Ausführung der
Gates und die DoD-Verifikation sind getrennte Nachweise.
