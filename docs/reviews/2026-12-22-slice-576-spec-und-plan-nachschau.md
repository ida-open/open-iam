# Review-Report: slice-576, Nachschau — 2026-12-22

**Review-Art:** Plan-Review mit Review des Spezifikations-Diffs; Nachschau allein zum Delta.

**Gegenstand:** Commit `43e8031b6` auf dem Zweig `plan-stempel-selbsttests`.

**Skill:** `.harness/skills/reviewer.md` Version 12 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [Review vom 2026-12-22](2026-12-22-slice-576-spec-und-plan-review.md), F-1 bis F-5
- Plan slice-576; `SPEC-513` Anm. 6 Nr. 3 und 10, `SPEC-294` Anm. 3
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `AGENTS.md` §3.6 bis §3.8, §4; `.d-check.yml`, `repo.mk`, `tools/repo/stempel.sh`
- Entwurf der Kernprobe und des Pins des Architects, gefahren in einer Wegwerfkopie

---

## Ausgang der Findings des ersten Reviews

| Finding | Ausgang |
|---|---|
| F-1 (MEDIUM) | geschlossen: Die Kernprobe hält Marke, Exit und Stempel; alle drei gezeigten Wege sind rot |
| F-2 (LOW) | geschlossen: Träger der Zeile 10 ist der Satz `fixtures-e2e-report-selbsttest` selbst, ohne neuen Eingang |
| F-3 (LOW) | geschlossen: `pinsync` hält beide Rezeptzeilen samt Folge; Rest siehe N-2 |
| F-4 (INFO) | geschlossen: Antwort 1 nennt [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) |
| F-5 (INFO) | geschlossen: Die Grenze in Nr. 10 nennt die neu gelesene Datei |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Der Plan sagt, je Zweig von `satz`, der den Exit wertet, gebe es einen Fall der Kernprobe. Der Zweig „Stichprobe mit Exit 2“ hat keinen: Endet er mit 0, bleibt die Kernprobe grün. Kein Loch: Zeile 5 der Matrix hält ihn, und deren Rot läuft über den gehaltenen Weg „Exit 1 nach geändertem Eingang“. | `SPEC-513` Anm. 6 Nr. 10 | Plan §3 · „je Zweig von `satz`, der den Exit des Skripts wertet, ein Fall“ | ja — Mutation unten | Aufzählung unvollständig |
| N-2 | INFO | Der Pin hält die Zeile, nicht ihr Target: Steht sie unter einem anderen Target von `repo.mk`, ist `pinsync` grün. | `SPEC-294` Anm. 3 | `spec/specification.md` · „`make docs-check` hält beide Zeilen gegen `repo.mk`“ | ja — Probe unten | Wächter-Rand |

### Beleg: Kernprobe gegen Mutationen von `satz`

Intakt: Exit 0 in 2,7 s. Je Mutation Exit 1 der Kernprobe:

- Übernahme: Vergleich entfernt; Eingangsliste ohne `tools/repo/stempel.sh`; Hash ohne Prüfsummen bei ausgeschalteter
  Selbstprobe; falsches Laufskript.
- Roter Ausgang: Exit 1 gilt als `PASS`; Exit verworfen; `FAIL` endet mit 0; Exit 2 gilt als `PASS`; `ERROR` endet
  mit 0; alter Stempel bleibt; Stempel nach jedem Lauf.
- Signal und fehlendes Laufskript: Exit 143 gilt als `PASS`; Exit 127 gilt als `PASS`; fehlendes Skript übersprungen.
- Stichprobe: übergangen; rot mit Exit 0.

Exit 0 der Kernprobe allein bei: Stichprobe mit Exit 2 des Skripts endet mit 0 (N-1).

### Beleg: Pin der Rezeptzeilen

Muster des Architects, `kopplung` durch `liste` ersetzt, gegen die Spezifikation des Commits:

| `repo.mk` | Ausgang von d-check |
|---|---|
| beide Zeilen wie in der Spezifikation | Exit 0 |
| Kernprobe fehlt; Abgleich fehlt; Folge vertauscht; auskommentiert; Präfix `-` | Exit 1, `pinsync-no-match` |
| `;` statt `&&` | Exit 1, `pinsync-mismatch` |
| Zeile doppelt | Exit 1, `pinsync-ambiguous` |
| Zeile unter fremdem Target | Exit 0 (N-2) |
| `repo.mk` von heute, Pins schon eingetragen | Exit 1, zwei `pinsync-no-match` |

`make docs-check` am Commit: Exit 0, vier Pins. Der Übergang ist eindeutig: Der Plan verlangt Pins und `repo.mk` im
selben Commit; ein getrennter Commit der Pins ist rot.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spezifikation, neue Sätze | geprüft, ohne Widerspruch: Suche nach `pinsync`, `SPEC-294`, `SPEC-513`, `kopplung`, `liste`; Decken-Regel und Historie eingehalten |
| Eingangslisten | geprüft, ohne Befund: Das Delta fügt keinen Eingang hinzu; die Fälle zu Zeile 10 lesen gestellte Bäume |
| Sensor-Beschreibung von `make docs-check` | geprüft, ohne Befund: Sie verweist auf `.d-check.yml` und `SPEC-294` und zählt keine Pins auf |
| DoD und Messung | geprüft, ohne Befund: weiter drei Liefer-Punkte; Zeile 11 und 12 mit Ausgang; Messverfahren passt zur gemeinsamen Rezeptzeile |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Aufzählung unvollständig · Wächter-Rand

## Verdikt

**Merge-blockierend:** nein. Der Plan ist baureif. Geprüft ist der Entwurf der Kernprobe; das Skript des Baus prüft das
Code-Review.

**Übergabe:** N-1 und N-2 gehen ohne erwartete Aktion an den Implementer, die Finding-Klassen in die Slice-Closure §7.
Der Report ersetzt keine Verifikation.
