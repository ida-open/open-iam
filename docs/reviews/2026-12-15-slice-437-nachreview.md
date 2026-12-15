# Review-Report: slice-437 — Nachschau — 2026-12-15

**Review-Art:** Unabhängige Nachschau der Korrekturen gegen Slice-Plan, Spezifikation, ADRs und Hard Rules.

**Gegenstand:** `slice-437` · Erstbericht `d1902f1f4b993d174c6c2a4a95566b81f52bbfb8`.
Erstprüfstand `e4bd1286def3d5fb7af1601bc83bf35d21919ce8`, geprüfter Kopf `757ec790acaf5d676de4d1d5ecb469439ecd03a2`.
Die gemeinsame Basis `587dd63f0f246fddd955cfcb645ac74f602d772e` enthält die unabhängige Planänderung zu `slice-459`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-15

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

- `slice-437` §1 (d) und §3, Welle 011 §5 zu tragenden Stellen und Tags. Frühere Reviewbefunde aus `slice-334`,
  `slice-337`, `slice-416` und `slice-438`. Der Endpunkthook aus `slice-416` trägt eine eigene Grenze.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), `ARC-008` und `ARC-085`.
- `SPEC-125` d), `SPEC-240` Nr. 1, `SPEC-341` Nr. 1 c), `SPEC-366` Nr. 1 a), `SPEC-382` Nr. 2,
  `SPEC-383` Nr. 3, `SPEC-386` Nr. 6, `SPEC-388` Nr. 1 a), `SPEC-440` Nr. 2 e) und Nr. 5,
  `SPEC-542` Anm. 10 Nr. 7 und `SPEC-545` Anm. 12.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3 bis §6. Die Nachschau liest Einzelpatches, JUnit-Berichte beider JDKs und die emittierte Fallliste.

---

## Findings

Die Spalten folgen dem Output-Schema des Reviewer-Skills nach `v7.0.0` · `regelwerk/modul-10-review-harness.md`
§Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Auf `5fa6e2489` blieb der Fall für das bestehende Ziel `p` bei fehlender oder zu später Teilnehmersperre, vertauschtem Zähler und Mandantensatz oder unpassendem Zählermodus grün. Auch der konkrete Relationssatz konnte am Guard noch ungelesen sein. Auf `59b229b6b` ist die Teilfolge im selben Fall belegt. | `SPEC-341` Nr. 1 c), `SPEC-386` Nr. 6, `SPEC-440` Nr. 5 a), d), h) und i), `slice-437` §3 | `ObjectMutationCommandRightsTest.kt` · `val counter = phases.indexOfFirst { it.startsWith("Rechtezähler ") }` auf `5fa6e2489` · `assertExistingRelationGuardOrder(phases, guarded.firstOrNull(), linked)` auf `59b229b6b` | ja, isolierte `make test`-Gegenproben auf JDK 21 und 25 | Tragende Stelle ohne Fall |

Die Klasse aus F-2 wurde über die ursprüngliche und die verbleibende Teilfolge abgeglichen. Der getrennte Replay-Fall
behält seinen eigenen Ausgang für eine wiederholte Befehlskennung. Die Probe mit `p` beginnt einen neuen Befehl für
eine bestehende Relation. Sie bindet jede Teilfolge an ihren beobachteten Vertrag. Die relative Position von
Teilnehmersperre und Rechteöffnung bleibt offen.

## Nachschau der Befunde

| Befund | Ausgang | Beobachtung |
|---|---|---|
| F-1 | geschlossen | Der Fall vergleicht Typ, Attribut, Token und Aufrufhäufigkeit je gespeicherter Version bei `release`. Die Fallliste weist dafür `SPEC-240` Nr. 1 mit dem Freigabeaufruf aus. Das Boundary-Kriterium zum Konflikt zweier Clients ist dem Fall entzogen. |
| F-2 | geschlossen | `ADVANCE` entspricht der gewählten rechterelevanten Relationsart. Zähler, Mandantensatz und Teilnehmersperre folgen der Sperrreihenfolge. Teilnehmersperre und Rechteöffnung stehen vor dem ersten Lesen. Der erste `MutationGuard` sieht den konkreten Relationssatz sowie Ziel-Lesefrage und Relationsanlage in dieser Reihenfolge. Ergebnis-ID und -Version, unveränderter Fachstand und ausbleibende Vorteilsprüfung bleiben eigene Orakel. |
| N-1 | geschlossen | Die sechs roten Zusatzproben unterscheiden fehlenden, zu späten und zu frühen Participant, falschen Modus, zu späten Zähler und den beim Guard ungelesenen Relationssatz. Das leere Mitschreibdelta bleibt zulässig. |

