# Review-Report: Nachschau zum Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre — 2026-12-17

**Review-Art:** Nachschau, die einzige zum Report `2026-12-17-cr-ausweg-sperre-review.md`. Sie prüft allein die
Korrekturen zu A-1 bis A-8 und, ob die Korrekturen neue Widersprüche erzeugen. Danach wird nichts mehr korrigiert; was
offen ist oder neu auffällt, steht hier. Das Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md)
gilt sinngemäß. Bei Spec-Dokumenten blockieren allein ein Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen die
Decken-Regel und eine Zusage ohne Prüfform (seit slice-382).

**Gegenstand:** Zweig `cr-ausweg-sperre`, `git diff b9c561284..c29312624`, fünf Commits: `11b8e942d` (Lastenheft
0.108.1), `7fdf75a04` (Antrag §6 und §7), `8488bbae7` (Spezifikation), `c2287f6d3` (Links im Antrag), `c29312624`
(slice-534).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext:** der Report der Runde davor; der Diff samt Wortdiff von
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j);
[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b), e) und Kriterien,
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (`SECURITY_HOLD`), Glossar
„Vier-Augen-Regel“, Historie 0.108.1; `SPEC-348` Nr. 8, `THR-025`; slice-534 Festlegung 1 a) und Risiken.

---

## Ausgang je Finding

| Finding | Ausgang | Beleg |
|---|---|---|
| A-1 (MEDIUM, blockierend) | **geschlossen** | „Negative (Bedingungen jeder Zustimmung)“ prüft Systemrolle (D1), Erlaubnis der Policy (D2), Bedingung nach j) (D3) und die Person der gesperrten Identität (D4), je als zweite Zustimmung und mit D2 als erster. Die Gegenprobe trifft genau das Failure-Szenario der Runde davor (Prüfung nur bei der ersten Zustimmung). |
| A-2 (MEDIUM) | **offen, korrekt übergeben** | §6 des Antrags führt die Folgerung jetzt als Auslegung, mit **Risiko** und dem **Vorschlag an den Operator (offen, nicht im Lastenheft)**: die engere Lesart, die einen Change Request brauchte. „Bis dahin gilt der Wortlaut von 0.108.1 mit dem Risiko oben.“ Das trennt Entscheidung, Auslegung und offene Frage richtig, und kein Spec-Dokument leitet aus dem Vorschlag eine Zusage ab. |
| A-3 (MEDIUM) | **offen, geführt** | slice-534 führt den fehlenden Bauweg als Risiko *weiter offen* mit Anker auf A-3, nennt die ältere Herkunft (0.106.0) und gibt den Schnitt an den Planner vor dem Start. |
| A-4 (LOW) | **geschlossen** | j) nennt „die Zustimmung zu ihrem gemeinsamen Aufheben“ mit Verweis auf e). |
| A-5 (LOW) | **geschlossen** | `SPEC-348` Nr. 8 hat die Zeile „zweiter Zustimmender mit erstem Zustimmendem; jeder Zustimmende mit gesperrter Identität“, Stand und Abweisung als „noch nicht festgelegt“. |
| A-6 (LOW) | **geschlossen** an der benannten Stelle | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) nennt die Grenze. Die Klasse kehrt am Glossar wieder (N-1). |
| A-7 (LOW) | **geschlossen** | e) sagt „Erfüllen … keine zwei Personen … diese Bedingungen“; `THR-025` sagt „zwei Security Officer verschiedener Personen“. |
| A-8 (INFO) | **geschlossen** | Festlegung 1 a) verortet den Schlüssel in einer eigenen Klasse, weder Absicherung nach [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) noch Pseudonymisierung nach [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute). |
| A-9 (INFO) | außerhalb des Auftrags | Träger: slice-534 Liefer-Punkt 1 f), der die Lebenszyklus-E2E zu [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) festlegt. |

## Antworten auf die Prüffragen

