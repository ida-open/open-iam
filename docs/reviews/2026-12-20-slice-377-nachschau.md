# Review-Report: slice-377 — Nachschau vom 2026-12-20

**Review-Art:** Gezielte Nachschau zu F-1 und F-2 des [ersten Reviews](2026-12-20-slice-377-review.md).

**Gegenstand:** Git-Objekte des Prüfstands `4146c622c`. Nacharbeit in `1e2f40a78`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

**Eingangs-Kontext:** slice-377 §3, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 5 und 8 c),
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md), AGENTS.md §§3.7 und 6.

## Findings

**F-1 ist behoben.** Im Fall `spaeterer Anfang erreicht das Ziel bei Erweiterung von links` hat der frühe Anfang
keine ausgehende Kante. Allein der spätere Vorschlag kann das Ergebnis bestimmen. Der Test variiert dessen Ziel:

- Direkt an der Identität trifft der Weg bei jedem Wiederholungsmaß.
- Von der Mitte führt genau eine gespeicherte Kante zur Identität. Der Weg trifft für `ONE_OR_MORE` und
  `ZERO_OR_MORE`. Bei `ONCE` verbraucht der Vorschlag den Schritt bereits und der Weg endet in der Mitte.
- Der unverbundene Knoten ergibt bei jedem Wiederholungsmaß einen Fehlschlag.

Die Sicht protokolliert den ersten Aufruf am Quellende des frühen Knotens und das Lesen am Quellende des späteren
Knotens genau bei erlaubter Wiederholung. Der Rechtsfall beschreibt im KDoc jetzt den von ihm geprüften späten Treffer.

**F-2 ist behoben.** Der Fall `eine einzelne Erlaubnis mit Weg gilt bei NEW fuer kein Wiederholungsmass` enthält
genau eine Erlaubnis für `object.create`. Die vorgeschlagene Elternbeziehung und die gespeicherte Editorbeziehung
verbinden das neue Dokument mit der Identität. Der Fall prüft die Portentscheidung für `ONCE`, `ONE_OR_MORE` und
`ZERO_OR_MORE` jeweils auf `DENY`. Ein irrtümliches Zutreffen der Erlaubnis würde die Assertion brechen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/test` | Neue Fälle, Aufrufe der Fixture und KDoc des Rechtsfalls geprüft, ohne Befund. |
| `docs/plan/planning/` | Beschreibung der Nacharbeit gegen beide Tests geprüft, ohne Befund. |
| `stempel/` | Beide JVM-Stempel für `blf-policy` tragen PASS. |

Die Nachschau erfolgte statisch. Der Implementer meldet die beiden neuen Fälle auf JDK 21 und 25 sowie erfolgreiche
Vertrags-, Integrations-, Matrix- und Gate-Läufe auf `306aae8a9`. Der Folgecommit enthält Matrix und Teststempel.

## Summary

| Kategorie | Neue Findings |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend aus der Nachschau:** nein. F-1 und F-2 sind geschlossen. Übergabe an den Verifier.
