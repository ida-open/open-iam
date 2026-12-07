# Review-Report: slice-187, G-10 Nachschau — 2026-12-07

**Review-Art:** Spec. Nachschau zu F-1.

**Gegenstand:** `slice-187`, G-10, Diff `57bdc9bd..318755f4`, Stand `318755f4dcba71a13e6e4184fa9055b42f908a71`.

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

- `slice-187` G-10, F-1 des Reviews zu `57bdc9bd`, [AGENTS.md](../../AGENTS.md).
- [SPEC-300, SPEC-382, SPEC-428, SPEC-441 und SPEC-481](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Zeitpunkt des Datenzugriffs | Behoben. `SPEC-481` Nr. 3 lässt `AuditChainStore.records` erst nach erfolgreicher Prüfung von Initialisierung, Mandantenkontext, Mandantenzustand, Identität und `audit.read` zu. Die Reihenfolge ergibt sich aus `SPEC-428` Nr. 2 a), `SPEC-300` Nr. 3 und `SPEC-382` Nr. 2. |
| `PERS-CT-16` · Äquivalenz der Ablehnung | Die unbekannte, entfernte und allein in der fremden Kette enthaltene Kennung führen zu `AuditCursorNotFound` ohne Fehlercode. Der Pflichtfall verlangt für alle drei Ursachen dieselbe neutrale Meldung. |
| Übergang zum Driving Port | Die Cursor-Abweisung bildet ausschließlich `AuditCursorNotFound` aus `records` auf `SCHEMA_VALIDATION_FAILED` ab. `ScopeViolation`, Speicherfehler sowie die Fälle für Archiv und Kettenende behalten ihre bisherigen Regeln. |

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

**Übergabe:** Lokal an den Architect. Die statische Nachschau deckt G-10 ab.
Die übrigen Entscheidungen und die Implementierung von `slice-187` haben eigene Nachweise.
