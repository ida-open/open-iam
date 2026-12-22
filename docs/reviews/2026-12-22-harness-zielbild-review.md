# Review-Report: harness-zielbild (`5f0989009`) — 2026-12-22

**Review-Art:** Design-Review einer Regeländerung am Harness, gegen Source Precedence, Rollendateien und Skill.

**Gegenstand:** Commit `5f0989009` (Elternteil `318edcf80`): `.claude/agents/architect.md`,
`.claude/commands/implement-slice.md`. Der Operator hat den Inhalt am 2026-12-22 freigegeben; geprüft sind Form und
Widerspruchsfreiheit.

**Skill:** `.harness/skills/reviewer.md` Version 12 @ `811e86654` ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: Kennung, nicht Adresse;
> eine Baseline-Stelle als Tag + Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den geprüften Gegenstand
> zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- `AGENTS.md` §2, §3, §6; `harness/README.md` §Source precedence; `harness/conventions.md`
- `.claude/agents/` (architect, implementer, reviewer, verifier, planner); `.harness/skills/reviewer.md`
- `v7.0.0` · `regelwerk/modul-03-spec.md`
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
  (Kennung des Commits); Anlass: slice-315

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Text verlangt bei schweigender Spezifikation die Herleitung aus dem Lastenheft und sagt nicht, was gilt, wenn auch das Lastenheft den Fall nicht entscheidet. Der Folgeabsatz führt nur Fragen zum Operator, die das Lastenheft ändern, `implement-slice` nur mehrdeutigen Wortlaut. Versagen: Der Architect gibt eine eigene Wahl als Herleitung aus, und der Operator erfährt nichts von ihr. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation („Präzisieren, nie erweitern“) | `.claude/agents/architect.md` · „leitest du die Festlegung aus dem Lastenheft her“ | nein — Lesen | Regel ohne Ausgang für den Restfall |
| F-2 | MEDIUM | Als Durchsetzung steht „Spec-Review“. Der Skill versteht darunter die Prüfung bestehender Dokumente, die nur auf Verlangen eines Review-Slice läuft, und keine seiner Prüfungen fragt nach der Herleitung einer neuen Festlegung. Versagen: Eine nach dem Code geschriebene Festlegung stimmt mit dem Code überein und geht ohne Befund durch, wie im Anlass. | `AGENTS.md` §3 (Form „Durchsetzung“); [MR-005](../../harness/conventions/MR-005-spec-review.md) | `.claude/agents/architect.md` · „seit slice-315 — Durchsetzung: Spec-Review“; `.harness/skills/reviewer.md` · „es läuft nicht von selbst“ | nein — Lesen | Genannte Durchsetzung prüft die Regel nicht |
| F-3 | LOW | Der Absatz zum Zusatzaufwand nimmt die Wahl des Zielbilds aus, zählt an seinem Ende aber abschließend auf, was hart bleibt („die zwei Stellen oben“), und erlaubt sonst die Abkürzung. Das Zielbild fehlt in dieser Aufzählung. | Maintainability | `.claude/agents/architect.md` · „Hart bleiben die zwei“ | nein — Lesen | Aufzählung nach neuer Ausnahme nicht nachgezogen |
| F-4 | INFO | Die Rangfolge der drei Straten steht nun auch in der Rollendatei, wortgleich im Sinn mit `AGENTS.md` §2 und ohne Verweis dorthin. Ein Widerspruch besteht nicht. | `AGENTS.md` §1 („sie dupliziert deren Inhalt nicht“) | `.claude/agents/architect.md` · „bei Widerspruch gilt diese Reihenfolge“ | nein | Wiederholung ohne Rang-Zeiger |
| F-5 | INFO | Die Form der Meldung bindet nur den Implementer-Lauf. Spec-Fragen aus Review, Verifikation oder Koordination bindet sie nicht; dort greift allein der Satz des Architects, Übergaben seien kein Zielbild. | Maintainability | `.claude/commands/implement-slice.md` · „Die Meldung beschreibt den Fall“ | nein | Regel bindet nur einen Absender |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Rangfolge gegen `AGENTS.md` §2, `harness/README.md`, `v7.0.0` · `regelwerk/modul-03-spec.md` | geprüft, ohne Widerspruch |
| Absatz „Du legst die Spezifikation als Zielbild fest“ | geprüft, ergänzt sich; kein Gegensatz |
| `.claude/agents/`: implementer, reviewer, verifier, planner | geprüft, keine gegenteilige Aussage |
| `.claude/commands/`: `plan-welle`, `close-welle` (nur Fundstellen zu Spec, Lastenheft, Architect) | geprüft, ohne Befund |
| Herkunfts-Anker und Auflösungs-Trigger beider Regeln | geprüft, Form eingehalten |
| Zeilenlänge der neuen Zeilen, Commit-Kennung | geprüft, ohne Befund |

Nicht gelaufen: `make gates` und `make docs-check` (Auftrag ohne schwere Läufe).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Regel ohne Ausgang für den Restfall · Genannte Durchsetzung prüft die Regel nicht ·
Aufzählung nach neuer Ausnahme nicht nachgezogen · Wiederholung ohne Rang-Zeiger · Regel bindet nur einen Absender

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2. F-3 bis F-5 blockieren nicht.

**Übergabe:** Findings gehen an den Verfasser der Regeländerung, die Klassen in die Closure von slice-315. Der Report
ist ein Lauf-Beleg und ersetzt keine Verifikation.
