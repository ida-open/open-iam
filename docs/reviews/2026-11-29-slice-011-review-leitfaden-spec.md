# Review-Report: slice-011-review-leitfaden-spec — 2026-11-29

**Review-Art:** Code — Diff gegen Plan und Konventionen.

**Gegenstand:** uncommitteter Diff auf `main` über `de32647`, allein `.harness/skills/reviewer.md`
(neuer Abschnitt „Spec-Review“ und Versionszeile).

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

- `slice-011-review-leitfaden-spec` (Plan), `wave-009-spec-review`
- `slice-012` bis `slice-017` (Abnehmer des Abschnitts), Bezug und berührte Stellen von `slice-001` und `slice-006`
  bis `slice-010`
- Rückverfolgbarkeit `SPEC-280`, Gliederung von `spec/architecture.md` und `spec/lastenheft.md`
- Adaption MR-004 (Bedrohungsregister)
- `v7.0.0` · `regelwerk/modul-10-review-harness.md`, `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang,
  `regelwerk/grundlagen-traceability.md` §Herkunfts-Anker
- `AGENTS.md` (Hard Rules)
- vorherige Findings: keine, `docs/reviews/` war leer
- ADRs: keine ADR regelt den Reviewer-Leitfaden; die Commit-Kennung nennt keine

**Zur Einstufung:** Die HIGH- und MEDIUM-Listen des Skills sind auf Code-Diffs zugeschnitten. Wo kein Listenpunkt
passt, folgt die Kategorie `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Finding-Kategorien (HIGH: Sicherheits-,
Korrektheits- oder ADR-Verstoß; MEDIUM: vor Merge zu klären).

---

## Findings

