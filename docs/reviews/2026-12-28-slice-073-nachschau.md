# Review-Report: slice-073 — 2026-12-28

**Review-Art:** Code, Nachschau F-1
**Gegenstand:** slice-073, Korrektur der Modellabweisung im Katalog und zugehörige PostgreSQL-Probe.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** Codex · **Datum:** 2026-12-28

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

- slice-073 §3 Z-5, [Erstbericht](2026-12-28-slice-073.md), `SPEC-041` h) und `SPEC-384` Nr. 6 c).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md).
- Suche nach `requireActive`, `ruleApproval`, `RECEIVED` und `ACTIVATED` im Korrekturdiff. Statische Nachschau.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Geschlossen. Der Katalog nimmt bei gesperrter Identität die Abweisung mit dem Übergang des konkreten Modells. Die Probe vergleicht Übergang, Version und Digest jeweils mit dem übergebenen oder aktivierten Stand und verlangt genau ein Ereignis. | `SPEC-041` h), `SPEC-384` Nr. 6 c) | `RulePackageCatalog.kt` · `if (model) rejection.requireActive()` und `if (model) unknown.requireActive()` | ja, `make e2e-embedded` | Abweisung verliert Modellbezug |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-catalog` | Geprüft, ohne weiteren Befund zu inaktiver Identität und den beiden Übergängen. |
| `referenzanwendung/src/durchstich` | Geprüft, ohne weiteren Befund zur Abweisung in Z-5 und Prüfung des Audits. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abweisung verliert Modellbezug, geschlossen.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier nach Nachweis der korrigierten Probe durch den Implementer.
