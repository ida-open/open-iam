# Review-Report: slice-323 — 2026-12-11 (Nachschau zum Code-Review)

**Review-Art:** Code (gezielte Nachschau der Findings F-1 bis F-4 und F-6 aus `2026-12-11-slice-323-code.md`)

**Gegenstand:** slice-323 · `git diff f5692c1e3..5bbd34224` — `2685e5d44` (Befunde), `cdeed8b3e` (Merge von `main`),
`5bbd34224` (Stempel); Zweig `slice-323`

**Skill:** `.harness/skills/reviewer.md` @ Version 11 ·
**Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Code-Review `2026-12-11-slice-323-code.md`, Findings F-1 bis F-4 und F-6.
- slice-323 §1, §2, §3, §6 im Stand `5bbd34224`.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ und b) 1.;
  `SPEC-401` Nr. 3 b); `SPEC-309` Nr. 3 h); `SPEC-386` Nr. 8 b) und Nr. 9 a); `SPEC-402` Nr. 9 i).
- AGENTS.md §3.7, §3.8, §4.
- Diff des Merges `cdeed8b3e` gegen seinen ersten Elternteil `2685e5d44`.
- Keine Mutationen, kein Durchstich (Auftrag).

---

## Ausgang je Finding

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 (MEDIUM) | teilweise geschlossen, Rest offen als N-1 | DoD-Punkte 1 und 2, §1 Ziel und „Ausdrücklich NICHT“, „Benannt statt gebaut“ und „Gegen die Kriterien im Bezug“ sagen jetzt übereinstimmend die Zuweisung zu und führen den Prozess, „der eine Beziehung anlegt“, als Abweichung; DoD und §1 widersprechen einander nicht mehr. Offen bleibt der zweite Teil von F-1: Einen Träger gibt es weiterhin nicht. |
| F-2 (MEDIUM) | geschlossen | KDoc der Testklasse nennt „über die Basiskomposition“, den Teilnehmer im Speicher, die Folge mit dem `DesiredStateRecorder` und slice-246; die Sensor-Beschreibung nennt die Ersetzung im Absatz zu den Fällen und in §Grenze, dort auch den fehlenden Relationsbefehl. Gelesen gegen Fixture und Plan §3: die Aussagen stimmen mit der Stelle überein. |
| F-3 (LOW) | geschlossen, mit Hinweis N-2 | §3 „Laufzeit“ rechnet die Klasse mit 8,96 s (Fälle 1,37 s und 1,68 s, Aufbau und Abbau 5,91 s; die Summe stimmt) und nennt die Beobachtung und T3 von [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md). |
| F-4 (INFO) | geschlossen | Die beiden grünen Zeilen heißen „redundant getragen“, mit Begründung nach `SPEC-386` Nr. 8 b); M1 steht als eigene Zeile mit dem Ergebnis des Code-Reviews. |
| F-6 (INFO) | geschlossen | Absatz „Lesart im zweiten Fall“ in §3 nennt die Lesart nach `SPEC-402` Nr. 9 i) und `SPEC-401` Nr. 4. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Rest von F-1: §1 („Abweichung mit Träger in §6“) und „Benannt statt gebaut“ verweisen auf einen Träger in §6, §6 nennt aber weiterhin nur „Träger: die Closure legt einen Slice in `open/` an“. Kein Slice in `open/` führt die Relationsbefehle eines Prozesses, und keine DoD-Zeile hält die Anlage fest; die Closure-Pflicht „Jedes Risiko aus §6 trägt einen Ausgang“ ließe „weiter offen“ ohne Slice zu. So kann der Teil der Boundary, den der Slice ausnimmt, mit `done/` ohne Träger zurückbleiben. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary (Hintergrundverarbeitung); Skill MEDIUM „DoD-Zeile sagt zu, was der Plan als benannt statt gebaut führt“ (Rest aus F-1) | slice-323 §6 · „ist. Träger: die Closure legt einen Slice in `open/` an.“ | nein — Review | Zusage der Boundary über einen Ersatzweg belegt, Lücke ohne bestehenden Träger |
| N-2 | INFO | §3 nennt für `make durchstich-keycloak` 79 s und für `make durchstich-ganzer-weg` 76 s ohne Stand oder Lauf; die Beobachtung führt 65 s und 56 s auf `8056821e4`. Der Satz „Das schreibt … fort“ beschreibt einen Eintrag im Register, den der Diff noch nicht enthält; das ist Closure-Sache. An den Verifier. | `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`; AGENTS.md §3.7 | slice-323 §3 · „Keycloak 79 s, ganzer Weg 76 s“ | nein | Messwert im Plan ohne Stand |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Merge `cdeed8b3e` | geprüft, ohne Befund: bringt allein Dateien von slice-371 (`solid-check`, Agenten-Typen, Register, Roadmap, Welle 011, Zeilen `make solid-check` und `make solid-fixtures` in `harness/README.md`); keine Datei aus dem Diff von slice-323 ist darin berührt, kein Konflikt. |
| Stempel `5bbd34224` | geprüft, ohne Befund: drei Stempel von `test-referenzanwendung` in eigenem Commit, Text „Übernimm die Stempel des Gate-Laufs“ (AGENTS.md §3.8; Inhalt hält `make stempel-check`). |
| Code und Fixture | gegenüber `f5692c1e3` unverändert außer dem KDoc der Testklasse (`git diff` leer für `MutationRightsFixture.kt`, `MutationRightsModel.kt`). |
| `harness/sensors/durchstich.md` | geprüft; keine Zahl aus dem Bestand (AGENTS.md §4). Der Satz zu slice-246 in §Grenze ist eine Grenze, keine Chronik (AGENTS.md §3.7). |
| `harness/README.md`, Zeile `make durchstich` | unverändert; gilt weiter (F-7 des Code-Reviews). |
| Commits | geprüft, ohne Befund: Kennungen `slice-323` und die aus §Bezug, keine `SPEC-*`/`ARC-*`, kein `git mv`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage der Boundary über einen Ersatzweg belegt, Lücke ohne bestehenden Träger ·
Messwert im Plan ohne Stand

## Verdikt

**Merge-blockierend:** ja — N-1 (MEDIUM, Rest von F-1). DoD, §1 und §6 widersprechen einander inhaltlich nicht
mehr; offen ist allein, dass der in §1 und §6 genannte Träger nicht existiert. F-2, F-3, F-4 und F-6 sind geschlossen;
der Merge bringt keinen neuen Befund.

**Übergabe:** N-1 geht an den Implementer; N-2 ist eine Frage an den Verifier. Die Finding-Klassen gehen in die
Closure-Notiz §7 von slice-323.