Alle Pfade: `.harness/skills/reviewer.md`; das Zitat ist der Anker.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | `SPEC-280` ordnet keine einzige Stelle der Sicht zu (kein `ARC-*`, kein Verweis auf `spec/architecture.md`), und das Gebiet besteht allein aus den Kennungen aus §Bezug. Nach dem Leitfaden bleiben die Sicht und die Zusatzteile von `slice-017` (Lastenheft §1, §2, §5, §6, nicht zugeordnete Stellen) ungeprüft, während das Closure-Kriterium der Welle je Kennung erfüllt ist. | Maintainability (Korrektheit); Plan §2 Punkt 1; `wave-009-spec-review` §1 | „die `SPEC-280` diesen Kennungen zuordnet“ | nein — kein Gate prüft die Reichweite eines Reviews | Eingangsregel verweist auf eine Zuordnung, die es nicht gibt |
| F-2 | HIGH | „Kein Finding“ steht ohne Rangfolge neben den HIGH-Kriterien: Eine in der Spezifikation benannte Grenze, die eine Zusage des Lastenhefts aufhebt oder einen Entzug wirkungslos lässt, erfüllt beide Regeln und kann entfallen. Die Welle schließt dann ohne offenes HIGH; die bestehende Ausnahme für Sicherheits-Anti-Pattern verlangt dagegen eine aktive ADR an der berührten `ARC-*`. | Skill §Klassifikation; `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Finding-Kategorien; Source Precedence | „**Kein Finding:** eine ausdrücklich benannte Grenze“ | nein | Ausnahme ohne Rangfolge hebt HIGH-Kriterium auf |
| F-3 | MEDIUM | `slice-012` bis `slice-017` liegen während des Laufs eines anderen selbst in `open/`, und ihr Gegenstand sind die Anforderungen „samt ihren Stellen“; viele Abschnitte gehören zu mehreren Gebieten (144 zugeordnete). Ein HIGH in einem geteilten Abschnitt fällt damit unter „Gegenstand eines Slice in `open/`“ und wird nur INFO. | Maintainability | „Gegenstand eines Slice in `open/` — er wird“ | nein | Ausnahme ohne Rangfolge hebt HIGH-Kriterium auf |
| F-4 | MEDIUM | Ein außerhalb des Gebiets gefundener Fehler geht ungeachtet seiner Schwere „als INFO“ weiter, ohne benanntes Übergabe-Artefakt, und der Eingang des empfangenden Reviews nennt fremde Berichte nicht. „an den Slice des Gebiets“ meint nach dem Wortlaut das eigene Gebiet, der Plan verlangt den zuständigen Slice. | Plan §2 Punkt 2; `wave-009-spec-review` §6 | „Was außerhalb des Gebiets auffällt, geht als INFO“ | nein | Übergabe ohne Artefakt und mit Herabstufung |
| F-5 | MEDIUM | Der Leitfaden verlangt für die Nachschau einen eigenen Bericht, die Definition of Done von `slice-012` bis `slice-017` verlangt sie „im Bericht“; einen Dateinamen für den Folgebericht nennt er nicht, am selben Tag trifft er den ersten. Die Begründung eines verschobenen MEDIUM „im Bericht“ verlangt zudem, den abgeschlossenen Bericht zu ändern. | Skill §Output-Schema (Folgeläufe als neue Datei); DoD `slice-012` bis `slice-017` | „ist ein Folgelauf mit eigenem Bericht“ | nein | Berichtsablage widerspricht der DoD der Abnehmer |
| F-6 | MEDIUM | „Sie ist das Ende“ lässt offen, was gilt, wenn die Nachschau ein HIGH als nicht behoben oder einen neuen Bruch findet. Der Slice steht dann zwischen „HIGH wird behoben“ und einer Korrektur, die niemand mehr prüft. | Maintainability; `wave-009-spec-review` §3 | „Sie ist das Ende; ein zweites volles Review gibt es nicht“ | nein | Ablauf ohne Ausgang für den Fehlerfall |
| F-7 | MEDIUM | Der Leitfaden teilt den Slice nach dem Lauf, „vor jeder Korrektur“; `slice-012` bis `slice-017` §4 teilen „vor der Prüfung“, und `wave-009-spec-review` §6 schließt weitere Slices nach dem Start aus. Wer ein Gebiet nicht schafft, hat drei Vorgaben, die sich nicht zugleich erfüllen lassen. | Plan-Konsistenz; `wave-009-spec-review` §6 | „der Slice wird vor jeder Korrektur geteilt“ | nein | Teilungsregel widerspricht Slice-Plänen und Welle |
| F-8 | MEDIUM | „und was sie nennen“ hat keine Tiefe: Schon eine Verweisstufe ergibt je nach Gebiet 169 bis 231 von 305 Abschnitts-Überschriften der Spezifikation (direkt zugeordnet 38 bis 77). Zwei Läufe wählen verschiedene Gebiete, oder jeder Lauf endet im Teilungsfall. | Maintainability | „diesen Kennungen zuordnet, und was sie nennen“ | nein | Eingang ohne Abgrenzung |
| F-9 | MEDIUM | Für eine Zusage, die weder Beleg noch Entscheidung trägt (Prüffrage 2, zweite Hälfte), und für einen Stand statt des Zielbilds oder eine Begründung ohne Verunklarung (Prüffrage 3) nennt keine Stufe einen Anker. Zwei Reviewer stufen denselben Fund verschieden ein. | `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Regeln gegen typische Fehlannahmen | „**LOW:** Wortlaut ohne Wirkung auf das Verhalten.“ | nein | Prüffrage ohne Klassifikations-Anker |
| F-10 | LOW | Der Dateiname verlangt `<slice-kennung>`, `slice-012` bis `slice-017` §3 nennen die gekürzte Form (`<Datum>-slice-012.md`). | `v7.0.0` · `templates/docs/reviews/review-report.template.md` (volle Kennung im Dateinamen) | „`docs/reviews/<Datum>-<slice-kennung>.md`“ | nein — das Modul `reviews` ist nicht aktiv | Berichtsablage widerspricht der DoD der Abnehmer |
| F-11 | LOW | Die neue Kopfzeile erzählt die Änderung gegenüber der Vorfassung statt einen Zustand zu nennen. LOW, weil der HIGH-Anker des Skills Zellen in Roadmap, Register und Meilenstein nennt, keine Kopfzeile eines Skills. | `AGENTS.md` §3.7 | „* Version: 2 — Abschnitt“ | nein | Zustandsfeld trägt Chronik |
| F-12 | LOW | „Kein Finding“ und „als INFO genannt“ widersprechen sich, da INFO nach dem Output-Schema eine Finding-Kategorie ist. | Skill §Output-Schema | „er wird mit seiner Kennung als INFO genannt“ | nein | Kategorie widersprüchlich benannt |
| F-13 | LOW | Die Aufzählung, was „auch hier“ gilt, nennt den Pflicht-Kontext (`AGENTS.md`, vorherige Findings) nicht, und „Eingang statt Diff“ lässt offen, ob die neue Liste ihn ersetzt oder nur den Diff. | Skill §Kontext-Eingang | „„Was dieser Skill NICHT macht“ gelten auch hier“ | nein | Eingang ohne Abgrenzung |
| F-14 | INFO | Eine vierte Review-Art ist eine Abweichung von der Baseline; der Abschnitt benennt sie, ein Eintrag im Adaptions-Block besteht nicht. Zuständig: Architect. | `harness/conventions.md` §Purpose | „Das Baseline-Regelwerk kennt Plan-, Design- und Code-Review“ | nein | Abweichung ohne Adaptions-Eintrag |
| F-15 | INFO | Die Entscheidung bei Welle-Closure, ob der Abschnitt bleibt, steht in keinem Closure-Punkt von `wave-009-spec-review`. Der Herkunfts-Anker nennt den Slice, obwohl eine Welle besteht. | `v7.0.0` · `regelwerk/grundlagen-traceability.md` §Herkunfts-Anker | „die Welle-Closure“ | nein | Übergabe ohne Artefakt und mit Herabstufung |
| F-16 | INFO | `slice-015` führt entschiedene Änderungen (Vault-Variante N), die keine behobenen Findings sind; ob die Nachschau sie prüft, folgt aus dem Wortlaut nicht eindeutig. | `slice-015-review-provisionierung` §1 | „prüft allein, ob die behobenen Findings behoben sind“ | nein | Eingang ohne Abgrenzung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.harness/skills/` — bisherige Regeln (Klassifikation für Code, Output-Schema, Pflege) | geprüft, ohne Befund: im Wortlaut unverändert, wie Plan §1 es verlangt |
| `.harness/skills/` — Umfang des Diffs gegen Plan §3 | geprüft, ohne Befund: allein die dort genannte Datei |
| `spec/` | geprüft, ohne Befund: vom Diff nicht berührt; gelesen nur als Gegenstand von F-1 und F-8 |
| `AGENTS.md`, `.harness/baseline/` | geprüft, ohne Befund: nicht geändert (Plan §1) |
| `docs/plan/adr/` | geprüft, ohne Befund: keine ADR berührt, keine Gate-Schwelle gesenkt |
| Plan §6, Benennung der Abweichung vom Regelwerk im Leitfaden | geprüft, ohne Befund (Rest siehe F-14) |
| Drei Prüffragen gegen Plan §2 und `wave-009-spec-review` §1 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 7 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Eingangsregel verweist auf eine Zuordnung, die es nicht gibt · Ausnahme ohne Rangfolge
hebt HIGH-Kriterium auf · Übergabe ohne Artefakt und mit Herabstufung · Berichtsablage widerspricht der DoD der
Abnehmer · Ablauf ohne Ausgang für den Fehlerfall · Teilungsregel widerspricht Slice-Plänen und Welle · Eingang ohne
Abgrenzung · Prüffrage ohne Klassifikations-Anker · Zustandsfeld trägt Chronik · Kategorie widersprüchlich benannt ·
Abweichung ohne Adaptions-Eintrag

## Verdikt

**Merge-blockierend:** ja — zwei HIGH und sieben MEDIUM.

**Übergabe:** an den Implementer. F-1, F-5 und F-7 haben ihre Ursache auch in den Plänen (`slice-012` bis `slice-017`,
`wave-009-spec-review`), deshalb zusätzlich Rückkante Review → Plan. Widerspricht der Implementer einem HIGH, läuft der
Konflikt-Pfad über den Architect. Die Finding-Klassen gehen in die Closure-Notiz von `slice-011`. Dieser Report ist
keine Verifikation gegen die Definition of Done.
