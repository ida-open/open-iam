# Review-Report: slice-563 — Nachschau vom 2026-12-29

**Review-Art:** Code, gezielte Nachschau zu F-1 und F-2

**Gegenstand:** slice-563 auf Basis von `main` `263fa5dc8`. Geprüft wurde die Änderung „Ausnahmen beim
Schutzende erläutern und E2E-Fälle zuordnen“ nach dem [Erstbericht](2026-12-29-slice-563.md).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-29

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

- Plan slice-563 §§1 bis 3 und `AGENTS.md` §§3 bis 6.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), m) und Boundary (Hintergrundverarbeitung),
  [ARC-004](../../spec/architecture.md#arc-004),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  Nr. 1 b) und 2 b) sowie
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 3 und 5.
- Abgleich in `spec/specification.md` über „Schutzlage“, `onlyBy`, `ACTIVATION`, „Angebotslage“ und
  „Verknüpfungslage“ mit SPEC-365 Nr. 4 g), SPEC-402 Nr. 7 und 9, SPEC-423 Nr. 4 b), SPEC-440 Nr. 5 d)
  und SEC-53 (l) und (m).

## Findings

| ID | Kategorie im Erstbericht | Ausgang | Beleg |
|---|---|---|---|
| F-1 | MEDIUM | geschlossen | [Befehle eines Prozesses](../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) knüpft das Verbot an Auslösung und eigenen Vorteil. Die Anleitung erläutert die Ausnahme bei Aktivierung und den zusätzlichen Beitrag ohne Ausnahme. Der Verweis auf die [Ausnahmen](../user/autorisierung-einrichten.md#ändern-ohne-an-eigenen-vorteilen-zu-scheitern) erfasst auch die Freigabe einer Zieländerung. |
| F-2 | HIGH | geschlossen | Die Fallliste führt für jeden der sechs neuen Fälle genau einen Anforderungstag neben dem jeweiligen SPEC-Tag. Die zwei Fälle in `GuardStandPostgresTest` belegen den Vorteil mit Gegenprobe und die Urheber bei Anlage. Die vier Fälle in `RelationStandPostgresTest` belegen die Gegenprobe am Ziel, beide Sperrfolgen an der Quelle und die unbekannten Urheber nach dem Restore. |

Keine neuen Findings. Die KDoc-Texte bezeichnen die beobachteten Teilzusagen. Insbesondere beanspruchen sie
keine vollständige Prüfung der Szenarien SEC-53 (l) und (m).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/user` | geprüft, ohne Befund. Die Ausnahmen stimmen mit der Unterscheidung zwischen Urheber und Auslöser überein. |
| `docs/plan/planning` | geprüft, ohne Befund. Der Plan grenzt die Doku-Aussage und die geprüften Teile ab. |
| `referenzanwendung/src/durchstich` | geprüft, ohne Befund. Der Vergleich beider Kotlin-Dateien ohne KDoc ergibt identischen Inhalt. |
| `docs/developer` | geprüft, ohne Befund. Fünf zusätzliche Zuordnungen ohne Kriterium und eine mit Boundary entsprechen den Einträgen in `build/spec-abdeckung/faelle.tsv`. |
| `stempel` | geprüft, ohne Befund. Das Laufprotokoll weist die beiden Testeinheiten der Referenzanwendung auf JDK 21 und 25 als gelaufen mit PASS aus. |

Statische Nachschau mit `git diff --check` und dem Protokoll `563reviewfix2.log` des Implementers.
Der protokollierte Lauf von `make spec-abdeckung` meldet keine Formbefunde. Kein eigener Build oder Testlauf.

## Summary

| Kategorie | Neue Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** nein. Beide Befunde des Erstberichts sind geschlossen.

**Übergabe:** Der korrigierte Stand kann zur unabhängigen Verifikation gehen.