## Laufbelege und geprüfte Commits

Die fachliche Erstkorrektur `78ed3e58824075fe002393b45eeec31aa32318aa` trägt die erste Probenserie. Auf dem
zugehörigen Stempelstand `784488e07d5e766c6ae55c1944f7f604b5161cfc` sind sieben einzeln geänderte Beobachtungen
auf beiden JDKs mit Exit 2 belegt. Sie betreffen die Rechteöffnung, den Guard und die zwei Berechtigungsfragen.
Ein leeres Delta auf dem Engine-Pfad führt auf beiden JDKs zu Exit 0.

Der Vollgate-Zwischenlauf auf `5fa6e24892f32f30029d42edf0d9387ef85f2dfd` endete mit Exit 2 bei
`MAX_LINES_PER_CLASS`. Auf `59b229b6bb39bb9e148b0dcdcce465d4d9b9ebe4` liegen die Assertions in dateilokalen
Hilfen. `make solid-check` meldet dort 0 FAIL. Die spätere Änderung des Stands bis zum geprüften Kopf betrifft
Stempel, Matrix und Plan. `make -j2 gates` endete auf dem geprüften Kopf `757ec790acaf5d676de4d1d5ecb469439ecd03a2`
mit Exit 0. Der Gate-Inhaltshash lautet `47bb07fe65b0506104a2ca2ab7156ec3e0bc38bc7e3bbbdb1cdefcbb1a6c369a`.

Die Zusatzserie stützt sich auf `95dc77e446e462c78142dd3a8cf5e17a2b37cc66`. Jede der sechs roten Varianten
lief auf JDK 21 und 25 mit Exit 2 an der genannten Assertion des Falls. Die Variante mit leerem Delta auf dem
Engine-Pfad lief mit Exit 0. Die roten Eingriffe verändern jeweils die erfasste Beobachtung im Testaufbau. Patches,
`resultate.tsv` und JUnit-XML der beiden Serien liegen in der dauerhaften Nacharbeitsablage von `slice-437`.
Die emittierte Fallliste führt die geprüften Teilstellen unter `SPEC-341`, `SPEC-386`, `SPEC-388` und `SPEC-440`.
`make stempel-check spec-abdeckung` endete im abschließenden Lauf mit Exit 0. Die übernommene Matrix meldet keine
Formbefunde, die Integrations- und Generatorstempel sind gültig.

Geprüfter Korrekturdiff über die Commits `13fd4754d62de8891f947e97b59bd7947bca753e`,
`78ed3e58824075fe002393b45eeec31aa32318aa`, `249414ae746f2bbbd26ca80a852dde25be528845`,
`f2c5f75b359a4db66bf63d303acc3bce57889ec3`, `5fa6e24892f32f30029d42edf0d9387ef85f2dfd`,
`dbc153fbf9cdc7fd3cc98ecb2d6d81ecce649967`, `164840503725a5596347a4fc55ca523e75eb77f8`,
`59b229b6bb39bb9e148b0dcdcce465d4d9b9ebe4`, `95dc77e446e462c78142dd3a8cf5e17a2b37cc66`,
`06f1fe1b0db835840e105e4a229e02a73b9fa7c4` und `757ec790acaf5d676de4d1d5ecb469439ecd03a2`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/test/` | Freigabehäufigkeit, Teilfolge, Policyfragen, Guard-Snapshot und Fachstand gegen die betroffenen Vertragsstellen geprüft. Kein offener Befund. |
| `docs/plan/planning/`, `docs/developer/` | Planbelege, Scope und ausgegebene Fallzuordnung geprüft. Kein offener Befund. |
| `stempel/`, Hauptquellen und Build | Die erzeugten Teststempel folgen den geänderten Eingängen. Hauptquellen, Build-Kanten und Schwellen bleiben unverändert. Kein Pfad des Slice-Diffs ist ein E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |

## Summary

| Kategorie | Anzahl neuer Befunde | Davon offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (geschlossen).

## Verdikt

**Merge-blockierend:** nein. F-1, F-2 und N-1 sind geschlossen.

**Übergabe:** Der geprüfte Kopf geht zur unabhängigen Verifikation. Die Closure erhält die Befundklasse für §7.
