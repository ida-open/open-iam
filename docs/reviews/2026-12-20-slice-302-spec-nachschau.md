# Review-Report: slice-302 — 2026-12-20

**Review-Art:** Gezielte Nachschau des Design-Reviews, beschränkt auf F-1 und F-2.

**Gegenstand:** [SPEC-456](../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)
Nr. 2 b) im überarbeiteten Entwurf gegen main `1303cd821379d6fe8ae33932fc0362f8bff2eea2`.

**Skill:** `.harness/skills/reviewer.md` v12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- [Erstbericht](2026-12-20-slice-302-spec-review.md), F-1 und F-2.
- `slice-302-type-mismatch-spec-entwurf-r2.patch`, SHA-256
  `7819cd705539fe8a89ac08dee2f0017ee65391144a171e505515b08ad4139427`.
- `entscheidung-und-review.md`, SHA-256 `d18d6b8d7dbb8cdb2d8dabe4fd413e601ed7250b199aca89a747bf566b3e41f9`, Abschnitt
  „Konkrete Prüforakel für §3“.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md), SPEC-456 Nr. 2/4/6, SPEC-457 Nr. 2, SPEC-460 Nr. 7/10/11
  und SPEC-238 Nr. 3 e).

## Findings

| Erstbefund | Ausgang | Nachprüfung am geänderten Wortlaut |
|---|---|---|
| F-1 · MEDIUM · Unbestimmter Vorrang bei mehreren Fehlern | geschlossen | Bei Text für BOOLEAN `flag` und `n=0` scheitert im Ausdruck `and(gt(div(1,n),0),flag)` die Division mit `EVALUATION_ERROR` für den ganzen Aufruf. Auch in umgekehrter Argumentreihenfolge bleibt die Division auszuwerten. Dasselbe gilt für die Division in einer unabhängigen Regel. Bei `n=1` und allein der betroffenen Regel ist der Aufruf erfolgreich, mit `valid=false`, Schema-Befund und leeren Regelabweisungen. Der Anker „Alle übrigen Argumente werden in der Reihenfolge nach SPEC-460 Nr. 10 b) und 11 ausgewertet“ zusammen mit dem Folgesatz entscheidet alle drei Konstellationen. |
| F-2 · MEDIUM · Unbestimmter Auswertungsstatus an der Berechtigungsgrenze | geschlossen | Die betroffene Regel bleibt Teil der Auswertung. Der Anker „gelten dafür `pseudonym.query` und Audit nach Nr. 6 c)“ erfasst den zulässigen zweiten Vergleich derselben Regel mit dem korrekt vorgegebenen Pseudonymwert. Bei sonst vollständigen Rechten ergibt das fehlende `pseudonym.query` ein `ACCESS_DENIED` ohne Teilergebnis, mit festgeschriebenem `PSEUDONYM_QUERY / REJECTED` und dem Fehlercode als `reasonCode`. Mit Berechtigung und fehlerfrei ausgeführtem Vergleich steht vor der regulären Antwort `PSEUDONYM_QUERY / EXECUTED`, auch wenn `valid=false` ist. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` · SPEC-456 Nr. 2 b) und seine Verweise | Gegen die Auswertungsreihenfolge und die Fehler- und Berechtigungsverträge geprüft. Kein offener Befund der beiden Klassen. |
| Prüfmatrix in `entscheidung-und-review.md` | Die Orakel unterscheiden für F-1 beide Reihenfolgen und den erfolgreichen Kontrollfall, für F-2 beide Berechtigungszustände anhand von Antwort und Audit. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Beide Klassen aus dem Erstbericht geschlossen.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind am korrigierten Entwurf geschlossen. Die Operatorentscheidung über den
Vertrag steht aus.

**Übergabe:** Überarbeiteter Wortlaut und zugehörige Prüforakel sind für die Operatorentscheidung bereit. Statischer
Abgleich und erfolgreicher `git apply --check` am angegebenen Basiskommit. Die Implementierung und ihre
Laufzeitnachweise folgen dem freigegebenen Vertrag.
