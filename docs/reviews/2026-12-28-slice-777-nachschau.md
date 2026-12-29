# Review-Report: slice-777 Nachschau — 2026-12-28

**Review-Art:** Code, gezielte Nachschau zum [Erstbericht](2026-12-28-slice-777-review.md).
**Gegenstand:** `d7e0e7332`, M15 nach `SPEC-486` Nr. 1 b).
**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI Codex

## Findings

**F-1 geschlossen.** Der neue Fall in `RecalculationWorkerTest.kt` startet zwei echte Worker-Fäden.
Der erste wartet in der Neuberechnung, bis der zweite die Aktivierung erfolglos beendet hat. Der zweite bleibt
anschließend gebunden. Der erste meldet Restarbeit und kann die Aktivierung erst nach der gemeinsamen Wartefrist
erneut aufrufen. Die Probe prüft mindestens 1.600 ms zwischen den beiden Aktivierungen.

Das Protokoll des Implementers `/tmp/777-m15-red.log` zeigt bei getrennter Uhr je Faden auf beiden JDKs
genau den neuen Fall rot unter jeweils 564 Tests. Die Nachschau las Diff und Protokoll. Der Implementer meldet
`make gates` mit Exit 0.

## Negativbefunde

- `blf-engine` geprüft, ohne weiteren Befund. Die Freigabe des zweiten Fadens erfolgt beim Schließen per Unterbrechung.

## Summary

HIGH 0 · MEDIUM 0 · LOW 0 · INFO 0 offen. **Finding-Klassen:** Tragende Stelle ohne Fall (geschlossen).

## Verdikt

**Merge-blockierend:** nein. Übergabe an die unabhängige Verifikation.
