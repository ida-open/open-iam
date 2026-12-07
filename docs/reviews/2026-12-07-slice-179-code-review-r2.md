# Review-Report: slice-179, Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1.

**Gegenstand:** `slice-179`, Diff `ff5c988f..d7d4295d`, geprüft an `d7d4295d4da00d0c87d5b5e04218bd4b06e2d0a7`.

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

- `slice-179` §3, F-1 des Code-Reviews zu `ff5c988f`, [AGENTS.md](../../AGENTS.md).
- [SPEC-352 Nr. 1 und 7 g), SPEC-486 Nr. 1 und 4](../../spec/specification.md).
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Leeres Mandantenregister | Behoben. Die Factory liefert je Fall einen frischen Aufbau. `BGW-SC-01` ruft die Installationsarbeit ohne Fälliges und `BGW-SC-02` mit exakt einer Gruppe sowie einer Gruppe mit Rest vor dem ersten `tenant`-Aufruf auf. Beide Fälle prüfen den Installationsbestand. |
| F-1 · Gegenprobe | `WORK_ISSUER_REQUIRES_TENANT` verweigert die eigene Sammelarbeit im erlaubten Scope bei leerem Mandantenregister. Der Ausführungspfad führt in `BGW-SC-01` und `BGW-SC-02` zu `FAIL`. `EntryViolationTest` prüft genau diese Ergebnismenge und verlangt eine leere `ERROR`-Menge. |
| Scope, Fixture und Dokumentation | `BGW-SC-05` prüft die beiden falschen Mandanten-Scopes weiterhin bei vorhandenem Mandanten und fälliger Installationszeile. Fixture-Signaturen bleiben erhalten. Die Anleitung benennt den frischen Aufbau für die Installationsfälle. Die finalen Zeilenumbrüche halten die Markdown-Zeilengrenze. |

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

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
Gate-Ausführung und Verifikation sind getrennte Nachweise.