1. **Deckung der neuen Sätze von b) und e):** vollständig. Die Zuordnung in §7 des Antrags stimmt mit den Kriterien
   überein: Schlüsselwechsel → „Negative (Schlüsselwechsel)“; Abweisung eines einzelnen → „Negative (Auslöser nicht
   prüfbar)“; verschiedene Personen → „Negative (gemeinsames Aufheben durch dieselbe Person)“; Bedingungen jeder
   Zustimmung und das Bleiben der Sperre ohne zweite geeignete Person → „Negative (Bedingungen jeder Zustimmung)“;
   Aufheben erst nach beiden, Audit mit beiden, `LEFT` beim fälligen Austritt → „Boundary (gemeinsames Aufheben)“. Der
   Satz „Ob einer der beiden der Auslöser ist …“ ist eine benannte Grenze ohne Verhalten. Damit ist die in der Runde
   davor verlangte vollständige Abdeckung der Klasse *Zusage ohne Prüfform* erreicht.
2. **0.108.1 als Berichtigung:** zulässig. Neu sind ein Kriterium und drei Wortlaute. Keiner davon fügt eine Zusage
   hinzu: j) spiegelt den Satz „jede Zustimmung ist eine entscheidende Handlung“, der seit 0.108.0 in e) steht; der
   geänderte Satz zur fehlenden zweiten Person folgt aus „jeder erfüllt die übrigen Bedingungen“; die Grenze in
   [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) wiederholt e). Das entspricht dem Muster
   von 0.107.1. `11b8e942d` ändert allein `spec/lastenheft.md`; die Historie nennt den Antrag mit Titel als Text.
3. **A-2 in §6:** korrekt (Tabelle oben).
4. **Neue Widersprüche:** keine. Der Wortdiff von
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) zeigt als einzige inhaltliche
   Änderung den Einschub „und die Zustimmung zu ihrem gemeinsamen Aufheben“; die übrigen Wörter des
   Absatzes sind nur neu umbrochen, ohne Verlust und ohne Umstellung. `SPEC-348` Nr. 1 führte die Zustimmung schon und
   stimmt mit j) jetzt überein.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Das Glossar „Vier-Augen-Regel“ nennt das gemeinsame Aufheben ohne die Grenze aus e), dass der Auslöser dann ungeprüft bleibt. Das ist dieselbe Klasse wie A-6 an einer dritten Stelle. Die Grenze ist über den Verweis auf e) erreichbar; kein Verhalten hängt am Glossar. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/lastenheft.md` · „lässt sich ihr Auslöser nach einem Restore nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf“ | nein | Grenze nur an einer von zwei Stellen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, `spec/lastenheft.md` (0.108.1) | geprüft, ohne Befund: nur `LH-*`; keine `SPEC-*`, keine ADR, kein Slice, kein Pfad |
| Decken-Regel, `spec/specification.md` (`SPEC-348` Nr. 8, `THR-025`, Historie) | geprüft, ohne Befund: nur Verweise aufwärts ins Lastenheft |
| Commit-Schnitt nach MR-006 | geprüft, ohne Befund: `11b8e942d` allein `spec/lastenheft.md`; Antrag, Spezifikation und Slice je eigener Commit; keine `SPEC-*`/`ARC-*` in Commit-Messages |
| Zitate im Antrag §7 gegen Lastenheft 0.108.1 | geprüft, ohne Befund: Kriterium und drei Wortlaute stimmen überein |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 neu (A-2 und A-3 offen, übergeben) |
| LOW | 1 |
| INFO | 0 |

**Wiederholte Klasse (seit slice-330):** *Grenze nur an einer von zwei Stellen* (A-6 → N-1). Vollständig abzudecken
sind alle Stellen, die das gemeinsame Aufheben nennen: e),
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)
und das Glossar. Offen ist allein das Glossar. Nach der Regel der Nachschau wird hier nicht mehr korrigiert; N-1 geht
an den Verfasser bzw. an den nächsten Lastenheft-Commit.

## Verdikt

**Merge-blockierend:** nein. A-1 ist geschlossen, A-4 bis A-8 sind geschlossen, und die Korrekturen erzeugen keinen
Widerspruch.

**Offen und übergeben:** A-2 beim Operator (Vorschlag in §6 des Antrags), A-3 beim Planner vor dem Start von
slice-534, N-1 (LOW) beim Verfasser. Der Report ersetzt keine Verifikation.
