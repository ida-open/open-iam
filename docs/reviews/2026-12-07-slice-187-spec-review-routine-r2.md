# Review-Report: slice-187, Nachschau G-11 — 2026-12-07

**Review-Art:** Spec. Nachschau zu F-1.

**Gegenstand:** `slice-187`, G-11, Diff `7078f267..75b7567c`, Stand `75b7567cc580a50e3771a117fdf39189db949715`.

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

- `slice-187` G-11, F-1 des Spec-Reviews zu `7078f267`, [AGENTS.md](../../AGENTS.md).
- [SPEC-300 Nr. 6, SPEC-352 Nr. 3 und SPEC-458](../../spec/specification.md).
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Abweisung bei fehlender Schlüsselkennung | Behoben. Eine fremde und eine unbekannte Schlüsselkennung ergeben beim Signieren denselben Ausnahmetyp, dieselbe neutrale Meldung und keinen Fehlercode. Die Meldung verrät weder die Existenz der Kennung außerhalb des Aufrufkontexts noch den fremden Geltungsraum. |
| F-1 · Vertragsfall | `AKP-CT-02` paart in jedem anderen Geltungsraum den Signaturaufruf mit der ausschließlich in A, B beziehungsweise der Installation vorhandenen Kennung und den Aufruf mit einer unbekannten Kennung. Der Fall verlangt die gleiche Abweisung und prüft, dass die fremde Kennung in `keys` fehlt. |
| Bestehende Festlegungen | Die Nachschau ergänzt den Pflichtfall zu G-11. Schlüsselbestandsumfang, `ISO-01` und Reihenfolge der Restore-Berichte bleiben in den Festlegungen zu G-8 und G-9 erhalten. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 ist behoben.

**Übergabe:** Lokal an den Architect. Die Nachschau war statisch und betrifft die Spezifikation zu G-11.
