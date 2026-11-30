# Review-Report: slice-011-review-leitfaden-spec, Nachschau — 2026-11-29

**Review-Art:** Code — Nachschau als Folgelauf zum Bericht `2026-11-29-slice-011-review-leitfaden-spec.md`: allein,
ob F-1 bis F-13 behoben sind und die geänderten Stellen nichts Neues brechen. Kein zweites volles Review.

**Gegenstand:** uncommitteter Diff auf `main` über `de32647`: `.harness/skills/reviewer.md`, `slice-011` bis
`slice-017`, `wave-009-spec-review`.

**Skill:** `.harness/skills/reviewer.md` @ `de32647` (Fassung vor dem Diff)
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-29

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

- Bericht des ersten Laufs
- `slice-011` bis `slice-017`, `wave-009-spec-review`
- `v7.0.0` · `regelwerk/modul-10-review-harness.md`, `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang
- `AGENTS.md` (Hard Rules)

---

## Stand der Findings F-1 bis F-13

| ID | Kategorie | Stand | Beleg im geänderten Text |
|---|---|---|---|
| F-1 | HIGH | behoben | Eingang nennt die Sicht über Kennungen und Abschnitte; das Gebiet der Qualitätsanforderungen nimmt §1, §2, §5, §6, nicht zugeordnete Abschnitte und die übrige Sicht auf. Rest in den Plänen: N-2. |
| F-2 | HIGH | behoben | „Die HIGH-Kriterien gehen vor“; eine benannte Grenze, die eine Zusage aufhebt, bleibt HIGH. Folge des Vorrangs: N-1. |
| F-3 | MEDIUM | behoben | Die Ausnahme gilt nur für Slices in `open/` außerhalb der Welle, die den Gegenstand konkret führen. |
| F-4 | MEDIUM | behoben | Befunde außerhalb behalten die Kategorie, nennen den zuständigen Slice und werden dort oder in `open/` eingetragen. Zum Eintragungsort: N-5. |
| F-5 | MEDIUM | behoben | Eigener Dateiname der Nachschau; DoD von `slice-012` bis `slice-017` und Welle nennen eigenen Bericht und Closure-Notiz. Rest: N-4. |
| F-6 | MEDIUM | behoben | Offenes HIGH: Korrektur, letzte Nachschau, sonst Slice nach `open/` und Entscheidung des Nutzers. |
| F-7 | MEDIUM | behoben | Folgelauf desselben Slice statt Teilung; §4 von `slice-012` bis `slice-017` passt dazu. |
| F-8 | MEDIUM | behoben | „und was sie nennen“ ist entfallen; weitere Verweise werden gelesen, nicht geprüft. |
| F-9 | MEDIUM | behoben | Unbelegte Zusage und Stand statt Zielbild haben eine Stufe. |
| F-10 | LOW | offen | Leitfaden und Pläne stimmen jetzt überein, aber auf der gekürzten Form `slice-<NNN>`; die Vorlage verlangt die volle Kennung (`v7.0.0` · `templates/docs/reviews/review-report.template.md`). |
| F-11 | LOW | behoben | Die Kopfzeile lautet „Version: 2“. |
| F-12 | LOW | behoben | „Nicht als HIGH, MEDIUM oder LOW zählen“ steht nicht mehr gegen INFO. |
| F-13 | LOW | behoben | Die übrigen Abschnitte gelten ausdrücklich; „vorherige Findings“ ist bestimmt. |

## Findings (neu, aus den geänderten Stellen)

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Nach „Die HIGH-Kriterien gehen vor“ bleibt auch ein Fund HIGH, den `slice-006` bis `slice-010` führen, und HIGH wird behoben; `wave-009-spec-review` §6 und §1 der Review-Slices schließen genau diese Gegenstände aus. Ob der Vorrang nur die benannte Grenze meint oder auch Slices außerhalb der Welle und angenommene Bedrohungen, folgt aus dem Wortlaut nicht, so dass derselbe Fund die Welle blockiert oder als INFO durchgeht. | `wave-009-spec-review` §6; Skill §Klassifikation (Ausnahme bei aktiver ADR) | `.harness/skills/reviewer.md` · „Die HIGH-Kriterien gehen vor“ | nein | Ausnahme ohne Rangfolge hebt HIGH-Kriterium auf |
| N-2 | LOW | §Berührte Spec-Stellen von `slice-012` bis `slice-017` sagt weiter, die Rückverfolgbarkeit ordne Abschnitte der Sicht zu; sie ordnet keine zu, und der Leitfaden bestimmt die Sicht jetzt anders. | Skill §Output-Schema; `SPEC-280` | `slice-012` bis `slice-017` · „Spezifikation den Anforderungen aus §Bezug zuordnet“ | nein | Eingangsregel verweist auf eine Zuordnung, die es nicht gibt |
| N-3 | LOW | Der Leitfaden lässt die Nachschau auch „die im Slice geänderten Stellen“ prüfen; `wave-009-spec-review` §6 und die DoD der Slices sagen „allein den behobenen Stellen“. | `wave-009-spec-review` §6 | `.harness/skills/reviewer.md` · „die im Slice geänderten Stellen nichts Neues brechen“ | nein | Leitfaden und Plan nennen verschiedenen Umfang |
| N-4 | LOW | Der Folgelauf für ungeprüfte Teile und die letzte Nachschau haben keinen eigenen Dateinamen; am selben Tag treffen sie einen vorhandenen Bericht. | Skill §Output-Schema (Folgeläufe als neue Datei) | `.harness/skills/reviewer.md` · „ein Folgelauf desselben Slice prüft allein“ | nein | Berichtsablage unvollständig |
| N-5 | LOW | HIGH und MEDIUM außerhalb des Gebiets kommen in §6 des Zielslice, also unter die Risiken; dort ist „weiter offen“ ein zulässiger Ausgang ohne Korrektur oder Verschiebung, und eine Bedrohung gehört nach der Baseline nicht dorthin. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | `.harness/skills/reviewer.md` · „trägt der Autor in §6 jenes Slice ein“ | nein | Übergabe-Ort passt nicht zum Inhalt |
| N-6 | INFO | `slice-011` §4 führt eine nicht freigegebene Änderung außerhalb des Leitfadens als Rückführung; `slice-011` §3 nennt jetzt die Pläne, eine Freigabe ist im Repo nicht vermerkt. Zuständig: Nutzer. | `slice-011` §4 | `slice-011` §3 · „Korrektur der Pläne aus dem Review“ | nein | Freigabe ohne Beleg |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.harness/skills/` — Regeln außerhalb des Abschnitts „Spec-Review“ | geprüft, ohne Befund: unverändert bis auf die Kopfzeile |
| `slice-012` bis `slice-017` — geänderte DoD-Punkte und §4 | geprüft, ohne Befund über N-2 und N-3 hinaus |
| `wave-009-spec-review` — geänderte Closure-Punkte | geprüft, ohne Befund |
| `slice-011` — ergänzte Zeile in §3 | geprüft, ohne Befund über N-6 hinaus |
| `spec/`, `AGENTS.md`, `docs/plan/adr/` | geprüft, ohne Befund: nicht geändert |
| F-14 bis F-16 | nicht geprüft: nicht Gegenstand dieser Nachschau |

## Summary

| Kategorie | neu | aus dem ersten Lauf offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 4 | 1 |
| INFO | 1 | nicht geprüft |

**Finding-Klassen dieses Laufs:** Ausnahme ohne Rangfolge hebt HIGH-Kriterium auf · Eingangsregel verweist auf eine
Zuordnung, die es nicht gibt · Leitfaden und Plan nennen verschiedenen Umfang · Berichtsablage unvollständig ·
Übergabe-Ort passt nicht zum Inhalt · Freigabe ohne Beleg · Berichtsablage widerspricht der Vorlage (F-10)

## Verdikt

**Merge-blockierend:** ja — allein wegen N-1 (MEDIUM). Beide HIGH und alle sieben MEDIUM des ersten Laufs sind behoben.

**Übergabe:** an den Implementer. Die Finding-Klassen gehen in die Closure-Notiz von `slice-011`. Dieser Report ist
keine Verifikation gegen die Definition of Done.
